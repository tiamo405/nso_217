/**
 * Nhặt đá cấp 5/6 + đồ 5x hợp level, xem giá rồi bán (đồ rác 5 yên) hoặc mặc.
 *
 * Bảng đồ 5x (vjitem.rs; type = ô arrItemBody): lv50 vũ khí theo phái, lv51 giày, 52 bùa, 53 quần, 54 ngọc bội,
 * 55 găng, 56 nhẫn, 57 áo, 58 dây chuyền, 59 nón. "Cần nhặt" tính lại mỗi tick từ đồ đang mặc (không lưu state):
 * level <= clevel, đúng giới tính (2 = cả hai), vũ khí đúng phái, ô đang trống hoặc đang mặc món level thấp hơn.
 *
 * Đồ dưới đất chỉ có template, không có giá: món vào túi -> requestItemInfo (cmd 42, Controller ghi
 * saleCoinLock) -> giá 5 (thiếu chỉ số) thì saleItem1 bán ngay tại chỗ, giá khác thì useItem mặc (món cũ về túi).
 * CHỈ bán món thuộc bảng 5x chưa khóa; đồ 1x cũ (cũng 5 yên) không bao giờ đụng tới. Không bật "Lọc đồ"
 * (CodePhu.fieldAH): Code.fieldAD coi đồ < lv50 là rác.
 */
final class Uplevel6xGear {
    static final int[] STONES = {4, 5};
    /** classId -> vũ khí lv50 (gender 2): 1 kiếm, 2 tiêu, 3 dao, 4 cung, 5 đao, 6 quạt. */
    static final int[] WEAPON_BY_CLASS = {-1, 98, 118, 103, 113, 108, 123};
    /** lv51..59: nam/nữ theo cặp, món một id là dùng chung. */
    static final int[] ARMOR = {132, 133, 178, 142, 143, 183, 152, 153, 188, 162, 163, 193, 172, 173};
    static final int JUNK_PRICE = 5;
    private static final long INFO_TIMEOUT_MS = 3000L;
    private static final int MAX_INFO_TRIES = 3;
    private static final int MAX_EQUIP_TRIES = 3;

    private int pendingIndex = -1;
    private int pendingId = -1;
    private long infoSentAt;
    private int infoTries;
    private long busyUntil;
    private int equipType = -1;
    private int equipId = -1;
    private String equipOld = "";
    /** (ô túi * 10000 + id) -> số lần đã thử mặc / hỏi giá thất bại; quá giới hạn thì bỏ món đó. */
    private final java.util.Hashtable fails = new java.util.Hashtable();

    // ------------------------------------------------------------------ pure

    static boolean isTableItem(int id) {
        return Uplevel49Kit.contains(ARMOR, id) || (id > 0 && Uplevel49Kit.contains(WEAPON_BY_CLASS, id));
    }

    static boolean wantStone(int id) {
        return Uplevel49Kit.contains(STONES, id);
    }

    /** Có nhặt / mặc món này không. equippedLevel = level món đang mặc ở ô type, -1 nếu trống. */
    static boolean wantGear(int id, int type, int gender, int level, int clevel, int cgender, int classId,
            int equippedLevel) {
        if (!isTableItem(id) || type < 0 || type > 9 || level > clevel) {
            return false;
        }
        if (gender != 2 && gender != cgender) {
            return false;
        }
        if (type == 1 && (classId < 1 || classId >= WEAPON_BY_CLASS.length || WEAPON_BY_CLASS[classId] != id)) {
            return false;
        }
        return equippedLevel < level;
    }

    /** Bán ngay: chỉ đồ bảng 5x, chưa khóa, giá 5 yên. Đồ 1x (dù cũng 5 yên) không bao giờ bán. */
    static boolean isJunk(int id, boolean isLock, int saleCoinLock) {
        return isTableItem(id) && !isLock && saleCoinLock == JUNK_PRICE;
    }

    // --------------------------------------------------------------- trạng thái

    static boolean wantGear(Char me, ItemTemplate t) {
        if (t == null || me.arrItemBody == null || t.type < 0 || t.type >= me.arrItemBody.length) {
            return false;
        }
        Item cur = me.arrItemBody[t.type];
        int equipped = cur == null || cur.template == null ? -1 : cur.template.level;
        return wantGear(t.id, t.type, t.gender, t.level, me.clevel, me.cgender,
                me.nClass == null ? -1 : me.nClass.classId, equipped);
    }

    /** id cần nhặt lúc này: đá 4, 5 + đồ 5x đang thiếu / tốt hơn đồ đang mặc. */
    static int[] wantedIds(Char me) {
        int[] all = new int[STONES.length + ARMOR.length + 1];
        int n = 0;
        for (int i = 0; i < STONES.length; i++) {
            all[n++] = STONES[i];
        }
        int weapon = me.nClass != null && me.nClass.classId > 0 && me.nClass.classId < WEAPON_BY_CLASS.length
                ? WEAPON_BY_CLASS[me.nClass.classId] : -1;
        for (int i = -1; i < ARMOR.length; i++) {
            int id = i < 0 ? weapon : ARMOR[i];
            if (id > 0 && wantGear(me, ItemTemplates.gameAA((short) id))) {
                all[n++] = id;
            }
        }
        int[] out = new int[n];
        System.arraycopy(all, 0, out, 0, n);
        return out;
    }

