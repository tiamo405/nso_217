//! Workers ("luồng"), the life of a run, and the watchdog.
//!
//! The Java setup this mirrors: `build-workers.sh` cuts `account.csv` into N
//! consecutive blocks, one JVM per block plays its accounts one after the other,
//! `proxy_support.py` gives each JVM a SOCKS5 proxy (or the machine's own network),
//! and `supervise-workers.sh` restarts a JVM that stops making progress. Here a
//! worker is a queue of accounts inside the one process; everything runs on the
//! single thread of `main`, so the shared state is a plain `Rc<RefCell<..>>` that
//! is never borrowed across an `.await`.

use std::cell::RefCell;
use std::collections::VecDeque;
use std::io::Write;
use std::net::SocketAddr;
use std::rc::Rc;
use std::sync::Arc;
use std::time::Duration;

use tokio::task::AbortHandle;

use crate::auto::{Client, Shared};
use crate::config::{self, Account, Farm, Lanh, Opts};
use crate::hub::{self, Phase, Stat};
use crate::proxy::{self, Proxy};
use crate::{data, flow, logx, net, tilemap};

/// The settings the dashboard can change between runs.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct RunCfg {
    pub workers: usize,
    pub stagger_ms: u64,
    pub delete_items: bool,
    pub buy_hat: bool,
    pub buy_reindeer: bool,
    /// Daily check-in; gift code step (`gift`) with its code.
    pub checkin: bool,
    pub gift: bool,
    pub gift_code: String,
    /// "Không nhận kinh nghiệm" for every character.
    pub no_exp: bool,
    /// What the last account of each worker does after its daily tasks (`config::Farm`).
    pub farm: Farm,
    pub farm_map: i32,
    pub farm_buy: bool,
    pub farm_noexp_level: i32,
    /// Lãnh dược at night (`config::Lanh`).
    pub lanh: Lanh,
    /// Drink HP / MP potions below a percentage, and buy them (`potion.rs`).
    pub hp_on: bool,
    pub hp_item: i32,
    pub hp_pct: i32,
    pub mp_on: bool,
    pub mp_item: i32,
    pub mp_pct: i32,
    pub pot_stock: i32,
    pub use_proxy: bool,
    pub proxy_use_local: bool,
    pub watchdog_secs: u64,
    /// Run everything again from scratch every `sched_hours`, first at `sched_start` (GMT+7).
    pub sched_enabled: bool,
    pub sched_start: String,
    pub sched_hours: u32,
    pub sched_last: i64,
    /// The operator wants workers running (start them again after a restart of the process).
    pub desired: bool,
}

impl RunCfg {
    pub fn from_opts(o: &Opts) -> RunCfg {
        RunCfg {
            workers: o.max_concurrent,
            stagger_ms: o.stagger_ms,
            delete_items: o.delete_items,
            buy_hat: o.buy_hat,
            buy_reindeer: o.buy_reindeer,
            checkin: o.checkin,
            gift: !o.gift_code.is_empty(),
            gift_code: if o.gift_code.is_empty() { "tanthu".to_string() } else { o.gift_code.clone() },
            no_exp: o.no_exp,
            farm: o.farm,
            farm_map: o.farm_map,
            farm_buy: o.farm_buy,
            farm_noexp_level: o.farm_noexp_level,
            lanh: o.lanh,
            hp_on: o.auto_hp.is_some(),
            hp_item: if o.hp_item == 0 { 15 } else { o.hp_item },
            hp_pct: o.auto_hp.unwrap_or(50),
            mp_on: o.auto_mp.is_some(),
            mp_item: if o.mp_item == 0 { 20 } else { o.mp_item },
            mp_pct: o.auto_mp.unwrap_or(30),
            pot_stock: o.pot_stock,
            use_proxy: o.use_proxy,
            proxy_use_local: o.proxy_use_local,
            watchdog_secs: o.watchdog_secs,
            sched_enabled: false,
            sched_start: "00:10".to_string(),
            sched_hours: 2,
            sched_last: 0,
            desired: false,
        }
    }

    pub fn encode(&self) -> String {
        format!(
            "workers={}\nstagger_ms={}\ndelete_items={}\nbuy_hat={}\nbuy_reindeer={}\ncheckin={}\ngift={}\ngift_code={}\nno_exp={}\nfarm={}\nfarm_map={}\nfarm_buy={}\nfarm_noexp_level={}\nlanh={}\nhp_on={}\nhp_item={}\nhp_pct={}\nmp_on={}\nmp_item={}\nmp_pct={}\npot_stock={}\nuse_proxy={}\nproxy_use_local={}\nwatchdog_secs={}\nsched_enabled={}\nsched_start={}\nsched_hours={}\nsched_last={}\ndesired={}\n",
            self.workers,
            self.stagger_ms,
            self.delete_items,
            self.buy_hat,
            self.buy_reindeer,
            self.checkin,
            self.gift,
            self.gift_code,
            self.no_exp,
            self.farm.key(),
            self.farm_map,
            self.farm_buy,
            self.farm_noexp_level,
            self.lanh.key(),
            self.hp_on,
            self.hp_item,
            self.hp_pct,
            self.mp_on,
            self.mp_item,
            self.mp_pct,
            self.pot_stock,
            self.use_proxy,
            self.proxy_use_local,
            self.watchdog_secs,
            self.sched_enabled,
            self.sched_start,
            self.sched_hours,
            self.sched_last,
            self.desired
        )
    }

