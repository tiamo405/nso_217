import java.util.Hashtable;

/**
 * Helper dùng chung cho nhiệm vụ 24..32. Chỉ gom phần lặp lại; đi map / đánh / nhặt / buff vẫn dùng
 * As35 (goMap, grind, fight, levelUp, standAt, talkToTaskNpc) và Uplevel35Support (findItem, countItem,
 * takeFromBox, walkToNpc, refreshBox).
 */
final class Uplevel49Kit {
    /** Cờ loại quái cho Auto.fieldAB: chỉ tinh anh (levelBoss == 1). */
    static final int MOB_ELITE = 2;

    private Uplevel49Kit() {
    }

    /** Map tăng cấp cho bước 0 của nhiệm vụ: -Dnso.uplevel49.levelmap.<ctaskId>=<map> ghi đè mặc định. */
    static int levelMap(int taskId, int defaultMap) {
        return Integer.getInteger("nso.uplevel49.levelmap." + taskId, defaultMap).intValue();
    }

    static int countBag(Char me, int templateId) {
        return Uplevel35Support.countItem(me.arrItemBag, templateId);
    }

    static Item findBag(Char me, int[] templateIds) {
        for (int i = 0; i < templateIds.length; i++) {
            Item item = Uplevel35Support.findItem(me.arrItemBag, templateIds[i]);
            if (item != null) {
                return item;
            }
        }
        return null;
    }

