//! The whole road for one character: which part plays now follows from `ctask_id` and from the
//! parts ticked for the account. The ticks are read at every step, so one added while the
//! character plays makes it go straight on.

use core_::auto::{Client, Res};
use core_::config::{legs_name, LEG_1TO35, LEG_35TO49};
use core_::flow::Feature;
use nso_uplevel1to35::bot as low;
use nso_uplevel35to49::bot as high;

#[derive(Default)]
pub struct Bot {
    low: low::Bot,
    high: high::Bot,
    part: Option<Part>,
}

#[derive(Clone, Copy, PartialEq, Debug)]
enum Part {
    Low,
    High,
}

/// Who plays a character, or `Err((finished, why))` when none of the ticked parts does.
fn part(legs: u8, level: i32, task: i32) -> Result<Part, (bool, String)> {
    let at = format!("level={} ctaskId={}", level, task);
    let (a, b) = (legs & LEG_1TO35 != 0, legs & LEG_35TO49 != 0);
    if task < 18 && !a {
        // Like `Uplevel35to49.phase`, which takes a character from task 18 on.
        return Err((false, format!("{} chưa tới nhiệm vụ 18, cần tích thêm chặng 1 → 35", at)));
    }
    if task > high::LAST_TASK || (!b && low::done(level, task).is_some()) {
        return Err((true, format!("{} đã xong chặng {}", at, legs_name(legs))));
    }
    Ok(if task <= low::LAST_TASK { Part::Low } else { Part::High })
}

impl Feature for Bot {
    fn new() -> Self {
        Bot::default()
    }

    fn enter(&mut self, c: &mut Client) -> Option<(bool, String)> {
        let p = match part(c.legs(), c.g.level, c.g.ctask_id) {
            Ok(p) => p,
            Err(why) => return Some(why),
        };
        self.part = Some(p);
        // Also sets what is picked up, for both parts.
        self.low.enter(c);
        if p == Part::High {
            self.high.enter(c);
        }
        None
    }

    async fn tick(&mut self, c: &mut Client) -> Res<bool> {
        let Ok(p) = part(c.legs(), c.g.level, c.g.ctask_id) else { return Ok(true) };
        if self.part.replace(p) != Some(p) {
            lg!(c.log, "UPLEVEL PHASE 1 → 35 xong, sang chặng 35 → 49: {} level={} ctaskId={}", c.g.name, c.g.level, c.g.ctask_id);
            self.high.enter(c);
        }
        match p {
            Part::Low => self.low.tick(c).await?,
            Part::High => self.high.tick(c).await?,
        }
        Ok(false)
    }

    fn stage(&self) -> &'static str {
        match self.part {
            Some(Part::High) => self.high.stage(),
            _ => self.low.stage(),
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn ticked_parts_choose_who_plays() {
        const BOTH: u8 = LEG_1TO35 | LEG_35TO49;
        let p = |legs, level, task| part(legs, level, task).map_err(|e| e.0);
        // 1 → 35 alone stops where the Java module does.
        assert_eq!(p(LEG_1TO35, 1, 0), Ok(Part::Low));
        assert_eq!(p(LEG_1TO35, 35, 20), Err(true));
        assert_eq!(p(LEG_1TO35, 36, 23), Ok(Part::Low), "the level-35 task is still handed in");
        assert_eq!(p(LEG_1TO35, 34, 24), Err(true));
        // Both: straight through, whatever the level.
        assert_eq!(p(BOTH, 35, 20), Ok(Part::Low));
        assert_eq!(p(BOTH, 34, 24), Ok(Part::High));
        assert_eq!((p(BOTH, 49, 32), p(BOTH, 49, 33)), (Ok(Part::High), Err(true)));
        // 35 → 49 alone: not reached yet is not finished.
        assert_eq!(p(LEG_35TO49, 20, 17), Err(false));
        assert_eq!(p(LEG_35TO49, 26, 18), Ok(Part::Low));
    }
}
