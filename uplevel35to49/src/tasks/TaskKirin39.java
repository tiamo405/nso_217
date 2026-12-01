/**
 * ctaskId 27 — Kirin (npc 19, làng Kojin map 10), thu thập Xác dơi lửa, mốc level 39.
 * Bảng server: tasks[27] = [19@10, lv, -2@14, 19@10].
 *
 *  bước 0: đạt level 39 -> đánh quái map 64
 *  bước 1: 100 Xác dơi lửa: đánh Dơi lửa (mob 41) ở map 14 Rừng Aokigahara, nhặt xác rơi ra.
 *  bước cuối: As35 tự về Kirin trả nhiệm vụ.
 *
 * Item (RMS vjitem): 236 Tinh thể băng "Vật phẩm nhiệm vụ"; 237 Tinh thể băng "Có thể trung hòa nhiệt độ";
 * 238 Xác dơi lửa; 239 Xác dơi lửa "Đã bị đóng băng" (đều type 23, xếp chồng).
 * Yêu cầu: có Tinh thể băng trong hành trang TRƯỚC khi nhặt (không có thì mất 1.000 HP mỗi lần nhặt).
 * -> Không có 236/237 trong túi (và không lấy được từ rương) thì KHÔNG tới map 14; hỏi Kirin tối đa 2 lần,
 *    vẫn không có -> dừng nhân vật với lý do rõ ràng.
 * Live 2026-11-25: nhận nhiệm vụ 27 Kirin đưa 100 viên 237; mỗi lần nhặt 238 trên đất -> mất 1 viên 237,
 * được 1 viên 239 (đã đóng băng); tiến độ server = số 239. Bot vẫn nhặt cả 238 và 239 (nếu có trên đất),
 * tiến độ đọc từ task.count, log K39 XÁC MINH mỗi khi tiến độ đổi. Khu đông: đồ rơi của người khác
 * ("Vật phẩm của người khác") bị bỏ ngay, khu đông thì đổi khu.
 */
final class TaskKirin39 extends Uplevel49Task {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.kirin39", 27).intValue();
    static final int LEVEL_REQUIRED = 39;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(27, 64);
    static final int BAT_MAP = 14;
    static final int BAT_MOB = 41;
    static final int CRYSTAL = 236;
    static final int CRYSTAL_NEUTRAL = 237;
    static final int BAT_BODY = 238;
    static final int BAT_FROZEN = 239;
    static final int NPC_MAP = 10;
    static final int NPC_KIRIN = 19;

    private final Uplevel49Farm farm = new Uplevel49Farm("K39", 180000L);
    private boolean boxChecked;
    private int kirinAsks;
    private long kirinAskAt;
    private boolean readyLogged;
    private int lastCount = Integer.MIN_VALUE;

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Kirin39";
    }

    void reset() {
        this.farm.reset();
        this.boxChecked = false;
        this.kirinAsks = 0;
        this.kirinAskAt = 0L;
        this.readyLogged = false;
        this.lastCount = Integer.MIN_VALUE;
    }

    void step(As35 bot, Char me, Task task) {
        switch (task.index) {
            case 0:
                bot.levelUp(LEVEL_REQUIRED, LEVEL_MAP, -1);
                return;
            case 1:
                this.collect(bot, me, task);
                return;
            default:
                Uplevel35to49.logEvery("k39-step", 10000L, "Kirin39 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }

    static String crystals(Char me) {
        return "236=" + Uplevel49Kit.countBag(me, CRYSTAL) + " 237=" + Uplevel49Kit.countBag(me, CRYSTAL_NEUTRAL)
                + " 238=" + Uplevel49Kit.countBag(me, BAT_BODY) + " 239=" + Uplevel49Kit.countBag(me, BAT_FROZEN);
    }

    private boolean hasCrystal(Char me) {
        return Uplevel49Kit.countBag(me, CRYSTAL_NEUTRAL) > 0 || Uplevel49Kit.countBag(me, CRYSTAL) > 0;
    }

    private void collect(As35 bot, Char me, Task task) {
        if (!this.hasCrystal(me)) {
            if (!this.boxChecked) {
                this.boxChecked = true;
                Item fromBox = Uplevel35Support.takeFromBox(CRYSTAL_NEUTRAL);
                if (fromBox == null) {
                    fromBox = Uplevel35Support.takeFromBox(CRYSTAL);
                }
                Uplevel35to49.log("K39 túi không có Tinh thể băng -> rương: "
                        + (fromBox == null ? "không có" : "lấy id " + fromBox.template.id) + " " + crystals(me));
                return;
            }
            this.askKirin(bot, me);
            return;
        }
        if (!this.readyLogged) {
            this.readyLogged = true;
            Uplevel35to49.log("K39 có Tinh thể băng, bắt đầu nhặt Xác dơi lửa: " + crystals(me));
        }
        if (task.count != this.lastCount) {
            if (this.lastCount != Integer.MIN_VALUE) {
                Uplevel35to49.logEvery("k39-verify", 20000L, "K39 XÁC MINH tiến độ " + this.lastCount + " -> "
                        + task.count + " túi " + crystals(me));
            }
            this.lastCount = task.count;
        }
        this.farm.tick(bot, me, task, BAT_MAP, BAT_MOB, new int[] {BAT_BODY, BAT_FROZEN}, "nhặt Xác dơi lửa");
    }

    private void askKirin(As35 bot, Char me) {
        if (this.kirinAsks >= 2) {
            bot.finish("nhiệm vụ 27: không có Tinh thể băng (236/237) trong túi/rương, Kirin không đưa thêm"
                    + " -> không nhặt Xác dơi lửa (mất 1.000 HP mỗi lần). Cần kiểm tra trong game. " + crystals(me));
            return;
        }
        if (TileMap.mapID != NPC_MAP) {
            Uplevel35to49.logEvery("k39-route", 10000L, "K39 thiếu Tinh thể băng -> về Kirin map " + NPC_MAP);
            bot.goMap(NPC_MAP);
            return;
        }
        Npc npc = Uplevel35Support.walkToNpc(NPC_KIRIN);
        long now = System.currentTimeMillis();
        if (npc == null || now - this.kirinAskAt < 8000L) {
            return;
        }
        this.kirinAskAt = now;
        ++this.kirinAsks;
        Uplevel35to49.log("K39 hỏi Kirin lần " + this.kirinAsks + " (thiếu Tinh thể băng) túi " + crystals(me));
        GameScr.fieldAB(NPC_KIRIN, 0, 0);
        Service.gI().getTask(NPC_KIRIN, 0, -1);
        LockGame.fieldAO();
    }
}
