//! Main tasks 0–17 (`As10.java`, `As20.java`): newbie quests, choosing a class at level 10,
//! and the quests up to level 25. Tasks 12 and 17 have their own files.

use core_::auto::{Client, Res};
use core_::game::Other;
use core_::quest::school_map;
use core_::svc;
use core_::text;
use core_::upkeep::RESERVE_YEN;

use crate::bot::Bot;

const PHAI_MENU: [&str; 7] = ["", "ninja kiem", "ninja phi tieu", "ninja kunai", "ninja cung", "ninja dao", "ninja quat"];
/// First weapon of each class (`As20.fieldAZ`).
const WEAPON: [i32; 7] = [0, 94, 114, 99, 109, 105, 119];
/// HP potion used against the teacher.
const HP_LV10: i32 = 14;
const FULL_ZONE: i8 = 20;

/// What the steps remember between ticks and logins.
#[derive(Default)]
pub struct Memory {
    potions_skip: u64,
    /// Task 14: since when this zone shows no ore, and zones that refused us (zone, until).
    ore_gone: Option<(i32, u64)>,
    closed_zones: Vec<(i32, u64)>,
    friends: Vec<(i32, u64)>,
}

/// Answers of the quiz at task 7, steps 1..=15: (open the menu first, option).
const QUIZ: [(bool, i32); 15] = [
    (true, 1),
    (false, 0),
    (false, 1),
    (false, 1),
    (false, 2),
    (true, 2),
    (false, 0),
    (false, 2),
    (false, 2),
    (false, 1),
    (true, 0),
    (false, 1),
    (false, 2),
    (false, 2),
    (false, 1),
];

/// Next zone after `cur` that is neither full nor refused lately.
fn next_zone(zones: &[i8], cur: i32, closed: &[(i32, u64)], now: u64) -> Option<i32> {
    let n = zones.len() as i32;
    (1..n)
        .map(|k| (cur + k) % n)
        .find(|z| zones[*z as usize] < FULL_ZONE && !closed.iter().any(|c| c.0 == *z && c.1 > now))
}

/// Task 11: the busiest zone that still has room, other than the last one asked for.
fn busiest_zone(zones: &[i8], last: i32) -> Option<i32> {
    (0..zones.len() as i32)
        .filter(|z| *z != last && zones[*z as usize] < FULL_ZONE && zones[*z as usize] > 0)
        .max_by_key(|z| zones[*z as usize])
}

impl Bot {
    pub async fn as20(&mut self, c: &mut Client) -> Res<()> {
        let t = c.g.ctask_id;
        let ix = c.g.main.as_ref().map(|m| m.index);
        // In a private room (teacher fights of task 13) nothing is allowed to pull us out.
        c.hold_map = t == 13 && matches!(c.g.map_id, 56 | 0 | 73);
        self.t12.read_messages(c);

        if t == 17 && ix.is_none() {
            return self.t17.receive(c).await;
        }
        if t == 17 && ix == Some(1) && self.t17.escorting(c) {
            return self.t17.escort(c).await;
        }
        if t < 9 {
            c.hp_pct = Some(50);
            c.mp_pct = Some(50);
        }
        if ix.is_some() && !c.hold_map && self.between_steps(c).await? {
            return Ok(());
        }
        let Some(m) = c.g.main.clone() else {
            if t == 9 && c.g.class_id == 0 {
                return self.class(c).await;
            }
            return c.talk_to_task_npc("nhận nhiệm vụ").await;
        };
        if m.last_step() && !(t == 12 && m.index < 4) && !(t == 13 && m.index == 1) {
            return c.talk_to_task_npc("trả nhiệm vụ").await;
        }
        match t {
            0..=8 => self.newbie(c, t, m.index).await,
            9 if c.g.class_id == 0 => self.class(c).await,
            9 => c.grind(28, -1, -1).await,
            10 => match m.index {
                0 => c.grind(28, 5, -1).await,
                1 => c.grind(4, 6, -1).await,
                _ => c.grind(46, 7, -1).await,
            },
            11 if m.index == 0 => c.grind(28, -1, -1).await,
            11 => self.make_friends(c).await,
            12 => self.task12(c, m.index).await,
            13 if m.index == 0 => c.grind(4, -1, -1).await,
            13 => self.duel(c, m.index).await,
            14 => match m.index {
                0 => c.grind(29, -1, -1).await,
                1 => self.ore(c).await,
                _ => c.grind(40, 15, 213).await,
            },
            15 if m.index == 0 => c.grind(8, -1, -1).await,
            15 => {
                let (map, npc) = c.g.task_place();
                if c.travel(map).await? {
                    c.npc_menu(npc, 0, 0).await?;
                    c.wait_main().await?;
                    c.zone_refresh().await?;
                }
                Ok(())
            }
            16 => match m.index {
                0 => c.grind(8, -1, -1).await,
                1 => c.grind(63, 23, -1).await,
                _ => c.grind(47, 24, -1).await,
            },
            _ => self.t17.step(c, m.index).await,
        }
    }

