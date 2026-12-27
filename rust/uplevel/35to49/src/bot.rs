//! One character on tasks 24–32: the upkeep of `As35`, then the step of the task
//! (`Uplevel35to49.java`, `Uplevel49Task.java`, `tasks/TaskKirin*.java`, `tasks/TaskSoba*.java`).

use std::collections::BTreeMap;

use core_::auto::{Client, Res};
use core_::game::MainTask;
use core_::quest::school_map;
use core_::svc;
use core_::upkeep::{pick_gear, Upkeep};

use crate::daily::Daily;
use crate::farm::{Farm, Picker};
use crate::treasure::Treasure;

pub const FIRST_TASK: i32 = 24;
pub const LAST_TASK: i32 = 32;

/// Level each task waits for, and the map to reach it on (`Uplevel49Kit.levelMap`).
const LEVEL: [(i32, i32); 9] = [(35, 52), (37, 52), (38, 64), (39, 64), (41, 15), (43, 15), (45, 15), (47, 41), (49, 41)];

const CRYSTAL: i32 = 236;
/// What Kirin hands out for task 27: each frozen bat takes one.
const CRYSTAL_NEUTRAL: i32 = 237;
const CRYSTAL_MAP: i32 = 64;
/// A zone without a crystal for this long is left.
const NO_CRYSTAL_MS: u64 = 3000;
const BATS: [i32; 2] = [238, 239];
const KIRIN: (i32, i32) = (10, 19);
const ELITE: (i32, i32) = (15, 44);
/// "Lệnh bài hoàn thành": finishes the main task in hand (seen live: 29 → 30).
const TOKEN: i32 = 663;
const SOBA: (i32, i32) = (38, 20);
const ROD: i32 = 266;
/// Ground below the waterfall of map 38. In the air (y 348) the server answers but nothing bites.
const FALLS: (i32, i32) = (180, 360);

/// Per task; forgotten when the task or the login changes, like a new `As35`.
#[derive(Default)]
struct Step {
    farm: Farm,
    /// Task 26: zone and since when it shows no crystal, a crystal was seen, time spent on the map without one.
    zone: (i32, u64),
    seen: bool,
    searching: (u64, u64),
    /// Tasks 27 and 32: the chest was looked into; asked the NPC so many times, last at.
    box_checked: bool,
    asks: (u32, u64),
    /// Task 32: casts, casts in a row without an answer.
    casts: u32,
    stalls: u32,
}

#[derive(Default)]
pub struct Bot {
    up: Upkeep,
    gear: Picker,
    task: i32,
    step: Step,
    treasure: Treasure,
    daily: Daily,
    /// Bag at the last change of step, for the log (`Uplevel35to49.onTaskStep`).
    bag: ((i32, i32), BTreeMap<i16, i32>),
}

fn bag_now(c: &Client) -> BTreeMap<i16, i32> {
    let mut m = BTreeMap::new();
    for i in c.g.bag.iter().flatten() {
        *m.entry(i.tpl).or_default() += i.qty.max(1);
    }
    m
}

/// `+1 266:Cần câu; -100 236:Tinh thể băng`
fn bag_diff(c: &Client, a: &BTreeMap<i16, i32>, b: &BTreeMap<i16, i32>) -> String {
    let mut ids: Vec<i16> = a.keys().chain(b.keys()).copied().collect();
    ids.sort_unstable();
    ids.dedup();
    let qty = |m: &BTreeMap<i16, i32>, i: i16| m.get(&i).copied().unwrap_or(0);
    let v: Vec<String> = ids
        .into_iter()
        .map(|i| (i, qty(b, i) - qty(a, i)))
        .filter(|(_, n)| *n != 0)
        .map(|(i, n)| format!("{:+} {}:{}", n, i, c.g.d().item_name(i)))
        .collect();
    if v.is_empty() { "không đổi".into() } else { v.join("; ") }
}

