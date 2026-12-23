//! Task 17: level 25 on map 33, then walk Jaian across it (`As20.java` 1191–1700).

use core_::auto::{Client, Res};
use core_::game::{dist, Mob, Other};
use core_::quest::school_map;
use core_::route::{is_lang, is_truong};
use core_::svc;

const FIELD: i32 = 33;
const FISHING: i32 = 32;
const TONE: i32 = 22;
const NAO: i32 = 16;
const JAIAN: i32 = 17;
const POTIONS: i32 = 20;
const FOLLOW: i32 = 90;
const RADIUS: i32 = 100;

#[derive(Default)]
pub struct Task17 {
    seen: bool,
    gone_at: Option<u64>,
    stocked: bool,
    /// Reindeer used up, or not there.
    boosted: bool,
    talks: u32,
}

/// Next map of the walk school → 22 → 32 → 33.
fn next_map(map: i32, school: i32) -> i32 {
    match map {
        FISHING => FIELD,
        TONE => FISHING,
        m if m == school => TONE,
        _ => school,
    }
}

fn alive(m: &Mob) -> bool {
    m.status > 1 && m.hp > 0
}

impl Task17 {
    /// Jaian following this character: his id is ours, negated.
    fn jaian(c: &Client) -> Option<Other> {
        c.g.char_by_id(-c.g.char_id).filter(|_| c.g.char_id != 0 && c.g.map_id == FIELD).cloned()
    }

    pub fn escorting(&self, c: &Client) -> bool {
        self.seen || Self::jaian(c).is_some()
    }

    /// Nao (map 32) gives the task and takes its first step.
    pub async fn receive(&mut self, c: &mut Client) -> Res<()> {
        if c.g.map_id != FISHING {
            let next = next_map(c.g.map_id, school_map(c.g.class_id));
            c.travel(next).await?;
            return Ok(());
        }
        let npc = Some(c.g.task_place().1).filter(|n| *n >= 0).unwrap_or(NAO);
        if !c.npc_stand(npc).await? {
            if c.every("t17-npc", 5000) {
                lg!(c.log, "UPLEVEL TASK17 target missing npc={} map={}", npc, c.g.map_id);
            }
            return Ok(());
        }
        if c.every("t17-ask", 5000) {
            lg!(c.log, "UPLEVEL TASK17 receive npc={} map={}", npc, c.g.map_id);
            c.ask_task(npc, 0).await?;
        }
        Ok(())
    }

    pub async fn step(&mut self, c: &mut Client, ix: i32) -> Res<()> {
        if ix > 0 {
            return self.escort(c).await;
        }
        if c.g.map_id == FIELD {
            return c.grind(FIELD, -1, -1).await;
        }
        let next = next_map(c.g.map_id, school_map(c.g.class_id));
        if next == FIELD {
            c.travel_zone(FIELD).await?;
        } else {
            c.travel(next).await?;
        }
        Ok(())
    }

    pub async fn escort(&mut self, c: &mut Client) -> Res<()> {
        if let Some(j) = Self::jaian(c) {
            if !self.seen {
                lg!(c.log, "UPLEVEL TASK17 escort start name={}#{} pos={},{}", j.name, j.id, j.x, j.y);
            }
            self.seen = true;
            self.gone_at = None;
            return self.follow(c, j).await;
        }
        if self.seen {
            // Gone from the map: either delivered (the server moves the step) or dead.
            let now = c.now();
            let t = *self.gone_at.get_or_insert(now);
            if t == now {
                lg!(c.log, "UPLEVEL TASK17 escort gone map={} pos={},{}", c.g.map_id, c.g.x, c.g.y);
            }
            self.heal(c);
            if now - t >= 30_000 {
                lg!(c.log, "UPLEVEL TASK17 escort gone but task still index=1; coi như thất bại, nhận lại hộ tống");
                *self = Task17 { stocked: c.g.potion_count(16) >= POTIONS / 2, boosted: true, ..Default::default() };
            }
            return Ok(());
        }
        if !self.stock(c).await? || !self.boost(c).await? {
            return Ok(());
        }
        if c.g.map_id != FIELD {
            let next = next_map(c.g.map_id, school_map(c.g.class_id));
            c.travel(next).await?;
            return Ok(());
        }
        if !c.npc_stand(JAIAN).await? {
            if c.every("t17-jaian", 5000) {
                lg!(c.log, "UPLEVEL TASK17 jaian missing npc={} map={}", JAIAN, c.g.map_id);
            }
            return Ok(());
        }
        if (c.g.hp as i64) * 100 < c.g.max_hp as i64 * 80 && c.g.potion_count(16) > 0 {
            self.heal(c);
            return Ok(());
        }
        if self.talks >= 3 {
            // Java stands still here for good. A new zone gives Jaian another chance.
            lg!(c.log, "UPLEVEL TASK17 talk failed 3 times; RUST đổi khu rồi thử lại");
            self.talks = 0;
            c.sleep(10_000).await?;
            return c.change_zone(c.g.zone_id).await;
        }
        self.talks += 1;
        lg!(c.log, "UPLEVEL TASK17 talk npc={} attempt={} hp={}/{}", JAIAN, self.talks, c.g.hp, c.g.max_hp);
        c.npc_menu(JAIAN, 0, 0).await?;
        svc::get_task(&mut c.out, JAIAN, 0);
        c.poll_until(6000, |c| Self::jaian(c).is_some()).await?;
        Ok(())
    }

