package nso.net;

public final class ReloginSync {
   static final int MARK_CHAR_LIST = 0;
   static final int MARK_IN_GAME = 1;
   private static final Object LOCK = new Object();
   private static Thread worker;
   private static boolean wanted;
   private static int genCharList;
   private static int genInGame;

   private ReloginSync() {
   }

   public static void markCharList() {
      synchronized (LOCK) {
         genCharList++;
         LOCK.notifyAll();
      }
   }

   public static void markInGame() {
      synchronized (LOCK) {
         genInGame++;
         LOCK.notifyAll();
      }
   }

   static int gen(int var0) {
      synchronized (LOCK) {
         return var0 == 0 ? genCharList : genInGame;
      }
   }

   static void nap(long var0) {
      synchronized (LOCK) {
         try {
            LOCK.wait(var0);
         } catch (InterruptedException var5) {
            Thread.currentThread().interrupt();
         }
      }
   }

   static boolean request() {
      synchronized (LOCK) {
         wanted = true;
         Relogin.isDisconnect = true;
         boolean var1 = worker == null || !worker.isAlive();
         if (var1) {
            worker = new Thread(new Relogin());
            worker.start();
         }

         LOCK.notifyAll();
         return var1;
      }
   }

   public static void stop() {
      synchronized (LOCK) {
         wanted = false;
         Relogin.isDisconnect = false;
         LOCK.notifyAll();
      }
   }

   static void cutBackoff() {
      Thread var0;
      synchronized (LOCK) {
         var0 = worker;
      }

      if (var0 != null) {
         var0.interrupt();
      }
   }

   static boolean isWanted() {
      synchronized (LOCK) {
         return wanted;
      }
   }

   static boolean keepGoing(Thread var0, boolean var1) {
      synchronized (LOCK) {
         if (wanted && !var1) {
            return true;
         } else {
            if (worker == var0) {
               worker = null;
               wanted = false;
               Relogin.isDisconnect = false;
            }

            return false;
         }
      }
   }
}
