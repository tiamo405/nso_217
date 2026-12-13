import java.io.InputStream;
import java.util.Vector;

/**
 * Dọn hành trang cho mọi runtime uplevel (As20 + As35): mỗi lần vào game (bot mới) và mỗi lần đổi bậc thức ăn
 * (Uplevel35Support.foodLevelFor, vd. lv49 -> 50), bán
 *   - món có template id trong delllllllllll.txt (đóng gói vào JAR lúc build, cách nhau bằng ';'), trừ KEEP;
 *   - thức ăn (type 18) có level thấp hơn bậc đang dùng (lv4x bán thức ăn 1/10/20/30, lên 5x bán thêm 40).
 * Thức ăn không đưa vào file được vì phụ thuộc level nhân vật. Không bán sách võ công / món loại 27 có level cao
 * hơn nhân vật (vd. sách 48 Choukouhirenzo lv50 khi đang lv49): còn học về sau.
 */
final class UplevelBagSell {
    /** Món luồng gift của As20 cần giữ (túi vải 215/229, pet 829, đồ cất rương 383/242/523): không bán. */
    static final int[] KEEP = {215, 229, 829, 383, 242, 523};
    private static final long SELL_TIMEOUT_MS = 1500L;
    static final int SKILL_BOOK_TYPE = 27;

    private static Vector ids;
    private static Object owner;
    private static int doneFoodLevel = -1;
    private static boolean running;
    private static Vector skipSlots = new Vector();
    private static int pendingSlot = -1;
    private static int pendingId = -1;
    private static long pendingAt;
    private static int sold;

    private UplevelBagSell() {
    }

    /** bot = instance As20/As35 (mỗi lần vào game là instance mới). true = đang bán, bot chờ tick sau. */
    static boolean tick(Object bot, Char me) {
        if (me == null || me.arrItemBag == null || me.cHP <= 0) {
            return false;
        }
        int foodLevel = Uplevel35Support.foodLevelFor(me);
        if (bot != owner) {
            owner = bot;
            doneFoodLevel = -1;
            running = false;
        }
        if (foodLevel == doneFoodLevel) {
            return false;
        }
        if (!running) {
            running = true;
            pendingSlot = -1;
            skipSlots = new Vector();
            sold = 0;
            log("bắt đầu level=" + me.clevel + " thức ăn đang dùng lv" + foodLevel + " id file=" + sellIds().size());
        }
        Item[] bag = me.arrItemBag;
        long now = System.currentTimeMillis();
        if (pendingSlot >= 0) {
            Item cur = pendingSlot < bag.length ? bag[pendingSlot] : null;
            if (cur == null || cur.template == null || cur.template.id != pendingId) {
                ++sold;
                pendingSlot = -1;
            } else if (now - pendingAt < SELL_TIMEOUT_MS) {
                return true;
            } else {
                log("server không bán id=" + pendingId + " ô " + pendingSlot + " locked=" + cur.isLock + "; bỏ qua");
                skipSlots.addElement(new Integer(pendingSlot));
                pendingSlot = -1;
            }
        }
        for (int i = bag.length - 1; i >= 0; --i) {
            Item item = bag[i];
            if (item == null || item.template == null || skipSlots.contains(new Integer(i))) {
                continue;
            }
            boolean lowFood = isLowFood(item.template.type, item.template.level, foodLevel);
            if (!lowFood && (!sellIds().contains(new Integer(item.template.id))
                    || isFutureBook(item.template.type, item.template.level, me.clevel))) {
                continue;
            }
            pendingSlot = i;
            pendingId = item.template.id;
            pendingAt = now;
            log("bán id=" + pendingId + " " + item.template.name + (lowFood ? " (thức ăn lv" + item.template.level
                    + " < lv" + foodLevel + ")" : " (delllllllllll.txt)") + " ô " + item.indexUI
                    + " sl=" + item.quantity + " locked=" + item.isLock);
            Service.gI().saleItem1(item.indexUI, item.quantity);
            return true;
        }
        log("xong level=" + me.clevel + " đã bán=" + sold + " bỏ qua=" + skipSlots.size());
        doneFoodLevel = foodLevel;
        running = false;
        return false;
    }

    static boolean isLowFood(int type, int level, int foodLevel) {
        return type == Uplevel35Support.FOOD_TYPE && level < foodLevel;
    }

    static boolean isFutureBook(int type, int level, int charLevel) {
        return type == SKILL_BOOK_TYPE && level > charLevel;
    }

    static Vector sellIds() {
        if (ids == null) {
            ids = parseIds(readList());
        }
        return ids;
    }

    private static void log(String message) {
        System.out.println("UPLEVEL SELL " + message);
    }

    private static String readList() {
        InputStream in = UplevelBagSell.class.getResourceAsStream("/delllllllllll.txt");
        if (in == null) {
            log("không có delllllllllll.txt trong JAR: chỉ bán thức ăn level thấp");
            return "";
        }
        try {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            for (int n; (n = in.read(buf)) > 0; ) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), "UTF-8");
        } catch (Exception ex) {
            log("lỗi đọc delllllllllll.txt: " + ex);
            return "";
        } finally {
            try {
                in.close();
            } catch (Exception ignored) {
            }
        }
    }

    /** "1;2; 3;;x" -> [1,2,3] (bỏ trùng, bỏ giá trị không phải số, bỏ KEEP). */
    static Vector parseIds(String content) {
        Vector out = new Vector();
        String[] parts = content.split(";");
        for (int i = 0; i < parts.length; ++i) {
            try {
                Integer id = Integer.valueOf(parts[i].trim());
                if (!out.contains(id) && !isKept(id.intValue())) {
                    out.addElement(id);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    private static boolean isKept(int id) {
        for (int i = 0; i < KEEP.length; ++i) {
            if (KEEP[i] == id) {
                return true;
            }
        }
        return false;
    }

    /** Tự kiểm: java -cp build/classes UplevelBagSell */
    public static void main(String[] args) {
        Vector v = parseIds(" 761;736;;242;761;x;523;40\n");
        check(v.size() == 3 && v.contains(new Integer(761)) && v.contains(new Integer(40))
                && !v.contains(new Integer(242)) && !v.contains(new Integer(523)), "parseIds sai: " + v);
        check(isLowFood(18, 30, 40) && isLowFood(18, 1, 40) && !isLowFood(18, 40, 40), "lv4x");
        check(isLowFood(18, 40, 50) && !isLowFood(18, 60, 50) && !isLowFood(17, 1, 50), "lv5x / không phải thức ăn");
        check(!isLowFood(18, 1, 1), "lv<10 không bán Cơm nắm");
        check(isFutureBook(27, 50, 49) && !isFutureBook(27, 45, 49) && !isFutureBook(18, 50, 49), "sách lv50 ở lv49");
        System.out.println("UplevelBagSell OK " + v);
    }

    private static void check(boolean ok, String what) {
        if (!ok) {
            throw new AssertionError(what);
        }
    }
}
