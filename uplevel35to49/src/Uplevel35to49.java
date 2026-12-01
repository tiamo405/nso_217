import java.util.Hashtable;

/**
 * Điều phối runtime uplevel35to49: nhiệm vụ chính tuyến ctaskId 24 -> 32 (lv 35 -> 49), chạy trên
 * động cơ As35 của uplevel35 (buff Nấm/Mũ Noel/thức ăn, nhận/trả nhiệm vụ, đi map, đánh quái).
 *
 * Bảng ctaskId lấy từ dữ liệu server (GameScr.tasks/mapTasks trong RMS "data", xem README):
 *   24 Matsurugi (npc 23, map 48)  Truy tìm bảo vật (lv35)
 *   25 Kirin (npc 19, map 10)      Rết tinh map 13 + Dơi vàng map 52 (lv37)
 *   26 Kirin                       Tinh thể băng map 64 (lv38)
 *   27 Kirin                       Xác dơi lửa map 14 (lv39)
 *   28 Soba (npc 20, map 38)       Ốc ma map 14 + Chuột chũi map 15 (lv41)
 *   29 Soba                        Giết Tinh Anh map 15 (lv43)
 *   30 Soba                        10 NVHN + 1 Tà Thú (lv45)
 *   31 Soba                        Giỏ Cá hổ map 16 + Giỏ Rắn tía map 68 (lv47)
 *   32 Soba                        Rèn luyện ý chí, làng Chakumi map 38 (lv49)
 *   33 Guriin (Làng Sanzu)         ngoài phạm vi -> nhân vật xong.
 * ctaskId 18..23 (lv25..35) vẫn dùng các lớp nhiệm vụ cũ của uplevel35 (không sửa).
 *
 * Mọi hook (AccountAutoManager, Controller, As35, Uplevel35, AutoNvhn, TaThu) được chèn lúc build bởi
 * uplevel35to49/transforms/apply.py trong thư mục tạm; mã nguồn module cũ không bị sửa.
 */
public final class Uplevel35to49 {
    public static final int PHASE_DONE = 0;
    public static final int PHASE_BEFORE = 1;
    public static final int PHASE_RUN = 2;

    /** ctaskId đầu tiên runtime nhận làm (nhiệm vụ cũ của uplevel35 vẫn chạy được). */
    public static final int FIRST_TASK = Integer.getInteger("nso.uplevel35to49.first", 18).intValue();
    /** ctaskId cuối cùng có logic (32 = Rèn luyện ý chí lv49). */
    public static final int LAST_TASK = Integer.getInteger("nso.uplevel35to49.last", 32).intValue();

    /** Các nhiệm vụ mới (thứ tự = ctaskId 24..32). */
    static final Uplevel35Task[] TASKS = new Uplevel35Task[] {
        new TaskMatsurugiTreasure35(),
        new TaskKirin37(),
        new TaskKirin38(),
        new TaskKirin39(),
        new TaskSoba41(),
        new TaskSoba43(),
        new TaskSoba45(),
        new TaskSoba47(),
        new TaskSoba49(),
    };

    private static final Hashtable lastLogAt = new Hashtable();
    /** As35 đang chạy (gán từ constructor As35 qua transform). */
    static volatile As35 bot;

    private Uplevel35to49() {
    }

    // ------------------------------------------------------------------ log

    public static void log(String message) {
        System.out.println("UPLEVEL49 " + message);
    }

    public static void logEvery(String key, long intervalMs, String message) {
        long now = System.currentTimeMillis();
        Long last = (Long) lastLogAt.get(key);
        if (last != null && now - last.longValue() < intervalMs) {
            return;
        }
        lastLogAt.put(key, new Long(now));
        log(message);
    }

    // ------------------------------------------------------- chọn giai đoạn

    public static int phase(Char me) {
        if (me == null) {
            return PHASE_DONE;
        }
        if (me.ctaskId < FIRST_TASK) {
            return PHASE_BEFORE;
        }
        if (me.ctaskId > LAST_TASK) {
            return PHASE_DONE;
        }
        return PHASE_RUN;
    }

    public static String phaseName(int phase) {
        return phase == PHASE_RUN ? "run" : phase == PHASE_BEFORE ? "before" : "done";
    }

    public static String describe(Char me) {
        return me == null ? "-" : me.cName + " level=" + me.clevel + " ctaskId=" + me.ctaskId
                + " phase=" + phaseName(phase(me));
    }

    public static String skipReason(Char me) {
        if (me == null) {
            return "chưa có nhân vật";
        }
        if (me.ctaskId < FIRST_TASK) {
            return "nhân vật " + me.cName + " level=" + me.clevel + " ctaskId=" + me.ctaskId
                    + " chưa tới nhiệm vụ " + FIRST_TASK + " (chạy uplevel1to35 trước), bỏ qua";
        }
        return "nhân vật " + me.cName + " level=" + me.clevel + " ctaskId=" + me.ctaskId
                + " đã xong lộ trình tới nhiệm vụ " + LAST_TASK + ", bỏ qua";
    }

