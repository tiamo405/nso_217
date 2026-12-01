package nso.util;

import java.util.Random;
import nso.app.GameCanvas;
import nso.graphics.mGraphics;

public final class Res {
   private static short[] a = new short[]{
      0,
      18,
      36,
      54,
      71,
      89,
      107,
      125,
      143,
      160,
      178,
      195,
      213,
      230,
      248,
      265,
      282,
      299,
      316,
      333,
      350,
      367,
      384,
      400,
      416,
      433,
      449,
      465,
      481,
      496,
      512,
      527,
      543,
      558,
      573,
      587,
      602,
      616,
      630,
      644,
      658,
      672,
      685,
      698,
      711,
      724,
      737,
      749,
      761,
      773,
      784,
      796,
      807,
      818,
      828,
      839,
      849,
      859,
      868,
      878,
      887,
      896,
      904,
      912,
      920,
      928,
      935,
      943,
      949,
      956,
      962,
      968,
      974,
      979,
      984,
      989,
      994,
      998,
      1002,
      1005,
      1008,
      1011,
      1014,
      1016,
      1018,
      1020,
      1022,
      1023,
      1023,
      1024,
      1024
   };
   private static short[] b;
   private static int[] c;
   private static Random d = new Random();

   public static void init() {
      b = new short[91];
      c = new int[91];

      for (int var0 = 0; var0 <= 90; var0++) {
         b[var0] = a[90 - var0];
         if (b[var0] == 0) {
            c[var0] = Integer.MAX_VALUE;
         } else {
            c[var0] = (a[var0] << 10) / b[var0];
         }
      }
   }

   public static final int sin(int var0) {
      if ((var0 = fixangle(var0)) >= 0 && var0 < 90) {
         return a[var0];
      } else if (var0 >= 90 && var0 < 180) {
         return a[180 - var0];
      } else {
         return var0 >= 180 && var0 < 270 ? -a[var0 - 180] : -a[360 - var0];
      }
   }

   public static final int cos(int var0) {
      if ((var0 = fixangle(var0)) >= 0 && var0 < 90) {
         return b[var0];
      } else if (var0 >= 90 && var0 < 180) {
         return -b[180 - var0];
      } else {
         return var0 >= 180 && var0 < 270 ? -b[var0 - 180] : b[360 - var0];
      }
   }

   public static final int angle(int var0, int var1) {
      if (var0 == 0) {
         return var1 > 0 ? 90 : 270;
      } else {
         int var2 = Math.abs((var1 << 10) / var0);
         int var3 = 0;

         while (var3 <= 90 && c[var3] < var2) {
            var3++;
         }

         if (var3 > 90) {
            var3 = 0;
         }

         if (var1 >= 0 && var0 < 0) {
            var3 = 180 - var3;
         }

         if (var1 < 0 && var0 < 0) {
            var3 += 180;
         }

         if (var1 < 0 && var0 >= 0) {
            var3 = 360 - var3;
         }

         return var3;
      }
   }

   public static final int fixangle(int var0) {
      if (var0 >= 360) {
         var0 -= 360;
      }

      if (var0 < 0) {
         var0 += 360;
      }

      return var0;
   }

   public static int xetVX(int var0, int var1) {
      return cos(fixangle(var0)) * var1 >> 10;
   }

   public static int xetVY(int var0, int var1) {
      return sin(fixangle(var0)) * var1 >> 10;
   }

   public static int random(int var0, int var1) {
      return var0 + d.nextInt(var1 - var0);
   }

   public static int distance(int var0, int var1, int var2, int var3) {
      int var4 = (var0 - var2) * (var0 - var2) + (var1 - var3) * (var1 - var3);
      if (var4 <= 0) {
         return 0;
      } else {
         int var5 = (var4 + 1) / 2;

         int var6;
         do {
            var6 = var5;
            var5 = var5 / 2 + var4 / (var5 * 2);
         } while (Math.abs(var6 - var5) > 1);

         return var5;
      }
   }

   public static int rnd(int var0) {
      return d.nextInt(var0);
   }

   public static int abs(int var0) {
      return var0 > 0 ? var0 : -var0;
   }

   public static void resetTrans(mGraphics var0) {
      var0.translate(-var0.getTranslateX(), -var0.getTranslateY());
      var0.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
   }

   public static String[] split(String var0, String var1, int var2) {
      int var3;
      String[] var4;
      if ((var3 = var0.indexOf(var1)) >= 0) {
         var4 = split(var0.substring(var3 + var1.length()), var1, var2 + 1);
      } else {
         var4 = new String[var2 + 1];
         var3 = var0.length();
      }

      var4[var2] = var0.substring(0, var3);
      return var4;
   }

   public static String getTimeCountDown(long var0, int var2) {
      long var3 = (var0 + var2 - System.currentTimeMillis()) / 1000L;
      if (var3 <= 0L) {
         return "";
      } else {
         long var5 = 0L;
         long var7 = 0L;
         long var9 = var3 / 60L;
         long var11 = var3;
         if (var3 >= 86400L) {
            var5 = var3 / 86400L;
            var7 = var3 % 86400L / 3600L;
         } else if (var3 >= 3600L) {
            var7 = var3 / 3600L;
            var9 = var3 % 3600L / 60L;
         } else if (var3 >= 60L) {
            var9 = var3 / 60L;
            var11 = var3 % 60L;
         }

         if (var5 > 0L) {
            return var7 < 1L ? var5 + "d" : (var7 < 10L ? var5 + "d0" + var7 + "h" : var5 + "d" + var7 + "h");
         } else if (var7 > 0L) {
            return var9 < 1L ? var7 + "h" : (var9 < 10L ? var7 + "h0" + var9 + "m" : var7 + "h" + var9 + "m");
         } else if (var9 > 0L) {
            return var11 < 10L ? var9 + "m0" + var11 + "s" : var9 + "m" + var11 + "s";
         } else {
            return var11 < 10L ? "0" + var11 + "s" : var11 + "s";
         }
      }
   }
}