    static String describeBody(Char me) {
        StringBuffer out = new StringBuffer("[");
        for (int i = 0; me.arrItemBody != null && i < me.arrItemBody.length && i < 10; i++) {
            Item item = me.arrItemBody[i];
            out.append(i).append(':').append(item == null || item.template == null ? "-"
                    : item.template.id + "/lv" + item.template.level).append(i < 9 ? " " : "");
        }
        return out.append(']').toString();
    }

    /**
     * Xử lý đồ 5x vừa vào túi. true = đang chờ server (hỏi giá / bán / mặc) -> tick này không đánh, không nhặt.
     */
    boolean tickBag(Char me) {
        long now = System.currentTimeMillis();
        if (now < this.busyUntil) {
            return true;
        }
        if (this.equipId >= 0) {
            Item body = me.arrItemBody == null ? null : me.arrItemBody[this.equipType];
            boolean ok = body != null && body.template != null && body.template.id == this.equipId;
            Uplevel35to49.log("EQUIP " + (ok ? "xong" : "CHƯA thấy trên người") + " slot=" + this.equipType
                    + " id=" + this.equipId + " " + Uplevel49Kit.itemName(this.equipId) + " (cũ: " + this.equipOld
                    + ") túi: " + describeTableBag(me));
            this.equipId = -1;
        }
        Item[] bag = me.arrItemBag;
        if (this.pendingIndex >= 0) {
            Item item = bag == null || this.pendingIndex >= bag.length ? null : bag[this.pendingIndex];
            if (item == null || item.template == null || item.template.id != this.pendingId) {
                this.pendingIndex = -1;
                return false;
            }
            if (item.saleCoinLock < 0) {
                if (now - this.infoSentAt < INFO_TIMEOUT_MS) {
                    return true;
                }
                if (++this.infoTries > MAX_INFO_TRIES) {
                    Uplevel35to49.log("LOOT id=" + item.template.id + " ô=" + item.indexUI
                            + ": server không trả giá sau " + MAX_INFO_TRIES + " lần, bỏ qua");
                    this.fail(item, MAX_EQUIP_TRIES);
                    this.pendingIndex = -1;
                    return false;
                }
                this.requestInfo(item, now);
                return true;
            }
            this.pendingIndex = -1;
            this.decide(me, item, now);
            return true;
        }
        for (int i = 0; bag != null && i < bag.length; i++) {
            Item item = bag[i];
            if (item != null && item.template != null && !item.isLock && isTableItem(item.template.id)
                    && !this.gaveUp(item) && wantGear(me, item.template)) {
                this.pendingIndex = i;
                this.pendingId = item.template.id;
                this.infoTries = 0;
                this.requestInfo(item, now);
                return true;
            }
        }
        return false;
    }

    private void requestInfo(Item item, long now) {
        item.saleCoinLock = -1; // Controller cmd 42 ghi giá thật (>= 0) khi server trả lời.
        this.infoSentAt = now;
        Service.gI().requestItemInfo(3, item.indexUI);
    }

    private void decide(Char me, Item item, long now) {
        int id = item.template.id;
        if (isJunk(id, item.isLock, item.saleCoinLock)) {
            Uplevel35to49.log("LOOT id=" + id + " " + item.template.name + " giá=" + item.saleCoinLock
                    + " -> bán (ô " + item.indexUI + ", yên=" + me.yen + ")");
            Service.gI().saleItem1(item.indexUI, 1);
            this.busyUntil = now + 1500L;
            return;
        }
        int type = item.template.type;
        Item cur = me.arrItemBody[type];
        this.equipType = type;
        this.equipId = id;
        this.equipOld = cur == null || cur.template == null ? "trống"
                : cur.template.id + " " + cur.template.name + " lv" + cur.template.level;
        Uplevel35to49.log("LOOT id=" + id + " " + item.template.name + " giá=" + item.saleCoinLock + " -> mặc");
        Uplevel35to49.log("EQUIP slot=" + type + " id=" + id + " lv" + item.template.level
                + " (cũ: " + this.equipOld + ")");
        // Thử mặc tối đa MAX_EQUIP_TRIES lần cho cùng ô túi + id (server từ chối thì không lặp mãi).
        this.fail(item, 1);
        Service.gI().useItem(item.indexUI);
        this.busyUntil = now + 1500L;
    }

    private Integer key(Item item) {
        return new Integer(item.indexUI * 10000 + item.template.id);
    }

    private void fail(Item item, int add) {
        Integer old = (Integer) this.fails.get(this.key(item));
        this.fails.put(this.key(item), new Integer((old == null ? 0 : old.intValue()) + add));
    }

    private boolean gaveUp(Item item) {
        Integer n = (Integer) this.fails.get(this.key(item));
        return n != null && n.intValue() >= MAX_EQUIP_TRIES;
    }

    private static String describeTableBag(Char me) {
        StringBuffer out = new StringBuffer("[");
        Item[] bag = me.arrItemBag;
        for (int i = 0; bag != null && i < bag.length; i++) {
            Item item = bag[i];
            if (item != null && item.template != null && isTableItem(item.template.id)) {
                out.append(item.template.id).append(item.isLock ? "(khóa)" : "").append('@').append(i).append(' ');
            }
        }
        return out.append(']').toString();
    }
}
