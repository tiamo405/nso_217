//! The per-account client (socket + state + outgoing queue) and the `Auto` base
//! behaviour: waiting, moving, map travel, zone change, target selection, attack
//! and item pickup.
//!
//! Sources: `optimized-runtime/overrides/Auto.java`, `src/Char.java:10068-10142`,
//! `optimized-runtime/overrides/TileMap.java:1234-1607`, `src/Code.java:426-931`.
//! Java `Thread.sleep` / `LockGame.wait` become `pump` calls: while waiting, this
//! task reads and applies incoming packets.

use std::sync::Arc;
use std::time::Duration;
use tokio::time::Instant;

use crate::config::{Account, Opts};
use crate::data::DataSlot;
use crate::game::{self, dist, Game, Persist, SIG_MAIN, SIG_MAP, SIG_PICK, SIG_POT, SIG_SKILL, SIG_ZONES};
use crate::logx::Logger;
use crate::net::{Conn, Endpoint};
use crate::proto::Out;
use crate::route::{self, Hop, RouteCtx};
use crate::skill;
use crate::svc;
use crate::tilemap::{Grid, MapStore};

/// Why the current session ended.
#[derive(Debug)]
pub enum Stop {
    /// Socket closed or protocol stalled: reconnect the same character.
    Disc(String),
    ConnectFailed(String),
    /// Current character is done or unusable: move to the next one.
    NextChar,
    NextAccount,
    /// A `--stop-after` milestone was reached.
    Finished,
}
pub type Res<T> = Result<T, Stop>;

/// Immutable things every account shares.
pub struct Shared {
    pub opts: Opts,
    pub ep: Endpoint,
    pub server_label: String,
    pub maps: Arc<MapStore>,
    pub data: DataSlot,
    /// `delllllllllll.txt`, the ids the bag clean-up sells.
    pub del_ids: Vec<i32>,
}

/// Which drops to walk to (`Code.fieldAA(ItemTemplate)`); each program sets its own.
pub type PickFn = fn(&Client, i16) -> bool;

pub struct Client {
    pub sh: Arc<Shared>,
    pub acct: Account,
    pub log: Logger,
    /// This account's way to the server (the worker's proxy, if any).
    pub ep: Endpoint,
    /// Live status for the web dashboard and the saved task counters.
    pub stat: crate::hub::Stat,
    pub conn: Option<Conn>,
    pub out: Out,
    pub g: Game,
    pub ps: Persist,
    t0: Instant,
    pub pending: Option<Stop>,

    // --- AccountAutoManager ---
    pub switching: bool,
    pub game_ready: bool,
    pub char_index: usize,
    pub char_total: usize,
    pub kill_at: Option<Instant>,
    pub kill_once: bool,
    /// frames parsed, frames skipped, bytes in, bytes out (all sessions).
    pub stats: (u64, u64, u64, u64),

    // --- Code / Char settings (defaults from RecordStore.defaultV7ProSetting) ---
    pub pick: PickFn,
    /// Quest item to pick up as well (`Auto.fieldAC(id)`), -1 = none.
    pub pick_id: i32,
    /// Off: only `pick_id` and yên are picked up (leg 49 → 6x, by level).
    pub loot: bool,
    /// Eat food of this level when the effect is gone (`Char.isAFood`), 0 = never.
    pub food_level: i32,
    /// `Char.isAHP` / `isAMP`: use a potion below N percent.
    pub hp_pct: Option<i32>,
    pub mp_pct: Option<i32>,
    /// `Char.fieldFG` / `fieldFH`: spend potential / skill points.
    pub spend_points: bool,
    /// In a map the character must not leave (hidden boss maps): no zone change, no death on purpose.
    pub hold_map: bool,
    /// Hunting a Tà Thú (`Auto instanceof TaThu`): it lives in every fifth zone, and drops never
    /// keep us from looking in the next one.
    pub boss_zones: bool,
    /// Yên that buying potions must leave for food.
    pub reserve_yen: i32,
    /// When to look at the daily check-in again (`checkin.rs`).
    pub checkin_at: u64,
    /// A character was left for tomorrow (daily limit): the account is not finished.
    pub later: bool,
    next_char_update: Instant,
    last_food_log: u64,
    /// When to report a server-set position the way `Char.update()` does.
    pos_report_at: Option<Instant>,
    pos_reported_once: bool,

    // --- Not in Java: waypoints the server refused for this character ---
    /// Walking edges `(from, to)` the route search goes around; see `route::find_raw_avoiding`.
    pub blocked: Vec<(i32, i32)>,
    /// Edge of the waypoint being entered, while its answer is awaited.
    pub walk_edge: Option<(i32, i32)>,
    /// The server answered that edge with its main-story refusal.
    pub area_refused: bool,
    /// Last time a failed `go()` was logged (one line per 30 s).
    route_fail_log: Option<Instant>,
    /// Target map of the last on-purpose death (see `go`): one per trip.
    ts_target: Option<i32>,
    /// `go()` calls in a row that did not get there.
    pub route_fails: u32,
    /// `As35.stuckRoute` / `routeRelogins`: the route that fails and the logins spent on it.
    pub stuck: ((i32, i32), u32),
    /// Route search without the village / school teleports.
    pub no_tp: (bool, bool),
    /// Quest step last asked about at an NPC (task, index), and when.
    pub asked: ((i32, i32), u64),
    /// Last time per key (`Uplevel35.logEvery`).
    said: Vec<(&'static str, u64)>,

    // --- Auto base ---
    /// `Auto.fieldAC`: zone the auto last asked for.
    pub zone_target: i32,
    /// Zones with nothing left for us: map, zone, until when `change_zone` goes elsewhere first.
    dry_zones: Vec<(i32, i32, u64)>,
    zone_hops: u32,
    /// `Auto.fieldAK`.
    pub auto_is_human: bool,
    t_attack: u64,
    t_zone: u64,
    t_mp: u64,
    t_hp: u64,
    #[allow(dead_code)]
    prev_x: i32,
    #[allow(dead_code)]
    prev_y: i32,
    /// `TileMap.fieldBE` / `fieldBD`.
    pub routing: bool,
    pub route_target: i32,

    pub stat_at: Instant,
}

const CLOCK_BASE: u64 = 1_000_000_000_000;

/// Row of `name` in the menu the server sent; without it the client's own row, which comes after
/// the server's rows in a cmd 40 menu (`Controller.java:1637`).
fn travel_row(list: &[String], appended: bool, name: &str, row: i32) -> i32 {
    let want = crate::text::fold(name);
    match list.iter().position(|s| crate::text::fold(s) == want) {
        Some(i) => i as i32,
        None if appended => list.len() as i32 + row,
        None => row,
    }
}

#[cfg(test)]
#[test]
fn travel_rows() {
    let v = |s: &[&str]| s.iter().map(|s| s.to_string()).collect::<Vec<_>>();
    assert_eq!(travel_row(&v(&["Nói chuyện", "Làng Kojin", "Làng Oshin"]), false, "Làng Oshin", 7), 2);
    assert_eq!(travel_row(&v(&["Sự kiện"]), true, "Làng Oshin", 7), 8);
    assert_eq!(travel_row(&[], false, "Làng Oshin", 7), 7, "no answer: as Java");
}

/// Players a zone holds.
pub const FULL_ZONE: i8 = 20;
/// shortcut: how long crystals take to come back is not measured; set it from a live log.
const DRY_MS: u64 = 120_000;

/// `Char.fieldFD`: least crowded zone other than `cur`; equals are taken from `base` on. Last
/// resorts: the zone that just `refused` us, full ones, then dry ones, the longest dry first.
fn quietest_zone(zones: &[i8], cur: i32, refused: Option<i32>, base: i32, dry: impl Fn(i32) -> u64) -> Option<i32> {
    let n = zones.len() as i32;
    (0..n).filter(|z| *z != cur).min_by_key(|z| {
        let load = zones[*z as usize];
        (refused == Some(*z), load >= FULL_ZONE, dry(*z), load, (z - base).rem_euclid(n))
    })
}

impl Client {
    pub fn new(sh: Arc<Shared>, acct: Account, log: Logger) -> Client {
        let g = Game::new(sh.maps.clone(), sh.opts.request_mob_tpl);
        Client {
            ep: sh.ep.clone(),
            stat: crate::hub::new_stat(&acct.username),
            sh,
            acct,
            log,
            conn: None,
            out: Out::default(),
            g,
            ps: Persist::default(),
            t0: Instant::now(),
            pending: None,
            switching: true,
            game_ready: false,
            char_index: 0,
            char_total: 0,
            kill_at: None,
            kill_once: true,
            stats: (0, 0, 0, 0),
            pick: |_, _| false,
            pick_id: -1,
            loot: true,
            stuck: ((-1, -1), 0),
            no_tp: (false, false),
            asked: ((-1, -1), 0),
            said: Vec::new(),
            food_level: 0,
            hp_pct: None,
            mp_pct: None,
            spend_points: true,
            hold_map: false,
            boss_zones: false,
            reserve_yen: crate::upkeep::RESERVE_YEN,
            checkin_at: 0,
            later: false,
            next_char_update: Instant::now(),
            last_food_log: 0,
            pos_report_at: None,
            pos_reported_once: false,
            blocked: Vec::new(),
            walk_edge: None,
            area_refused: false,
            route_fail_log: None,
            ts_target: None,
            route_fails: 0,
            zone_target: -1,
            dry_zones: Vec::new(),
            zone_hops: 0,
            auto_is_human: true,
            t_attack: 0,
            t_zone: 0,
            t_mp: 0,
            t_hp: 0,
            prev_x: 0,
            prev_y: 0,
            routing: false,
            route_target: -1,
            stat_at: Instant::now(),
        }
    }

