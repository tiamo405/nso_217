/**
 * Thứ tự cộng điểm kỹ năng và skill đánh quái theo lớp, tính theo index trong nClass.skillTemplates.
 * Có kế hoạch cho Ninja kiếm (classId 1) và Ninja phi tiêu (classId 2); lớp khác giữ cách cũ
 * (cộng/đánh bằng Auto.fieldAL).
 *
 * Ninja kiếm (dữ liệu skill server):
 *   0 Hiyoko     lv10-21  hỗ trợ tấn công chiêu cấp 30 (X Zangeki) +60% khi max
 *   1 Amagedon   lv15-20  tâm pháp bị động: chí mạng, né, kháng, tốc chạy
 *   2 Jizokuzan  lv20-31  bỏ: không cộng, không dùng đánh quái (chỉ hỗ trợ chiêu cấp 40)
 *   4 X Zangeki  lv30-41  đánh tối đa 3 mục tiêu
 *
 * Ninja phi tiêu (vjskill, điểm thứ n của skill cần level = level học + n - 1, nên mỗi skill nhận tối đa
 * ~1 điểm/level; skill đánh đứng trước để lấy trước, điểm dư mới sang skill phụ):
 *   8 Choukou shuriken  lv50-61  max 12  đánh quái 4 mục tiêu (từ lv50)
 *   4 Bikoushuriken     lv30-41  max 12  đánh quái 3 mục tiêu (lv30-49)
 *   0 Otama             lv10-21  max 12  đánh quái 1 mục tiêu (lv10-29)
 *   1 Itotama           lv15-20  max 6   tâm pháp bị động: tấn công, phản đòn
 *   9 Totogai           lv60-74  max 15  bị động: sát thương chí mạng
 *   3 Taiyoutama        lv25-30  max 6   vòng lửa đốt mục tiêu
 *   5 Hoshitama         lv35-40  max 6   ẩn thân, hồi HP/MP
 *   bỏ: 2 Kasoushuriken (lv20, 1 mục tiêu, hồi 1s), 6 Hinotama (lv40, hồi 19s), 7 Hijoukai (lv45).
 */
final class UplevelSkillPlan {

    private static final int CLASS_KIEM = 1;
    private static final int CLASS_TIEU = 2;
    private static final int[] KIEM_UPGRADE = {0, 1, 4};
    private static final int[] KIEM_ATTACK = {4, 0};
    private static final int[] TIEU_UPGRADE = {8, 4, 0, 1, 9, 3, 5};
    private static final int[] TIEU_ATTACK = {4, 0};

    private UplevelSkillPlan() {
    }

    /** Cho Code.java cộng điểm theo kế hoạch này thay vì vào skill đang đánh. */
    static void install() {
        Code.skillUpTarget = UplevelSkillPlan::upgradeTarget;
    }

    /**
     * Skill nhận điểm.
     * Kiếm: skill đầu tiên theo thứ tự chưa max (chưa đủ level thì chờ, không nhảy sang skill sau).
     * Tiêu: skill đầu tiên theo thứ tự chưa max mà điểm kế tiếp đã đủ level (skill đánh bị chặn level thì điểm
     * sang skill phụ, vì skill đánh vẫn chỉ nhận được ~1 điểm/level).
     * Hết skill trong danh sách thì null: giữ điểm, không cộng vào skill khác.
     */
    static Skill upgradeTarget(Char me) {
        if (isClass(me, CLASS_TIEU)) {
            for (int i = 0; i < TIEU_UPGRADE.length; i++) {
                Skill skill = learned(me, TIEU_UPGRADE[i]);
                if (skill != null && skill.point < skill.template.maxPoint
                        && skill.template.skills[skill.point + 1].level <= me.clevel) {
                    return skill;
                }
            }
            return null;
        }
        if (!isClass(me, CLASS_KIEM)) {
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

    /**
     * Skill đánh quái (dưới lv50): skill cấp 30 nếu đã học, không thì skill cấp 10. Lớp khác trả null (dùng cách
     * chọn cũ). Skill cấp 50 do Uplevel6xSkills (uplevel49to6x) chọn từ lv53.
     */
    static Skill attackSkill(Char me) {
        int[] order = isClass(me, CLASS_KIEM) ? KIEM_ATTACK : isClass(me, CLASS_TIEU) ? TIEU_ATTACK : null;
        for (int i = 0; order != null && i < order.length; i++) {
            Skill skill = learned(me, order[i]);
            if (skill != null) {
                return skill;
            }
        }
        return null;
    }

    private static boolean isClass(Char me, int classId) {
        return me != null && me.nClass != null && me.nClass.classId == classId && me.nClass.skillTemplates != null;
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
