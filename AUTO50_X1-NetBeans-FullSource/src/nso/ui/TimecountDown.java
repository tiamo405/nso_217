package nso.ui;

import nso.graphics.MyImage;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.persistence.RMS;
import nso.protocol.Controller;
import nso.protocol.Service;

public final class TimecountDown {
   public long a;
   public String b;
   public boolean c;
   public short d;
   public short e;
   private byte f;

   public TimecountDown(short var1, short var2, long var3, String var5, byte var6) {
      this.a = System.currentTimeMillis() + var3 * 1000L;
      this.b = var5;
      this.d = var1;
      this.e = var2;
      this.f = var6;
      if (this.f == 0) {
         this.a = var3;
      }
   }

   public final void paint(mGraphics var1, int var2, int var3) {
      if (this.e == -1) {
         if (this.f != 1) {
            mFont.g.drawString(var1, this.b, var2 + 1, var3 + 1, 1);
            mFont.i.drawString(var1, this.b, var2, var3, 1);
            return;
         }

         int var4;
         if ((var4 = (int)((this.a - System.currentTimeMillis()) / 1000L)) > 0) {
            mFont.g.drawString(var1, this.b + " : " + converSecon2hours(var4), var2 - 5, var3 + 1, 1);
            mFont.i.drawString(var1, this.b + " : " + converSecon2hours(var4), var2 - 4, var3, 1);
            return;
         }
      } else {
         MyImage var7;
         if ((var7 = (MyImage)SmallImage.b.get(String.valueOf(this.d))) == null) {
            var7 = new MyImage();
            SmallImage.b.put(String.valueOf(this.d), var7);
            var7.a = Controller.createImage(RMS.loadRMS(String.valueOf(this.d)));
            if (var7.a == null) {
               var7.b = System.currentTimeMillis();
               Service.gI().requestIcon(this.d);
            }
         } else if (var7.a == null && System.currentTimeMillis() - var7.b > 60000L) {
            var7.b = System.currentTimeMillis();
            Service.gI().requestIcon(this.d);
         }

         if (var7 != null && var7.a != null) {
            if (this.f == 0) {
               int var8 = mFont.g.setColor(this.b + " : ");
               var1.drawImage(var7.a, var2 - var8 - (var7.a.getWidth() << 1), var3 + mGraphics.getImageHeight(var7.a) / 4, 0);
               mFont.g
                  .drawString(
                     var1,
                     this.b,
                     var2 - var8 - (var7.a.getWidth() << 1) + 1 + mGraphics.getImageWidth(var7.a),
                     var3 + 1 + mGraphics.getImageHeight(var7.a) / 4,
                     0
                  );
               mFont.i
                  .drawString(
                     var1, this.b, var2 - var8 - (var7.a.getWidth() << 1) + mGraphics.getImageWidth(var7.a), var3 + mGraphics.getImageHeight(var7.a) / 4, 0
                  );
               return;
            }

            if (this.f == 1) {
               int var5 = (int)((this.a - System.currentTimeMillis()) / 1000L);
               int var6 = mFont.g.setColor(converSecon2hours(var5) + ":");
               var1.drawImage(var7.a, var2 - var6 - (var7.a.getWidth() << 1), var3 + mGraphics.getImageHeight(var7.a) / 4, 0);
               mFont.g
                  .drawString(
                     var1,
                     " : " + converSecon2hours(var5),
                     var2 - var6 - (var7.a.getWidth() << 1) + 1 + mGraphics.getImageWidth(var7.a),
                     var3 + 1 + mGraphics.getImageHeight(var7.a) / 4,
                     0
                  );
               mFont.i
                  .drawString(
                     var1,
                     " : " + converSecon2hours(var5),
                     var2 - var6 - (var7.a.getWidth() << 1) + mGraphics.getImageWidth(var7.a),
                     var3 + mGraphics.getImageHeight(var7.a) / 4,
                     0
                  );
            }
         }
      }
   }

   public final void update() {
      if (this.f == 1 && System.currentTimeMillis() - this.a >= 0L) {
         this.c = true;
      }
   }

   private static String converSecon2hours(int var0) {
      int var1 = var0 % 60;
      int var3;
      int var2 = (var3 = var0 / 60) % 60;
      if ((var0 = var3 / 60) > 0) {
         return var0 + ":" + var2;
      } else if (var2 > 0) {
         return var2 + ":" + var1;
      } else {
         return var1 < 0 ? "0:" + var1 : String.valueOf(var1);
      }
   }
}
