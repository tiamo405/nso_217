//! Scripted local game server: one small world that plays main tasks 0–32 for any account, so
//! that the whole road can be walked in a test (virtual time) or watched on the dashboard
//! (`--fake-server PORT`, with `NSO_SERVER=127.0.0.1:PORT` for the bot).
//!
//! What it checks is that the bot sends what each step needs, in the right place. The rules are
//! deduced from the client; the real server's counts, prices and messages may differ.
//!
//! Account names pick the starting point: `t12` starts at task 12, `t09x12` also ends when
//! task 12 comes, anything else starts from nothing. A trailing `f` = the gift code was used
//! before (task 12 has to be farmed); `b` = the same with xu to buy the pieces, `p` = with xu
//! for one piece only; `d` = Rikudou has one daily task left today (task 30); `r` = has 1500 lượng; `k` = owns the token
//! that ends task 29.

use std::cell::RefCell;
use std::collections::HashMap;
use std::rc::Rc;
use std::sync::Arc;
use std::time::Duration;
use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio::net::{TcpListener, TcpStream};
use tokio::time::Instant;

use core_::data::{GameData, COIN_CLOTHE, GOLD_UPS};
use core_::net::{derive_key, Codec};
use core_::proto::{Out, Rd};
use core_::route::{is_lang, is_truong, BZ};
use core_::tilemap::MapStore;

const TILE: i8 = 1;
const HP: i32 = 1000;
const WEAPON: [i32; 7] = [194, 94, 114, 99, 109, 105, 119];
#[rustfmt::skip]
const START_LEVEL: [i32; 34] = [
    1, 1, 2, 3, 3, 4, 5, 6, 7, 8, 10, 10, 11, 13, 14, 16, 18, 20, 25, 26, 27, 29, 30, 32,
    34, 36, 37, 38, 40, 42, 44, 46, 48, 49];
/// Where task 24's map (item 234) has to be used, and where task 32's rod.
const TREASURE: (i32, i32, i32) = (66, 899, 360);
const FALLS: (i32, i32, i32) = (38, 180, 360);
/// The Tà Thú of task 30 waits in this zone of map 15.
const BOSS_ZONE: i32 = 10;

/// What moves the current step on.
#[derive(Clone, Copy, PartialEq, Debug)]
enum Need {
    Level(i32),
    /// Level, then a word with the task's NPC.
    LevelTalk(i32),
    /// "Nói chuyện" in the NPC's menu.
    Chat(i32),
    /// An answer (`getTask`) to the NPC.
    Answer(i32),
    /// Any menu of the NPC.
    Menu(i32),
    Use(i8),
    BuyFood,
    Kill(i32),
    /// Quest item (template), dropped by a mob (-1 = lies on the ground).
    Loot(i32, i32),
    Reach(i32),
    Friend,
    Upgrade(i32),
    Duel(i32, i32),
    Escort,
    Water,
    Treasure,
    /// Bodies of fire bats, each frozen with a crystal.
    Bats,
    Elite,
    Daily,
    Boss,
    Fish,
    HandIn,
}

#[derive(Clone, Copy)]
struct Thing {
    tpl: i32,
    up: i32,
    qty: i32,
}

/// A character; survives logins.
pub struct Hero {
    id: i32,
    name: String,
    pub level: i32,
    exp: i64,
    pub task: i32,
    pub step: Option<i32>,
    count: i32,
    end: i32,
    class: i32,
    bag: Vec<Option<Thing>>,
    boxx: Vec<Option<Thing>>,
    body: [Option<Thing>; 16],
    skills: Vec<i32>,
    pub xu: i32,
    pub yen: i32,
    pub luong: i32,
    hp: i32,
    map: i32,
    zone: i32,
    code_used: bool,
    mail: bool,
    kicked: bool,
    pub locked: bool,
    /// Checked in today.
    pub checked: bool,
    /// Sent again at every login, as the real server does.
    effs: Vec<(i32, i32)>,
    pub upgrades: u32,
    pub deaths: u32,
    kills: i32,
    /// Uses of the treasure map and the rod in the right place.
    tries: i32,
    /// Rikudou's orders: daily task and Tà Thú, kills so far.
    orders: [Option<i32>; 2],
    dailies: i32,
    /// Everything the client sent: login number, cmd, payload.
    pub sent: Vec<(u32, i8, Vec<u8>)>,
    pub logins: u32,
}

pub struct Fake {
    blobs: [Vec<u8>; 4],
    pub d: Arc<GameData>,
    maps: MapStore,
    pub heroes: RefCell<HashMap<String, Hero>>,
}

struct Layout {
    y: i32,
    xs: Vec<i32>,
}

struct Mob {
    tpl: i32,
    x: i32,
    hits: i32,
    alive: bool,
    /// 0 normal, 1 elite, 3 boss.
    rank: i32,
}

struct Conn {
    f: Rc<Fake>,
    s: TcpStream,
    c: Codec,
    h: Hero,
    mobs: Vec<Mob>,
    ground: Vec<(i32, i32)>,
    npcs: Vec<(i32, i32)>,
    pos: (i32, i32),
    next_id: i32,
    opened: i32,
    /// A task NPC's menu is still open.
    stale: bool,
    foe_hp: i32,
    /// Skill template of the last cmd 41.
    selected: i32,
    jaian: Option<(i32, i32)>,
    died: Instant,
    /// Jaian's next move.
    stride: Instant,
}

impl Fake {
    pub fn new(root: &std::path::Path) -> Option<Rc<Fake>> {
        let blobs = core_::fake::load_blobs(root)?;
        let d = Arc::new(GameData::parse(&blobs).ok()?);
        Some(Rc::new(Fake { blobs, d, maps: MapStore::new(root.join("src/map")), heroes: Default::default() }))
    }

    /// The longest run of standable cells of a map.
    fn layout(&self, map: i32) -> Layout {
        let mut best = Layout { y: 384, xs: (0..40).map(|i| 300 + i * 24).collect() };
        let Some(g) = self.maps.grid(map as i16, TILE, Vec::new()) else { return best };
        let mut len = 11;
        for r in 3..g.tmh - 1 {
            let y = r * 24;
            let mut run: Vec<i32> = Vec::new();
            for x in (2..g.tmw - 2).map(|c| c * 24 + 12).filter(|x| g.is(*x, y, 2) && !g.is(*x, y - 24, 2)) {
                if run.last().is_some_and(|l| x - l != 24) {
                    run.clear();
                }
                run.push(x);
                if run.len() > len {
                    len = run.len();
                    best = Layout { y, xs: run.clone() };
                }
            }
        }
        best
    }