    /// Apply `key=value` pairs; unknown keys are ignored, bad values are an error.
    pub fn apply<'a>(&mut self, pairs: impl Iterator<Item = (&'a str, &'a str)>) -> Result<(), String> {
        fn b(v: &str) -> bool {
            matches!(v, "1" | "true" | "on" | "yes")
        }
        for (k, v) in pairs {
            let v = v.trim();
            let num = |what: &str| -> Result<u64, String> { v.parse::<u64>().map_err(|_| format!("{} phải là số nguyên không âm", what)) };
            match k {
                "workers" => self.workers = num("Số luồng")?.min(100_000) as usize,
                "stagger_ms" => self.stagger_ms = num("Giãn cách")?.min(600_000),
                "delete_items" => self.delete_items = b(v),
                "buy_hat" => self.buy_hat = b(v),
                "buy_reindeer" => self.buy_reindeer = b(v),
                "checkin" => self.checkin = b(v),
                "gift" => self.gift = b(v),
                "gift_code" => self.gift_code = config::clean_gift_code(v)?,
                "no_exp" => self.no_exp = b(v),
                "farm" => self.farm = Farm::parse(v).ok_or("Chế độ farm phải là off, vdmq hoặc nlsk")?,
                "farm_map" => {
                    let n = num("Map farm")?;
                    if !(1..=255).contains(&n) {
                        return Err("Map farm phải từ 1 đến 255".into());
                    }
                    self.farm_map = n as i32;
                }
                "farm_buy" => self.farm_buy = b(v),
                "lanh" => self.lanh = Lanh::parse(v).ok_or("Lãnh dược phải là off, farm hoặc all")?,
                "hp_on" => self.hp_on = b(v),
                "mp_on" => self.mp_on = b(v),
                "hp_item" => {
                    let n = num("Bình HP")? as i32;
                    if ![15, 16].contains(&n) {
                        return Err("Bình HP phải là 15 (3x) hoặc 16 (5x)".into());
                    }
                    self.hp_item = n;
                }
                "mp_item" => {
                    let n = num("Bình MP")? as i32;
                    if ![20, 21].contains(&n) {
                        return Err("Bình MP phải là 20 (3x) hoặc 21 (5x)".into());
                    }
                    self.mp_item = n;
                }
                "hp_pct" | "mp_pct" => {
                    let n = num("Ngưỡng %")?;
                    if !(1..=99).contains(&n) {
                        return Err("Ngưỡng bơm phải từ 1 đến 99 %".into());
                    }
                    if k == "hp_pct" {
                        self.hp_pct = n as i32;
                    } else {
                        self.mp_pct = n as i32;
                    }
                }
                "pot_stock" => {
                    let n = num("Số bình giữ trong túi")?;
                    if !(10..=500).contains(&n) {
                        return Err("Số bình giữ trong túi phải từ 10 đến 500".into());
                    }
                    self.pot_stock = n as i32;
                }
                "farm_noexp_level" => self.farm_noexp_level = num("Level không nhận EXP khi farm")?.min(200) as i32,
                "use_proxy" => self.use_proxy = b(v),
                "proxy_use_local" => self.proxy_use_local = b(v),
                "watchdog_secs" => self.watchdog_secs = num("Watchdog")?.min(86_400),
                "sched_enabled" => self.sched_enabled = b(v),
                "sched_start" => {
                    parse_hhmm(v).ok_or("Giờ chạy phải theo định dạng HH:MM (vd 12:30)")?;
                    self.sched_start = v.to_string();
                }
                "sched_hours" => {
                    let n = num("Chu kỳ")?;
                    if !(1..=168).contains(&n) {
                        return Err("Chu kỳ chạy lại phải từ 1 đến 168 giờ".into());
                    }
                    self.sched_hours = n as u32;
                }
                "sched_last" => self.sched_last = v.parse().unwrap_or(0),
                "desired" => self.desired = b(v),
                _ => {}
            }
        }
        Ok(())
    }
}

pub fn parse_hhmm(v: &str) -> Option<(i64, i64)> {
    let (h, m) = v.split_once(':')?;
    let (h, m): (i64, i64) = (h.parse().ok()?, m.parse().ok()?);
    ((0..24).contains(&h) && (0..60).contains(&m)).then_some((h, m))
}

const SCHED_GRACE_SECS: i64 = 120;

