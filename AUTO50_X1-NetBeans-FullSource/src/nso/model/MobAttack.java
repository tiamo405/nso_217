package nso.model;

import nso.screen.GameScr;
import nso.util.Res;

public final class MobAttack {
   private int a;
   private int b;
   private int c;
   private int d;
   private int e;
   private int f;
   private int g;
   private int h;
   private int i;
   private static int[] j = new int[]{4, 1, 4};

   public final void update() {
      if (this.i > 0 && this.i < 4) {
         this.a = this.a + this.c;
         this.b = this.b + this.d;
         this.d += 2;
         if (this.c < -2) {
            this.c++;
         }

         if (this.c > 2) {
            this.c--;
         }

         if (this.d == 6) {
            if (this.i == 2) {
               this.i = 0;
            } else {
               this.i = 4;
            }

            this.h = 11;
            this.c = Res.xetVX(Res.angle(this.f - this.a, this.g - this.b), this.h);
            this.d = Res.xetVY(Res.angle(this.f - this.a, this.g - this.b), this.h);
         }
      } else {
         Char var1 = null;
         var1 = (Char)GameScr.vCharInMap.elementAt(0);
         this.f = var1.cx1;
         this.g = var1.cy1 - var1.bi;
         this.a = this.a + this.c;
         this.b = this.b + this.d;
         this.h++;
         this.c = Res.xetVX(Res.angle(this.f - this.a, this.g - this.b), this.h);
         this.d = Res.xetVY(Res.angle(this.f - this.a, this.g - this.b), this.h);
         this.e++;
         if (this.e == j[0]) {
            this.e = 0;
         }

         if (this.a < this.f + var1.bh && this.a > this.f - var1.bh && this.b < this.g + var1.bi && this.b > this.g - var1.bi) {
            GameScr.vMobAttack.removeElement(this);
         }
      }
   }
}
