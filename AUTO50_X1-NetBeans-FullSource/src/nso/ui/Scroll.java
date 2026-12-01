package nso.ui;

import nso.app.GameCanvas;
import nso.graphics.mGraphics;
import nso.util.Res;

public final class Scroll {
   private int i;
   private int j;
   public int a;
   public int b;
   private int k;
   private int l;
   private int m;
   private int n;
   public int c;
   public int d;
   public int e;
   public int f;
   private int o;
   private int p;
   public static Scroll g;
   private int q;
   private int r;
   private int[] s = new int[3];
   private boolean t;
   private boolean u;
   private int v;
   private int w;
   public int h;
   private int x;
   private boolean y = true;

   public final void clear() {
      this.i = 0;
      this.j = 0;
      this.a = 0;
      this.b = 0;
      this.k = 0;
      this.l = 0;
      this.m = 0;
      this.n = 0;
      this.o = 0;
      this.p = 0;
      this.e = 0;
      this.f = 0;
   }

   public final void setClip(mGraphics var1, int var2, int var3, int var4, int var5) {
      var1.setClip(var2, var3, var4, var5 - 1);
      var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
      var1.translate(-this.a, -this.b);
   }

   public final void setClip(mGraphics var1) {
      var1.setClip(this.c, this.d, this.e, this.f - 1);
      var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
      var1.translate(-this.a, -this.b);
   }

   public final ScrollResult updateKeyScrollUpDown() {
      if (this.y) {
         Scroll var27 = this;
         int var9 = this.c;
         int var12 = this.d;
         int var17 = this.e;
         int var23 = this.f;
         if (GameCanvas.p) {
            if (!this.t && GameCanvas.isPointer(var9, var12, var17, var23)) {
               for (int var20 = 0; var20 < var27.s.length; var20++) {
                  var27.s[0] = GameCanvas.t;
               }

               var27.r = GameCanvas.t;
               var27.t = true;
               var27.w = -1;
               var27.u = var27.v != 0;
               var27.v = 0;
            } else if (this.t) {
               this.q++;
               if (this.q > 5 && this.r == GameCanvas.t && !this.u) {
                  this.r = -1000;
                  if (this.x > 1) {
                     var17 = (this.j + GameCanvas.t - var12) / this.h;
                     var23 = (this.i + GameCanvas.s - var9) / this.h;
                     this.w = var17 * this.x + var23;
                  } else {
                     this.w = (this.j + GameCanvas.t - var12) / this.h;
                  }
               }

               if ((var17 = GameCanvas.t - this.s[0]) != 0 && this.w != -1) {
                  this.w = -1;
               }

               for (int var25 = this.s.length - 1; var25 > 0; var25--) {
                  var27.s[var25] = var27.s[var25 - 1];
               }

               var27.s[0] = GameCanvas.t;
               var27.j -= var17;
               if (var27.j < 0) {
                  var27.j = 0;
               }

               if (var27.j > var27.p) {
                  var27.j = var27.p;
               }

               if (var27.b < 0 || var27.b > var27.p) {
                  var17 /= 2;
               }

               var27.b -= var17;
            }
         }

         boolean var29 = false;
         if (GameCanvas.r && var27.t) {
            var23 = GameCanvas.t - var27.s[0];
            GameCanvas.r = false;
            if (Res.abs(var23) < 20 && Res.abs(GameCanvas.t - var27.r) < 20 && !var27.u) {
               var27.v = 0;
               var27.j = var27.b;
               var27.r = -1000;
               if (var27.x > 1) {
                  var12 = (var27.j + GameCanvas.t - var12) / var27.h;
                  var9 = (var27.i + GameCanvas.s - var9) / var27.h;
                  var27.w = var12 * var27.x + var9;
               } else {
                  var27.w = (var27.j + GameCanvas.t - var12) / var27.h;
               }

               var27.q = 0;
               var29 = true;
            } else if (var27.w != -1 && var27.q > 5) {
               var27.q = 0;
               var29 = true;
            } else if (var27.w == -1 && !var27.u) {
               if (var27.b < 0) {
                  var27.j = 0;
               } else if (var27.b > var27.p) {
                  var27.j = var27.p;
               } else {
                  byte var28;
                  if ((var12 = GameCanvas.t - var27.s[0] + (var27.s[0] - var27.s[1]) + (var27.s[1] - var27.s[2])) > 10) {
                     var28 = 10;
                  } else if (var12 < -10) {
                     var28 = -10;
                  } else {
                     var28 = 0;
                  }

                  var27.v = -var28 * 100;
               }
            }

            var27.t = false;
            var27.q = 0;
            GameCanvas.r = false;
         }

         ScrollResult var30;
         (var30 = new ScrollResult()).b = var27.w;
         var30.c = var29;
         var30.a = var27.t;
         return var30;
      } else {
         Scroll var5 = this;
         int var1 = this.c;
         int var2 = this.d;
         int var3 = this.e;
         int var4 = this.f;
         if (GameCanvas.p) {
            if (!this.t && GameCanvas.isPointer(var1, var2, var3, var4)) {
               for (int var16 = 0; var16 < var5.s.length; var16++) {
                  var5.s[0] = GameCanvas.s;
               }

               var5.r = GameCanvas.s;
               var5.t = true;
               var5.w = -1;
               var5.u = var5.v != 0;
               var5.v = 0;
            } else if (this.t) {
               this.q++;
               if (this.q > 5 && this.r == GameCanvas.s && !this.u) {
                  this.r = -1000;
                  this.w = (this.i + GameCanvas.s - var1) / this.h;
               }

               if ((var3 = GameCanvas.s - this.s[0]) != 0 && this.w != -1) {
                  this.w = -1;
               }

               for (int var21 = this.s.length - 1; var21 > 0; var21--) {
                  var5.s[var21] = var5.s[var21 - 1];
               }

               var5.s[0] = GameCanvas.s;
               var5.i -= var3;
               if (var5.i < 0) {
                  var5.i = 0;
               }

               if (var5.i > var5.o) {
                  var5.i = var5.o;
               }

               if (var5.a < 0 || var5.a > var5.o) {
                  var3 /= 2;
               }

               var5.a -= var3;
            }
         }

         boolean var7 = false;
         if (GameCanvas.r && var5.t) {
            var4 = GameCanvas.s - var5.s[0];
            GameCanvas.r = false;
            if (Res.abs(var4) < 20 && Res.abs(GameCanvas.s - var5.r) < 20 && !var5.u) {
               var5.v = 0;
               var5.i = var5.a;
               var5.r = -1000;
               var5.w = (var5.i + GameCanvas.s - var1) / var5.h;
               var5.q = 0;
               var7 = true;
            } else if (var5.w != -1 && var5.q > 5) {
               var5.q = 0;
               var7 = true;
            } else if (var5.w == -1 && !var5.u) {
               if (var5.a < 0) {
                  var5.i = 0;
               } else if (var5.a > var5.o) {
                  var5.i = var5.o;
               } else {
                  byte var6;
                  if ((var2 = GameCanvas.s - var5.s[0] + (var5.s[0] - var5.s[1]) + (var5.s[1] - var5.s[2])) > 10) {
                     var6 = 10;
                  } else if (var2 < -10) {
                     var6 = -10;
                  } else {
                     var6 = 0;
                  }

                  var5.v = -var6 * 100;
               }
            }

            var5.t = false;
            var5.q = 0;
            GameCanvas.r = false;
         }

         ScrollResult var8;
         (var8 = new ScrollResult()).b = var5.w;
         var8.c = var7;
         var8.a = var5.t;
         return var8;
      }
   }

