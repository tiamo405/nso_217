package nso.net;

import javax.microedition.io.Connector;
import javax.microedition.io.SocketConnection;
import nso.protocol.Controller;

final class ConnectThread implements Runnable {
   private final String a;
   private Session_ME b;

   ConnectThread(Session_ME var1, String var2) {
      this.b = var1;
      this.a = var2;
   }

   @Override
   public final void run() {
      Session_ME.beginConnectAttempt();
      (this.b.l1 = new Thread(new ConnectTimeout())).start();
      this.b.g = true;
      this.b.f = true;

      try {
         String var1 = this.a;
         this.b.e = (SocketConnection)Connector.open(var1);
         Session_ME.setOut(this.b, this.b.e.openDataOutputStream());
         this.b.c = this.b.e.openDataInputStream();
         (this.b.l2 = new Thread(Session_ME.getSender(this.b))).start();
         this.b.i = new Thread(new MessageCollector(this.b));
         this.b.i.start();
         this.b.n = System.currentTimeMillis();
         Session_ME.callDoSendMessage(this.b, new Message((byte)-27));
         this.b.g = false;
         Controller var2 = this.b.d;
         System.out.println("Connect ok");
      } catch (Exception var4) {
         try {
            Thread.sleep(500L);
         } catch (InterruptedException var3) {
         }

         this.disconnectAfterOpenFailed();
      }
   }

   final boolean disconnectAfterOpenFailed() {
      if (Session_ME.disconnectedByTimeout) {
         return false;
      } else {
         this.b.close();
         if (this.b.d != null) {
            this.b.d.onDisconnected();
         }

         return true;
      }
   }
}
