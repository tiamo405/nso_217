import java.io.InputStream;
import java.util.Hashtable;

/**
 * Xóa (bán cho NPC hệ thống: Service.saleItem1, như AutoPrepareNvhn) đồ có id trong delllllllllll.txt (build.sh
 * copy vào classes; id cách nhau bởi ';'). Chống đầy túi / rương theo 3 lớp:
 *  1. không nhặt đồ trong danh sách (Code.fieldAA hook -> skipPick), nguồn rác lớn nhất khi farm;
 *  2. túi: lúc vào game, mỗi 10 phút, và ngay khi còn < BAG_MIN ô trống (tối đa 1 lần/phút);
 *  3. rương: một lần mỗi tiến trình, lúc đứng cạnh Kamakura ở Tone trước khi đi map 53 (rương chỉ mở qua menu
 *     "Mở rương"; requestItem(4) không mở được). daily-loop chạy lại worker mỗi ngày sau khi nhận thư quà -> rương
 *     được dọn hằng ngày. Rút từng món sang túi rồi bán, giữ lại ít nhất 1 ô túi.
 * Không đụng vật phẩm NLSK, mặt nạ, phù (test kiểm tra danh sách không chứa chúng).
 */
final class NlskClean {
    static final int BAG_MIN = Integer.getInteger("nso.nlsk.bagMin", 5).intValue();
    private static final long BAG_EVERY_MS = 10L * 60L * 1000L;
    private static Hashtable ids;
    private static boolean boxDone;
    private static long bagAt;

    private NlskClean() {
    }

    /** true = xong, NlskFarm đi tiếp; false = vừa dọn (bận) tick này. */
    static boolean tick(Char me) {
        if (ids().isEmpty()) {
            return true;
        }
        long now = System.currentTimeMillis();
        boolean low = Char.fieldBF() < BAG_MIN;
        if (bagAt == 0L || now - bagAt > BAG_EVERY_MS || low && now - bagAt > 60000L) {
            bagAt = now;
            int sold = cleanBag(me);
            if (sold > 0 || low) {
                NlskFarm.log("CLEAN túi: xóa " + sold + " món, còn " + Char.fieldBF() + " ô trống");
            }
            return sold == 0;
        }
        return true;
    }

    /** Code.fieldAA(ItemTemplate) (transform): true = đồ trong danh sách xóa, không nhặt (ở mọi map khi bot NLSK chạy). */
    static boolean skipPick(ItemTemplate t) {
        return t != null && t.type != 19 && Code.fieldAB instanceof As35 && ids().containsKey(new Integer(t.id));
    }

    private static int cleanBag(Char me) {
        int sold = 0;
        Item[] bag = me.arrItemBag;
        for (int i = bag == null ? -1 : bag.length - 1; i >= 0; i--) {
            Item item = bag[i];
            if (item != null && item.template != null && ids().containsKey(new Integer(item.template.id)) && sell(me, item)) {
                sold++;
            }
        }
        return sold;
    }

    /** Kamakura không có mục "Mở rương": bỏ dọn rương cho tiến trình này. */
    static void skipBox() {
        boxDone = true;
    }

    static boolean boxPending() {
        return !boxDone && !ids().isEmpty() && Char.fieldBF() > 1;
    }

    /** Đang cạnh Kamakura, menu server đã mở: chọn "Mở rương" (menuIndex) rồi dọn. Thử 1 lần mỗi tiến trình. */
    static void cleanBox(Char me, int menuIndex) {
        boxDone = true;
        me.arrItemBox = null;
        // Kamakura: "Mở rương" -> menu con [Mở rương | Mở bộ sưu tập | Cải trang | Tháo cải trang] -> chọn lại "Mở rương".
        for (int level = 0; level < 3 && me.arrItemBox == null && menuIndex >= 0; level++) {
            int seq = NlskFarm.menuSeq;
            GameScr.fieldAB(NlskFarm.KAMAKURA_NPC, menuIndex, 0);
            long deadline = System.currentTimeMillis() + 3000L;
            while (me.arrItemBox == null && NlskFarm.menuSeq == seq && System.currentTimeMillis() < deadline) {
                Auto.fieldAA(100L);
            }
            menuIndex = NlskFarm.menuSeq == seq ? -1 : NlskFarm.menuIndex(NlskFarm.menuText0(), "mở rương");
        }
        if (GameCanvas.menu != null) {
            GameCanvas.menu.showMenu = false;
        }
        if (me.arrItemBox == null) {
            NlskFarm.log("CLEAN rương: server không trả rương sau khi chọn Mở rương, menu=" + NlskFarm.menuText());
            return;
        }
        Item[] box = me.arrItemBox;
        int sold = 0;
        int junk = 0;
        for (int i = box.length - 1; i >= 0; i--) {
            Item item = box[i];
            if (item == null || item.template == null || !ids().containsKey(new Integer(item.template.id))) {
                continue;
            }
            junk++;
            if (Char.fieldBF() <= 1) {
                continue; // giữ 1 ô túi; phần còn lại dọn ở lần chạy sau
            }
            int id = item.template.id;
            Service.gI().itemBoxToBag(item.indexUI);
            Item bagItem = Uplevel35Support.waitBagItem(id, 2000L);
            if (bagItem != null && sell(me, bagItem)) {
                sold++;
            }
        }
        NlskFarm.log("CLEAN rương: " + junk + " món trong danh sách, đã xóa " + sold + ", túi còn " + Char.fieldBF() + " ô");
    }

    private static boolean sell(Char me, Item item) {
        int slot = item.indexUI;
        int id = item.template.id;
        Service.gI().saleItem1(slot, item.quantity);
        long deadline = System.currentTimeMillis() + 1500L;
        while (stillThere(me, slot, id) && System.currentTimeMillis() < deadline) {
            Auto.fieldAA(100L);
        }
        if (stillThere(me, slot, id)) {
            NlskFarm.logEvery("clean-fail-" + item.template.id, 600000L, "CLEAN server không cho xóa id="
                    + item.template.id + " " + item.template.name + (item.isLock ? " (khóa)" : ""));
            return false;
        }
        return true;
    }

    private static boolean stillThere(Char me, int slot, int id) {
        Item now = me.arrItemBag[slot];
        return now != null && now.template != null && now.template.id == id;
    }

    static Hashtable ids() {
        if (ids != null) {
            return ids;
        }
        ids = new Hashtable();
        try {
            InputStream in = NlskClean.class.getResourceAsStream("/delllllllllll.txt");
            if (in != null) {
                StringBuffer sb = new StringBuffer();
                for (int c; (c = in.read()) >= 0;) {
                    sb.append((char) c);
                }
                in.close();
                String[] parts = sb.toString().split("[;\\s]+");
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].length() > 0) {
                        ids.put(Integer.valueOf(parts[i]), Boolean.TRUE);
                    }
                }
            }
        } catch (Exception e) {
            NlskFarm.log("CLEAN lỗi đọc delllllllllll.txt: " + e);
        }
        NlskFarm.log("CLEAN danh sách xóa " + ids.size() + " id");
        return ids;
    }
}
