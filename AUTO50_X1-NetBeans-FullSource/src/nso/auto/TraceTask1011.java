package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.screen.GameScr;
import nso.util.Log;
import nso.util.MyVector;

public final class TraceTask1011 {
   public static final String GROUP_TL = "TL";
   public static final String GROUP_EQUIPMENT = "EQUIPMENT";
   public static final String SRC_TL = "TL";
   public static final String SRC_BODY = "BODY";
   public static final String SRC_MOUNT = "MOUNT";
   private static final long SUMMARY_EVERY = 5000L;
   private static final long REQ_TIMEOUT = 5000L;
   private static final int MAX_PENDING = 64;
   private static int reqSeq;
   private static long lastReqAtTL;
   private static long lastReqAtEquip;
   private static final int[] pSeq = new int[64];
   private static final String[] pGroup = new String[64];
   private static final int[] pType = new int[64];
   private static final int[] pIndex = new int[64];
   private static final long[] pAt = new long[64];
   private static int pCount;
   private static long lastSummaryAt;
   public static final String EXIT_IN_GAME = "IN_GAME";
   public static final String EXIT_USER_CANCEL = "USER_CANCEL";
   public static final String EXIT_ACCOUNT_REJECTED = "ACCOUNT_REJECTED";
   public static final String EXIT_COOLDOWN_RESTART = "COOLDOWN_RESTART";
   public static final String EXIT_UNKNOWN = "UNKNOWN_STOP";
   private static int sessionSeq;
   private static int attemptSeq;
   private static boolean sessionOpen;

   private TraceTask1011() {
   }

   public static synchronized void itemInfoReq(String var0, String var1, int var2, int var3) {
      if (Log.TASK1011) {
         int var4 = "TL".equals(var0) ? pendingTinhLuyen() : pendingEquipment();
         boolean var5 = countPending(var2, var3) > 0;
         long var6 = System.currentTimeMillis();
         long var8 = "TL".equals(var0) ? lastReqAtTL : lastReqAtEquip;
         long var10 = var8 == 0L ? -1L : var6 - var8;
         if ("TL".equals(var0)) {
            lastReqAtTL = var6;
         } else {
            lastReqAtEquip = var6;
         }

         reqSeq++;
         if (pCount >= 64) {
            Log.task1011("ITEMINFO_DROP seq=" + pSeq[0] + " group=" + pGroup[0] + " typeUI=" + pType[0] + " indexUI=" + pIndex[0] + " lyDo=tran_bo_dem_debug");
            removePendingAt(0);
         }

         pSeq[pCount] = reqSeq;
         pGroup[pCount] = var0;
         pType[pCount] = var2;
         pIndex[pCount] = var3;
         pAt[pCount] = var6;
         pCount++;
         Log.task1011(
            "ITEMINFO_REQ seq="
               + reqSeq
               + " group="
               + var0
               + " source="
               + var1
               + " typeUI="
               + var2
               + " indexUI="
               + var3
               + " pending="
               + var4
               + " duplicatePending="
               + var5
               + " sinceGroupPrev="
               + var10
               + "ms"
         );
      }
   }

   public static synchronized void itemInfoAck(int var0, int var1, MyVector var2) {
      if (Log.TASK1011) {
         int var3 = var2 == null ? -1 : var2.size();
         long var4 = System.currentTimeMillis();
         boolean var6 = countPending(var0, var1) > 1;
         int var7 = firstPending(var0, var1);
         int var8 = var7 >= 0 ? pSeq[var7] : -1;
         long var9 = var7 >= 0 ? var4 - pAt[var7] : -1L;
         if (var7 >= 0) {
            removePendingAt(var7);
         }

         Log.task1011(
            "ITEMINFO_ACK seq="
               + var8
               + " typeUI="
               + var0
               + " indexUI="
               + var1
               + " options="
               + var3
               + " matchedReq="
               + (var7 >= 0)
               + " ambiguous="
               + var6
               + " latency="
               + var9
               + "ms pendingAfter="
               + pCount
         );
      }
   }

   public static void tick() {
      if (Log.TASK1011) {
         tick0();
      }
   }

   private static synchronized void tick0() {
      long var0 = System.currentTimeMillis();
      if (var0 - lastSummaryAt >= 5000L) {
         lastSummaryAt = var0;

         for (int var2 = pCount - 1; var2 >= 0; var2--) {
            if (var0 - pAt[var2] > 5000L) {
               Log.task1011(
                  "ITEMINFO_TIMEOUT seq="
                     + pSeq[var2]
                     + " group="
                     + pGroup[var2]
                     + " typeUI="
                     + pType[var2]
                     + " indexUI="
                     + pIndex[var2]
                     + " age="
                     + (var0 - pAt[var2])
                     + "ms"
               );
               removePendingAt(var2);
            }
         }

         Log.task1011(
            "ITEMINFO_SUMMARY choAck="
               + pCount
               + " thieuOptionsTL="
               + pendingTinhLuyen()
               + " thieuOptionsEquipment="
               + pendingEquipment()
               + " panel="
               + (GameScr.cr ? String.valueOf(GameScr.aw) : "dong")
         );
      }
   }

   private static int countPending(int var0, int var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < pCount; var3++) {
         if (pType[var3] == var0 && pIndex[var3] == var1) {
            var2++;
         }
      }

