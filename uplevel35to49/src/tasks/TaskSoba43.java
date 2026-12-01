/**
 * ctaskId 29 — Soba (npc 20, làng Chakumi map 38), "Giết Tinh Anh", mốc level 43.
 * Bảng server: tasks[29] = [20@38, lv, -2@15, 20@38].
 *
 *  bước 0: đạt level 43 -> đánh quái map 15 (map 41 cần lv45+; đổi bằng -Dnso.uplevel49.levelmap.29)
 *  bước 1: diệt 10 Dù ma Tinh Anh ở map 15 (Vách núi Ito).
 *  bước cuối: As35 tự về Soba trả nhiệm vụ.
 *
 * Nhận diện tinh anh (source client): cùng template quái (Dù ma = mob 44), khác ở Mob.levelBoss:
 * 0 thường, 1 tinh anh (maxHp = 10 x hp template), 2 thủ lĩnh (100 x), 3 boss — Auto.fieldAA(Mob) và gói
 * quái từ server. Auto.fieldAB(mob, mask) lọc theo levelBoss qua mask (1 thường, 2 TA, 4 TL, 8 boss).
 * Bot đánh Dù ma bằng MOB_GRIND (thường + TA + TL; Char.fieldFC ưu tiên TA/TL cùng template) để tinh anh
 * xuất hiện lại; tiến độ chỉ lấy từ task.count của server. Không thấy tinh anh / tiến độ đứng yên -> đổi khu.
 *
 * Lệnh bài hoàn thành (item 663, mô tả "Dùng để hoàn thành tức thời nhiệm vụ đang nhận"): nếu có trong
 * HÀNH TRANG thì dùng 1 lần (đánh dấu đã thử vào Uplevel49State để không dùng lặp). Lệnh bài chỉ tính cho
 * nhiệm vụ chính tuyến (không ăn vào NVHN/Tà Thú). Chờ server đổi bước;
 * không đổi -> log "không tác dụng" và đi săn tinh anh như thường.
 * Tắt: -Dnso.uplevel49.lenhbai=false.
 */
final class TaskSoba43 extends Uplevel49Task {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.soba43", 29).intValue();
    static final int LEVEL_REQUIRED = 43;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(29, 15);
    static final int ELITE_MAP = 15;
    static final int DU_MA_MOB = 44;
    static final int LENH_BAI_ID = 663;
    static final boolean USE_LENH_BAI = !"false".equals(System.getProperty("nso.uplevel49.lenhbai"));
    /** Không thấy Dù ma tinh anh trong khu quá lâu -> đổi khu. */
    static final long NO_ELITE_MS = Long.getLong("nso.uplevel49.s43.noEliteMs", 240000L).longValue();

    private final Uplevel49Farm farm = new Uplevel49Farm("S43", 360000L);
    private long lenhBaiSentAt;
    private int lenhBaiIndexBefore = -1;
    private long eliteSeenAt;
    private int eliteZone = -1;

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Soba43";
    }

    void reset() {
        this.farm.reset();
        this.lenhBaiSentAt = 0L;
        this.eliteSeenAt = 0L;
        this.eliteZone = -1;
    }

    void step(As35 bot, Char me, Task task) {
        switch (task.index) {
            case 0:
                bot.levelUp(LEVEL_REQUIRED, LEVEL_MAP, -1);
                return;
            case 1:
                if (this.tryLenhBai(me, task)) {
                    return;
                }
                this.huntElite(bot, me, task);
                return;
            default:
                Uplevel35to49.logEvery("s43-step", 10000L, "Soba43 bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }

    /** true = đang chờ kết quả lệnh bài (tick này không làm gì khác). */
    private boolean tryLenhBai(Char me, Task task) {
        long now = System.currentTimeMillis();
        if (this.lenhBaiSentAt > 0L) {
            if (now - this.lenhBaiSentAt < 8000L) {
                return true;
            }
            this.lenhBaiSentAt = 0L;
            Uplevel35to49.log("S43 LỆNH BÀI 663 không làm server đổi bước (index vẫn " + task.index + ", count="
                    + task.count + ") -> không tác dụng với nhiệm vụ chính tuyến, đi săn tinh anh. Lời server gần nhất: "
                    + Uplevel49Session.lastText);
            Uplevel49State.put("lenhbai663.result", "no-effect index=" + task.index + " count=" + task.count);
            return false;
        }
        if (!USE_LENH_BAI || Uplevel49State.get("lenhbai663.tried") != null) {
            return false;
        }
        Item token = Uplevel35Support.findItem(me.arrItemBag, LENH_BAI_ID);
        if (token == null) {
            return false;
        }
        Uplevel49State.put("lenhbai663.tried", Uplevel49Kit.today());
        this.lenhBaiSentAt = now;
        this.lenhBaiIndexBefore = task.index;
        Uplevel35to49.log("S43 LỆNH BÀI dùng Lệnh bài hoàn thành id=" + LENH_BAI_ID + " bagIndex=" + token.indexUI
                + " sl=" + token.quantity + " (" + As35.describeTask(me) + ")");
        Service.gI().useItem(token.indexUI);
        return true;
    }

    private void huntElite(As35 bot, Char me, Task task) {
        long now = System.currentTimeMillis();
        if (TileMap.mapID == ELITE_MAP) {
            if (TileMap.zoneID != this.eliteZone) {
                this.eliteZone = TileMap.zoneID;
                this.eliteSeenAt = now;
            }
            int elites = Uplevel49Kit.aliveMobs(DU_MA_MOB, 1);
            if (elites > 0) {
                if (now - this.eliteSeenAt > 10000L) {
                    Uplevel35to49.log("S43 thấy " + elites + " Dù ma tinh anh ở khu " + TileMap.zoneID
                            + " (" + task.count + "/" + Uplevel49Farm.required(task) + ")");
                }
                this.eliteSeenAt = now;
            } else if (now - this.eliteSeenAt > NO_ELITE_MS) {
                this.farm.requestHop("không thấy Dù ma tinh anh " + (now - this.eliteSeenAt) / 1000L + "s");
                this.eliteSeenAt = now;
            }
        }
        this.farm.tick(bot, me, task, ELITE_MAP, DU_MA_MOB, null, "diệt Dù ma tinh anh");
    }
}
