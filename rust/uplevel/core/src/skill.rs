//! Which skill gets the points and which one fights, per class: `UplevelSkillPlan.java`
//! (Kiếm = class 1, Phi tiêu = class 2) and `Uplevel35Support.selectAttackSkill` for the rest.
//! Numbers are indexes into the class's skill templates.

use crate::auto::Client;
use crate::data::SkillT;
use crate::game::Game;
use crate::svc;

const KIEM_UPGRADE: [usize; 3] = [0, 1, 4];
/// Without 5, Hoshitama: see `STEALTH`.
const TIEU_UPGRADE: [usize; 6] = [8, 4, 0, 1, 9, 3];
/// Skill template of Hoshitama (Phi tiêu, level 35): hides and heals for 5 s, in which nothing is
/// attacked. Never cast, by choice of the operator; Java casts it whenever it is ready.
pub const STEALTH: i32 = 15;
const ATTACK: [usize; 2] = [4, 0];
/// From here the level-50 skill fights: its first points are slow and hit few (`nso.uplevel6x.skillLevel`).
/// Java has 53; 54 by choice of the operator.
const SKILL50_LEVEL: i32 = 54;

/// Learned skill (point > 0) at that index of the class table.
fn learned(g: &Game, index: usize) -> Option<i16> {
    let d = g.d();
    let tpl = *d.classes.get(g.class_id as usize)?.tpls.get(index)?;
    g.skill_of_tpl(tpl).filter(|id| d.skill(*id).map(|s| s.point > 0).unwrap_or(false))
}

/// `Uplevel6xSkills.skill50`: the class's attack skill of level 50, once learned.
fn skill50(g: &Game) -> Option<i16> {
    let d = g.d();
    let is = |t: &SkillT| t.typ == 1 && t.skills.first().and_then(|s| d.skill(*s)).is_some_and(|s| s.level == 50);
    let i = d.classes.get(g.class_id as usize)?.tpls.iter().position(|t| is(&d.skill_tpls[*t as usize]))?;
    learned(g, i)
}

/// `UplevelSkillPlan.upgradeTarget`: `None` keeps the points. What the plan has no use for goes to
/// the level-50 skill.
pub fn upgrade_target(g: &Game) -> Option<i16> {
    let d = g.d();
    let room = |id: &i16| d.skill(*id).map(|s| (s.point as i32) < d.skill_tpls[s.tpl as usize].max_point as i32).unwrap_or(false);
    let planned = match g.class_id {
        // First one that is not at its maximum, even if its next point still needs a level.
        1 => KIEM_UPGRADE.iter().filter_map(|i| learned(g, *i)).find(room),
        // First one whose next point the level allows.
        2 => TIEU_UPGRADE.iter().filter_map(|i| learned(g, *i)).filter(room).find(|id| {
            let s = d.skill(*id).unwrap();
            let next = d.skill_tpls[s.tpl as usize].skills.get(s.point as usize + 1).and_then(|n| d.skill(*n));
            next.map(|n| n.level as i32 <= g.level).unwrap_or(false)
        }),
        _ => g.auto_skill.filter(room),
    };
    planned.or_else(|| skill50(g).filter(room))
}

/// `UplevelSkillPlan.attackSkill`, else the highest learned attack skill (type 1): a fast one
/// (cooldown ≤ 2 s) when there is any, else the best slow one (`Uplevel35Support`).
pub fn attack_skill(g: &Game) -> Option<i16> {
    let d = g.d();
    let s50 = skill50(g);
    if s50.is_some() && g.level >= SKILL50_LEVEL {
        return s50;
    }
    if matches!(g.class_id, 1 | 2) {
        if let Some(id) = ATTACK.iter().find_map(|i| learned(g, *i)) {
            return Some(id);
        }
    }
    let best = |fast: bool| {
        g.skill_fight
            .iter()
            .filter(|id| Some(**id) != s50)
            .filter_map(|id| d.skill(*id))
            .filter(|s| d.skill_tpls[s.tpl as usize].typ == 1 && (s.cool <= 2000) == fast)
            // The level the skill is first learned at, i.e. its first point.
            .max_by_key(|s| d.skill_tpls[s.tpl as usize].skills.get(1).and_then(|n| d.skill(*n)).map(|n| n.level).unwrap_or(0))
            .map(|s| s.id)
    };
    best(true).or_else(|| best(false)).or(s50)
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

    #[test]
    fn level_50_skill() {
        let Some(mut g) = game_with_data() else { return };
        for class in 1..=6 {
            g.class_id = class;
            g.skills.clear();
            g.skill_fight.clear();
            let old = learn(&mut g, 4, 1);
            let new = learn(&mut g, 8, 1);
            g.level = 53;
            assert_ne!(attack_skill(&g), Some(new), "class {}", class);
            g.level = 54;
            assert_eq!(attack_skill(&g), Some(new), "class {}", class);
            assert_ne!(old, new);
        }
        // Kiếm with the whole plan at its maximum: the points go to the new skill.
        g.class_id = 1;
        g.skills.clear();
        for i in [0, 1, 4] {
            let d = g.data.clone().unwrap();
            let max = d.skill_tpls[d.classes[1].tpls[i] as usize].max_point as usize;
            learn(&mut g, i, max);
        }
        assert_eq!(upgrade_target(&g), None);
        let new = learn(&mut g, 8, 1);
        assert_eq!(upgrade_target(&g), Some(new));
    }
}
