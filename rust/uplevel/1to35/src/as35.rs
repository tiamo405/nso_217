//! Main tasks 18–23, level 25 → 35 (`As35.java` and `TaskBaRei26/27/29`,
//! `TaskMatsurugi30/32/35`, `M35HpPotions`).

use core_::auto::{Client, Res};
use core_::quest::ANY;
use core_::svc;
use core_::upkeep::affordable;

use crate::bot::Bot;

/// Cave of the boar leader (task 20) and the room behind the door (task 23). Another map is
/// learnt when the talk / the key leads somewhere else.
const CAVE: i32 = 74;
const ROOM: i32 = 78;
const DOOR: (i32, i32, i32) = (35, 1861, 432);
const WATER: (i32, i32, i32) = (63, 1885, 336);
const AXE: i32 = 221;
const MAP_SCROLL: i32 = 232;
const MP_POTION: i32 = 20;

const LABELS: [&str; 6] = ["BaRei26", "BaRei27", "BaRei29", "Matsurugi30", "Matsurugi32", "Matsurugi35"];

#[derive(Default)]
pub struct As35 {
    started: bool,
    task: i32,
    /// Quest item looked up by name for the step (task, index).
    item: ((i32, i32), i32),
    /// Private map of this task, and when we last did what leads into it.
    hidden: i32,
    opened: u64,
    last_map: i32,
    /// Task 22: keys so far, since when.
    keys: (i32, u64),
    potion_fails: u32,
    potion_retry: u64,
    potion_cap: i32,
}

/// First item whose name contains `part` (`As35.itemIdByName`).
fn item_by_name(c: &Client, part: &str) -> i32 {
    c.g.d().item_names.iter().position(|n| n.to_lowercase().contains(part)).map(|i| i as i32).unwrap_or(-1)
}

fn is_door_key(id: i32, name: &str) -> bool {
    let n = name.to_lowercase();
    // 230 is collected in task 22, 846 is the lucky key.
    id != 230 && id != 846 && (n.contains("chìa khóa") || n.contains("chìa khoá"))
}

fn is_bottle(typ: i8, name: &str) -> bool {
    typ != 16 && typ != 17 && name.to_lowercase().contains("bình")
}

impl Bot {
    pub async fn as35(&mut self, c: &mut Client) -> Res<()> {
        let t = c.g.ctask_id;
        if !self.t35.started {
            self.t35.started = true;
            lg!(c.log, "UPLEVEL35 START {} level={} ctaskId={} class={}", c.g.name, c.g.level, t, c.g.class_id);
        }
        if self.t35.task != t {
            self.t35.task = t;
            self.t35.hidden = if t == 20 { CAVE } else { ROOM };
            self.t35.opened = 0;
            self.t35.keys = (-1, c.now());
            lg!(c.log, "UPLEVEL35 TASK {} ctaskId={} level={}", LABELS[(t - 18).clamp(0, 5) as usize], t, c.g.level);
        }
        self.t35.learn_hidden(c, t);
        c.hold_map = matches!(t, 20 | 23) && c.g.map_id == self.t35.hidden;
        if self.up.mushroom(c, 0).await?
            || self.up.hat(c).await?
            || self.up.food(c).await?
            || self.up.books(c).await?
            || self.up.clean_bag(c).await?
            || self.up.gear(c).await?
        {
            return Ok(());
        }
        let Some(m) = c.g.main.clone() else {
            return c.talk_to_task_npc("nhận nhiệm vụ").await;
        };
        if m.last_step() {
            return c.talk_to_task_npc("trả nhiệm vụ").await;
        }
        if m.index == 0 {
            let (level, map) = [(26, 50), (27, 50), (29, 49), (30, 34), (32, 35), (34, 35)][(t - 18).clamp(0, 5) as usize];
            if c.g.level < level {
                return c.grind(map, -1, -1).await;
            }
            return c.talk_to_task_npc(&format!("đủ level {}", level)).await;
        }
        let key = (t, m.index);
        if self.t35.item.0 != key {
            let id = match key {
                (18, 1) => item_by_name(c, "hầu tửu"),
                (18, 2) => item_by_name(c, "châu chấu"),
                _ => -1,
            };
            self.t35.item = (key, id);
        }
        let item = self.t35.item.1;
        match key {
            (18, 1) => c.grind(50, 26, item).await,
            (18, 2) => c.grind(11, 27, item).await,
            (19, 1) => self.t35.fetch_water(c, m.count).await,
            (20, 1) => self.t35.boar(c).await,
            (21, 1) => c.grind(51, 30, -1).await,
            (21, 2) => c.grind(34, 31, -1).await,
            (22, 1) => self.t35.collect_keys(c, m.count).await,
            (23, 1) => self.t35.door(c).await,
            _ => {
                if c.every("no-logic", 10_000) {
                    lg!(c.log, "UPLEVEL35 NV{} bước {} chưa có logic: {:?}", t, m.index, m.subs);
                }
                Ok(())
            }
        }
    }
}

