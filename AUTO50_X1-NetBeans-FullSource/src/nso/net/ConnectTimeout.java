package nso.net;

final class ConnectTimeout implements Runnable {
   @Override
   public final void run() {
      try {
         Thread.sleep(20000L);
      } catch (InterruptedException var2) {
      }

      if (closeTimedOutConnect()) {
         Session_ME.a.d.onDisconnected();
      }
   }

   static boolean closeTimedOutConnect() {
      if (!Session_ME.a.g) {
         return false;
      } else {
         Session_ME.disconnectedByTimeout = true;

         try {
            Session_ME.a.e.close();
         } catch (Exception var1) {
         }

         Session_ME.a.g = false;
         Session_ME.a.f = false;
         return true;
      }
   }
}
