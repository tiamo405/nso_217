package nso.graphics;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.screen.GameScr;
import nso.ui.Command1;
import nso.ui.mScreen;
import nso.world.StaticObj;

public final class Paint {
   public static int a = 6562304;
   public static int b = 9581056;
   public static int c = 3937280;
   public static int d = 15224576;
   public static int e = 16777215;
   public static int f = 24;

   public Paint() {
      int[] var10000 = new int[]{15970400, -844109861, 2250052, 16374659, 15906669, 12931125, 3108954};
   }

   public static void paintCmdBar(mGraphics var0, Command1 var1, Command1 var2, Command1 var3) {
      mFont var4 = GameCanvas.g ? mFont.d : mFont.o;
      int var5 = GameCanvas.g ? 3 : 1;
      if (!GameCanvas.g) {
         if (var1 != null) {
            var4.drawString(var0, var1.a, 5, GameCanvas.ab - mScreen.f + 4 + var5, 0);
         }

         if (var2 != null) {
            var4.drawString(var0, var2.a, GameCanvas.ac, GameCanvas.ab - mScreen.f + 4 + var5, 2);
         }

         if (var3 != null) {
            if (var3.e != null) {
               var0.drawImage(var3.e, GameCanvas.aa - 5, GameCanvas.ab - 11, 10);
               return;
            }

            var4.drawString(var0, var3.a, GameCanvas.aa - 5, GameCanvas.ab - mScreen.f + 4 + var5, 1);
            return;
         }
      } else {
         if (var1 != null && var4.setColor(var1.a) > 0) {
            if (var1.f > 0 && var1.g > 0) {
               var1.paint(var0);
            } else {
               if (mScreen.g == 0) {
                  var0.drawImage(GameScr.eb, 1, GameCanvas.ab - mScreen.f + 1, 0);
               } else {
                  var0.drawImage(GameScr.ea, 1, GameCanvas.ab - mScreen.f + 1, 0);
               }

               var4.drawString(var0, var1.a, 35, GameCanvas.ab - mScreen.f + 4 + var5, 2);
            }
         }

         if (var2 != null && var4.setColor(var2.a) > 0) {
            if (var2.f > 0 && var2.g > 0) {
               var2.paint(var0);
            } else {
               if (mScreen.g == 1) {
                  var0.drawImage(GameScr.eb, GameCanvas.ac - 35, GameCanvas.ab - mScreen.f + 1, 0);
               } else {
                  var0.drawImage(GameScr.ea, GameCanvas.ac - 35, GameCanvas.ab - mScreen.f + 1, 0);
               }

               var4.drawString(var0, var2.a, GameCanvas.ac, GameCanvas.ab - mScreen.f + 4 + var5, 2);
            }
         }

         if (var3 != null && var4.setColor(var3.a) > 0) {
            if (var3.f > 0 && var3.g > 0) {
               var3.paint(var0);
               return;
            }

            if (mScreen.g == 2) {
               var0.drawImage(GameScr.eb, GameCanvas.aa - 71, GameCanvas.ab - mScreen.f + 1, 0);
            } else {
               var0.drawImage(GameScr.ea, GameCanvas.aa - 71, GameCanvas.ab - mScreen.f + 1, 0);
            }

            var4.drawString(var0, var3.a, GameCanvas.aa - 35, GameCanvas.ab - mScreen.f + 4 + var5, 2);
         }
      }
   }

   public static void paintfillDefaultBg(mGraphics var0) {
      if (!GameCanvas.g) {
         var0.setColor(0);
         var0.fillRect(0, GameCanvas.ab - f, GameCanvas.aa, f + 1);
         var0.setColor(8947848);
         var0.fillRect(0, GameCanvas.ab - (f - 1), GameCanvas.aa, 1);
      }
   }

   public static void paintInputTf(mGraphics var0, boolean var1, int var2, int var3, int var4, int var5, int var6, int var7, String var8) {
      var0.setColor(0);
      if (var1) {
         var0.drawRegion(GameScr.dy, 0, 81, 29, 27, 0, var2, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 135, 29, 27, 0, var2 + var4 - 29, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 108, 29, 27, 0, var2 + var4 - 58, var3, 0);

         for (int var9 = 0; var9 < (var4 - 58) / 29; var9++) {
            var0.drawRegion(GameScr.dy, 0, 108, 29, 27, 0, var2 + 29 + var9 * 29, var3, 0);
         }
      } else {
         var0.drawRegion(GameScr.dy, 0, 0, 29, 27, 0, var2, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 54, 29, 27, 0, var2 + var4 - 29, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 27, 29, 27, 0, var2 + var4 - 58, var3, 0);

         for (int var10 = 0; var10 < (var4 - 58) / 29; var10++) {
            var0.drawRegion(GameScr.dy, 0, 27, 29, 27, 0, var2 + 29 + var10 * 29, var3, 0);
         }
      }

      var0.setClip(var2 + 3, var3 + 1, var4 - 4, var5 - 4);
      mFont.o.drawString(var0, var8, var6, var7, 0);
   }