    /// Everything `As20.fieldAA(Char, byte, byte)` does before the quest step itself.
    async fn between_steps(&mut self, c: &mut Client) -> Res<bool> {
        let t = c.g.ctask_id;
        if self.up.clean_bag(c).await? || self.up.gear(c).await? || self.gift.run(c).await? {
            return Ok(true);
        }
        if t < 9 {
            return self.up.food_in_passing(c).await;
        }
        // Level 10 comes first: a character without a class buys nothing for the road.
        if c.g.class_id == 0 && c.g.level < 10 {
            return Ok(false);
        }
        let reserve = self.t12.luong_reserve(c);
        if self.up.mushroom(c, reserve).await? || self.up.hat(c).await? || self.up.reindeer(c).await? || self.up.lanh(c).await? || self.up.food(c).await? {
            return Ok(true);
        }
        if c.g.class_id != 0 && (self.up.books(c).await? || self.class_weapon(c).await?) {
            return Ok(true);
        }
        self.t12.unlock_exp(c).await
    }

    /// Tasks 0–8 (`As10.fieldAA(Char, byte, byte)`).
    async fn newbie(&mut self, c: &mut Client, t: i32, ix: i32) -> Res<()> {
        let (map, npc) = c.g.task_place();
        match (t, ix) {
            (0, _) => {
                if map < 0 || c.travel(map).await? {
                    self.small_talk(c, npc).await?;
                }
                Ok(())
            }
            (1, _) => {
                let (first, opt) = [(true, 1), (false, 0), (false, 1), (false, 2), (false, 0)][ix.clamp(0, 4) as usize];
                self.answer(c, map, npc, first, opt).await
            }
            (2, 0) => self.use_task_item(c, |typ| typ == 1).await,
            (2, _) => c.grind(22, 0, -1).await,
            (3, 0) => {
                if !c.sh.opts.buy {
                    return Err(c.give_up("nhiệm vụ 3 phải mua thức ăn nhưng đang tắt mua (--no-buy)"));
                }
                if map < 0 || c.travel(map).await? {
                    c.sleep(2000).await?;
                    c.npc_menu(4, 0, 0).await?;
                    svc::buy_item(&mut c.out, 9, 0, 3);
                    c.wait_main().await?;
                }
                Ok(())
            }
            (3, 1) => self.use_task_item(c, |typ| typ == 18).await,
            (3, _) => c.grind(23, ix - 1, -1).await,
            (4, 0) => c.grind(21, -1, -1).await,
            (4, 1) => c.grind(21, 3, 209).await,
            (4, _) => c.grind(23, 4, 210).await,
            (5, 0) => c.grind(20, 3, -1).await,
            (5, _) => c.grind(20, 54, 211).await,
            (6, 0) | (8, 0) => c.grind(26, -1, -1).await,
            (6, _) => {
                c.travel([2, 71, 26][(ix - 1).clamp(0, 2) as usize]).await?;
                c.sleep(500).await
            }
            (7, 0) => c.grind(71, -1, -1).await,
            (7, _) => {
                let (first, opt) = QUIZ[(ix - 1).clamp(0, 14) as usize];
                self.answer(c, map, npc, first, opt).await
            }
            _ => {
                if c.travel(map).await? {
                    c.npc_open(npc).await?;
                    self.small_talk(c, npc).await?;
                    c.sleep(1000).await?;
                }
                Ok(())
            }
        }
    }

