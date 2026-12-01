package nso.effect;

import nso.app.GameCanvas;
import nso.graphics.mGraphics;
import nso.model.EPosition;
import nso.util.MyVector;
import nso.util.Res;

public final class Lightning extends Effect2 {
   private int[] e = new int[]{16579837, 11188220};
   private MyVector f = new MyVector();
   private MyVector[] g;
   private EPosition h;
   private long i = 0L;
   private boolean j = false;
   private boolean k = true;
   private int l = 0;
   private int m = 0;
   private int n = 0;
   private int o = 7;

   public static void addLight(MyVector var0, EPosition var1, boolean var2, int var3) {
      Lightning var4;
      (var4 = new Lightning()).e[1] = var3;

      for (int var6 = 0; var6 < var0.size(); var6++) {
         EPosition var5;
         if ((var5 = (EPosition)var0.elementAt(var6)) != null && (Res.abs(var5.a - var1.a) >= 100 || Res.abs(var5.b - var1.b) >= 50)) {
            var0.removeElementAt(var6);
         }
      }

      var4.setInfo(var0, var1, true);
      Effect2.a.addElement(var4);
   }

   private void setInfo(MyVector var1, EPosition var2, boolean var3) {
      if (var1.size() != 0) {
         this.j = var3;
         if (!var3) {
            MyVector var4 = var1;
            int var5 = var1.size();

            for (int var6 = 0; var6 < var5 - 1; var6++) {
               EPosition var7 = (EPosition)var4.elementAt(var6);

               for (int var8 = var6 + 1; var8 < var5; var8++) {
                  EPosition var9 = (EPosition)var4.elementAt(var8);
                  if (var7.a > var9.a) {
                     var4.setElementAt(var7, var8);
                     var4.setElementAt(var9, var6);
                     var7 = var9;
                  }
               }
            }
         }

         this.f = var1;
         this.h = var2;
         this.g = new MyVector[var1.size()];

         for (int var33 = 0; var33 < this.g.length; var33++) {
            this.g[var33] = new MyVector();
         }

         var2.c = -1;
         this.g[0].addElement(var2);
         int var34 = -1;

         for (int var10 = 0; var10 < var1.size(); var10++) {
            int var11 = var2.a;
            int var17 = var2.b;
            if (var3 && var34 != -1) {
               EPosition var15;
               var11 = (var15 = (EPosition)var1.elementAt(var34)).a;
               var17 = var15.b;
            }

            if (var3) {
               var34++;
            } else {
               MyVector var23 = var1;
               int var24 = 0;

               for (int var27 = 0; var27 < var23.size(); var27++) {
                  if (((EPosition)var23.elementAt(var27)).e == -1) {
                     var24++;
                  }
               }

               int var19;
               if (var24 != 0) {
                  var24 = Res.rnd(var24);
                  int var28 = 0;
                  int var18 = 0;

                  while (true) {
                     if (var18 >= var23.size()) {
                        var19 = -1;
                        break;
                     }

                     EPosition var20;
                     if ((var20 = (EPosition)var23.elementAt(var18)).e == -1) {
                        if (var24 == var28) {
                           var20.e = 0;
                           var19 = var18;
                           break;
                        }

                        var28++;
                     }

                     var18++;
                  }
               } else {
                  var19 = -1;
               }

               var34 = var19;
            }

            int var26 = this.g[var34].size() - 1;
            EPosition var46;
            int var45 = Res.angle((var46 = (EPosition)var1.elementAt(var34)).a - var11, -(var46.b - var17));
            int var31 = Res.rnd(15) + 10;
            int var12 = 0;
            boolean var47 = false;

            while (true) {
               int var16 = 0;
               if (var12 != 0) {
                  var16 = var45 - 5 + Res.rnd(10);
               }

               var16 = Res.fixangle(var16);
               int var13 = var31 * var12 * Res.cos(var16) >> 10;
               int var14 = -(var31 * var12 * Res.sin(var16)) >> 10;
               EPosition var21 = new EPosition(var11 + var13, var17 + var14, var26++);
               this.g[var34].addElement(var21);
               if (Res.distance(var11, var17, var11 + var13, var17 + var14) >= Res.distance(var11, var17, var46.a, var46.b) - 20) {
                  break;
               }

               var12++;
            }
         }

         for (int var35 = 0; var35 < this.g.length; var35++) {
            int var36 = this.g[var35].size();
            EPosition var44;
            (var44 = (EPosition)var1.elementAt(var35)).c = (byte)(this.g[var35].size() - 1);
            var44.e = -1;
            EPosition var40;
            (var40 = new EPosition(var44.a, var44.b, var44.c)).e = -1;
            this.g[var35].addElement(var40);

            for (int var29 = 1; var29 < var36; var29++) {
               EPosition var30 = (EPosition)this.g[var35].elementAt(var29);
               int var32 = Res.rnd(2);

               for (int var37 = 0; var37 < var32; var37++) {
                  int var42 = 180 + Res.rnd(180);
                  int var38;
                  int var39 = (var38 = 5 + Res.rnd(10)) * Res.cos(Res.fixangle(var42)) >> 10;
                  var42 = -(var38 * Res.sin(Res.fixangle(var42))) >> 10;
                  (var2 = new EPosition(var30.a + var39, var30.b + var42, var29)).e = 0;
                  this.g[var35].addElement(var2);
               }
            }
         }
      }
   }

