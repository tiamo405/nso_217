//! Farming after the daily tasks. Not in the NVHN Java bot: the behaviour of the
//! `uplevelvdmq` and `uplevelnlsk` runtimes (`uplevelvdmq/src/VdmqFarm.java`,
//! `uplevelnlsk/src/NlskFarm.java`), rewritten on top of this crate's `Auto` port.
//!
//! Who farms: the **last account of each worker** ("luồng"), once all its characters
//! finished their daily tasks, on its highest-level character. It never stops by
//! itself (like the Java runtimes); a stop from the web, the watchdog or the "run again
//! every N hours" schedule ends it.
//!
//! Each tick (as `VdmqFarm.tick` / `NlskFarm.tick`):
//! 1. dead → back to town (`revive`);
//! 2. bag clean-up from `delllllllllll.txt` (sell, like AutoPrepareNvhn), at start, every
//!    10 minutes and as soon as fewer than 5 slots are free (at most once a minute);
//! 3. "Không nhận kinh nghiệm" (`noexp.rs`): always on with the web option, otherwise on
//!    from level 71 and off below (both Java farms); a level crossing while farming
//!    walks back to Làng Tone to change it;
//! 4. optional (`--farm-buy`): Mặt nạ Jiraiya 613 / Konan 614 (Goosho shop 32, 45 lượng)
//!    and Thiên nhãn phù 538 (effect 40, Goosho shop 14, 30 lượng), at Làng Tone;
//! 5. reach the map: VĐMQ = Làng Tone → Kamakura (NPC 5) → the menu entry whose caption
//!    contains "ma quỷ" (read from the server's cmd 63 menu, never a blind index) → map
//!    139; NLSK = the normal route to the chosen map (53 Động Tamatamo by default);
//! 6. on the map: pick up, then attack normal mobs (`Auto.fieldAB(-1, MOB_NORMAL)`).
//!    VĐMQ only hits mobs of level 60..69 (the lv85 #181 of map 139 is left alone).
//!    NLSK changes zone (NPC 13) when the zone holds 6+ players (to the least crowded
//!    zone with 1..5 players, see `crowd_pick`), or when the bag's farm items did not
//!    grow for 10 minutes (cooldown 20 s, at most 40 changes an hour).
//! 7. potions already in the bag are drunk below 50% HP / MP (the Java farms' settings),
//!    unless the web's "Bơm HP/MP" settings are on (then `common_tick` drinks, `potion.rs` buys).
//!
//! Pickup: the farm's item list (`item-vdmq.txt` / `item-nlsk.txt` at the repo root,
//! `;`-separated ids) on top of the game's own rules (yên, potions, event items); never
//! an item that is on the delete list.
//!
//! Differences from the Java farms, on purpose: no box clean-up through Kamakura's "Mở
//! rương" (the NVHN preparation already empties the box of the same ids each day), no
//! mask expiry query (cmd 42 is not parsed here: an expired mask the server leaves on
//! the character is not rebought), and the NLSK crowd check reads the zone list (cmd 36)
//! instead of counting the characters on screen.

use std::path::Path;

use crate::auto::{AutoKind, Client, Res, Stop};
use crate::config::Farm;
use crate::extras::fold;
use crate::game::{Mob, SIG_ZONES};
use crate::hub::{self, Phase};
use crate::lg;
use crate::noexp::{self, TONE_MAP};
use crate::svc;

pub const VDMQ_MAP: i32 = 139;
const KAMAKURA: i32 = 5;
/// Goosho at Làng Tone (menu: Cửa hàng | Quầy sách | Thời trang | Gia tộc).
const GOOSHO: i32 = 26;
const MASK_MALE: i32 = 613;
const MASK_FEMALE: i32 = 614;
const PHU_ID: i32 = 538;
/// Effect of Thiên nhãn phù (id 40, 5 h; measured live by uplevelvdmq).
const PHU_EFFECT: i8 = 40;
const SHOP_FASHION: i8 = 32;
const SHOP_STORE: i8 = 14;
const MASK_PRICE: i32 = 45;
const PHU_PRICE: i32 = 30;
const RETRY_MS: u64 = 10 * 60 * 1000;
/// VdmqFarm.ITEMS, used when `item-vdmq.txt` is missing.
pub const VDMQ_ITEMS: [i32; 8] = [455, 456, 454, 575, 573, 577, 574, 778];
/// NLSK zone change rules (NlskFarm defaults).
const CROWD_LIMIT: i32 = 6;
const STALL_MS: u64 = 10 * 60 * 1000;
const HOP_COOLDOWN_MS: u64 = 20_000;
const HOPS_PER_HOUR: usize = 40;

