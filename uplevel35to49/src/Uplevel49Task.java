/**
 * Lớp cơ sở cho nhiệm vụ 24..32: giữ bình HP/MP lv30 bằng M35HpPotions.ensureStock của uplevel35, nhưng CHỈ khi
 * đang ở trường (vừa chết hồi sinh, hoặc ghé mua thức ăn) và mua ngay tại Kiriko (npc 3, shop 7) của trường:
 * dưới 50 HP / 25 MP thì mua bù, 500 yên/bình, tối đa 50 bình mỗi lần; thiếu yên thì đánh luôn. Uống vẫn do cơ
 * chế tự uống gốc của game (Char.isAHP, Code.run -> Char.gameAE(16)).
 *
 * Live 2026-11-25: As35 không tự mua bình ngoài nhiệm vụ 23; nhân vật lv40 hết bình sau nhiệm vụ 25 và chết ~1
 * lần/phút ở map 14 -> thêm mua bình. Live 2026-12-04: bản cũ kiểm tra mọi tick và bỏ map đang đánh đi Làng chài
 * (worker-01 lv48: 204 chuyến / 13 giờ, 198 chuyến từ map 41, chủ yếu MP 24 -> 50) -> chỉ mua ở trường.
 * Tắt: -Dnso.uplevel49.potions=false.
 */
abstract class Uplevel49Task extends Uplevel35Task {
    static final boolean RESTOCK = !"false".equals(System.getProperty("nso.uplevel49.potions"));
    static final M35HpPotions POTIONS = new M35HpPotions();
    /** Đồ 3x/4x vừa nhặt vào túi: hỏi giá -> bán rác / mặc, rồi bán món cũ tháo ra. */
    static final Uplevel6xGear GEAR = new Uplevel6xGear();
    static final Uplevel49Kit.Picker GEAR_PICKER = new Uplevel49Kit.Picker("GEAR");
    private static int gearMapZone = Integer.MIN_VALUE;

    final void tick(As35 bot, Char me, Task task) {
        if (!restockAtSchool(bot, me) || GEAR.tickBag(me) || pickGear(me)) {
            return;
        }
        this.step(bot, me, task);
    }

    /** true = đi tiếp (không ở trường / đủ bình / không mua được); false = đang mua bình ở trường. */
    static boolean restockAtSchool(As35 bot, Char me) {
        int school = Uplevel35Support.schoolMap(me);
        if (!RESTOCK || TileMap.mapID != school) {
            return true;
        }
        M35HpPotions.shopMap = school;
        try {
            return POTIONS.ensureStock(bot, me);
        } finally {
            M35HpPotions.shopMap = -1;
        }
    }

    /** Đồ 3x/4x hợp level rơi trong bán kính 400 (mọi nhiệm vụ, cả lúc levelUp). true = đang đi nhặt. */
    static boolean pickGear(Char me) {
        int mapZone = TileMap.mapID * 1000 + TileMap.zoneID;
        if (mapZone != gearMapZone) {
            gearMapZone = mapZone; // itemMapID chỉ có nghĩa trong một khu.
            GEAR_PICKER.reset();
        }
        if (Char.fieldBF() <= 0) {
            return false;
        }
        int[] gear = Uplevel6xGear.wantedIds(me, false);
        Uplevel35to49.logEvery("gear-diag", 60000L, "GEAR DIAG level=" + me.clevel + " đồ="
                + Uplevel6xGear.describeBody(me) + " cầnNhặt=" + Uplevel49Farm.ids(gear) + " đất="
                + Uplevel49Kit.describeGround());
        return gear.length > 0 && GEAR_PICKER.tick(me, gear, 400, false);
    }

    /** Bước giữa của nhiệm vụ (task.index 0..n-2), gọi mỗi tick sau khi đã đủ bình. */
    abstract void step(As35 bot, Char me, Task task);
}
