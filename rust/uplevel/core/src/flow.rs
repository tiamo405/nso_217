//! One account from login to its last character: `AccountAutoManager.java` as patched by the
//! uplevel runtimes.
//!
//! Unlike the NVHN bot an uplevel worker never gives an account up over a failed login: it
//! keeps trying (10 s more each time, 60 s at most) and shows the reason on the dashboard,
//! where the operator can stop that account.

use std::sync::Arc;
use std::time::Duration;
use tokio::time::Instant;

use crate::auto::{Client, Res, Stop};
use crate::config::StopAfter;
use crate::data::{kind_name, GameData};
use crate::game::{Ev, RosterChar, SIG_ANY, SIG_MAP};
use crate::hub::{self, Phase};
use crate::net::{self, Conn};
use crate::svc;

/// What an uplevel program does with a character that is in the game. A new value is made for
/// every character and kept while the same character reconnects.
#[allow(async_fn_in_trait)]
pub trait Feature: Sized + 'static {
    fn new() -> Self;
    /// Called after every login, before the first `tick`. `Some((finished, reason))` = nothing to
    /// do here.
    fn enter(&mut self, c: &mut Client) -> Option<(bool, String)>;
    /// One step of the bot, every 100 ms. True = the character is finished.
    async fn tick(&mut self, c: &mut Client) -> Res<bool>;
    /// Part at work, for the logs and the dashboard.
    fn stage(&self) -> &'static str;
}

/// Twelve random digits, like `SelectServerScr.gameAH()`; kept per account the way
/// each Java worker keeps its own RMS `random`.
fn load_or_make_random(dir: &std::path::Path) -> String {
    use std::hash::{BuildHasher, Hasher};
    let p = dir.join("random");
    if let Ok(s) = std::fs::read_to_string(&p) {
        let s = s.trim();
        if s.len() == 12 && s.bytes().all(|b| b.is_ascii_digit()) {
            return s.to_string();
        }
    }
    // The standard library's per-process random hash seed is all the randomness this needs.
    let n = std::collections::hash_map::RandomState::new().build_hasher().finish();
    let s = format!("{:012}", n % 1_000_000_000_000);
    let _ = std::fs::write(&p, &s);
    s
}

/// `min(60 s, 10 s × failures)`.
fn login_delay(fails: u32) -> u64 {
    (10 * fails as u64).min(60)
}

