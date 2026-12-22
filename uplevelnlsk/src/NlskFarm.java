/**
 * Farm vật phẩm sự kiện (runtime uplevelnlsk) ở map 53 Động Tamatamo (đường thường 45 Hang núi Kurai <-> 53 <-> 54,
 * không cần NPC dịch chuyển): đánh quái thường (bỏ tinh anh / thủ lĩnh, lọc level nếu cấu hình), nhặt đồ theo
 * item-nlsk.txt (id cách nhau bởi ';', build copy vào classes) + vật phẩm sự kiện + bình HP/MP 5x.
 * Đổi khu (Uplevel49ZoneHop) khi khu đông người, hết quái hoặc lâu không nhặt thêm được gì. Không có điểm dừng.
 *
 * Chạy đầu mỗi tick của As35 (transform), sau hồi sinh: thức ăn lv50 (Uplevel35Support.ensureFood, tự dùng bình
 * có sẵn trong túi, không mua bình), Mặt nạ Jiraiya/Konan (đeo; hết hạn 3 ngày thì mua lại 45 lượng ở Goosho),
 * Thiên nhãn phù (5h, 30 lượng ở Goosho), "Không nhận kinh nghiệm" ở Tajima (Làng Tone) theo level.
 * Thiếu lượng thì bỏ qua mua, 10 phút sau xem lại, vẫn đi đánh. Không dùng Nấm linh chi / Mũ Noel / nhiệm vụ.
 */
final class NlskFarm {
    static final int MAP = Integer.getInteger("nso.nlsk.map", 53).intValue();
    static final int TONE_MAP = 22;
    static final int KAMAKURA_NPC = 5;
    /** Goosho ở Làng Tone (menu server: Cửa hàng | Quầy sách | Thời trang | Gia tộc). */
    static final int GOOSHO_NPC = Integer.getInteger("nso.nlsk.gooshoNpc", 26).intValue();
    /** Lọc level quái ở map farm; mặc định không lọc (chưa đo live map 53). */
    static final int MIN_MOB_LEVEL = Integer.getInteger("nso.nlsk.minLevel", 0).intValue();
    static final int MAX_MOB_LEVEL = Integer.getInteger("nso.nlsk.maxLevel", 999).intValue();
    /** Không còn quái đánh được trong khu chừng này -> đổi khu. */
    static final long EMPTY_MS = Long.getLong("nso.nlsk.emptyMs", 20000L).longValue();
    /** Tổng số vật phẩm trong túi không tăng chừng này -> đổi khu. */
    static final long STALL_MS = Long.getLong("nso.nlsk.stallMs", 10L * 60L * 1000L).longValue();
    static final int MASK_MALE = 613;
    static final int MASK_FEMALE = 614;
    static final int PHU_ID = 538;
    /** Effect của Thiên nhãn phù (id 40 type 25, đo live 2026-12-07: còn ~4,4h, server từ chối dùng thêm). */
    static final int PHU_EFFECT = Integer.getInteger("nso.nlsk.phuEffect", 40).intValue();
    /** Vật phẩm cần nhặt, đọc từ /item-nlsk.txt (hiện cả số lượng trong túi lên uplevel_monitor). */
    static final int[] ITEMS = loadItems();
    private static final long RETRY_MS = 10L * 60L * 1000L;
    /** Tajima (npc 12, Làng Tone) menu 6 = nút đảo "Không nhận kinh nghiệm" (như nhanexp_and_doiyenquaxu.py). */
    static final int TAJIMA_NPC = 12;
    private static final int NO_EXP_MENU = 6;
    /**
     * Từ level này bật "Không nhận kinh nghiệm", dưới thì tắt; <= 0 = không đụng tới. Giống hệt uplevelvdmq (71): cùng
     * bộ tài khoản farm VDMQ (quái lv64, rớt đồ khi chênh <= 7 lv) nên không cho lên quá 71. Quái map 53 lv66-68
     * (đo live 2026-12-19) -> lv71 chênh tối đa 5.
     */
    static final int NO_EXP_LEVEL = Integer.getInteger("nso.nlsk.noExpLevel", 71).intValue();
    /** Trạng thái server báo sau lần bấm gần nhất; null = chưa biết (mỗi tiến trình hỏi lại 1 lần). */
    private static volatile Boolean noExp;
    private static volatile int noExpSeq;
    private static long noExpRetryAt;