/// `;`/`,`/blank separated ids; anything else is skipped.
pub fn parse_ids(content: &str) -> Vec<i32> {
    let mut out = Vec::new();
    for p in content.split(|c: char| c == ';' || c == ',' || c.is_whitespace()) {
        if let Ok(v) = p.trim().parse::<i32>() {
            if v >= 0 && !out.contains(&v) {
                out.push(v);
            }
        }
    }
    out
}

/// Zone to leave a crowded one for: the least crowded among those with 1..CROWD_LIMIT-1
/// players. Not an empty one: measured live on map 53 (2026-12-19), an empty zone holds
/// ~110 mobs with uncleared elites among them, and `Auto` keeps away from every mob near
/// an elite (Char.fieldFC off), so it finds nothing to hit and hops on at once.
pub fn crowd_pick(zones: &[i8], cur: i32) -> Option<i32> {
    (0..zones.len() as i32)
        .filter(|z| *z != cur)
        .filter(|z| (1..CROWD_LIMIT).contains(&(zones[*z as usize] as i32)))
        .min_by_key(|z| zones[*z as usize])
}

/// The farm's item list: `item-vdmq.txt` / `item-nlsk.txt` at the repo root.
pub fn item_file(root: &Path, mode: Farm) -> std::path::PathBuf {
    root.join(if mode == Farm::Vdmq { "item-vdmq.txt" } else { "item-nlsk.txt" })
}

pub fn item_list(root: &Path, mode: Farm) -> Vec<i32> {
    match std::fs::read_to_string(item_file(root, mode)) {
        Ok(c) => parse_ids(&c),
        Err(_) if mode == Farm::Vdmq => VDMQ_ITEMS.to_vec(),
        Err(_) => Vec::new(),
    }
}

/// Per account; survives the logins of one farm (the server-side states it caches do too).
pub struct FarmState {
    pub mode: Farm,
    /// This account farms once its daily tasks are done (last account of its worker).
    pub after: bool,
    /// Its daily tasks were already done (`worker.done`): farm right away.
    pub direct: bool,
    /// Farming now (filters below apply).
    pub active: bool,
    /// On the farm map now.
    pub in_map: bool,
    pub map: i32,
    pub min_lv: i32,
    pub max_lv: i32,
    pub items: Vec<i32>,
    pub del: Vec<i32>,
    start: Option<Vec<(i32, i32)>>,
    // --- per session ---
    init: bool,
    noexp: Option<bool>,
    noexp_retry: u64,
    mask_retry: u64,
    phu_retry: u64,
    clean_at: u64,
    clean_last: u64,
    menu_at: u64,
    entered_at: u64,
    crowd_at: u64,
    hop: Option<(String, u32)>,
    hops: Vec<u64>,
    total: i32,
    total_at: u64,
    attack_seen: u64,
    progress_at: u64,
    diag_at: u64,
    route_log: u64,
    stat_at: u64,
    potion_hp: u64,
    potion_mp: u64,
    crowd: i32,
}

impl Default for FarmState {
    fn default() -> Self {
        FarmState {
            mode: Farm::Off,
            after: false,
            direct: false,
            active: false,
            in_map: false,
            map: 0,
            min_lv: 0,
            max_lv: 999,
            items: Vec::new(),
            del: Vec::new(),
            start: None,
            init: false,
            noexp: None,
            noexp_retry: 0,
            mask_retry: 0,
            phu_retry: 0,
            clean_at: 0,
            clean_last: 0,
            menu_at: 0,
            entered_at: 0,
            crowd_at: 0,
            hop: None,
            hops: Vec::new(),
            total: -1,
            total_at: 0,
            attack_seen: 0,
            progress_at: 0,
            diag_at: 0,
            route_log: 0,
            stat_at: 0,
            potion_hp: 0,
            potion_mp: 0,
            crowd: -1,
        }
    }
}

impl FarmState {
    /// `VdmqFarm.skipMob` as a filter: on the farm map, only the level range.
    pub fn mob_ok(&self, m: &Mob) -> bool {
        !self.active || !self.in_map || (self.min_lv..=self.max_lv).contains(&(m.level as i32))
    }

    /// `VdmqFarm.wantPick` + "never pick what is deleted again". `None` = game rules.
    pub fn pick(&self, tpl: i16) -> Option<bool> {
        if !self.active {
            return None;
        }
        let id = tpl as i32;
        if self.items.contains(&id) {
            Some(true)
        } else if self.del.contains(&id) {
            Some(false)
        } else {
            None
        }
    }

    pub fn label(&self) -> String {
        match self.mode {
            Farm::Vdmq => format!("farm VĐMQ map {}", VDMQ_MAP),
            Farm::Nlsk => format!("farm NLSK map {}", self.map),
            Farm::Off => String::new(),
        }
    }
}

