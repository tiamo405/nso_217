package nso.effect;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import nso.graphics.ImageIcon;
import nso.graphics.PartFrame;
import nso.graphics.SmallImage;
import nso.graphics.mGraphics;
import nso.protocol.Service;
import nso.resource.GameData;
import nso.util.Log;
import nso.util.MyVector;
import nso.util.mHashtable;

public final class DataSkillEff {
   public long a;
   public MyVector b = new MyVector();
   private SmallImage[] t;
   private byte[][] u;
   public byte[] c;
   private byte v;
   private byte w;
   public boolean d;
   public short e;
   private byte x;
   private byte[] y;
   private boolean z;
   public boolean f;
   public byte[] g;
   public byte[] h;
   public byte[] i;
   public byte[] j;
   public byte[] k;
   public byte[] l;
   public byte[] m;
   public byte n;
   public byte o;
   public byte p;
   private MyVector aa;
   private MyVector ab;
   private MyVector ac;
   private MyVector ad;
   private MyVector ae;
   private MyVector af;
   private MyVector ag;
   public long q;
   private long ah;
   public int r;
   public boolean s;
   private boolean ai;

   public DataSkillEff(short var1, boolean var2) {
      new MyVector();
      this.u = new byte[4][];
      new MyVector();
      this.e = 0;
      this.x = 0;
      this.y = new byte[4];
      this.f = false;
      this.aa = new MyVector();
      this.ab = new MyVector();
      this.ac = new MyVector();
      this.ad = new MyVector();
      this.ae = new MyVector();
      this.af = new MyVector();
      this.ag = new MyVector();
      new MyVector();
      this.e = var1;
      this.z = var2;
      this.loadnew((byte[])null);
   }

   private void loadnew(byte[] var1) {
      try {
         EffectData var2;
         if ((var2 = (EffectData)GameData.c.conskey("" + this.e)) != null && var2.a != null) {
            var1 = var2.a;
         }

         if (var2 == null) {
            var2 = new EffectData();
            GameData.c.put("" + this.e, var2);
            Service.gI().doGetByteData(this.e);
            System.currentTimeMillis();
         }

         if (var1 != null && var1.length > 0) {
            this.loadData(var1);
            return;
         }
      } catch (Exception var3) {
      }
   }

