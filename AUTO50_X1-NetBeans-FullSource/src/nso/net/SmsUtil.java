package nso.net;

import nso.ui.Command1;

public final class SmsUtil {
   public static void sendSms(String var0, String var1, Command1 var2, Command1 var3) {
      new Thread(new SmsSender(var1, var0, var1, var2, var3)).start();
   }

   public static void startConnectThread() {
      Session_ME.a.h.start();
   }
}