   public final void updatecm() {
      if (this.v != 0 && !this.t) {
         if (this.y) {
            this.j = this.j + this.v / 100;
            if (this.j < 0) {
               this.j = 0;
            } else if (this.j > this.p) {
               this.j = this.p;
            } else {
               this.b = this.j;
            }
         } else {
            this.i = this.i + this.v / 100;
            if (this.i < 0) {
               this.i = 0;
            } else if (this.i > this.o) {
               this.i = this.o;
            } else {
               this.a = this.i;
            }
         }

         this.v = this.v * 9 / 10;
         if (this.v < 100 && this.v > -100) {
            this.v = 0;
         }
      }

      if (this.a != this.i && !this.t) {
         this.k = this.i - this.a << 2;
         this.m = this.m + this.k;
         this.a = this.a + (this.m >> 4);
         this.m &= 15;
      }

      if (this.b != this.j && !this.t) {
         this.l = this.j - this.b << 2;
         this.n = this.n + this.l;
         this.b = this.b + (this.n >> 4);
         this.n &= 15;
      }
   }

   public final void setStyle(int var1, int var2, int var3, int var4, int var5, int var6, boolean var7, int var8) {
      this.c = var3;
      this.d = var4;
      this.h = var2;
      this.e = var5;
      this.f = var6;
      this.y = var7;
      this.x = var8;
      if (var7) {
         this.p = var1 * var2 - var6;
      } else {
         this.o = var1 * var2 - var5;
      }

      if (this.p < 0) {
         this.p = 0;
      }

      if (this.o < 0) {
         this.o = 0;
      }
   }

   public final void moveTo(int var1) {
      if (this.y) {
         var1 -= (this.f - this.h) / 2;
         this.j = var1;
         if (this.j < 0) {
            this.j = 0;
         }

         if (this.j > this.p) {
            this.j = this.p;
            return;
         }
      } else {
         var1 -= (this.e - this.h) / 2;
         this.i = var1;
         if (this.i < 0) {
            this.i = 0;
         }

         if (this.i > this.o) {
            this.i = this.o;
         }
      }
   }
}