    /** Uplevel35.hasTaskWork (transform): còn nhiệm vụ trong phạm vi thì chạy tiếp dù đã đủ level đích. */
    public static boolean hasTaskWork(Char me) {
        return me != null && me.ctaskId >= FIRST_TASK && me.ctaskId <= LAST_TASK;
    }

    /** As35.findTask (transform): nhiệm vụ mới 24..32. */
    static Uplevel35Task findTask(int taskId) {
        for (int i = 0; i < TASKS.length; i++) {
            if (TASKS[i].taskId() == taskId) {
                return TASKS[i];
            }
        }
        return null;
    }

    static void onBotCreated(As35 created) {
        bot = created;
        Uplevel49Session.reset("As35 mới");
    }

    /** AccountAutoManager.onUplevel35Finished (transform). */
    public static void onFinished(Char me, String reason) {
        if (me != null && me.ctaskId > LAST_TASK) {
            log("HOÀN THÀNH lộ trình 35 -> 49: " + me.cName + " level=" + me.clevel + " ctaskId=" + me.ctaskId);
        } else {
            log("DỪNG nhân vật " + (me == null ? "-" : me.cName + " level=" + me.clevel + " ctaskId=" + me.ctaskId)
                    + ": " + reason);
        }
        Uplevel49Session.reset("xong nhân vật");
    }

    // ------------------------------------------------ đổi bước -> log túi

    private static java.util.Hashtable stepBag;
    private static String stepKey = "";

    /**
     * As35 (transform) gọi mỗi khi ctaskId/index đổi: log vật phẩm túi thay đổi so với bước trước để xác
     * minh vật phẩm nhiệm vụ server đưa/lấy (vd. vật phẩm kết quả của Địa đồ, Xác dơi lửa nào bị thu).
     */
    static void onTaskStep(Char me) {
        try {
            Task task = me.taskMaint;
            String key = me.cName + ":" + me.ctaskId + ":" + (task == null ? -1 : task.index);
            if (key.equals(stepKey)) {
                return;
            }
            java.util.Hashtable now = bagSnapshot(me);
            if (stepBag != null && stepKey.startsWith(me.cName + ":")) {
                String diff = bagDiff(stepBag, now);
                log("STEP " + stepKey.substring(me.cName.length() + 1) + " -> " + me.ctaskId + ":"
                        + (task == null ? -1 : task.index) + " túi: " + (diff.length() == 0 ? "không đổi" : diff));
            }
            stepBag = now;
            stepKey = key;
        } catch (Throwable ex) {
            log("WARN onTaskStep " + ex);
        }
    }

    static java.util.Hashtable bagSnapshot(Char me) {
        java.util.Hashtable out = new java.util.Hashtable();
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

    /** "+1 235:Địa đồ; -100 236:Tinh thể băng; " (bỏ yên/xu không nằm trong túi). */
    static String bagDiff(java.util.Hashtable before, java.util.Hashtable after) {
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

    // ----------------------------------------------------- tin nhắn server

    /** Nhận được khi task handler cần đọc lời server/NPC (vd. Địa đồ cho biết tọa độ). */
    interface ServerTextListener {
        void onServerText(String kind, String text);
    }

    /**
     * Controller (transform) gọi khi server gửi chữ: "info" (-24, dòng chữ vàng), "dialog" (-26),
     * "npc<id>" (lời NPC). Chạy trên luồng mạng -> handler chỉ được ghi biến volatile.
     */
    public static void onServerText(String kind, String text) {
        try {
            Char me = Char.getMyChar();
            if (me == null || text == null || text.length() == 0) {
                return;
            }
            String safe = text.replace('\n', ' ').replace('\r', ' ');
            Uplevel35Task handler = findTask(me.ctaskId);
            if (handler instanceof ServerTextListener) {
                ((ServerTextListener) handler).onServerText(kind, safe);
            }
            Uplevel49Session.onServerText(kind, safe);
        } catch (Throwable ex) {
            log("WARN onServerText " + ex);
        }
    }

    // ---------------------------------------------------- hook NVHN / Tà Thú

    /** AutoNvhn.fieldAA (transform): true = AutoNvhn không chạy tick này (đã trả quyền cho As35). */
    public static boolean onNvhnTick(Auto nvhn) {
        return Uplevel49Session.onNvhnTick(nvhn);
    }

    /** TaThu.fieldAA (transform). */
    public static boolean onTaThuTick(Auto taThu) {
        return Uplevel49Session.onTaThuTick(taThu);
    }

    /** AccountAutoManager.onDailyTasksFinished / onDailyLimitReached (transform). true = đã xử lý. */
    public static boolean onDailyStopped(String why) {
        return Uplevel49Session.onDailyStopped(why);
    }
}
