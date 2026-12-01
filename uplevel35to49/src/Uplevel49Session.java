/**
 * Phiên mượn Auto có sẵn của client trong lúc làm nhiệm vụ chính tuyến 30 (lv45 "Tuần hoàn"):
 *  - NVHN: AutoNvhn (Code.fieldAD, logic optimized-runtime) — làm nhiệm vụ hằng ngày ở NPC 25 Rikudou;
 *  - Tà Thú: TaThu (Code.fieldAE) — đánh Tà Thú theo TaskOrder(1) đã nhận.
 *
 * As35 đẩy Auto đó lên ngăn xếp Code (Code.fieldAA: auto.fieldAJ = As35) nên khi Auto tự kết thúc
 * (Code.fieldAC) quyền điều khiển quay về As35. Hook đầu fieldAA() của AutoNvhn/TaThu (transform) gọi
 * vào đây mỗi tick để trả quyền sớm khi server đã xác nhận xong bước (task.index đổi), hoặc quá thời gian.
 * AccountAutoManager.onDailyTasksFinished/onDailyLimitReached của runtime này luôn bị chặn ở đây
 * (không lật hình / đi hang như optimized-runtime).
 */
final class Uplevel49Session {
    static final int NONE = 0;
    static final int NVHN = 1;
    static final int TATHU = 2;

    static final long NVHN_MAX_MS = Long.getLong("nso.uplevel49.nvhn.maxMs", 4L * 3600L * 1000L).longValue();
    static final long TATHU_MAX_MS = Long.getLong("nso.uplevel49.tathu.maxMs", 45L * 60L * 1000L).longValue();

    static volatile int kind = NONE;
    private static volatile long startedAt;
    private static volatile As35 owner;
    private static volatile int watchTask = -1;
    private static volatile int watchIndex = -1;
    private static volatile long statusLogAt;

    /** NPC 25 báo hết lượt NVHN hôm nay trong phiên gần nhất. */
    static volatile boolean nvhnLimitReached;
    /** Lý do phiên gần nhất kết thúc (đọc bởi TaskSoba45). */
    static volatile String lastStopReason = "";
    static volatile long lastStopAt;

    static volatile String lastText = "";
    static volatile long lastTextAt;

    private Uplevel49Session() {
    }

    static void reset(String why) {
        if (kind != NONE) {
            Uplevel35to49.log("SESSION hủy phiên " + name(kind) + " (" + why + ")");
        }
        kind = NONE;
        owner = null;
    }

    static String name(int k) {
        return k == NVHN ? "NVHN" : k == TATHU ? "TATHU" : "-";
    }

    static boolean active() {
        return kind != NONE;
    }

    static void onServerText(String k, String text) {
        lastText = k + ": " + text;
        lastTextAt = System.currentTimeMillis();
    }

    // ------------------------------------------------------------------ NVHN

    static void startNvhn(As35 bot, Char me, Task task) {
        kind = NVHN;
        owner = bot;
        startedAt = System.currentTimeMillis();
        statusLogAt = 0L;
        watchTask = me.ctaskId;
        watchIndex = task.index;
        nvhnLimitReached = false;
        Uplevel35to49.log("SESSION NVHN bắt đầu (AutoNvhn của optimized-runtime) ctaskId=" + me.ctaskId
                + " index=" + task.index + " count=" + task.count + " map=" + TileMap.mapID);
        Code.fieldAD();
    }

    static boolean onNvhnTick(Auto nvhn) {
        if (kind != NVHN) {
            return false;
        }
        Char me = Char.getMyChar();
        long now = System.currentTimeMillis();
        String why = null;
        if (me.ctaskId != watchTask) {
            why = "ctaskId đổi " + watchTask + " -> " + me.ctaskId;
        } else if (me.taskMaint == null) {
            why = "server xóa taskMaint";
        } else if (me.taskMaint.index != watchIndex) {
            why = "server xác nhận xong bước NVHN (index " + watchIndex + " -> " + me.taskMaint.index + ")";
        } else if (now - startedAt > NVHN_MAX_MS) {
            why = "quá " + (NVHN_MAX_MS / 60000L) + " phút";
        }
        if (now - statusLogAt > 60000L) {
            statusLogAt = now;
            TaskOrder daily = Char.fieldAM(0);
            Uplevel35to49.log("SESSION NVHN chính tuyến " + (me.taskMaint == null ? "-" : me.taskMaint.count + "")
                    + " " + nvhn + " daily=" + (daily == null ? "-" : daily.count + "/" + daily.maxCount
                    + " map=" + daily.mapId + " mob=" + daily.killId) + " map=" + TileMap.mapID);
        }
        if (why == null) {
            return false;
        }
        stop(nvhn, why);
        return true;
    }