/// `SchedulerService._update_next_run`: `hours` after the last scheduled run, or
/// else the next `start` o'clock GMT+7 (today, or tomorrow when already past).
pub fn next_scheduled(cfg: &RunCfg, now: i64) -> Option<i64> {
    if !cfg.sched_enabled {
        return None;
    }
    if cfg.sched_last > 0 {
        return Some(cfg.sched_last + cfg.sched_hours as i64 * 3600);
    }
    let (h, m) = parse_hhmm(&cfg.sched_start)?;
    let day_start = hub::game_day_of(now) * 86_400 - 7 * 3600;
    let t = day_start + h * 3600 + m * 60;
    // The ticker looks every 5 s, so `now` is a few seconds past `t` when it checks:
    // keep today's slot for a grace window, or it would always roll over to tomorrow
    // and the first run would never fire.
    Some(if now - t > SCHED_GRACE_SECS { t + 86_400 } else { t })
}

pub struct Lane {
    pub queue: VecDeque<usize>,
    pub running: Option<usize>,
    pub alive: bool,
    /// Index into `Ctl::proxies`; `None` = the machine's own network.
    pub proxy: Option<usize>,
    lane_abort: Option<AbortHandle>,
    acct_abort: Option<AbortHandle>,
}

pub struct ProxyInfo {
    pub proxy: Proxy,
    pub ok: bool,
    pub err: String,
}

pub struct Ctl {
    pub base: Opts,
    pub cfg: RunCfg,
    pub host: String,
    pub port: u16,
    pub addr: SocketAddr,
    pub shared: Option<Arc<Shared>>,
    pub accounts: Vec<Account>,
    pub stats: Vec<Stat>,
    pub acct_lane: Vec<usize>,
    pub lanes: Vec<Lane>,
    pub proxies: Vec<ProxyInfo>,
    pub proxy_note: String,
    /// A run is in progress (cleared when the last worker ends or on stop).
    pub run_active: bool,
    pub run_started: i64,
    pub run_ended: i64,
    pub run_kind: String,
    /// Recent controller messages, newest last.
    pub msgs: VecDeque<(i64, String)>,
    /// Print each account's result on stdout (the one-shot command line mode).
    pub cli: bool,
    pub watchdog_hits: u32,
    /// Changes whenever the account list is rebuilt, so the page drops its copy.
    pub gen: u64,
}

pub type Handle = Rc<RefCell<Ctl>>;

impl Ctl {
    pub fn new(base: Opts, host: String, port: u16, addr: SocketAddr) -> Handle {
        let cfg = RunCfg::from_opts(&base);
        Rc::new(RefCell::new(Ctl {
            base,
            cfg,
            host,
            port,
            addr,
            shared: None,
            accounts: Vec::new(),
            stats: Vec::new(),
            acct_lane: Vec::new(),
            lanes: Vec::new(),
            proxies: Vec::new(),
            proxy_note: String::new(),
            run_active: false,
            run_started: 0,
            run_ended: 0,
            run_kind: String::new(),
            msgs: VecDeque::new(),
            cli: false,
            watchdog_hits: 0,
            gen: 0,
        }))
    }

    pub fn say(&mut self, text: impl Into<String>) {
        let text = text.into();
        let line = format!("{} {}", logx::date_time(), text);
        if self.cli {
            println!("{}", line);
        }
        let _ = std::fs::create_dir_all(&self.base.run_dir);
        if let Ok(mut f) = std::fs::OpenOptions::new().create(true).append(true).open(self.base.run_dir.join("controller.log")) {
            let _ = writeln!(f, "{}", line);
        }
        self.msgs.push_back((hub::epoch(), text));
        while self.msgs.len() > 200 {
            self.msgs.pop_front();
        }
    }

    pub fn any_alive(&self) -> bool {
        self.lanes.iter().any(|l| l.alive)
    }

    pub fn index_of(&self, username: &str) -> Option<usize> {
        self.accounts.iter().position(|a| a.username == username)
    }

    fn dir_of(&self, i: usize) -> std::path::PathBuf {
        self.base.run_dir.join(&self.accounts[i].username)
    }

    /// Read `account.csv` again and rebuild the account list with what the run
    /// directory remembers (finished markers, saved characters). Only between runs.
    pub fn reload_accounts(&mut self) -> Result<usize, String> {
        if self.any_alive() {
            return Err("đang chạy, hãy Dừng trước khi nạp lại account.csv".into());
        }
        let content = std::fs::read_to_string(&self.base.accounts_file)
            .map_err(|e| format!("không đọc được {}: {}", self.base.accounts_file.display(), e))?;
        let (mut accounts, bad) = config::parse_accounts(&content);
        if bad > 0 {
            self.say(format!("AUTO NVHN: bỏ qua {} dòng account.csv sai định dạng.", bad));
        }
        if !self.base.only.is_empty() {
            accounts.retain(|a| self.base.only.contains(&a.username));
        }
        if self.base.limit > 0 {
            accounts.truncate(self.base.limit);
        }
        // The same username twice would be two sessions on one account.
        let mut seen = std::collections::HashSet::new();
        accounts.retain(|a| seen.insert(a.username.clone()));
        self.accounts = accounts;
        self.stats = self
            .accounts
            .iter()
            .map(|a| {
                let st = hub::new_stat(&a.username);
                let dir = self.base.run_dir.join(&a.username);
                {
                    let mut s = st.lock().unwrap();
                    s.chars = hub::load_chars(&dir);
                    (s.gift, s.warn) = hub::load_gift(&dir).web();
                    if dir.join("worker.done").is_file() {
                        s.phase = Phase::Done;
                    }
                }
                st
            })
            .collect();
        self.gen = hub::next_rev();
        self.lanes.clear();
        self.acct_lane = vec![0; self.accounts.len()];
        self.shared = None;
        self.layout(&[]);
        Ok(self.accounts.len())
    }