/// Play the farm until it cannot log in any more. Called by `flow::run_account`.
pub async fn run(c: &mut Client, idx: usize, total: usize) {
    let mode = c.sh.opts.farm;
    c.farm.mode = mode;
    c.farm.map = if mode == Farm::Vdmq { VDMQ_MAP } else { c.sh.opts.farm_map };
    (c.farm.min_lv, c.farm.max_lv) = if mode == Farm::Vdmq { (60, 69) } else { (0, 999) };
    c.farm.items = item_list(&c.sh.opts.root, mode);
    c.farm.del = c.sh.del_ids.clone().unwrap_or_default();
    // Never delete what the farm is for, nor the mask / talisman it buys.
    let keep: Vec<i32> = c.farm.items.iter().copied().chain([MASK_MALE, MASK_FEMALE, PHU_ID]).collect();
    c.farm.del.retain(|id| !keep.contains(id));
    c.farm.active = true;
    lg!(
        c.log,
        "RUST FARM: tài khoản cuối của luồng, bắt đầu {} (nhân vật level cao nhất), nhặt {} id: {:?}",
        c.farm.label(),
        c.farm.items.len(),
        c.farm.items
    );
    let key = mode.key().to_string();
    c.stat_edit(|st| {
        st.farm = key;
        st.phase = Phase::Running;
    });
    let mut names: Option<Vec<String>> = None;
    let mut ci = 0usize;
    let mut connect_retry = 0u32;
    let mut disc_retry = 0u32;
    loop {
        let stop = match c.session(&mut names, &mut ci, idx, total, &mut connect_retry, &mut disc_retry).await {
            Ok(()) => Stop::NextAccount,
            Err(s) => s,
        };
        c.conn = None;
        match stop {
            Stop::ConnectFailed(e) => {
                // As the Java farms (AccountAutoManager): retry for ever, 10 s, 20 s … 60 s.
                connect_retry += 1;
                let secs = (10 * connect_retry as u64).min(60);
                lg!(c.log, "RUST FARM: kết nối thất bại, thử lại sau {} giây (lần {}). [{}]", secs, connect_retry, e);
                tokio::time::sleep(std::time::Duration::from_secs(secs)).await;
            }
            Stop::Disc(e) => {
                c.stat_edit(|st| {
                    st.disconnects += 1;
                    st.phase = Phase::Reconnecting;
                });
                lg!(c.log, "AUTO LOGIN SOCKET CLOSED: {}", e);
                disc_retry += 1;
                let ms = (5000 * disc_retry as u64).min(30_000);
                lg!(c.log, "RUST FARM: mất kết nối, đăng nhập lại sau {} giây (lần {})", ms / 1000, disc_retry);
                tokio::time::sleep(std::time::Duration::from_millis(ms)).await;
            }
            Stop::Finished => {
                lg!(c.log, "RUST FARM: dừng theo --stop-after");
                break;
            }
            Stop::NextChar | Stop::NextAccount => {
                lg!(c.log, "RUST FARM: không vào được nhân vật để farm, dừng farm");
                break;
            }
        }
    }
    c.farm.active = false;
    c.farm.in_map = false;
}

impl Client {
    /// After login, instead of the daily tasks (`flow::session_inner`).
    pub(crate) async fn farm_session(&mut self) -> Res<()> {
        let f = &mut self.farm;
        f.init = false;
        f.in_map = false;
        f.entered_at = 0;
        f.hop = None;
        f.menu_at = 0;
        f.clean_at = 0;
        lg!(self.log, "RUST FARM: {} nhân vật {} level={} map={}", self.farm.label(), self.g.name, self.g.level, self.g.map_id);
        self.auto_base_init();
        self.set_auto(AutoKind::Farm);
        self.auto_loop().await
    }

    fn farm_items_now(&self) -> Vec<(i32, i32)> {
        self.farm
            .items
            .iter()
            .map(|&id| (id, self.g.bag.iter().flatten().filter(|i| i.tpl as i32 == id).map(|i| i.qty).sum()))
            .collect()
    }

    fn farm_start_file(&self) -> std::path::PathBuf {
        self.log.dir.join("farm-start.tsv")
    }