impl Bot {
    /// After every login.
    pub fn enter(&mut self, c: &mut Client) {
        self.task = 0;
        self.daily = Daily::default();
        c.choose_skill();
        lg!(c.log, "UPLEVEL49 GAME READY {} level={} ctaskId={} phase=run", c.g.name, c.g.level, c.g.ctask_id);
    }

    pub fn stage(&self) -> &'static str {
        "as49"
    }

    pub async fn tick(&mut self, c: &mut Client) -> Res<()> {
        if c.g.hp <= 0 {
            return c.revive().await;
        }
        let t = c.g.ctask_id;
        if self.task != t {
            self.task = t;
            self.step = Step::default();
            self.treasure.restart();
        }
        (c.hold_map, c.boss_zones) = (false, false);
        c.auto_use();
        self.up.skills(c);
        self.log_step(c);
        if self.up.round(c).await? {
            return Ok(());
        }
        let Some(m) = c.g.main.clone() else {
            return c.talk_to_task_npc("nhận nhiệm vụ").await;
        };
        if m.last_step() {
            return c.talk_to_task_npc("trả nhiệm vụ").await;
        }
        // Potions only where we pass by anyway: the school we revive at or buy food in.
        let school = school_map(c.g.class_id);
        if c.g.map_id == school && !self.up.stock(c, school).await? {
            return Ok(());
        }
        let wanted = |c: &Client, id: i32| pick_gear(&c.g, id as i16);
        if c.g.free_slots() > 0 && self.gear.tick(c, "GEAR", wanted, 400, None).await? {
            return Ok(());
        }
        if m.index == 0 {
            let (level, map) = LEVEL[(t - FIRST_TASK).clamp(0, 8) as usize];
            if c.g.level < level {
                return c.grind(map, -1, -1).await;
            }
            return c.talk_to_task_npc(&format!("đủ level {}", level)).await;
        }
        let farm = &mut self.step.farm;
        match (t, m.index) {
            (24, 1) => self.treasure.find(c).await,
            (25, 1) => farm.tick(c, "K37", &m, 13, 37, &[], "diệt Rết tinh").await,
            (25, 2) => farm.tick(c, "K37", &m, 52, 38, &[], "diệt Dơi vàng").await,
            (26, 1) => self.step.crystals(c, &m).await,
            (27, 1) => self.step.bats(c, &m).await,
            (28, 1) => farm.tick(c, "S41", &m, 14, 42, &[], "diệt Ốc ma").await,
            (28, 2) => farm.tick(c, "S41", &m, 15, 43, &[], "diệt Chuột chũi").await,
            (29, 1) => self.step.elites(c, &m).await,
            (30, _) => self.daily.step(c, &m).await,
            (31, 1) => farm.tick(c, "S47", &m, 16, 47, &[264], "nhặt Giỏ Cá hổ").await,
            (31, 2) => farm.tick(c, "S47", &m, 68, 48, &[265], "nhặt Giỏ Rắn tía").await,
            (32, 1) => self.step.fish(c).await,
            _ => {
                if c.every("no-logic", 10_000) {
                    lg!(c.log, "UPLEVEL49 NV{} bước {} chưa có logic: {:?}", t, m.index, m.subs);
                }
                Ok(())
            }
        }
    }

    /// What the server gave and took at each step: the only trace of how a quest item is used.
    fn log_step(&mut self, c: &mut Client) {
        let key = (c.g.ctask_id, c.g.main.as_ref().map(|m| m.index).unwrap_or(-1));
        if self.bag.0 == key {
            return;
        }
        let now = bag_now(c);
        if self.bag.0 .0 > 0 {
            let d = bag_diff(c, &self.bag.1, &now);
            lg!(c.log, "UPLEVEL49 STEP {}:{} -> {}:{} túi: {}", self.bag.0 .0, self.bag.0 .1, key.0, key.1, d);
        }
        self.bag = (key, now);
    }
}