    fn hero(&self, user: &str) -> Hero {
        let n = self.heroes.borrow().len() as i32;
        let num = |s: &str| s.get(..2).and_then(|v| v.parse::<i32>().ok()).filter(|t| (0..34).contains(t));
        let rest = user.strip_prefix('t').unwrap_or("");
        let task = num(rest).unwrap_or(0);
        let end = rest.get(2..).and_then(|r| r.strip_prefix('x')).and_then(num).unwrap_or(33);
        let farm = user.starts_with('t') && user.ends_with(['f', 'b', 'p']);
        let level = if farm { 16 } else { START_LEVEL[task as usize] };
        // Past the quests: a Phi tiêu, who has the plan that changes skills on the way.
        let class = if task == 33 { 2 } else if task > 9 { task % 6 + 1 } else { 0 };
        let mut h = Hero {
            id: 1000 + n,
            name: format!("nv{}", user),
            level,
            exp: self.d.exp_sum(level - 1),
            task,
            step: None,
            count: 0,
            end,
            class,
            bag: vec![None; 30],
            boxx: vec![None; 30],
            body: [None; 16],
            skills: vec![self.d.skill_tpls[0].skills[0] as i32],
            xu: if user.ends_with('b') { 100_000 } else if user.ends_with('p') { 6000 } else { 0 },
            yen: 1_000_000,
            // `r` = rich enough for the reindeer.
            luong: if user.ends_with('r') { 1500 } else { 500 },
            hp: HP,
            map: 22,
            zone: 0,
            code_used: farm,
            mail: false,
            kicked: false,
            locked: false,
            checked: false,
            effs: Vec::new(),
            upgrades: 0,
            deaths: 0,
            kills: 0,
            tries: 0,
            orders: [None; 2],
            dailies: if user.ends_with('d') { 1 } else { 20 },
            sent: Vec::new(),
            logins: 0,
        };
        if user.ends_with('k') {
            h.bag[0] = Some(Thing { tpl: 663, up: 0, qty: 2 });
        }
        if class > 0 {
            let t = self.d.classes[class as usize].tpls[0] as usize;
            h.skills.push(self.d.skill_tpls[t].skills[1] as i32);
            for i in [4usize, 8, 5, 3].into_iter().filter(|_| task > 30 && class == 2) {
                let t = self.d.classes[class as usize].tpls[i] as usize;
                h.skills.push(self.d.skill_tpls[t].skills[1] as i32);
            }
            h.body[1] = Some(Thing { tpl: WEAPON[class as usize], up: 0, qty: 1 });
            // Junk left in the bag, no better than what is worn.
            if task == 33 {
                h.body[3] = Some(Thing { tpl: 192, up: 0, qty: 1 });
                h.bag[1] = Some(Thing { tpl: 192, up: 0, qty: 1 });
            }
        }
        h
    }
}

/// The step table. Steps without an NPC of their own come from the quest texts.
fn need(h: &Hero, d: &GameData) -> Option<Need> {
    use Need::*;
    let k = h.step?;
    let row = &d.tasks[h.task as usize];
    if k as usize + 2 == row.len() {
        return Some(HandIn);
    }
    let npc = row[k as usize + 1] as i32;
    Some(match (h.task, k) {
        (0, _) | (8, 1..) => Chat(npc),
        (1, _) | (7, 1..) => Answer(npc),
        (2, 0) => Use(1),
        (2, _) => Kill(0),
        (3, 0) => BuyFood,
        (3, 1) => Use(18),
        (3, _) => Kill(k - 1),
        (4, 1) => Loot(209, 3),
        (4, 2) => Loot(210, 4),
        (5, 1) => Loot(211, 54),
        (6, 1..) => Reach([2, 71, 26][k as usize - 1]),
        (4..=8, 0) => Level(h.task),
        (9, _) => Kill(-1),
        (10, _) => Kill(5 + k),
        (11, 0) => Level(11),
        (11, _) => Friend,
        (12, 0) => Level(12),
        (12, _) => Upgrade([WEAPON[h.class as usize], 174, 124][k as usize - 1]),
        (13, 1..) => Duel(npc, [56, 0, 73][k as usize - 1]),
        (14, 1) => Loot(212, -1),
        (14, 2) => Loot(213, 15),
        (13..=17, 0) => Level([14, 16, 18, 20, 25][h.task as usize - 13]),
        (15, _) => Menu(npc),
        (16, _) => Kill(22 + k),
        (17, _) => Escort,
        (_, 0) => LevelTalk([26, 27, 29, 30, 32, 34, 35, 37, 38, 39, 41, 43, 45, 47, 49][h.task as usize - 18]),
        (18, 1) => Loot(216, 26),
        (18, _) => Loot(217, 27),
        (19, _) => Water,
        (20, _) => Loot(221, 69),
        (21, _) => Kill(29 + k),
        (22, _) => Loot(230, 33),
        (23, _) => Loot(232, 33),
        (24, _) => Treasure,
        (25, _) => Kill(36 + k),
        (26, _) => Loot(236, -1),
        (27, _) => Bats,
        (28, _) => Kill(41 + k),
        (29, _) => Elite,
        (30, 1) => Daily,
        (30, _) => Boss,
        (31, 1) => Loot(264, 47),
        (31, _) => Loot(265, 48),
        _ => Fish,
    })
}

fn mobs_of(map: i32) -> &'static [i32] {
    match map {
        22 => &[0],
        23 => &[1, 2, 4],
        21 => &[3],
        20 => &[3, 54],
        28 => &[5],
        4 => &[6],
        46 => &[7],
        40 => &[15],
        63 => &[23],
        47 => &[24],
        50 => &[26],
        11 => &[27],
        51 => &[30],
        34 => &[31],
        35 => &[33],
        74 => &[31, 69],
        78 => &[33],
        13 => &[37],
        52 => &[38],
        64 => &[39, 40],
        14 => &[41, 42],
        15 => &[43, 44],
        16 => &[47],
        68 => &[48, 49],
        41 => &[51, 52],
        42 => &[53, 55],
        62 => &[56, 57],
        44 => &[58, 59],
        24 => &[62, 65],
        0 | 56 | 73 => &[],
        _ => &[8],
    }
}

fn npcs_of(map: i32) -> Vec<i32> {
    let mut v = match map {
        1 => vec![9, 0, 1, 2, 3, 4, 5, 8, 25],
        72 => vec![10, 0, 1, 2, 3, 4, 5, 8, 30, 25],
        27 => vec![11, 0, 1, 2, 3, 4, 5, 8, 25],
        56 => vec![10],
        0 => vec![11],
        73 => vec![9],
        8 => vec![15],
        31 => vec![14],
        65 => vec![16],
        33 => vec![17],
        _ if is_lang(map) => vec![3, 4, 5, 6, 7, 12, 24],
        _ => vec![],
    };
    match map {
        32 => v.extend([16, 18]),
        48 => v.push(23),
        10 => v.push(19),
        38 => v.push(20),
        _ => {}
    }
    if !matches!(map, 0 | 56 | 73 | 74 | 78) {
        v.push(13);
    }
    v
}

fn stock(shop: i32) -> Vec<i32> {
    match shop {
        7 => vec![13, 18, 14, 19, 15, 20, 16, 21],
        14 => vec![248, 215, 229, 742, 1080],
        32 => vec![351, 352],
        19 => vec![174],
        28 => vec![124],
        29 => vec![125],
        _ => vec![],
    }
}

impl Conn {
    async fn recv(&mut self) -> Option<(i8, Vec<u8>)> {
        loop {
            if let Some(cmd) = self.c.parse(&|_, _| true) {
                let p = self.c.payload.clone();
                self.h.sent.push((self.h.logins, cmd, p.clone()));
                return Some((cmd, p));
            }
            let n = self.s.read(self.c.space()).await.ok()?;
            if n == 0 {
                return None;
            }
            self.c.filled(n);
        }
    }

