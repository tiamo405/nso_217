/**
 * ctaskId 30 — Soba (npc 20, làng Chakumi map 38), "Tuần hoàn", mốc level 45.
 * Bảng server: tasks[30] = [20@38, lv, -2/-2, -2/-2, 20@38] -> hai bước giữa không gắn map/NPC.
 *
 *  bước 0: đạt level 45 -> đánh quái map 15 (Vách núi Ito; map 41 cần lv45+)
 *  bước NVHN: hoàn thành 10 nhiệm vụ hằng ngày -> mượn AutoNvhn của optimized-runtime (Code.fieldAD) qua
 *             Uplevel49Session; tiến độ = task.count do server đếm. NPC 25 báo hết lượt hôm nay -> ghi
 *             ngày vào Uplevel49State, dừng nhân vật (chạy lại ngày sau, server giữ tiến độ).
 *  bước Tà Thú: hoàn thành 1 nhiệm vụ Tà Thú -> nhận TaskOrder(1) ở NPC 25 (menu fieldGH+1, như
 *             AutoTaThuDaily của ta-thu-runtime), đánh bằng TaThu (Code.fieldAE), đủ thì về NPC 25 trả.
 *  bước cuối: As35 tự về Soba trả nhiệm vụ.
 *
 * Bước nào là NVHN / Tà Thú đọc từ tên bước server gửi (subNames); không đọc được thì theo thứ tự của
 * yêu cầu (bước 1 NVHN, bước 2 Tà Thú) và log cảnh báo. CHƯA KIỂM THỬ trong game.
 */
final class TaskSoba45 extends Uplevel49Task {
    static final int TASK_ID = Integer.getInteger("nso.uplevel49.task.soba45", 30).intValue();
    static final int LEVEL_REQUIRED = 45;
    static final int LEVEL_MAP = Uplevel49Kit.levelMap(30, 15);
    static final int RIKUDOU = 25;
    static final int TA_THU_ORDER = 1;
    static final int MAX_NVHN_STARTS = 6;
    static final int MAX_TA_THU_SESSIONS = 3;

    private int nvhnStarts;
    private long nextActionAt;
    private int taThuSessions;
    private int receiveAttempts;
    private int returnAttempts;
    private int remainingRuns = -2;
    private long remainingAt;
    private int loggedIndex = -1;

    int taskId() {
        return TASK_ID;
    }

    String label() {
        return "Soba45";
    }

    void reset() {
        this.nvhnStarts = 0;
        this.nextActionAt = 0L;
        this.taThuSessions = 0;
        this.receiveAttempts = 0;
        this.returnAttempts = 0;
        this.remainingRuns = -2;
        this.remainingAt = 0L;
        this.loggedIndex = -1;
    }

    void step(As35 bot, Char me, Task task) {
        if (task.index == 0) {
            bot.levelUp(LEVEL_REQUIRED, LEVEL_MAP, -1);
            return;
        }
        String step = stepKind(task);
        if (task.index != this.loggedIndex) {
            this.loggedIndex = task.index;
            Uplevel35to49.log("S45 BƯỚC " + task.index + " -> " + step + " ("
                    + (task.subNames != null && task.index < task.subNames.length ? task.subNames[task.index] : "?")
                    + ") tiến độ " + task.count + "/" + Uplevel49Farm.required(task));
        }
        if ("nvhn".equals(step)) {
            this.nvhn(bot, me, task);
        } else if ("tathu".equals(step)) {
            this.taThu(bot, me, task);
        } else {
            Uplevel35to49.logEvery("s45-step", 10000L, "Soba45 bước " + task.index + " chưa có logic: "
                    + As35.describeTask(me));
        }
    }

    /** "nvhn" / "tathu" theo tên bước server gửi; không nhận ra thì theo thứ tự yêu cầu (1 NVHN, 2 Tà Thú). */
    static String stepKind(Task task) {
        String name = task.subNames != null && task.index < task.subNames.length && task.subNames[task.index] != null
                ? task.subNames[task.index].toLowerCase() : "";
        if (name.indexOf("tà thú") >= 0 || name.indexOf("ta thu") >= 0) {
            return "tathu";
        }
        if (name.indexOf("mỗi ngày") >= 0 || name.indexOf("hằng ngày") >= 0 || name.indexOf("hàng ngày") >= 0
                || name.indexOf("nvhn") >= 0) {
            return "nvhn";
        }
        Uplevel35to49.logEvery("s45-kind", 300000L, "S45 CẢNH BÁO không nhận ra loại bước từ tên '" + name
                + "', dùng thứ tự mặc định");
        return task.index == 1 ? "nvhn" : task.index == 2 ? "tathu" : "?";
    }

    // ------------------------------------------------------------------ NVHN

    private void nvhn(As35 bot, Char me, Task task) {
        long now = System.currentTimeMillis();
        if (Uplevel49Session.nvhnLimitReached) {
            Uplevel49Session.nvhnLimitReached = false;
            Uplevel49State.put("nvhn.limit", Uplevel49Kit.today());
        }
        if (Uplevel49State.isToday("nvhn.limit")) {
            bot.finish("nhiệm vụ 30: hết lượt NVHN hôm nay, tiến độ " + task.count + "/" + Uplevel49Farm.required(task)
                    + " (server giữ tiến độ, chạy lại ngày mai)");
            return;
        }
        if (now < this.nextActionAt) {
            return;
        }
        if (this.nvhnStarts >= MAX_NVHN_STARTS) {
            bot.finish("nhiệm vụ 30: AutoNvhn đã chạy " + this.nvhnStarts + " lần mà bước NVHN chưa xong ("
                    + task.count + "/" + Uplevel49Farm.required(task) + "), lần dừng cuối: " + Uplevel49Session.lastStopReason);
            return;
        }
        ++this.nvhnStarts;
        this.nextActionAt = now + 15000L;
        Uplevel49Session.startNvhn(bot, me, task);
    }