    /// The NPC's "Nói chuyện" menu entry.
    async fn small_talk(&mut self, c: &mut Client, npc: i32) -> Res<()> {
        let d = c.g.data.clone().unwrap();
        let row = d.npc_menus.get(npc.max(0) as usize).and_then(|m| m.iter().position(|r| r.first().is_some_and(|s| s == "Nói chuyện")));
        match row {
            Some(row) => {
                c.npc_menu(npc, row as i32, 0).await?;
                c.wait_main().await?;
            }
            None => {
                if c.every("no-talk", 30_000) {
                    lg!(c.log, "RUST NPC {} không có mục \"Nói chuyện\"", npc);
                }
            }
        }
        Ok(())
    }

    /// One answer of an NPC quiz. Java repeats it every 100 ms until the step moves; here one
    /// answer is sent and waited for, so that it never lands on the next question.
    async fn answer(&mut self, c: &mut Client, map: i32, npc: i32, first: bool, opt: i32) -> Res<()> {
        if map >= 0 && !c.travel(map).await? {
            return Ok(());
        }
        c.npc_stand(npc).await?;
        if first {
            c.ask_task(npc, opt).await?;
        } else {
            svc::get_task(&mut c.out, npc, opt);
            c.wait_main().await?;
        }
        Ok(())
    }

    /// Steps 2.0 (put the weapon on) and 3.1 (eat).
    async fn use_task_item(&mut self, c: &mut Client, typ: impl Fn(i8) -> bool) -> Res<()> {
        match c.g.bag_where(|_, t, _| typ(t.typ)) {
            Some(slot) => {
                lg!(c.log, "UPLEVEL TASK{} use slot={}", c.g.ctask_id, slot);
                svc::use_item(&mut c.out, slot as i32);
            }
            None => {
                if c.every("task-item", 5000) {
                    lg!(c.log, "UPLEVEL TASK{} missing required item", c.g.ctask_id);
                }
            }
        }
        c.wait_main().await?;
        Ok(())
    }

    /// Put the class's first weapon on when the hand is empty (tasks 9 and 13; the upgrade of
    /// task 12 takes it off on purpose).
    async fn class_weapon(&mut self, c: &mut Client) -> Res<bool> {
        if c.g.ctask_id == 12 || c.g.body[1].is_some() {
            return Ok(false);
        }
        let Some(slot) = WEAPON.get(c.g.class_id as usize).and_then(|w| c.g.bag_find(*w)) else { return Ok(false) };
        lg!(c.log, "UPLEVEL TASK{} mặc vũ khí phái ô {}", c.g.ctask_id, slot);
        c.use_slot(slot, 3000).await
    }

    /// Task 9 without a class: level 10 on map 26, then join the school of the chosen class.
    async fn class(&mut self, c: &mut Client) -> Res<()> {
        if c.g.level < 10 {
            return c.grind(26, -1, -1).await;
        }
        let me = c.phai() as usize;
        let npc = [9, 9, 9, 10, 10, 11, 11][me];
        let option = 1 - me as i32 % 2;
        if let Some(w) = c.g.body[1] {
            lg!(c.log, "UPLEVEL AS20 unequip-before-class item={}", w.tpl);
            svc::item_body_to_bag(&mut c.out, 1);
            c.poll_until(3000, |c| c.g.body[1].is_none()).await?;
            return Ok(());
        }
        if !c.travel(school_map(me as i32)).await? {
            return Ok(());
        }
        c.npc_menu(5, 1, 0).await?; // save point
        for slot in 0..c.g.bag.len() {
            if c.g.bag_tpl(slot).is_some_and(|(_, t)| matches!(t.typ, 22 | 27)) {
                svc::use_item(&mut c.out, slot as i32);
            }
        }
        c.sleep(1000).await?;

        // The server answers "Nhập học" with a menu of its own (cmd 63): choose by its text.
        let mark = c.g.seq.menu;
        c.npc_menu(npc, 1, option).await?;
        let weapon = WEAPON[me];
        c.poll_until(15_000, |c| c.g.seq.menu != mark || c.g.bag_find(weapon).is_some()).await?;
        if c.g.seq.menu != mark {
            let (cmd, list) = c.g.menu.clone();
            let at = list.iter().position(|s| text::fold(s).contains(PHAI_MENU[me]));
            lg!(c.log, "UPLEVEL MENU cmd={} npc={} {:?} -> {:?}", cmd, npc, list, at);
            if let Some(i) = at {
                svc::menu(&mut c.out, 0, npc, i as i32, 0);
            }
        }
        if c.wait_bag(weapon, 15_000).await?.is_none() {
            lg!(c.log, "UPLEVEL CLASS timeout phái={} chưa nhận vũ khí {} class={}; thử lại", me, weapon, c.g.class_id);
            return Ok(());
        }
        lg!(c.log, "UPLEVEL CLASS xong class={} vũ khí {}", c.g.class_id, weapon);
        self.up.books(c).await?;
        if let Some(slot) = c.g.bag_find(weapon) {
            svc::use_item(&mut c.out, slot as i32);
            c.poll_until(3000, |c| c.g.body[1].is_some()).await?;
        }
        c.choose_skill();
        c.npc_menu(4, 0, 0).await?;
        if c.sh.opts.sell {
            for slot in (0..c.g.bag.len()).rev() {
                let Some((it, t)) = c.g.bag_tpl(slot) else { continue };
                if it.tpl as i32 != weapon && (t.typ < 10 || matches!(t.typ, 16 | 17) || it.tpl == 23) {
                    lg!(c.log, "UPLEVEL CLASS bán đồ cũ id={} ô {} sl={}", it.tpl, slot, it.qty);
                    svc::sale_item(&mut c.out, slot as i32, it.qty);
                }
            }
        }
        let mark = c.g.seq.sort;
        svc::bag_sort(&mut c.out);
        c.poll_until(3000, |c| c.g.seq.sort != mark).await?;
        Ok(())
    }