    async fn send(&mut self, f: impl FnOnce(&mut Out)) {
        let mut o = Out::default();
        f(&mut o);
        o.end();
        self.c.seal(&mut o.b);
        let _ = self.s.write_all(&o.b).await;
    }

    async fn say(&mut self, text: &str) {
        self.send(|o| {
            o.begin(-24).utf(text);
        })
        .await;
    }

    async fn talk(&mut self, npc: i32, text: &str) {
        self.send(|o| {
            o.begin(38).short(npc).utf(text);
        })
        .await;
    }

    async fn money(&mut self) {
        let (a, b, c) = (self.h.xu, self.h.yen, self.h.luong);
        self.send(|o| {
            o.begin(13).int(a).int(b).int(c);
        })
        .await;
    }

    fn typ(&self, tpl: i32) -> i8 {
        self.f.d.item(tpl as i16).map(|t| t.typ).unwrap_or(-1)
    }

    /// Into the bag: onto a stack, else into a free slot. False = no room.
    async fn give(&mut self, tpl: i32, qty: i32) -> bool {
        let t = *self.f.d.item(tpl as i16).unwrap();
        let stack = self.h.bag.iter().position(|s| t.up_to_up && s.is_some_and(|s| s.tpl == tpl));
        if let Some(i) = stack {
            self.h.bag[i].as_mut().unwrap().qty += qty;
            self.send(|o| {
                o.begin(9).byte(i as i32).short(qty);
            })
            .await;
            return true;
        }
        let Some(i) = self.h.bag.iter().position(|s| s.is_none()) else { return false };
        self.put(i, Thing { tpl, up: 0, qty }).await;
        true
    }

    async fn put(&mut self, i: usize, t: Thing) {
        self.h.bag[i] = Some(t);
        let k = *self.f.d.item(t.tpl as i16).unwrap();
        self.send(|o| {
            o.begin(8).byte(i as i32).short(t.tpl).bool(false);
            if k.is_body() || k.is_ngoc_kham() {
                o.byte(t.up);
            }
            o.bool(false).short(t.qty);
        })
        .await;
    }

    async fn take(&mut self, i: usize, n: i32) {
        let Some(s) = self.h.bag[i].as_mut() else { return };
        s.qty -= n;
        let left = s.qty;
        if left <= 0 {
            self.h.bag[i] = None;
        }
        self.send(|o| {
            if left > 0 {
                o.begin(7).byte(i as i32).short(left);
            } else {
                o.begin(10).byte(i as i32);
            }
        })
        .await;
    }

    async fn effect(&mut self, eff: i32, secs: i32) {
        self.h.effs.retain(|e| e.0 != eff);
        self.h.effs.push((eff, secs));
        self.send(|o| {
            o.sub(-30, -101).byte(eff).int(0).int(secs * 1000).short(0);
        })
        .await;
    }

    /// The task as the client shows it (cmd 47).
    async fn show_task(&mut self) {
        let Some(k) = self.h.step else { return };
        let n = self.f.d.tasks[self.h.task as usize].len() - 1;
        let (t, c) = (self.h.task, self.h.count);
        self.send(|o| {
            o.begin(47).short(t).byte(k).utf(&format!("NV {}", t)).utf("").byte(n as i32);
            for i in 0..n {
                o.utf(&format!("bước {}", i));
            }
            o.short(c);
            for _ in 0..n {
                o.short(2);
            }
        })
        .await;
    }

    /// The best clothes (ids of the gear table) for the level, a different piece each time.
    fn gear(&self) -> i32 {
        let fits = |i: &i32| self.f.d.item(*i as i16).is_some_and(|t| t.level as i32 <= self.h.level && t.gender != 0);
        let list: Vec<i32> = (126..=193).filter(fits).collect();
        let n = list.len().min(10);
        if n == 0 { 198 } else { list[list.len() - 1 - self.h.kills as usize / 3 % n] }
    }

    fn need(&self) -> Option<Need> {
        need(&self.h, &self.f.d)
    }

    async fn advance(&mut self) {
        self.h.count = 0;
        *self.h.step.as_mut().unwrap() += 1;
        self.send(|o| {
            o.begin(48);
        })
        .await;
        // The level may be there already.
        Box::pin(self.level_step()).await;
    }

    async fn level_step(&mut self) {
        if matches!(self.need(), Some(Need::Level(n)) if self.h.level >= n) {
            self.advance().await;
        }
    }

    /// One more of what the step counts; two make it.
    async fn progress(&mut self) {
        self.h.count += 1;
        let c = self.h.count;
        if c >= if matches!((self.h.task, self.h.step), (20 | 23 | 24 | 32, _) | (30, Some(2))) { 1 } else { 2 } {
            return self.advance().await;
        }
        self.send(|o| {
            o.begin(50).short(c);
        })
        .await;
    }

    /// `getTask(npc, option)`.
    async fn ask(&mut self, npc: i32) {
        if !self.npcs.iter().any(|n| n.0 == npc && (n.1 - self.pos.0).abs() <= 60) {
            return;
        }
        if matches!(self.h.map, 0 | 56 | 73) {
            let out = BZ[self.h.map as usize][0] as i32;
            return self.enter(out, 0).await;
        }
        let row = self.f.d.tasks[self.h.task as usize].clone();
        let by_class = |n: i8| if n == -1 { [9, 9, 9, 10, 10, 11, 11][self.h.class as usize] } else { n as i32 };
        match self.need() {
            None if npc == by_class(row[0]) => {
                if self.h.task == 9 && self.h.class == 0 {
                    return self.say("Con hãy nhập học trước đã").await;
                }
                self.h.step = Some(0);
                self.h.count = 0;
                self.stale = true;
                match self.h.task {
                    2 => {
                        self.give(194, 1).await;
                    }
                    19 => {
                        self.give(220, 5).await;
                    }
                    24 => {
                        self.give(234, 1).await;
                    }
                    27 => {
                        self.give(237, 3).await;
                    }
                    32 => {
                        self.give(266, 1).await;
                    }
                    _ => {}
                }
                self.show_task().await;
                self.level_step().await;
            }
            Some(Need::HandIn) if npc == by_class(*row.last().unwrap()) => {
                self.h.task += 1;
                self.h.step = None;
                let d = self.f.d.clone();
                for s in self.h.bag.iter_mut() {
                    if s.is_some_and(|s| d.item(s.tpl as i16).is_some_and(|t| (23..=25).contains(&t.typ))) {
                        *s = None;
                    }
                }
                self.send(|o| {
                    o.begin(49);
                })
                .await;
                if self.h.task >= self.h.end {
                    self.h.task = 33;
                    self.me(115).await;
                }
            }
            Some(Need::Answer(n)) if n == npc => self.advance().await,
            Some(Need::LevelTalk(n)) if self.h.level >= n && npc == row[0] as i32 => {
                if self.h.task == 23 {
                    self.give(231, 1).await;
                }
                self.advance().await;
            }
            Some(Need::Duel(n, room)) if n == npc => {
                self.enter(room, 0).await;
                self.foe_hp = 300;
                self.other(5000, "Thầy", 300, self.pos.0 + 48).await;
            }
            Some(Need::Escort) if npc == 17 && self.jaian.is_none() => {
                let x = self.npcs.iter().find(|n| n.0 == 17).unwrap().1;
                self.jaian = Some((x, 0));
                self.other(-self.h.id, "Jaian", 500, x).await;
            }
            Some(Need::Loot(221, _)) if npc == 15 => self.enter(74, 0).await,
            Some(Need::Loot(232, _)) if npc == 23 && !self.h.bag.iter().flatten().any(|s| s.tpl == 231) => {
                self.give(231, 1).await;
            }
            _ => {}
        }
    }

