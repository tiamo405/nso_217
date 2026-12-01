package nso.ui;

import nso.app.GameCanvas;
import nso.chat.ChatManager;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.util.MyVector;

public final class InfoMe {
   private static MyVector a = new MyVector();
   private static InfoItem b;
   private static int c = 5;
   private static int d;
   private static int e;
   private static int f;
   private static int g = 2;
   private static int h = 20;

   public static void paint(mGraphics var0) {
      int var1 = g;
      int var2 = GameCanvas.ab - 23;
      int var3 = GameCanvas.aa;
      if (GameCanvas.g) {
         if (GameCanvas.aa >= 450) {
            var1 = 130;
            var3 = GameCanvas.aa - 260;
         } else {
            var1 = 80;
            var3 = GameCanvas.aa - 160 - 10;
         }

         var2 = GameCanvas.ab - 60;
         g = var1 + 2;
      }

      if (b != null && (GameCanvas.aj == null || GameCanvas.aj.d == null)) {
         var0.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
         if (GameCanvas.g) {
            Paint.paintFrame(var1, var2 - 4, var3 + 10, h + 8, var0);
         } else {
            var0.setColor(0);
            var0.fillRect(var1 - 2, var2, var3 + 2, h);
         }

         var0.setClip(var1, var2, var3, h);
         b.b.drawString(var0, b.a, e, var2 + 3, 0);
      }
   }

   public static void update() {
      if (c == 0) {
         if ((e = e + (g - e) / 3) - g < 3) {
            e = g + 2;
            c = 2;
            d = 0;
            return;
         }
      } else if (c == 2) {
         if (++d > b.c) {
            c = 3;
            d = 0;
            return;
         }
      } else if (c == 3) {
         if (e + f < g + GameCanvas.aa - 20) {
            e -= 6;
         } else {
            e -= 2;
         }

         if (e + f < g) {
            c = 4;
            d = 0;
            return;
         }
      } else if (c == 4) {
         if (++d > 10) {
            c = 5;
            d = 0;
            return;
         }
      } else if (c == 5) {
         if (a.size() > 0) {
            InfoItem var0 = (InfoItem)a.firstElement();
            a.removeElementAt(0);
            if (b != null && var0.a.equals(b.a)) {
               return;
            }

            b = var0;
            f = var0.b.setColor(b.a);
            d = 0;
            c = 0;
            e = GameCanvas.aa;
            return;
         }

         b = null;
      }
   }

   public static void clear() {
      a.removeAllElements();
      b = null;
      c = 5;
      d = 0;
   }

   public static void addInfo(String var0) {
      if (!ChatManager.shouldBlockNotify(var0)) {
         if (!canMergeString(var0)) {
            if (GameCanvas.aa == 128) {
               g = 1;
            }

            if (a.size() > 10) {
               a.removeElementAt(0);
            }

            a.addElement(new InfoItem(var0));
         }
      }
   }

   private static boolean canMergeString(String var0) {
      if (b != null && b.a != null && var0.equals(b.a)) {
         return true;
      } else if (a.size() > 0 && var0.equals(((InfoItem)a.lastElement()).a)) {
         return true;
      } else if (var0.length() < 8) {
         return false;
      } else {
         if (b != null && b.a != null && c < 3 && b.a.length() >= 8) {
            String var1 = var0.substring(0, 8);
            String var2 = b.a.substring(0, 8);
            if (var1.equals(var2)) {
               int var9 = 7;

               while (
                  var9 < var0.length() && var9 < b.a.length() && (var0.charAt(var9) < '0' || var0.charAt(var9) > '9') && var0.charAt(var9) == b.a.charAt(var9)
               ) {
                  var9++;
               }

               var2 = var0.substring(var9, var0.length());
               InfoItem var10 = b;
               var10.a = var10.a + ", " + var2;
               c = 2;
               d = 0;
               return true;
            }
         }

         String var6;
         if (a.size() > 0 && (var6 = ((InfoItem)a.lastElement()).a).length() >= 8) {
            String var7 = var0.substring(0, 8);
            String var3 = var6.substring(0, 8);
            if (var7.equals(var3)) {
               int var4 = 7;

               while (
                  var4 < var0.length()
                     && var4 < var6.length()
                     && (var0.charAt(var4) < '0' || var0.charAt(var4) > '9')
                     && var0.charAt(var4) == var6.charAt(var4)
               ) {
                  var4++;
               }

               var0 = var0.substring(var4, var0.length());
               new StringBuffer(String.valueOf(var6)).append(", ").append(var0).toString();
               return true;
            }
         }

         return false;
      }
   }

   public static void addInfo(String var0, int var1, mFont var2) {
      if (!ChatManager.shouldBlockNotify(var0)) {
         if (!canMergeString(var0)) {
            if (GameCanvas.aa == 128) {
               g = 1;
            }

            if (a.size() > 10) {
               a.removeElementAt(0);
            }

            a.addElement(new InfoItem(var0, var2, var1));
         }
      }
   }

   public static boolean isEmpty() {
      return c == 5 && a.size() == 0;
   }
}