    /// Cut the accounts into workers and share the workers out between `valid` proxies.
    pub fn layout(&mut self, valid: &[usize]) {
        let groups = proxy::lanes(self.accounts.len(), self.cfg.workers);
        let plan = proxy::plan(groups.len(), valid.len(), self.cfg.proxy_use_local);
        self.lanes = groups
            .into_iter()
            .enumerate()
            .map(|(li, accounts)| {
                let px = plan.get(li).copied().flatten().map(|slot| valid[slot]);
                let n = accounts.len();
                for (pos, &ai) in accounts.iter().enumerate() {
                    self.acct_lane[ai] = li;
                    let mut s = self.stats[ai].lock().unwrap();
                    s.lane = li + 1;
                    s.lane_pos = pos + 1;
                    s.lane_len = n;
                    s.proxy = px.map(|p| self.proxies[p].proxy.masked()).unwrap_or_default();
                    s.rev = hub::next_rev();
                }
                Lane { queue: VecDeque::new(), running: None, alive: false, proxy: px, lane_abort: None, acct_abort: None }
            })
            .collect();
    }

    fn make_shared(&self) -> Arc<Shared> {
        let mut opts = self.base.clone();
        opts.max_concurrent = self.cfg.workers;
        opts.stagger_ms = self.cfg.stagger_ms;
        opts.delete_items = self.cfg.delete_items;
        opts.buy_hat = self.cfg.buy_hat;
        opts.buy_reindeer = self.cfg.buy_reindeer;
        opts.checkin = self.cfg.checkin;
        opts.gift_code = if self.cfg.gift { self.cfg.gift_code.clone() } else { String::new() };
        opts.no_exp = self.cfg.no_exp;
        opts.farm = self.cfg.farm;
        opts.farm_map = self.cfg.farm_map;
        opts.farm_buy = self.cfg.farm_buy;
        opts.farm_noexp_level = self.cfg.farm_noexp_level;
        opts.lanh = self.cfg.lanh;
        opts.auto_hp = if self.cfg.hp_on { Some(self.cfg.hp_pct) } else { None };
        opts.auto_mp = if self.cfg.mp_on { Some(self.cfg.mp_pct) } else { None };
        opts.hp_item = if self.cfg.hp_on { self.cfg.hp_item } else { 0 };
        opts.mp_item = if self.cfg.mp_on { self.cfg.mp_item } else { 0 };
        opts.pot_stock = self.cfg.pot_stock;
        let del_ids = std::fs::read_to_string(opts.root.join("delllllllllll.txt")).map_err(|e| e.to_string()).and_then(|c| config::parse_delete_ids(&c));
        Arc::new(Shared {
            ep: net::Endpoint { addr: self.addr, host: self.host.clone(), port: self.port, proxy: None },
            server_label: format!("custom ({}:{})", self.host, self.port),
            maps: Arc::new(tilemap::MapStore::new(opts.root.join("src").join("map"))),
            data: data::DataSlot { cur: tokio::sync::Mutex::new(None), cache: data::BlobCache::new(&opts.run_dir.join("cache")) },
            del_ids,
            opts,
        })
    }

    /// Stop every worker now. Accounts that were playing or waiting become "stopped".
    pub fn stop_all(&mut self, why: &str) {
        let mut n = 0;
        for lane in self.lanes.iter_mut() {
            if let Some(h) = lane.lane_abort.take() {
                h.abort();
            }
            if let Some(h) = lane.acct_abort.take() {
                h.abort();
            }
            for i in lane.queue.drain(..).chain(lane.running.take()) {
                let mut s = self.stats[i].lock().unwrap();
                s.phase = Phase::Stopped;
                s.ended_at = hub::epoch();
                s.state.clear();
                s.progress = None;
                s.rev = hub::next_rev();
                n += 1;
            }
            lane.alive = false;
        }
        if self.run_active {
            self.run_active = false;
            self.run_ended = hub::epoch();
        }
        if n > 0 || !why.is_empty() {
            self.say(format!("Dừng tất cả ({}): {} tài khoản đang chạy/chờ đã dừng", why, n));
        }
    }

