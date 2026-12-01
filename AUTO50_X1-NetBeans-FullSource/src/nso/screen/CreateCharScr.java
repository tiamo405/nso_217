package nso.screen;

import nso.app.GameCanvas;
import nso.graphics.Paint;
import nso.graphics.Part;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.TField;
import nso.ui.mScreen;
import nso.world.StaticObj;

public final class CreateCharScr extends mScreen implements IActionListener {
   private static CreateCharScr h;
   private static TField i;
   private static int j;
   private static int k;
   private static int l;
   private static int[][] m = new int[][]{{11, 26, 27, 28}, {2, 23, 24, 25}};
   private static int[] n = new int[]{9, 0};
   private static int[] o = new int[]{10, 1};
   private Command1 p;
   private Command1 q;
   private int r = 0;

   public static CreateCharScr resetBg() {
      if (h == null) {
         h = new CreateCharScr();
      }

      return h;
   }

   public CreateCharScr() {
      if (GameCanvas.aa == 128) {
         GameScr.setPopupSize(128, 120);
         GameScr.fe = (GameCanvas.aa - 128) / 2;
         GameScr.fd = 0;
      } else {
         GameScr.setPopupSize(170, 190);
         GameScr.fe = (GameCanvas.aa - 170) / 2;
         GameScr.fd = (GameCanvas.ab - 220) / 2;
      }

      j = 1;
      (i = new TField()).k = TextGame.ea;
      i.c = 100;
      i.a = GameScr.fe + 45;
      i.a = GameScr.fe + GameScr.ff / 2 - i.c / 2;
      i.b = GameScr.fd + 62;
      if (GameCanvas.aa == 128) {
         i.c = 60;
      }

      i.d = 26;
      i.e = true;
      i.setIputType(0);
      j = 1;
      k = 0;
      super.b = new Command1(TextGame.dz, this, 8000, null);
      super.a = new Command1(TextGame.ee, this, 8001, null);
      this.p = new Command1("", this, 8002, null, GameScr.fe + GameScr.ff / 2 - mScreen.e / 2, GameScr.fd + 70 + 30);
      this.q = new Command1("", this, 8003, null, GameScr.fe + GameScr.ff / 2 - mScreen.e / 2, GameScr.fd + 70 + 70);
      super.c = i.l;
   }

   @Override
   public final void update() {
      j = GameCanvas.w % 2;
      k = GameCanvas.w % 4;
      super.update();
   }

   @Override
   public final void keyPress(int var1) {
      i.keyPress(var1);
   }

   @Override
   public final void loadSplashScr() {
      if (++GameScr.p > GameCanvas.aa * 3 + 100) {
         GameScr.p = 100;
      }

      if (GameCanvas.g && GameCanvas.aa >= 320) {
         if (super.a != null) {
            super.a.f = GameCanvas.aa / 2 - 160;
            super.a.g = GameCanvas.ab - 26;
         }

         if (super.b != null) {
            super.b.f = GameCanvas.aa / 2 - 35;
            super.b.g = GameCanvas.ab - 26;
         }

         if (super.c != null) {
            super.c.f = GameCanvas.aa / 2 + 88;
            super.c.g = GameCanvas.ab - 26;
         }
      }

      if (this.q != null) {
         this.q.updatePointer();
      }

      if (this.p != null) {
         this.p.updatePointer();
      }
   }

   @Override
   public final void updateKey() {
      if (GameCanvas.n[2] && --l < 0) {
         l = TextGame.it.length - 1;
      }

      if (GameCanvas.n[8] && ++l >= TextGame.it.length) {
         l = 0;
      }

      if (l == 0) {
         super.c = i.l;
         i.checkTimeUseData();
      }

      if (l == 1) {
         if (GameCanvas.n[4] && --j < 0) {
            j = TextGame.iu.length - 1;
         }

         if (GameCanvas.n[6] && ++j > TextGame.iu.length - 1) {
            j = 0;
         }

         super.c = null;
      }

      if (l == 2) {
         if (GameCanvas.n[4] && --k < 0) {
            k = TextGame.ff[0].length - 1;
         }

         if (GameCanvas.n[6] && ++k > TextGame.ff[0].length - 1) {
            k = 0;
         }
      }

      if (GameCanvas.r && GameCanvas.isPointerHoldIn(GameScr.fe + 5, GameScr.fd + 65, GameScr.ff - 5, mScreen.d)) {
         l = 0;
      }

      super.updateKey();
      GameCanvas.clearKeyHold();
      GameCanvas.clearKeyPressed();
   }