    /// Task 11, step 1: befriend whoever is around, zone after zone.
    async fn make_friends(&mut self, c: &mut Client) -> Res<()> {
        let now = c.now();
        self.mem.friends.retain(|f| now - f.1 < 60_000);
        let new: Vec<Other> =
            c.g.chars.iter().filter(|o| o.id > 0 && !self.mem.friends.iter().any(|f| f.0 == o.id)).cloned().collect();
        for o in &new {
            svc::add_friend(&mut c.out, &o.name);
            self.mem.friends.push((o.id, now));
        }
        if c.every("friends", 10_000) {
            lg!(c.log, "UPLEVEL TASK11 kết bạn: map={} khu={} người mới={}", c.g.map_id, c.g.zone_id, new.len());
        }
        c.wait_main().await?;
        if c.g.main.as_ref().is_none_or(|m| m.id != 11 || m.last_step()) || c.zone_list().await?.is_none() {
            return Ok(());
        }
        if let Some(z) = busiest_zone(&c.g.zones, c.g.zone_id) {
            svc::request_change_zone(&mut c.out, z, -1);
            c.wait_map().await?;
        }
        Ok(())
    }

    /// Task 13, steps 1–3: beat a teacher in a private room (maps 56, 0, 73).
    async fn duel(&mut self, c: &mut Client, ix: i32) -> Res<()> {
        let room = [56, 0, 73][(ix - 1).clamp(0, 2) as usize];
        if c.g.map_id != room {
            let (map, npc) = c.g.task_place();
            if !c.travel(map).await? {
                return Ok(());
            }
            // 50 level-10 potions for the first teacher, 10 potions of any kind for the others.
            let (have, enough, want) = if ix == 1 {
                (c.g.bag_qty(HP_LV10), 1, 50)
            } else {
                let n = c.g.potion_count(16);
                (n, 10, 10 - n)
            };
            let rich = c.g.yen >= RESERVE_YEN + 1000;
            if have < enough && c.now() >= self.mem.potions_skip && c.g.npc_nearest(3).is_some() {
                let got = if rich { c.buy_potions(want, |id, _| (id as i32 == HP_LV10).then_some(0)).await? } else { None };
                if got.is_none() {
                    lg!(c.log, "UPLEVEL TASK13 không mua được bình HP (yên={}); đánh luôn, 10 phút sau xem lại", c.g.yen);
                    self.mem.potions_skip = c.now() + 600_000;
                }
                return Ok(());
            }
            if c.npc_stand(npc).await? {
                c.npc_menu(npc, 4, 0).await?;
                c.sleep(500).await?;
                svc::get_task(&mut c.out, npc, 0);
                c.wait_map().await?;
            }
            return Ok(());
        }
        // Inside.
        let pct = |a: i32, b: i32| a as i64 * 100 / b.max(1) as i64;
        let brew = c.g.bag_find(HP_LV10).filter(|_| ix == 1);
        if let Some(slot) = brew.filter(|_| pct(c.g.hp, c.g.max_hp) < 90) {
            if c.every("duel-hp", 1000) {
                svc::use_item(&mut c.out, slot as i32);
            }
        } else if pct(c.g.hp, c.g.max_hp) < 50 && c.every("duel-hp", 1000) {
            c.use_potion(16);
        }
        if pct(c.g.mp, c.g.max_mp) < 50 && c.every("duel-mp", 1000) {
            c.use_potion(17);
        }
        let Some(foe) = c.g.chars.iter().find(|o| o.hp > 0 && !o.dead && !o.invisible).cloned() else {
            if c.every("duel-foe", 10_000) {
                lg!(c.log, "UPLEVEL TASK13 phòng {}: chưa thấy thầy", room);
            }
            return Ok(());
        };
        c.attack_char(&foe).await
    }