    /// Fresh per-login state, like a Java worker that just selected a character.
    pub fn reset_for_login(&mut self) {
        self.g = Game::new(self.sh.maps.clone(), self.sh.opts.request_mob_tpl);
        self.out = Out::default();
        self.pending = None;
        self.switching = true;
        self.game_ready = false;
        self.hold_map = false;
        self.boss_zones = false;
        self.reserve_yen = crate::upkeep::RESERVE_YEN;
        self.checkin_at = 0;
        self.route_fails = 0;
        self.pick_id = -1;
        self.loot = true;
        self.routing = false;
        self.route_target = -1;
        self.zone_target = -1;
        self.kill_at = None;
        self.pos_report_at = None;
    }

    /// Class this account takes at level 10: its own CSV column, else the common choice.
    pub fn phai(&self) -> i32 {
        self.acct.phai.unwrap_or(self.sh.opts.phai)
    }

    /// Parts of the road this account plays now (`config::LEGS` bits).
    pub fn legs(&self) -> u8 {
        self.stat.lock().unwrap().legs
    }

    /// Client clock in ms (stands in for `System.currentTimeMillis()`).
    pub fn now(&self) -> u64 {
        CLOCK_BASE + self.t0.elapsed().as_millis() as u64
    }

    /// `Code.fieldAB != null`: the bot is driving.
    pub fn set_auto(&mut self, on: bool) {
        self.g.auto_active = on;
    }

    // ------------------------------------------------------------------
    // Waiting and I/O
    // ------------------------------------------------------------------

    pub async fn flush(&mut self) -> Res<()> {
        if self.out.is_empty() {
            return Ok(());
        }
        if self.sh.opts.trace {
            self.trace_out();
        }
        match self.conn.as_mut() {
            Some(c) => c.flush(&mut self.out).await.map_err(|e| Stop::Disc(e.to_string())),
            None => {
                self.out.b.clear();
                Err(Stop::Disc("chưa kết nối".into()))
            }
        }
    }

    fn trace_out(&mut self) {
        let mut i = 0;
        let mut s = String::from("TRACE >>");
        while i + 3 <= self.out.b.len() {
            let cmd = self.out.b[i] as i8;
            let n = u16::from_be_bytes([self.out.b[i + 1], self.out.b[i + 2]]) as usize;
            if matches!(cmd, -28 | -29 | -30) && n >= 1 {
                s.push_str(&format!(" {}/{}({})", cmd, self.out.b[i + 3] as i8, n));
            } else {
                s.push_str(&format!(" {}({})", cmd, n));
            }
            i += 3 + n;
        }
        self.log.line(&s);
    }

    /// Read and apply packets until `until`, or until one of the `mask` signals fires.
    pub async fn pump(&mut self, until: Instant, mask: u32) -> Res<bool> {
        self.flush().await?;
        loop {
            if let Some(s) = self.pending.take() {
                return Err(s);
            }
            if mask != 0 && self.g.sig & mask != 0 {
                return Ok(true);
            }
            if Instant::now() >= self.stat_at {
                self.stat_at = Instant::now() + Duration::from_secs(2);
                self.stat_sync();
            }
            self.char_update();
            if !self.out.is_empty() {
                self.flush().await?;
            }
            let mut dl = until;
            if self.g.in_game && self.next_char_update < dl {
                dl = self.next_char_update;
            }
            if let Some(t) = self.pos_report_at {
                if t < dl {
                    dl = t;
                }
            }
            if let Some(k) = self.kill_at {
                if Instant::now() >= k {
                    self.kill_at = None;
                    lg!(self.log, "TEST: đóng socket theo --kill-after");
                    if let Some(c) = self.conn.as_mut() {
                        c.shutdown().await;
                    }
                } else if k < dl {
                    dl = k;
                }
            }
            let Some(conn) = self.conn.as_mut() else {
                return Err(Stop::Disc("chưa kết nối".into()));
            };
            match conn.next(dl, &game::wanted).await {
                Ok(Some(cmd)) => {
                    self.on_frame(cmd);
                    self.flush().await?;
                }
                Ok(None) => {
                    if Instant::now() >= until {
                        return Ok(false);
                    }
                }
                Err(e) => return Err(Stop::Disc(e.to_string())),
            }
        }
    }

    fn on_frame(&mut self, cmd: i8) {
        let Client { conn, g, out, ps, .. } = self;
        let payload = &conn.as_ref().unwrap().codec.payload;
        if self.sh.opts.trace {
            let mut s = if matches!(cmd, -28 | -30) && !payload.is_empty() {
                format!("TRACE << {}/{}({})", cmd, payload[0] as i8, payload.len())
            } else {
                format!("TRACE << {}({})", cmd, payload.len())
            };
            if matches!(cmd, -24 | -26) && payload.len() >= 2 {
                s.push_str(&format!(" [{}]", crate::proto::decode_mutf8(&payload[2..])));
            } else if payload.len() <= 24 && cmd != -27 {
                s.push(' ');
                for b in payload.iter() {
                    s.push_str(&format!("{:02x}", b));
                }
            }
            self.log.line(&s);
        }
        g.handle(cmd, payload, out, ps);
        self.process_events();
    }