    /// Counts when this farm started, for "+N" on the web: kept in `farm-start.tsv` so a
    /// relogin or a resumed run keeps it; a new farm after the daily tasks starts over.
    fn farm_baseline(&mut self) {
        if self.farm.start.is_some() || self.g.bag.is_empty() {
            return;
        }
        let path = self.farm_start_file();
        if self.farm.direct {
            if let Ok(c) = std::fs::read_to_string(&path) {
                let v: Vec<(i32, i32)> = c
                    .lines()
                    .filter_map(|l| l.split_once('\t'))
                    .filter_map(|(a, b)| Some((a.trim().parse().ok()?, b.trim().parse().ok()?)))
                    .collect();
                if !v.is_empty() {
                    self.farm.start = Some(v);
                    return;
                }
            }
        }
        let now = self.farm_items_now();
        let body: String = now.iter().map(|(a, b)| format!("{}\t{}\n", a, b)).collect();
        let tmp = path.with_extension("tmp");
        if std::fs::write(&tmp, body).is_ok() {
            let _ = std::fs::rename(&tmp, &path);
        }
        lg!(self.log, "RUST FARM: mốc vật phẩm lúc bắt đầu: {}", self.farm_items_text());
        self.farm.start = Some(now);
    }

    fn farm_items_text(&self) -> String {
        let d = self.g.data.clone();
        self.farm_items_now()
            .iter()
            .map(|(id, n)| {
                let name = d.as_ref().and_then(|d| d.item_names.get(*id as usize).cloned()).unwrap_or_default();
                format!("{}({})={}", id, name, n)
            })
            .collect::<Vec<_>>()
            .join(", ")
    }

    fn farm_stat(&mut self) {
        let now = self.farm_items_now();
        let start = self.farm.start.clone().unwrap_or_default();
        let rows: Vec<(i32, i32, i32)> =
            now.iter().map(|&(id, n)| (id, n, start.iter().find(|s| s.0 == id).map(|s| s.1).unwrap_or(n))).collect();
        let changed = self.stat.lock().unwrap().farm_items != rows;
        if changed {
            self.stat_edit(|st| st.farm_items = rows);
        }
    }

    /// What "Không nhận kinh nghiệm" should be while farming (`None` = leave it alone).
    fn farm_noexp_want(&self) -> Option<bool> {
        let o = &self.sh.opts;
        if o.no_exp {
            Some(true)
        } else if o.farm_noexp_level > 0 {
            Some(self.g.level >= o.farm_noexp_level)
        } else {
            None
        }
    }