    // ---------------------------------------------------------------- Tà Thú

    private void taThu(As35 bot, Char me, Task task) {
        long now = System.currentTimeMillis();
        if (now < this.nextActionAt) {
            return;
        }
        TaskOrder order = Char.fieldAM(TA_THU_ORDER);
        if (order != null && order.count >= order.maxCount) {
            this.returnOrder(bot, me, order, now);
            return;
        }
        if (order != null) {
            if (this.taThuSessions >= MAX_TA_THU_SESSIONS) {
                bot.finish("nhiệm vụ 30: TaThu chạy " + this.taThuSessions + " lần chưa xong Tà Thú " + order.count + "/"
                        + order.maxCount + " (lần dừng cuối: " + Uplevel49Session.lastStopReason + ")");
                return;
            }
            ++this.taThuSessions;
            this.nextActionAt = now + 10000L;
            Uplevel49Session.startTaThu(bot, me, task, order);
            return;
        }
        if (Uplevel49State.isToday("tathu.limit")) {
            bot.finish("nhiệm vụ 30: hết lượt Tà Thú hôm nay (chạy lại ngày mai)");
            return;
        }
        if (this.remainingRuns == -2 || now - this.remainingAt > 120000L) {
            this.remainingRuns = refreshRemainingRuns(me);
            this.remainingAt = now;
            if (this.remainingRuns == 0) {
                Uplevel49State.put("tathu.limit", Uplevel49Kit.today());
                bot.finish("nhiệm vụ 30: server báo còn 0 lượt Tà Thú hôm nay (chạy lại ngày mai)");
                return;
            }
        }
        int school = Uplevel35Support.schoolMap(me);
        if (!bot.goMap(school)) {
            Uplevel35to49.logEvery("s45-tt-route", 10000L, "S45 TÀ THÚ về trường map " + school + " nhận nhiệm vụ");
            return;
        }
        String reply = Uplevel49Session.lastText;
        if (this.receiveAttempts > 0 && isNoRunsMessage(reply)) {
            Uplevel49State.put("tathu.limit", Uplevel49Kit.today());
            bot.finish("nhiệm vụ 30: NPC 25 báo hết lượt Tà Thú: " + reply);
            return;
        }
        if (++this.receiveAttempts > 5) {
            bot.finish("nhiệm vụ 30: nhận Tà Thú 5 lần chưa được (lời server: " + reply + ")");
            return;
        }
        this.nextActionAt = now + 3000L;
        Uplevel35to49.log("S45 TÀ THÚ nhận nhiệm vụ npc=25 map=" + TileMap.mapID + " menu=" + (GameScr.fieldGH + 1)
                + ",0 lần " + this.receiveAttempts + " còn lượt=" + this.remainingRuns);
        GameScr.fieldAB(RIKUDOU, GameScr.fieldGH + 1, 0);
        LockGame.fieldAK();
    }

    private void returnOrder(As35 bot, Char me, TaskOrder order, long now) {
        int school = Uplevel35Support.schoolMap(me);
        if (!bot.goMap(school)) {
            Uplevel35to49.logEvery("s45-tt-back", 10000L, "S45 TÀ THÚ xong " + order.count + "/" + order.maxCount
                    + ", về trường map " + school + " trả");
            return;
        }
        if (++this.returnAttempts > 6) {
            bot.finish("nhiệm vụ 30: trả Tà Thú 6 lần chưa được (lời server: " + Uplevel49Session.lastText + ")");
            return;
        }
        this.nextActionAt = now + 3000L;
        Uplevel35to49.log("S45 TÀ THÚ trả nhiệm vụ " + order.count + "/" + order.maxCount + " npc=25 menu="
                + (GameScr.fieldGH + 1) + ",2 lần " + this.returnAttempts);
        GameScr.fieldAB(RIKUDOU, GameScr.fieldGH + 1, 2);
        LockGame.fieldAM();
    }

    /** Số lượt Tà Thú còn lại hôm nay (cùng cách AutoTaThuDaily.refreshRemainingRuns); -1 = không đọc được. */
    private static int refreshRemainingRuns(Char me) {
        me.countLoopBoos = -128;
        Service.gI().viewInfo(me.cName, 0);
        long deadline = System.currentTimeMillis() + 4000L;
        while (me.countLoopBoos == -128 && System.currentTimeMillis() < deadline) {
            Auto.fieldAA(100L);
        }
        int remaining = me.countLoopBoos == -128 ? -1 : me.countLoopBoos;
        Uplevel35to49.log("S45 TÀ THÚ server còn lượt=" + remaining);
        return remaining;
    }

    private static boolean isNoRunsMessage(String message) {
        if (message == null) {
            return false;
        }
        String lower = message.toLowerCase();
        return (lower.indexOf("tà thú") >= 0 || lower.indexOf("ta thu") >= 0)
                && (lower.indexOf("hết") >= 0 || lower.indexOf("ngày hôm sau") >= 0
                || lower.indexOf("không thể") >= 0 || lower.indexOf("tối đa") >= 0);
    }
}
