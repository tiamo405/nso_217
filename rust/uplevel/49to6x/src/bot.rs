//! `Uplevel49to6x.java`, `Uplevel6xMaps.java`. The level-50 skill is in `core/skill.rs`
//! (`Uplevel6xSkills.java`), the gear in `core/upkeep.rs` (`Uplevel6xGear.java`). It has no end.

use core_::auto::{Client, Res};
use core_::quest::school_map;
use core_::upkeep::{want_gear, Upkeep};
use nso_uplevel35to49::farm::{Hop, Picker};

const TAG: &str = "FARM6X";
/// Kept for food when buying potions (`UPLEVEL49TO6X_RESERVE_YEN`).
const RESERVE_YEN: i32 = 300_000;
/// Upgrade stones of level 5 and 6.
const STONES: [i32; 2] = [4, 5];

/// Highest level of the row, map, mobs hunted there. Above the last row: the last row.
#[rustfmt::skip]
const MAPS: [(i32, i32, [i32; 2]); 6] = [
    (50, 68, [48, 49]),
    (52, 41, [51, 52]),
    (55, 42, [53, 55]),
    (57, 62, [56, 57]),
    // Map 18 (levels 60–61) is only reached through village 17, closed before task 38.
    (61, 44, [58, 59]),
    (65, 24, [62, 65]),
];

fn ground(level: i32) -> (i32, [i32; 2]) {
    let row = MAPS.iter().find(|r| level <= r.0).unwrap_or(&MAPS[MAPS.len() - 1]);
    (row.1, row.2)
}

/// `Uplevel6xMaps.pickMob`: the one being fought, else a kind that is alive, else wait for the first.
fn pick_mob(c: &Client, mobs: [i32; 2]) -> i32 {
    let listed = |m: &&core_::game::Mob| m.hp > 0 && mobs.contains(&(m.tpl as i32));
    let focus = c.g.mobs.iter().find(|m| Some(m.id) == c.g.mob_focus).filter(listed);
    focus.or_else(|| c.g.mobs.iter().find(listed)).map_or(mobs[0], |m| m.tpl as i32)
}

#[derive(Default)]
pub struct Bot {
    up: Upkeep,
    hop: Hop,
    picker: Picker,
    level: i32,
}

impl Bot {
    /// After every login.
    pub fn enter(&mut self, c: &mut Client) {
        c.reserve_yen = RESERVE_YEN;
        self.level = 0;
        c.choose_skill();
        lg!(c.log, "UPLEVEL49 GAME READY {} level={} ctaskId={} phase=farm", c.g.name, c.g.level, c.g.ctask_id);
    }

    pub fn stage(&self) -> &'static str {
        "farm6x"
    }

    pub async fn tick(&mut self, c: &mut Client) -> Res<()> {
        if c.g.hp <= 0 {
            return c.revive().await;
        }
        (c.hold_map, c.boss_zones) = (false, false);
        c.auto_use();
        self.up.skills(c);
        let (map, mobs) = ground(c.g.level);
        if self.level != c.g.level {
            self.level = c.g.level;
            lg!(c.log, "UPLEVEL49 {} level={} ctaskId={} map farm={} sp={}", TAG, c.g.level, c.g.ctask_id, map, c.g.spoint);
        }
        if self.up.round(c).await? {
            return Ok(());
        }
        // Potions only where we pass by anyway: the school we revive at or buy food in.
        let school = school_map(c.g.class_id);
        if c.g.map_id == school && !self.up.stock(c, school).await? {
            return Ok(());
        }
        if c.g.map_id != map {
            self.hop.away(c);
            return c.grind(map, -1, -1).await;
        }
        if c.every("farm6x-diag", 60_000) {
            let hits = std::mem::take(&mut c.g.hits);
            lg!(
                c.log,
                "UPLEVEL49 {} DIAG level={} exp={} khu={} người khác={} bagFree={} RUST skill server xác nhận (id: số phát)={:?}",
                TAG, c.g.level, c.g.exp, c.g.zone_id, c.g.chars.len(), c.g.free_slots(), hits
            );
        }
        // Experience is the progress here; only whether it moves matters, so wrapping is fine.
        if self.hop.tick(c, TAG, c.g.exp as i32).await? {
            return Ok(());
        }
        if c.g.free_slots() <= 0 {
            if c.every("farm6x-full", 60_000) {
                lg!(c.log, "UPLEVEL49 {} CẢNH BÁO hành trang đầy, không nhặt đá/đồ (không tự vứt đồ)", TAG);
            }
        } else {
            let want = |c: &Client, id: i32| STONES.contains(&id) || want_gear(&c.g, id as i16);
            if self.picker.tick(c, TAG, want, 600, None).await? {
                return Ok(());
            }
        }
        c.grind(map, pick_mob(c, mobs), -1).await
    }
}

#[cfg(test)]
mod tests {
    #[test]
    fn map_of_a_level() {
        let m = [40, 50, 51, 53, 57, 58, 61, 62, 80].map(|l| super::ground(l).0);
        assert_eq!(m, [68, 68, 41, 42, 62, 44, 44, 24, 24]);
    }
}
