package nso.net;

import nso.util.MyVector;

final class Sender implements Runnable {
   final Session_ME a;

   public Sender(Session_ME var1) {
      this.a = var1;
      Session_ME.setSendQueue(var1, new MyVector());
   }

   @Override
   public final void run() {
      while (this.a.f) {
         try {
            if (this.a.l) {
               while (Session_ME.getSendQueue(this.a).size() > 0) {
                  Message var1 = (Message)Session_ME.getSendQueue(this.a).elementAt(0);
                  Session_ME.getSendQueue(this.a).removeElementAt(0);
                  Session_ME.callDoSendMessage(this.a, var1);
               }
            }

            try {
               Thread.sleep(10L);
            } catch (InterruptedException var2) {
            }
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }
   }
}
