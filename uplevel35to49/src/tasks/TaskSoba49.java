/**
 * ctaskId 32 — Soba (npc 20, làng Chakumi map 38), "Rèn luyện ý chí", mốc level 49.
 * Bảng server: tasks[32] = [20@38, lv, -2@38, 20@38] -> bước giữa gắn chính map 38 (làng Chakumi).
 *
 *  bước 0: đạt level 49 -> đánh quái map 41 (đổi bằng -Dnso.uplevel49.levelmap.32)
 *  bước 1: tìm vật phẩm ở thác nước làng Chakumi. Item (RMS vjitem): 266 Cần câu (type 24 = vật phẩm
 *          nhiệm vụ dùng được, "Vật phẩm nhiệm vụ"), 267 Guốc gỗ (type 25, "Đồ dùng của Soba").
 *  bước cuối: As35 tự về Soba trả nhiệm vụ.
 *
 * Đã làm (có căn cứ): giữ Cần câu trong túi (túi -> rương -> xin lại Soba, đúng hướng dẫn nhiệm vụ); có
 * Guốc gỗ thì mang về Soba; quét ô thác nước của map 38 từ dữ liệu map (TileMap.types bit 32 = ô thác
 * nước, đúng bit client dùng để vẽ thác) và log tọa độ để xác minh.
 *
 * CHƯA XÁC MINH (không có trong source): đứng chỗ nào của thác và trình tự dùng Cần câu. Vì vậy mặc định
 * KHÔNG dùng Cần câu thử, mà dừng nhân vật với "THIẾU DỮ LIỆU" + tọa độ thác quét được. Bật thao tác khi
 * đã xác minh trong game:
 *   -Dnso.uplevel49.waterfall=x,y          đứng (x,y) trên map 38 rồi dùng Cần câu
 *   -Dnso.uplevel49.waterfall.probe=true   thử lần lượt chân các thác quét được (mỗi chỗ tối đa 3 lần)
 */
final class TaskSoba49 extends Uplevel49Task implements Uplevel35to49.ServerTextListener {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.soba49", 32).intValue();
    static final int LEVEL_REQUIRED = 49;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(32, 41);
    static final int VILLAGE_MAP = 38;
    static final int NPC_SOBA = 20;
    static final int ROD_ID = 266;
    static final int CLOG_ID = 267;
    static final String WATERFALL = System.getProperty("nso.uplevel49.waterfall", "");
    static final boolean PROBE = Boolean.getBoolean("nso.uplevel49.waterfall.probe");
    static final int USES_PER_SPOT = 3;
    static final long RESULT_WAIT_MS = 8000L;
    /** Bit loại ô "thác nước" trong TileMap.types (TileMap.gameAA: maps[i] == 17 -> types[i] |= 32). */
    static final int TILE_WATERFALL = 32;