impl As35 {
    /// The private map is where we land right after the talk (task 20) or the key (task 23).
    fn learn_hidden(&mut self, c: &mut Client, t: i32) {
        let (map, was) = (c.g.map_id, std::mem::replace(&mut self.last_map, c.g.map_id));
        let from = match t {
            20 => 8,
            23 => DOOR.0,
            _ => return,
        };
        // Dying on the way back to town is not an entrance.
        let town = core_::route::is_truong(map) || core_::route::is_lang(map);
        if map != was && was == from && !town && self.opened > 0 && c.now() - self.opened < 30_000 && self.hidden != map {
            self.hidden = map;
            lg!(c.log, "UPLEVEL35 HIDDEN map ẩn = {}", map);
        }
    }

    /// Task 19: fill the bottles at the spring of map 63.
    async fn fetch_water(&mut self, c: &mut Client, count: i32) -> Res<()> {
        if !c.travel(WATER.0).await? {
            return Ok(());
        }
        if !c.near(WATER.1, WATER.2, 24) {
            c.move_to(WATER.1, WATER.2).await?;
            return Ok(());
        }
        let Some(slot) = c.g.bag_where(|_, t, n| is_bottle(t.typ, n)) else {
            if c.every("water-box", 60_000) {
                lg!(c.log, "WATER không còn bình trong túi, xem rương");
                if c.load_box().await? {
                    let d = c.g.data.clone().unwrap();
                    let bottle = |i: &core_::game::Item| is_bottle(d.item(i.tpl).map(|t| t.typ).unwrap_or(16), d.item_name(i.tpl));
                    let id = c.g.boxx.iter().flatten().flatten().find(|i| bottle(i)).map(|i| i.tpl);
                    if let Some(id) = id {
                        c.take_from_box(id as i32).await?;
                    }
                }
            }
            return Ok(());
        };
        let it = c.g.bag_item(slot).unwrap();
        lg!(c.log, "WATER dùng bình id={} bagIndex={} sl={} count={}", it.tpl, slot, it.qty, count);
        svc::use_item(&mut c.out, slot as i32);
        let done = c
            .poll_until(6000, |c| {
                c.g.main.as_ref().is_none_or(|m| m.count != count || m.index != 1) || c.g.bag_qty(it.tpl as i32) < it.qty
            })
            .await?;
        lg!(c.log, "WATER {} bìnhCòn={}", if done { "xong" } else { "hết thời gian chờ" }, c.g.bag_qty(it.tpl as i32));
        Ok(())
    }

    /// Task 20: Fujiwara (map 8) sends us into the boar's cave; bring the axe back.
    async fn boar(&mut self, c: &mut Client) -> Res<()> {
        if c.g.map_id == self.hidden {
            return match c.ground(|id, name, _| id == AXE || name.contains("rìu")) {
                Some(axe) => c.pick_quest_item(axe).await,
                None => c.pick_and_fight(AXE, -1, ANY).await,
            };
        }
        if !c.travel(8).await? || !c.npc_stand(15).await? {
            return Ok(());
        }
        if c.now() - self.opened >= 6000 {
            self.opened = c.now();
            lg!(c.log, "BOAR nói chuyện Fujiwara npc=15");
            c.ask_task(15, 0).await?;
        }
        Ok(())
    }

    /// Task 22: keys (230) from the mobs of map 35; three minutes without one = another zone.
    async fn collect_keys(&mut self, c: &mut Client, count: i32) -> Res<()> {
        if self.keys.0 != count || c.g.map_id != 35 {
            self.keys = (count, c.now());
        } else if c.now() - self.keys.1 > 180_000 {
            lg!(c.log, "Matsurugi32 count={} đứng yên 180s ở khu {} -> đổi khu", count, c.g.zone_id);
            self.keys.1 = c.now();
            for _ in 0..3 {
                let zone = c.g.zone_id;
                c.change_zone(zone).await?;
                if c.g.zone_id != zone {
                    break;
                }
            }
            return Ok(());
        }
        let on_ground = c.ground(|_, n, _| n.contains("cơ quan") && n.contains("chìa kh")).map(|i| i.tpl as i32);
        c.grind(35, 33, on_ground.unwrap_or(230)).await
    }