/// Run one account to completion: every character in the original roster order.
pub async fn run_account<F: Feature>(mut c: Client, idx: usize, total: usize) -> bool {
    let mut names: Option<Vec<String>> = None;
    let mut ci = 0usize;
    let mut fails = 0u32;
    let mut drops = 0u32;
    let mut bot = F::new();
    let user = c.acct.username.clone();
    let mut finished_all = true;
    // Parts of the road ticked whenever a character was left: one ticked later sends us round again.
    let mut covered = u8::MAX;
    lg!(c.log, "AUTO NVHN: đợi 3 giây trước khi đăng nhập");
    tokio::time::sleep(Duration::from_secs(3)).await;
    loop {
        let r = c.session(&mut bot, &mut names, &mut ci, idx, total, &mut fails, &mut drops).await;
        c.set_auto(false);
        c.absorb_stats();
        match r.err().unwrap_or(Stop::NextAccount) {
            Stop::NextChar => {
                // skipCurrentCharacter(): the socket stays up for 1.5 s, then the next login closes it.
                let until = Instant::now() + Duration::from_millis(1500);
                if c.pump(until, 0).await.is_err() {
                    tokio::time::sleep_until(until).await;
                }
                c.absorb_stats();
                c.conn = None;
                c.blocked.clear();
                c.stuck = ((-1, -1), 0);
                bot = F::new();
                ci += 1;
                covered &= c.legs();
                if names.as_ref().map(|v| ci >= v.len()).unwrap_or(true) {
                    if c.legs() & !covered == 0 {
                        break;
                    }
                    lg!(c.log, "UPLEVEL: có chặng mới được tích trong lúc chạy, xem lại các nhân vật từ đầu");
                    (ci, covered) = (0, u8::MAX);
                }
            }
            Stop::NextAccount => break,
            Stop::Finished => {
                finished_all = false;
                lg!(c.log, "AUTO NVHN: dừng theo --stop-after");
                break;
            }
            Stop::ConnectFailed(e) => {
                c.conn = None;
                fails += 1;
                let delay = login_delay(fails);
                lg!(c.log, "AUTO NVHN: đăng nhập thất bại, thử lại tài khoản {} sau {} giây (lần {}). [{}]", user, delay, fails, e);
                c.stat_edit(|st| {
                    st.phase = Phase::Reconnecting;
                    st.login_fails = fails;
                    st.login_error = e.chars().take(200).collect();
                });
                tokio::time::sleep(Duration::from_secs(delay)).await;
            }
            Stop::Disc(e) => {
                c.conn = None;
                drops += 1;
                let delay = (5 * drops as u64).min(30);
                c.stat_edit(|st| {
                    st.disconnects += 1;
                    st.phase = Phase::Reconnecting;
                });
                lg!(c.log, "AUTO LOGIN SOCKET CLOSED: {}", e);
                lg!(c.log, "AUTO LOGIN: mất kết nối, đăng nhập lại tài khoản hiện tại sau {} giây (lần {})", delay, drops);
                tokio::time::sleep(Duration::from_secs(delay)).await;
            }
        }
    }
    c.conn = None;
    let later = finished_all && c.later;
    if later {
        finished_all = false;
        lg!(c.log, "UPLEVEL: còn nhân vật phải đợi lượt của ngày mai, tài khoản chưa xong (bấm Chạy tiếp vào hôm sau)");
    }
    if finished_all {
        lg!(c.log, "AUTO NVHN: đã xử lý hết toàn bộ tài khoản và nhân vật, dừng worker.");
        let marker = c.log.dir.join("worker.done");
        match hub::mark_done(&c.log.dir, c.legs()) {
            Ok(()) => lg!(c.log, "AUTO NVHN: đã tạo marker hoàn tất {}", marker.display()),
            Err(e) => lg!(c.log, "AUTO NVHN: không thể tạo marker hoàn tất: {}", e),
        }
    }
    c.stat_edit(|st| {
        st.phase = if finished_all { Phase::Done } else if later { Phase::Stopped } else { Phase::Failed };
        st.ended_at = hub::epoch();
        st.cur = None;
        st.stage.clear();
        st.objective.clear();
        st.progress = None;
    });
    let (fin, skipped, bin, bout) = c.stats;
    lg!(c.log, "RUST STATS: frames_parsed={} frames_skipped={} bytes_in={} bytes_out={}", fin, skipped, bin, bout);
    finished_all
}

impl Client {
    /// Fold the connection's counters into the account totals (and zero them).
    fn absorb_stats(&mut self) {
        if let Some(conn) = self.conn.as_mut() {
            let k = &mut conn.codec;
            self.stats.0 += std::mem::take(&mut k.frames_in);
            self.stats.1 += std::mem::take(&mut k.frames_skipped);
            self.stats.2 += std::mem::take(&mut k.bytes_in);
            self.stats.3 += std::mem::take(&mut k.bytes_out);
        }
    }

    /// Up to the character list a lost socket counts as a failed login (`retryLogin`).
    async fn login<T>(&mut self, fut_ms: u64, what: &str, pred: impl Fn(&Client) -> Option<T>) -> Res<T> {
        let dl = Instant::now() + Duration::from_millis(fut_ms);
        loop {
            if let Some(v) = pred(self) {
                return Ok(v);
            }
            if Instant::now() >= dl {
                return Err(Stop::ConnectFailed(format!("quá {} giây chờ {}", fut_ms / 1000, what)));
            }
            self.g.sig &= !SIG_ANY;
            match self.pump(dl, SIG_ANY).await {
                Err(Stop::Disc(e)) => return Err(Stop::ConnectFailed(e)),
                r => r?,
            };
        }
    }

