//! Which skill gets the points and which one fights, per class: `UplevelSkillPlan.java`
//! (Kiếm = class 1, Phi tiêu = class 2) and `Uplevel35Support.selectAttackSkill` for the rest.
//! Numbers are indexes into the class's skill templates.

use crate::auto::Client;
use crate::game::Game;
use crate::svc;

const KIEM_UPGRADE: [usize; 3] = [0, 1, 4];
const TIEU_UPGRADE: [usize; 7] = [8, 4, 0, 1, 9, 3, 5];
const ATTACK: [usize; 2] = [4, 0];

/// Learned skill (point > 0) at that index of the class table.
fn learned(g: &Game, index: usize) -> Option<i16> {
    let d = g.d();
    let tpl = *d.classes.get(g.class_id as usize)?.tpls.get(index)?;
    g.skill_of_tpl(tpl).filter(|id| d.skill(*id).map(|s| s.point > 0).unwrap_or(false))
}

/// `UplevelSkillPlan.upgradeTarget`: `None` keeps the points.
pub fn upgrade_target(g: &Game) -> Option<i16> {
    let d = g.d();
    let room = |id: &i16| d.skill(*id).map(|s| (s.point as i32) < d.skill_tpls[s.tpl as usize].max_point as i32).unwrap_or(false);
    match g.class_id {
        // First one that is not at its maximum, even if its next point still needs a level.
        1 => KIEM_UPGRADE.iter().filter_map(|i| learned(g, *i)).find(room),
        // First one whose next point the level allows.
        2 => TIEU_UPGRADE.iter().filter_map(|i| learned(g, *i)).filter(room).find(|id| {
            let s = d.skill(*id).unwrap();
            let next = d.skill_tpls[s.tpl as usize].skills.get(s.point as usize + 1).and_then(|n| d.skill(*n));
            next.map(|n| n.level as i32 <= g.level).unwrap_or(false)
        }),
        _ => g.auto_skill.filter(room),
    }
}

/// `UplevelSkillPlan.attackSkill`, else the highest learned attack skill (type 1): a fast one
/// (cooldown ≤ 2 s) when there is any, else the best slow one (`Uplevel35Support`).
pub fn attack_skill(g: &Game) -> Option<i16> {
    let d = g.d();
    if matches!(g.class_id, 1 | 2) {
        if let Some(id) = ATTACK.iter().find_map(|i| learned(g, *i)) {
            return Some(id);
        }
    }
    let best = |fast: bool| {
        g.skill_fight
            .iter()
            .filter_map(|id| d.skill(*id))
            .filter(|s| d.skill_tpls[s.tpl as usize].typ == 1 && (s.cool <= 2000) == fast)
            // The level the skill is first learned at, i.e. its first point.
            .max_by_key(|s| d.skill_tpls[s.tpl as usize].skills.get(1).and_then(|n| d.skill(*n)).map(|n| n.level).unwrap_or(0))
            .map(|s| s.id)
    };
    best(true).or_else(|| best(false))
}

impl Client {
    /// Pick the fighting skill (again) and tell the server when it changed.
    pub fn choose_skill(&mut self) {
        let Some(id) = attack_skill(&self.g) else { return };
        if self.g.auto_skill == Some(id) {
            return;
        }
        self.g.auto_skill = Some(id);
        self.g.myskill = Some(id);
        let d = self.g.data.clone().unwrap();
        let s = d.skill(id).unwrap();
        let t = &d.skill_tpls[s.tpl as usize];
        lg!(self.log, "UPLEVEL SKILL: đánh bằng {} skillId={} điểm={}", t.name, t.id, s.point);
        svc::select_skill(&mut self.out, t.id as i32);
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::game::tests::game_with_data;

    fn learn(g: &mut Game, index: usize, point: usize) -> i16 {
        let d = g.data.clone().unwrap();
        let t = &d.skill_tpls[d.classes[g.class_id as usize].tpls[index] as usize];
        let id = t.skills[point];
        g.skills.push(id);
        g.skill_fight.push(id);
        id
    }

    #[test]
    fn plans_per_class() {
        let Some(mut g) = game_with_data() else { return };
        // Kiếm: level-10 skill first, then the level-30 one fights as soon as it is learned.
        g.class_id = 1;
        g.level = 12;
        let a = learn(&mut g, 0, 1);
        assert_eq!((attack_skill(&g), upgrade_target(&g)), (Some(a), Some(a)));
        g.level = 31;
        let b = learn(&mut g, 4, 1);
        assert_eq!((attack_skill(&g), upgrade_target(&g)), (Some(b), Some(a)));
        // Phi tiêu: the level-30 skill takes the point only when its next level is reached.
        g.class_id = 2;
        g.skills.clear();
        g.skill_fight.clear();
        g.level = 30;
        let a = learn(&mut g, 0, 1);
        let b = learn(&mut g, 4, 1);
        assert_eq!((attack_skill(&g), upgrade_target(&g)), (Some(b), Some(a)));
        g.level = 31;
        assert_eq!(upgrade_target(&g), Some(b));
        // Nothing learned: keep the points.
        g.skills.clear();
        g.skill_fight.clear();
        assert_eq!(upgrade_target(&g), None);
    }
}
