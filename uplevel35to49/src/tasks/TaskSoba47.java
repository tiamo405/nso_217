/**
 * ctaskId 31 — Soba (npc 20, làng Chakumi map 38), "Dự trữ lương thực", mốc level 47.
 * Bảng server: tasks[31] = [20@38, lv, -2@16, -2@68, 20@38].
 *
 *  bước 0: đạt level 47 -> đánh quái map 41 (Khu đá đỏ Akai)
 *  bước 1: 200 Giỏ Cá hổ (item 264, type 25, xếp chồng) — đánh Cá hổ (mob 47) map 16 Thung lũng Taira
 *  bước 2: 200 Giỏ Rắn tía (item 265, type 25, xếp chồng) — đánh Rắn tía (mob 48) map 68 Núi Anzen
 *  bước cuối: As35 tự về Soba trả nhiệm vụ.
 * Đây là nhiệm vụ đánh quái nhặt đồ rơi (không phải câu cá). Mob id != item id.
 */
final class TaskSoba47 extends Uplevel49Task {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.soba47", 31).intValue();
    static final int LEVEL_REQUIRED = 47;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(31, 41);
    static final int CA_HO_MAP = 16;
    static final int CA_HO_MOB = 47;
    static final int GIO_CA_HO = 264;
    static final int RAN_TIA_MAP = 68;
    static final int RAN_TIA_MOB = 48;
    static final int GIO_RAN_TIA = 265;

    private final Uplevel49Farm farm = new Uplevel49Farm("S47", 180000L);

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Soba47";
    }

    void reset() {
        this.farm.reset();
    }

    void step(As35 bot, Char me, Task task) {
        switch (task.index) {
            case 0:
                bot.levelUp(LEVEL_REQUIRED, LEVEL_MAP, -1);
                return;
            case 1:
                this.farm.tick(bot, me, task, CA_HO_MAP, CA_HO_MOB, new int[] {GIO_CA_HO}, "nhặt Giỏ Cá hổ");
                return;
            case 2:
                this.farm.tick(bot, me, task, RAN_TIA_MAP, RAN_TIA_MOB, new int[] {GIO_RAN_TIA}, "nhặt Giỏ Rắn tía");
                return;
            default:
                Uplevel35to49.logEvery("s47-step", 10000L, "Soba47 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }
}