    /// Task 23: open the door of map 35 with Matsurugi's key, kill everything behind it, take
    /// the map scroll.
    async fn door(&mut self, c: &mut Client) -> Res<()> {
        if c.g.map_id == self.hidden {
            self.sip(c);
            return match c.ground(|id, _, typ| id == MAP_SCROLL || typ == 25) {
                Some(loot) => c.pick_quest_item(loot).await,
                None => {
                    if c.every("m35-fight", 5000) {
                        let alive = c.g.mobs.iter().filter(|m| m.hp > 0).count();
                        lg!(c.log, "M35 đánh map ẩn {} quái còn {}/{} hp={}/{}", c.g.map_id, alive, c.g.mobs.len(), c.g.hp, c.g.max_hp);
                    }
                    c.pick_and_fight(MAP_SCROLL, -1, ANY).await
                }
            };
        }
        let Some(key) = c.g.bag_where(|i, _, n| is_door_key(i.tpl as i32, n)) else {
            // Died inside: Matsurugi (map 48) hands out another key.
            if c.travel(48).await? && c.npc_stand(23).await? && c.every("m35-key", 6000) {
                lg!(c.log, "M35 xin chìa khóa Matsurugi");
                c.ask_task(23, 0).await?;
            }
            return Ok(());
        };
        if !self.stock(c).await? || !c.travel(DOOR.0).await? {
            return Ok(());
        }
        if !c.near(DOOR.1, DOOR.2, 12) {
            c.move_to(DOOR.1, DOOR.2).await?;
            return Ok(());
        }
        if c.now() - self.opened >= 8000 {
            self.opened = c.now();
            lg!(c.log, "M35 KEY dùng chìa khóa bagIndex={} pos={},{} HP={} MP={}", key, c.g.x, c.g.y, c.g.potion_count(16), c.g.potion_count(17));
            svc::use_item(&mut c.out, key as i32);
        }
        Ok(())
    }

    /// Potions behind the door: HP below 90 % unless one is still working, MP below 50 %.
    fn sip(&mut self, c: &mut Client) {
        (c.hp_pct, c.mp_pct) = (None, None);
        if c.g.hp <= 0 {
            return;
        }
        if c.g.mp as i64 * 100 <= c.g.max_mp as i64 * 50 && c.every("sip-mp", 1500) {
            c.drink(17);
        }
        if c.g.hp as i64 * 100 <= c.g.max_hp as i64 * 90 && !c.g.has_eff(21) && c.every("sip-hp", 1000) && !c.drink(16)
            && c.every("sip-none", 30_000)
        {
            lg!(c.log, "HPPOT hết bình trong map ẩn hp={}/{}, đánh tiếp (không rời map)", c.g.hp, c.g.max_hp);
        }
    }

    /// 100 HP and 50 MP potions of level 30 from the fishing village (map 32), before the door.
    /// True = go on: stocked, or not worth trying again now.
    async fn stock(&mut self, c: &mut Client) -> Res<bool> {
        let count = |c: &Client, typ: i8| -> i32 {
            let lv30 = |i: usize| c.g.bag_tpl(i).filter(|(_, t)| t.typ == typ && t.level == 30).map(|(i, _)| i.qty.max(1));
            (0..c.g.bag.len()).filter_map(lv30).sum()
        };
        let (hp, mp) = (count(c, 16), count(c, 17));
        if (hp >= 50 && mp >= 25) || !c.sh.opts.buy {
            return Ok(true);
        }
        if c.now() < self.potion_retry {
            return Ok(self.potion_fails >= 3);
        }
        if self.potion_fails >= 3 {
            self.potion_fails = 0;
        }
        if affordable(c.g.yen, 500, 10) < 10 {
            lg!(c.log, "HPPOT không đủ yên mua bình lv30 (yên={}), kho HP={} MP={} -> đánh luôn, 600s sau xem lại", c.g.yen, hp, mp);
            self.potion_fails = 3;
            self.potion_retry = c.now() + 600_000;
            return Ok(true);
        }
        if !c.travel(32).await? {
            return Ok(false);
        }
        if self.potion_cap == 0 {
            self.potion_cap = 50;
        }
        let lv = c.g.level;
        let mut ok = true;
        if hp < 50 {
            let rank = |_: i16, t: &core_::data::ItemT| {
                (t.typ == 16 && t.level as i32 <= lv).then_some(if t.level == 30 { 1000 } else { t.level as i32 })
            };
            ok &= c.buy_potions((100 - hp).min(self.potion_cap), rank).await?.is_some();
        }
        if mp < 25 {
            let rank = |id: i16, t: &core_::data::ItemT| {
                (id as i32 == MP_POTION || (t.typ == 17 && t.level == 30)).then_some((id as i32 == MP_POTION) as i32)
            };
            ok &= c.buy_potions((50 - mp).min(self.potion_cap), rank).await?.is_some();
        }
        if ok {
            self.potion_fails = 0;
        } else {
            self.potion_fails += 1;
            self.potion_cap = (self.potion_cap / 2).max(10);
            let wait = if self.potion_fails >= 3 { 600_000 } else { 30_000 };
            self.potion_retry = c.now() + wait;
            lg!(c.log, "HPPOT mua lỗi lần {}/3 -> thử lại sau {}s", self.potion_fails, wait / 1000);
        }
        Ok(false)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn quest_items_by_name() {
        assert!(is_door_key(231, "Chìa khóa cơ quan"));
        assert!(!is_door_key(230, "Chìa khóa cơ quan"), "collected in task 22");
        assert!(!is_door_key(846, "Chìa khóa may mắn"));
        assert!(is_bottle(25, "Bình nước") && !is_bottle(16, "Bình HP vừa"));
    }
}