    /// Stop one account; its worker goes on with the next one.
    pub fn stop_account(&mut self, i: usize) -> bool {
        let li = self.acct_lane[i];
        let lane = &mut self.lanes[li];
        let was_queued = lane.queue.iter().any(|&q| q == i);
        lane.queue.retain(|&q| q != i);
        let was_running = lane.running == Some(i);
        if was_running {
            // Cleared here, not when the worker notices, so the account can be
            // queued again at once (a restart).
            lane.running = None;
            if let Some(h) = lane.acct_abort.take() {
                h.abort();
            }
        }
        if was_running || was_queued {
            let mut s = self.stats[i].lock().unwrap();
            s.phase = Phase::Stopped;
            s.ended_at = hub::epoch();
            s.state.clear();
            s.progress = None;
            s.rev = hub::next_rev();
            drop(s);
            let name = self.accounts[i].username.clone();
            self.say(format!("Dừng tài khoản {}", name));
        }
        was_running || was_queued
    }

    /// Drop the session of an account that is playing and put it back at the head of
    /// its worker's queue, so the same worker logs it in again next. `false` when the
    /// account is not the one its worker is playing.
    pub fn relogin(&mut self, i: usize, why: &str) -> bool {
        let li = self.acct_lane[i];
        let lane = &mut self.lanes[li];
        if lane.running != Some(i) {
            return false;
        }
        lane.running = None;
        lane.queue.push_front(i);
        if let Some(h) = lane.acct_abort.take() {
            h.abort();
        }
        let mut s = self.stats[i].lock().unwrap();
        s.phase = Phase::Queued;
        s.last_event = why.to_string();
        s.last_event_at = hub::epoch();
        s.rev = hub::next_rev();
        true
    }

    /// Log an account in again when it has shown no progress for too long
    /// (`supervise-workers.sh` restarts the whole JVM for this).
    fn watchdog(&mut self) {
        let limit = self.cfg.watchdog_secs as i64;
        if limit == 0 {
            return;
        }
        let now = hub::epoch();
        let mut hits = Vec::new();
        for (li, lane) in self.lanes.iter().enumerate() {
            let Some(i) = lane.running else { continue };
            let s = self.stats[i].lock().unwrap();
            let since = s.progress_at.max(s.started_at);
            if s.phase == Phase::Running && since > 0 && now - since > limit {
                hits.push((li, i, now - since));
            }
        }
        for (_, i, idle) in hits {
            self.relogin(i, &format!("RUST WATCHDOG: không có tiến triển {} giây, đăng nhập lại", idle));
            self.watchdog_hits += 1;
            let (_, _, _, h, m, sec) = logx::local_hms();
            if let Ok(mut f) = std::fs::OpenOptions::new().append(true).open(self.dir_of(i).join("stdout.log")) {
                let _ = writeln!(f, "{:02}:{:02}:{:02} RUST WATCHDOG: không có tiến triển {} giây, đăng nhập lại", h, m, sec, idle);
            }
            let name = self.accounts[i].username.clone();
            self.say(format!("Watchdog: {} không có tiến triển {} giây, đăng nhập lại", name, idle));
        }
    }

    /// Housekeeping, called every few seconds.
    pub fn tick(&mut self) {
        self.watchdog();
        if self.run_active && !self.any_alive() {
            self.run_active = false;
            self.run_ended = hub::epoch();
            let total = self.stats.len();
            let done = self.stats.iter().filter(|s| s.lock().unwrap().phase == Phase::Done).count();
            if done == total && total > 0 {
                let _ = std::fs::write(self.base.run_dir.join("worker.done"), b"completed\n");
            }
            self.say(format!("Lượt chạy kết thúc: {}/{} tài khoản hoàn tất", done, total));
        }
    }

    pub fn all_done(&self) -> bool {
        !self.stats.is_empty() && self.stats.iter().all(|s| s.lock().unwrap().phase == Phase::Done)
    }
}

