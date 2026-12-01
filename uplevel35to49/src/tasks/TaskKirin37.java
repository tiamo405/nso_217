/**
 * ctaskId 25 — Kirin (npc 19, làng Kojin map 10), "Rèn luyện", mốc level 37.
 * Bảng server: tasks[25] = [19@10, lv, -2@13, -2@52, 19@10].
 *
 *  bước 0: đạt level 37 -> đánh quái map 52 (Rừng Kappa)
 *  bước 1: diệt 500 Rết tinh (mob 37, map 13 Rừng gỗ Kouji)
 *  bước 2: diệt 500 Dơi vàng (mob 38, map 52 Rừng Kappa)
 *  bước cuối: As35 tự về Kirin trả nhiệm vụ.
 */
final class TaskKirin37 extends Uplevel49Task {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.kirin37", 25).intValue();
    static final int LEVEL_REQUIRED = 37;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(25, 52);
    static final int RET_TINH_MAP = 13;
    static final int RET_TINH_MOB = 37;
    static final int DOI_VANG_MAP = 52;
    static final int DOI_VANG_MOB = 38;

    private final Uplevel49Farm farm = new Uplevel49Farm("K37", 180000L);

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Kirin37";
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
                this.farm.tick(bot, me, task, RET_TINH_MAP, RET_TINH_MOB, null, "diệt Rết tinh");
                return;
            case 2:
                this.farm.tick(bot, me, task, DOI_VANG_MAP, DOI_VANG_MOB, null, "diệt Dơi vàng");
                return;
            default:
                Uplevel35to49.logEvery("k37-step", 10000L, "Kirin37 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }
}
