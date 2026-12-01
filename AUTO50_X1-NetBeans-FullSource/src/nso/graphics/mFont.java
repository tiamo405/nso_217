package nso.graphics;

import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.util.MyVector;

public final class mFont {
   private int u;
   private int v;
   private Image w;
   private String x;
   private int[][] y;
   private static String z = " 0123456789+-*='_?.,<>/[]{}!@#$%^&*():aáàảãạâấầẩẫậăắằẳẵặbcdđeéèẻẽẹêếềểễệfghiíìỉĩịjklmnoóòỏõọôốồổỗộơớờởỡợpqrstuúùủũụưứừửữựvxyýỳỷỹỵzwAÁÀẢÃẠĂẰẮẲẴẶÂẤẦẨẪẬBCDĐEÉÈẺẼẸÊẾỀỂỄỆFGHIÍÌỈĨỊJKLMNOÓÒỎÕỌÔỐỒỔỖỘƠỚỜỞỠỢPQRSTUÚÙỦŨỤƯỨỪỬỮỰVXYÝỲỶỸỴZW";
   public static mFont a = new mFont(z, "/font/tahoma_7b_red.png", "/font/tahoma_7b", 0, (byte)0);
   public static mFont b = new mFont(z, "/font/tahoma_7b_blue.png", "/font/tahoma_7b", 0, (byte)0);
   public static mFont c = new mFont(z, "/font/tahoma_7b_purple.png", "/font/tahoma_7b", 0, (byte)0);
   public static mFont d = new mFont(z, "/font/tahoma_7b_yellow.png", "/font/tahoma_7b", 0, (byte)0);
   public static mFont e = new mFont(z, "/font/tahoma_7b_white.png", "/font/tahoma_7b", 0, (byte)0);
   public static mFont f = new mFont(z, "/font/tahoma_7b_green.png", "/font/tahoma_7b", 0, (byte)0);
   public static mFont g = new mFont(z, "/font/tahoma_7.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont h = new mFont(z, "/font/tahoma_7_blue1.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont i = new mFont(z, "/font/tahoma_7_white.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont j = new mFont(z, "/font/tahoma_7_yellow.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont k = new mFont(z, "/font/tahoma_7_grey.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont l = new mFont(z, "/font/tahoma_7_red.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont m = new mFont(z, "/font/tahoma_7_blue.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont n = new mFont(z, "/font/tahoma_7_green.png", "/font/tahoma_7", 0, (byte)0);
   public static mFont o = new mFont(z, "/font/tahoma_8b.png", "/font/tahoma_8b", -1, (byte)0);
   public static mFont p = new mFont(" 0123456789+-", "/font/number_yellow.png", "/font/number", 0, (byte)0);
   public static mFont q = new mFont(" 0123456789+-", "/font/number_red.png", "/font/number", 0, (byte)0);
   public static mFont r = new mFont(" 0123456789+-", "/font/number_green.png", "/font/number", 0, (byte)0);
   public static mFont s = new mFont(" 0123456789+-", "/font/number_white.png", "/font/number", 0, (byte)0);
   public static mFont t = new mFont(" 0123456789+-", "/font/number_orange.png", "/font/number", 0, (byte)0);
   private String aa;

   private mFont(String var1, String var2, String var3, int var4, byte var5) {
      try {
         this.x = var1;
         this.u = var4;
         this.aa = var2;
         DataInputStream var6 = null;
         this.reloadImage();

         try {
            var6 = new DataInputStream(this.getClass().getResourceAsStream(var3));
            this.y = new int[var6.readShort()][];

            for (int var7 = 0; var7 < this.y.length; var7++) {
               this.y[var7] = new int[4];
               this.y[var7][0] = var6.readShort();
               this.y[var7][1] = var6.readShort();
               this.y[var7][2] = var6.readShort();
               this.y[var7][3] = var6.readShort();
               int var8 = this.y[var7][3];
               this.v = var8;
            }
         } catch (Exception var10) {
            try {
               var6.close();
            } catch (IOException var9) {
               var9.printStackTrace();
            }
         }
      } catch (Exception var11) {
         var11.printStackTrace();
      }
   }

   public final void reloadImage() {
      this.w = GameCanvas.loadImage(this.aa);
   }

   public final void freeImage() {
      this.w = null;
   }

   public final int getHeight() {
      return this.v;
   }

   public final int setColor(String var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var1.length(); var3++) {
         int var4;
         if ((var4 = this.x.indexOf(var1.charAt(var3))) == -1) {
            var4 = 0;
         }

         var2 += this.y[var4][2] + this.u;
      }

      return var2;
   }

   public final void drawString(mGraphics var1, String var2, int var3, int var4, int var5) {
      int var6 = var2.length();
      if (var5 == 0) {
         var5 = var3;
      } else if (var5 == 1) {
         var5 = var3 - this.setColor(var2);
      } else {
         var5 = var3 - (this.setColor(var2) >> 1);
      }

      for (int var7 = 0; var7 < var6; var7++) {
         if ((var3 = this.x.indexOf(var2.charAt(var7))) == -1) {
            var3 = 0;
         }

         if (var3 > -1) {
            var1.drawRegion(this.w, this.y[var3][0], this.y[var3][1], this.y[var3][2], this.y[var3][3], 0, var5, var4, 20);
         }

         var5 += this.y[var3][2] + this.u;
      }
   }

   public final void drawString(mGraphics var1, String var2, int var3, int var4, int var5, mFont var6) {
      int var7 = var2.length();
      if (var5 == 0) {
         var5 = var3;
      } else if (var5 == 1) {
         var5 = var3 - this.setColor(var2);
      } else {
         var5 = var3 - (this.setColor(var2) >> 1);
      }

      for (int var8 = 0; var8 < var7; var8++) {
         if ((var3 = this.x.indexOf(var2.charAt(var8))) == -1) {
            var3 = 0;
         }

         if (var3 > -1) {
            var1.drawRegion(var6.w, this.y[var3][0], this.y[var3][1], this.y[var3][2], this.y[var3][3], 0, var5 + 1, var4, 20);
            var1.drawRegion(var6.w, this.y[var3][0], this.y[var3][1], this.y[var3][2], this.y[var3][3], 0, var5, var4 + 1, 20);
            var1.drawRegion(this.w, this.y[var3][0], this.y[var3][1], this.y[var3][2], this.y[var3][3], 0, var5, var4, 20);
         }

         var5 += this.y[var3][2] + this.u;
      }
   }

   public final MyVector splitFontVector(String var1, int var2) {
      MyVector var3 = new MyVector();
      String var4 = "";

      for (int var5 = 0; var5 < var1.length(); var5++) {
         if (var1.charAt(var5) == '\n') {
            var3.addElement(var4);
            var4 = "";
         } else {
            var4 = var4 + var1.charAt(var5);
            if (this.setColor(var4) > var2) {
               boolean var6 = false;
               int var7 = var4.length() - 1;

               while (var7 >= 0 && var4.charAt(var7) != ' ') {
                  var7--;
               }

               if (var7 < 0) {
                  var7 = var4.length() - 1;
               }

               var3.addElement(var4.substring(0, var7));
               var5 = var5 - (var4.length() - var7) + 1;
               var4 = "";
            }

            if (var5 == var1.length() - 1 && !var4.trim().equals("")) {
               var3.addElement(var4);
            }
         }
      }

      return var3;
   }

   public final String[] splitStrInLine(String var1, int var2) {
      MyVector var3;
      String[] var4 = new String[(var3 = this.splitFontVector(var1, var2)).size()];

      for (int var5 = 0; var5 < var3.size(); var5++) {
         var4[var5] = var3.elementAt(var5).toString();
      }

      return var4;
   }
}
