package nso.net;

import nso.app.GameCanvas;
import nso.auto.Auto;
import nso.auto.AutoSignal;
import nso.auto.AutoUtil;
import nso.auto.Code;
import nso.auto.TraceTask1011;
import nso.model.Char;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.screen.SelectCharScr;
import nso.screen.SelectServerScr;
import nso.util.Log;
import nso.util.MpCastLedger;
import nso.util.NinjaUtil;

public class Relogin implements Runnable {
   public static boolean isDisconnect = false;
   public static volatile boolean accountRejected = false;
   public static volatile boolean userCancelled = false;
   public static volatile boolean scheduledOff = false;
   private static final long WAIT_CHAR_LIST_MS = 25000L;
   private static final long WAIT_IN_GAME_MS = 5000L;
   private static final long SLICE_MS = 200L;

   public static void start() {
      if (userCancelled) {
         Log.login("[RELOGIN] userCancelled -> KHONG spawn");
      } else if (scheduledOff) {
         Log.login("[RELOGIN] scheduledOff -> KHONG spawn");
      } else {
         if (GameCanvas.currentScreen != GameCanvas.ag) {
            GameCanvas.instance.kobiet();
         }

         if (ReloginSync.request()) {
            Log.login("[RELOGIN] Spawn thread mới");
         } else {
            Log.login("[RELOGIN] Thread cũ còn sống -> notify, KHÔNG spawn mới");
            TraceTask1011.reloginThreadReuse();
            AutoSignal.signalLoginProgress();
         }
      }
   }

   public static void onDisconnect() {
      MpCastLedger.reset();
      Auto.xoaStateChoQuat();
      Log.login("[RELOGIN] onDisconnect: mode=" + Code.mode + " reconnect=" + Char.reconnect + " giuKetNoi=" + Code.giuKetNoi);
      if (scheduledOff) {
         GameCanvas.instance.resetToLoginScr();
      } else {
         if ((Code.mode == null || !Char.reconnect) && !Code.giuKetNoi) {
            GameCanvas.instance.resetToLoginScr();
         } else {
            Log.login("[RELOGIN] Auto reconnect" + (Code.giuKetNoi ? " (giữ kết nối)" : " (mode)"));
            TraceTask1011.reloginSessionStart(Code.giuKetNoi ? "DISCONNECT_GIU_KET_NOI" : "DISCONNECT_MODE");
            start();
         }
      }
   }

   @Override
   public void run() {
      try {
         this.runLoop();
      } catch (Throwable var5) {
         Log.login("[RELOGIN] !! Throwable thoát vòng: " + var5);
      } finally {
         TraceTask1011.reloginExit(exitReason());
         Log.login("[RELOGIN] === THOAT LOOP, reset flag ===");
         ReloginSync.keepGoing(Thread.currentThread(), true);
         accountRejected = false;
         GameCanvas.readPart();
         if (GameCanvas.currentScreen == GameScr.instance) {
            GameCanvas.clearLoginStatus();
         }
      }
   }

