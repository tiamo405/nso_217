package nso.net;

import javax.microedition.io.Connector;
import javax.wireless.messaging.MessageConnection;
import javax.wireless.messaging.TextMessage;
import nso.ui.Command1;

final class SmsSender implements Runnable {
   private final String a;
   private final String b;
   private final String c;
   private final Command1 d;
   private final Command1 e;

   SmsSender(String var1, String var2, String var3, Command1 var4, Command1 var5) {
      this.a = var1;
      this.b = var2;
      this.c = var3;
      this.d = var4;
      this.e = var5;
   }

   @Override
   public final void run() {
      try {
         MessageConnection var1 = null;
         TextMessage var2;
         (var2 = (TextMessage)(var1 = (MessageConnection)Connector.open(this.a)).newMessage("text")).setAddress(this.a);
         var2.setPayloadText(this.b);
         var1.send(var2);
         System.out.println("SMS data: " + this.b + ", to: " + this.c);
         this.d.performAction();
      } catch (Exception var3) {
         this.e.performAction();
      }
   }
}
