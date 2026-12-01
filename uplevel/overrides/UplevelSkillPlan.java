/**
 * Thứ tự cộng điểm kỹ năng và skill đánh quái theo lớp, tính theo index trong nClass.skillTemplates.
 * Hiện chỉ có Ninja kiếm (classId 1); lớp khác giữ cách cũ (cộng/đánh bằng Auto.fieldAL).
 *
 * Ninja kiếm (dữ liệu skill server):
 *   0 Hiyoko     lv10-21  hỗ trợ tấn công chiêu cấp 30 (X Zangeki) +60% khi max
 *   1 Amagedon   lv15-20  tâm pháp bị động: chí mạng, né, kháng, tốc chạy
 *   2 Jizokuzan  lv20-31  bỏ: không cộng, không dùng đánh quái (chỉ hỗ trợ chiêu cấp 40)
 *   4 X Zangeki  lv30-41  đánh tối đa 3 mục tiêu
 */
final class UplevelSkillPlan {

    private static final int CLASS_KIEM = 1;
    private static final int[] KIEM_UPGRADE = {0, 1, 4};
    private static final int[] KIEM_ATTACK = {4, 0};

    private UplevelSkillPlan() {
    }

    /** Cho Code.java cộng điểm theo kế hoạch này thay vì vào skill đang đánh. */
    static void install() {
        Code.skillUpTarget = UplevelSkillPlan::upgradeTarget;
    }

    /**
     * Skill nhận điểm: skill đầu tiên theo thứ tự chưa max (chưa đủ level thì chờ, không nhảy sang skill sau).
     * Hết skill trong danh sách thì null: giữ điểm, không cộng vào skill khác.
     */
    static Skill upgradeTarget(Char me) {
        if (!isKiem(me)) {
            return Auto.fieldAL;
        }
        for (int i = 0; i < KIEM_UPGRADE.length; i++) {
            Skill skill = learned(me, KIEM_UPGRADE[i]);
            if (skill != null && skill.point < skill.template.maxPoint) {
                return skill;
            }
        }
        return null;
    }

    /** Skill đánh quái: X Zangeki nếu đã học, không thì Hiyoko. Lớp khác trả null (dùng cách chọn cũ). */
    static Skill attackSkill(Char me) {
        if (!isKiem(me)) {
            return null;
        }
        for (int i = 0; i < KIEM_ATTACK.length; i++) {
            Skill skill = learned(me, KIEM_ATTACK[i]);
            if (skill != null) {
                return skill;
            }
        }
        return null;
    }

    private static boolean isKiem(Char me) {
        return me != null && me.nClass != null && me.nClass.classId == CLASS_KIEM && me.nClass.skillTemplates != null;
    }

    /** Skill đã học (point > 0) ở index đó; so theo id template vì server gửi lại object Skill mới. */
    private static Skill learned(Char me, int index) {
        SkillTemplate[] templates = me.nClass.skillTemplates;
        if (index >= templates.length || templates[index] == null) {
            return null;
        }
        for (int i = 0; me.vSkill != null && i < me.vSkill.size(); i++) {
            Skill skill = (Skill) me.vSkill.elementAt(i);
            if (skill != null && skill.template != null && skill.template.id == templates[index].id && skill.point > 0) {
                return skill;
            }
        }
        return null;
    }
}
