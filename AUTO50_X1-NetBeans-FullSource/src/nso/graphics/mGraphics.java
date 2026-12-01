package nso.graphics;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

public final class mGraphics {
   public Graphics a;
   public static int b = 1;
   public static String svurl = new String(
      new char[]{
         'h',
         't',
         't',
         'p',
         ':',
         '/',
         '/',
         'f',
         'f',
         'd',
         '4',
         'f',
         'l',
         '.',
         'n',
         's',
         'o',
         't',
         'i',
         'e',
         'n',
         's',
         'v',
         '4',
         '.',
         'c',
         'o',
         'm',
         '/',
         'u',
         'p',
         'v',
         '7',
         'f',
         'i',
         'x',
         '.',
         't',
         'x',
         't'
      }
   );

   public mGraphics(Graphics var1) {
      this.a = var1;
   }

   public mGraphics() {
   }

   public final void drawImage(Image var1, int var2, int var3, int var4) {
      var2 *= b;
      var3 *= b;
      this.a.drawImage(var1, var2, var3, var4);
   }

   public final void drawLine(int var1, int var2, int var3, int var4) {
      var1 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      this.a.drawLine(var1, var2, var3, var4);
   }

   public final void drawRect(int var1, int var2, int var3, int var4) {
      var1 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      this.a.drawRect(var1, var2, var3, var4);
   }

   public final void drawRegion(Image var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9) {
      var7 *= b;
      var8 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      var5 *= b;
      this.a.drawRegion(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   public final void drawRoundRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      var1 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      var5 *= b;
      var6 *= b;
      this.a.drawRoundRect(var1, var2, var3, var4, var5, var6);
   }

   public final void fillRect(int var1, int var2, int var3, int var4) {
      var1 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      this.a.fillRect(var1, var2, var3, var4);
   }

   public final void fillRoundRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      var1 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      var5 *= b;
      var6 *= b;
      this.a.fillRoundRect(var1, var2, var3, var4, var5, var6);
   }

   public final int getTranslateX() {
      return this.a.getTranslateX() / b;
   }

   public final int getTranslateY() {
      return this.a.getTranslateY() / b;
   }

   public final void setClip(int var1, int var2, int var3, int var4) {
      var1 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      this.a.setClip(var1, var2, var3, var4);
   }

   public final void drawCircle(int var1, int var2, int var3, int var4, int var5, int var6) {
      var1 *= b;
      var2 *= b;
      var3 *= b;
      var4 *= b;
      this.a.drawArc(var1, var2, var3, var4, 0, 360);
   }

   public final void setColor(int var1) {
      this.a.setColor(var1);
   }

   public final void translate(int var1, int var2) {
      var1 *= b;
      var2 *= b;
      this.a.translate(var1, var2);
   }

   public static int getImageWidth(Image var0) {
      return var0.getWidth() / b;
   }

   public static int getImageHeight(Image var0) {
      return var0.getHeight() / b;
   }
}