   private void loadData(byte[] var1) {
      if (var1 != null) {
         DataInputStream var2 = null;

         try {
            this.b.removeAllElements();
            this.t = null;
            short var3 = (var2 = new DataInputStream(new ByteArrayInputStream(var1))).readByte();
            this.t = new SmallImage[var3];

            for (int var4 = 0; var4 < var3; var4++) {
               this.t[var4] = new SmallImage(
                  var2.readUnsignedByte(), var2.readUnsignedByte(), var2.readUnsignedByte(), var2.readUnsignedByte(), var2.readUnsignedByte()
               );
            }

            var3 = var2.readShort();

            for (int var23 = 0; var23 < var3; var23++) {
               byte var5 = var2.readByte();
               MyVector var6 = new MyVector();
               MyVector var7 = new MyVector();

               for (int var8 = 0; var8 < var5; var8++) {
                  PartFrame var9;
                  (var9 = new PartFrame(var2.readShort(), var2.readShort(), var2.readByte())).d = var2.readByte();
                  var9.e = var2.readByte();
                  if (var9.e == 0) {
                     var6.addElement(var9);
                  } else {
                     var7.addElement(var9);
                  }
               }

               this.b.addElement(new FrameEff(var6, var7));
            }

            short var25 = (short)var2.readUnsignedByte();
            this.c = new byte[var25];
            int var24 = 0;

            for (int var26 = 0; var26 < var25; var26++) {
               this.c[var26] = (byte)var2.readShort();
               if (this.z) {
                  if (var24 == 2 && this.c[var26] != -1) {
                     this.aa.addElement(String.valueOf(this.c[var26]));
                  }

                  if (var24 == 3 && this.c[var26] != -1) {
                     this.ab.addElement(String.valueOf(this.c[var26]));
                  }

                  if (var24 == 4 && this.c[var26] != -1) {
                     this.ac.addElement(String.valueOf(this.c[var26]));
                  }

                  if (var24 == 5 && this.c[var26] != -1) {
                     this.ad.addElement(String.valueOf(this.c[var26]));
                  }

                  if (var24 == 6 && this.c[var26] != -1) {
                     this.ae.addElement(String.valueOf(this.c[var26]));
                  }

                  if (var24 == 7 && this.c[var26] != -1) {
                     this.af.addElement(String.valueOf(this.c[var26]));
                  }

                  if (var24 == 8 && this.c[var26] != -1) {
                     this.ag.addElement(String.valueOf(this.c[var26]));
                  }

                  if (this.c[var26] == -1) {
                     var24++;
                  }
               }
            }

            if (this.z) {
               this.n = this.c[0];
               this.o = this.c[2];
               this.p = this.c[3];
               this.k = vector2arr(this.aa);
               this.g = vector2arr(this.ab);
               this.h = vector2arr(this.ac);
               this.i = vector2arr(this.ad);
               this.j = vector2arr(this.ae);
               this.l = vector2arr(this.af);
               if (this.l == null || this.l.length == 0) {
                  this.l = new byte[this.n];
               }

               this.m = vector2arr(this.ag);
               if (this.m == null || this.m.length == 0) {
                  this.m = new byte[this.n];
               }

               this.aa.removeAllElements();
               this.ab.removeAllElements();
               this.ac.removeAllElements();
               this.ad.removeAllElements();
               this.ae.removeAllElements();
               this.af.removeAllElements();
               this.ag.removeAllElements();
            }

            var2.readByte();
            byte var30 = var2.readByte();
            this.u[0] = new byte[var30];

            for (int var27 = 0; var27 < var30; var27++) {
               this.u[0][var27] = var2.readByte();
            }

            var30 = var2.readByte();
            this.u[1] = new byte[var30];

            for (int var28 = 0; var28 < var30; var28++) {
               this.u[1][var28] = var2.readByte();
            }

            var30 = var2.readByte();
            this.u[3] = new byte[var30];

            for (int var29 = 0; var29 < var30; var29++) {
               this.u[3][var29] = var2.readByte();
            }

            this.d = true;

            try {
               this.y[0] = (byte)(this.u[0].length - 7);
               this.y[1] = (byte)(this.u[1].length - 7);
               this.y[2] = (byte)(this.u[3].length - 7);
               this.y[3] = (byte)(this.u[3].length - 7);
            } catch (Exception var19) {
            }

            this.y[0] = var2.readByte();
            this.y[1] = var2.readByte();
            this.y[2] = var2.readByte();
            this.y[3] = this.y[2];
            if (Log.FASHION) {
               Log.fashion("DataSkillEff load OK id=" + this.e + " frame=" + this.b.size() + " img=" + (this.t == null ? 0 : this.t.length));
            }
         } catch (Exception var20) {
            if (Log.FASHION) {
               Log.fashion(
                  "DataSkillEff load "
                     + (this.d ? "OK (payload cu, thieu duoi y - dung mac dinh)" : "FAIL")
                     + " id="
                     + this.e
                     + " payload="
                     + var1.length
                     + " byte"
               );
            }
         } finally {
            try {
               var2.close();
            } catch (Exception var18) {
            }
         }
      }
   }

   public DataSkillEff(short var1, long var2, int var4, boolean var5) {
      new MyVector();
      this.u = new byte[4][];
      new MyVector();
      this.e = 0;
      this.x = 0;
      this.y = new byte[4];
      this.f = false;
      this.aa = new MyVector();
      this.ab = new MyVector();
      this.ac = new MyVector();
      this.ad = new MyVector();
      this.ae = new MyVector();
      this.af = new MyVector();
      this.ag = new MyVector();
      new MyVector();
      this.e = var1;
      this.q = var2;
      this.r = var4;
      this.f = var5;
      this.loadnew((byte[])null);
      if (var2 == -1L) {
         this.x = 3;
      } else if (var2 == 0L) {
         this.x = 1;
      } else {
         this.q = this.q + System.currentTimeMillis();
         this.x = 2;
      }
   }

   public final void setTypeEff(long var1) {
      if (var1 == -1L) {
         this.x = 3;
      } else if (var1 == 0L) {
         this.x = 1;
      } else {
         this.x = 2;
      }
   }