    /// One tick of the farm (`VdmqFarm.tick` / `NlskFarm.tick`).
    pub(crate) async fn farm_tick(&mut self) -> Res<()> {
        let now = self.now();
        let target = self.farm.map;
        self.farm.in_map = self.g.map_id == target;
        if self.g.hp <= 0 {
            self.farm.in_map = false;
            self.farm.entered_at = 0;
            return self.revive().await;
        }
        if !self.farm.init {
            self.farm.init = true;
            self.auto_ppoint = true;
            self.auto_spoint = true;
            self.select_level_skill();
            let lv = (self.g.level / 10 * 10).clamp(10, 50);
            self.food_level = lv;
            self.is_afood = true;
            self.auto_buy_food = true;
            self.farm_baseline();
            self.farm_stat();
        }
        if now >= self.farm.stat_at {
            self.farm.stat_at = now + 5000;
            self.farm_stat();
        }
        self.farm_potions(now);
        // Bag clean-up (VdmqClean.tick).
        let free = self.g.free_slots();
        if self.sh.opts.delete_items
            && (self.farm.clean_last == 0 || now >= self.farm.clean_at || (free < 5 && now - self.farm.clean_last >= 60_000))
        {
            self.farm.clean_last = now;
            self.farm.clean_at = now + RETRY_MS;
            self.farm_clean_bag().await?;
            return Ok(());
        }
        // "Không nhận kinh nghiệm".
        if let Some(want) = self.farm_noexp_want() {
            if self.farm.noexp.is_none() {
                let (saved, at) = self.noexp_saved();
                if !noexp::needs_check(&saved, at, want, hub::game_day()) {
                    self.farm.noexp = if saved == "na" { None } else { Some(saved == "on") };
                    if saved == "na" {
                        self.farm.noexp_retry = now + 6 * 3600 * 1000;
                    }
                }
            }
            if self.farm.noexp != Some(want) && now >= self.farm.noexp_retry {
                if self.farm.in_map {
                    lg!(self.log, "RUST FARM: level={} cần đổi Không nhận kinh nghiệm -> về Làng Tone", self.g.level);
                }
                self.farm.in_map = false;
                self.farm.entered_at = 0;
                let got = self.ensure_noexp(want).await?;
                let now = self.now();
                self.farm.noexp = got;
                if got.is_none() {
                    // No such feature on this server (or no answer): look again much later.
                    self.farm.noexp_retry = now + 6 * 3600 * 1000;
                } else if got != Some(want) {
                    self.farm.noexp_retry = now + RETRY_MS;
                }
                return Ok(());
            }
        }
        // Lãnh dược between 18:00 and 06:00 (lanh.rs).
        if self.lanh_needed(true) {
            self.farm.in_map = false;
            self.farm.entered_at = 0;
            if !self.ensure_lanh().await? {
                return Ok(());
            }
        }
        self.restock_potions().await?;
        if self.sh.opts.farm_buy {
            if !self.farm_mask().await? || !self.farm_phu().await? {
                return Ok(());
            }
        }
        if !self.farm.in_map {
            self.farm.entered_at = 0;
            return self.farm_enter().await;
        }
        if self.farm.entered_at == 0 {
            self.farm.entered_at = now;
            self.farm.crowd_at = now + 3000;
            self.farm.total_at = now;
            lg!(self.log, "RUST FARM: vào map {} ({}) khu {}", self.g.map_id, self.g.map_name, self.g.zone_id);
        }
        if self.farm.mode == Farm::Nlsk && self.farm_zone_rules(now).await? {
            return Ok(());
        }
        if now >= self.farm.diag_at {
            self.farm.diag_at = now + 60_000;
            lg!(
                self.log,
                "RUST FARM STATUS: level={} exp={} khu={} ({} người) hp={}/{} mp={}/{} lượng={} ôTrống={} đồ=[{}] quái={} hiệu ứng=[{}]",
                self.g.level,
                self.g.exp,
                self.g.zone_id,
                self.farm.crowd,
                self.g.hp,
                self.g.max_hp,
                self.g.mp,
                self.g.max_mp,
                self.g.luong,
                free,
                self.farm_items_text(),
                self.farm_mobs_text(),
                self.effects_text()
            );
            if free <= 2 {
                lg!(self.log, "RUST FARM: CẢNH BÁO hành trang còn {} ô sau khi đã xóa đồ -> chỉ nhặt thêm vào chồng đã có", free);
            }
        }
        // VdmqFarm: bot.fieldAC(-1) then bot.fieldAB(-1, MOB_NORMAL).
        self.pick_items().await?;
        self.attack(-1, 1).await?;
        // Attacks count as progress for the watchdog (exp no longer moves with no-exp on).
        let a = self.last_attack();
        if a != self.farm.attack_seen && now >= self.farm.progress_at {
            self.farm.attack_seen = a;
            self.farm.progress_at = now + 30_000;
            self.stat_edit(|st| st.progress_at = hub::epoch());
        }
        Ok(())
    }

    /// The Java farm runtimes drink the potions already in the bag below 50% HP / MP
    /// (the game's own auto settings there; the NVHN worker has them off).
    fn farm_potions(&mut self, now: u64) {
        if self.g.status_me == 14 || self.g.status_me == 5 || self.g.hp <= 0 {
            return;
        }
        // The web's "Bơm HP/MP" (opts.auto_hp / auto_mp) drinks in `common_tick` instead.
        if self.sh.opts.auto_hp.is_none() && now - self.farm.potion_hp > 2000 && self.g.hp < self.g.max_hp / 2 {
            self.farm.potion_hp = now;
            let d = self.g.data.clone();
            let secs = crate::logx::now_secs();
            // Not while the previous HP potion (effect 21) still heals.
            let healing = d.map_or(false, |d| {
                self.g.effs.iter().any(|e| d.effs.get(e.tpl as usize).map(|t| t.id == 21).unwrap_or(false) && e.len - secs.wrapping_sub(e.start) >= 2)
            });
            if !healing {
                self.use_potion(16);
            }
        }
        if self.sh.opts.auto_mp.is_none() && now - self.farm.potion_mp > 500 && self.g.mp < self.g.max_mp / 2 {
            self.farm.potion_mp = now;
            self.use_potion(17);
        }
    }

    /// Mobs alive here grouped by template, with levels (to check the map's mobs in the log).
    fn farm_mobs_text(&self) -> String {
        let mut v: Vec<(i16, u8, u8, u32)> = Vec::new();
        for m in self.g.mobs.iter().filter(|m| m.hp > 0) {
            match v.iter_mut().find(|e| e.0 == m.tpl) {
                Some(e) => {
                    e.1 = e.1.min(m.level);
                    e.2 = e.2.max(m.level);
                    e.3 += 1;
                }
                None => v.push((m.tpl, m.level, m.level, 1)),
            }
        }
        let d = self.g.data.clone();
        v.iter()
            .take(8)
            .map(|(t, a, b, n)| {
                let name = d.as_ref().map(|d| d.mob_name(*t as i32).to_string()).unwrap_or_default();
                if a == b {
                    format!("#{} {} lv{} x{}", t, name, a, n)
                } else {
                    format!("#{} {} lv{}-{} x{}", t, name, a, b, n)
                }
            })
            .collect::<Vec<_>>()
            .join(", ")
    }

