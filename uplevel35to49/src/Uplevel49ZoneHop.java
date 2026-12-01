/**
 * Đổi khu khi farm không còn hiệu quả (tổng quát hóa logic đổi khu của TaskMatsurugi32).
 *
 * Việc đổi khu thật dùng Auto.fieldAB(int) có sẵn (đi tới NPC 13 "Khu vực", mở danh sách khu, chọn khu
 * kế tiếp hoặc khu ít người nếu Char.fieldFD bật). Lớp này chỉ quyết định KHI NÀO đổi:
 *  - tiến độ (task.count / số vật phẩm) đứng yên quá stallMs, hoặc
 *  - khu đông người (>= CROWD_LIMIT người khác) liên tục CROWD_MS, hoặc
 *  - task gọi requestHop() (vd. không thấy tinh anh).
 * Có cooldown giữa hai lần đổi, giới hạn số lần đổi mỗi giờ và timeout cho một lần đổi.
 * Khu bắt đầu dò lệch theo hash tên nhân vật (pseudo-random) để nhiều bot không dồn vào cùng một khu.
 */
final class Uplevel49ZoneHop {
    static final long HOP_TIMEOUT_MS = 30000L;
    static final long COOLDOWN_MS = Long.getLong("nso.uplevel49.hop.cooldownMs", 90000L).longValue();
    static final int MAX_HOPS_PER_HOUR = Integer.getInteger("nso.uplevel49.hop.maxPerHour", 12).intValue();
    static final int CROWD_LIMIT = Integer.getInteger("nso.uplevel49.hop.crowd", 6).intValue();
    static final long CROWD_MS = Long.getLong("nso.uplevel49.hop.crowdMs", 60000L).longValue();

    private final String tag;
    private final long stallMs;
    private final long cooldownMs;
    private final int maxHopsPerHour;
    private int lastProgress = Integer.MIN_VALUE;
    private long lastProgressAt;
    private int hopFromZone = -1;
    private int hopBase;
    private long hopStartedAt;
    private long lastHopAt;
    private long crowdedSince;
    private int zoneKey = Integer.MIN_VALUE;
    private long zoneSince;
    private String pendingReason;
    private int pendingZone = -1;
    private int hops;
    private long hourStartedAt;
    private int hopsThisHour;

    Uplevel49ZoneHop(String tag, long stallMs) {
        this(tag, stallMs, COOLDOWN_MS, MAX_HOPS_PER_HOUR);
    }

    /** cooldownMs / maxHopsPerHour riêng cho nhiệm vụ nhặt vật phẩm cố định mỗi khu (vd. Tinh thể băng). */
    Uplevel49ZoneHop(String tag, long stallMs, long cooldownMs, int maxHopsPerHour) {
        this.tag = tag;
        this.stallMs = stallMs;
        this.cooldownMs = cooldownMs;
        this.maxHopsPerHour = maxHopsPerHour;
    }

    void reset() {
        this.lastProgress = Integer.MIN_VALUE;
        this.lastProgressAt = 0L;
        this.hopFromZone = -1;
        this.crowdedSince = 0L;
        this.pendingReason = null;
    }

    /** Rời map / chết: tính lại thời gian đứng yên từ lúc quay lại. */
    void away() {
        this.lastProgressAt = System.currentTimeMillis();
        this.hopFromZone = -1;
        this.crowdedSince = 0L;
    }

    void requestHop(String reason) {
        if (this.pendingReason == null) {
            this.pendingReason = reason;
            this.pendingZone = TileMap.zoneID;
        }
    }

    long idleMs() {
        return this.lastProgressAt == 0L ? 0L : System.currentTimeMillis() - this.lastProgressAt;
    }