    /// 20 HP potions, from NPC 3 of any village or school.
    async fn stock(&mut self, c: &mut Client) -> Res<bool> {
        if self.stocked {
            return Ok(true);
        }
        let have = c.g.potion_count(16);
        if have >= POTIONS || !c.sh.opts.buy {
            lg!(c.log, "UPLEVEL TASK17 potion ready hp={}", have);
            self.stocked = true;
            return Ok(true);
        }
        if !(is_lang(c.g.map_id) || is_truong(c.g.map_id)) || c.g.npc_nearest(3).is_none() {
            c.travel(FISHING).await?;
            return Ok(false);
        }
        let lv = c.g.level;
        for step in [20, 10, 5, 2] {
            let want = step.min(POTIONS - have);
            let got = c.buy_potions(want, |_, t| (t.typ == 16 && t.level as i32 <= lv).then_some(t.level as i32)).await?;
            if got.is_some() {
                return Ok(false);
            }
        }
        lg!(c.log, "UPLEVEL TASK17 potion không mua thêm được (hp={} yen={}); đi hộ tống luôn", have, c.g.yen);
        self.stocked = true;
        Ok(true)
    }

    /// The reindeer raises HP and MP for the walk.
    async fn boost(&mut self, c: &mut Client) -> Res<bool> {
        if self.boosted {
            return Ok(true);
        }
        self.boosted = true;
        for _ in 0..3 {
            let Some(slot) = c.g.bag_where(|_, _, name| name.to_lowercase().contains("tuần lộc")) else { break };
            lg!(c.log, "UPLEVEL TASK17 reindeer use bagIndex={} hp={}/{}", slot, c.g.hp, c.g.max_hp);
            if c.use_slot(slot, 3000).await? {
                break;
            }
        }
        Ok(true)
    }

    fn heal(&self, c: &mut Client) {
        if c.g.hp > 0 && (c.g.hp as i64) * 100 < c.g.max_hp as i64 * 80 && c.every("t17-heal", 1000) {
            c.drink(16);
        }
    }

    /// Stay within 90 px of Jaian and hit what comes within 100 px of him.
    async fn follow(&mut self, c: &mut Client, j: Other) -> Res<()> {
        let d = dist(c.g.x, c.g.y, j.x, j.y);
        if c.every("t17-follow", 3000) {
            lg!(
                c.log,
                "UPLEVEL TASK17 escort follow me={},{} jaian={},{} dist={} jaianHp={}/{} hp={}/{} hpPotion={}",
                c.g.x, c.g.y, j.x, j.y, d, j.hp, j.max_hp, c.g.hp, c.g.max_hp, c.g.potion_count(16)
            );
        }
        self.heal(c);
        if d > FOLLOW {
            c.move_to(j.x, j.y).await?;
            return Ok(());
        }
        let from_jaian = |m: &Mob| dist(m.x as i32, m.y as i32, j.x, j.y);
        let foe = c.g.mobs.iter().filter(|m| alive(m) && from_jaian(m) <= RADIUS).min_by_key(|m| from_jaian(m)).copied();
        let data = c.g.data.clone().unwrap();
        let (Some(foe), Some(sk)) = (foe, c.g.auto_skill.and_then(|s| data.skill(s)).copied()) else { return Ok(()) };
        let (rx, ry) = (if sk.dx > 0 { sk.dx as i32 } else { 40 }, if sk.dy > 0 { sk.dy as i32 } else { 30 });
        let (mx, my) = (c.g.x, c.g.y);
        let reach = |m: &Mob| (m.x as i32 - mx).abs() <= rx && (m.y as i32 - my).abs() <= ry;
        if !reach(&foe) {
            c.move_to(foe.x as i32, foe.y as i32).await?;
            return Ok(());
        }
        let now = c.now();
        if now - c.g.skill_last(sk.id) < sk.cool as u64 {
            return Ok(());
        }
        let others = c.g.mobs.iter().filter(|m| m.id != foe.id && alive(m) && reach(m)).map(|m| m.id);
        let ids: Vec<i16> = std::iter::once(foe.id).chain(others).take(sk.max_fight.max(1) as usize).collect();
        c.g.set_skill_last(sk.id, now);
        svc::select_skill(&mut c.out, data.skill_tpls[sk.tpl as usize].id as i32);
        svc::attack_mobs(&mut c.out, &ids);
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    #[test]
    fn road_to_the_field() {
        let mut m = 40;
        let mut road = vec![];
        while m != super::FIELD {
            m = super::next_map(m, 27);
            road.push(m);
        }
        assert_eq!(road, [27, 22, 32, 33]);
    }
}