    /// NLSK zone changes. `true` = busy changing zone this tick.
    async fn farm_zone_rules(&mut self, now: u64) -> Res<bool> {
        if let Some((why, tries)) = self.farm.hop.clone() {
            let z0 = self.g.zone_id;
            self.change_zone(z0).await?;
            if self.g.zone_id != z0 || tries >= 3 || self.g.map_id != self.farm.map {
                if self.g.zone_id != z0 {
                    lg!(self.log, "RUST FARM: đổi khu {} -> {} ({})", z0, self.g.zone_id, why);
                }
                self.farm.hop = None;
                self.farm.hops.push(self.now());
                self.farm.total_at = self.now();
                self.farm.crowd_at = self.now() + 5000;
            } else {
                self.farm.hop = Some((why, tries + 1));
            }
            return Ok(true);
        }
        self.farm.hops.retain(|t| now - *t < 3600 * 1000);
        let can_hop = self.farm.hops.len() < HOPS_PER_HOUR && self.farm.hops.last().map_or(true, |t| now - *t >= HOP_COOLDOWN_MS);
        // Crowd: the zone list says how many players each zone holds. It is read at the
        // zone marker (NPC 13), as `Auto.fieldAB(int)` does: opening it away from the marker
        // is the Java bot's on-purpose death (`Auto.fieldAH`), the server kills the character.
        if now >= self.farm.crowd_at {
            self.farm.crowd_at = now + 5 * 60_000;
            if let Some(n) = self.g.npc_nearest(13).map(|i| self.g.npcs[i]).filter(|n| n.status != 15) {
                let (nx, ny) = (n.x as i32, n.y as i32);
                if (nx - self.g.x).abs() > 22 || (ny - self.g.y).abs() > 22 {
                    self.move_to(nx, ny).await?;
                    self.sleep(20).await?;
                }
                self.g.zones.clear();
                svc::open_ui_zone(&mut self.out);
                self.wait_sig(SIG_ZONES, 2000).await?;
                let here = self.g.zones.get(self.g.zone_id as usize).map(|v| *v as i32).unwrap_or(-1);
                self.farm.crowd = here;
                if here >= CROWD_LIMIT && can_hop {
                    let cur = self.g.zone_id;
                    let pick = crowd_pick(&self.g.zones, cur);
                    if let Some(pick) = pick {
                        lg!(
                            self.log,
                            "RUST FARM: khu {} đông {} người -> đổi sang khu {} ({} người)",
                            cur,
                            here,
                            pick,
                            self.g.zones[pick as usize]
                        );
                        svc::request_change_zone(&mut self.out, pick, -1);
                        self.wait_map().await?;
                        self.farm.hops.push(self.now());
                        self.farm.total_at = self.now();
                        return Ok(true);
                    }
                }
            }
        }
        // Stall: the farm items in the bag did not grow for 10 minutes.
        let total: i32 = self.farm_items_now().iter().map(|x| x.1).sum();
        if total != self.farm.total {
            self.farm.total = total;
            self.farm.total_at = now;
        } else if now - self.farm.total_at > STALL_MS && can_hop {
            self.farm.total_at = now;
            self.farm.hop = Some((format!("{} phút không nhặt thêm được gì", STALL_MS / 60_000), 0));
            return Ok(true);
        }
        Ok(false)
    }

    /// Reach the farm map.
    async fn farm_enter(&mut self) -> Res<()> {
        let now = self.now();
        if self.farm.mode == Farm::Nlsk {
            if now >= self.farm.route_log {
                self.farm.route_log = now + 10_000;
                lg!(self.log, "RUST FARM: đi map {} từ map {}", self.farm.map, self.g.map_id);
            }
            return self.go(self.farm.map).await;
        }
        // VĐMQ: Làng Tone -> Kamakura -> "Vùng Đất Ma Quỷ".
        if self.g.map_id != TONE_MAP {
            if now >= self.farm.route_log {
                self.farm.route_log = now + 10_000;
                lg!(self.log, "RUST FARM: đi Làng Tone từ map {}", self.g.map_id);
            }
            return self.go(TONE_MAP).await;
        }
        if now - self.farm.menu_at < 5000 {
            return Ok(());
        }
        self.farm.menu_at = now;
        let seq = self.menu_seq;
        self.menu_entries.clear();
        if !self.npc_open(KAMAKURA).await? {
            lg!(self.log, "RUST FARM: không thấy Kamakura ở Làng Tone, thử lại sau 5 giây");
            return Ok(());
        }
        self.poll_until(4000, |c| c.menu_seq > seq).await?;
        let entries = self.menu_entries.clone();
        let Some(idx) = entries.iter().position(|e| fold(e).contains("ma quy")) else {
            lg!(
                self.log,
                "RUST FARM: Kamakura không có mục Vùng Đất Ma Quỷ, menu=[{}], thử lại sau 5 giây",
                entries.iter().enumerate().map(|(i, e)| format!("{}:{}", i, e)).collect::<Vec<_>>().join(" | ")
            );
            return Ok(());
        };
        lg!(self.log, "RUST FARM: Kamakura chọn {}:{}", idx, entries[idx]);
        svc::menu(&mut self.out, 0, KAMAKURA, idx as i32, 0);
        let ok = self.poll_until(6000, |c| c.g.map_id == VDMQ_MAP).await?;
        if !ok {
            lg!(self.log, "RUST FARM: chưa vào được map {}, đang ở map {}", VDMQ_MAP, self.g.map_id);
        }
        Ok(())
    }

