/**
 * Lớp cơ sở cho nhiệm vụ 24..32: trước mỗi bước giữ đủ bình HP/MP lv30 bằng M35HpPotions.ensureStock
 * của uplevel35 (thiếu < 50 HP hoặc < 25 MP thì ghé Làng chài map 32, NPC 3, shop 7 mua bù, 500 yên/bình,
 * tối đa 50 bình mỗi lần; thiếu yên thì đánh luôn). Uống vẫn do cơ chế tự uống gốc của game (Char.isAHP,
 * Code.run -> Char.gameAE(16)).
 *
 * Live 2026-11-25: As35 không tự mua bình ngoài nhiệm vụ 23; nhân vật lv40 hết bình sau nhiệm vụ 25 và
 * chết ~1 lần/phút ở map 14 (Dơi lửa). Tắt: -Dnso.uplevel49.potions=false.
 */
abstract class Uplevel49Task extends Uplevel35Task {
    static final boolean RESTOCK = !"false".equals(System.getProperty("nso.uplevel49.potions"));
    static final M35HpPotions POTIONS = new M35HpPotions();

    final void tick(As35 bot, Char me, Task task) {
        if (RESTOCK && !POTIONS.ensureStock(bot, me)) {
            return;
        }
        this.step(bot, me, task);
    }

    /** Bước giữa của nhiệm vụ (task.index 0..n-2), gọi mỗi tick sau khi đã đủ bình. */
    abstract void step(As35 bot, Char me, Task task);
}