    static ItemMap findGround(int[] templateIds) {
        Char me = Char.getMyChar();
        ItemMap best = null;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < GameScr.vItemMap.size(); i++) {
            ItemMap item = (ItemMap) GameScr.vItemMap.elementAt(i);
            if (item == null || item.template == null || !contains(templateIds, item.template.id)) {
                continue;
            }
            int dist = Math.abs(item.xEnd - me.cx) + Math.abs(item.yEnd - me.cy);
            if (dist < bestDist) {
                best = item;
                bestDist = dist;
            }
        }
        return best;
    }

    static boolean contains(int[] values, int value) {
        for (int i = 0; values != null && i < values.length; i++) {
            if (values[i] == value) {
                return true;
            }
        }
        return false;
    }

    /** Số nhân vật khác đang đứng trong khu (đông người -> đổi khu). */
    static int otherPlayers() {
        int count = 0;
        Char me = Char.getMyChar();
        for (int i = 0; i < GameScr.vCharInMap.size(); i++) {
            Char other = (Char) GameScr.vCharInMap.elementAt(i);
            if (other != null && other != me && other.cName != null && !other.cName.equals(me.cName)) {
                count++;
            }
        }
        return count;
    }

    static int aliveMobs(int templateId, int levelBoss) {
        int count = 0;
        for (int i = 0; i < GameScr.vMob.size(); i++) {
            Mob mob = (Mob) GameScr.vMob.elementAt(i);
            if (mob != null && mob.hp > 0 && mob.status != 0 && mob.status != 1
                    && (templateId < 0 || mob.templateId == templateId)
                    && (levelBoss < 0 || mob.levelBoss == levelBoss)) {
                count++;
            }
        }
        return count;
    }

    static String describeBag(Char me) {
        StringBuffer out = new StringBuffer("[");
        Item[] bag = me.arrItemBag;
        for (int i = 0; bag != null && i < bag.length; i++) {
            Item item = bag[i];
            if (item == null || item.template == null) {
                continue;
            }
            out.append(item.template.id).append(':').append(item.template.name).append('/')
                    .append(item.template.type).append('x').append(item.quantity).append(' ');
        }
        return out.append(']').toString();
    }

    static String describeGround() {
        StringBuffer out = new StringBuffer("[");
        int shown = 0;
        for (int i = 0; i < GameScr.vItemMap.size() && shown < 12; i++) {
            ItemMap item = (ItemMap) GameScr.vItemMap.elementAt(i);
            if (item != null && item.template != null && item.template.type != 19) {
                out.append(item.template.id).append(':').append(item.template.name).append('/')
                        .append(item.template.type).append('@').append(item.xEnd).append(',').append(item.yEnd)
                        .append(item.fieldAK ? "(x)" : "").append(' ');
                shown++;
            }
        }
        return out.append(']').toString();
    }

    /** Quái còn sống trong khu, gộp theo template (tối đa 8 nhóm): "#41 Dơi lửa x6 (TA 1, TL 0)". */
    static String describeMobs() {
        Hashtable counts = new Hashtable();
        StringBuffer order = new StringBuffer();
        for (int i = 0; i < GameScr.vMob.size(); i++) {
            Mob mob = (Mob) GameScr.vMob.elementAt(i);
            if (mob == null || mob.hp <= 0) {
                continue;
            }
            Integer key = new Integer(mob.templateId);
            int[] c = (int[]) counts.get(key);
            if (c == null) {
                c = new int[4];
                counts.put(key, c);
                order.append(mob.templateId).append(',');
            }
            c[0]++;
            if (mob.levelBoss == 1) {
                c[1]++;
            } else if (mob.levelBoss == 2) {
                c[2]++;
            } else if (mob.levelBoss == 3 || mob.isBoss) {
                c[3]++;
            }
        }
        StringBuffer out = new StringBuffer("[");
        String[] ids = order.toString().split(",");
        for (int i = 0; i < ids.length && i < 8; i++) {
            if (ids[i].length() == 0) {
                continue;
            }
            int id = Integer.parseInt(ids[i]);
            int[] c = (int[]) counts.get(new Integer(id));
            out.append('#').append(id).append(' ').append(Uplevel49Session.mobName(id)).append(" x").append(c[0]);
            if (c[1] + c[2] + c[3] > 0) {
                out.append("(TA ").append(c[1]).append(", TL ").append(c[2]).append(", boss ").append(c[3]).append(')');
            }
            out.append(' ');
        }
        return out.append(']').toString();
    }

    static String itemName(int templateId) {
        ItemTemplate t = ItemTemplates.gameAA((short) templateId);
        return t == null ? "?" : t.name;
    }

    /** Ngày theo GMT+7 dạng yyyyMMdd (lượt NVHN / Tà Thú reset theo ngày). */
    static String today() {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyyMMdd");
        f.setTimeZone(java.util.TimeZone.getTimeZone("GMT+7"));
        return f.format(new java.util.Date());
    }

    // ---------------------------------------------------------------- nhặt đồ xa

    /**
     * Auto.fieldAC chỉ nhặt trong bán kính Code.fieldAM và đánh dấu fieldAK sau 4 lần gửi, nên vật phẩm
     * nhiệm vụ rơi xa / nhặt hụt bị bỏ mãi (đã gặp ở nhiệm vụ 20, 23). Picker tự đi tới rồi gửi pickItem
     * mỗi 1,5 giây, tối đa MAX_TRIES lần cho mỗi itemMapID (cùng cách TaskMatsurugi35.pickLoot).
     */
    static final class Picker {
        private static final int MAX_TRIES = 6;
        private final String tag;
        /** Đi tới một món quá số lần này mà vẫn không đứng cạnh (server kéo về / không có đường) -> bỏ món đó. */
        private static final int MAX_WALKS = 12;
        private final Hashtable tries = new Hashtable();
        private final Hashtable walks = new Hashtable();
        private long pickAt;
        private long lastPickSentAt;
        private int lastPickedId = -1;

        Picker(String tag) {
            this.tag = tag;
        }

        void reset() {
            this.tries.clear();
            this.walks.clear();
            this.pickAt = 0L;
        }

        /** Món id này trên đất còn món nào Picker chưa bỏ cuộc không (để task quyết định đổi khu). */
        boolean hasPickable(int[] templateIds) {
            for (int i = 0; i < GameScr.vItemMap.size(); i++) {
                ItemMap item = (ItemMap) GameScr.vItemMap.elementAt(i);
                if (item != null && item.template != null && contains(templateIds, item.template.id)
                        && !this.givenUp(item)) {
                    return true;
                }
            }
            return false;
        }

        private boolean givenUp(ItemMap item) {
            Integer n = (Integer) this.tries.get(new Integer(item.itemMapID));
            return n != null && n.intValue() > MAX_TRIES;
        }

        private void giveUp(ItemMap item, String why) {
            this.tries.put(new Integer(item.itemMapID), new Integer(MAX_TRIES + 1));
            Uplevel35to49.log(this.tag + " PICK bỏ " + item.template.name + " id=" + item.template.id + " @" + item.xEnd
                    + "," + item.yEnd + ": " + why + " | lời server gần nhất: " + Uplevel49Session.lastText);
        }

        /**
         * true khi đang xử lý một vật phẩm (đi tới/nhặt) -> tick này không đánh.
         * onlyMissed: với id chính (templateIds[0], Auto.fieldAC đang nhặt) chỉ nhặt món Auto bỏ qua (đã
         * đánh dấu fieldAK hoặc ngoài bán kính Code.fieldAM); các id còn lại luôn tự đi nhặt.
         */
        boolean tick(Char me, int[] templateIds, int maxDistance, boolean onlyMissed) {
            ItemMap item = this.next(me, templateIds, maxDistance, onlyMissed);
            if (item == null) {
                return false;
            }
            int dx = Math.abs(me.cx - item.xEnd);
            int dy = Math.abs(me.cy - item.yEnd);
            Integer key = new Integer(item.itemMapID);
            if (dx > 24 || dy > 24) {
                Integer w = (Integer) this.walks.get(key);
                int walk = w == null ? 1 : w.intValue() + 1;
                this.walks.put(key, new Integer(walk));
                if (walk > MAX_WALKS) {
                    this.giveUp(item, "đi " + MAX_WALKS + " lần không tới (đang ở " + me.cx + "," + me.cy + ")");
                    return false;
                }
                Uplevel35to49.logEvery(this.tag + "-pick-walk", 5000L, this.tag + " PICK đi tới " + item.template.name
                        + " id=" + item.template.id + " @" + item.xEnd + "," + item.yEnd + " từ " + me.cx + "," + me.cy
                        + " lần " + walk);
                Char.fieldAC(item.xEnd, item.yEnd);
                return true;
            }
            long now = System.currentTimeMillis();
            if (now - this.pickAt < 1500L) {
                return true;
            }
            this.pickAt = now;
            String reply = Uplevel49Session.lastTextAt > this.lastPickSentAt ? Uplevel49Session.lastText : "-";
            if (item.itemMapID == this.lastPickedId && reply.indexOf("của người khác") >= 0) {
                // Đồ rơi của người khác (khu đông): server không cho nhặt, đừng phí thêm lượt.
                this.giveUp(item, "server báo vật phẩm của người khác");
                return false;
            }
            Integer n = (Integer) this.tries.get(key);
            int count = n == null ? 1 : n.intValue() + 1;
            if (count > MAX_TRIES) {
                this.giveUp(item, "gửi pickItem " + MAX_TRIES + " lần vẫn còn trên đất");
                return false;
            }
            this.tries.put(key, new Integer(count));
            this.lastPickSentAt = now;
            this.lastPickedId = item.itemMapID;
            Uplevel35to49.log(this.tag + " PICK nhặt " + item.template.name + " id=" + item.template.id + " itemMapID="
                    + item.itemMapID + " @" + item.xEnd + "," + item.yEnd + " lần=" + count + " bagFree=" + Char.fieldBF()
                    + " | lời server sau lần trước: " + reply);
            Service.gI().pickItem(item.itemMapID);
            return true;
        }

        private ItemMap next(Char me, int[] templateIds, int maxDistance, boolean onlyMissed) {
            ItemMap best = null;
            int bestDist = Integer.MAX_VALUE;
            for (int i = 0; i < GameScr.vItemMap.size(); i++) {
                ItemMap item = (ItemMap) GameScr.vItemMap.elementAt(i);
                if (item == null || item.template == null || !contains(templateIds, item.template.id)) {
                    continue;
                }
                if (this.givenUp(item)) {
                    continue;
                }
                int dist = Math.abs(item.xEnd - me.cx) + Math.abs(item.yEnd - me.cy);
                if (maxDistance > 0 && dist > maxDistance) {
                    continue;
                }
                // onlyMissed chỉ áp cho id chính (Auto.fieldAC đang nhặt id đó); id phụ luôn tự nhặt.
                if (onlyMissed && item.template.id == templateIds[0] && !item.fieldAK && (Code.fieldAM < 0
                        || Res.gameAA(me.cx, me.cy, item.xEnd, item.yEnd) < Code.fieldAM)) {
                    continue;
                }
                if (dist < bestDist) {
                    best = item;
                    bestDist = dist;
                }
            }
            return best;
        }
    }
}