    /// Sell the bag items of `delllllllllll.txt` (VdmqClean / AutoPrepareNvhn).
    async fn farm_clean_bag(&mut self) -> Res<()> {
        let ids = self.farm.del.clone();
        let mut sold = 0;
        let mut i = self.g.bag.len();
        while i > 0 {
            i -= 1;
            let Some(it) = self.g.bag.get(i).copied().flatten() else { continue };
            if !ids.contains(&(it.tpl as i32)) {
                continue;
            }
            lg!(self.log, "RUST FARM CLEAN: Del đồ item id={} bagIndex={} quantity={} locked={}", it.tpl, i, it.qty, it.lock);
            svc::sale_item(&mut self.out, i as i32, it.qty);
            if self.poll_until(1500, |c| c.g.bag.get(i).map(|s| s.is_none()).unwrap_or(true)).await? {
                sold += 1;
            } else {
                lg!(self.log, "RUST FARM CLEAN: server không cho xóa item id={}", it.tpl);
            }
        }
        if sold > 0 || self.g.free_slots() < 5 {
            lg!(self.log, "RUST FARM CLEAN: đã xóa {} món, còn {} ô trống", sold, self.g.free_slots());
        }
        Ok(())
    }

    fn mask_id(&self) -> i32 {
        match self.g.data.as_ref().and_then(|d| d.item(MASK_MALE as i16)) {
            Some(t) if t.gender == self.g.gender => MASK_MALE,
            Some(_) => MASK_FEMALE,
            None if self.g.gender == 1 => MASK_MALE,
            None => MASK_FEMALE,
        }
    }

    fn phu_active(&self) -> bool {
        let Some(d) = self.g.data.as_ref() else { return false };
        let secs = crate::logx::now_secs();
        self.g.effs.iter().any(|e| d.effs.get(e.tpl as usize).map(|t| t.id == PHU_EFFECT).unwrap_or(false) && e.len - secs.wrapping_sub(e.start) > 0)
    }

    /// Wear the mask (`VdmqFarm.MASK.ensure`). `true` = ready or skipped for now.
    async fn farm_mask(&mut self) -> Res<bool> {
        let id = self.mask_id();
        if self.g.body_find(id).is_some() || self.now() < self.farm.mask_retry {
            return Ok(true);
        }
        self.farm_buy_use("MASK", id, SHOP_FASHION, MASK_PRICE, |c| c.g.body_find(id).is_some()).await
    }

    /// Thiên nhãn phù (`VdmqFarm.PHU.ensure`).
    async fn farm_phu(&mut self) -> Res<bool> {
        if self.phu_active() || self.now() < self.farm.phu_retry {
            return Ok(true);
        }
        self.farm_buy_use("PHU", PHU_ID, SHOP_STORE, PHU_PRICE, |c| c.phu_active()).await
    }