    /// Another character enters the map.
    async fn other(&mut self, id: i32, name: &str, hp: i32, x: i32) {
        let y = self.pos.1;
        self.send(|o| {
            o.begin(3).int(id).utf("").bool(false).byte(0).byte(1).byte(1).short(0).utf(name).int(hp).int(hp);
            o.byte(20).short(-1).short(-1).short(-1).byte(-1).short(x).short(y).int(0).byte(0);
        })
        .await;
    }

    async fn me(&mut self, sub: i8) {
        let f = self.f.clone();
        let h = &self.h;
        let mut o = Out::default();
        o.sub(-30, sub).int(h.id).utf("").byte(h.task).byte(1).short(1).byte(4).utf(&h.name).byte(0).byte(0);
        o.int(HP).int(h.hp).int(500).int(500);
        o.b.extend_from_slice(&h.exp.to_be_bytes());
        o.b.extend_from_slice(&0i64.to_be_bytes());
        o.short(0).short(0).byte(h.class).short(0).short(1).short(1).int(1).int(1).short(0);
        o.byte(h.skills.len() as i32);
        for s in &h.skills {
            o.short(*s);
        }
        o.int(h.xu).int(h.yen).int(h.luong).byte(h.bag.len() as i32);
        for s in &h.bag {
            let Some(s) = s else {
                o.short(-1);
                continue;
            };
            let t = f.d.item(s.tpl as i16).unwrap();
            o.short(s.tpl).bool(false);
            if t.is_body() || t.is_ngoc_kham() || t.is_mount() {
                o.byte(s.up);
            }
            o.bool(false).short(s.qty);
        }
        for s in &h.body {
            match s {
                Some(s) => o.short(s.tpl).byte(s.up).byte(0),
                None => o.short(-1),
            };
        }
        o.bool(true).bool(false);
        for _ in 0..(4 + 10 + 16 + 1) {
            o.short(-1);
        }
        o.end();
        self.c.seal(&mut o.b);
        let _ = self.s.write_all(&o.b).await;
    }

    async fn enter(&mut self, map: i32, zone: i32) {
        // Zone 0 is where one arrives, the next one may be picked on arrival.
        let looking = self.h.map == map && self.h.zone > 0;
        self.h.map = map;
        self.h.zone = zone;
        self.jaian = None;
        let l = self.f.layout(map);
        let at = |k: usize, n: usize| l.xs[(k + 1) * l.xs.len() / (n + 1)];
        let tpls = npcs_of(map);
        self.npcs = tpls.iter().enumerate().map(|(k, t)| (*t, at(k, tpls.len()))).collect();
        let kinds = mobs_of(map);
        let n = if kinds.is_empty() { 0 } else { 6 };
        self.mobs = (0..n)
            .map(|k| {
                let tpl = kinds[k % kinds.len()];
                let rank = match (tpl, self.need()) {
                    (69, _) => 3,
                    // Neither shows up in the zone one arrives in.
                    (44, Some(Need::Elite)) if k == 1 && looking => 1,
                    (43, Some(Need::Boss)) if k == 0 && zone == BOSS_ZONE => 3,
                    _ => 0,
                };
                Mob { tpl, x: at(k, n), hits: 0, alive: true, rank }
            })
            .collect();
        self.ground.clear();
        if map == 29 && self.need() == Some(Need::Loot(212, -1)) {
            self.next_id += 1;
            self.ground.push((self.next_id, 212));
        }
        // One crystal in every zone, back when one comes back.
        if map == 64 && self.need() == Some(Need::Loot(236, -1)) {
            self.next_id += 1;
            self.ground.push((self.next_id, 236));
        }
        self.pos = (at(0, 1), l.y);
        let gates = BZ[map as usize].len().min(4);
        let (npcs, ground, pos, hero_id) = (&self.npcs, &self.ground, self.pos, self.h.id);
        let mut o = Out::default();
        o.begin(-16).end();
        o.begin(-18).byte(map).byte(TILE as i32).byte(0).byte(0).utf("Bản đồ").byte(zone).short(pos.0).short(pos.1);
        o.byte(gates as i32);
        for i in 0..gates {
            let x = at(i, gates);
            o.short(x - 12).short(l.y - 48).short(x + 12).short(l.y);
        }
        o.byte(n as i32);
        for m in &self.mobs {
            let hp = self.f.d.mobs[m.tpl as usize].hp;
            o.bool(false).bool(false).bool(false).bool(false).bool(false);
            o.short(m.tpl).byte(0).int(hp).byte(10).int(hp).short(m.x).short(l.y).byte(5).byte(m.rank).bool(m.rank == 3);
        }
        o.byte(0).byte(npcs.len() as i32);
        for (tpl, x) in npcs {
            o.byte(1).short(*x).short(l.y).byte(*tpl);
        }
        o.byte(ground.len() as i32);
        for (id, tpl) in ground {
            o.short(*id).short(*tpl).short(pos.0 + 72).short(l.y);
        }
        o.utf("Bản đồ").byte(0).end();
        self.c.seal(&mut o.b);
        let _ = self.s.write_all(&o.b).await;
        if self.need() == Some(Need::Friend) {
            // Two people per zone, always the same ones.
            for k in 0..2 {
                self.other(hero_id * 100 + zone * 10 + k, &format!("ban{}{}", zone, k), 100, pos.0).await;
            }
        }
        if self.need() == Some(Need::Reach(map)) {
            self.advance().await;
        }
    }

    async fn die(&mut self) {
        self.h.hp = 0;
        self.h.deaths += 1;
        self.died = Instant::now();
        let (p, e) = (self.pos, self.h.exp);
        self.send(|o| {
            o.begin(-11).byte(0).short(p.0).short(p.1);
            o.b.extend_from_slice(&e.to_be_bytes());
        })
        .await;
    }

