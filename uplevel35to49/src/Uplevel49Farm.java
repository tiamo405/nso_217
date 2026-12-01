/**
 * Một bước "đánh quái X ở map Y (và nhặt vật phẩm Z)" của nhiệm vụ chính tuyến.
 *
 * Tiến độ lấy từ server (task.count của bước hiện tại, task.counts[index] là số cần) — không tự đếm,
 * nên restart/đăng nhập lại vẫn tiếp tục đúng số đã đạt. Đánh bằng As35.grind (MOB_GRIND: thường +
 * tinh anh + thủ lĩnh, Char.fieldFC ưu tiên tinh anh/thủ lĩnh cùng template), nhặt bằng Auto.fieldAC; món
 * Auto bỏ sót (xa / nhặt hụt) thì Picker tự đi nhặt. Khu đông / tiến độ đứng yên -> Uplevel49ZoneHop.
 * Không bao giờ vứt vật phẩm: hành trang đầy chỉ cảnh báo.
 */
final class Uplevel49Farm {
    private final String tag;
    final Uplevel49ZoneHop hop;
    final Uplevel49Kit.Picker picker;
    private int lastIndex = -1;
    private int lastCount = Integer.MIN_VALUE;
    private int lastMapZone = Integer.MIN_VALUE;

    Uplevel49Farm(String tag, long stallMs) {
        this(tag, new Uplevel49ZoneHop(tag, stallMs));
    }

    Uplevel49Farm(String tag, Uplevel49ZoneHop hop) {
        this.tag = tag;
        this.hop = hop;
        this.picker = new Uplevel49Kit.Picker(tag);
    }

    void reset() {
        this.lastIndex = -1;
        this.lastCount = Integer.MIN_VALUE;
        this.hop.reset();
        this.picker.reset();
    }

    static int required(Task task) {
        return task.counts != null && task.index >= 0 && task.index < task.counts.length ? task.counts[task.index] : -1;
    }

    /**
     * @param mobId   template quái (-1 = mọi quái trên map)
     * @param pickIds id vật phẩm cần nhặt (null = không nhặt gì thêm); pickIds[0] giao cho Auto.fieldAC
     */
    void tick(As35 bot, Char me, Task task, int map, int mobId, int[] pickIds, String what) {
        if (task.index != this.lastIndex) {
            this.lastIndex = task.index;
            this.lastCount = Integer.MIN_VALUE;
            this.hop.reset();
            this.picker.reset();
            Uplevel35to49.log(this.tag + " BƯỚC " + task.index + ": " + what + " map=" + map + " mob=" + mobId
                    + " (" + (mobId < 0 ? "mọi quái" : Uplevel49Session.mobName(mobId)) + ")"
                    + (pickIds == null ? "" : " nhặt=" + ids(pickIds)) + " tiến độ=" + task.count + "/" + required(task));
        }
        int pickId = pickIds == null || pickIds.length == 0 ? -1 : pickIds[0];
        int mapZone = TileMap.mapID * 1000 + TileMap.zoneID;
        if (mapZone != this.lastMapZone) {
            // itemMapID chỉ có nghĩa trong một khu (đã thấy lặp lại giữa các khu) -> quên danh sách đã bỏ.
            this.lastMapZone = mapZone;
            this.picker.reset();
        }
        if (TileMap.mapID != map) {
            this.hop.away();
            bot.grind(map, mobId, pickId);
            return;
        }
        if (task.count != this.lastCount) {
            if (this.lastCount != Integer.MIN_VALUE) {
                Uplevel35to49.logEvery(this.tag + "-count", 15000L, this.tag + " tiến độ " + task.count + "/"
                        + required(task) + " (khu " + TileMap.zoneID + ")" + bagCounts(me, pickIds));
            }
            this.lastCount = task.count;
        }
        Uplevel35to49.logEvery(this.tag + "-diag", 60000L, this.tag + " DIAG " + what + " " + task.count + "/"
                + required(task) + " map=" + map + " khu=" + TileMap.zoneID + " người khác=" + Uplevel49Kit.otherPlayers()
                + " bagFree=" + Char.fieldBF() + bagCounts(me, pickIds) + " mobs=" + Uplevel49Kit.describeMobs()
                + " đất=" + Uplevel49Kit.describeGround());
        if (pickIds != null && Char.fieldBF() <= 0 && !hasStack(me, pickIds)) {
            Uplevel35to49.logEvery(this.tag + "-bagfull", 60000L, this.tag + " CẢNH BÁO hành trang đầy, chưa có chồng "
                    + ids(pickIds) + " -> không nhặt được (không tự vứt đồ)");
        }
        if (this.hop.tick(bot, task.count)) {
            return;
        }
        if (pickIds != null && this.picker.tick(me, pickIds, 600, true)) {
            return;
        }
        bot.grind(map, mobId, pickId);
    }

    void requestHop(String reason) {
        this.hop.requestHop(reason);
    }

    private static boolean hasStack(Char me, int[] pickIds) {
        for (int i = 0; i < pickIds.length; i++) {
            if (Uplevel49Kit.countBag(me, pickIds[i]) > 0) {
                return true;
            }
        }
        return false;
    }

    static String bagCounts(Char me, int[] pickIds) {
        if (pickIds == null) {
            return "";
        }
        StringBuffer out = new StringBuffer(" túi[");
        for (int i = 0; i < pickIds.length; i++) {
            out.append(i == 0 ? "" : " ").append(pickIds[i]).append('=').append(Uplevel49Kit.countBag(me, pickIds[i]));
        }
        return out.append(']').toString();
    }

    static String ids(int[] values) {
        StringBuffer out = new StringBuffer();
        for (int i = 0; i < values.length; i++) {
            out.append(i == 0 ? "" : ",").append(values[i]).append(':').append(Uplevel49Kit.itemName(values[i]));
        }
        return out.toString();
    }
}
