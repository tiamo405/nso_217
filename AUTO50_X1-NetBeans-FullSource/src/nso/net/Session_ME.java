package nso.net;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import javax.microedition.io.SocketConnection;
import nso.GameMidlet;
import nso.auto.Code;
import nso.license.LicenseGuard;
import nso.protocol.Controller;
import nso.util.MyVector;

public final class Session_ME {
   protected static Session_ME a = new Session_ME();
   public static volatile long socketPermit;
   private DataOutputStream q;
   public DataInputStream c;
   public Controller d;
   public SocketConnection e;
   public boolean f;
   public boolean g;
   public static boolean disconnectedByTimeout;
   private final Sender r = new Sender(this);
   public Thread h;
   public Thread i;
   public Thread l1;
   public Thread l2;
   public int j;
   public int k;
   boolean l;
   public byte[] m = null;
   private byte s;
   private byte t;
   long n;
   private MyVector u;

   public static Session_ME gI() {
      return a;
   }

   static void beginConnectAttempt() {
      disconnectedByTimeout = false;
   }

   public final boolean isConnected() {
      return this.f;
   }

   public final void setHandler(Controller var1) {
      this.d = var1;
   }

   public final void connect(String var1) {
      LicenseGuard var2 = LicenseGuard.instance;
      if (var2 != null && var2.isValidForConnect()) {
         if (LicenseGuard.outcomeLatch != 0) {
            long var3 = socketPermit;
            if (var3 != 0L && (var3 == LicenseGuard.grantSocket || var3 == LicenseGuard.grantSocketPrev)) {
               System.out.println("connect to " + var1 + ":" + GameMidlet.h);
               if (!this.f && !this.g) {
                  this.l = false;
                  this.e = null;
                  this.h = new Thread(new ConnectThread(this, var1));
                  SmsUtil.startConnectThread();
               }
            }
         }
      }
   }

   public final void sendMessage(Message var1) {
      this.r.a.u.addElement(var1);
   }

   private synchronized void doSendMessage(Message var1) {
      byte[] var2 = var1.getData();

      try {
         if (this.l) {
            byte var3 = this.readKey(var1.command);
            this.q.writeByte(var3);
         } else {
            this.q.writeByte(var1.command);
         }

         new StringBuffer("cmd send ---> ").append(var1.command).toString();
         if (var2 == null) {
            this.q.writeShort(0);
            this.j += 5;
         } else {
            int var6 = var2.length;
            if (var1.command != -31 && this.l) {
               byte var4 = this.readKey((byte)(var6 >> 8));
               this.q.writeByte(var4);
               var4 = this.readKey((byte)var6);
               this.q.writeByte(var4);
            } else {
               this.q.writeShort(var6);
            }

            if (this.l) {
               for (int var8 = 0; var8 < var2.length; var8++) {
                  var2[var8] = this.readKey(var2[var8]);
               }
            }

            this.q.write(var2);
            this.j += 5 + var2.length;
         }

         this.q.flush();
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   private byte readKey(byte var1) {
      byte[] var2 = this.m;
      byte var3 = this.t;
      this.t = (byte)(var3 + 1);
      var1 = (byte)(var2[var3] & 255 ^ var1 & 255);
      if (this.t >= this.m.length) {
         this.t = (byte)(this.t % this.m.length);
      }

      return var1;
   }

   public final void close() {
      Code.get_code.stop();
      this.cleanNetwork();
   }

   private void cleanNetwork() {
      this.m = null;
      this.s = 0;
      this.t = 0;
      this.l = false;
      this.f = false;
      this.g = false;
      this.u.removeAllElements();

      try {
         if (this.e != null) {
            this.e.close();
            this.e = null;
         }

         if (this.q != null) {
            this.q.close();
            this.q = null;
         }

         if (this.c != null) {
            this.c.close();
            this.c = null;
         }

         if (this.l1 != null) {
            if (this.l1.isAlive()) {
               this.l1.interrupt();
            }

            this.l1 = null;
         }

         if (this.l2 != null) {
            if (this.l2.isAlive()) {
               this.l2.interrupt();
            }

            this.l2 = null;
         }

         if (this.h != null) {
            if (this.h.isAlive()) {
               this.h.interrupt();
            }

            this.h = null;
         }

         if (this.i != null) {
            if (this.i.isAlive()) {
               this.i.interrupt();
            }

            this.i = null;
         }

         System.gc();
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   static void setOut(Session_ME var0, DataOutputStream var1) {
      var0.q = var1;
   }

   static Sender getSender(Session_ME var0) {
      return var0.r;
   }

   static void callDoSendMessage(Session_ME var0, Message var1) {
      var0.doSendMessage(var1);
   }

   static void setSendQueue(Session_ME var0, MyVector var1) {
      var0.u = var1;
   }

   static MyVector getSendQueue(Session_ME var0) {
      return var0.u;
   }

   static void callCleanNetwork(Session_ME var0) {
      var0.cleanNetwork();
   }

   static byte writeKey(Session_ME var0, byte var1) {
      byte[] var2 = var0.m;
      byte var3 = var0.s;
      var0.s = (byte)(var3 + 1);
      var1 = (byte)(var2[var3] & 255 ^ var1 & 255);
      if (var0.s >= var0.m.length) {
         var0.s = (byte)(var0.s % var0.m.length);
      }

      return var1;
   }
}