    /// `AccountAutoManager.loginCurrentAccount()` through to the bot loop.
    #[allow(clippy::too_many_arguments)]
    async fn session<F: Feature>(
        &mut self,
        bot: &mut F,
        names: &mut Option<Vec<String>>,
        ci: &mut usize,
        idx: usize,
        total: usize,
        fails: &mut u32,
        drops: &mut u32,
    ) -> Res<()> {
        self.conn = None;
        self.reset_for_login();
        let again = *drops + *fails > 0;
        self.stat_edit(|st| {
            st.phase = if again { Phase::Reconnecting } else { Phase::Connecting };
            st.seen_at = hub::epoch();
        });
        let user = self.acct.username.clone();
        lg!(self.log, "AUTO NVHN: server={}", self.sh.server_label);
        lg!(self.log, "AUTO NVHN: đăng nhập tài khoản {} ({}/{})", user, idx + 1, total);

        // Connect + key exchange within 20 s.
        let stream = match tokio::time::timeout(Duration::from_secs(20), net::open_stream(&self.ep)).await {
            Ok(Ok(s)) => s,
            Ok(Err(e)) => return Err(Stop::ConnectFailed(e.to_string())),
            Err(_) => return Err(Stop::ConnectFailed("quá 20 giây chưa kết nối được".into())),
        };
        self.conn = Some(Conn::new(stream));
        svc::handshake(&mut self.out);
        let key = self.login(20_000, "khóa", |c| c.g.key.clone()).await?;
        self.conn.as_mut().unwrap().codec.install_key(key);

        let random = load_or_make_random(&self.log.dir);
        let pass = self.acct.password.clone();
        svc::login(&mut self.out, &user, &pass, &random);
        self.login(60_000, "phiên bản dữ liệu (-123)", |c| c.g.srv_ver).await?;
        self.sync_data().await?;
        svc::client_ok(&mut self.out);
        let roster = self.login(60_000, "danh sách nhân vật", |c| c.g.roster.clone()).await?;
        *fails = 0;
        self.stat_edit(|st| {
            st.login_fails = 0;
            st.login_error.clear();
        });
        let line: Vec<String> = roster.iter().map(|r| format!("{}:{}:{}", r.name, r.level, r.phai)).collect();
        lg!(self.log, "AUTO ROSTER: chars={}", line.join("|"));
        self.stat_roster(&roster);
        if self.sh.opts.stop_after == StopAfter::Roster {
            return Err(Stop::Finished);
        }

        // onCharacterList(): keep the first roster order for the whole account.
        let list = names.get_or_insert_with(|| roster.iter().map(|r| r.name.clone()).filter(|n| !n.is_empty()).collect());
        let Some(name) = list.get(*ci).cloned() else { return Err(Stop::NextAccount) };
        self.char_index = *ci;
        self.char_total = list.len();
        self.stat_edit(|st| st.cur = st.chars.iter().position(|c| c.name == name));
        if !roster.iter().any(|r| r.name == name) {
            lg!(self.log, "AUTO NVHN: nhân vật {} không còn trong danh sách server", name);
            self.stat_note("không còn trong danh sách server", false);
            return Err(Stop::NextChar);
        }
        self.switching = false;
        lg!(self.log, "AUTO NVHN: chọn nhân vật {}", name);
        svc::select_char(&mut self.out, &name);

        self.wait_until("vào game", 60_000, |c| c.game_ready && c.g.in_game).await?;
        if self.g.name != name {
            return Err(Stop::Disc("nhân vật vào game không khớp tên đang chờ".into()));
        }
        *drops = 0;
        self.stat_edit(|st| st.phase = Phase::Running);
        self.stat_sync();
        self.sleep(50).await?;
        if let Some((u, secs)) = self.sh.opts.kill_after.clone() {
            if u == user && self.kill_once {
                self.kill_once = false;
                self.kill_at = Some(Instant::now() + Duration::from_secs(secs));
            }
        }
        let g = &self.g;
        lg!(
            self.log,
            "UPLEVEL GAME READY name={} level={} class={} task={} map={} yen={} xu={} luong={}",
            g.name,
            g.level,
            g.class_id,
            g.ctask_id,
            g.map_id,
            g.yen,
            g.xu,
            g.luong
        );
        if self.sh.opts.stop_after == StopAfter::Game {
            return Err(Stop::Finished);
        }
        if let Some((done, why)) = bot.enter(self) {
            lg!(self.log, "UPLEVEL: {} — {}", name, why);
            self.stat_note(&why, done);
            return Err(Stop::NextChar);
        }
        self.set_auto(true);
        self.bot_loop(bot).await
    }