    private static final Buy MASK = new Buy("MASK", 32, 45);
    private static final Buy PHU = new Buy("PHU", 14, 30);
    private static long skillAt;
    private static int skillLevel = -1;
    private static long menuAt;
    private static volatile String[] menu;
    static volatile int menuSeq;
    /** Khu có từ chừng này người khác -> đổi khu (vào map luôn rơi vào khu 0, đo live: 11-15 người). */
    static final int CROWD_LIMIT = Integer.getInteger("nso.nlsk.crowd", 6).intValue();
    /**
     * Cooldown 20s / 40 lần mỗi giờ: nhân vật lv69 chết ~30s một lần ở map 53, mỗi lần quay lại đều vào khu 0, nên
     * cooldown 90s mặc định của Uplevel49ZoneHop không kịp đổi khu lần nào.
     */
    private static final Uplevel49ZoneHop HOP = new Uplevel49ZoneHop("NLSK", STALL_MS,
            Long.getLong("nso.nlsk.hopCooldownMs", 20000L).longValue(),
            Integer.getInteger("nso.nlsk.hopsPerHour", 40).intValue());
    private static long mobsSeenAt;
    private static long crowdSince;

    private NlskFarm() {
    }

    static void log(String message) {
        Uplevel35to49.log("NLSK " + message);
    }

    static void logEvery(String key, long ms, String message) {
        Uplevel35to49.logEvery("nlsk-" + key, ms, "NLSK " + message);
    }

    /** As35.fieldAA (transform, sau hồi sinh): luôn true = tick này do NLSK xử lý. */
    static boolean tick(As35 bot, Uplevel35Support support, Char me) {
        Char.fieldFC = false; // không săn tinh anh / thủ lĩnh
        writeStartCounts(me);
        Code.skillUpTarget = Uplevel6xSkills::upgradeTarget;
        long now = System.currentTimeMillis();
        if (me.clevel != skillLevel || now - skillAt > 5000L) {
            skillLevel = me.clevel;
            skillAt = now;
            bot.selectAttackSkill(me);
        }
        if (!NlskClean.tick(me)) {
            return true;
        }
        if (!support.ensureFood(me)) {
            return true;
        }
        if (!MASK.ensure(bot, me, maskId(me), maskActive(me))) {
            return true;
        }
        if (!PHU.ensure(bot, me, PHU_ID, phuActive(me))) {
            return true;
        }
        if (TileMap.mapID != MAP) {
            HOP.away();
            mobsSeenAt = 0L;
            crowdSince = 0L;
            enter(bot);
            return true;
        }
        if (noExpWrong(me)) {
            // vừa qua ngưỡng level khi đang đánh: về Tone đổi "Không nhận kinh nghiệm" rồi quay lại
            logEvery("noexp-leave", 10000L, "level=" + me.clevel + " cần đổi Không nhận kinh nghiệm -> về Làng Tone");
            bot.goMap(TONE_MAP);
            return true;
        }
        logEvery("diag", 60000L, "level=" + me.clevel + " exp=" + me.gameBE + " khu=" + TileMap.zoneID
                + " hp=" + me.cHP + "/" + me.cMaxHP + " lượng=" + me.luong + " bagFree=" + Char.fieldBF()
                + " đồ=" + itemCounts(me) + " người khác=" + Uplevel49Kit.otherPlayers() + " mobs=" + describeMobs());
        if (Char.fieldBF() <= 2) {
            logEvery("bagfull", 300000L, "CẢNH BÁO hành trang còn " + Char.fieldBF() + " ô sau khi đã xóa đồ trong"
                    + " delllllllllll.txt -> chỉ nhặt thêm vào chồng đã có");
        }
        if (zoneHop(bot, me)) {
            return true;
        }
        bot.fieldAC(-1);
        bot.fieldAB(-1, As35.MOB_NORMAL);
        return true;
    }