   private static byte[] vector2arr(MyVector var0) {
      Object var1 = null;
      byte[] var2 = new byte[var0.size()];

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = Byte.parseByte((String)var0.elementAt(var3));
      }

      return var2;
   }

   private boolean isHavedata() {
      if (this.d) {
         return true;
      } else {
         this.loadnew((byte[])null);
         return false;
      }
   }

   public final void paintBottomEff_new(mGraphics var1, int var2, int var3, int var4, int var5) {
      if (this.isHavedata() && var4 < this.b.size()) {
         FrameEff var6 = (FrameEff)this.b.elementAt(var4);

         try {
            MyVector var7 = var6.b;

            for (int var8 = 0; var8 < var7.size(); var8++) {
               PartFrame var9 = (PartFrame)var7.elementAt(var8);
               SmallImage var10 = this.t[var9.a];
               ImageIcon var11;
               if ((var11 = GameData.getImgIcon(this.e)) != null && var11.a != null) {
                  int var12 = var9.b;
                  int var13 = var10.e;
                  int var14 = var10.f;
                  short var15 = var10.c;
                  short var16 = var10.d;
                  int var17 = var11.a.getWidth();
                  int var18 = var11.a.getHeight();
                  if (var15 > var17) {
                     var15 = 0;
                  }

                  if (var16 > var18) {
                     var16 = 0;
                  }

                  if (var15 + var13 > var17) {
                     var13 = var17 - var15;
                  }

                  if (var16 + var14 > var18) {
                     var14 = var18 - var16;
                  }

                  var17 = var9.d == 1 ? 2 : 0;
                  if (var5 == 2 || var5 == 6) {
                     if (var17 == 2) {
                        var17 = 0;
                     } else {
                        var17 = 2;
                     }

                     var12 = -(var12 + var13);
                  }

                  var1.drawRegion(var11.a, var15, var16, var13, var14, var17, var2 + var12, var3 + var9.c, 0);
               }
            }

            return;
         } catch (Exception var19) {
            var19.printStackTrace();
         }
      }
   }

   public final void paintTopEff_new(mGraphics var1, int var2, int var3, int var4, int var5) {
      if (this.isHavedata() && var4 < this.b.size()) {
         FrameEff var6 = (FrameEff)this.b.elementAt(var4);

         try {
            MyVector var7 = var6.a;

            for (int var8 = 0; var8 < var7.size(); var8++) {
               PartFrame var9 = (PartFrame)var7.elementAt(var8);
               SmallImage var10 = this.t[var9.a];
               ImageIcon var11;
               if ((var11 = GameData.getImgIcon(this.e)) != null && var11.a != null) {
                  int var12 = var9.b;
                  int var13 = var10.e;
                  int var14 = var10.f;
                  short var15 = var10.c;
                  short var16 = var10.d;
                  int var17 = var11.a.getWidth();
                  int var18 = var11.a.getHeight();
                  if (var15 > var17) {
                     var15 = 0;
                  }

                  if (var16 > var18) {
                     var16 = 0;
                  }

                  if (var15 + var13 > var17) {
                     var13 = var17 - var15;
                  }

                  if (var16 + var14 > var18) {
                     var14 = var18 - var16;
                  }

                  var17 = var9.d == 1 ? 2 : 0;
                  if (var5 == 2 || var5 == 6) {
                     if (var17 == 2) {
                        var17 = 0;
                     } else {
                        var17 = 2;
                     }

                     var12 = -(var12 + var13);
                  }

                  var1.drawRegion(var11.a, var15, var16, var13, var14, var17, var2 + var12, var3 + var9.c, 0);
               }
            }

            return;
         } catch (Exception var19) {
            var19.printStackTrace();
         }
      }
   }

   public final void paintTopEff(mGraphics var1, int var2, int var3) {
      try {
         if (!this.isHavedata()) {
            return;
         }

         if (this.ai) {
            return;
         }

         if (this.v < this.b.size()) {
            MyVector var4 = ((FrameEff)this.b.elementAt(this.v)).a;

            for (int var5 = 0; var5 < var4.size(); var5++) {
               PartFrame var6 = (PartFrame)var4.elementAt(var5);
               SmallImage var7 = this.t[var6.a];
               ImageIcon var8;
               if ((var8 = GameData.getImgIcon(this.e)) != null && var8.a != null) {
                  short var9 = var6.b;
                  int var10 = var7.e;
                  int var11 = var7.f;
                  short var12 = var7.c;
                  short var13 = var7.d;
                  if (var12 > var8.a.getWidth()) {
                     var12 = 0;
                  }

                  if (var13 > var8.a.getHeight()) {
                     var13 = 0;
                  }

                  if (var12 + var10 > var8.a.getWidth()) {
                     var10 = var8.a.getWidth() - var12;
                  }

                  if (var13 + var11 > var8.a.getHeight()) {
                     var11 = var8.a.getHeight() - var13;
                  }

                  var1.drawRegion(var8.a, var12, var13, var10, var11, var6.d == 1 ? 2 : 0, var2 + var9, var3 + var6.c, 0);
               }
            }

            return;
         }
      } catch (Exception var14) {
         var14.printStackTrace();
         System.err.println("Err DataSkillEff  paintBottomEff:" + this.e);
      }
   }

   public final void paintBottomEff(mGraphics var1, int var2, int var3) {
      try {
         if (!this.isHavedata()) {
            return;
         }

         if (this.ai) {
            return;
         }

         if (this.v < this.b.size()) {
            MyVector var4 = ((FrameEff)this.b.elementAt(this.v)).b;

            for (int var5 = 0; var5 < var4.size(); var5++) {
               PartFrame var6 = (PartFrame)var4.elementAt(var5);
               SmallImage var7 = this.t[var6.a];
               ImageIcon var8;
               if ((var8 = GameData.getImgIcon(this.e)) != null && var8.a != null) {
                  short var9 = var6.b;
                  int var10 = var7.e;
                  int var11 = var7.f;
                  short var12 = var7.c;
                  short var13 = var7.d;
                  if (var12 > var8.a.getWidth()) {
                     var12 = 0;
                  }

                  if (var13 > var8.a.getHeight()) {
                     var13 = 0;
                  }

                  if (var12 + var10 > var8.a.getWidth()) {
                     var10 = var8.a.getWidth() - var12;
                  }

                  if (var13 + var11 > var8.a.getHeight()) {
                     var11 = var8.a.getHeight() - var13;
                  }

                  var1.drawRegion(var8.a, var12, var13, var10, var11, var6.d == 1 ? 2 : 0, var2 + var9, var3 + var6.c, 0);
               }
            }

            return;
         }
      } catch (Exception var14) {
         var14.printStackTrace();
         System.err.println("Err DataSkillEff  paintBottomEff:" + this.e);
      }
   }

   private void setWait(boolean var1) {
      if (this.r > 0) {
         this.ai = var1;
         if (this.ai) {
            this.ah = System.currentTimeMillis() + this.r;
            return;
         }
      } else {
         this.ai = false;
      }
   }

   public final void update() {
      if (this.b.size() > 0) {
         try {
            if (!this.ai) {
               switch (this.x) {
                  case 0:
                     this.w++;
                     if (this.w > this.c.length) {
                        this.s = true;
                        this.w = 0;
                     }

                     this.v = this.c[this.w];
                     return;
                  case 1:
                     this.w++;
                     if (this.w > this.c.length) {
                        this.w = 0;
                        this.s = true;
                     }

                     this.v = this.c[this.w];
                     return;
                  case 2:
                     this.w++;
                     if (this.q - System.currentTimeMillis() < 0L) {
                        this.s = true;
                     }

                     if (this.w > this.c.length) {
                        this.w = 0;
                     }

                     this.v = this.c[this.w];
                     return;
                  case 3:
                     this.w++;
                     if (this.w > this.c.length) {
                        this.w = 0;
                        this.setWait(true);
                     }

                     this.v = this.c[this.w];
                     return;
                  default:
                     return;
               }
            }

            if (this.ah - System.currentTimeMillis() < 0L) {
               this.setWait(false);
               return;
            }
         } catch (Exception var2) {
         }
      }
   }

   static {
      new mHashtable();
   }
}