    /**
     * Gọi mỗi tick khi đang ở đúng map farm. Trả true khi đang đổi khu (tick này không đánh).
     */
    boolean tick(As35 bot, int progress) {
        long now = System.currentTimeMillis();
        if (progress != this.lastProgress) {
            this.lastProgress = progress;
            this.lastProgressAt = now;
        }
        if (this.lastProgressAt == 0L) {
            this.lastProgressAt = now;
        }

        if (this.hopFromZone >= 0) {
            if (TileMap.zoneID != this.hopFromZone) {
                Uplevel35to49.log(this.tag + " ĐỔI KHU " + this.hopFromZone + " -> " + TileMap.zoneID
                        + " (lần " + this.hops + ", tiến độ=" + progress + ")");
                this.finishHop(now);
                return false;
            }
            if (now - this.hopStartedAt > HOP_TIMEOUT_MS) {
                Uplevel35to49.log(this.tag + " đổi khu thất bại sau " + HOP_TIMEOUT_MS / 1000L
                        + "s, ở lại khu " + TileMap.zoneID);
                this.finishHop(now);
                return false;
            }
            bot.fieldAB(this.hopBase);
            return true;
        }

        if (this.pendingReason != null && this.pendingZone != TileMap.zoneID) {
            // Khu đã đổi (Auto tự đổi / chết / đăng nhập lại) trước khi kịp thực hiện: yêu cầu cũ hết hiệu lực.
            this.pendingReason = null;
        }
        String reason = this.pendingReason;
        if (reason == null && now - this.lastProgressAt > this.stallMs) {
            reason = "tiến độ " + progress + " đứng yên " + (now - this.lastProgressAt) / 1000L + "s";
        }
        int key = TileMap.mapID * 1000 + TileMap.zoneID;
        if (key != this.zoneKey) {
            this.zoneKey = key;
            this.zoneSince = now;
            this.crowdedSince = 0L;
        }
        int crowd = Uplevel49Kit.otherPlayers();
        // Vừa vào khu (As35 khi tới map luôn vào khu 0 nếu tắt "khu ít người") mà đông sẵn thì đổi sớm,
        // còn đông lên trong lúc đang farm thì chờ CROWD_MS cho khỏi đổi vì người đi ngang.
        long crowdWait = this.crowdedSince > 0L && this.crowdedSince - this.zoneSince < 20000L ? 3000L : CROWD_MS;
        if (crowd >= CROWD_LIMIT) {
            if (this.crowdedSince == 0L) {
                this.crowdedSince = now;
            } else if (reason == null && now - this.crowdedSince > crowdWait) {
                reason = "khu đông " + crowd + " người";
            }
        } else {
            this.crowdedSince = 0L;
        }
        if (reason == null) {
            return false;
        }
        if (now - this.lastHopAt < this.cooldownMs) {
            return false;
        }
        if (now - this.hourStartedAt > 3600000L) {
            this.hourStartedAt = now;
            this.hopsThisHour = 0;
        }
        if (this.hopsThisHour >= this.maxHopsPerHour) {
            Uplevel35to49.logEvery(this.tag + "-hop-limit", 300000L, this.tag + " đã đổi khu " + this.hopsThisHour
                    + " lần trong giờ, tạm ở lại khu " + TileMap.zoneID + " (" + reason + ")");
            this.pendingReason = null;
            this.lastProgressAt = now;
            return false;
        }
        if (GameScr.fieldAI(13) == null) {
            Uplevel35to49.logEvery(this.tag + "-hop-nonpc", 120000L, this.tag + " map " + TileMap.mapID
                    + " không có NPC đổi khu, ở lại khu " + TileMap.zoneID + " (" + reason + ")");
            this.pendingReason = null;
            this.lastProgressAt = now;
            return false;
        }
        ++this.hops;
        ++this.hopsThisHour;
        this.hopFromZone = TileMap.zoneID;
        this.hopStartedAt = now;
        String name = Char.getMyChar().cName == null ? "" : Char.getMyChar().cName;
        int[] zones = GameScr.gI().zones;
        int count = zones == null || zones.length < 2 ? 30 : zones.length;
        this.hopBase = ((name.hashCode() & 0x7fffffff) + this.hops * 7) % count;
        if ((this.hopBase + 1) % count == TileMap.zoneID) {
            // Auto.fieldAB(base) chọn khu base+1: tránh chọn lại đúng khu đang đứng.
            this.hopBase = (this.hopBase + 1) % count;
        }
        Uplevel35to49.log(this.tag + " đổi khu từ " + TileMap.zoneID + ": " + reason + " (dò từ khu "
                + this.hopBase + ", người khác=" + crowd + ")");
        bot.fieldAB(this.hopBase);
        return true;
    }

    private void finishHop(long now) {
        this.hopFromZone = -1;
        this.lastHopAt = now;
        this.lastProgressAt = now;
        this.crowdedSince = 0L;
        this.pendingReason = null;
    }
}
