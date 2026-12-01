package nso.ui;

import nso.app.GameCanvas;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.world.TileMap;

public final class InfoDlg {
   public static boolean a;
   private static String d;
   private static String e;
   public static int b;
   public static boolean c;

   public static void show(String var0, String var1, int var2) {
      if (var0 != null) {
         a = true;
         d = var0;
         e = var1;
         b = var2;
      }
   }

   public static void showWait() {
      show(TextGame.y, (String)null, 5000);
      c = true;
   }

   public static void showWait(String var0) {
      show(var0, (String)null, 5000);
      c = true;
   }

   public static void paint(mGraphics var0) {
      String var1 = d;
      if (TileMap.mapName1 != null) {
         var1 = TileMap.mapName1;
      }

      if (a && (!c || b <= 4990) && !GameScr.co) {
         Paint.paintFrame(GameCanvas.ac - 64, 10, 128, 40, var0);
         if (c) {
            GameCanvas.paintShukiren(GameCanvas.ac - mFont.o.setColor(var1) / 2 - 10, 30, var0, false);
            mFont.o.drawString(var0, var1, GameCanvas.ac + 5, 23, 2);
         } else if (e != null) {
            mFont.o.drawString(var0, var1, GameCanvas.ac, 18, 2);
            mFont.i.drawString(var0, e, GameCanvas.ac, 32, 2);
         } else {
            mFont.o.drawString(var0, var1, GameCanvas.ac, 23, 2);
         }
      }
   }

   public static void hide() {
      d = "";
      e = null;
      c = false;
      b = 0;
      a = false;
   }
}