    /// `Thread.sleep(ms)`.
    pub async fn sleep(&mut self, ms: u64) -> Res<()> {
        self.pump(Instant::now() + Duration::from_millis(ms), 0).await.map(|_| ())
    }

    /// `LockGame.fieldXX()` style wait: true when notified before the timeout.
    pub async fn wait_sig(&mut self, mask: u32, ms: u64) -> Res<bool> {
        self.g.sig &= !mask;
        self.pump(Instant::now() + Duration::from_millis(ms), mask).await
    }

    /// `LockGame.fieldAO()`: wait up to 2 s for the main task to move on.
    pub async fn wait_main(&mut self) -> Res<bool> {
        self.wait_sig(SIG_MAIN, 2000).await
    }

    /// `TileMap.fieldAF()`: wait up to 10 s for a map change (or its refusal).
    pub async fn wait_map(&mut self) -> Res<bool> {
        self.g.wait_map = true;
        self.wait_sig(SIG_MAP, 10_000).await
    }

    /// Wait until `pred` holds; a stall is treated as a dead connection.
    pub async fn wait_until(&mut self, what: &str, ms: u64, pred: impl Fn(&Client) -> bool) -> Res<()> {
        let dl = Instant::now() + Duration::from_millis(ms);
        loop {
            if pred(self) {
                return Ok(());
            }
            if Instant::now() >= dl {
                return Err(Stop::Disc(format!("quá {} giây chờ {}", ms / 1000, what)));
            }
            self.g.sig &= !game::SIG_ANY;
            self.pump(dl, game::SIG_ANY).await?;
        }
    }

    /// Poll every 100 ms like the Java `while (...) Auto.fieldAA(100L)` loops.
    pub async fn poll_until(&mut self, ms: u64, pred: impl Fn(&Client) -> bool) -> Res<bool> {
        let dl = self.now() + ms;
        while !pred(self) && self.now() < dl {
            self.sleep(100).await?;
        }
        Ok(pred(self))
    }