    /// Task 14, step 1: ore (212) lies on map 29; when a zone runs out, go to the next one.
    async fn ore(&mut self, c: &mut Client) -> Res<()> {
        if !c.travel(29).await? {
            return Ok(());
        }
        let (mx, my) = (c.g.x, c.g.y);
        let room = c.g.free_slots() > 2 || c.g.bag_find(212).is_some();
        let near = c.g.items.iter().filter(|i| i.tpl == 212 && !i.ak && room).min_by_key(|i| {
            let (dx, dy) = (i.x_end - mx, i.y_end - my);
            dx * dx + dy * dy
        });
        if let Some(it) = near.copied() {
            self.mem.ore_gone = None;
            if !c.near(it.x_end, it.y_end, 22) {
                c.move_to(it.x_end, it.y_end).await?;
                return Ok(());
            }
            svc::pick_item(&mut c.out, it.id as i32);
            c.poll_until(5000, |c| !c.g.items.iter().any(|i| i.id == it.id)).await?;
            return Ok(());
        }
        let (now, zone) = (c.now(), c.g.zone_id);
        match self.mem.ore_gone {
            Some((z, t)) if z == zone && now - t >= 2500 => {}
            Some((z, _)) if z == zone => return Ok(()),
            _ => {
                self.mem.ore_gone = Some((zone, now));
                return Ok(());
            }
        }
        self.mem.ore_gone = Some((zone, now));
        let Some(item) = c.zone_list().await? else {
            if c.every("ore-zone", 10_000) {
                lg!(c.log, "UPLEVEL TASK14 không mở được danh sách khu map={} zone={}", c.g.map_id, zone);
            }
            return Ok(());
        };
        let Some(to) = next_zone(&c.g.zones, zone, &self.mem.closed_zones, now) else {
            lg!(c.log, "UPLEVEL TASK14 zone all full/blocked; stay zone={}", zone);
            return Ok(());
        };
        svc::request_change_zone(&mut c.out, to, item);
        c.wait_map().await?;
        let ok = c.g.zone_id == to;
        lg!(c.log, "UPLEVEL TASK14 zone switch {} -> {} {}", zone, to, if ok { "entered" } else { "refused; block 60s" });
        if !ok {
            self.mem.closed_zones.retain(|z| z.1 > now);
            self.mem.closed_zones.push((to, now + 60_000));
        }
        self.mem.ore_gone = None;
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn zones() {
        assert_eq!(next_zone(&[5, 20, 7, 0], 0, &[], 100), Some(2));
        assert_eq!(next_zone(&[5, 20, 7, 0], 0, &[(2, 200)], 100), Some(3));
        assert_eq!(next_zone(&[5, 20, 7, 0], 0, &[(2, 50)], 100), Some(2));
        assert_eq!(next_zone(&[5, 20], 0, &[], 100), None);
        assert_eq!(busiest_zone(&[5, 20, 19, 3], 0), Some(2));
        assert_eq!(busiest_zone(&[5, 20, 19, 3], 2), Some(0));
        assert_eq!(busiest_zone(&[0, 25], 1), None);
    }
}
