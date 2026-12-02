/**
 * ctaskId 32 — Soba (npc 20, làng Chakumi map 38), "NV Rèn luyện ý chí", mốc level 49.
 * Bảng server: tasks[32] = [20@38, lv, -2@38, 20@38]; bước live: 0 "Trình độ đạt cấp 49",
 * 1 "Tìm lại vật phẩm", 2 "Báo cáo với Soba".
 *
 *  bước 0: đạt level 49 -> As35.levelUp ở map 41 (đổi bằng -Dnso.uplevel49.levelmap.32)
 *  bước 1: câu ở thác nước làng Chakumi:
 *          đứng mặt đất (180,360) map 38 -> dùng Cần câu 266 (Service.useItem) -> đứng yên chờ kết quả.
 *          Live 2026-12-02: đúng chỗ thì ~3s sau server gửi cmd 10 (xóa Cần câu khỏi túi = trượt); trúng thì
 *          server chuyển sang bước 2 (As35 tự về Soba trả). Đứng lơ lửng (180,348) server chỉ trả cmd 11 (dùng
 *          xong, không tác dụng, cần còn nguyên) -> phải đứng đúng mặt đất. Hết cần -> Soba menu 0/0 đưa lại
 *          miễn phí (live: cmd 63 menu rồi cmd 8 thêm Cần câu). Trúng (live lần 7): cmd 8 thêm Guốc gỗ 267, cmd 10
 *          thu Cần câu, bước -> 2. Nguồn tọa độ: AutoNv.cauCa của AUTO50_X1.
 *  bước cuối: As35 tự về Soba trả nhiệm vụ.
 *
 * Tiến độ chỉ đọc từ server (task.index); restart giữa chừng tiếp tục câu ngay. Chỗ đứng đổi bằng
 * -Dnso.uplevel49.waterfall=x,y, giới hạn lần câu mỗi phiên -Dnso.uplevel49.s49.maxCasts (mặc định 300).
 */
final class TaskSoba49 extends Uplevel49Task implements Uplevel35to49.ServerTextListener {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.soba49", 32).intValue();
    static final int LEVEL_REQUIRED = 49;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(32, 41);
    static final int VILLAGE_MAP = 38;
    static final int NPC_SOBA = 20;
    static final int ROD_ID = 266;
    static final int CLOG_ID = 267;
    static final int[] SPOT = parseSpot(System.getProperty("nso.uplevel49.waterfall", "180,360"));
    static final int MAX_CASTS = Integer.getInteger("nso.uplevel49.s49.maxCasts", 300).intValue();
    /** Server trả kết quả sau ~4s (thanh chờ); quá hạn mà cần còn nguyên = lần câu bị hủy. */
    static final long RESULT_WAIT_MS = 8000L;
    static final int MAX_STALLS = 5;
    static final int MAX_SOBA_ASKS = 3;

