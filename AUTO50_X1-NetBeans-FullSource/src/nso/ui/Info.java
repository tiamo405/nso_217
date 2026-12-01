package nso.ui;

import nso.app.GameCanvas;
import nso.chat.ChatManager;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.util.MyVector;

public final class Info {
   private static MyVector b = new MyVector();
   private static InfoItem c;
   private static int d = 5;
   private static int e;
   private static int f;
   private static int g;
   private static int h = 2;
   public static int a = 15;

   public static void paint(mGraphics var0) {
      int var1 = GameCanvas.av ? 16 : 0;
      int var2 = GameCanvas.aa;
      if (c != null) {
         var0.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
         if (!GameCanvas.g) {
            Paint.paintFrame(-6, var1 - 4, var2 + 10, a + 8, var0);
         } else {
            var0.setColor(0);
            var0.fillRect(0, var1, var2, a);
         }

         var0.setClip(0, var1, var2, a + 5);
         c.b.drawString(var0, c.a, f, var1 + 5, 0);
      }
   }

   public static void update() {
      if (GameCanvas.g) {
         a = 20;
      }

      if (d == 0) {
         if ((f = f + (h - f) / 3) - h < 3) {
            f = h + 2;
            d = 2;
            e = 0;
            return;
         }
      } else if (d == 2) {
         if (++e > c.c) {
            d = 3;
            e = 0;
            return;
         }
      } else if (d == 3) {
         if (f + g < h + GameCanvas.aa - 160) {
            f -= 6;
         } else {
            f -= 2;
         }

         if (f + g < h) {
            d = 4;
            e = 0;
            return;
         }
      } else if (d == 4) {
         if (++e > 10) {
            d = 5;
            e = 0;
            return;
         }
      } else if (d == 5) {
         if (b.size() > 0) {
            InfoItem var0 = (InfoItem)b.firstElement();
            b.removeElementAt(0);
            if (c != null && var0.a.equals(c.a)) {
               return;
            }

            c = var0;
            g = var0.b.setColor(c.a);
            e = 0;
            d = 0;
            f = GameCanvas.aa;
            return;
         }

         c = null;
         if (GameCanvas.g) {
            a = 0;
         }
      }
   }

   public static void clear() {
      b.removeAllElements();
      c = null;
      d = 5;
      e = 0;
   }

   public static void addInfo(String var0, int var1, mFont var2) {
      if (!ChatManager.shouldBlockNotify(var0)) {
         String var3 = var0;
         boolean var4;
         if (c != null && c.a != null && var0.equals(c.a)) {
            var4 = true;
         } else if (b.size() > 0 && var0.equals(((InfoItem)b.lastElement()).a)) {
            var4 = true;
         } else {
            label101: {
               if (var0.length() >= 8) {
                  if (c != null && c.a != null && d < 3 && c.a.length() >= 8) {
                     String var5 = var0.substring(0, 8);
                     String var6 = c.a.substring(0, 8);
                     if (var5.equals(var6)) {
                        int var13 = 7;

                        while (var13 < var3.length() && var13 < c.a.length() && var3.charAt(var13) == c.a.charAt(var13)) {
                           var13++;
                        }

                        var6 = var3.substring(var13, var3.length());
                        InfoItem var14 = c;
                        var14.a = var14.a + ", " + var6;
                        d = 2;
                        e = 0;
                        var4 = true;
                        break label101;
                     }
                  }

                  String var10;
                  if (b.size() > 0 && (var10 = ((InfoItem)b.lastElement()).a).length() >= 8) {
                     String var11 = var0.substring(0, 8);
                     String var7 = var10.substring(0, 8);
                     if (var11.equals(var7)) {
                        int var8 = 7;

                        while (var8 < var3.length() && var8 < var10.length() && var3.charAt(var8) == var10.charAt(var8)) {
                           var8++;
                        }

                        var3 = var3.substring(var8, var3.length());
                        new StringBuffer(String.valueOf(var10)).append(", ").append(var3).toString();
                        var4 = true;
                        break label101;
                     }
                  }
               }

               var4 = false;
            }
         }

         if (!var4) {
            if (GameCanvas.aa == 128) {
               h = 1;
            }

            if (b.size() > 10) {
               b.removeElementAt(0);
            }

            b.addElement(new InfoItem(var0, var2, var1));
         }
      }
   }
}