/// Read the proxy file and keep the proxies that reach the game server.
/// `Ok(indexes of working proxies)`; an empty or missing file is not an error (the
/// Java script then runs every worker on the machine's network).
async fn prepare_proxies(h: &Handle) -> Result<Vec<usize>, String> {
    let (enabled, file, host, port) = {
        let c = h.borrow();
        (c.cfg.use_proxy, c.base.proxy_file.clone(), c.host.clone(), c.port)
    };
    if !enabled {
        let mut c = h.borrow_mut();
        c.proxies.clear();
        c.proxy_note = "Proxy: tắt, mọi luồng chạy mạng của máy".into();
        return Ok(Vec::new());
    }
    let list = match std::fs::read_to_string(&file) {
        Ok(content) => proxy::parse_file(&content).map_err(|e| format!("Proxy preflight thất bại: {}", e))?,
        Err(_) => Vec::new(),
    };
    let name = file.file_name().map(|n| n.to_string_lossy().to_string()).unwrap_or_default();
    if list.is_empty() {
        let mut c = h.borrow_mut();
        c.proxies.clear();
        c.proxy_note = format!("Proxy: {} trống hoặc không có → mọi luồng chạy mạng của máy", name);
        let note = c.proxy_note.clone();
        c.say(note);
        return Ok(Vec::new());
    }
    // Probe them all at once; each has its own 8 s limit.
    let probes: Vec<_> = list
        .iter()
        .cloned()
        .map(|p| {
            let host = host.clone();
            tokio::task::spawn_local(async move { proxy::probe(&p, &host, port).await })
        })
        .collect();
    let mut infos = Vec::new();
    for (p, t) in list.into_iter().zip(probes) {
        let r = t.await.unwrap_or_else(|e| Err(e.to_string()));
        infos.push(ProxyInfo { proxy: p, ok: r.is_ok(), err: r.err().unwrap_or_default() });
    }
    let valid: Vec<usize> = infos.iter().enumerate().filter(|(_, p)| p.ok).map(|(i, _)| i).collect();
    let mut c = h.borrow_mut();
    for p in infos.iter().filter(|p| !p.ok) {
        c.say(format!("Proxy lỗi, bỏ qua {}: {}", p.proxy.masked(), p.err));
    }
    let total = infos.len();
    c.proxies = infos;
    if valid.is_empty() {
        c.proxy_note = format!("Proxy: không có proxy nào hoạt động trong {}", name);
        return Err(format!("Proxy preflight thất bại: không có proxy nào hoạt động trong {}", name));
    }
    c.proxy_note = format!(
        "Proxy: chia đều luồng cho {} proxy{} ({}/{} proxy hoạt động)",
        valid.len(),
        if c.cfg.proxy_use_local { " + mạng máy" } else { "" },
        valid.len(),
        total
    );
    Ok(valid)
}

/// Check the proxies now, without starting anything (dashboard button).
pub async fn check_proxies(h: &Handle) -> Result<String, String> {
    if h.borrow().any_alive() {
        return Err("đang chạy: proxy chỉ được kiểm tra và chia lại khi đã Dừng".into());
    }
    let valid = prepare_proxies(h).await?;
    let mut c = h.borrow_mut();
    c.layout(&valid);
    Ok(c.proxy_note.clone())
}

/// Start workers.
///
/// * `fresh`: stop what is running, forget the finished markers, run every account
///   again ("Build & Run" / the schedule in the Java dashboard).
/// * otherwise: run what is not finished and not already running or queued.
/// * `only`: just these accounts (run again even when finished).
pub async fn start(h: &Handle, fresh: bool, only: Option<Vec<usize>>, kind: &str) -> Result<String, String> {
    if fresh {
        h.borrow_mut().stop_all("chạy lại từ đầu");
    }
    if !h.borrow().any_alive() {
        // Nothing is running: take in account.csv, the settings and the proxies anew.
        let keep: Option<Vec<String>> = only.as_ref().map(|v| {
            let c = h.borrow();
            v.iter().filter_map(|&i| c.accounts.get(i).map(|a| a.username.clone())).collect()
        });
        h.borrow_mut().reload_accounts()?;
        if h.borrow().accounts.is_empty() {
            return Err("account.csv không có tài khoản".into());
        }
        let valid = prepare_proxies(h).await?;
        let mut c = h.borrow_mut();
        c.layout(&valid);
        c.shared = Some(c.make_shared());
        if fresh {
            for i in 0..c.accounts.len() {
                let _ = std::fs::remove_file(c.dir_of(i).join("worker.done"));
                let mut s = c.stats[i].lock().unwrap();
                s.phase = Phase::Idle;
                s.rev = hub::next_rev();
            }
        }
        let _ = std::fs::remove_file(c.base.run_dir.join("worker.done"));
        drop(c);
        if let Some(names) = keep {
            let c = h.borrow();
            let idx: Vec<usize> = names.iter().filter_map(|n| c.index_of(n)).collect();
            drop(c);
            return enqueue(h, Some(idx), kind);
        }
    }
    enqueue(h, only, kind)
}