   @Override
   public final void update() {
      if (this.h == null) {
         Effect2.b.addElement(this);
      } else {
         try {
            if (GameCanvas.w % 2 == 1) {
               this.h.c = -1;
               this.h.e = -1;

               for (int var1 = 0; var1 < this.f.size(); var1++) {
                  EPosition var2;
                  (var2 = (EPosition)this.f.elementAt(var1)).e = -1;
                  var2.c = -1;
               }

               if (this.j && this.k && this.f.size() > 1 && System.currentTimeMillis() / 10L - this.i > 30L) {
                  this.i = System.currentTimeMillis() / 10L;
                  this.h = (EPosition)this.f.elementAt(0);
                  this.f.removeElementAt(0);
               }

               this.setInfo(this.f, this.h, this.j);
               if (this.l > 3) {
                  this.o = 7;
                  Effect2.a.removeElement(this);
               }

               this.l++;
               return;
            }
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }
   }

   @Override
   public final void paint(mGraphics var1) {
      this.n = 0;
      this.m++;
      if (this.m >= 12) {
         this.m = 0;
      }

      if (this.g != null) {
         for (int var2 = 0; var2 < this.g.length; var2++) {
            for (int var3 = 0; var3 < this.g[var2].size(); var3++) {
               EPosition var4;
               if ((var4 = (EPosition)this.g[var2].elementAt(var3)).c >= 0 && var4.c < this.g[var2].size()) {
                  EPosition var5 = (EPosition)this.g[var2].elementAt(var4.c);
                  if (GameCanvas.isPaint(var4.a, var4.b) && GameCanvas.isPaint(var5.a, var5.b)) {
                     var1.setColor(this.e[0]);
                     var1.drawLine(var4.a, var4.b, var5.a, var5.b);
                     if (var4.e == -1) {
                        var1.setColor(this.e[1]);
                        var1.drawLine(var4.a - 1, var4.b, var5.a - 1, var5.b);
                        if (this.j && this.k) {
                           var1.drawLine(var4.a + 1, var4.b, var5.a + 1, var5.b);
                        }
                     }
                  }

                  if (this.j && this.k) {
                     this.n++;
                     if (this.n >= this.o) {
                        this.o += 7;
                        return;
                     }
                  }
               }
            }

            EPosition var6;
            (var6 = (EPosition)this.f.elementAt(var2)).d++;
            if (var6.d >= 12) {
               var6.d = 0;
            }
         }
      }
   }
}
