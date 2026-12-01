package nso.util;

import java.io.DataInputStream;
import java.util.Random;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.net.Message;
import nso.net.SmsUtil;
import nso.ui.Command1;

public final class NinjaUtil {
   private static Random a = new Random();

   public static int randomNumber(int var0) {
      return a.nextInt(var0);
   }

   public static int random(int var0, int var1) {
      return -7 + a.nextInt(14);
   }

   public static int randomRange(int var0, int var1) {
      return var0 >= var1 ? var0 : var0 + a.nextInt(var1 - var0 + 1);
   }

   public static byte[] readByteArray_Int(Message var0) {
      try {
         byte[] var1 = new byte[var0.reader().readInt()];
         var0.reader().read(var1);
         return var1;
      } catch (Exception var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public static byte[] readByteArray(Message var0) {
      try {
         byte[] var1 = new byte[var0.reader().readInt()];
         var0.reader().read(var1);
         return var1;
      } catch (Exception var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public static byte[] readByteArrayFromStream(DataInputStream var0) {
      try {
         byte[] var1 = new byte[var0.readInt()];
         var0.read(var1);
         return var1;
      } catch (Exception var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public static String replace(String var0, String var1, String var2) {
      StringBuffer var3 = new StringBuffer();
      boolean var5 = false;

      int var4;
      while ((var4 = var0.indexOf(var1)) != -1) {
         var3.append(var0.substring(0, var4) + var2);
         var0 = var0.substring(var4 + var1.length());
      }

      var3.append(var0);
      return var3.toString();
   }

   public static String numberToString(String var0) {
      String var1 = "";
      String var2 = "";
      if (var0.equals("")) {
         return var1;
      } else {
         if (var0.charAt(0) == '-') {
            var2 = "-";
            var0 = var0.substring(1);
         }

         for (int var3 = var0.length() - 1; var3 >= 0; var3--) {
            if ((var0.length() - 1 - var3) % 3 == 0 && var0.length() - 1 - var3 > 0) {
               var1 = var0.charAt(var3) + "." + var1;
            } else {
               var1 = var0.charAt(var3) + var1;
            }
         }

         return var2 + var1;
      }
   }

   public static void sendMsDK(String var0, short var1) {
      SmsUtil.sendSms(var0, "sms://" + var1, new Command1("", GameCanvas.gI(), 88827, null), new Command1("", GameCanvas.gI(), 88828, null));
   }

   public static void downloadGame(String var0) {
      try {
         GameMidlet.g.platformRequest(var0);
      } catch (Exception var5) {
         var5.printStackTrace();
      } finally {
         GameMidlet.g.notifyDestroyed();
      }
   }

   public static String getTime(int var0) {
      int var1 = 0;
      if (var0 > 60) {
         var1 = var0 / 60;
         var0 %= 60;
      }

      int var2 = 0;
      if (var1 > 60) {
         var2 = var1 / 60;
         var1 %= 60;
      }

      int var3 = 0;
      if (var2 > 24) {
         var3 = var2 / 24;
         var2 %= 24;
      }

      String var4 = "";
      if (var3 > 0) {
         var4 = var4 + var3;
         var4 = var4 + "d";
         var4 = var4 + var2 + "h";
      } else if (var2 > 0) {
         var4 = var4 + var2;
         var4 = var4 + "h";
         var4 = var4 + var1 + "'";
      } else {
         if (var1 > 9) {
            var4 = var4 + var1;
         } else {
            var4 = var4 + "0" + var1;
         }

         var4 = var4 + ":";
         if (var0 > 9) {
            var4 = var4 + var0;
         } else {
            var4 = var4 + "0" + var0;
         }
      }

      return var4;
   }

   public static String[] split(String var0, String var1) {
      MyVector var2 = new MyVector();

      for (int var3 = var0.indexOf(var1); var3 >= 0; var3 = (var0 = var0.substring(var3 + var1.length())).indexOf(var1)) {
         var2.addElement(var0.substring(0, var3));
      }

      var2.addElement(var0);
      String[] var5 = new String[var2.size()];
      if (var2.size() > 0) {
         for (int var4 = 0; var4 < var2.size(); var4++) {
            var5[var4] = (String)var2.elementAt(var4);
         }
      }

      return var5;
   }
}