    /// Bag has it → use; otherwise buy at Goosho (Làng Tone) then use. `false` = on the way.
    async fn farm_buy_use(&mut self, tag: &str, id: i32, shop: i8, price: i32, done: impl Fn(&Client) -> bool) -> Res<bool> {
        let retry = |c: &mut Client, ms: u64| {
            let at = c.now() + ms;
            if tag == "MASK" {
                c.farm.mask_retry = at;
            } else {
                c.farm.phu_retry = at;
            }
        };
        if self.g.bag_find(id).is_none() {
            if self.g.luong < price {
                lg!(self.log, "RUST FARM {}: hết lượng ({} < {}), bỏ qua mua, 10 phút sau xem lại", tag, self.g.luong, price);
                retry(self, RETRY_MS);
                return Ok(true);
            }
            if self.g.map_id != TONE_MAP {
                let now = self.now();
                if now >= self.farm.route_log {
                    self.farm.route_log = now + 10_000;
                    lg!(self.log, "RUST FARM {}: đi Làng Tone mua id={}", tag, id);
                }
                self.go(TONE_MAP).await?;
                return Ok(false);
            }
            self.g.shop = None;
            if !self.npc_menu(GOOSHO, 0, 0).await? {
                lg!(self.log, "RUST FARM {}: không thấy Goosho (npc {}) ở Làng Tone, thử lại sau 10 phút", tag, GOOSHO);
                retry(self, RETRY_MS);
                return Ok(true);
            }
            svc::request_item(&mut self.out, shop as i32);
            self.poll_until(5000, |c| matches!(&c.g.shop, Some((t, _)) if *t == shop)).await?;
            let found = match &self.g.shop {
                Some((t, v)) if *t == shop => v.iter().find(|e| e.1 as i32 == id).copied(),
                _ => None,
            };
            let Some((idx, _)) = found else {
                lg!(self.log, "RUST FARM {}: shop {} của Goosho không có id={} (đã tải={}), thử lại sau 10 phút", tag, shop, id, self.g.shop.is_some());
                retry(self, RETRY_MS);
                return Ok(true);
            };
            lg!(self.log, "RUST FARM {}: mua id={} shop={} index={} giá~{} lượng={}", tag, id, shop, idx, price, self.g.luong);
            svc::buy_item(&mut self.out, shop as i32, idx as i32, 1);
            if !self.poll_until(5000, |c| c.g.bag_find(id).is_some()).await? {
                lg!(self.log, "RUST FARM {}: mua xong chưa thấy trong túi id={}, thử lại sau 1 phút", tag, id);
                retry(self, 60_000);
                return Ok(true);
            }
        }
        let Some(bi) = self.g.bag_find(id) else { return Ok(true) };
        lg!(self.log, "RUST FARM {}: dùng id={} bagIndex={}", tag, id, bi);
        svc::use_item(&mut self.out, bi as i32);
        if self.poll_until(8000, |c| done(c)).await? {
            lg!(self.log, "RUST FARM {}: đã dùng id={} lượng={}", tag, id, self.g.luong);
        } else {
            // e.g. "Vui lòng chờ hết hiệu lực nhãn phù": the old one is still on.
            lg!(self.log, "RUST FARM {}: dùng id={} chưa thấy hiệu lực, thử lại sau 10 phút", tag, id);
            retry(self, RETRY_MS);
        }
        Ok(true)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn item_files() {
        assert_eq!(parse_ids("481;482;831;666;667;668"), vec![481, 482, 831, 666, 667, 668]);
        assert_eq!(parse_ids(" 1; 2,3\n4;;x;2;-5"), vec![1, 2, 3, 4]);
        let root = Path::new(env!("CARGO_MANIFEST_DIR")).join("../..");
        if root.join("item-nlsk.txt").is_file() {
            assert!(!item_list(&root, Farm::Nlsk).is_empty());
        }
        // VĐMQ always has a list (Java constant when the file is missing).
        assert!(!item_list(Path::new("/nonexistent"), Farm::Vdmq).is_empty());
        assert!(item_list(Path::new("/nonexistent"), Farm::Nlsk).is_empty());
    }

    #[test]
    fn crowded_zone_goes_to_a_busy_but_not_full_one() {
        assert_eq!(crowd_pick(&[19, 0, 3, 7, 2, 0], 0), Some(4));
        assert_eq!(crowd_pick(&[19, 0, 0, 7], 0), None);
        assert_eq!(crowd_pick(&[2, 9], 1), Some(0));
    }

    #[test]
    fn filters_only_while_farming() {
        let m = Mob {
            id: 1,
            tpl: 181,
            hp: 10,
            max_hp: 10,
            x: 0,
            y: 0,
            xf: 0,
            yf: 0,
            status: 5,
            level_boss: 0,
            is_boss: false,
            level: 85,
            fire: false,
            ice: false,
            wind: false,
        };
        let mut f = FarmState { min_lv: 60, max_lv: 69, items: vec![455], del: vec![40, 455], ..Default::default() };
        assert!(f.mob_ok(&m));
        assert_eq!(f.pick(455), None);
        f.active = true;
        f.in_map = true;
        assert!(!f.mob_ok(&m));
        assert!(f.mob_ok(&Mob { level: 64, ..m }));
        assert_eq!(f.pick(455), Some(true));
        assert_eq!(f.pick(40), Some(false));
        assert_eq!(f.pick(7), None);
    }
}
