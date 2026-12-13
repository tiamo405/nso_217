import java.util.Vector;

/**
 * Ngay sau khi nhận quà giftcode (As20 uplevelGiftDone, mọi ctaskId), bán mọi món trong hành trang có template id
 * thuộc delllllllllll.txt (UplevelBagSell.sellIds, trừ UplevelBagSell.KEEP). Mỗi nhân vật chạy một lần;
 * AccountAutoManager gọi reset() cùng lúc với As20.uplevelResetAccountState().
 */
final class Uplevel1to35GiftSell {
    /** ctaskId tối thiểu để As20 đi nhập giftcode (uplevel gốc: 6). */
    static final int GIFT_MIN_TASK = Integer.getInteger("nso.uplevel1to35.gift.minTask", 0).intValue();
    private static final long SELL_TIMEOUT_MS = 1500L;
    /** Thư nhận xong nhưng gói cập nhật hành trang có thể tới sau: quét tiếp ít nhất chừng này. */
    private static final long SETTLE_MS = 3000L;

    private static boolean done;
    private static Vector ids;
    private static Vector skipSlots = new Vector();
    private static int pendingSlot = -1;
    private static int pendingId = -1;
    private static long pendingAt;
    private static int sold;
    private static long startAt;

    private Uplevel1to35GiftSell() {
    }

    static void reset() {
        done = false;
        skipSlots = new Vector();
        pendingSlot = -1;
        pendingId = -1;
        pendingAt = 0L;
        sold = 0;
        startAt = 0L;
    }

    /** true = đang bán, As20 chờ tick sau; false = xong, As20 làm tiếp bước gift. */
    static boolean tick(Char me) {
        if (done || me == null || me.arrItemBag == null) {
            return false;
        }
        if (ids == null) {
            ids = UplevelBagSell.sellIds();
            Uplevel1to35.log("GIFT SELL đã đọc " + ids.size() + " ID cần bán");
        }
        Item[] bag = me.arrItemBag;
        long now = System.currentTimeMillis();
        if (startAt == 0L) {
            startAt = now;
        }
        if (pendingSlot >= 0) {
            Item cur = pendingSlot < bag.length ? bag[pendingSlot] : null;
            if (cur == null || cur.template == null || cur.template.id != pendingId) {
                ++sold;
                pendingSlot = -1;
            } else if (now - pendingAt < SELL_TIMEOUT_MS) {
                return true;
            } else {
                Uplevel1to35.log("GIFT SELL server không bán id=" + pendingId + " ô " + pendingSlot
                        + " locked=" + cur.isLock + "; bỏ qua");
                skipSlots.addElement(new Integer(pendingSlot));
                pendingSlot = -1;
            }
        }
        for (int i = bag.length - 1; i >= 0; --i) {
            Item item = bag[i];
            if (item == null || item.template == null || skipSlots.contains(new Integer(i))
                    || !ids.contains(new Integer(item.template.id))
                    || UplevelBagSell.isFutureBook(item.template.type, item.template.level, me.clevel)) {
                continue;
            }
            pendingSlot = i;
            pendingId = item.template.id;
            pendingAt = now;
            Uplevel1to35.log("GIFT SELL bán id=" + pendingId + " " + item.template.name + " ô " + item.indexUI
                    + " sl=" + item.quantity + " locked=" + item.isLock);
            Service.gI().saleItem1(item.indexUI, item.quantity);
            return true;
        }
        if (now - startAt < SETTLE_MS) {
            return true;
        }
        done = true;
        Uplevel1to35.log("GIFT SELL xong, đã bán=" + sold + " bỏ qua=" + skipSlots.size());
        return false;
    }
}