    async fn attacked(&mut self, ids: &[u8]) {
        let y = self.pos.1;
        for &id in ids {
            let Some(m) = self.mobs.get_mut(id as usize).filter(|m| m.alive) else { continue };
            m.hits += 1;
            let (tpl, x, rank, dead) = (m.tpl, m.x, m.rank, m.hits >= 2);
            let hp = self.f.d.mobs[tpl as usize].hp;
            if !dead {
                self.send(|o| {
                    o.begin(-1).byte(id as i32).int(hp / 2).int(hp / 2).bool(false);
                })
                .await;
                continue;
            }
            self.h.kills += 1;
            let drop = match self.need() {
                Some(Need::Loot(item, from)) if from == tpl && (self.h.map == 78 || item != 232) => item,
                Some(Need::Bats) if tpl == 41 => 238,
                // Farming for task 12, else yên and now and then something to wear.
                _ if self.h.map == 39 => [1, 174, 124, 1][self.h.kills as usize % 4],
                _ if self.h.task == 33 && self.h.kills % 4 == 1 => 5,
                // A Phi tiêu weapon that is junk every time.
                _ if self.h.task == 33 && self.h.kills % 4 == 3 => 117,
                _ if self.h.kills % 3 == 0 => self.gear(),
                _ => self.f.d.items.iter().position(|i| i.typ == 19).unwrap() as i32,
            };
            self.next_id += 1;
            let item = self.next_id;
            self.ground.push((item, drop));
            let back = !matches!(self.h.map, 74 | 78);
            let m = &mut self.mobs[id as usize];
            m.hits = 0;
            m.alive = back;
            self.send(|o| {
                o.begin(-4).byte(id as i32).int(hp).bool(false).short(item).short(drop).short(x).short(y);
                if back {
                    o.end();
                    o.begin(-5).byte(id as i32).byte(0).byte(rank).int(hp);
                }
            })
            .await;
            // Levels keep pace with the quest: what the next task starts at.
            let next = if self.h.task < 33 { START_LEVEL[self.h.task as usize + 1] } else { 65 };
            let cap = next.max(10) + 1;
            if !self.h.locked && self.h.level < cap {
                let gain = (self.f.d.exp_sum(self.h.level) - self.f.d.exp_sum(self.h.level - 1)) / 2 + 1;
                self.h.exp += gain;
                self.h.level = self.f.d.level_of(self.h.exp);
                self.send(|o| {
                    o.begin(5);
                    o.b.extend_from_slice(&gain.to_be_bytes());
                })
                .await;
            }
            self.level_step().await;
            for (k, wants) in [(0, tpl == 44), (1, tpl == 43 && rank == 3)] {
                if let Some(n) = self.h.orders[k].as_mut().filter(|_| wants && self.h.map == 15) {
                    *n += 1;
                    let n = *n;
                    self.send(|o| {
                        o.begin(97).byte(k as i32).int(n);
                    })
                    .await;
                }
            }
            if self.need() == Some(Need::Elite) && rank == 1 || matches!(self.need(), Some(Need::Kill(k)) if k == tpl || k == -1) {
                self.progress().await;
            }
        }
        // They hit back.
        if let Some(id) = ids.first().copied().filter(|_| self.h.hp > 0) {
            self.h.hp -= 45;
            self.send(|o| {
                o.begin(-3).byte(id as i32).int(45).int(0);
            })
            .await;
            if self.h.hp <= 0 {
                self.die().await;
            }
        }
    }

    async fn use_item(&mut self, i: usize) {
        let Some(s) = self.h.bag.get(i).copied().flatten() else { return };
        let t = *self.f.d.item(s.tpl as i16).unwrap();
        if t.level as i32 > self.h.level {
            return self.say("Trình độ không đủ").await;
        }
        if t.is_body() {
            let old = self.h.body[t.typ as usize].replace(s);
            self.h.bag[i] = old;
            self.send(|o| {
                o.begin(11).byte(i as i32).byte(4).int(HP).int(500);
            })
            .await;
            match self.need() {
                Some(Need::Use(k)) if k == t.typ => self.advance().await,
                Some(Need::Upgrade(k)) if k == s.tpl && s.up > 0 => self.advance().await,
                _ => {}
            }
            return;
        }
        match (s.tpl, t.typ) {
            (215 | 229, _) => {
                let n = if s.tpl == 215 { 36 } else { 42 };
                self.h.bag[i] = None;
                self.h.bag.resize(n, None);
                self.send(|o| {
                    o.sub(-30, -91).byte(n as i32).byte(i as i32);
                })
                .await;
            }
            (1080, _) => {
                self.take(i, 1).await;
                self.effect(45, 6 * 3600).await;
            }
            (248, _) => {
                self.take(i, 1).await;
                self.effect(22, 5 * 3600).await;
            }
            (220, _) => {
                if self.need() == Some(Need::Water) && self.h.map == 63 && (self.pos.0 - 1885).abs() <= 24 {
                    self.take(i, 1).await;
                    self.progress().await;
                }
            }
            (231, _) => {
                if self.h.map == 35 && (self.pos.0 - 1861).abs() <= 12 {
                    self.take(i, 1).await;
                    self.enter(78, 0).await;
                }
            }
            (234, _) if self.need() == Some(Need::Treasure) => {
                // Not consumed; bites at the second try in the right place.
                let near = (self.pos.0 - TREASURE.1).abs() <= 16 && (self.pos.1 - TREASURE.2).abs() <= 16;
                if self.h.map != TREASURE.0 || !near {
                    return self.say(&format!("Hãy đến tọa độ {}, {}", TREASURE.1, TREASURE.2)).await;
                }
                self.h.tries += 1;
                if self.h.tries >= 2 {
                    self.h.tries = 0;
                    self.take(i, 1).await;
                    self.progress().await;
                }
            }
            (266, _) if self.need() == Some(Need::Fish) => {
                if self.h.map != FALLS.0 || (self.pos.0 - FALLS.1).abs() > 24 || (self.pos.1 - FALLS.2).abs() > 6 {
                    return;
                }
                self.h.tries += 1;
                self.take(i, 1).await;
                if self.h.tries >= 3 {
                    self.give(267, 1).await;
                    self.progress().await;
                }
            }
            // The main task in hand is done at once, whatever the step (seen live with task 29).
            (663, _) if self.need() == Some(Need::Elite) => {
                self.take(i, 1).await;
                (self.h.task, self.h.step, self.h.count) = (30, None, 0);
                self.send(|o| {
                    o.begin(49);
                })
                .await;
            }
            (_, 18) => {
                self.take(i, 1).await;
                self.effect(0, 1800).await;
                if self.need() == Some(Need::Use(18)) {
                    self.advance().await;
                }
            }
            (_, 16) => {
                self.take(i, 1).await;
                self.h.hp = (self.h.hp + 400).min(HP);
                let hp = self.h.hp;
                self.send(|o| {
                    o.sub(-30, -122).int(hp);
                })
                .await;
            }
            (_, 27) if self.h.class > 0 => {
                let k = self.f.d.classes[self.h.class as usize].tpls[0] as usize;
                let id = self.f.d.skill_tpls[k].skills[1] as i32;
                self.h.bag[i] = None;
                self.h.skills.push(id);
                self.send(|o| {
                    o.sub(-30, -102).byte(i as i32).short(id);
                })
                .await;
            }
            _ => self.take(i, 1).await,
        }
    }

    async fn buy(&mut self, shop: i32, idx: usize, qty: i32) {
        let tpl = if shop == 9 { [23, 24, 25, 26, 27][idx.min(4)] } else { stock(shop)[idx] };
        match shop {
            14 if tpl == 1080 => self.h.luong -= 50,
            14 if tpl == 742 => self.h.luong -= 1000,
            14 => self.h.luong -= 10 * qty,
            19 | 28 | 29 => self.h.xu -= 5000 * qty,
            _ => self.h.yen -= 100 * qty,
        }
        self.money().await;
        self.give(tpl, qty).await;
        if shop == 9 && self.need() == Some(Need::BuyFood) {
            self.advance().await;
        }
    }