    /// Part of `Char.update()` the headless client still runs every 10 ticks:
    /// eat when the food effect (type 0) is gone (`Char.java:1298-1321`).
    fn char_update(&mut self) {
        let now = Instant::now();
        // Position report (Char.java:1000-1013, 2362-2367): once the character has
        // stood for about half a second on a spot the server put it on, the Java
        // client sends that position if it was never sent. The very first one of a
        // process goes out at once (`isSendMove` starts true).
        if self.g.pos_set {
            self.g.pos_set = false;
            let wait = if self.pos_reported_once { 600 } else { 0 };
            self.pos_report_at = Some(now + Duration::from_millis(wait));
        }
        if let Some(t) = self.pos_report_at {
            if now >= t {
                self.pos_report_at = None;
                self.pos_reported_once = true;
                if self.g.in_game && self.g.hp > 0 {
                    svc::char_move(&mut self.out, &mut self.ps, self.g.x, self.g.y);
                }
            }
        }
        // Only once the first map is up (GameScr is the current screen in Java).
        if !self.g.in_game || self.g.map_loads == 0 || now < self.next_char_update {
            return;
        }
        self.next_char_update = now + Duration::from_millis(1000);
        if self.food_level > 0 && self.g.status_me != 14 && self.g.status_me != 5 && self.g.hp > 0 && !self.g.has_eff_type(0) {
            if let Some(i) = self.g.food_slot(self.food_level) {
                svc::use_item(&mut self.out, i as i32);
                let t = self.now();
                if t - self.last_food_log >= 10_000 {
                    self.last_food_log = t;
                    lg!(
                        self.log,
                        "AUTO FOOD: hết hiệu ứng, tự dùng thức ăn level={} bagIndex={} map={}",
                        self.food_level,
                        i,
                        self.g.map_id
                    );
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Movement and NPCs
    // ------------------------------------------------------------------

    fn grid(&self) -> Option<Arc<Grid>> {
        self.g.grid.clone()
    }

    /// `Char.fieldAC(x, y)`: no physics, a burst of `charMove` every 50 px, then
    /// the position is set directly. Returns false when already there.
    pub async fn move_to(&mut self, mut x: i32, mut y: i32) -> Res<bool> {
        if x == -1 {
            x = self.g.x;
        }
        if y == -1 {
            y = self.g.y;
        }
        if x == self.g.x && y == self.g.y {
            return Ok(false);
        }
        let Some(grid) = self.grid() else { return Ok(false) };
        let mut steps = 0;
        let mut cx = self.g.x;
        let y5 = if grid.is(x, y - 12, 64) { Grid::snap(y) - 24 } else { y };
        let dir = if x > cx { 50 } else { -50 };
        loop {
            cx += dir;
            if (dir > 0 && cx >= x) || (dir < 0 && cx <= x) {
                break;
            }
            let y6 = grid.step_y(cx, y5);
            svc::char_move(&mut self.out, &mut self.ps, cx, y6);
            steps += 1;
            if steps > 50 {
                self.sleep(200).await?;
            }
        }
        svc::char_move(&mut self.out, &mut self.ps, x, y);
        self.g.x = x;
        self.g.y = y;
        Ok(true)
    }

    /// `Char.fieldAD(x, y)`: move to a standable cell near the point.
    pub async fn move_stand(&mut self, x: i32, y: i32) -> Res<bool> {
        let x = if x == -1 { self.g.x } else { x };
        let y = if y == -1 { self.g.y } else { y };
        let Some(grid) = self.grid() else { return Ok(false) };
        match grid.stand_point(x, y) {
            Some((sx, sy)) => self.move_to(sx, sy).await,
            None => Ok(false),
        }
    }

    /// `Char.fieldAE(x, y)`: stepped move used in maps 114-116.
    async fn move_stepped(&mut self, x: i32, y: i32) -> Res<()> {
        let nx = (x - self.g.x).abs() / 50;
        let mut ny = (y - self.g.y).abs() / 10;
        let mut cx = self.g.x;
        let mut cy = self.g.y;
        if ny < 3 {
            cy = y - 60;
            svc::char_move(&mut self.out, &mut self.ps, self.g.x, cy);
            ny = 3;
        }
        for _ in 0..nx {
            cx += if x > self.g.x { 50 } else { -50 };
            svc::char_move(&mut self.out, &mut self.ps, cx, cy);
        }
        svc::char_move(&mut self.out, &mut self.ps, x, cy);
        for _ in 0..ny {
            cy += if y > self.g.y { 10 } else { -10 };
            svc::char_move(&mut self.out, &mut self.ps, x, cy);
        }
        svc::char_move(&mut self.out, &mut self.ps, x, y);
        self.g.x = x;
        self.g.y = y;
        Ok(())
    }

    /// Within `d` pixels of the point, both ways.
    pub fn near(&self, x: i32, y: i32, d: i32) -> bool {
        (self.g.x - x).abs() <= d && (self.g.y - y).abs() <= d
    }

    /// Stand within 22 px of an NPC and focus it, without talking to it. False = not here.
    pub async fn npc_stand(&mut self, npc: i32) -> Res<bool> {
        let Some(i) = self.g.npc_nearest(npc) else { return Ok(false) };
        let n = self.g.npcs[i];
        if !self.near(n.x as i32, n.y as i32, 22) {
            self.move_to(n.x as i32, n.y as i32).await?;
            self.sleep(50).await?;
        }
        self.g.npc_focus = self.g.npc_nearest(npc);
        Ok(true)
    }

    /// `GameScr.fieldAB(npc, menu, action)`: walk to the NPC, focus it, pick a menu entry.
    pub async fn npc_menu(&mut self, npc: i32, menu: i32, action: i32) -> Res<bool> {
        let Some(i) = self.g.npc_nearest(npc) else { return Ok(false) };
        let n = self.g.npcs[i];
        self.move_to(n.x as i32, n.y as i32).await?;
        self.g.npc_focus = Some(i);
        svc::menu(&mut self.out, 0, npc, menu, action);
        Ok(true)
    }

    /// `npc_menu` for the travel NPCs. Not in Java: with the menu of another NPC still open the
    /// server takes our row as a choice in *that* menu (seen live: a text box instead of the
    /// trip), so this NPC's own menu is opened first (`Service.openMenu`, what a tap on it sends)
    /// and the place is picked by its name.
    async fn teleport(&mut self, npc: i32, menu: i32, action: i32) -> Res<bool> {
        if self.g.menu_npc.is_none_or(|n| n == npc) {
            return self.npc_menu(npc, menu, action).await;
        }
        let old = self.g.menu_npc;
        let mark = self.g.seq.menu;
        if !self.npc_open(npc).await? {
            return Ok(false);
        }
        let answered = self.poll_until(3000, |c| c.g.seq.menu != mark).await?;
        let name = self.g.d().npc_menus[npc as usize].get(menu as usize).and_then(|r| r.first()).cloned().unwrap_or_default();
        let list = if answered { self.g.menu.1.clone() } else { Vec::new() };
        let row = travel_row(&list, self.g.menu.0 == 40, &name, menu);
        lg!(self.log, "RUST MENU: npc={} (menu cũ của npc {:?}) {:?} -> [{}] mục {}", npc, old, list, name, row);
        self.g.menu_npc = None;
        svc::menu(&mut self.out, 0, npc, row, action);
        Ok(true)
    }

    /// `GameScr.fieldAH(npc)`: walk to the NPC, focus it, open its menu.
    pub async fn npc_open(&mut self, npc: i32) -> Res<bool> {
        let Some(i) = self.g.npc_nearest(npc) else { return Ok(false) };
        let n = self.g.npcs[i];
        self.move_to(n.x as i32, n.y as i32).await?;
        self.g.npc_focus = Some(i);
        svc::open_menu(&mut self.out, n.tpl as i32);
        Ok(true)
    }

    // ------------------------------------------------------------------
    // Map travel
    // ------------------------------------------------------------------

    fn route_ctx(&self) -> RouteCtx {
        RouteCtx {
            is_human: self.g.is_human,
            ctask_id: self.g.ctask_id,
            task_map: self.g.task(0).map(|t| t.map_id),
            gh: self.g.gh,
            gi: self.g.gi,
        }
    }

    /// Edges the search leaves out now: refused gates, and teleports while `no_tp` says so.
    fn closed(&self) -> Vec<(i32, i32)> {
        let mut v = self.blocked.clone();
        let (lang, truong) = self.no_tp;
        for a in 0..160 {
            for b in 0..160 {
                if (lang && route::is_lang(a) && route::is_lang(b)) || (truong && route::is_truong(a) && route::is_truong(b)) {
                    v.push((a, b));
                }
            }
        }
        v
    }

    /// True once per `ms` for each key: for the lines and requests that would repeat every step.
    pub fn every(&mut self, key: &'static str, ms: u64) -> bool {
        let now = self.now();
        match self.said.iter_mut().find(|k| k.0 == key) {
            Some(k) if now - k.1 < ms => false,
            Some(k) => {
                k.1 = now;
                true
            }
            None => {
                self.said.push((key, now));
                true
            }
        }
    }

    /// `TileMap.fieldAJ(idx)`: step into waypoint `idx` and ask to change map.
    async fn enter_waypoint(&mut self, idx: usize) -> Res<bool> {
        let Some(w) = self.g.waypoints.get(idx).copied() else { return Ok(false) };
        let Some(grid) = self.grid() else { return Ok(false) };
        let (min_x, min_y, max_x, max_y) = (w[0] as i32, w[1] as i32, w[2] as i32, w[3] as i32);
        let (pxw, pxh) = (grid.pxw, grid.pxh);
        let mut x = min_x;
        let mut y = min_y;
        if min_y != 0 && max_y < pxh - 24 {
            if max_x <= pxw / 2 {
                x = max_x + 12;
                y = max_y;
            } else if min_x >= pxw / 2 {
                x = min_x - 12;
                y = max_y;
            }
        } else if max_y <= pxh / 2 {
            x = (max_x + min_x) / 2;
            y = max_y + 24;
        } else if min_y >= pxh / 2 {
            x = (max_x + min_x) / 2 + 24;
            y = max_y - 48;
        }
        if matches!(self.g.map_id, 114 | 115 | 116) {
            self.move_stepped(x, y).await?;
        } else {
            self.move_to(x, y).await?;
        }
        self.sleep(10).await?;
        svc::request_change_map(&mut self.out);
        Ok(true)
    }

    /// `TileMap.fieldAK(target)`: follow the route hop by hop while each hop lands
    /// on the expected map. Returns whether the target map was reached.
    pub async fn route_to(&mut self, target: i32) -> Res<bool> {
        self.route_target = target;
        let Some(raw) = route::find_raw_avoiding(self.g.map_id, target, &self.route_ctx(), &self.closed()) else {
            return Ok(false);
        };
        self.routing = true;
        let mut to = self.g.map_id;
        let mut i = 1;
        while i < raw.len() && self.routing && to == self.g.map_id {
            let (hop, next) = route::hop(&raw, i);
            to = next;
            match hop {
                Hop::Npc { npc, menu, action } => {
                    self.teleport(npc, menu, action).await?;
                }
                Hop::Walk { from, idx } => {
                    self.area_refused = false;
                    self.walk_edge = Some((from, next));
                    if !self.enter_waypoint(idx).await? {
                        self.walk_edge = None;
                        return Ok(false);
                    }
                }
                Hop::FirstNpc => {
                    if let Some(n) = self.g.npcs.first().copied() {
                        if n.status != 15 {
                            self.move_to(n.x as i32, n.y as i32).await?;
                            self.g.npc_focus = Some(0);
                            svc::request_item(&mut self.out, n.tpl as i32);
                            svc::menu(&mut self.out, 0, n.tpl as i32, 0, 0);
                            svc::get_task(&mut self.out, n.tpl as i32, 0);
                        }
                    }
                }
                Hop::Token | Hop::Broken => return Ok(false),
            }
            if self.g.map_id != to {
                self.wait_map().await?;
                self.sleep(100).await?; // 1000 * CodePhu.fieldAJ(1) / 10
            } else {
                self.sleep(100).await?;
            }
            if let Some(edge) = self.walk_edge.take() {
                self.note_refused(edge);
            }
            i += 1;
        }
        self.routing = false;
        Ok(self.g.map_id == target)
    }

    /// Not in Java. The server refused the waypoint `edge` for main-story reasons and
    /// the character is still on the same map: remember it so the next search leaves
    /// another way. Java retries the same waypoint forever (its only reaction to the
    /// message is to stop waiting, `Controller.java:241`).
    fn note_refused(&mut self, edge: (i32, i32)) {
        if !self.area_refused || self.g.map_id != edge.0 || self.sh.opts.no_reroute || self.blocked.contains(&edge) {
            return;
        }
        self.blocked.push(edge);
        let other = route::find_raw_avoiding(edge.0, self.route_target, &self.route_ctx(), &self.blocked)
            .map(|r| r.get(1).map(|m| (m & 0xFFFF).to_string()).unwrap_or_default());
        lg!(
            self.log,
            "RUST ROUTE: server từ chối cổng map {} → {} (ctaskId={}), bỏ cổng này khi tìm đường; đường khác tới map {}: {}",
            edge.0,
            edge.1,
            self.g.ctask_id,
            self.route_target,
            match other {
                Some(m) => format!("qua map {}", m),
                None => "không có".to_string(),
            }
        );
    }

    /// `Auto.fieldAA(map, -2, -1, -1)`: true once the character stands on `target`.
    pub async fn go(&mut self, target: i32) -> Res<bool> {
        if self.g.map_id == target {
            self.route_fails = 0;
            self.ts_target = None;
            return Ok(true);
        }
        if self.ts_target.is_some_and(|t| t != target) {
            self.ts_target = None;
        }
        let from = self.g.map_id;
        let no_way = route::find_raw_avoiding(from, target, &self.route_ctx(), &self.closed()).is_none();
        if !no_way && self.route_to(target).await? {
            self.route_fail_log = None;
            self.route_fails = 0;
            self.sleep(1).await?;
            return Ok(true);
        }
        self.route_fails += 1;
        // Not in Java (kept from the NVHN port): no way out of this map for this character
        // (main-story gates) → die on purpose, once per trip, to start from the save point.
        if no_way && self.ts_target != Some(target) && self.g.hp > 0 && !self.hold_map && !self.sh.opts.no_ts {
            self.ts_target = Some(target);
            lg!(
                self.log,
                "RUST ROUTE: không có đường map {} → {} (ctaskId={}), tự sát để về điểm lưu",
                from,
                target,
                self.g.ctask_id
            );
            self.zone_refresh().await?;
            return Ok(false);
        }
        // Java is silent here; a route that keeps failing is otherwise invisible.
        if self.route_fail_log.map_or(true, |t| t.elapsed().as_secs() >= 30) {
            self.route_fail_log = Some(Instant::now());
            lg!(
                self.log,
                "RUST ROUTE: chưa tới được map {} từ map {} pos=({},{}) hp={}/{} lần={}",
                target,
                self.g.map_id,
                self.g.x,
                self.g.y,
                self.g.hp,
                self.g.max_hp,
                self.route_fails
            );
        }
        if self.g.map_id == from {
            self.sleep(500).await?;
        }
        Ok(false)
    }

    /// `Auto.fieldAH()`: kill the character. Unlike Java (one try, 5 ms wait), wait for the
    /// death packet: a caller that still sees hp > 0 starts walking and loses 10 s. The server
    /// only counts the fall when the last move is about 1 s old (measured live), and each try
    /// is itself a move, so tries are 1.2 s apart.
    pub async fn zone_refresh(&mut self) -> Res<()> {
        for _ in 0..3 {
            if self.g.bag_find(37).is_none() && self.g.bag_find(35).is_none() {
                if let Some(i) = self.g.npc_nearest(13) {
                    let n = self.g.npcs[i];
                    let (nx, ny) = (n.x as i32, n.y as i32);
                    if (nx - self.g.x).abs() <= 400 && (ny - self.g.y).abs() <= 400 {
                        self.move_to(if nx > 400 { nx - 400 } else { nx + 400 }, ny).await?;
                    }
                }
                svc::open_ui_zone(&mut self.out);
            } else {
                let pxh = self.grid().map(|g| g.pxh).unwrap_or(0);
                self.move_to(self.g.x, pxh).await?;
            }
            let dl = Instant::now() + Duration::from_millis(1200);
            while self.g.hp > 0 && Instant::now() < dl {
                self.sleep(20).await?;
            }
            if self.g.hp <= 0 {
                break;
            }
        }
        Ok(())
    }

    /// `Auto.fieldAB(int zone)`: move to another zone through NPC 13 when the map has one.
    pub async fn change_zone(&mut self, mut cur: i32) -> Res<()> {
        if self.hold_map {
            return Ok(());
        }
        match self.g.npc_nearest(13).map(|i| self.g.npcs[i]) {
            Some(n) if n.status != 15 => {
                let (nx, ny) = (n.x as i32, n.y as i32);
                if (nx - self.g.x).abs() > 22 || (ny - self.g.y).abs() > 22 {
                    self.move_to(nx, ny).await?;
                    return self.sleep(20).await;
                }
            }
            _ => {
                // Without the NPC only a few maps allow it (with a teleport item); the
                // NVHN maps are not among them, so the auto just records the zone.
                self.zone_target = self.g.zone_id;
                self.t_zone = self.now();
                return Ok(());
            }
        }
        if self.now() - self.t_zone < 1 {
            return Ok(());
        }
        svc::open_ui_zone(&mut self.out);
        self.wait_sig(SIG_ZONES, 2000).await?;
        let n = self.g.zones.len() as i32;
        if n == 0 {
            return Ok(());
        }
        if cur < 0 {
            cur = n - 1;
        } else if cur >= n {
            cur = 0;
        }
        // Asked for last time and not let in.
        let refused = Some(self.zone_target).filter(|z| *z != self.g.zone_id);
        let pick = if self.boss_zones {
            let z = (cur / 5 + 1) * 5 % n;
            if refused == Some(z) { (z + 1) % n } else { z }
        } else {
            // `Uplevel49ZoneHop.hopBase`: each character starts looking somewhere else.
            let name = self.g.name.bytes().fold(0u32, |h, b| h.wrapping_mul(31).wrapping_add(b as u32));
            let base = (name.wrapping_add(self.zone_hops.wrapping_mul(7)) % n as u32) as i32;
            self.zone_hops = self.zone_hops.wrapping_add(1);
            let (map, now) = (self.g.map_id, self.now());
            let dry = |z: i32| self.dry_zones.iter().find(|d| (d.0, d.1) == (map, z) && d.2 > now).map_or(0, |d| d.2);
            let Some(z) = quietest_zone(&self.g.zones, cur, refused, base, dry) else { return Ok(()) };
            z
        };
        lg!(self.log, "RUST ZONE: map {} khu {} hết quái, chuyển sang khu {}", self.g.map_id, self.g.zone_id, pick);
        svc::request_change_zone(&mut self.out, pick, -1);
        self.zone_target = pick;
        self.wait_map().await?;
        self.t_zone = self.now();
        self.sleep(20).await
    }

    /// Remember (or forget) that this zone has nothing left for us.
    pub fn mark_zone(&mut self, dry: bool) {
        let (map, zone, now) = (self.g.map_id, self.g.zone_id, self.now());
        self.dry_zones.retain(|d| d.2 > now && (d.0, d.1) != (map, zone));
        if dry {
            self.dry_zones.push((map, zone, now + DRY_MS));
        }
    }

    /// `Auto.fieldAA(int zone)`: ask for one zone, through NPC 13. True once there.
    pub async fn enter_zone(&mut self, zone: i32) -> Res<bool> {
        if self.g.zone_id == zone {
            return Ok(true);
        }
        if !self.npc_stand(13).await? {
            return Ok(false);
        }
        svc::request_change_zone(&mut self.out, zone, -1);
        self.wait_map().await?;
        self.sleep(20).await?;
        Ok(self.g.zone_id == zone)
    }

    // ------------------------------------------------------------------
    // Combat
    // ------------------------------------------------------------------

    /// `Auto.fieldAA(Mob, int)`: is this mob an acceptable target template.
    fn tpl_ok(m: &game::Mob, kill: i32) -> bool {
        if (m.tpl == 202 && m.status == 8) || m.tpl == 224 {
            return false;
        }
        kill < 0 || m.tpl as i32 == kill
    }

    /// `Auto.fieldAC(int levelBoss, int flags)`.
    fn boss_ok(lb: i8, flags: i32) -> bool {
        flags < 0
            || (lb == 0 && flags & 1 > 0)
            || (lb == 1 && flags & 2 > 0)
            || (lb == 2 && flags & 4 > 0)
            || (lb == 3 && flags & 8 > 0)
    }

    /// `Auto.fieldAA(int flags, int x, int y)`: an elite/boss we are not hunting is
    /// within 200x100 of the point. Dead entries are dropped from the list.
    fn elite_near(&mut self, flags: i32, x: i32, y: i32) -> bool {
        if flags >= 4 {
            return false;
        }
        let mut i = 0;
        while i < self.g.special.len() {
            let id = self.g.special[i];
            let m = self.g.mob_idx(id as i32).map(|k| self.g.mobs[k]);
            match m {
                Some(m) if m.level_boss != 0 && m.hp > 0 && m.status != 0 => {
                    let avoid = if m.level_boss == 3 {
                        true
                    } else {
                        !((!m.is_boss || flags & 6 == 6)
                            && (m.level_boss != 1 || flags & 2 != 0)
                            && (m.level_boss != 2 || flags & 4 != 0))
                    };
                    if avoid && (x - m.xf as i32).abs() <= 200 && (y - m.yf as i32).abs() <= 100 {
                        return true;
                    }
                    i += 1;
                }
                _ => {
                    self.g.special.remove(i);
                }
            }
        }
        false
    }

    /// `Auto.fieldAL()`: resting under a type-12 effect.
    fn resting(&self) -> bool {
        self.g.is_human && self.g.hp < self.g.max_hp && self.g.has_eff_type(12)
    }

    /// Shared item filter of `Auto.fieldAJ()` / `Auto.fieldAC(int)`.
    fn pickable(&self, it: &game::ItemMap, strict_slots: bool) -> bool {
        if it.ak {
            return false;
        }
        if self.g.class_id == 1 && it.tpl == 218 {
            return true;
        }
        let Some(t) = self.g.d().item(it.tpl) else { return false };
        let wanted = it.tpl as i32 == self.pick_id || ((self.loot || t.typ == 19) && (self.pick)(self, it.tpl));
        let room = self.g.free_slots() > 2 || (t.up_to_up && self.g.bag_find(it.tpl as i32).is_some());
        if strict_slots {
            wanted && (room || t.typ == 19)
        } else {
            t.typ == 19 || (wanted && room)
        }
    }

    /// `Auto.fieldAJ()`: something worth picking lies within 150 px.
    fn has_pickable(&self) -> bool {
        self.g.items.iter().any(|it| self.pickable(it, false) && dist(self.g.x, self.g.y, it.x_end, it.y_end) < 150)
    }

    /// `Auto.fieldAC(Mob)`: stand at the mob's spawn point and focus it.
    async fn approach(&mut self, m: game::Mob) -> Res<()> {
        let (mut x, mut y) = (m.xf as i32, m.yf as i32);
        if self.g.map_id == 35 {
            match (x, y) {
                (1428, 528) => (x, y) = (1452, 552),
                (1284, 528) => (x, y) = (1308, 552),
                (1836, 648) => (x, y) = (1812, 672),
                _ => {}
            }
        } else if self.g.map_id == 37 {
            match (x, y) {
                (876, 408) | (900, 408) => (x, y) = (900, 432),
                (828, 360) | (852, 360) => (x, y) = (852, 384),
                (924, 624) | (876, 624) => (x, y) = (924, 648),
                (732, 600) | (756, 576) => (x, y) = (756, 600),
                _ => {}
            }
        }
        let (px, py) = (self.g.x, self.g.y);
        if self.move_stand(x, y).await? {
            self.prev_x = px;
            self.prev_y = py;
            self.g.mob_focus = Some(m.id);
            self.sleep(1).await?;
        } else {
            self.g.mob_focus = None;
        }
        Ok(())
    }

    /// `Auto.fieldAO()`.
    async fn next_zone(&mut self) -> Res<()> {
        let z = self.g.zone_id;
        self.change_zone(z).await
    }

    /// `Auto.fieldAA(Char, kill, flags, leader, canChangeZone)`: best target by
    /// (rank, group size) then distance from me to its spawn point.
    async fn find_mob(&mut self, kill: i32, flags: i32) -> Res<Option<game::Mob>> {
        let max_fight = self
            .g
            .auto_skill
            .and_then(|s| self.g.d().skill(s).map(|k| k.max_fight as i32))
            .unwrap_or(1);
        let mut best: Option<game::Mob> = None;
        let mut best_rank = -1;
        let mut best_dist = -1;
        let n = self.g.mobs.len();
        for i in 0..n {
            let m = self.g.mobs[i];
            if !(m.hp > 0 && m.status != 0 && m.status != 1 && Self::tpl_ok(&m, kill) && Self::boss_ok(m.level_boss, flags)) {
                continue;
            }
            if self.elite_near(flags, m.x as i32, m.y as i32) {
                continue;
            }
            let mut group = 0;
            for o in self.g.mobs.iter() {
                if o.hp > 0
                    && o.status != 0
                    && o.status != 1
                    && (o.x as i32 - m.x as i32).abs() <= 100
                    && (o.y as i32 - m.y as i32).abs() <= 50
                {
                    group += 1;
                }
            }
            if group > max_fight {
                group = max_fight;
            }
            let rank = ((m.level_boss as i32) << 4) | (group & 15);
            let d = dist(self.g.x, self.g.y, m.xf as i32, m.yf as i32);
            if rank > best_rank || (rank == best_rank && d < best_dist) {
                best_rank = rank;
                best_dist = d;
                best = Some(m);
            }
        }
        match best {
            Some(m) => {
                self.approach(m).await?;
                Ok(Some(m))
            }
            None => {
                if self.now() - self.t_attack > 1 && (self.boss_zones || !self.has_pickable()) {
                    // Char.fieldFB: nothing left to hit here → try another zone.
                    self.next_zone().await?;
                }
                Ok(None)
            }
        }
    }

    /// `Auto.fieldAB(kill, flags)`: one attack step.
    pub async fn attack(&mut self, kill: i32, flags: i32) -> Res<()> {
        if self.resting() {
            return Ok(());
        }
        let d = self.g.data.clone().expect("game data");
        let mut target = self.g.mob_focus.and_then(|id| self.g.mob_idx(id as i32)).map(|i| self.g.mobs[i]);

        let (mx, my) = (self.g.x, self.g.y);
        let near_me = self.elite_near(flags, mx, my);
        let near_target = match target {
            Some(m) => self.elite_near(flags, m.x as i32, m.y as i32),
            None => false,
        };
        if near_me || near_target {
            self.sleep(300).await?;
            // "Né": Char.fieldFB is on, so the auto asks for another zone and ends the step.
            return self.next_zone().await;
        }

        let stale = match target {
            None => true,
            // Status 1 = dying: Java's Mob.update turns it into 0 after 1.2 s, Rust has no animation so it stays 1.
            Some(m) => {
                m.status <= 1 || m.hp <= 0 || !Self::tpl_ok(&m, kill) || !Self::boss_ok(m.level_boss, flags)
            }
        };
        if stale || self.now() - self.t_attack > 5000 {
            target = self.find_mob(kill, flags).await?;
        }

        // Char.fieldFC: prefer a wanted elite when the flags ask for one.
        if target.map(|m| m.level_boss == 0 && flags & 6 != 0).unwrap_or(true) {
            let (ta, tl) = (flags & 2 != 0, flags & 4 != 0);
            let ids: Vec<i16> = self.g.special.clone();
            for id in ids {
                let Some(m) = self.g.mob_idx(id as i32).map(|i| self.g.mobs[i]) else { continue };
                if m.hp > 0
                    && m.status != 0
                    && m.status != 1
                    && Self::tpl_ok(&m, kill)
                    && ((ta && m.level_boss == 1) || (tl && m.level_boss == 2))
                    && !self.elite_near(flags, m.x as i32, m.y as i32)
                {
                    target = Some(m);
                    self.approach(m).await?;
                    break;
                }
            }
        }

        let Some(main) = self.g.auto_skill else { return Ok(()) };
        let Some(mut sk) = d.skill(main).copied() else { return Ok(()) };
        let now = self.now();

        // Main skill cooling down and Char.isABuff on: look for a buff / support
        // skill worth firing meanwhile (Auto.java:884-930).
        if now - self.g.skill_last(sk.id) < sk.cool as u64 {
            let mut alt = None;
            for &id in self.g.skill_fight.iter() {
                let Some(s) = d.skill(id) else { continue };
                if (now - self.g.skill_last(id)) as i64 >= s.cool as i64 - 300 {
                    let t = &d.skill_tpls[s.tpl as usize];
                    let tid = t.id as i32;
                    if t.typ == 2 {
                        if tid != 31 && tid != skill::STEALTH && (tid != 6 || self.g.is_human) {
                            let secs = (now / 1000) as i32;
                            let active = self.g.effs.iter().any(|e| {
                                let et = d.effs.get(e.tpl as usize);
                                et.map(|et| et.icon == t.icon || (tid == 58 && et.typ == 7)).unwrap_or(false)
                                    && e.len - (secs.wrapping_sub(e.start)) >= 2
                            });
                            if !active {
                                alt = Some(*s);
                                break;
                            }
                        }
                    } else if t.typ == 3 && target.map(|m| m.level_boss == 0 && m.hp > m.max_hp / 2).unwrap_or(false) {
                        if tid != 4 {
                            alt = Some(*s);
                            break;
                        }
                    } else if matches!(tid, 7 | 16 | 25 | 34 | 43) {
                        if let Some(m) = target {
                            if (m.level_boss != 0 || m.hp >= m.max_hp / 2)
                                && ((tid != 7 && tid != 16) || !m.fire)
                                && ((tid != 25 && tid != 34) || m.ice)
                                && (tid != 43 || m.wind)
                            {
                                alt = Some(*s);
                                break;
                            }
                        }
                    }
                }
            }
            if let Some(s) = alt {
                sk = s;
                self.sleep(500).await?;
            }
        }

        let t = &d.skill_tpls[sk.tpl as usize];
        if t.typ == 2 {
            if self.now() - self.g.skill_last(sk.id) >= sk.cool as u64 {
                let now = self.now();
                self.g.set_skill_last(sk.id, now);
                svc::select_skill(&mut self.out, t.id as i32);
                svc::use_skill_my_buff(&mut self.out, self.g.cdir);
            }
        } else {
            let Some(m) = target else { return Ok(()) };
            // The target may have changed while we slept: use its current state.
            let Some(m) = self.g.mob_idx(m.id as i32).map(|i| self.g.mobs[i]) else { return Ok(()) };
            if (kill != -1 && m.tpl as i32 != kill) || !Self::boss_ok(m.level_boss, flags) {
                return Ok(());
            }
            if t.typ == 1 || t.typ == 3 {
                let (tx, ty) = if m.level_boss == 3 { (m.x as i32, m.y as i32) } else { (m.xf as i32, m.yf as i32) };
                // RUST (khác Java `dx+30`/`dy+30`): đứng cách quái quá 20 ngang/20 dọc thì đánh hụt → đi sát vào rồi đánh.
                if (self.g.x - tx).abs() > 20 || (self.g.y - ty).abs() > 20 {
                    self.move_to(tx, ty).await?;
                }
            }
            let mut ids: Vec<i16> = vec![m.id];
            for o in self.g.mobs.iter() {
                if ids.len() as i32 >= sk.max_fight as i32 {
                    break;
                }
                if o.status != 0
                    && o.status != 1
                    && o.id != m.id
                    && (m.xf as i32 - 100..=m.xf as i32 + 100).contains(&(o.xf as i32))
                    && (m.yf as i32 - 50..=m.yf as i32 + 50).contains(&(o.yf as i32))
                    && Self::boss_ok(o.level_boss, flags)
                    && (kill == -1 || o.tpl as i32 == kill)
                {
                    ids.push(o.id);
                }
            }
            if self.now() - self.g.skill_last(sk.id) >= sk.cool as u64 {
                let now = self.now();
                self.g.set_skill_last(sk.id, now);
                svc::select_skill(&mut self.out, t.id as i32);
                svc::attack_mobs(&mut self.out, &ids);
            }
        }
        self.t_attack = self.now();
        Ok(())
    }

    /// `Auto.fieldAC(int)`: walk over nearby drops, ask for each up to four times
    /// (500 ms apart), then return to where we stood.
    pub async fn pick_items(&mut self) -> Res<()> {
        if self.resting() {
            return Ok(());
        }
        let list: Vec<game::ItemMap> = self
            .g
            .items
            .iter()
            .filter(|it| self.pickable(it, true) && dist(self.g.x, self.g.y, it.x_end, it.y_end) < 150)
            .copied()
            .collect();
        if list.is_empty() {
            return Ok(());
        }
        let (x0, y0) = (self.g.x, self.g.y);
        let focus = self.g.mob_focus;
        'outer: for it in list {
            self.sleep(1).await?;
            let gy = self.grid().map(|g| g.ground_near(it.x_end, it.y_end)).unwrap_or(it.y_end);
            self.move_to(it.x_end, gy).await?;
            self.g.item_focus = Some(it.id);
            for _ in 0..4 {
                // Gone from the list = picked up (by me or someone else).
                if !self.g.items.iter().any(|i| i.id == it.id && i.status != 2 && !i.ak) {
                    break;
                }
                svc::pick_item(&mut self.out, it.id as i32);
                // LockGame.lockpick(): returns true only if notified within 1 ms.
                self.g.lock_pick = true;
                let t = self.now();
                self.wait_sig(SIG_PICK, 500).await?;
                if self.now() - t < 1 {
                    break;
                }
                if self.g.hp <= 0 {
                    break 'outer;
                }
            }
            if let Some(i) = self.g.items.iter_mut().find(|i| i.id == it.id) {
                i.ak = true;
            }
        }
        self.sleep(1).await?;
        self.move_to(x0, y0).await?;
        self.g.mob_focus = focus;
        Ok(())
    }

    /// `Auto.fieldAA(boolean)`: after dying, go back to town.
    pub async fn revive(&mut self) -> Res<()> {
        self.sleep(50).await?;
        self.g.special.clear();
        self.g.no_mp = false;
        // CodePhu.fieldAA(): "hồi sinh bằng lượng" is off → return to town.
        // The server refuses for 5 s after the death ("Bạn cần chờ thêm N giây nữa."); Java sends
        // it once and waits 10 s. Repeat it every second until the map changes.
        let t0 = Instant::now();
        let mut n = 0;
        self.g.wait_map = true;
        while self.g.hp <= 0 && n < 15 {
            n += 1;
            svc::return_town_from_dead(&mut self.out);
            if self.wait_sig(SIG_MAP, 1000).await? {
                break;
            }
        }
        self.g.wait_map = false;
        lg!(self.log, "RUST HỒI SINH: map {} hp={} sau {} lần bấm, {} ms", self.g.map_id, self.g.hp, n, t0.elapsed().as_millis());
        self.sleep(50).await
    }

    /// `Char.gameAE(type)`: use the first bag item of that type the level allows.
    pub fn use_potion(&mut self, typ: i8) -> bool {
        let d = self.g.data.clone().expect("game data");
        let lv = self.g.level;
        let o = &self.sh.opts;
        // The kind chosen in the settings first.
        let chosen = if typ == 16 { o.auto_hp } else { o.auto_mp }.and_then(|p| p.usable(lv)).and_then(|id| self.g.bag_find(id));
        let slot = chosen.or_else(|| self.g.bag.iter().position(|s| match s {
            Some(i) => d.item(i.tpl).map(|t| t.typ == typ && t.level as i32 <= lv).unwrap_or(false),
            None => false,
        }));
        match slot {
            Some(i) => {
                svc::use_item(&mut self.out, i as i32);
                true
            }
            None => false,
        }
    }

    /// The part of `Code.run()` that follows the auto's own step (476-687).
    pub async fn common_tick(&mut self) -> Res<()> {
        let d = self.g.data.clone().expect("game data");
        let Some(auto_skill) = self.g.auto_skill else { return Ok(()) };
        if self.g.is_human == self.auto_is_human {
            let same = match (self.g.myskill.and_then(|m| d.skill(m)), d.skill(auto_skill)) {
                (Some(a), Some(b)) => d.skill_tpls[a.tpl as usize].id == d.skill_tpls[b.tpl as usize].id,
                _ => false,
            };
            if !same {
                self.g.myskill = Some(auto_skill);
            }
        }
        // Char.fieldEZ ("TS khi hết MP"): the server said we lack MP. The Java bot
        // then walks 400 px away from the zone marker (NPC 13) on purpose: the
        // character dies, returns to town with full HP/MP and comes back.
        if self.g.no_mp {
            self.g.no_mp = false;
            if !route::is_lang_co(self.g.map_id) && !self.hold_map {
                self.zone_refresh().await?;
            }
        }
        // Char.isAMP / Char.isAHP (Code.java:489-512).
        if self.g.status_me != 14 && self.g.status_me != 5 && self.g.hp > 0 {
            let now = self.now();
            if let Some(pct) = self.mp_pct {
                if now - self.t_mp > 500 && self.g.mp < self.g.max_mp.wrapping_mul(pct) / 100 {
                    self.use_potion(17);
                    self.t_mp = now;
                }
            }
            if let Some(pct) = self.hp_pct {
                if now - self.t_hp > 2000 && self.g.hp < self.g.max_hp.wrapping_mul(pct) / 100 {
                    let secs = crate::logx::now_secs();
                    let active = self.g.effs.iter().any(|e| {
                        d.effs.get(e.tpl as usize).map(|t| t.id == 21).unwrap_or(false) && e.len - secs.wrapping_sub(e.start) >= 2
                    });
                    if !active {
                        self.use_potion(16);
                        self.t_hp = now;
                    }
                }
            }
        }
        // Skill points into the planned skill (Char.fieldFH, Code.skillUpTarget).
        if self.g.spoint > 0 && self.spend_points {
            if let Some(s) = skill::upgrade_target(&self.g).and_then(|id| d.skill(id)) {
                let t = &d.skill_tpls[s.tpl as usize];
                if (s.point as i32) < t.max_point as i32 {
                    let mut n = 0;
                    let mut p = s.point as i32 + 1;
                    while p <= t.max_point as i32 && n < self.g.spoint {
                        let lv = t.skills.get(p as usize).and_then(|id| d.skill(*id)).map(|k| k.level as i32);
                        match lv {
                            Some(lv) if lv <= self.g.level => n += 1,
                            _ => break,
                        }
                        p += 1;
                    }
                    if n > 0 {
                        lg!(self.log, "Cộng skill {} {} điểm", t.name, n);
                        svc::up_skill(&mut self.out, t.id as i32, n);
                        self.wait_sig(SIG_SKILL, 3000).await?;
                    }
                }
            }
        }
        // Potential points 7 : 2 : 1; Ninja phi tiêu (class 2) fights with Chakra: all of them there.
        if self.g.ppoint > 0 && self.spend_points {
            let pp = self.g.ppoint;
            let all_mp = self.g.class_id == 2;
            let s = if all_mp { 0 } else { pp * 7 / 10 };
            let h = if all_mp { 0 } else { pp * 2 / 10 };
            lg!(self.log, "Cộng tiềm năng ");
            let m = pp - s - h;
            if s > 0 {
                svc::up_potential(&mut self.out, 0, s);
            }
            if h > 0 {
                svc::up_potential(&mut self.out, 2, h);
            }
            if m > 0 {
                svc::up_potential(&mut self.out, 3, m);
            }
            self.wait_sig(SIG_POT, 3000).await?;
        }
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    use super::quietest_zone;

    #[test]
    fn quietest() {
        let none = |_| 0;
        assert_eq!(quietest_zone(&[0, 5, 2, 3], 0, None, 0, none), Some(2));
        // Equals: every character from its own place on.
        assert_eq!(quietest_zone(&[1, 1, 1, 1], 0, None, 2, none), Some(2));
        assert_eq!(quietest_zone(&[1, 1, 1, 1], 0, None, 0, none), Some(1));
        assert_eq!(quietest_zone(&[0, 5, 2, 3], 0, Some(2), 0, none), Some(3));
        // Dry zones only when the others are full, the longest dry first.
        let dry = |z| [0, 900, 800, 0][z as usize];
        assert_eq!(quietest_zone(&[0, 0, 0, 9], 0, None, 0, dry), Some(3));
        assert_eq!(quietest_zone(&[0, 0, 0, 20], 0, None, 0, dry), Some(2));
        assert_eq!(quietest_zone(&[0], 0, None, 0, none), None);
    }
}
