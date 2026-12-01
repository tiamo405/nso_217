/**
 * ctaskId 26 — Kirin (npc 19, làng Kojin map 10), thu thập Tinh thể băng, mốc level 38.
 * Bảng server: tasks[26] = [19@10, lv, -2@64, 19@10] -> bước thu thập gắn map 64 (Hang Kugyou).
 *
 *  bước 0: đạt level 38 -> đánh quái map 64
 *  bước 1: 100 Tinh thể băng (item 236, type 23 "Vật phẩm nhiệm vụ", xếp chồng) ở map 64
 *  bước cuối: As35 tự về Kirin trả nhiệm vụ.
 *
 * Live 2026-11-25 (lgkhongkhongmot lv40): tên bước server "Nhặt tinh thể băng(100)"; Tinh thể băng NẰM
 * SẴN trên đất map 64, mỗi khu 3 viên ở điểm cố định (420,648) (60,336) (490,216); quái map 64 là
 * #40 Quỷ đầu lâu, #39 Heo vòi. Bot nhặt viên trong khu (gần thì Auto.fieldAC, xa/hụt thì Picker; viên
 * không tới được thì bỏ sau 12 lần), hết viên nhặt được thì đổi khu (cooldown 20s, tối đa 60 lần/giờ),
 * vẫn đánh quái khi không có gì để nhặt. CHƯA XÁC MINH: viên có hồi lại trong khu không / bao lâu.
 * Nếu ở map 64 quá NO_DATA_MS mà chưa từng thấy 236 trên đất và tiến độ = 0 -> dừng nhân vật.
 */
final class TaskKirin38 extends Uplevel49Task {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.kirin38", 26).intValue();
    static final int LEVEL_REQUIRED = 38;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(26, 64);
    static final int CRYSTAL_MAP = Integer.getInteger("nso.uplevel49.k38.map", 64).intValue();
    static final int CRYSTAL_ID = 236;
    static final long NO_DATA_MS = Long.getLong("nso.uplevel49.k38.noDataMs", 30L * 60L * 1000L).longValue();

    static final long HOP_COOLDOWN_MS = Long.getLong("nso.uplevel49.k38.hopCooldownMs", 20000L).longValue();
    static final int HOPS_PER_HOUR = Integer.getInteger("nso.uplevel49.k38.hopsPerHour", 60).intValue();

    private final Uplevel49Farm farm = new Uplevel49Farm("K38",
            new Uplevel49ZoneHop("K38", 180000L, HOP_COOLDOWN_MS, HOPS_PER_HOUR));
    private long zoneEnteredAt;
    private int zone = -1;
    private boolean seenOnGround;
    private long inMapMs;
    private long lastTickAt;

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Kirin38";
    }

    void reset() {
        this.farm.reset();
        this.seenOnGround = false;
        this.inMapMs = 0L;
        this.lastTickAt = 0L;
        this.zone = -1;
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
                Uplevel35to49.logEvery("k38-step", 10000L, "Kirin38 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }

    private void collect(As35 bot, Char me, Task task) {
        long now = System.currentTimeMillis();
        if (TileMap.mapID == CRYSTAL_MAP) {
            if (this.lastTickAt > 0L && now - this.lastTickAt < 5000L) {
                this.inMapMs += now - this.lastTickAt;
            }
            if (!this.seenOnGround && Uplevel49Kit.findGround(new int[] {CRYSTAL_ID}) != null) {
                this.seenOnGround = true;
                ItemMap item = Uplevel49Kit.findGround(new int[] {CRYSTAL_ID});
                Uplevel35to49.log("K38 THẤY Tinh thể băng trên đất @" + item.xEnd + "," + item.yEnd + " khu "
                        + TileMap.zoneID + " mobs=" + Uplevel49Kit.describeMobs());
            }
        }
        this.lastTickAt = now;
        if (TileMap.mapID == CRYSTAL_MAP) {
            if (TileMap.zoneID != this.zone) {
                this.zone = TileMap.zoneID;
                this.zoneEnteredAt = now;
            }
            // Cho khu mới vài giây nhận danh sách đồ trên đất trước khi kết luận "hết".
            if (now - this.zoneEnteredAt > 8000L && !this.farm.picker.hasPickable(new int[] {CRYSTAL_ID})) {
                this.farm.requestHop("khu " + TileMap.zoneID + " hết Tinh thể băng nhặt được");
            }
        }
        if (task.count <= 0 && !this.seenOnGround && this.inMapMs > NO_DATA_MS) {
            bot.finish("THIẾU DỮ LIỆU nhiệm vụ 26: ở map " + CRYSTAL_MAP + " " + this.inMapMs / 60000L
                    + " phút chưa thấy Tinh thể băng (id " + CRYSTAL_ID + ") rơi/nằm trên đất, tiến độ 0; "
                    + "cần xác minh vị trí thu thập trong game");
            return;
        }
        this.farm.tick(bot, me, task, CRYSTAL_MAP, -1, new int[] {CRYSTAL_ID}, "nhặt Tinh thể băng");
    }
}