    /// `Code.run()`: the bot's step, the common upkeep, 100 ms.
    async fn bot_loop<F: Feature>(&mut self, bot: &mut F) -> Res<()> {
        let mut state = (String::new(), 0u64, 0u64);
        let mut status = (0i32, -1i32, 0u64);
        loop {
            let stage = bot.stage();
            self.stat_edit_quiet(|st| st.stage = stage.to_string());
            // Progress line: every 5 s when it changed, else every 30 s.
            let now = self.now();
            if now - state.1 >= 5000 {
                state.1 = now;
                let l = self.state_line();
                if l != state.0 || now - state.2 >= 30_000 {
                    lg!(self.log, "UPLEVEL STATE [{}] {}", stage, l);
                    state.2 = now;
                    state.0 = l;
                }
            }
            if (self.g.level, self.g.ctask_id) != (status.0, status.1) || now - status.2 >= 60_000 {
                status = (self.g.level, self.g.ctask_id, now);
                self.status_line();
            }
            if bot.tick(self).await? {
                let g = &self.g;
                lg!(self.log, "UPLEVEL DONE name={} level={} task={}", g.name, g.level, g.ctask_id);
                self.stat_note("đã xong lộ trình", true);
                return Err(Stop::NextChar);
            }
            if self.g.hp > 0 {
                self.common_tick().await?;
            }
            self.sleep(100).await?;
        }
    }

    fn state_line(&self) -> String {
        let g = &self.g;
        let d = g.d();
        let (cur, need) = self.exp_now();
        let mob = g.mob_focus.and_then(|id| g.mob_idx(id as i32)).map(|i| d.mob_name(g.mobs[i].tpl as i32)).unwrap_or("-");
        let (ix, n, m) = g.main.as_ref().map(|t| (t.index, t.count, t.max())).unwrap_or((-1, 0, 0));
        format!(
            "name={} level={} exp={}/{} totalExp={} map={} zone={} hp={}/{} mob={} drops={} task={}:{} progress={}/{}",
            g.name,
            g.level,
            cur,
            need,
            g.exp,
            g.map_id,
            g.zone_id,
            g.hp,
            g.max_hp,
            mob,
            g.items.len(),
            g.ctask_id,
            ix,
            n,
            m
        )
    }

    /// `UplevelStatus`: the line the Python monitor reads.
    fn status_line(&mut self) {
        let g = &self.g;
        let (cur, need) = self.exp_now();
        let ix = g.main.as_ref().map(|t| t.index).unwrap_or(-1);
        let l = format!(
            "UPLEVEL STATUS ts={} acc={} name={} level={} exp={}/{} bag={}/{} luong={} xu={} yen={} map={} task={}:{}",
            hub::epoch(),
            self.acct.username,
            g.name,
            g.level,
            cur,
            need,
            g.free_slots(),
            g.bag.len(),
            g.luong,
            g.xu,
            g.yen,
            g.map_id,
            g.ctask_id,
            ix
        );
        self.log.line(&l);
    }

    /// Exp inside the current level, and what the level needs.
    fn exp_now(&self) -> (i64, i64) {
        let g = &self.g;
        let d = g.d();
        (g.exp - d.exp_sum(g.level - 1), d.exps.get(g.level.max(0) as usize).copied().unwrap_or(0))
    }