    /** Đổi khu khi đông người / hết quái / lâu không nhặt thêm. true = đang đổi khu, tick này không đánh. */
    private static boolean zoneHop(As35 bot, Char me) {
        long now = System.currentTimeMillis();
        // Uplevel49ZoneHop nhớ khu cũ qua lần chết -> vào lại khu 0 đông sẵn phải chờ 60s; tự xét đông người ở đây.
        int crowd = Uplevel49Kit.otherPlayers();
        if (crowd < CROWD_LIMIT) {
            crowdSince = 0L;
        } else if (crowdSince == 0L) {
            crowdSince = now;
        } else if (now - crowdSince > 3000L) {
            HOP.requestHop("khu đông " + crowd + " người");
        }
        if (fightableMobs() > 0 || mobsSeenAt == 0L) {
            mobsSeenAt = now;
        } else if (now - mobsSeenAt > EMPTY_MS) {
            HOP.requestHop("hết quái " + (now - mobsSeenAt) / 1000L + "s");
        }
        boolean hopping = HOP.tick(bot, totalItems(me));
        if (hopping) {
            mobsSeenAt = now;
            crowdSince = 0L;
        }
        return hopping;
    }

    /** Quái thường còn sống, đúng khoảng level (cái bot sẽ đánh). */
    static int fightableMobs() {
        int count = 0;
        for (int i = 0; i < GameScr.vMob.size(); i++) {
            Mob mob = (Mob) GameScr.vMob.elementAt(i);
            if (mob != null && mob.hp > 0 && mob.status != 0 && mob.status != 1 && mob.levelBoss == 0 && !mob.isBoss
                    && mob.level >= MIN_MOB_LEVEL && mob.level <= MAX_MOB_LEVEL) {
                count++;
            }
        }
        return count;
    }

    /** Quái còn sống trong khu gộp theo template, kèm level (để đo map): "#41 Dơi lửa lv45 x6 (TA 1)". */
    static String describeMobs() {
        java.util.Hashtable counts = new java.util.Hashtable();
        StringBuffer order = new StringBuffer();
        for (int i = 0; i < GameScr.vMob.size(); i++) {
            Mob mob = (Mob) GameScr.vMob.elementAt(i);
            if (mob == null || mob.hp <= 0) {
                continue;
            }
            Integer key = new Integer(mob.templateId);
            int[] c = (int[]) counts.get(key);
            if (c == null) {
                c = new int[] {0, 0, mob.level, mob.level};
                counts.put(key, c);
                order.append(mob.templateId).append(',');
            }
            c[0]++;
            if (mob.levelBoss != 0 || mob.isBoss) {
                c[1]++;
            }
            c[2] = Math.min(c[2], mob.level);
            c[3] = Math.max(c[3], mob.level);
        }
        StringBuffer out = new StringBuffer("[");
        String[] ids = order.toString().split(",");
        for (int i = 0; i < ids.length && i < 10; i++) {
            if (ids[i].length() == 0) {
                continue;
            }
            int id = Integer.parseInt(ids[i]);
            int[] c = (int[]) counts.get(new Integer(id));
            out.append('#').append(id).append(' ').append(Uplevel49Session.mobName(id)).append(" lv").append(c[2]);
            if (c[3] != c[2]) {
                out.append('-').append(c[3]);
            }
            out.append(" x").append(c[0]).append(c[1] > 0 ? " (TA/TL " + c[1] + ")" : "").append(' ');
        }
        return out.append(']').toString();
    }

    static int totalItems(Char me) {
        int total = 0;
        for (int i = 0; i < ITEMS.length; i++) {
            total += Uplevel35Support.countItem(me.arrItemBag, ITEMS[i]);
        }
        return total;
    }