      return var2;
   }

   private static int firstPending(int var0, int var1) {
      for (int var2 = 0; var2 < pCount; var2++) {
         if (pType[var2] == var0 && pIndex[var2] == var1) {
            return var2;
         }
      }

      return -1;
   }

   private static void removePendingAt(int var0) {
      for (int var1 = var0; var1 < pCount - 1; var1++) {
         pSeq[var1] = pSeq[var1 + 1];
         pGroup[var1] = pGroup[var1 + 1];
         pType[var1] = pType[var1 + 1];
         pIndex[var1] = pIndex[var1 + 1];
         pAt[var1] = pAt[var1 + 1];
      }

      pCount--;
   }

   public static int pendingTinhLuyen() {
      int var0 = 0;

      try {
         for (int var1 = 0; var1 < Code.listItemTL.size(); var1++) {
            Item var2 = (Item)Code.listItemTL.elementAt(var1);
            if (var2 != null && var2.lvTL() == -1) {
               var0++;
            }
         }
      } catch (Throwable var3) {
      }

      return var0;
   }

   public static int pendingEquipment() {
      int var0 = 0;

      try {
         Char var1 = Char.getMyChar();

         for (int var2 = 0; var2 < 16; var2++) {
            if (var1.arrItemBody[var2] != null && var1.arrItemBody[var2].options == null) {
               var0++;
            }
         }

         for (int var4 = 0; var4 < 5; var4++) {
            if (var1.arrItemMounts[var4] != null && var1.arrItemMounts[var4].options == null) {
               var0++;
            }
         }
      } catch (Throwable var3) {
      }

      return var0;
   }

   public static synchronized void reloginSessionStart(String var0) {
      if (Log.TASK1011) {
         if (sessionOpen) {
            Log.task1011("RELOGIN_SESSION_REUSE session=" + sessionSeq + " attempt=" + attemptSeq + " reason=" + var0);
         } else {
            openSession(var0);
         }
      }
   }

   public static synchronized void reloginCooldownRestart(int var0) {
      if (Log.TASK1011) {
         if (!sessionOpen) {
            openSession("COOLDOWN_RESTART_KHONG_CO_SESSION_MO");
         }

         Log.task1011("RELOGIN_COOLDOWN_RESTART session=" + sessionSeq + " attempt=" + attemptSeq + " cooldown=" + var0 + "s");
      }
   }

   public static synchronized void reloginThreadReuse() {
      if (Log.TASK1011) {
         ensureSession();
         Log.task1011("RELOGIN_THREAD_REUSE session=" + sessionSeq + " attempt=" + attemptSeq);
      }
   }

   public static synchronized int reloginAttempt(int var0) {
      if (!Log.TASK1011) {
         return 0;
      } else {
         ensureSession();
         attemptSeq++;
         Log.task1011("RELOGIN_ATTEMPT session=" + sessionSeq + " attempt=" + attemptSeq + " delay=" + var0 + "s");
         return attemptSeq;
      }
   }

   public static synchronized void reloginCooldown(int var0) {
      if (Log.TASK1011) {
         ensureSession();
         Log.task1011("RELOGIN_COOLDOWN session=" + sessionSeq + " attempt=" + attemptSeq + " cooldown=" + var0 + "s");
      }
   }

   public static synchronized void reloginBackoff(int var0, boolean var1) {
      if (Log.TASK1011) {
         ensureSession();
         Log.task1011("RELOGIN_BACKOFF session=" + sessionSeq + " attempt=" + attemptSeq + " delay=" + var0 + "s noServerText=" + var1);
      }
   }

   public static synchronized void reloginExit(String var0) {
      if (Log.TASK1011) {
         ensureSession();
         Log.task1011("RELOGIN_EXIT session=" + sessionSeq + " attempt=" + attemptSeq + " reason=" + var0);
         if ("IN_GAME".equals(var0) || "ACCOUNT_REJECTED".equals(var0) || "USER_CANCEL".equals(var0)) {
            sessionOpen = false;
         }
      }
   }

   private static void ensureSession() {
      if (!sessionOpen) {
         openSession("SUY_RA_TU_START");
      }
   }

   private static void openSession(String var0) {
      sessionSeq++;
      attemptSeq = 0;
      sessionOpen = true;
      Log.task1011("RELOGIN_SESSION_START session=" + sessionSeq + " reason=" + var0);
   }

   public static synchronized int sessionSeq() {
      return sessionSeq;
   }

   public static synchronized int attemptSeq() {
      return attemptSeq;
   }

   public static synchronized boolean sessionOpen() {
      return sessionOpen;
   }

   public static void autoStart(Object var0) {
      if (Log.TASK1011) {
         String var1 = String.valueOf(var0);
         Log.task1011(
            "AUTO_START mode="
               + var1
               + " fake_cao="
               + Code.fake_cao
               + "/"
               + Code.cao
               + " fake_ngang="
               + Code.fake_ngang
               + "/"
               + Code.ngang
               + " tele_quai="
               + Code.tele_quai
               + "ms"
         );
      }
   }

   static synchronized void resetForTest() {
      reqSeq = 0;
      lastReqAtTL = 0L;
      lastReqAtEquip = 0L;
      pCount = 0;
      lastSummaryAt = 0L;
      sessionSeq = 0;
      attemptSeq = 0;
      sessionOpen = false;
   }
}