   public static void paintInputTf_new(mGraphics var0, boolean var1, int var2, int var3, int var4, int var5, int var6, String var7) {
      var0.setColor(0);
      if (var1) {
         var0.drawRegion(GameScr.dy, 0, 81, 29, 27, 0, var2, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 135, 29, 27, 0, var2 + var4 - 29, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 108, 29, 27, 0, var2 + var4 - 58, var3, 0);

         for (int var8 = 0; var8 < (var4 - 58) / 29; var8++) {
            var0.drawRegion(GameScr.dy, 0, 108, 29, 27, 0, var2 + 29 + var8 * 29, var3, 0);
         }
      } else {
         var0.drawRegion(GameScr.dy, 0, 0, 29, 27, 0, var2, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 54, 29, 27, 0, var2 + var4 - 29, var3, 0);
         var0.drawRegion(GameScr.dy, 0, 27, 29, 27, 0, var2 + var4 - 58, var3, 0);

         for (int var9 = 0; var9 < (var4 - 58) / 29; var9++) {
            var0.drawRegion(GameScr.dy, 0, 27, 29, 27, 0, var2 + 29 + var9 * 29, var3, 0);
         }
      }

      mFont.o.drawString(var0, var7, var5, var6, 0);
   }

   public final void paintInputDlg(mGraphics var1, int var2, int var3, int var4, int var5, String[] var6, Image var7) {
      if (var7 == null) {
         paintFrame(var2, var3, var4, var5, var1);
         int var8 = var3 + 20 - mFont.o.getHeight();
         var3 = 0;

         for (int var11 = var8; var3 < var6.length; var11 += mFont.o.getHeight()) {
            mFont.o.drawString(var1, var6[var3], var2 + var4 / 2, var11, 2);
            var3++;
         }
      } else {
         paintFrame(var2, var3 - var7.getHeight(), var4, var5 + var7.getHeight(), var1);
         var1.drawImage(var7, var2 + var4 / 2, var3 + var5 / 2 - 4, 33);
         int var12 = var3 + 20 - mFont.o.getHeight();
         var3 = 0;

         for (int var13 = var12; var3 < var6.length; var13 += mFont.o.getHeight()) {
            mFont.o.drawString(var1, var6[var3], var2 + var4 / 2, var13 - var7.getHeight(), 2);
            var3++;
         }
      }
   }

   public static void paintFrame(int var0, int var1, int var2, int var3, mGraphics var4) {
      var4.setColor(a);
      var4.fillRect(var0, var1, var2, var3);
      var4.setColor(0);
      var4.drawRect(var0 - 2, var1 - 2, var2 + 3, var3 + 3);
      var4.setColor(13948116);
      var4.drawRect(var0 - 1, var1 - 1, var2 + 1, var3 + 1);
      var4.setColor(5720393);
      var4.drawRect(var0, var1, var2 - 1, var3 - 1);
      if (GameCanvas.g) {
         var4.drawImage(GameCanvas.aq[0], var0 - 4, var1 - 3, 20);
         var4.drawRegion(GameCanvas.aq[0], 0, 0, GameCanvas.ar, GameCanvas.as, 2, var0 + var2 + 4, var1 - 3, StaticObj.c);
         var4.drawRegion(GameCanvas.aq[0], 0, 0, GameCanvas.ar, GameCanvas.as, 1, var0 - 4, var1 + var3 + 3, StaticObj.e);
         var4.drawRegion(GameCanvas.aq[0], 0, 0, GameCanvas.ar, GameCanvas.as, 3, var0 + var2 + 4, var1 + var3 + 3, StaticObj.f);
         var4.drawImage(GameCanvas.aq[1], var0 + var2 / 2, var1 - 4, StaticObj.a);
      }
   }

   public static void paintFrameBorder(int var0, int var1, int var2, int var3, mGraphics var4) {
      var4.setColor(0);
      var4.drawRect(var0 - 2, var1 - 2, var2 + 3, var3 + 3);
      var4.setColor(13948116);
      var4.drawRect(var0 - 1, var1 - 1, var2 + 1, var3 + 1);
      var4.setColor(5720393);
      var4.drawRect(var0, var1, var2 - 1, var3 - 1);
      if (GameCanvas.g) {
         var4.drawImage(GameCanvas.aq[0], var0 - 4, var1 - 3, 20);
         var4.drawRegion(GameCanvas.aq[0], 0, 0, GameCanvas.ar, GameCanvas.as, 2, var0 + var2 + 4, var1 - 3, StaticObj.c);
         var4.drawRegion(GameCanvas.aq[0], 0, 0, GameCanvas.ar, GameCanvas.as, 1, var0 - 4, var1 + var3 + 3, StaticObj.e);
         var4.drawRegion(GameCanvas.aq[0], 0, 0, GameCanvas.ar, GameCanvas.as, 3, var0 + var2 + 4, var1 + var3 + 3, StaticObj.f);
         var4.drawImage(GameCanvas.aq[1], var0 + var2 / 2, var1 - 4, StaticObj.a);
      }
   }

   public static void paintCheckPass(int var0, int var1, int var2, int var3, mGraphics var4) {
      var4.setColor(a);
      var4.fillRect(var0, var1, var2, var3);
   }

   public static void paintLineRoom(int var0, int var1, int var2, int var3, mGraphics var4) {
      var4.setColor(b);
      var4.fillRect(var0, var1, var2, var3);
   }
}
