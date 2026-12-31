//! `Uplevel49to6x.java`, `Uplevel6xMaps.java`. The level-50 skill is in `core/skill.rs`
//! (`Uplevel6xSkills.java`), the gear in `core/upkeep.rs` (`Uplevel6xGear.java`). It has no end.

use core_::auto::{Client, Res};
use core_::config::{Ground, MAP6X_FIRST, MAP6X_LAST};
use core_::quest::school_map;
use core_::upkeep::{pick_gear, Upkeep};
use nso_uplevel35to49::farm::{Hop, Picker};

const TAG: &str = "FARM6X";
/// Kept for food when buying potions (`UPLEVEL49TO6X_RESERVE_YEN`).
const RESERVE_YEN: i32 = 300_000;
/// Upgrade stones of level 5 and 6.
const STONES: [i32; 2] = [4, 5];

/// The row of the level in the web settings (`Opts::maps6x`, `pick6x`); outside 49..=70 the nearest end.
fn row<T>(rows: &[T], level: i32) -> &T {
    &rows[(level.clamp(MAP6X_FIRST, MAP6X_LAST) - MAP6X_FIRST) as usize]
}

/// `Uplevel6xMaps.pickMob`: the one being fought, else a kind that is alive, else wait for the first.
/// No mobs listed: every mob of the map (-1).
fn pick_mob(c: &Client, mobs: &[i32]) -> i32 {
    let Some(&first) = mobs.first() else { return -1 };
    let listed = |m: &&core_::game::Mob| m.hp > 0 && mobs.contains(&(m.tpl as i32));
    let focus = c.g.mobs.iter().find(|m| Some(m.id) == c.g.mob_focus).filter(listed);
    focus.or_else(|| c.g.mobs.iter().find(listed)).map_or(first, |m| m.tpl as i32)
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
        let sh = c.sh.clone();
        let Ground { map, mobs } = row(&sh.opts.maps6x, c.g.level);
        let map = *map;
        c.loot = *row(&sh.opts.pick6x, c.g.level);
        if self.level != c.g.level {
            self.level = c.g.level;
            lg!(c.log, "UPLEVEL49 {} level={} ctaskId={} map farm={} sp={} nhặt đồ={}", TAG, c.g.level, c.g.ctask_id, map, c.g.spoint, c.loot);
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
        if !c.loot {
            // Switched off for this level.
        } else if c.g.free_slots() <= 0 {
            if c.every("farm6x-full", 60_000) {
                lg!(c.log, "UPLEVEL49 {} CẢNH BÁO hành trang đầy, không nhặt đá/đồ (không tự vứt đồ)", TAG);
            }
        } else {
            let want = |c: &Client, id: i32| STONES.contains(&id) || pick_gear(&c.g, id as i16);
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
        let mut maps = core_::config::default_maps6x();
        maps[21].map = 99;
        let m = [40, 50, 51, 53, 57, 58, 61, 62, 69, 70, 80].map(|l| super::row(&maps, l).map);
        assert_eq!(m, [68, 68, 41, 42, 62, 44, 44, 24, 24, 99, 99]);
    }
}
