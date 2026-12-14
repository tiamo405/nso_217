import java.util.Hashtable;

/**
 * ctaskId 24 — Matsurugi (npc 23, làng Oshin map 48), "Truy tìm bảo vật", mốc level 35.
 * Bảng server: tasks[24] = [23@48, lv(-2), -2/-2, 23@48] -> bước tìm bảo vật KHÔNG gắn map cố định.
 *
 *  bước 0: đạt level 35 -> đánh quái map 52 (Rừng Kappa)
 *  bước 1: Matsurugi đưa 1 tấm Địa đồ (item 233/234/235, type 24, mô tả "Khi sử dụng sẽ cho biết tọa độ
 *          cần đến"). Tới đúng map + tọa độ của tấm đó, dùng Địa đồ -> nhận vật phẩm kết quả.
 *  bước cuối: As35 tự về Matsurugi trả nhiệm vụ.
 *
 * Tọa độ theo bảng tham chiếu của yêu cầu (CHƯA XÁC MINH trong game):
 *   233 -> map 52 (1767,432)   234 -> map 66 (899,360)   235 -> map 34 (253,288)
 * Xác minh lúc chạy: dùng thử Địa đồ 1 lần ở chỗ đang đứng để server trả lời tọa độ (log "HINT"); lời đó
 * có số khác bảng thì log CẢNH BÁO. Dùng ở tọa độ bảng MAX_USES lần không có kết quả -> chuyển sang tọa độ
 * server gợi ý (nếu đọc được); vẫn không được -> đăng xuất, vào lại thử tiếp (game cần dùng nhiều lần).
 * Địa đồ 232 (nhiệm vụ 23) là vật phẩm khác, không dùng ở đây.
 */
final class TaskMatsurugiTreasure35 extends Uplevel49Task implements Uplevel35to49.ServerTextListener {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.matsurugi35b", 24).intValue();
    static final int LEVEL_REQUIRED = 35;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(24, 52);
    static final int NPC_MAP = 48;
    static final int NPC_MATSURUGI = 23;
    static final int[] MAP_ITEMS = new int[] {233, 234, 235};
    /** {item, map, x, y} */
    static final int[][] SPOTS = new int[][] {
        {233, 52, 1767, 432},
        {234, 66, 899, 360},
        {235, 34, 253, 288},
    };
    static final int MAX_USES = Integer.getInteger("nso.uplevel49.m35b.maxUses", 4).intValue();
    static final long USE_GAP_MS = 10000L;
    static final long RESULT_WAIT_MS = 8000L;
    static final long FIGHT_AFTER_USE_MS = 90000L;

