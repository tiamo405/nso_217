package nso.effect;

import nso.graphics.SmallImage;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.util.Res;

public final class Arrow {
   public int a = 0;
   public int b;
   public int c;
   private int d;
   private int e;
   private int f;
   private int g;
   private int h;
   private int i;
   private Char j;
   private Arrowpaint k = null;
   private static byte[] l = new byte[]{0, 1, 2, 1, 0, 1, 2, 1, 0, 1, 2, 1, 0, 1, 2, 1, 0, 1, 2, 1, 0, 1, 2, 1, 0};
   private static int[] m = new int[]{0, 15, 37, 52, 75, 105, 127, 142, 165, 195, 217, 232, 255, 285, 307, 322, 345, 370};
   private static int[] n = new int[]{0, 0, 0, 7, 6, 6, 6, 2, 2, 3, 3, 4, 5, 5, 5, 1};

   public Arrow(Char var1, Arrowpaint var2) {
      this.j = var1;
      this.k = var2;
   }

   public final void update() {
      if (this.j.mobFocus != null || this.j.charFocus != null) {
         if (this.j.mobFocus != null) {
            this.d = this.j.mobFocus.x1;
            this.e = this.j.mobFocus.y1 - this.j.mobFocus.l / 4;
         } else if (this.j.charFocus != null) {
            this.d = this.j.charFocus.cx1;
            this.e = this.j.charFocus.cy1 - this.j.charFocus.bg / 4;
         }

         int var1 = this.d - this.b;
         int var2 = this.e - this.c;
         int var3 = 4;
         if (var1 + var2 < 60) {
            var3 = 3;
         } else if (var1 + var2 < 30) {
            var3 = 2;
         }

         if (this.b != this.d) {
            if (var1 > 0 && var1 < 5) {
               this.b = this.d;
            } else if (var1 < 0 && var1 > -5) {
               this.b = this.d;
            } else {
               this.f = this.d - this.b << 2;
               this.h = this.h + this.f;
               this.b = this.b + (this.h >> var3);
               this.h &= 15;
            }
         }

         if (this.c != this.e) {
            if (var2 > 0 && var2 < 5) {
               this.c = this.e;
            } else if (var2 < 0 && var2 > -5) {
               this.c = this.e;
            } else {
               this.g = this.e - this.c << 2;
               this.i = this.i + this.g;
               this.c = this.c + (this.i >> var3);
               this.i &= 15;
            }
         }

         var1 = 0;
         var2 = 0;
         var3 = 0;
         int var4 = 0;
         if (this.j.mobFocus != null) {
            var1 = this.d - this.j.mobFocus.k / 4;
            var3 = this.d + this.j.mobFocus.k / 4;
            var2 = this.e - this.j.mobFocus.l / 4;
            var4 = this.e + this.j.mobFocus.l / 4;
         } else if (this.j.charFocus != null) {
            var1 = this.d - this.j.charFocus.bf / 4;
            var3 = this.d + this.j.charFocus.bf / 4;
            var2 = this.e - this.j.charFocus.bg / 4;
            var4 = this.e + this.j.charFocus.bg / 4;
         }

         if (this.a > 0) {
            this.a--;
         }

         if (this.a != 0 && (this.b < var1 || this.b > var3 || this.c < var2 || this.c > var4)) {
            return;
         }
      }

      this.endMe();
   }

   private void endMe() {
      this.j.ew = null;
      this.b = this.c = this.d = this.e = this.f = this.g = this.h = this.i = 0;
      this.j.setAttack();
      if (this.j.bk) {
         this.j.saveLoadPreviousSkill();
      }
   }

   public final void paint(mGraphics var1) {
      int var2 = this.d - this.b;
      int var3 = this.e - this.c;
      int var4 = Res.angle(var2, -var3);
      int var5 = 0;

      for (int var6 = 0; var6 < m.length - 1; var6++) {
         if (var4 >= m[var6] && var4 <= m[var6 + 1]) {
            var5 = var6 >= 16 ? 0 : var6;
            break;
         }
      }

      try {
         SmallImage.drawSmallImage(var1, this.k.a[l[var5]], this.b, this.c, n[var5], 3);
      } catch (Exception var7) {
      }
   }
}