    async fn menu(&mut self, npc: i32, row: usize, opt: usize) {
        let opened = std::mem::replace(&mut self.opened, -1);
        // Seen live: the menu left by a task NPC takes the row meant for the travel NPC.
        if std::mem::take(&mut self.stale) && matches!(npc, 7 | 8) {
            return self.send(|o| {
                o.begin(92).utf("Menu cũ").short(1);
            })
            .await;
        }
        let d = self.f.d.clone();
        if !self.npcs.iter().any(|n| n.0 == npc && (n.1 - self.pos.0).abs() <= 60) {
            return;
        }
        let village = [10, 10, 17, 22, 32, 38, 43, 48];
        match (npc, row) {
            (7, 1..=7) if self.h.task > 0 => self.enter(village[row], 0).await,
            (8, 0..=2) => self.enter([1, 27, 72][row], 0).await,
            (12, 6) => {
                self.h.locked = !self.h.locked;
                let s = if self.h.locked { "bật" } else { "tắt" };
                self.say(&format!("Không nhận kinh nghiệm: [Đang {}]", s)).await;
            }
            (25, 1 | 2) if self.need() == Some(if row == 1 { Need::Daily } else { Need::Boss }) => {
                let k = row - 1;
                match (opt, self.h.orders[k]) {
                    (0, None) if k == 0 && self.h.dailies == 0 => {
                        self.talk(25, "Hôm nay con đã làm hết nhiệm vụ ta giao, hãy quay lại vào ngày mai").await;
                    }
                    (0, None) => {
                        self.h.dailies -= (k == 0) as i32;
                        self.h.orders[k] = Some(0);
                        self.send(|o| {
                            o.begin(96).byte(k as i32).int(0).int(1).utf("NV").utf("").byte(44 - k as i32).byte(15);
                        })
                        .await;
                    }
                    (2, Some(1..)) => {
                        self.h.orders[k] = None;
                        self.send(|o| {
                            o.begin(98).byte(k as i32);
                        })
                        .await;
                        self.progress().await;
                    }
                    (3, Some(_)) if k == 0 => self.enter(15, 0).await,
                    _ => {}
                }
            }
            (20, 0) if self.need() == Some(Need::Fish) && !self.h.bag.iter().flatten().any(|s| s.tpl == 266) => {
                self.give(266, 1).await;
            }
            // One row of the server's own comes before the template rows.
            (24, 1..) if opened == 24 => {
                let r = &d.npc_menus[24][row - 1];
                if r[0].to_lowercase().contains("thăng cấp") && r.get(opt + 1).is_some_and(|s| s.contains("10")) {
                    self.give(1, 10).await;
                }
            }
            (24, 4) => {
                self.send(|o| {
                    o.begin(92).utf("Mã quà tặng").short(77);
                })
                .await
            }
            (9..=11, 1) if self.h.class == 0 && opened != 100 + npc => {
                self.opened = 100 + npc;
                let a = (npc - 9) as usize * 2;
                let names = ["Ninja kiếm", "Ninja phi tiêu", "Ninja kunai", "Ninja cung", "Ninja đao", "Ninja quạt"];
                self.send(|o| {
                    o.begin(63).utf(names[a]).utf(names[a + 1]);
                })
                .await;
            }
            (9..=11, _) if opened == 100 + npc => {
                self.class((npc - 9) * 2 + row as i32 + 1).await;
            }
            _ => {}
        }
        let talk = d.npc_menus[npc as usize].get(row).and_then(|r| r.first()).is_some_and(|s| s == "Nói chuyện");
        match self.need() {
            Some(Need::Chat(n)) if n == npc && talk => self.advance().await,
            Some(Need::Menu(n)) if n == npc => self.advance().await,
            _ => {}
        }
    }

    async fn class(&mut self, class: i32) {
        self.h.class = class;
        self.h.skills.clear();
        self.send(|o| {
            o.sub(-30, -126).byte(4).int(HP).int(500).int(0).int(0).int(0).byte(class).short(0).short(0);
        })
        .await;
        self.give(40 + 9 * (class - 1), 1).await;
        self.give(WEAPON[class as usize], 1).await;
    }

    async fn upgrade(&mut self, careful: bool, item: usize, stones: &[u8]) {
        let Some(it) = self.h.bag[item] else { return };
        for s in stones {
            self.h.bag[*s as usize] = None;
        }
        self.h.upgrades += 1;
        // The first try: the stones only existed on the client's side.
        if self.h.upgrades == 1 {
            return self.say("Hãy chọn đá nâng cấp").await;
        }
        self.h.yen -= self.f.d.up[COIN_CLOTHE][it.up as usize];
        if careful {
            self.h.luong -= self.f.d.up[GOLD_UPS][it.up as usize];
        }
        let ok = self.h.upgrades != 2;
        let up = it.up + ok as i32;
        self.h.bag[item] = Some(Thing { up, ..it });
        let (a, b, c) = (self.h.luong, self.h.xu, self.h.yen);
        self.send(|o| {
            o.begin(21).byte(ok as i32).int(a).int(b).int(c).byte(up);
        })
        .await;
    }

    async fn pick(&mut self, id: i32) {
        let Some(k) = self.ground.iter().position(|g| g.0 == id) else { return };
        let tpl = self.ground[k].1;
        let yen = self.typ(tpl) == 19;
        let frozen = self.h.bag.iter().position(|s| tpl == 238 && s.is_some_and(|s| s.tpl == 237));
        if let Some(i) = frozen {
            self.take(i, 1).await;
        }
        if !yen && !self.give(tpl + frozen.is_some() as i32, 1).await {
            return self.say("Hành trang đã đầy").await;
        }
        self.ground.remove(k);
        if yen {
            self.h.yen += 100;
        }
        self.send(|o| {
            o.begin(-14).short(id);
            if yen {
                o.short(100);
            }
        })
        .await;
        if frozen.is_some() && self.need() == Some(Need::Bats) || matches!(self.need(), Some(Need::Loot(i, _)) if i == tpl) {
            self.progress().await;
        }
        // `t26r`: the crystal is back before the bot gives the zone up.
        if tpl == 236 && self.h.name.ends_with('r') && self.need() == Some(Need::Loot(236, -1)) {
            tokio::time::sleep(Duration::from_secs(2)).await;
            self.next_id += 1;
            let (id, (x, y)) = (self.next_id, self.pos);
            self.ground.push((id, 236));
            self.send(|o| {
                o.begin(6).short(id).short(236).short(x).short(y);
            })
            .await;
        }
    }

    async fn mail(&mut self, action: i32) {
        let has = self.h.mail;
        match action {
            0 => {
                self.send(|o| {
                    o.begin(-40).byte(0).byte(has as i32);
                    if has {
                        o.int(9).utf("Hệ thống").utf("Giftcode tanthu").bool(false).bool(false);
                        o.int(0).int(0).int(0).int(0).bool(true);
                    }
                })
                .await
            }
            1 => {
                self.send(|o| {
                    o.begin(-40).byte(1).int(9).utf("Hệ thống").utf("Giftcode tanthu").utf("Quà").int(0).int(0).bool(true);
                })
                .await
            }
            _ => {
                self.h.mail = false;
                self.h.xu += 100_000;
                self.money().await;
                for (tpl, n) in [(5, 30), (215, 1), (383, 1)] {
                    self.give(tpl, n).await;
                }
                self.send(|o| {
                    o.begin(-40).byte(3).int(9).bool(true);
                })
                .await;
            }
        }
    }