    static boolean onDailyStopped(String why) {
        boolean limit = why != null && why.indexOf("limit") >= 0;
        if (limit) {
            nvhnLimitReached = true;
        }
        if (kind == NVHN) {
            stop(Code.fieldAB, limit ? "NPC 25 báo hết lượt NVHN hôm nay" : "AutoNvhn báo xong 20 nhiệm vụ");
        } else {
            Uplevel35to49.log("SESSION bỏ qua onDaily(" + why + ") ngoài phiên NVHN (không lật hình / đi hang)");
            As35 bot = Uplevel35to49.bot;
            if (bot != null && Code.fieldAB != null && Code.fieldAB == Code.fieldAD) {
                // AutoNvhn chạy ngoài phiên (không mong đợi): trả về As35 thay vì để runtime đi lật hình.
                Code.fieldAB = bot;
            }
        }
        return true;
    }

    // --------------------------------------------------------------- Tà Thú

    static void startTaThu(As35 bot, Char me, Task task, TaskOrder order) {
        kind = TATHU;
        owner = bot;
        startedAt = System.currentTimeMillis();
        statusLogAt = 0L;
        watchTask = me.ctaskId;
        watchIndex = task.index;
        // Không thấy Tà Thú trong khu -> Auto tự sang khu kế (bước 5 khu) chỉ khi cờ này bật.
        Char.fieldFB = true;
        Char.fieldFC = true;
        Uplevel35to49.log("SESSION TATHU bắt đầu (TaThu Code.fieldAE) map=" + order.mapId + " killId=" + order.killId
                + " " + mobName(order.killId) + " count=" + order.count + "/" + order.maxCount);
        TaThu fighter = Code.fieldAE;
        fighter.fieldAD();
        Code.fieldAA((Auto) fighter);
    }

    static boolean onTaThuTick(Auto fighter) {
        if (kind != TATHU) {
            return false;
        }
        Char me = Char.getMyChar();
        long now = System.currentTimeMillis();
        TaskOrder order = Char.fieldAM(1);
        String why = null;
        if (me.ctaskId != watchTask || me.taskMaint == null || me.taskMaint.index != watchIndex) {
            why = "nhiệm vụ chính tuyến đổi bước";
        } else if (order == null) {
            why = "TaskOrder Tà Thú không còn";
        } else if (order.count >= order.maxCount) {
            why = "đủ " + order.count + "/" + order.maxCount + ", về trả";
        } else if (now - startedAt > TATHU_MAX_MS) {
            why = "quá " + (TATHU_MAX_MS / 60000L) + " phút chưa xong";
        }
        if (now - statusLogAt > 30000L) {
            statusLogAt = now;
            Mob focus = me.mobFocus;
            Uplevel35to49.log("SESSION TATHU map=" + TileMap.mapID + " zone=" + TileMap.zoneID + " -> target "
                    + fighter.fieldAB + "/" + fighter.fieldAC
                    + " order=" + (order == null ? "-" : order.count + "/" + order.maxCount + " kill=" + order.killId)
                    + " focus=" + (focus == null ? "-" : "#" + focus.templateId + " boss=" + focus.levelBoss
                    + " hp=" + focus.hp + "/" + focus.maxHp) + " hp=" + me.cHP + "/" + me.cMaxHP);
        }
        if (why == null) {
            return false;
        }
        stop(fighter, why);
        return true;
    }

    // ------------------------------------------------------------------ chung

    private static void stop(Auto current, String why) {
        int was = kind;
        kind = NONE;
        lastStopReason = why;
        lastStopAt = System.currentTimeMillis();
        Uplevel35to49.log("SESSION " + name(was) + " kết thúc: " + why + " sau "
                + (System.currentTimeMillis() - startedAt) / 1000L + "s");
        // Chỉ gỡ Auto mượn (AutoNvhn/TaThu) đang chạy; nếu nó đã tự Code.fieldAC() về As35 thì thôi.
        if (current == null || current instanceof As35 || Code.fieldAB != current) {
            return;
        }
        As35 bot = owner != null ? owner : Uplevel35to49.bot;
        if (current.fieldAJ instanceof As35) {
            Code.fieldAC();
        } else if (bot != null) {
            Uplevel35to49.log("SESSION trả quyền về As35 (Auto dưới ngăn xếp là " + current.fieldAJ + ")");
            Code.fieldAB = bot;
        }
    }

    static String mobName(int templateId) {
        return Mob.arrMobTemplate != null && templateId >= 0 && templateId < Mob.arrMobTemplate.length
                && Mob.arrMobTemplate[templateId] != null ? Mob.arrMobTemplate[templateId].name : "?";
    }
}