   private void runLoop() {
      byte var1 = 0;
      boolean var2 = false;

      do {
         boolean var3 = false;
         var2 = false;
         int var4 = ReloginSync.gen(1);

         try {
            GameCanvas.clearLoginStatus();
            GameCanvas.showReconnectDlg("Đang đăng nhập");
            Session_ME.gI().close();
            int var5 = NinjaUtil.randomRange(8, 15) + var1;
            var1 = 0;
            if (GameCanvas.giaylogin > var5) {
               var5 = GameCanvas.giaylogin;
            }

            GameCanvas.giaylogin = 0;
            TraceTask1011.reloginAttempt(var5);
            Log.login("[RELOGIN] Sleep " + var5 + "s (socket đóng) trước connect");
            AutoUtil.sleep(var5 * 1000L);
            if (userCancelled || scheduledOff || !ReloginSync.isWanted()) {
               continue;
            }

            if (GameCanvas.giaylogin > 0) {
               Log.login("[RELOGIN] cooldown -26 đến trong lúc ngủ → backoff lại");
               continue;
            }

            if (ReloginSync.gen(1) != var4) {
               if (Session_ME.gI().isConnected()) {
                  Log.login("[RELOGIN] đã vào game trong lúc ngủ, socket còn sống → thoát vòng");
                  var2 = true;
                  continue;
               }

               Log.login("[RELOGIN] GHOST: vào game nhưng socket chết → dọn màn rồi đăng nhập tiếp");
               GameCanvas.instance.kobiet();
            }

            Log.login("[RELOGIN] Connecting...");
            GameCanvas.keyPress(5);
            Log.login("[RELOGIN] Login...");
            int var6 = ReloginSync.gen(0);
            Service.gI().login(SelectServerScr.h, SelectServerScr.i, "2.5.1");
            Log.login("[RELOGIN] Wait char list 25s...");
            long var7 = System.currentTimeMillis();
            boolean var9 = awaitMark(0, var6, 25000L);
            Log.login("[RELOGIN] Char list " + (var9 ? "về sau " : "KHÔNG về, chờ ") + (System.currentTimeMillis() - var7) + "ms");
            if (accountRejected) {
               Log.login("[RELOGIN] Nick sai -> DỪNG retry");
               break;
            }

            if (GameCanvas.giaylogin <= 0) {
               if (!var9) {
                  Log.login("[RELOGIN] CHƯA có char-list của lượt này, skip select char");
               } else if (Session_ME.gI().isConnected()) {
                  int var10 = ReloginSync.gen(1);
                  Log.login("[RELOGIN] Select char...");
                  Service.gI().selectCharToPlay(SelectCharScr.ig_login);
                  Log.login("[RELOGIN] Wait map 5s...");
                  long var11 = System.currentTimeMillis();
                  var2 = awaitMark(1, var10, 5000L) && Session_ME.gI().isConnected();
                  Log.login("[RELOGIN] Vào game=" + var2 + " sau " + (System.currentTimeMillis() - var11) + "ms");
               } else {
                  Log.login("[RELOGIN] Socket chết, skip select char");
               }
            } else {
               Log.login("[RELOGIN] Login rejected (giaylogin=" + GameCanvas.giaylogin + "s), skip select char");
            }
         } catch (Exception var13) {
            var3 = true;
            Log.login("[RELOGIN] Exception: " + var13.getMessage());
            var13.printStackTrace();
            if (var13.getMessage() != null) {
               GameCanvas.setLoginStatus("Lỗi kết nối: " + var13.getMessage());
            }
         }

         if (isDisconnect && GameCanvas.currentScreen != GameScr.instance) {
            boolean var15 = var3 || GameCanvas.loginStatusText == null;
            if (var15) {
               var1 = 5;
               Log.login("[RELOGIN] connErr/noText → vòng sau +5s");
               TraceTask1011.reloginBackoff(5, true);
            }
         }

         Log.login("[RELOGIN] Loop check: isDisconnect=" + isDisconnect + " enteredGame=" + var2);
      } while (ReloginSync.keepGoing(Thread.currentThread(), var2));
   }

   private static boolean awaitMark(int var0, int var1, long var2) {
      long var4 = System.currentTimeMillis() + var2;
      boolean var6 = false;

      while (ReloginSync.gen(var0) == var1) {
         if (Thread.currentThread().isInterrupted()) {
            return false;
         }

         if (!ReloginSync.isWanted() || userCancelled || scheduledOff || accountRejected || GameCanvas.giaylogin > 0) {
            return false;
         }

         if (Session_ME.gI().isConnected()) {
            var6 = true;
         } else if (var6) {
            return false;
         }

         long var7 = var4 - System.currentTimeMillis();
         if (var7 <= 0L) {
            return false;
         }

         ReloginSync.nap(var7 < 200L ? var7 : 200L);
      }

      return true;
   }

   public static void cancelRelogin() {
      Log.login("[RELOGIN] User huy - isDisconnect was " + isDisconnect);
      ReloginSync.stop();
      userCancelled = true;
      GameCanvas.giaylogin = 0;
      GameCanvas.clearLoginStatus();
      GameCanvas.readPart();
      ReloginSync.cutBackoff();
      AutoSignal.signalLoginProgress();
   }

   private static String exitReason() {
      if (userCancelled) {
         return "USER_CANCEL";
      } else if (accountRejected) {
         return "ACCOUNT_REJECTED";
      } else if (GameCanvas.currentScreen == GameScr.instance) {
         return "IN_GAME";
      } else {
         return GameCanvas.giaylogin > 0 ? "COOLDOWN_RESTART" : "UNKNOWN_STOP";
      }
   }
}