fn enqueue(h: &Handle, only: Option<Vec<usize>>, kind: &str) -> Result<String, String> {
    let mut c = h.borrow_mut();
    let explicit = only.is_some();
    let wanted: Vec<usize> = only.unwrap_or_else(|| (0..c.accounts.len()).collect());
    let mut added = 0;
    let mut spawn: Vec<usize> = Vec::new();
    for i in wanted {
        if i >= c.accounts.len() {
            continue;
        }
        let li = c.acct_lane[i];
        let (phase, farmer) = {
            let s = c.stats[i].lock().unwrap();
            (s.phase, c.cfg.farm != Farm::Off && s.lane_pos == s.lane_len)
        };
        if phase.active() || phase == Phase::Queued {
            continue;
        }
        // A worker's last account farms after its tasks: "done" does not end it.
        if phase == Phase::Done && !explicit && !farmer {
            continue;
        }
        {
            let mut s = c.stats[i].lock().unwrap();
            s.phase = Phase::Queued;
            s.ended_at = 0;
            s.rev = hub::next_rev();
        }
        // Keep the worker's accounts in file order.
        let lane = &mut c.lanes[li];
        let at = lane.queue.iter().position(|&q| q > i).unwrap_or(lane.queue.len());
        lane.queue.insert(at, i);
        added += 1;
        if !lane.alive && !spawn.contains(&li) {
            spawn.push(li);
        }
    }
    spawn.sort_unstable();
    let stagger = c.cfg.stagger_ms;
    for (k, &li) in spawn.iter().enumerate() {
        c.lanes[li].alive = true;
        let hh = h.clone();
        // Stagger the workers like the Java launcher does.
        let delay = Duration::from_millis(stagger * k as u64);
        let t = tokio::task::spawn_local(lane_task(hh, li, delay));
        c.lanes[li].lane_abort = Some(t.abort_handle());
    }
    if added > 0 {
        if !c.run_active {
            c.run_active = true;
            c.run_started = hub::epoch();
            c.run_ended = 0;
            c.run_kind = kind.to_string();
        }
        let msg = format!(
            "{}: {} tài khoản vào hàng chờ, {} luồng, giãn {} ms, xóa đồ={}, mua mũ={}, tuần lộc={}, điểm danh={}, giftcode={}, không nhận EXP={}, farm sau NVHN={}, lãnh dược 18h-6h={}, bơm HP={}, bơm MP={}. {}",
            kind,
            added,
            c.lanes.iter().filter(|l| l.alive).count(),
            stagger,
            c.cfg.delete_items,
            c.cfg.buy_hat,
            c.cfg.buy_reindeer,
            c.cfg.checkin,
            if c.cfg.gift { c.cfg.gift_code.as_str() } else { "tắt" },
            c.cfg.no_exp,
            match c.cfg.farm {
                Farm::Off => "tắt".to_string(),
                Farm::Vdmq => "VĐMQ (tài khoản cuối mỗi luồng)".to_string(),
                Farm::Nlsk => format!("NLSK map {} (tài khoản cuối mỗi luồng)", c.cfg.farm_map),
            },
            c.cfg.lanh.key(),
            if c.cfg.hp_on { format!("<{}% bình {}", c.cfg.hp_pct, c.cfg.hp_item) } else { "tắt".to_string() },
            if c.cfg.mp_on { format!("<{}% bình {}", c.cfg.mp_pct, c.cfg.mp_item) } else { "tắt".to_string() },
            c.proxy_note
        );
        c.say(msg.clone());
        Ok(msg)
    } else {
        Ok("Không có tài khoản nào cần chạy (tất cả đã xong hoặc đang chạy)".to_string())
    }
}

/// One worker: its accounts one after the other.
async fn lane_task(h: Handle, li: usize, delay: Duration) {
    tokio::time::sleep(delay).await;
    loop {
        let job = {
            let mut c = h.borrow_mut();
            let Some(i) = c.lanes[li].queue.pop_front() else {
                c.lanes[li].alive = false;
                c.lanes[li].running = None;
                c.lanes[li].lane_abort = None;
                break;
            };
            c.lanes[li].running = Some(i);
            let sh = c.shared.clone().expect("shared");
            let acct = c.accounts[i].clone();
            let stat = c.stats[i].clone();
            let px = c.lanes[li].proxy.map(|p| c.proxies[p].proxy.clone());
            let dir = c.dir_of(i);
            (i, sh, acct, stat, px, dir)
        };
        let (i, sh, acct, stat, px, dir) = job;
        let user = acct.username.clone();
        let (pos, len) = {
            let mut s = stat.lock().unwrap();
            let now = hub::epoch();
            s.phase = Phase::Connecting;
            s.started_at = now;
            s.progress_at = now;
            s.ended_at = 0;
            s.tasks_run = 0;
            s.disconnects = 0;
            s.cur = None;
            s.rev = hub::next_rev();
            (s.lane_pos.max(1) - 1, s.lane_len.max(1))
        };
        // Not in Java (farm.rs): the worker's last account farms once its tasks are done;
        // with its `worker.done` already there (resume, watchdog, relogin) it farms at once.
        let farm_after = sh.opts.farm != Farm::Off && pos + 1 == len;
        let farm_direct = farm_after && dir.join("worker.done").is_file();
        if !farm_direct {
            let _ = std::fs::remove_file(dir.join("worker.done"));
        }
        let echo = if sh.opts.echo { Some(user.clone()) } else { None };
        let mut log = logx::Logger::open(&dir, echo);
        log.stat = Some(stat.clone());
        let label = px.as_ref().map(|p| p.masked());
        let mut c = Client::new(sh, acct, log);
        c.stat = stat.clone();
        if let Some(l) = &label {
            crate::lg!(c.log, "RUST PROXY: luồng {} dùng SOCKS5 {}", li + 1, l);
        }
        c.ep.proxy = px;
        c.farm.after = farm_after;
        c.farm.direct = farm_direct;
        // Its own task: a crash in one account never takes its worker down.
        let t = tokio::task::spawn_local(flow::run_account(c, pos, len));
        h.borrow_mut().lanes[li].acct_abort = Some(t.abort_handle());
        let res = t.await;
        let mut c = h.borrow_mut();
        c.lanes[li].acct_abort = None;
        c.lanes[li].running = None;
        match res {
            Ok(done) => {
                if c.cli {
                    println!("{} [{}] {}", logx::date_time(), user, if done { "hoàn tất" } else { "kết thúc (chưa hoàn tất)" });
                }
            }
            Err(e) if e.is_cancelled() => {
                // Stopped by the operator, or put back in the queue by the watchdog.
                let mut s = stat.lock().unwrap();
                if s.phase != Phase::Queued {
                    s.phase = Phase::Stopped;
                    s.ended_at = hub::epoch();
                }
                s.state.clear();
                s.progress = None;
                s.rev = hub::next_rev();
            }
            Err(e) => {
                {
                    let mut s = stat.lock().unwrap();
                    s.phase = Phase::Failed;
                    s.ended_at = hub::epoch();
                    s.last_event = format!("task lỗi: {}", e);
                    s.last_event_at = hub::epoch();
                    s.rev = hub::next_rev();
                }
                c.say(format!("[{}] task lỗi: {}", user, e));
            }
        }
        let _ = i;
    }
}