    /// Version handshake (`Controller.java:3411-3606`). The client alone decides
    /// whether to download: with a matching cache it goes straight to `clientOk`.
    async fn sync_data(&mut self) -> Res<()> {
        let sv = self.g.srv_ver.unwrap();
        let sh = self.sh.clone();
        // Later accounts wait here while the first one downloads.
        let mut slot = sh.data.cur.lock().await;
        if let Some(d) = slot.as_ref().filter(|d| d.ver == sv) {
            self.g.data = Some(d.clone());
            return Ok(());
        }
        let mut blobs: [Option<Vec<u8>>; 4] = std::array::from_fn(|k| sh.data.cache.load(k, sv[k]));
        let need: Vec<usize> = (0..4).filter(|k| blobs[*k].is_none()).collect();
        for &k in &need {
            svc::update_blob(&mut self.out, k);
        }
        if !need.is_empty() {
            let want = need.clone();
            self.login(120_000, "dữ liệu game", move |c| want.iter().all(|k| c.g.blobs[*k].is_some()).then_some(())).await?;
            for &k in &need {
                let b = self.g.blobs[k].take().unwrap();
                lg!(self.log, "GET UPDATE_{} {} bytes", kind_name(k).to_uppercase(), b.len());
                if b.first().map(|v| *v as i8) != Some(sv[k]) {
                    return Err(Stop::ConnectFailed(format!("{} version lệch", kind_name(k))));
                }
                sh.data.cache.store(k, sv[k], &b);
                blobs[k] = Some(b);
            }
        }
        let d = GameData::parse(&blobs.map(|b| b.unwrap())).map_err(|_| Stop::ConnectFailed("không parse được dữ liệu game".into()))?;
        let d = Arc::new(d);
        *slot = Some(d.clone());
        self.g.data = Some(d);
        Ok(())
    }

    /// React to what the packet handlers reported.
    pub fn process_events(&mut self) {
        for ev in std::mem::take(&mut self.g.events) {
            match ev {
                Ev::Alert(text) => self.on_alert(&text),
                Ev::NpcChat { tpl, text } => {
                    lg!(self.log, "UPLEVEL NPC{}: [{}]", tpl, text.replace(['\r', '\n'], " "));
                }
                Ev::MapLoaded => {
                    if !self.routing || self.route_target == self.g.map_id {
                        self.game_ready = true;
                    }
                }
                Ev::MainTask => {
                    let l = match &self.g.main {
                        Some(t) => format!(
                            "UPLEVEL TASK {}:{} [{}] {} {}/{}",
                            self.g.ctask_id,
                            t.index,
                            t.name,
                            t.subs.get(t.index.max(0) as usize).map(|s| s.as_str()).unwrap_or(""),
                            t.count,
                            t.max()
                        ),
                        None => format!("UPLEVEL TASK: xong nhiệm vụ, ctaskId={}", self.g.ctask_id),
                    };
                    self.log.line(&l);
                }
            }
        }
    }

    /// cmd -26 (`Controller.java:217-265`).
    fn on_alert(&mut self, text: &str) {
        let flat = text.replace(['\r', '\n'], " ");
        if self.switching {
            // onServerMessage(): any dialog before a character is chosen = login refused.
            self.pending = Some(Stop::ConnectFailed(format!("đăng nhập không thành công: {}", flat)));
            return;
        }
        lg!(self.log, "AUTO SERVER: [{}]", flat);
        if text.starts_with("Bạn chỉ có thể vào lại game sau ") {
            self.pending = Some(Stop::Disc(flat));
            return;
        }
        // The original wording, and the one this server sends.
        let refused = text == "Bạn chưa thể đi đến khu vực này.Hãy hoàn thành nhiệm vụ trước."
            || text.starts_with("Bạn chưa thể đến khu vực này");
        if self.walk_edge.is_some() && refused {
            self.area_refused = true;
        }
        if self.g.wait_map
            && (refused
                || text == "Cửa này vẫn chưa được mở."
                || text == "Cửa này chỉ chứa được tối đa 2 người."
                || text == "Khu vực này đã đầy."
                || text.starts_with("Số nhóm của khu vực này"))
        {
            self.routing = false;
            self.g.wait_map = false;
            self.g.sig |= SIG_MAP;
        }
    }

    // ------------------------------------------------------------------
    // Dashboard
    // ------------------------------------------------------------------

