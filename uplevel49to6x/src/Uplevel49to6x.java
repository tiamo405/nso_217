/**
 * Giai đoạn farm của runtime uplevel49to6x: nhân vật đã xong nhiệm vụ 32 (ctaskId > 32, lv49+) KHÔNG làm
 * nhiệm vụ nữa, chỉ đánh quái lên level ở map theo level (bảng Uplevel6xMaps), vừa đánh
 * vừa nhặt đá cấp 5/6 + đồ 5x hợp level rồi mặc (Uplevel6xGear), học + cộng skill lv50 (Uplevel6xSkills).
 *
 * Chạy trong tick của As35 (transform chèn farmTick sau phần chung: hồi sinh, Nấm linh chi, Mũ Noel, thức ăn,
 * sách võ công, chọn skill) nên bỏ hẳn phần nhiệm vụ (không gặp Guriin / NPC nhiệm vụ). Mua bình HP/MP lv30, giữ
 * yên dự trữ cho thức ăn. Không có điểm dừng.
 */
public final class Uplevel49to6x {
    static final String TAG = "FARM6X";
    /** >= 0: ép đánh mọi quái ở map này, bỏ qua bảng Uplevel6xMaps. */
    static final int FORCE_MAP = Integer.getInteger("nso.uplevel6x.map", -1).intValue();
    /** Exp đứng yên lâu vậy (khu hết quái / bị giành) thì đổi khu. */
    static final long STALL_MS = Long.getLong("nso.uplevel6x.stallMs", 180000L).longValue();

    private static final Uplevel49ZoneHop HOP = new Uplevel49ZoneHop(TAG, STALL_MS);
    private static final Uplevel49Kit.Picker PICKER = new Uplevel49Kit.Picker(TAG);
    private static final Uplevel6xGear GEAR = new Uplevel6xGear();
    private static int lastMapZone = Integer.MIN_VALUE;
    private static int lastLevel = -1;

    private Uplevel49to6x() {
    }

    static boolean isFarm(Char me) {
        return me != null && me.ctaskId > Uplevel35to49.LAST_TASK;
    }

    /** As35.fieldAA (transform): true = tick này thuộc giai đoạn farm (As35 không chạy phần nhiệm vụ). */
    static boolean farmTick(As35 bot, Char me) {
        if (!isFarm(me)) {
            return false;
        }
        if (me.clevel != lastLevel) {
            lastLevel = me.clevel;
            Uplevel35to49.log(TAG + " level=" + me.clevel + " ctaskId=" + me.ctaskId + " map farm=" + farmMap(me)
                    + " sp=" + me.sPoint + " skill50=" + Uplevel6xSkills.describe(Uplevel6xSkills.skill50(me))
                    + " đồ=" + Uplevel6xGear.describeBody(me));
        }
        // As35.configure cài UplevelSkillPlan; giai đoạn farm cộng thêm skill lv50 (method ref tĩnh, không tạo object mới).
        Code.skillUpTarget = Uplevel6xSkills::upgradeTarget;
        // Bình HP 15 / MP 20 (lv30): chỉ mua khi đang ở trường (vừa chết hồi sinh / ghé mua thức ăn), tại Kiriko
        // của trường, không bỏ map farm đi mua. Chỉ tiêu phần yên trên mức dự trữ cho thức ăn
        // (-Dnso.uplevel35.m35.reserveYen, start-workers đặt UPLEVEL49TO6X_RESERVE_YEN), thiếu thì đánh luôn.
        if (!Uplevel49Task.restockAtSchool(bot, me)) {
            return true;
        }
        if (GEAR.tickBag(me)) {
            return true;
        }
        int[] row = Uplevel6xMaps.forLevel(me.clevel);
        int farmMap = farmMap(me);
        if (TileMap.mapID != farmMap) {
            HOP.away();
            bot.grind(farmMap, -1, -1);
            return true;
        }
        int mapZone = TileMap.mapID * 1000 + TileMap.zoneID;
        if (mapZone != lastMapZone) {
            // itemMapID chỉ có nghĩa trong một khu.
            lastMapZone = mapZone;
            PICKER.reset();
        }
        int[] wanted = Uplevel6xGear.wantedIds(me, true);
        Uplevel35to49.logEvery(TAG + "-diag", 60000L, TAG + " DIAG level=" + me.clevel + " exp=" + me.gameBE
                + " khu=" + TileMap.zoneID + " người khác=" + Uplevel49Kit.otherPlayers() + " bagFree=" + Char.fieldBF()
                + " cầnNhặt=" + Uplevel49Farm.ids(wanted) + " mobs=" + Uplevel49Kit.describeMobs()
                + " đất=" + Uplevel49Kit.describeGround() + " quáiMap=" + Uplevel6xMaps.describeMobs(row));
        if (HOP.tick(bot, (int) me.gameBE + me.clevel)) {
            return true;
        }
        if (Char.fieldBF() <= 0) {
            Uplevel35to49.logEvery(TAG + "-bagfull", 60000L, TAG + " CẢNH BÁO hành trang đầy -> không nhặt đá/đồ 5x"
                    + " (không tự vứt đồ)");
        } else if (wanted.length > 0 && PICKER.tick(me, wanted, 600, false)) {
            return true;
        }
        bot.grind(farmMap, FORCE_MAP >= 0 ? -1 : Uplevel6xMaps.pickMob(row, me), -1);
        return true;
    }

    static int farmMap(Char me) {
        return FORCE_MAP >= 0 ? FORCE_MAP : Uplevel6xMaps.forLevel(me.clevel)[2];
    }
}