/// The one-shot command line mode: run, wait, report.
pub async fn run_cli(h: Handle) -> bool {
    h.borrow_mut().cli = true;
    let fresh = !h.borrow().base.resume;
    match start(&h, fresh, None, "Bắt đầu").await {
        Ok(_) => {}
        Err(e) => {
            eprintln!("lỗi: {}", e);
            return false;
        }
    }
    loop {
        tokio::time::sleep(Duration::from_secs(1)).await;
        let mut c = h.borrow_mut();
        c.tick();
        if !c.any_alive() {
            return c.all_done();
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn cfg() -> RunCfg {
        let o = Opts::parse(&["--root".to_string(), "/x".to_string()]).unwrap();
        RunCfg::from_opts(&o)
    }

    #[test]
    fn config_round_trip_and_validation() {
        let mut c = cfg();
        c.workers = 250;
        c.use_proxy = true;
        c.sched_enabled = true;
        c.sched_start = "06:30".into();
        c.sched_hours = 2;
        c.no_exp = true;
        c.farm = Farm::Nlsk;
        c.farm_map = 54;
        c.farm_buy = true;
        c.farm_noexp_level = 0;
        c.lanh = Lanh::Farm;
        c.hp_on = true;
        c.hp_item = 16;
        c.hp_pct = 40;
        c.mp_item = 21;
        c.pot_stock = 80;
        let text = c.encode();
        let mut d = cfg();
        d.apply(text.lines().filter_map(|l| l.split_once('='))).unwrap();
        assert_eq!(c, d);
        assert!(d.apply([("sched_start", "25:00")].into_iter()).is_err());
        assert!(d.apply([("sched_hours", "0")].into_iter()).is_err());
        assert!(d.apply([("workers", "-1")].into_iter()).is_err());
        assert!(d.apply([("farm", "abc")].into_iter()).is_err());
        assert!(d.apply([("farm_map", "0")].into_iter()).is_err());
        assert!(d.apply([("hp_item", "17")].into_iter()).is_err());
        assert!(d.apply([("mp_pct", "100")].into_iter()).is_err());
        assert!(d.apply([("unknown", "x")].into_iter()).is_ok());
        assert_eq!(c, d);
    }

    #[test]
    fn schedule_like_the_java_dashboard() {
        let mut c = cfg();
        assert_eq!(next_scheduled(&c, 1_000_000), None);
        c.sched_enabled = true;
        c.sched_start = "06:30".into();
        c.sched_hours = 2;
        // 2026-12-13 00:00 GMT+7 = 2026-12-12 17:00 UTC.
        let midnight = 1_797_094_800;
        assert_eq!(next_scheduled(&c, midnight + 3600), Some(midnight + 6 * 3600 + 1800));
        // Already past today's start: tomorrow.
        assert_eq!(next_scheduled(&c, midnight + 7 * 3600), Some(midnight + 86_400 + 6 * 3600 + 1800));
        // The ticker checks a few seconds after the slot: still today's slot, so it fires.
        assert_eq!(next_scheduled(&c, midnight + 6 * 3600 + 1805), Some(midnight + 6 * 3600 + 1800));
        // After a scheduled run: every two hours from it.
        c.sched_last = midnight + 6 * 3600 + 1800;
        assert_eq!(next_scheduled(&c, midnight + 7 * 3600), Some(midnight + 8 * 3600 + 1800));
    }
}
