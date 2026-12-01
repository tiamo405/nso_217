package nso.effect;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.graphics.FrameImage;
import nso.graphics.mGraphics;
import nso.model.Position;
import nso.screen.GameScr;
import nso.ui.Scroll;
import nso.util.MyVector;
import nso.util.Res;

public final class AnimateEffect extends Effect2 {
   private static FrameImage e;
   private static FrameImage f;
   private static Image g = GameCanvas.loadImage("/u/tuyet.png");
   private static Image h = GameCanvas.loadImage("/u/cobay.png");
   private byte i = 0;
   private int j = 0;
   private MyVector k = new MyVector();

   public AnimateEffect(byte var1, boolean var2, int var3) {
      this.i = var1;
      this.j = var3;
      switch (var1) {
         case 1:
            var3 = 10;
            if (e == null) {
               e = new FrameImage(h, 16, 10);
            }
         case 2:
         default:
            break;
         case 3:
            if (f == null) {
               f = new FrameImage(g, 5, 5);
            }
      }

      for (int var4 = 0; var4 < var3; var4++) {
         Position var5 = null;
         var5 = new Position((GameScr.p - 20 + Res.rnd((GameCanvas.aa + 40) / 5) * 5) * 10, (GameScr.q - 20 + Res.rnd(GameCanvas.ab / 5) * 5) * 10);
         if (var1 == 3) {
            var5.d = Res.rnd(3);
         } else {
            var5.d = Res.rnd(4);
         }

         var5.f = 16 + (Res.rnd(3) << 2);
         var5.c = Res.random(-1, 1);
         var5.e = Res.rnd(var5.f);
         this.k.addElement(var5);
      }
   }

   @Override
   public final void paint(mGraphics var1) {
      var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
      var1.setClip(0, -200, GameCanvas.aa, 200 + GameCanvas.ab);
      switch (this.i) {
         case 1:
            AnimateEffect var4 = this;

            for (int var6 = 0; var6 < var4.j; var6++) {
               Position var7 = (Position)var4.k.elementAt(var6);
               e.drawFrame(var7.e / (var7.f / 4), var7.a / 10 - GameScr.p, var7.b / 10 - GameScr.q, 0, 3, var1);
            }

            return;
         case 3:
            for (int var2 = 0; var2 < this.j; var2++) {
               Position var3;
               if ((var3 = (Position)this.k.elementAt(var2)).d > 0) {
                  GameScr.gI();
                  if (Scroll.g == null) {
                     Scroll.g = new Scroll();
                  }

                  int var5 = Scroll.g.a * (2 - var3.d) * 20 / 120 - GameScr.p;
                  f.drawFrame(var3.d, var5 + var3.a / 10, var3.b / 10 - GameScr.q, 2, 0, var1);
               }
            }
         case 2:
      }
   }

   @Override
   public final void update() {
      switch (this.i) {
         case 1:
            AnimateEffect var7 = this;

            for (int var5 = 0; var5 < var7.j; var5++) {
               Position var6;
               (var6 = (Position)var7.k.elementAt(var5)).b += 10;
               var6.a = var6.a + var6.c * 10;
               var6.e++;
               if (var6.e >= var6.f) {
                  var6.e = 0;
               }

               if (var6.b / 10 > GameScr.q + GameCanvas.ab - (3 - var6.d) * 40
                  || var6.a / 10 < GameScr.p - GameCanvas.ac
                  || var6.a / 10 > GameScr.p + GameCanvas.aa + GameCanvas.ac) {
                  if (var6.b / 10 > 24) {
                     Res.rnd(4);
                  }

                  var7.rndPos(var6);
               }
            }

            return;
         case 3:
            AnimateEffect var3 = this;

            for (int var1 = 0; var1 < var3.j; var1++) {
               Position var2;
               Position var10000 = var2 = (Position)var3.k.elementAt(var1);
               var10000.b = var10000.b + (var2.d + 1) * 5;
               var2.a = var2.a + (var2.d + 1 << 1);
               if (var2.b / 10 > GameScr.q + GameCanvas.ab - (3 - var2.d) * 30) {
                  var3.rndPos(var2);
               }

               int var4 = GameScr.p * (2 - var2.d) * 20 / 120;
               if (var2.a / 10 + var4 < GameScr.p - 10) {
                  var2.a = var2.a + (GameCanvas.aa + 20) * 10;
               }

               if (var2.a / 10 + var4 > GameScr.p + GameCanvas.aa + 10) {
                  var2.a = var2.a - (GameCanvas.aa + 20) * 10;
               }
            }
         case 2:
      }
   }

   private void rndPos(Position var1) {
      var1.a = (GameScr.p - 20 + Res.rnd((GameCanvas.aa + 40) / 5) * 5) * 10;
      var1.b = (GameScr.q - GameCanvas.ad + Res.rnd(GameCanvas.ab / 5) * 5) * 10;
      if (this.i == 3) {
         var1.d = Res.rnd(3);
      } else {
         var1.d = Res.rnd(4);
      }
   }

   static {
      new Scroll();
   }
}