impl Step {
    /// Task 26: 100 crystals lying on the ground of map 64, three per zone at fixed places.
    async fn crystals(&mut self, c: &mut Client, m: &MainTask) -> Res<()> {
        let now = c.now();
        if c.g.map_id == CRYSTAL_MAP {
            if self.searching.1 > 0 && now - self.searching.1 < 5000 {
                self.searching.0 += now - self.searching.1;
            }
            if !self.seen {
                if let Some(i) = c.ground(|id, _, _| id == CRYSTAL) {
                    self.seen = true;
                    lg!(c.log, "UPLEVEL49 K38 THẤY Tinh thể băng trên đất @{},{} khu {}", i.x_end, i.y_end, c.g.zone_id);
                }
            }
            let here = self.farm.picker.has(c, &[CRYSTAL]);
            self.farm.hop.keep(here);
            c.mark_zone(!here);
            // One that comes back in time starts the wait again.
            if here || c.g.zone_id != self.zone.0 || self.zone.1 == 0 {
                self.zone = (c.g.zone_id, now);
            }
            if now - self.zone.1 > NO_CRYSTAL_MS {
                let why = format!("khu {} hết Tinh thể băng nhặt được", c.g.zone_id);
                self.farm.hop.request(c, why);
            }
        } else {
            self.zone.1 = 0;
        }
        self.searching.1 = now;
        if m.count <= 0 && !self.seen && self.searching.0 > 30 * 60_000 {
            return Err(c.give_up("nhiệm vụ 26: ở map 64 hơn 30 phút không thấy Tinh thể băng (236) trên đất, tiến độ 0"));
        }
        // The next crystals are in the next zone: hop often.
        (self.farm.hop.cooldown, self.farm.hop.per_hour) = (5000, 300);
        self.farm.tick(c, "K38", m, CRYSTAL_MAP, -1, &[CRYSTAL], "nhặt Tinh thể băng").await
    }

    /// Task 27: bodies of fire bats. Picking one without a crystal in the bag costs 1,000 HP, so
    /// never go there without.
    async fn bats(&mut self, c: &mut Client, m: &MainTask) -> Res<()> {
        if c.g.bag_find(CRYSTAL_NEUTRAL).or(c.g.bag_find(CRYSTAL)).is_some() {
            return self.farm.tick(c, "K39", m, 14, 41, &BATS, "nhặt Xác dơi lửa").await;
        }
        if !self.box_checked {
            self.box_checked = true;
            let mut got = c.take_from_box(CRYSTAL_NEUTRAL).await?;
            if got.is_none() {
                got = c.take_from_box(CRYSTAL).await?;
            }
            lg!(c.log, "UPLEVEL49 K39 túi không có Tinh thể băng -> rương: {}", if got.is_some() { "có" } else { "không có" });
            return Ok(());
        }
        if self.asks.0 >= 2 && c.now() - self.asks.1 >= 8000 {
            return Err(c.give_up("nhiệm vụ 27: túi và rương không có Tinh thể băng (236/237), Kirin không đưa thêm"));
        }
        if c.travel(KIRIN.0).await? && c.npc_stand(KIRIN.1).await? && c.now() - self.asks.1 >= 8000 {
            self.asks = (self.asks.0 + 1, c.now());
            lg!(c.log, "UPLEVEL49 K39 hỏi Kirin lần {} (thiếu Tinh thể băng)", self.asks.0);
            c.ask_task(KIRIN.1, 0).await?;
        }
        Ok(())
    }

    /// Task 29: ten elite Dù ma (same template, `level_boss` 1), or a token that ends the task.
    async fn elites(&mut self, c: &mut Client, m: &MainTask) -> Res<()> {
        if self.use_token(c, m).await? {
            return Ok(());
        }
        if c.g.map_id == ELITE.0 {
            let now = c.now();
            let there = c.g.mobs.iter().any(|b| b.tpl as i32 == ELITE.1 && b.level_boss == 1 && b.hp > 0 && b.status > 1);
            if there || c.g.zone_id != self.zone.0 || self.zone.1 == 0 {
                self.zone = (c.g.zone_id, now);
            } else if now - self.zone.1 > 240_000 {
                self.zone.1 = now;
                self.farm.hop.request(c, "không thấy Dù ma tinh anh 240s".into());
            }
        }
        // Elites are few: give them twice the time before calling the zone dead.
        self.farm.hop.stall = 360_000;
        self.farm.tick(c, "S43", m, ELITE.0, ELITE.1, &[], "diệt Dù ma tinh anh").await
    }