    /// Jaian walks on, one stride a second; ten make the way.
    async fn walk_jaian(&mut self) {
        let Some((x, n)) = self.jaian else { return };
        let (id, y) = (-self.h.id, self.pos.1);
        if n >= 10 {
            self.jaian = None;
            self.send(|o| {
                o.begin(2).int(id);
            })
            .await;
            return self.advance().await;
        }
        self.jaian = Some((x - 30, n + 1));
        self.send(|o| {
            o.begin(1).int(id).short(x - 30).short(y);
        })
        .await;
    }

    async fn run(&mut self) {
        while self.h.task != 6 || self.h.step.is_none() || std::mem::replace(&mut self.h.kicked, true) {
            let got = match self.jaian {
                Some(_) => match tokio::time::timeout_at(self.stride, self.recv()).await {
                    Ok(g) => g,
                    Err(_) => {
                        self.stride = Instant::now() + Duration::from_secs(1);
                        self.walk_jaian().await;
                        continue;
                    }
                },
                None => self.recv().await,
            };
            let Some((cmd, p)) = got else { return };
            self.packet(cmd, &p).await;
        }
        // Task 6: the line drops once.
    }

    async fn packet(&mut self, cmd: i8, p: &[u8]) {
        let mut r = Rd::new(p);
        let b = |k: usize| p.get(k).copied().unwrap_or(0) as i32;
        let sub = if matches!(cmd, -28 | -30) { b(0) as u8 as i8 } else { 0 };
        if self.h.hp <= 0 && !matches!((cmd, sub), (-9 | -28, _)) {
            return;
        }
        match (cmd, sub) {
            (-28, k @ -122..=-119) => {
                let mut raw = vec![k as u8];
                raw.extend_from_slice(&self.f.blobs[(k + 122) as usize]);
                let mut frame = vec![(-32i8) as u8, cmd as u8];
                frame.extend_from_slice(&(raw.len() as u32).to_be_bytes());
                frame.extend_from_slice(&raw);
                self.c.seal(&mut frame);
                let _ = self.s.write_all(&frame).await;
            }
            (-28, -101) => {
                let (n, lv) = (self.h.name.clone(), self.h.level);
                self.send(|o| {
                    o.sub(-28, -126).byte(1).byte(1).utf(&n).utf("Ninja").byte(lv).short(1).short(1).short(1).short(1);
                })
                .await;
            }
            (-28, -126) => {
                if self.h.hp <= 0 || !(is_lang(self.h.map) || is_truong(self.h.map)) {
                    (self.h.hp, self.h.map) = (HP, 22);
                }
                self.me(-127).await;
                self.enter(self.h.map, 0).await;
                for (e, secs) in self.h.effs.clone() {
                    self.effect(e, secs).await;
                }
                self.show_task().await;
            }
            (-28, -85) => {
                let i = b(1) as usize;
                self.take(i, 1).await;
                if let (Some(k), Some(s)) = (self.h.bag.iter().position(|s| s.is_none()), self.h.bag[i]) {
                    self.put(k, Thing { qty: 1, ..s }).await;
                }
            }
            (-30, -103) if b(1) == 4 => {
                let v = self.h.boxx.clone();
                self.send(|o| {
                    o.begin(31).int(0).byte(v.len() as i32);
                    for s in &v {
                        match s {
                            // Only quest boxes (never worn) are kept here.
                            Some(s) => o.short(s.tpl).bool(false).bool(false).short(s.qty),
                            None => o.short(-1),
                        };
                    }
                })
                .await;
            }
            (-30, -103) => {
                let list = stock(b(1));
                self.send(|o| {
                    o.begin(33).byte(b(1)).byte(list.len() as i32);
                    for (i, t) in list.iter().enumerate() {
                        o.byte(i as i32).short(*t);
                    }
                })
                .await;
            }
            (-30, -107) => {
                let d = self.f.d.clone();
                let n = self.h.bag.len();
                let mut v: Vec<Thing> = Vec::new();
                for s in self.h.bag.iter().flatten() {
                    let up = d.item(s.tpl as i16).unwrap().up_to_up;
                    match v.iter_mut().find(|t| up && t.tpl == s.tpl) {
                        Some(t) => t.qty += s.qty,
                        None => v.push(*s),
                    }
                }
                self.h.bag = v.into_iter().map(Some).collect();
                self.h.bag.resize(n, None);
                self.send(|o| {
                    o.sub(-30, -107);
                })
                .await;
            }
            (-30, -93) => {
                let id = self.h.id;
                self.send(|o| {
                    o.sub(-30, -92).int(id).byte(b(1));
                })
                .await;
            }
            (1, _) => {
                if let (Ok(x), Ok(y)) = (r.i16(), r.i16()) {
                    self.pos = (x as i32, y as i32);
                }
            }
            (-17, _) => {
                let next = BZ[self.h.map as usize];
                let l = self.f.layout(self.h.map);
                let n = next.len().min(4);
                let gate = (0..n).min_by_key(|k| (l.xs[(k + 1) * l.xs.len() / (n + 1)] - self.pos.0).abs());
                if let Some(k) = gate {
                    self.enter(next[k] as i32, 0).await;
                }
            }
            (28, _) => self.enter(self.h.map, b(0)).await,
            (36, _) => {
                let near = self.npcs.iter().any(|n| n.0 == 13 && (n.1 - self.pos.0).abs() <= 300);
                if !near {
                    // Asking from out of reach is how the bot kills itself.
                    return self.die().await;
                }
                if self.h.task >= 24 {
                    return self.send(|o| {
                        o.begin(36).byte(30);
                        (0..30).for_each(|_| {
                            o.byte(1).byte(0);
                        });
                    })
                    .await;
                }
                self.send(|o| {
                    o.begin(36).byte(3).byte(5).byte(0).byte(9).byte(0).byte(3).byte(0);
                })
                .await;
            }
            (-9, _) => {
                if self.h.hp > 0 {
                } else if self.died.elapsed() < Duration::from_secs(5) {
                    self.say("Bạn cần chờ thêm vài giây nữa.").await;
                } else {
                    self.h.hp = HP;
                    self.send(|o| {
                        o.begin(-10);
                    })
                    .await;
                    self.enter(22, 0).await;
                }
            }
            (29, _) => self.menu(b(1), b(2) as usize, b(3) as usize).await,
            (40, _) => {
                self.opened = b(1);
                self.stale = false;
                let rows = self.f.d.npc_menus[b(1) as usize].clone();
                self.send(|o| {
                    o.begin(63);
                    if matches!(b(1), 7 | 8) {
                        rows.iter().for_each(|r| {
                            o.utf(&r[0]);
                        });
                    } else {
                        o.utf("Sự kiện");
                    }
                })
                .await;
            }
            (47, _) => self.ask(b(0)).await,
            (92, _) => {
                if self.h.code_used {
                    return self.say("Mỗi mã chỉ được sử dụng một lần").await;
                }
                (self.h.code_used, self.h.mail) = (true, true);
                self.say("Quà đã được gửi vào thư").await;
            }
            (-40, _) => self.mail(b(0)).await,
            (-46, _) => {
                let done = &mut self.h.checked;
                *done |= b(0) == 3;
                let state = 1 + *done as i32;
                self.send(|o| {
                    match b(0) {
                        0 => o.begin(-46).byte(0).byte(1).int(1).utf("Hàng ngày").byte(1).int(11).utf("Điểm danh").int(4).bool(true),
                        1 => o.begin(-46).byte(1).int(11).utf("Điểm danh").int(4).byte(1).byte(5).byte(0).int(1).int(0).byte(state),
                        _ => o.begin(-46).byte(3),
                    };
                })
                .await;
            }
            (42, _) => {
                let price = match self.h.bag.get(b(1) as usize).copied().flatten() {
                    // Junk: the bot sells it instead of wearing it.
                    Some(s) if s.tpl % 3 == 0 => 5,
                    _ => 100,
                };
                self.send(|o| {
                    o.begin(42).byte(b(0)).byte(b(1)).int(0).int(0);
                    if b(0) == 3 {
                        o.int(price);
                    } else {
                        o.int(5000).int(0).int(0);
                    }
                })
                .await;
            }
            (13, _) => {
                let qty = if p.len() >= 4 { b(2) << 8 | b(3) } else { 1 };
                self.buy(b(0), b(1) as usize, qty).await;
            }
            (14, _) => {
                let i = b(0) as usize;
                let n = if p.len() >= 5 { b(3) << 8 | b(4) } else { 1 };
                let Some(s) = self.h.bag[i].as_mut() else { return };
                s.qty -= n;
                if s.qty <= 0 {
                    self.h.bag[i] = None;
                }
                self.h.yen += 10;
                let yen = self.h.yen;
                self.send(|o| {
                    o.begin(14).byte(i as i32).int(yen).short(n);
                })
                .await;
            }
            (15, _) => {
                let Some(i) = self.h.bag.iter().position(|s| s.is_none()) else { return };
                self.h.bag[i] = self.h.body[b(0) as usize].take();
                self.send(|o| {
                    o.begin(15).byte(4).int(HP).int(500).int(0).byte(b(0)).byte(i as i32);
                })
                .await;
            }
            (17, _) => {
                let k = self.h.boxx.iter().position(|s| s.is_none()).unwrap();
                self.h.boxx[k] = self.h.bag[b(0) as usize].take();
                self.send(|o| {
                    o.begin(17).byte(b(0)).byte(k as i32);
                })
                .await;
            }
            (11, _) => self.use_item(b(0) as usize).await,
            (21, _) => self.upgrade(b(0) == 1, b(1) as usize, &p[2..]).await,
            (59, _) => {
                if self.need() == Some(Need::Friend) {
                    self.h.kills += 1;
                    // Four friends: more than one zone holds.
                    if self.h.kills % 2 == 0 {
                        self.progress().await;
                    }
                }
            }
            (93, _) => {
                let id = self.h.id;
                self.send(|o| {
                    o.begin(93).int(id).utf("");
                    o.b.extend_from_slice(&[0; 5 + 16 + 7 + 8 + 12 + 1 + 2]);
                    o.utf("").short(0);
                    o.b.extend_from_slice(&[0; 20]);
                    o.byte(5).byte(2).byte(1);
                })
                .await;
            }
            (41, _) => self.selected = b(1),
            (60, _) => {
                let (id, sk) = (self.h.id, self.selected);
                self.send(|o| {
                    o.begin(60).int(id).byte(sk).byte(0);
                })
                .await;
                self.attacked(p).await
            }
            (61, _) => {
                self.foe_hp -= 60;
                let (hp, pos) = (self.foe_hp, self.pos);
                if hp > 0 {
                    self.send(|o| {
                        o.begin(62).int(5000).int(hp).int(60);
                    })
                    .await;
                } else if matches!(self.need(), Some(Need::Duel(_, room)) if room == self.h.map) {
                    self.send(|o| {
                        o.begin(0).int(5000).byte(0).short(pos.0).short(pos.1);
                    })
                    .await;
                    self.advance().await;
                }
            }
            (-14, _) => self.pick(b(0) << 8 | b(1)).await,
            _ => {}
        }
    }
}