    /** /item-nlsk.txt: id cách nhau bởi ';' hoặc khoảng trắng. Thiếu / lỗi -> rỗng (vẫn nhặt vật phẩm sự kiện). */
    static int[] loadItems() {
        java.util.Vector out = new java.util.Vector();
        try {
            java.io.InputStream in = NlskFarm.class.getResourceAsStream("/item-nlsk.txt");
            if (in != null) {
                StringBuffer sb = new StringBuffer();
                for (int c; (c = in.read()) >= 0;) {
                    sb.append((char) c);
                }
                in.close();
                String[] parts = sb.toString().split("[;,\\s]+");
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].length() > 0) {
                        out.addElement(Integer.valueOf(parts[i].trim()));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("UPLEVEL49 NLSK lỗi đọc item-nlsk.txt: " + e);
        }
        int[] ids = new int[out.size()];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = ((Integer) out.elementAt(i)).intValue();
        }
        return ids;
    }

    /**
     * Đi map farm (đường thường, As35.goMap). Ghé Làng Tone trước khi cần: đổi "Không nhận kinh nghiệm" (Tajima)
     * hoặc dọn rương lần đầu mỗi tiến trình (Kamakura, menu "Mở rương" theo chữ menu server cmd 63).
     */
    private static void enter(As35 bot) {
        Char me = Char.getMyChar();
        boolean box = NlskClean.boxPending();
        if (noExpWrong(me) || box) {
            if (TileMap.mapID != TONE_MAP) {
                logEvery("route", 10000L, "đi Làng Tone từ map " + TileMap.mapID
                        + (box ? " (dọn rương)" : " (Không nhận kinh nghiệm)"));
                bot.goMap(TONE_MAP);
                return;
            }
            if (!ensureNoExp(me)) {
                return;
            }
            if (box) {
                if (Uplevel35Support.walkToNpc(KAMAKURA_NPC) == null || System.currentTimeMillis() - menuAt < 5000L) {
                    return;
                }
                menuAt = System.currentTimeMillis();
                int index = menuIndex(openKamakura() ? menu : null, "mở rương");
                if (index >= 0) {
                    NlskClean.cleanBox(me, index);
                } else {
                    NlskClean.skipBox();
                    log("Kamakura không có mục Mở rương, menu=" + join(menu) + " -> bỏ dọn rương lần này");
                }
                return;
            }
        }
        logEvery("route", 10000L, "đi map " + MAP + " từ map " + TileMap.mapID);
        bot.goMap(MAP);
        if (TileMap.mapID == MAP) {
            log("vào map " + MAP + " khu " + TileMap.zoneID);
        }
    }

    /** Đúng trạng thái "Không nhận kinh nghiệm" cho level hiện tại? (null = chưa biết = cần bấm để đọc). */
    static boolean noExpWrong(Char me) {
        return NO_EXP_LEVEL > 0 && noExpMismatch(me) && System.currentTimeMillis() >= noExpRetryAt;
    }

    /** status.properties vdmqNoExp: "on" = đang bật Không nhận kinh nghiệm, "off" = đang nhận exp, "" = chưa biết. */
    static String noExpStatus() {
        Boolean v = noExp;
        return v == null ? "" : v.booleanValue() ? "on" : "off";
    }

    private static boolean noExpMismatch(Char me) {
        return noExp == null || noExp.booleanValue() != me.clevel >= NO_EXP_LEVEL;
    }

    /**
     * Ở Làng Tone: bấm Tajima menu 6 (nút đảo, server chỉ báo trạng thái sau khi bấm) tới khi khớp level, tối đa
     * 2 lần. true = xong / bỏ qua (lỗi thì 10 phút sau thử lại, vẫn đi đánh); false = đang đi tới Tajima.
     */
    private static boolean ensureNoExp(Char me) {
        if (!noExpWrong(me)) {
            return true;
        }
        boolean want = me.clevel >= NO_EXP_LEVEL;
        if (Uplevel35Support.walkToNpc(TAJIMA_NPC) == null) {
            if (GameScr.fieldAI(TAJIMA_NPC) != null) {
                return false;
            }
            log("không thấy Tajima ở map " + TileMap.mapID + ", bỏ qua Không nhận kinh nghiệm 10 phút");
            noExpRetryAt = System.currentTimeMillis() + RETRY_MS;
            return true;
        }
        for (int i = 0; i < 2 && noExpMismatch(me); i++) {
            int seq = noExpSeq;
            GameScr.fieldAB(TAJIMA_NPC, NO_EXP_MENU, 0);
            long deadline = System.currentTimeMillis() + 8000L;
            while (noExpSeq == seq && System.currentTimeMillis() < deadline) {
                Auto.fieldAA(100L);
            }
            if (noExpSeq == seq) {
                break;
            }
            Auto.fieldAA(600L);
        }
        if (GameCanvas.menu != null) {
            GameCanvas.menu.showMenu = false;
        }
        if (noExpMismatch(me)) {
            noExpRetryAt = System.currentTimeMillis() + RETRY_MS;
            log("NOEXP lỗi: level=" + me.clevel + " muốn " + (want ? "bật" : "tắt") + ", server báo "
                    + (noExp == null ? "không trả lời" : noExp.booleanValue() ? "đang bật" : "đang tắt")
                    + " -> thử lại sau 10 phút, vẫn đi đánh");
        } else {
            log("NOEXP level=" + me.clevel + " -> Không nhận kinh nghiệm " + (want ? "BẬT" : "TẮT"));
        }
        return true;
    }

    /** Mở menu Kamakura, chờ menu server (cmd 63) tối đa 4s. */
    private static boolean openKamakura() {
        int seq = menuSeq;
        Service.gI().openMenu(KAMAKURA_NPC);
        long deadline = System.currentTimeMillis() + 4000L;
        while (menuSeq == seq && System.currentTimeMillis() < deadline) {
            Auto.fieldAA(100L);
        }
        return menuSeq != seq;
    }

    /** Controller cmd 63 (transform): menu động server vừa gửi (mảng Command). Luồng mạng -> chỉ ghi volatile. */
    static void onServerMenu(MyVector items) {
        String[] out = new String[items == null ? 0 : items.size()];
        for (int i = 0; i < out.length; i++) {
            Command c = (Command) items.elementAt(i);
            out[i] = c == null || c.caption == null ? "" : c.caption;
        }
        menu = out;
        menuSeq++;
    }

    /** Uplevel35to49.onServerText (transform): chữ server (-24 info, -25 alert, -26 dialog, npc) -> log. */
    static void onServerText(String kind, String text) {
        logEvery("srv-" + text, 30000L, "SERVER " + kind + ": " + text);
        String low = text.toLowerCase();
        if (low.indexOf("không nhận kinh nghiệm") >= 0 && (low.indexOf("đã bật") >= 0 || low.indexOf("đã tắt") >= 0)) {
            noExp = Boolean.valueOf(low.indexOf("đã bật") >= 0);
            noExpSeq++;
        }
        if (text.indexOf("hiệu lực nhãn phù") >= 0) {
            PHU.retryAt = System.currentTimeMillis() + RETRY_MS; // phù cũ còn hạn: khỏi thử dùng thêm
        }
    }

    static int menuIndex(String[] entries, String fragment) {
        for (int i = 0; entries != null && i < entries.length; i++) {
            if (entries[i] != null && entries[i].toLowerCase().indexOf(fragment) >= 0) {
                return i;
            }
        }
        return -1;
    }

    static String[] menuText0() {
        return menu;
    }

    static String menuText() {
        return join(menu);
    }

    private static String join(String[] a) {
        StringBuffer sb = new StringBuffer("[");
        for (int i = 0; a != null && i < a.length; i++) {
            sb.append(i).append(':').append(a[i]).append(i + 1 < (a == null ? 0 : a.length) ? " | " : "");
        }
        return sb.append(']').toString();
    }

    // ------------------------------------------------------------ lọc quái / nhặt

    /** Auto.fieldAA(Mob, int) (transform): ở map farm bỏ quái ngoài [MIN_MOB_LEVEL, MAX_MOB_LEVEL]. */
    static boolean skipMob(Mob mob) {
        return TileMap.mapID == MAP && Code.fieldAB instanceof As35
                && (mob.level < MIN_MOB_LEVEL || mob.level > MAX_MOB_LEVEL);
    }

    /** Code.fieldAA(ItemTemplate) (transform): true = nhặt dù cài đặt nhặt của game tắt. */
    static boolean wantPick(ItemTemplate t) {
        if (t == null || TileMap.mapID != MAP || !(Code.fieldAB instanceof As35)) {
            return false;
        }
        for (int i = 0; i < ITEMS.length; i++) {
            if (t.id == ITEMS[i]) {
                return true;
            }
        }
        if ((t.type == 16 || t.type == 17) && t.level / 10 == 5) {
            return true; // bình HP / MP lv50
        }
        return t.type == 27 && t.description != null && t.description.toLowerCase().startsWith("vật phẩm sự kiện");
    }

    /** "455:3,456:0,..." số lượng trong túi, ghi vào status.properties (vdmqItems). */
    static String itemCounts(Char me) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < ITEMS.length; i++) {
            sb.append(i == 0 ? "" : ",").append(ITEMS[i]).append(':')
                    .append(Uplevel35Support.countItem(me.arrItemBag, ITEMS[i]));
        }
        return sb.toString();
    }

    private static boolean startWritten;

    /**
     * Mốc số lượng vật phẩm lúc khởi chạy cho uplevel_monitor (cột "+ từ lúc chạy"): ghi home/nlsk-start.properties
     * nếu chưa có. start-workers.sh xóa file khi chạy mới; daily-loop / chạy lại JVM giữ nguyên mốc.
     */
    private static void writeStartCounts(Char me) {
        if (startWritten || me.arrItemBag == null) {
            return;
        }
        startWritten = true;
        java.io.File file = new java.io.File(System.getProperty("user.home"), "nlsk-start.properties");
        if (file.exists()) {
            return;
        }
        try {
            java.io.FileOutputStream out = new java.io.FileOutputStream(file);
            out.write(("name=" + me.cName + "\nat=" + System.currentTimeMillis() + "\nitems=" + itemCounts(me) + "\n")
                    .getBytes("UTF-8"));
            out.close();
            log("mốc vật phẩm lúc khởi chạy: " + itemCounts(me));
        } catch (Exception e) {
            log("không ghi được " + file + ": " + e);
        }
    }

    // ------------------------------------------------------------ mặt nạ / phù

    static int maskId(Char me) {
        ItemTemplate male = ItemTemplates.gameAA((short) MASK_MALE);
        if (male != null) {
            return male.gender == me.cgender ? MASK_MALE : MASK_FEMALE;
        }
        return me.cgender == 1 ? MASK_MALE : MASK_FEMALE;
    }

    /** Hỏi lại hạn mặt nạ đang đeo mỗi chừng này (server có thể chưa gỡ mặt nạ đã hết hạn khỏi người). */
    static final long MASK_CHECK_MS = Long.getLong("nso.nlsk.maskCheckMs", 30L * 60L * 1000L).longValue();
    private static long maskCheckAt;
    private static long maskLeftMs = -1L;
    private static Item maskChecked;

    /**
     * Đang đeo mặt nạ còn hạn. Không đếm 3 ngày trong bot (ngắt/chạy lại không mất gì): đồ trên người do server gửi
     * lúc vào game, còn hạn thì hỏi server (cmd 42, Item.expires = thời điểm hết hạn, epoch ms) lúc mới thấy và mỗi
     * MASK_CHECK_MS.
     */
    static boolean maskActive(Char me) {
        Item mask = Uplevel35Support.findItem(me.arrItemBody, maskId(me));
        if (mask == null) {
            maskChecked = null;
            return false;
        }
        long now = System.currentTimeMillis();
        if (mask != maskChecked || now - maskCheckAt > MASK_CHECK_MS) {
            maskChecked = mask;
            maskCheckAt = now;
            mask.expires = Long.MIN_VALUE;
            Service.gI().requestItemInfo(mask.typeUI, mask.indexUI);
            long deadline = now + 3000L;
            while (mask.expires == Long.MIN_VALUE && System.currentTimeMillis() < deadline) {
                Auto.fieldAA(100L);
            }
            // Đo live 2026-12-07: expires = epoch ms lúc hết hạn (mua lúc 11:4x -> 2026-12-10 11:4x); <= 0 = vĩnh viễn.
            maskLeftMs = mask.expires == Long.MIN_VALUE || mask.expires <= 0L ? -1L : Math.max(0L, mask.expires - now);
            log("MASK đang đeo id=" + mask.template.id + " ô=" + mask.indexUI + " typeUI=" + mask.typeUI
                    + " expires=" + mask.expires + (maskLeftMs >= 0 ? " (còn " + maskLeftMs / 3600000L + "h"
                    + maskLeftMs / 60000L % 60L + "m)" : " (không hỏi được / vĩnh viễn)"));
        }
        // expires <= 0 (trừ -1 = không biết/vĩnh viễn) hoặc đã trôi hết thời gian còn lại -> coi như hết hạn, mua mới.
        if (maskLeftMs == -1L) {
            return true;
        }
        return maskLeftMs - (now - maskCheckAt) > 0L;
    }

    private static boolean phuActive(Char me) {
        for (int i = 0; me.vEff != null && i < me.vEff.size(); i++) {
            Effect e = (Effect) me.vEff.elementAt(i);
            if (e != null && e.template != null && e.template.id == PHU_EFFECT && Uplevel35Support.active(e)) {
                return true;
            }
        }
        return false;
    }

    /** Một món cần "luôn có" như thức ăn: đang có hiệu lực -> xong; túi có -> dùng; không -> mua ở Goosho. */
    static final class Buy {
        final String tag;
        final int shopType;
        final int price;
        long retryAt;
        private long sentAt;
        private int qtyBefore;
        private int attempts;

        Buy(String tag, int shopType, int price) {
            this.tag = tag;
            this.shopType = shopType;
            this.price = price;
        }

        /** true = sẵn sàng (hoặc tạm bỏ qua), false = đang bận (đi map / chờ server). */
        boolean ensure(As35 bot, Char me, int itemId, boolean active) {
            long now = System.currentTimeMillis();
            if (this.sentAt > 0L) {
                if (active || Uplevel35Support.countItem(me.arrItemBag, itemId) < this.qtyBefore) {
                    this.sentAt = 0L;
                    this.attempts = 0;
                    log(this.tag + " đã dùng id=" + itemId + " lượng=" + me.luong + " eff="
                            + Uplevel35Support.effectsLog(me));
                    return true;
                }
                if (now - this.sentAt < 8000L) {
                    return false;
                }
                this.sentAt = 0L;
                if (++this.attempts >= 3) {
                    this.attempts = 0;
                    this.retryAt = now + RETRY_MS;
                    log(this.tag + " dùng id=" + itemId + " không phản hồi 3 lần, thử lại sau 10 phút");
                    return true;
                }
            }
            if (active || now < this.retryAt) {
                return true;
            }
            Item item = Uplevel35Support.findItem(me.arrItemBag, itemId);
            if (item == null) {
                item = this.buy(bot, me, itemId);
                if (item == null) {
                    return this.retryAt > now;
                }
            }
            this.qtyBefore = Uplevel35Support.countItem(me.arrItemBag, itemId);
            this.sentAt = now;
            log(this.tag + " dùng id=" + itemId + " bagIndex=" + item.indexUI);
            Service.gI().useItem(item.indexUI);
            return false;
        }

        /** null + retryAt > now = bỏ qua (thiếu lượng / shop không bán); null còn lại = đang đi Goosho. */
        private Item buy(As35 bot, Char me, int itemId) {
            long now = System.currentTimeMillis();
            if (me.luong < this.price) {
                log(this.tag + " hết lượng (" + me.luong + " < " + this.price + "), bỏ qua mua, 10 phút sau xem lại");
                this.retryAt = now + RETRY_MS;
                return null;
            }
            if (TileMap.mapID != TONE_MAP) {
                logEvery("buy-route-" + this.tag, 10000L, this.tag + " đi Làng Tone mua id=" + itemId);
                bot.goMap(TONE_MAP);
                return null;
            }
            if (Uplevel35Support.walkToNpc(GOOSHO_NPC) == null) {
                return null;
            }
            Item[] shop = this.loadShop();
            Item offer = Uplevel35Support.findItem(shop, itemId);
            if (offer == null) {
                log(this.tag + " shop " + this.shopType + " của npc " + GOOSHO_NPC + " không có id=" + itemId
                        + " (" + (shop == null ? "không tải được" : shop.length + " món") + "), thử lại sau 10 phút");
                this.retryAt = now + RETRY_MS;
                return null;
            }
            int cost = offer.buyGold > 0 ? offer.buyGold : this.price;
            if (me.luong < cost) {
                log(this.tag + " hết lượng (" + me.luong + " < " + cost + "), bỏ qua mua, 10 phút sau xem lại");
                this.retryAt = now + RETRY_MS;
                return null;
            }
            log(this.tag + " mua id=" + itemId + " shop=" + this.shopType + " index=" + offer.indexUI + " giá=" + cost
                    + " lượng=" + me.luong);
            Service.gI().buyItem(offer.typeUI, offer.indexUI, 1);
            Item item = Uplevel35Support.waitBagItem(itemId, 5000L);
            if (item == null) {
                log(this.tag + " mua xong chưa thấy trong túi id=" + itemId + ", thử lại sau 1 phút");
                this.retryAt = now + 60000L;
            }
            return item;
        }

        private Item[] loadShop() {
            if (this.shopType == 32) {
                GameScr.arrItemFashion = null;
            } else {
                GameScr.arrItemStore = null;
            }
            GameScr.fieldAB(GOOSHO_NPC, 0, 0);
            Service.gI().requestItem(this.shopType);
            long deadline = System.currentTimeMillis() + 5000L;
            while ((this.shopType == 32 ? GameScr.arrItemFashion : GameScr.arrItemStore) == null
                    && System.currentTimeMillis() < deadline) {
                Auto.fieldAA(100L);
            }
            return this.shopType == 32 ? GameScr.arrItemFashion : GameScr.arrItemStore;
        }
    }
}