    pub fn stat_edit(&mut self, f: impl FnOnce(&mut hub::AcctStat)) {
        let mut st = self.stat.lock().unwrap();
        f(&mut st);
        st.rev = hub::next_rev();
    }

    fn stat_edit_quiet(&mut self, f: impl FnOnce(&mut hub::AcctStat)) {
        f(&mut self.stat.lock().unwrap());
    }

    /// Copy what the dashboard shows out of the game state (every 2 s from `pump`).
    pub fn stat_sync(&mut self) {
        if !self.g.in_game || self.g.data.is_none() {
            return;
        }
        let (exp, exp_need) = self.exp_now();
        let now = hub::epoch();
        let g = &self.g;
        let mut st = self.stat.lock().unwrap();
        let moved = (st.level, st.task, st.map_id, st.exp) != (g.level, g.ctask_id, g.map_id, exp);
        if moved {
            st.progress_at = now;
        }
        let char_moved = st.cur.and_then(|i| st.chars.get(i)).map(|c| (c.level, c.task) != (g.level, g.ctask_id)).unwrap_or(false);
        st.seen_at = now;
        st.level = g.level;
        st.exp = exp;
        st.exp_need = exp_need;
        st.map_id = g.map_id;
        st.map_name = g.map_name.clone();
        st.zone = g.zone_id;
        st.task = g.ctask_id;
        let t = g.main.as_ref();
        st.step = t.map(|t| t.index).unwrap_or(-1);
        st.objective = t.and_then(|t| t.subs.get(t.index.max(0) as usize)).cloned().unwrap_or_default();
        st.progress = t.filter(|t| t.max() > 0).map(|t| (t.count, t.max()));
        (st.hp, st.max_hp) = (g.hp, g.max_hp);
        (st.bag_free, st.bag_total) = (g.free_slots(), g.bag.len() as i32);
        (st.yen, st.xu, st.luong) = (g.yen, g.xu, g.luong);
        if char_moved {
            let phai = g.d().classes.get(g.class_id as usize).map(|c| c.name.clone()).unwrap_or_default();
            if let Some(c) = st.cur.and_then(|i| st.chars.get_mut(i)) {
                (c.level, c.task, c.phai, c.updated) = (g.level, g.ctask_id, phai, now);
            }
            hub::save_chars(&self.log.dir, &st.chars);
        }
        st.rev = hub::next_rev();
    }

    /// Merge the server's roster into the saved characters, in roster order.
    fn stat_roster(&mut self, roster: &[RosterChar]) {
        let dir = self.log.dir.clone();
        self.stat_edit(|st| {
            let old = std::mem::take(&mut st.chars);
            st.chars = roster
                .iter()
                .map(|r| {
                    let mut c = old.iter().find(|o| o.name == r.name).cloned().unwrap_or(hub::CharStat { task: -1, ..Default::default() });
                    c.name = r.name.clone();
                    c.level = r.level;
                    c.phai = r.phai.clone();
                    c
                })
                .collect();
            hub::save_chars(&dir, &st.chars);
        });
    }

    /// Why the current character was left.
    pub fn stat_note(&mut self, note: &str, done: bool) {
        let dir = self.log.dir.clone();
        let note: String = note.chars().take(160).collect();
        self.stat_edit(|st| {
            if let Some(c) = st.cur.and_then(|i| st.chars.get_mut(i)) {
                c.note = note;
                c.done = done;
                c.updated = hub::epoch();
                hub::save_chars(&dir, &st.chars);
            }
        });
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn login_retry_backs_off_to_a_minute() {
        assert_eq!([1, 2, 6, 7, 500].map(login_delay), [10, 20, 60, 60, 60]);
    }

    #[test]
    fn random_id_is_stable_per_directory() {
        let d = std::env::temp_dir().join(format!("nso-upl-rnd-{}", std::process::id()));
        std::fs::create_dir_all(&d).unwrap();
        let a = load_or_make_random(&d);
        assert!(a.len() == 12 && a.bytes().all(|b| b.is_ascii_digit()));
        assert_eq!(a, load_or_make_random(&d));
        let _ = std::fs::remove_dir_all(&d);
    }
}
