/**
 * Bảng map farm theo level của uplevel49to6x (sửa ở đây rồi build lại).
 * Mỗi dòng: {minLevel, maxLevel, mapId, mobId...}; id quái = MobTemplate (vjmap.rs).
 * Level ngoài bảng: dưới thì dùng dòng đầu, trên thì dùng dòng cuối.
 */
final class Uplevel6xMaps {
    static final int[][] LEVELING_MAPS = {
            {49, 50, 68, 48, 49},   // Núi Anzen: Rắn tía, Quỷ mọi
            {51, 52, 41, 51, 52},   // Khu đá đỏ Akai: Mada, Mada con
            {53, 55, 42, 53, 55},   // Khu đá đỏ Aiko: Nấm độc, Kappa
            {56, 57, 62, 56, 57},   // Hang Chi: Omalai, Oan hồn
            // lv60-61 gộp vào đây: map 18 Sân đền Orochi chỉ đi qua làng 17, client chặn khi ctaskId < 38.
            {58, 61, 44, 58, 59},   // Đỉnh Okama: Bọ xanh, Sên
            {62, 65, 24, 62, 65},   // Đỉnh Ichidai: Cá đèn, Bò cạp lửa
    };

    private Uplevel6xMaps() {
    }

    static int[] forLevel(int level) {
        for (int i = 0; i < LEVELING_MAPS.length; i++) {
            if (level <= LEVELING_MAPS[i][1]) {
                return LEVELING_MAPS[i];
            }
        }
        return LEVELING_MAPS[LEVELING_MAPS.length - 1];
    }

    /** Quái trong danh sách để đánh: giữ mục tiêu đang đánh, không thì loại đang có quái sống; không có thì id đầu. */
    static int pickMob(int[] row, Char me) {
        if (me.mobFocus != null && me.mobFocus.hp > 0 && listed(row, me.mobFocus.templateId)) {
            return me.mobFocus.templateId;
        }
        for (int i = 0; i < GameScr.vMob.size(); i++) {
            Mob mob = (Mob) GameScr.vMob.elementAt(i);
            if (mob != null && mob.hp > 0 && listed(row, mob.templateId)) {
                return mob.templateId;
            }
        }
        return row[3];
    }

    static boolean listed(int[] row, int templateId) {
        for (int i = 3; i < row.length; i++) {
            if (row[i] == templateId) {
                return true;
            }
        }
        return false;
    }

    /** Log: mọi loại quái đang sống trên map kèm level, đánh dấu * loại trong danh sách. */
    static String describeMobs(int[] row) {
        StringBuffer sb = new StringBuffer("[");
        StringBuffer seen = new StringBuffer(",");
        for (int i = 0; i < GameScr.vMob.size(); i++) {
            Mob mob = (Mob) GameScr.vMob.elementAt(i);
            if (mob == null || seen.toString().indexOf("," + mob.templateId + ",") >= 0) {
                continue;
            }
            seen.append(mob.templateId).append(',');
            sb.append(listed(row, mob.templateId) ? "*" : "").append('#').append(mob.templateId).append(' ')
                    .append(Uplevel49Session.mobName(mob.templateId)).append(" lv").append(mob.level).append(' ');
        }
        return sb.append(']').toString();
    }
}
