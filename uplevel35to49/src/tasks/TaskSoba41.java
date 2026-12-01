/**
 * ctaskId 28 — Soba (npc 20, làng Chakumi map 38), "Kiên trì diệt ác", mốc level 41.
 * Bảng server: tasks[28] = [20@38, lv, -2@14, -2@15, 20@38].
 *
 *  bước 0: đạt level 41 -> đánh quái map 15 (Vách núi Ito)
 *  bước 1: diệt 500 Ốc ma (mob 42, map 14 Rừng Aokigahara)
 *  bước 2: diệt 500 Chuột chũi (mob 43, map 15 Vách núi Ito) — tên bước server gửi là "Tiêu diệt Chuột
 *          hoang(500)" (live 2026-11-25), dữ liệu quái client gọi mob 43 là "Chuột chũi": nhận diện theo ID 43
 *  bước cuối: As35 tự về Soba trả nhiệm vụ.
 */
final class TaskSoba41 extends Uplevel49Task {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.soba41", 28).intValue();
    static final int LEVEL_REQUIRED = 41;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(28, 15);
    static final int OC_MA_MAP = 14;
    static final int OC_MA_MOB = 42;
    static final int CHUOT_MAP = 15;
    static final int CHUOT_MOB = 43;

    private final Uplevel49Farm farm = new Uplevel49Farm("S41", 180000L);

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Soba41";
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
                this.farm.tick(bot, me, task, OC_MA_MAP, OC_MA_MOB, null, "diệt Ốc ma");
                return;
            case 2:
                this.farm.tick(bot, me, task, CHUOT_MAP, CHUOT_MOB, null, "diệt Chuột chũi");
                return;
            default:
                Uplevel35to49.logEvery("s41-step", 10000L, "Soba41 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }
}