   @Override
   public final void paint(mGraphics var1) {
      byte var2 = 0;

      try {
         GameCanvas.paint(var1);
         boolean var3 = true;
         Paint.paintFrame(GameScr.fe, GameScr.fd, GameScr.ff, GameScr.fg, var1);
         byte var4 = 40;
         if (GameCanvas.aa == 128) {
            var4 = 20;
         }

         var3 = true;
         int var5 = m[j][k];
         int var6 = n[j];
         int var7 = o[j];
         var3 = true;
         Part var8 = GameScr.ac[var5];
         Part var9 = GameScr.ac[var6];
         Part var10 = GameScr.ac[var7];
         int var11 = GameCanvas.aa / 2;
         int var12 = GameScr.fd + 50;
         var3 = true;
         SmallImage.drawSmallImage(
            var1,
            var9.a[Char.ea[0][1][0]].a,
            var11 + Char.ea[0][1][1] + var9.a[Char.ea[0][1][0]].b,
            var12 - Char.ea[0][1][2] + var9.a[Char.ea[0][1][0]].c,
            0,
            0
         );
         SmallImage.drawSmallImage(
            var1,
            var10.a[Char.ea[0][2][0]].a,
            var11 + Char.ea[0][2][1] + var10.a[Char.ea[0][2][0]].b,
            var12 - Char.ea[0][2][2] + var10.a[Char.ea[0][2][0]].c,
            0,
            0
         );
         SmallImage.drawSmallImage(
            var1,
            var8.a[Char.ea[0][0][0]].a,
            var11 + Char.ea[0][0][1] + var8.a[Char.ea[0][0][0]].b,
            var12 - Char.ea[0][0][2] + var8.a[Char.ea[0][0][0]].c,
            0,
            0
         );
         var3 = true;
         if (!GameCanvas.g) {
            for (int var19 = 0; var19 < TextGame.it.length; var19++) {
               if (l == var19) {
                  var6 = var19 > 0 ? -5 : 0;
                  SmallImage.drawSmallImage(var1, 989, GameScr.fe + 10 + (GameCanvas.w % 7 > 3 ? 1 : 0), GameScr.fd + 76 + var19 * var4 + var6, 2, StaticObj.g);
                  SmallImage.drawSmallImage(
                     var1, 989, GameScr.fe + GameScr.ff - 15 - (GameCanvas.w % 7 > 3 ? 1 : 0), GameScr.fd + 76 + var19 * var4 + var6, 0, StaticObj.g
                  );
               }
            }
         }

         var3 = true;
         if (GameCanvas.g) {
            this.p.a = TextGame.iu[j];
            this.p.paint(var1);
            this.q.a = TextGame.ff[j][k];
            this.q.paint(var1);
         } else {
            Paint.paintFrameBorder(this.p.f, this.p.g, this.p.h, this.p.i, var1);
            if (l == 1) {
               var1.setColor(Paint.b);
               var1.fillRect(this.p.f, this.p.g, this.p.h, this.p.i);
               Paint.paintFrameBorder(this.p.f, this.p.g, this.p.h, this.p.i, var1);
            }

            Paint.paintFrameBorder(this.q.f, this.q.g, this.q.h, this.q.i, var1);
            if (l == 2) {
               var1.setColor(Paint.b);
               var1.fillRect(this.q.f, this.q.g, this.q.h, this.q.i);
               Paint.paintFrameBorder(this.q.f, this.q.g, this.q.h, this.q.i, var1);
            }

            mFont.e.drawString(var1, TextGame.iu[j], GameScr.fe + 85, GameScr.fd + 66 + var4 * 1, 2);
            mFont.e.drawString(var1, TextGame.ff[j][k], GameScr.fe + 85, GameScr.fd + 66 + var4 * 2, 2);
         }

         i.a = GameScr.fe + GameScr.ff / 2 - i.c / 2;
         i.b = GameScr.fd + 62;
         i.g = TextGame.ea;
         i.paint(var1);
         super.paint(var1);
         var1.setColor(0);
      } catch (Exception var13) {
         System.out.println("CreateCharScr.paint(): " + var2);
         var13.printStackTrace();
      }
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 8000:
            Service.gI().createChar(i.getTemplate(), j, m[j][k]);
            return;
         case 8001:
            if (SelectCharScr.loadIP().q) {
               GameCanvas.ag.update();
               return;
            }

            SelectCharScr.loadIP().update();
            return;
         case 8002:
            this.r = 1;
            l = 1;
            if (this.r == l && --j < 0) {
               j = TextGame.iu.length - 1;
               return;
            }
            break;
         case 8003:
            this.r = 2;
            l = 2;
            if (this.r == l && ++k > TextGame.ff[0].length - 1) {
               k = 0;
            }
      }
   }
}