    /** Số lần đăng nhập lại vì Địa đồ chưa ra (chỉ để log, không giới hạn). */
    private static int reloginCount;
    private boolean boxChecked;
    private int npcAsks;
    private long npcAskAt;
    private int loggedItem = -1;
    private boolean probeDone;
    private long probeAt;
    private long useAt;
    private int uses;
    private int spotMap = -1;
    private int spotX;
    private int spotY;
    private boolean usingHint;
    private Hashtable bagBefore;
    private long fightUntil;
    private volatile String hint;
    private volatile long hintAt;
    private final Uplevel49Kit.Picker picker = new Uplevel49Kit.Picker("M35B");

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Matsurugi35BaoVat";
    }

    void reset() {
        this.boxChecked = false;
        this.npcAsks = 0;
        this.npcAskAt = 0L;
        this.loggedItem = -1;
        this.probeDone = false;
        this.probeAt = 0L;
        this.useAt = 0L;
        this.uses = 0;
        this.spotMap = -1;
        this.usingHint = false;
        this.bagBefore = null;
        this.fightUntil = 0L;
        this.hint = null;
        this.picker.reset();
    }

    public void onServerText(String kind, String text) {
        long now = System.currentTimeMillis();
        if ((this.probeAt > 0L && now - this.probeAt < 10000L) || (this.useAt > 0L && now - this.useAt < 10000L)) {
            this.hint = kind + ": " + text;
            this.hintAt = now;
        }
    }

    void step(As35 bot, Char me, Task task) {
        switch (task.index) {
            case 0:
                bot.levelUp(LEVEL_REQUIRED, LEVEL_MAP, -1);
                return;
            case 1:
                this.findTreasure(bot, me, task);
                return;
            default:
                Uplevel35to49.logEvery("m35b-step", 10000L, "Matsurugi35BaoVat bước " + task.index
                        + " chưa có logic: " + As35.describeTask(me));
        }
    }

    private void findTreasure(As35 bot, Char me, Task task) {
        long now = System.currentTimeMillis();
        // 1. Đang chờ kết quả lần dùng trước.
        if (this.useAt > 0L && now - this.useAt < RESULT_WAIT_MS) {
            return;
        }
        if (this.useAt > 0L && this.bagBefore != null) {
            String diff = bagDiff(this.bagBefore, me);
            Uplevel35to49.log("M35B KẾT QUẢ lần " + this.uses + " tại map " + TileMap.mapID + " (" + me.cx + ","
                    + me.cy + "): túi " + (diff.length() == 0 ? "không đổi" : diff) + " | lời server: "
                    + (this.hint == null ? "-" : this.hint) + " | " + As35.describeTask(me)
                    + " | mobs=" + Uplevel49Kit.describeMobs() + " đất=" + Uplevel49Kit.describeGround());
            this.bagBefore = null;
            this.fightUntil = now + FIGHT_AFTER_USE_MS;
        }
        // 2. Sau khi dùng: có quái / vật phẩm nhiệm vụ xuất hiện quanh chỗ dùng -> đánh / nhặt.
        if (now < this.fightUntil && TileMap.mapID == this.spotMap) {
            int[] loot = questLootOnGround(me, 400);
            if (loot.length > 0 && this.picker.tick(me, loot, 400, false)) {
                return;
            }
            if (Uplevel49Kit.aliveMobs(-1, -1) > 0 && nearMobs(me, 300) > 0) {
                bot.pickAndFight(loot.length > 0 ? loot[0] : -1, -1);
                return;
            }
        }

        Item map = Uplevel49Kit.findBag(me, MAP_ITEMS);
        if (map == null) {
            this.noMapItem(bot, me);
            return;
        }
        int[] spot = spotFor(map.template.id);
        if (this.loggedItem != map.template.id) {
            this.loggedItem = map.template.id;
            Uplevel35to49.log("M35B ĐỊA ĐỒ id=" + map.template.id + " (" + map.template.name + ", type "
                    + map.template.type + ") sl=" + map.quantity + " -> bảng tham chiếu: "
                    + (spot == null ? "KHÔNG CÓ" : "map " + spot[1] + " " + TileMap.mapNames[spot[1]]
                    + " (" + spot[2] + "," + spot[3] + ")") + " | túi " + Uplevel49Kit.describeBag(me));
        }
        if (spot == null) {
            bot.finish("THIẾU DỮ LIỆU nhiệm vụ 24: Địa đồ id " + map.template.id + " không có trong bảng 233/234/235");
            return;
        }

        // 3. Dùng thử 1 lần ở chỗ đang đứng để server cho biết tọa độ (xác minh bảng).
        if (!this.probeDone) {
            if (this.probeAt == 0L) {
                this.probeAt = now;
                this.hint = null;
                Uplevel35to49.log("M35B DÒ dùng Địa đồ id=" + map.template.id + " tại map " + TileMap.mapID + " ("
                        + me.cx + "," + me.cy + ") để server báo tọa độ");
                Service.gI().useItem(map.indexUI);
                return;
            }
            if (now - this.probeAt < 5000L) {
                return;
            }
            this.probeDone = true;
            String h = this.hint;
            Uplevel35to49.log("M35B HINT Địa đồ id=" + map.template.id + ": " + (h == null ? "(server không trả lời)" : h));
            if (h != null) {
                Uplevel49State.put("treasure.hint." + map.template.id, h);
                int[] parsed = parseHint(h, spot[1]);
                if (parsed != null && (parsed[0] != spot[1] || Math.abs(parsed[1] - spot[2]) > 48
                        || Math.abs(parsed[2] - spot[3]) > 48)) {
                    Uplevel35to49.log("M35B CẢNH BÁO gợi ý server (map " + parsed[0] + " " + parsed[1] + ","
                            + parsed[2] + ") khác bảng (map " + spot[1] + " " + spot[2] + "," + spot[3] + ")");
                }
            }
        }

        // 4. Chọn điểm: bảng trước, hết lượt thì gợi ý server.
        if (this.spotMap < 0) {
            this.spotMap = spot[1];
            this.spotX = spot[2];
            this.spotY = spot[3];
        }
        if (this.uses >= MAX_USES) {
            int[] parsed = this.usingHint ? null : parseHint(Uplevel49State.get("treasure.hint." + map.template.id), spot[1]);
            if (parsed == null || (parsed[0] == this.spotMap && Math.abs(parsed[1] - this.spotX) <= 24
                    && Math.abs(parsed[2] - this.spotY) <= 24)) {
                // Game thật cần dùng nhiều lần mới ra, kể cả đứng đúng chỗ -> đăng xuất rồi vào lại thử tiếp.
                ++reloginCount;
                bot.relogin("nhiệm vụ 24: dùng Địa đồ id " + map.template.id + " " + this.uses
                        + " lần tại map " + this.spotMap + " (" + this.spotX + "," + this.spotY + ") chưa ra;"
                        + " đăng nhập lại thử tiếp (lần " + reloginCount + ")");
                return;
            }
            this.usingHint = true;
            this.uses = 0;
            this.spotMap = parsed[0];
            this.spotX = parsed[1];
            this.spotY = parsed[2];
            Uplevel35to49.log("M35B chuyển sang tọa độ server gợi ý: map " + this.spotMap + " (" + this.spotX + ","
                    + this.spotY + ")");
        }
        if (!bot.goMap(this.spotMap)) {
            Uplevel35to49.logEvery("m35b-route", 10000L, "M35B đi map " + TileMap.mapID + " -> " + this.spotMap);
            return;
        }
        if (!bot.standAt(this.spotX, this.spotY, 16)) {
            Uplevel35to49.logEvery("m35b-walk", 5000L, "M35B đi tới (" + this.spotX + "," + this.spotY + ") từ "
                    + me.cx + "," + me.cy);
            return;
        }
        if (now - this.useAt < USE_GAP_MS) {
            return;
        }
        this.useAt = now;
        ++this.uses;
        this.hint = null;
        this.bagBefore = snapshot(me);
        Uplevel35to49.log("M35B DÙNG Địa đồ id=" + map.template.id + " lần " + this.uses + "/" + MAX_USES + " tại map "
                + TileMap.mapID + " (" + me.cx + "," + me.cy + ")" + (this.usingHint ? " [tọa độ server]" : " [bảng]"));
        Service.gI().useItem(map.indexUI);
    }

    /** Không còn Địa đồ trong túi: rương -> xin Matsurugi (tối đa 3 lần) -> dừng nhân vật. */
    private void noMapItem(As35 bot, Char me) {
        if (!this.boxChecked) {
            this.boxChecked = true;
            Item fromBox = null;
            for (int i = 0; i < MAP_ITEMS.length && fromBox == null; i++) {
                fromBox = Uplevel35Support.takeFromBox(MAP_ITEMS[i]);
            }
            Uplevel35to49.log("M35B túi không có Địa đồ 233/234/235 -> rương: "
                    + (fromBox == null ? "không có" : "lấy id " + fromBox.template.id));
            return;
        }
        if (this.npcAsks >= 3) {
            bot.finish("nhiệm vụ 24: không có Địa đồ (233/234/235) trong túi/rương, Matsurugi không đưa lại; túi "
                    + Uplevel49Kit.describeBag(me));
            return;
        }
        if (TileMap.mapID != NPC_MAP) {
            Uplevel35to49.logEvery("m35b-nomap", 10000L, "M35B không có Địa đồ -> về Matsurugi map " + NPC_MAP);
            bot.goMap(NPC_MAP);
            return;
        }
        Npc npc = Uplevel35Support.walkToNpc(NPC_MATSURUGI);
        long now = System.currentTimeMillis();
        if (npc == null || now - this.npcAskAt < 8000L) {
            return;
        }
        this.npcAskAt = now;
        ++this.npcAsks;
        Uplevel35to49.log("M35B xin Địa đồ Matsurugi lần " + this.npcAsks);
        GameScr.fieldAB(NPC_MATSURUGI, 0, 0);
        Service.gI().getTask(NPC_MATSURUGI, 0, -1);
        LockGame.fieldAO();
    }

    // ------------------------------------------------------------------ helper

    static int[] spotFor(int itemId) {
        for (int i = 0; i < SPOTS.length; i++) {
            if (SPOTS[i][0] == itemId) {
                return SPOTS[i];
            }
        }
        return null;
    }

    /**
     * Đọc {map, x, y} từ lời server: tên map (khớp TileMap.mapNames dài nhất) và 2 số đầu >= 10.
     * Không có tên map thì dùng defaultMap. Không đủ 2 số -> null.
     */
    static int[] parseHint(String text, int defaultMap) {
        if (text == null) {
            return null;
        }
        int map = defaultMap;
        int bestLen = 0;
        String lower = text.toLowerCase();
        for (int i = 0; TileMap.mapNames != null && i < TileMap.mapNames.length; i++) {
            String name = TileMap.mapNames[i];
            if (name != null && name.length() > bestLen && lower.indexOf(name.toLowerCase()) >= 0) {
                map = i;
                bestLen = name.length();
            }
        }
        int[] numbers = new int[2];
        int found = 0;
        int value = -1;
        for (int i = 0; i <= text.length() && found < 2; i++) {
            char c = i < text.length() ? text.charAt(i) : ' ';
            if (c >= '0' && c <= '9') {
                value = (value < 0 ? 0 : value * 10) + (c - '0');
            } else if (value >= 0) {
                if (value >= 10) {
                    numbers[found++] = value;
                }
                value = -1;
            }
        }
        return found < 2 ? null : new int[] {map, numbers[0], numbers[1]};
    }

    private static int[] questLootOnGround(Char me, int radius) {
        int n = 0;
        int[] out = new int[8];
        for (int i = 0; i < GameScr.vItemMap.size() && n < out.length; i++) {
            ItemMap item = (ItemMap) GameScr.vItemMap.elementAt(i);
            if (item == null || item.template == null) {
                continue;
            }
            int type = item.template.type;
            if ((type == 23 || type == 24 || type == 25)
                    && Math.abs(item.xEnd - me.cx) + Math.abs(item.yEnd - me.cy) <= radius
                    && !Uplevel49Kit.contains(out, item.template.id)) {
                out[n++] = item.template.id;
            }
        }
        int[] result = new int[n];
        System.arraycopy(out, 0, result, 0, n);
        return result;
    }

    private static int nearMobs(Char me, int radius) {
        int count = 0;
        for (int i = 0; i < GameScr.vMob.size(); i++) {
            Mob mob = (Mob) GameScr.vMob.elementAt(i);
            if (mob != null && mob.hp > 0 && mob.status != 0 && mob.status != 1
                    && Math.abs(mob.x - me.cx) + Math.abs(mob.y - me.cy) <= radius) {
                count++;
            }
        }
        return count;
    }

    private static Hashtable snapshot(Char me) {
        Hashtable out = new Hashtable();
        Item[] bag = me.arrItemBag;
        for (int i = 0; bag != null && i < bag.length; i++) {
            Item item = bag[i];
            if (item != null && item.template != null) {
                Integer key = new Integer(item.template.id);
                Integer old = (Integer) out.get(key);
                out.put(key, new Integer((old == null ? 0 : old.intValue()) + item.quantity));
            }
        }
        return out;
    }

    private static String bagDiff(Hashtable before, Char me) {
        Hashtable after = snapshot(me);
        StringBuffer out = new StringBuffer();
        java.util.Enumeration keys = after.keys();
        while (keys.hasMoreElements()) {
            Integer key = (Integer) keys.nextElement();
            int a = ((Integer) after.get(key)).intValue();
            Integer b = (Integer) before.get(key);
            int d = a - (b == null ? 0 : b.intValue());
            if (d != 0) {
                out.append(d > 0 ? "+" : "").append(d).append(' ').append(key).append(':')
                        .append(Uplevel49Kit.itemName(key.intValue())).append("; ");
            }
        }
        keys = before.keys();
        while (keys.hasMoreElements()) {
            Integer key = (Integer) keys.nextElement();
            if (!after.containsKey(key)) {
                out.append('-').append(before.get(key)).append(' ').append(key).append(':')
                        .append(Uplevel49Kit.itemName(key.intValue())).append("; ");
            }
        }
        return out.toString();
    }
}