/// One connection: handshake and login, then the world.
async fn session(f: Rc<Fake>, mut s: TcpStream) -> Option<()> {
    let _ = s.set_nodelay(true);
    let mut c = Codec::new();
    let hs = [5u8, 11, 22, 33, 44, 55];
    let user = loop {
        match c.parse(&|_, _| true) {
            Some(-27) => {
                let mut o = Out::default();
                o.begin(-27);
                o.b.extend_from_slice(&hs);
                o.end();
                s.write_all(&o.b).await.ok()?;
                c.install_key(derive_key(&hs)?);
            }
            Some(-29) if c.payload.first() == Some(&(-127i8 as u8)) => break Rd::new(&c.payload[1..]).utf().ok()?,
            Some(_) => {}
            None => {
                let n = s.read(c.space()).await.ok().filter(|n| *n > 0)?;
                c.filled(n);
            }
        }
    };
    let mut o = Out::default();
    o.sub(-28, -123);
    for b in &f.blobs {
        o.byte(b[0] as i32);
    }
    o.end();
    c.seal(&mut o.b);
    s.write_all(&o.b).await.ok()?;
    let known = f.heroes.borrow_mut().remove(&user);
    let mut h = known.unwrap_or_else(|| f.hero(&user));
    h.logins += 1;
    let mut conn = Conn {
        f: f.clone(),
        s,
        c,
        h,
        mobs: Vec::new(),
        ground: Vec::new(),
        npcs: Vec::new(),
        pos: (0, 0),
        next_id: 0,
        opened: -1,
        stale: false,
        foe_hp: 0,
        selected: 0,
        jaian: None,
        died: Instant::now(),
        stride: Instant::now(),
    };
    conn.run().await;
    f.heroes.borrow_mut().insert(user, conn.h);
    Some(())
}

pub async fn serve(f: Rc<Fake>, l: TcpListener) {
    while let Ok((s, _)) = l.accept().await {
        tokio::task::spawn_local(session(f.clone(), s));
    }
}

/// `--fake-server PORT`: until killed.
pub fn main(port: u16) {
    let root = ["..", "../..", "../../..", "."].iter().map(std::path::Path::new).find(|p| p.join("server.conf").is_file());
    let Some(f) = root.and_then(Fake::new) else {
        eprintln!("không có dữ liệu game (cache của bot Rust hoặc RMS của Java); chạy từ gốc repo");
        std::process::exit(1);
    };
    let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().build().expect("runtime");
    tokio::task::LocalSet::new().block_on(&rt, async {
        let l = TcpListener::bind(("127.0.0.1", port)).await.expect("cổng đang bận");
        println!("server kịch bản: 127.0.0.1:{} (tài khoản giả: t00, t09x12, t12f, t18…)", port);
        serve(f, l).await;
    });
}
