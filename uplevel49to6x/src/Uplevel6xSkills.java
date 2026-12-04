/**
 * Skill lv50 cho giai đoạn farm (mọi phái, dữ liệu vjskill.rs): skill index 8 của lớp là skill tấn công
 * (type 1) có skills[0].level == 50 — Ninja kiếm Choukouhirenzo, phi tiêu Choukou shuriken, ... Học bằng sách
 * (Uplevel35Support.ensureSkillBooks tự dùng khi đủ level).
 *
 *  - Cộng điểm: giữ kế hoạch UplevelSkillPlan (kiếm {0,1,4}; lớp khác = skill đang đánh); skill đó đã max thì
 *    điểm thừa vào skill lv50 (Code.java vẫn tự chặn theo skills[point].level <= clevel và Char.fieldFH).
 *  - Đánh quái: giữ skill cũ tới khi clevel >= SKILL_LEVEL (53) mới dùng skill lv50 — 1-2 điểm đầu đánh chậm,
 *    lan ít mục tiêu.
 */
final class Uplevel6xSkills {
    static final int SKILL_LEVEL = Integer.getInteger("nso.uplevel6x.skillLevel", 53).intValue();

    private Uplevel6xSkills() {
    }

    /** Skill tấn công lv50 của lớp mình đã học (point > 0), null nếu chưa học. */
    static Skill skill50(Char me) {
        if (me == null || me.nClass == null || me.nClass.skillTemplates == null) {
            return null;
        }
        SkillTemplate[] templates = me.nClass.skillTemplates;
        for (int i = 0; i < templates.length; i++) {
            SkillTemplate t = templates[i];
            if (t != null && t.type == 1 && t.skills != null && t.skills.length > 0 && t.skills[0].level == 50) {
                Skill skill = As35.learnedSkill(me, t.id);
                return skill != null && skill.point > 0 ? skill : null;
            }
        }
        return null;
    }

    /** Code.skillUpTarget trong giai đoạn farm. */
    static Skill upgradeTarget(Char me) {
        Skill base = UplevelSkillPlan.upgradeTarget(me);
        if (base != null && base.point < base.template.maxPoint) {
            return base;
        }
        Skill s50 = skill50(me);
        return s50 != null ? s50 : base;
    }

    /**
     * As35.selectAttackSkill (transform thay UplevelSkillPlan.attackSkill). null = As35 tự chọn skill cao nhất
     * (chỉ khi chưa học skill lv50, nên không bao giờ chọn nhầm skill lv50 trước SKILL_LEVEL).
     */
    static Skill attackSkill(Char me) {
        Skill s50 = skill50(me);
        if (s50 != null && me.clevel >= SKILL_LEVEL) {
            return s50;
        }
        Skill planned = UplevelSkillPlan.attackSkill(me);
        if (planned != null || s50 == null) {
            return planned;
        }
        // Lớp chưa có kế hoạch riêng, đã học skill lv50 nhưng chưa đủ SKILL_LEVEL: như As35 nhưng bỏ skill lv50.
        Skill best = null;
        Skill slow = null;
        SkillTemplate[] templates = me.nClass.skillTemplates;
        for (int i = 0; i < templates.length; i++) {
            SkillTemplate t = templates[i];
            Skill skill = t == null || t.id == s50.template.id ? null : As35.learnedSkill(me, t.id);
            if (skill != null && skill.point > 0 && t.type == 1) {
                if (skill.coolDown <= As35.MAX_MAIN_SKILL_COOLDOWN) {
                    best = skill;
                } else {
                    slow = skill;
                }
            }
        }
        return best != null ? best : slow;
    }

    static String describe(Skill skill) {
        return skill == null || skill.template == null ? "chưa học"
                : skill.template.name + " id=" + skill.template.id + " point=" + skill.point + "/" + skill.template.maxPoint;
    }
}
