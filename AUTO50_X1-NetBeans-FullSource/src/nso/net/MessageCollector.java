package nso.net;

import java.io.IOException;
import nso.protocol.Controller;

final class MessageCollector implements Runnable {
   private Session_ME a;

   MessageCollector(Session_ME var1) {
      this.a = var1;
   }

   @Override
   public final void run() {
      while (true) {
         try {
            if (this.a.isConnected()) {
               MessageCollector var13 = this;
               byte var2 = this.a.c.readByte();
               if (this.a.l) {
                  var2 = Session_ME.writeKey(this.a, var2);
               }

               int var3;
               if (var2 == -32) {
                  var2 = this.a.c.readByte();
                  if (this.a.l) {
                     var2 = Session_ME.writeKey(this.a, var2);
                  }

                  byte var4 = Session_ME.writeKey(this.a, this.a.c.readByte());
                  byte var5 = Session_ME.writeKey(this.a, this.a.c.readByte());
                  byte var6 = Session_ME.writeKey(this.a, this.a.c.readByte());
                  byte var7 = Session_ME.writeKey(this.a, this.a.c.readByte());
                  var3 = (var4 & 255) << 24 | (var5 & 255) << 16 | (var6 & 255) << 8 | var7 & 255;
               } else if (this.a.l) {
                  byte var14 = this.a.c.readByte();
                  byte var15 = this.a.c.readByte();
                  var3 = (Session_ME.writeKey(this.a, var14) & 255) << 8 | Session_ME.writeKey(this.a, (byte)var15) & 255;
               } else {
                  var3 = this.a.c.readUnsignedShort();
               }

               byte[] var8 = new byte[var3];
               int var16 = 0;
               int var17 = 0;

               while (var16 != -1 && var17 < var3) {
                  if ((var16 = var13.a.c.read(var8, var17, var3 - var17)) > 0) {
                     var17 += var16;
                     Session_ME var9 = var13.a;
                     var9.k += var17 + 5;
                  }
               }

               if (var13.a.l) {
                  for (int var18 = 0; var18 < var8.length; var18++) {
                     var8[var18] = Session_ME.writeKey(var13.a, var8[var18]);
                  }
               }

               Message var19 = new Message(var2, var8);

               try {
                  if (var19.command == -27) {
                     this.a(var19);
                  } else {
                     this.a.d.onMessage(var19);
                  }
               } catch (Exception var11) {
                  var11.printStackTrace();
               }
               continue;
            }
         } catch (Exception var12) {
         }

         if (this.a.f) {
            if (this.a.d != null) {
               if (System.currentTimeMillis() - this.a.n > 500L) {
                  Controller var1 = this.a.d;
                  Relogin.onDisconnect();
               } else {
                  this.a.d.onDisconnected();
               }
            }

            if (this.a.e != null) {
               Session_ME.callCleanNetwork(this.a);
            }
         }

         return;
      }
   }

   private void a(Message var1) {
      try {
         byte var2 = var1.reader().readByte();
         this.a.m = new byte[var2];

         for (int var3 = 0; var3 < var2; var3++) {
            this.a.m[var3] = var1.reader().readByte();
         }

         for (int var6 = 0; var6 < this.a.m.length - 1; var6++) {
            byte[] var4 = this.a.m;
            var4[var6 + 1] = (byte)(var4[var6 + 1] ^ this.a.m[var6]);
         }

         this.a.l = true;
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }
}