    /// Once per character, remembered on disk: a second one would be spent for nothing.
    async fn use_token(&mut self, c: &mut Client, m: &MainTask) -> Res<bool> {
        if !c.sh.opts.token {
            return Ok(false);
        }
        let Some(slot) = c.g.bag_find(TOKEN) else { return Ok(false) };
        let name: String = c.g.name.chars().filter(|x| x.is_alphanumeric()).collect();
        let mark = c.log.dir.join(format!("lenhbai-{}", name));
        if mark.exists() || std::fs::write(&mark, core_::logx::date_time()).is_err() {
            return Ok(false);
        }
        lg!(c.log, "UPLEVEL49 S43 LỆNH BÀI dùng Lệnh bài hoàn thành id={} bagIndex={}", TOKEN, slot);
        svc::use_item(&mut c.out, slot as i32);
        let (t, ix) = (c.g.ctask_id, m.index);
        let ok = c.poll_until(8000, |c| c.g.ctask_id != t || c.g.main.as_ref().map(|m| m.index) != Some(ix)).await?;
        lg!(c.log, "UPLEVEL49 S43 LỆNH BÀI {}", if ok { "server đã đổi bước" } else { "không tác dụng, đi săn tinh anh" });
        Ok(true)
    }

    /// Task 32: cast the rod below the falls until something bites. A miss takes the rod; Soba
    /// gives another for free.
    async fn fish(&mut self, c: &mut Client) -> Res<()> {
        if !c.travel(SOBA.0).await? {
            return Ok(());
        }
        let Some(slot) = c.g.bag_find(ROD) else { return self.ask_rod(c).await };
        self.asks.0 = 0;
        if self.casts >= 300 {
            return Err(c.give_up("nhiệm vụ 32: đã câu 300 lần chưa xong bước"));
        }
        if (c.g.x - FALLS.0).abs() > 24 || (c.g.y - FALLS.1).abs() > 6 {
            c.move_to(FALLS.0, FALLS.1).await?;
            return Ok(());
        }
        self.casts += 1;
        lg!(c.log, "UPLEVEL49 S49 CÂU lần {} Cần câu bagIndex={} tại ({},{})", self.casts, slot, c.g.x, c.g.y);
        let (before, t0) = (c.g.bag_qty(ROD), c.now());
        svc::use_item(&mut c.out, slot as i32);
        // Stand still until the server takes the rod back or moves the step on.
        let step = |c: &Client| c.g.main.as_ref().map(|m| m.index);
        let answered = c.poll_until(8000, |c| c.g.bag_qty(ROD) != before || step(c) != Some(1)).await?;
        lg!(c.log, "UPLEVEL49 S49 KẾT QUẢ lần {} sau {}ms: Cần câu {} -> {}", self.casts, c.now() - t0, before, c.g.bag_qty(ROD));
        self.stalls = if answered { 0 } else { self.stalls + 1 };
        if self.stalls >= 5 {
            return Err(c.give_up("nhiệm vụ 32: 5 lần dùng Cần câu liền server không phản hồi"));
        }
        Ok(())
    }

    async fn ask_rod(&mut self, c: &mut Client) -> Res<()> {
        if c.now() - self.asks.1 < 8000 {
            return Ok(());
        }
        if self.asks.0 >= 3 {
            return Err(c.give_up("nhiệm vụ 32: xin Soba 3 lần không nhận được Cần câu (266)"));
        }
        self.asks = (self.asks.0 + 1, c.now());
        lg!(c.log, "UPLEVEL49 S49 xin Cần câu Soba lần {} (đã câu {} lần)", self.asks.0, self.casts);
        if c.npc_open(SOBA.1).await? {
            svc::menu(&mut c.out, 0, SOBA.1, 0, 0);
            c.wait_bag(ROD, 5000).await?;
        }
        Ok(())
    }
}
