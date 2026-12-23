//! One character: main tasks 0–17 (`as20.rs`), then 18–23 (`as35.rs`). The part is chosen by
//! `ctask_id`, never by level, so a new login always resumes at the right place
//! (`Uplevel1to35.phase`).

use core_::auto::{Client, Res, Stop};
use core_::flow::Feature;
use core_::upkeep::{want_gear, Upkeep};

use crate::as35::As35;
use crate::gift::Gift;
use crate::task12::Task12;
use crate::task17::Task17;

pub const LAST_TASK: i32 = 23;

#[derive(Default)]
pub struct Bot {
    pub up: Upkeep,
    pub gift: Gift,
    pub t12: Task12,
    pub t17: Task17,
    pub t35: As35,
    pub mem: crate::as20::Memory,
    high: bool,
}

/// Which drops to take besides the quest item (`Code.fieldAA(ItemTemplate)` with the settings
/// each part runs under).
fn pick(c: &Client, tpl: i16) -> bool {
    let g = &c.g;
    let d = g.d();
    let Some(t) = d.item(tpl) else { return false };
    if want_gear(g, tpl) || t.typ == 19 {
        return true;
    }
    if g.ctask_id >= 18 {
        return (matches!(t.typ, 16 | 17) && t.level >= 30) || (t.typ == 27 && t.event);
    }
    if g.ctask_id < 9 {
        return matches!(t.typ, 16..=18);
    }
    if matches!(t.typ, 16 | 17) {
        return t.level == 10;
    }
    if g.free_slots() <= 6 {
        return false;
    }
    let weapon = g.body[1].map(|w| w.upgrade);
    if t.typ == 26 && tpl > 0 && (g.ctask_id < 13 || (g.ctask_id == 13 && weapon.is_some_and(|u| u < 2))) {
        return true;
    }
    let shoes = if g.gender == 1 { 124 } else { 125 };
    g.ctask_id <= 12 && (tpl == 174 || tpl == shoes) && g.bag_find(tpl as i32).is_none()
}

/// `Uplevel1to35.phase`: why there is nothing to do for this character, if so.
fn done(level: i32, task: i32) -> Option<String> {
    if task > LAST_TASK || (task >= 18 && level >= 35 && task != LAST_TASK) {
        return Some(format!("level={} ctaskId={} đã xong lộ trình 1 -> 35, bỏ qua", level, task));
    }
    None
}

impl Feature for Bot {
    fn new() -> Self {
        Bot::default()
    }

    fn enter(&mut self, c: &mut Client) -> Option<String> {
        if let Some(why) = done(c.g.level, c.g.ctask_id) {
            return Some(why);
        }
        self.high = c.g.ctask_id >= 18;
        c.pick = pick;
        c.choose_skill();
        lg!(c.log, "UPLEVEL1TO35 GAME READY {} level={} ctaskId={} phase={}", c.g.name, c.g.level, c.g.ctask_id, self.stage());
        None
    }

    async fn tick(&mut self, c: &mut Client) -> Res<bool> {
        if done(c.g.level, c.g.ctask_id).is_some() {
            return Ok(true);
        }
        if c.g.ctask_id >= 18 && !self.high {
            self.high = true;
            lg!(c.log, "UPLEVEL1TO35 PHASE as20 -> as35 {} level={} ctaskId={}", c.g.name, c.g.level, c.g.ctask_id);
        }
        if c.g.hp <= 0 {
            c.revive().await?;
            return Ok(false);
        }
        c.auto_use();
        self.up.skills(c);
        if self.high {
            self.as35(c).await?;
        } else {
            self.as20(c).await?;
        }
        Ok(false)
    }

    fn stage(&self) -> &'static str {
        if self.high {
            "as35"
        } else {
            "as20"
        }
    }
}

impl Bot {
    /// Leave this character where it is: the operator switched off what its task needs.
    pub fn give_up(&self, c: &mut Client, why: &str) -> Stop {
        lg!(c.log, "RUST DỪNG nhân vật {}: {}", c.g.name, why);
        c.stat_note(why, false);
        Stop::NextChar
    }
}

#[cfg(test)]
mod tests {
    #[test]
    fn phases() {
        use super::done;
        assert!(done(1, 0).is_none());
        assert!(done(40, 17).is_none(), "task decides, not level");
        assert!(done(34, 18).is_none());
        assert!(done(35, 20).is_some());
        assert!(done(36, 23).is_none(), "the level-35 task is still handed in");
        assert!(done(30, 24).is_some());
    }
}
