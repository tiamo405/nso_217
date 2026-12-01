package nso.effect;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import nso.GameMidlet;
import nso.graphics.Frame;
import nso.graphics.ImageInfo;
import nso.graphics.MyImage;
import nso.graphics.mGraphics;
import nso.persistence.RMS;
import nso.protocol.Controller;
import nso.protocol.Service;

public final class EffectAuto extends Effect2 {
   private short e;
   private MyImage f;
   private int g;
   private int h;
   private int i;
   private int j;
   private byte k = 0;
   private long l = 0L;
   private static EffAutoTemp[] m = new EffAutoTemp[20];
   private static Hashtable n = new Hashtable();
   private static Hashtable o = new Hashtable();
   private boolean p;

   public static void addEffectAuto(short var0, int var1, int var2, byte var3, short var4, int var5) {
      EffectAuto var6;
      (var6 = new EffectAuto()).e = var0;
      var6.g = var1;
      var6.h = var2;
      var6.k = var3;
      if (var6.k < 0) {
         var6.p = true;
      } else {
         var6.p = false;
      }

      if (var4 > 0) {
         var6.l = System.currentTimeMillis() + var4 * 1000;
      } else {
         var6.l = -1L;
      }

      var6.j = var5;
      Effect2.a.addElement(var6);
   }

   private EffAutoTemp getTemplate() {
      return m[this.e];
   }

   @Override
   public final void paint(mGraphics var1) {
      if (this.f != null && this.f.a != null && this.getTemplate().c != null) {
         Frame var2 = this.getTemplate().b[this.getTemplate().c[this.i]];

         for (int var3 = 0; var3 < var2.a.length; var3++) {
            EffAutoTemp var4 = this.getTemplate();
            byte var5 = var2.c[var3];
            ImageInfo var6 = var4.a[var5];
            if (this.j > 0) {
               var1.drawRegion(this.f.a, var6.a, var6.b, var6.c, var6.d, 0, this.g + var2.a[var3], this.h + var2.b[var3] - 1, 20);
            } else {
               var1.drawRegion(this.f.a, var6.a, var6.b, var6.c, var6.d, 2, this.g - var2.a[var3], this.h + var2.b[var3] - 1, 24);
            }
         }
      }
   }

   @Override
   public final void update() {
      try {
         m[this.e] = (EffAutoTemp)o.get(String.valueOf(this.e));
         if (m[this.e] == null) {
            m[this.e] = new EffAutoTemp();
            o.put(String.valueOf(this.e), m[this.e]);
            this.getTemplate().d = System.currentTimeMillis();
            Service.gI().request_imgEffAuto((byte)1, this.e);
         } else if (this.getTemplate().c == null && System.currentTimeMillis() - this.getTemplate().d > 3000L) {
            this.getTemplate().d = System.currentTimeMillis();
            Service.gI().request_imgEffAuto((byte)1, this.e);
         }

         if (this.getTemplate().c != null) {
            this.f = (MyImage)n.get(String.valueOf(this.e));
            if (this.f == null) {
               this.f = new MyImage();
               n.put(String.valueOf(this.e), this.f);
               this.f.a = Controller.createImage(RMS.loadRMS("effauto " + this.e));
               if (this.f.a == null) {
                  this.f.b = System.currentTimeMillis();
                  Service.gI().request_imgEffAuto((byte)0, this.e);
               }
            } else if (this.f.a == null && System.currentTimeMillis() - this.f.b > 6000L) {
               this.f.b = System.currentTimeMillis();
               Service.gI().request_imgEffAuto((byte)0, this.e);
            }
         }

         if (this.f != null && this.f.a != null && this.getTemplate().c != null) {
            this.i++;
            if (this.i >= this.getTemplate().c.length) {
               if (this.l != -1L) {
                  if (this.l - System.currentTimeMillis() <= 0L) {
                     Effect2.a.removeElement(this);
                  } else {
                     this.i = 0;
                  }
               } else {
                  label63: {
                     if (!this.p) {
                        this.k--;
                        if (this.k <= 0) {
                           Effect2.a.removeElement(this);
                           break label63;
                        }
                     }

                     this.i = 0;
                  }
               }
            }

            this.f.c = System.currentTimeMillis();
            return;
         }
      } catch (Exception var2) {
         System.out.println("Err update effauto:" + var2.toString());
      }
   }

   public static void a(short var0, byte[] var1) {
      if (((EffAutoTemp)o.get(String.valueOf((int)var0))).c == null) {
         new EffAutoTemp();
         EffAutoTemp var2 = creatDataEffauto(var0, var1);
         o.put(String.valueOf((int)var0), var2);
      }
   }

   private static EffAutoTemp creatDataEffauto(short var0, byte[] var1) {
      try {
         EffAutoTemp var2 = new EffAutoTemp();
         ByteArrayInputStream var3 = new ByteArrayInputStream(var1);
         DataInputStream var4 = new DataInputStream(var3);
         var2.a = new ImageInfo[var4.readByte()];

         for (int var5 = 0; var5 < var2.a.length; var5++) {
            var2.a[var5] = new ImageInfo();
            var4.readByte();
            var2.a[var5].a = var4.readUnsignedByte();
            var2.a[var5].b = var4.readUnsignedByte();
            var2.a[var5].c = var4.readUnsignedByte();
            var2.a[var5].d = var4.readUnsignedByte();
         }

         var2.b = new Frame[var4.readShort()];

         for (int var9 = 0; var9 < var2.b.length; var9++) {
            var2.b[var9] = new Frame();
            byte var6 = var4.readByte();
            var2.b[var9].a = new short[var6];
            var2.b[var9].b = new short[var6];
            var2.b[var9].c = new byte[var6];

            for (int var7 = 0; var7 < var6; var7++) {
               var2.b[var9].a[var7] = var4.readShort();
               var2.b[var9].b[var7] = var4.readShort();
               var2.b[var9].c[var7] = var4.readByte();
            }
         }

         short var11 = var4.readShort();
         var2.c = new short[var11];

         for (int var10 = 0; var10 < var11; var10++) {
            var2.c[var10] = var4.readShort();
         }

         return var2;
      } catch (Exception var8) {
         return null;
      }
   }

   public static void reciveImage(short var0, byte[] var1) {
      MyImage var2;
      if ((var2 = (MyImage)n.get(String.valueOf((int)var0))) == null) {
         var2 = new MyImage();
         n.put(String.valueOf((int)var0), var2);
      }

      var2.a = Controller.createImage(var1);
      if (GameMidlet.a != 1) {
         RMS.saveRMSImage("effauto " + var0, var1);
      }
   }

   public static void checkTimeUseImg() {
      try {
         Enumeration var0 = n.keys();

         while (var0.hasMoreElements()) {
            String var1 = (String)var0.nextElement();
            MyImage var2 = (MyImage)n.get(var1);
            if (System.currentTimeMillis() - var2.c > 60000L) {
               n.remove(var1);
            }
         }
      } catch (Exception var3) {
      }
   }

   public static void checkTimeUseData() {
      try {
         Enumeration var0 = o.keys();

         while (var0.hasMoreElements()) {
            String var1 = (String)var0.nextElement();
            EffAutoTemp var2 = (EffAutoTemp)o.get(var1);
            if (System.currentTimeMillis() - var2.e > 600000L) {
               o.remove(var1);
            }
         }
      } catch (Exception var3) {
      }
   }
}