    private boolean boxChecked;
    private int sobaAsks;
    private long sobaAskAt;
    private int[][] spots;
    private int spotIndex;
    private int usesAtSpot;
    private long useAt;
    private int clogBefore;
    private int rodBefore;
    private boolean scanLogged;
    private volatile String reply;

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Soba49";
    }

    void reset() {
        this.boxChecked = false;
        this.sobaAsks = 0;
        this.sobaAskAt = 0L;
        this.spots = null;
        this.spotIndex = 0;
        this.usesAtSpot = 0;
        this.useAt = 0L;
        this.scanLogged = false;
        this.reply = null;
    }

    public void onServerText(String kind, String text) {
        if (this.useAt > 0L && System.currentTimeMillis() - this.useAt < 12000L) {
            this.reply = kind + ": " + text;
        }
    }

    void step(As35 bot, Char me, Task task) {
        switch (task.index) {
            case 0:
                bot.levelUp(LEVEL_REQUIRED, LEVEL_MAP, -1);
                return;
            case 1:
                this.waterfall(bot, me, task);
                return;
            default:
                Uplevel35to49.logEvery("s49-step", 10000L, "Soba49 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }

    private void waterfall(As35 bot, Char me, Task task) {
        long now = System.currentTimeMillis();
        if (this.useAt > 0L) {
            if (now - this.useAt < RESULT_WAIT_MS && Uplevel49Kit.countBag(me, CLOG_ID) == this.clogBefore) {
                return;
            }
            Uplevel35to49.log("S49 KẾT QUẢ dùng Cần câu tại (" + me.cx + "," + me.cy + "): Guốc gỗ " + this.clogBefore
                    + " -> " + Uplevel49Kit.countBag(me, CLOG_ID) + ", Cần câu " + this.rodBefore + " -> "
                    + Uplevel49Kit.countBag(me, ROD_ID) + " | lời server: " + (this.reply == null ? "-" : this.reply)
                    + " | " + As35.describeTask(me));
            this.useAt = 0L;
        }
        if (Uplevel49Kit.countBag(me, CLOG_ID) > 0) {
            Uplevel35to49.logEvery("s49-clog", 30000L, "S49 có Guốc gỗ (id " + CLOG_ID + ") -> mang về Soba");
            bot.talkToTaskNpc("mang Guốc gỗ về Soba");
            return;
        }
        Item rod = Uplevel35Support.findItem(me.arrItemBag, ROD_ID);
        if (rod == null) {
            this.noRod(bot, me);
            return;
        }
        if (!bot.goMap(VILLAGE_MAP)) {
            Uplevel35to49.logEvery("s49-route", 10000L, "S49 đi làng Chakumi map " + VILLAGE_MAP);
            return;
        }
        if (this.spots == null) {
            this.spots = this.resolveSpots();
            this.spotIndex = 0;
            this.usesAtSpot = 0;
        }
        if (this.spots.length == 0) {
            bot.finish("THIẾU DỮ LIỆU nhiệm vụ 32: chưa xác minh chỗ đứng ở thác nước làng Chakumi và trình tự dùng"
                    + " Cần câu; thác quét từ map 38: " + describeWaterfalls()
                    + ". Xác minh trong game rồi chạy với -Dnso.uplevel49.waterfall=x,y");
            return;
        }
        if (this.usesAtSpot >= USES_PER_SPOT) {
            ++this.spotIndex;
            this.usesAtSpot = 0;
        }
        if (this.spotIndex >= this.spots.length) {
            bot.finish("nhiệm vụ 32: đã dùng Cần câu ở " + this.spots.length + " chỗ (mỗi chỗ " + USES_PER_SPOT
                    + " lần) không có Guốc gỗ / server không đổi bước; lời server cuối: " + this.reply);
            return;
        }
        int x = this.spots[this.spotIndex][0];
        int y = this.spots[this.spotIndex][1];
        if (Math.abs(me.cx - x) > 24 || Math.abs(me.cy - y) > 72) {
            Uplevel35to49.logEvery("s49-walk", 5000L, "S49 đi tới thác (" + x + "," + y + ") từ " + me.cx + "," + me.cy);
            Char.fieldAC(x, y);
            return;
        }
        this.useAt = now;
        this.reply = null;
        ++this.usesAtSpot;
        this.clogBefore = Uplevel49Kit.countBag(me, CLOG_ID);
        this.rodBefore = Uplevel49Kit.countBag(me, ROD_ID);
        Uplevel35to49.log("S49 DÙNG Cần câu id=" + ROD_ID + " bagIndex=" + rod.indexUI + " tại (" + me.cx + "," + me.cy
                + ") chỗ " + (this.spotIndex + 1) + "/" + this.spots.length + " lần " + this.usesAtSpot);
        Service.gI().useItem(rod.indexUI);
    }

    /** Điểm dùng Cần câu: cấu hình -D, hoặc (khi bật probe) chân các thác quét từ dữ liệu map. */
    private int[][] resolveSpots() {
        if (!this.scanLogged) {
            this.scanLogged = true;
            Uplevel35to49.log("S49 THÁC NƯỚC map " + TileMap.mapID + " (" + TileMap.mapName + ") quét TileMap.types bit "
                    + TILE_WATERFALL + ": " + describeWaterfalls());
        }
        if (WATERFALL.length() > 0) {
            String[] parts = WATERFALL.split(",");
            try {
                return new int[][] {{Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())}};
            } catch (Exception ex) {
                Uplevel35to49.log("S49 -Dnso.uplevel49.waterfall=" + WATERFALL + " sai định dạng x,y: " + ex);
                return new int[0][];
            }
        }
        if (PROBE) {
            return scanWaterfalls();
        }
        return new int[0][];
    }

    /** Mỗi cụm cột liền nhau có ô thác nước -> {x giữa cụm, y = mép dưới ô thác thấp nhất}. */
    static int[][] scanWaterfalls() {
        int[] types = TileMap.types;
        int w = TileMap.tmw;
        int h = TileMap.tmh;
        int size = TileMap.size;
        if (types == null || w <= 0 || h <= 0) {
            return new int[0][];
        }
        int[] bottom = new int[w];
        for (int x = 0; x < w; x++) {
            bottom[x] = -1;
            for (int y = 0; y < h; y++) {
                int i = y * w + x;
                if (i < types.length && (types[i] & TILE_WATERFALL) == TILE_WATERFALL) {
                    bottom[x] = y;
                }
            }
        }
        java.util.Vector out = new java.util.Vector();
        int x = 0;
        while (x < w) {
            if (bottom[x] < 0) {
                x++;
                continue;
            }
            int start = x;
            int low = bottom[x];
            while (x < w && bottom[x] >= 0) {
                low = Math.max(low, bottom[x]);
                x++;
            }
            int mid = (start + x) * size / 2;
            out.addElement(new int[] {mid, (low + 1) * size});
        }
        int[][] result = new int[out.size()][];
        for (int i = 0; i < result.length; i++) {
            result[i] = (int[]) out.elementAt(i);
        }
        return result;
    }

    static String describeWaterfalls() {
        int[][] spots = scanWaterfalls();
        if (spots.length == 0) {
            return "không có ô thác nước";
        }
        StringBuffer out = new StringBuffer();
        for (int i = 0; i < spots.length; i++) {
            out.append(i == 0 ? "" : " ").append('(').append(spots[i][0]).append(',').append(spots[i][1]).append(')');
        }
        return out.toString();
    }

    /** Mất Cần câu: rương -> xin lại Soba (hướng dẫn nhiệm vụ) tối đa 3 lần -> dừng nhân vật. */
    private void noRod(As35 bot, Char me) {
        if (!this.boxChecked) {
            this.boxChecked = true;
            Item fromBox = Uplevel35Support.takeFromBox(ROD_ID);
            Uplevel35to49.log("S49 túi không có Cần câu -> rương: " + (fromBox == null ? "không có" : "đã lấy"));
            return;
        }
        if (this.sobaAsks >= 3) {
            bot.finish("nhiệm vụ 32: không có Cần câu (266) trong túi/rương, Soba không đưa lại; túi "
                    + Uplevel49Kit.describeBag(me));
            return;
        }
        if (!bot.goMap(VILLAGE_MAP)) {
            return;
        }
        Npc npc = Uplevel35Support.walkToNpc(NPC_SOBA);
        long now = System.currentTimeMillis();
        if (npc == null || now - this.sobaAskAt < 8000L) {
            return;
        }
        this.sobaAskAt = now;
        ++this.sobaAsks;
        Uplevel35to49.log("S49 xin lại Cần câu Soba lần " + this.sobaAsks);
        GameScr.fieldAB(NPC_SOBA, 0, 0);
        Service.gI().getTask(NPC_SOBA, 0, -1);
        LockGame.fieldAO();
    }
}