    private int casts;
    private int stalls;
    private int sobaAsks;
    private long sobaAskAt;
    private long useAt;
    private int rodBefore;
    private volatile String reply;

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Soba49";
    }

    void reset() {
        this.casts = 0;
        this.stalls = 0;
        this.sobaAsks = 0;
        this.sobaAskAt = 0L;
        this.useAt = 0L;
        this.reply = null;
    }

    public void onServerText(String kind, String text) {
        long now = System.currentTimeMillis();
        if (now - this.useAt < 12000L || now - this.sobaAskAt < 12000L) {
            this.reply = kind + ": " + text;
        }
    }

    void step(As35 bot, Char me, Task task) {
        switch (task.index) {
            case 0:
                bot.levelUp(LEVEL_REQUIRED, LEVEL_MAP, -1);
                return;
            case 1:
                this.fish(bot, me);
                return;
            default:
                Uplevel35to49.logEvery("s49-step", 10000L, "Soba49 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }

    private void fish(As35 bot, Char me) {
        long now = System.currentTimeMillis();
        int rods = Uplevel49Kit.countBag(me, ROD_ID);
        if (this.useAt > 0L) {
            // Đứng yên tới khi server thu cần (trượt) hoặc quá hạn; trúng thì server đổi bước, tick này không tới đây.
            if (rods == this.rodBefore && now - this.useAt < RESULT_WAIT_MS) {
                return;
            }
            this.stalls = rods == this.rodBefore ? this.stalls + 1 : 0;
            Uplevel35to49.log("S49 KẾT QUẢ lần " + this.casts + " tại (" + me.cx + "," + me.cy + ") sau "
                    + (now - this.useAt) + "ms: Cần câu " + this.rodBefore + " -> " + rods + ", Guốc gỗ "
                    + Uplevel49Kit.countBag(me, CLOG_ID) + " | lời server: " + (this.reply == null ? "-" : this.reply)
                    + " | " + As35.describeTask(me));
            this.useAt = 0L;
            if (this.stalls >= MAX_STALLS) {
                bot.finish("nhiệm vụ 32: " + MAX_STALLS + " lần dùng Cần câu liên tiếp server không phản hồi"
                        + " (cần không mất, bước không đổi) tại (" + me.cx + "," + me.cy + "); lời server: " + this.reply);
                return;
            }
        }
        if (!bot.goMap(VILLAGE_MAP)) {
            Uplevel35to49.logEvery("s49-route", 10000L, "S49 đi làng Chakumi map " + VILLAGE_MAP);
            return;
        }
        Item rod = Uplevel35Support.findItem(me.arrItemBag, ROD_ID);
        if (rod == null) {
            this.askSoba(bot, me, now);
            return;
        }
        this.sobaAsks = 0;
        if (this.casts >= MAX_CASTS) {
            bot.finish("nhiệm vụ 32: đã câu " + this.casts + " lần chưa xong bước (giới hạn -Dnso.uplevel49.s49.maxCasts)");
            return;
        }
        if (Math.abs(me.cx - SPOT[0]) > 24 || Math.abs(me.cy - SPOT[1]) > 6) {
            Uplevel35to49.logEvery("s49-walk", 5000L, "S49 đi tới thác (" + SPOT[0] + "," + SPOT[1] + ") từ "
                    + me.cx + "," + me.cy);
            Char.fieldAC(SPOT[0], SPOT[1]);
            return;
        }
        ++this.casts;
        this.reply = null;
        this.rodBefore = rods;
        this.useAt = now;
        Uplevel35to49.log("S49 CÂU lần " + this.casts + " Cần câu bagIndex=" + rod.indexUI + " tại (" + me.cx + ","
                + me.cy + ")");
        Service.gI().useItem(rod.indexUI);
    }

    /** Hết Cần câu (trượt thì server thu): Soba đưa lại miễn phí, menu 0/0 như AUTO50. Cooldown 8s, tối đa 3 lần liền. */
    private void askSoba(As35 bot, Char me, long now) {
        if (now - this.sobaAskAt < 8000L) {
            return;
        }
        if (this.sobaAsks >= MAX_SOBA_ASKS) {
            bot.finish("nhiệm vụ 32: xin Soba " + this.sobaAsks + " lần không nhận được Cần câu (266); lời server: "
                    + this.reply + "; túi " + Uplevel49Kit.describeBag(me));
            return;
        }
        Npc npc = Uplevel35Support.walkToNpc(NPC_SOBA);
        if (npc == null) {
            Uplevel35to49.logEvery("s49-soba", 5000L, "S49 hết Cần câu -> đi tới Soba");
            return;
        }
        this.sobaAskAt = now;
        ++this.sobaAsks;
        this.reply = null;
        Uplevel35to49.log("S49 xin Cần câu Soba lần " + this.sobaAsks + " (đã câu " + this.casts + " lần)");
        me.npcFocus = npc;
        Service.gI().openMenu(NPC_SOBA);
        Service.gI().menu((byte) 0, NPC_SOBA, 0, 0);
    }

    static int[] parseSpot(String value) {
        String[] parts = value.split(",");
        return new int[] {Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())};
    }
}
