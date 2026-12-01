package nso.screen;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.auto.goto_map;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.model.Party;
import nso.model.TaskOrder;
import nso.model.Waypoint;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.mScreen;
import nso.util.Res;
import nso.world.Mob;
import nso.world.Npc;
import nso.world.StaticObj;
import nso.world.TileMap;

public final class MapScr extends mScreen implements IActionListener {
   private static MapScr h;
   private boolean i;
   private static Image j = null;
   private static Image k;
   private static Image l;
   private static int m;
   private static int n;
   private static int o;
   private static int p;
   private static int q;
   private static int r;
   private static int s;
   private static int t;
   private static int u;
   private static int v;
   private static int w;
   private static int x;
   private static int y;
   private static int z;
   private static int aa;
   private static int ab;
   private static int ac;
   private static int ad = 0;
   private static int ae = 0;
   private static int[] af = new int[]{
      1,
      156,
      140,
      174,
      196,
      195,
      125,
      148,
      156,
      173,
      199,
      203,
      222,
      264,
      283,
      277,
      298,
      307,
      311,
      315,
      116,
      90,
      59,
      31,
      252,
      55,
      81,
      111,
      148,
      187,
      219,
      253,
      278,
      304,
      311,
      310,
      284,
      309,
      294,
      62,
      92,
      117,
      99,
      134,
      154,
      175,
      34,
      52,
      40,
      78,
      59,
      82,
      114,
      179,
      158,
      142,
      1,
      215,
      291,
      242,
      147,
      301,
      71,
      23,
      116,
      126,
      305,
      286,
      264,
      20,
      46,
      70,
      78,
      2,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1
   };
   private static int[] ag = new int[]{
      1,
      68,
      75,
      88,
      80,
      107,
      87,
      114,
      136,
      160,
      168,
      196,
      216,
      219,
      248,
      265,
      276,
      260,
      232,
      204,
      111,
      82,
      79,
      59,
      168,
      33,
      28,
      34,
      45,
      20,
      54,
      44,
      19,
      40,
      60,
      100,
      175,
      165,
      134,
      181,
      199,
      208,
      221,
      220,
      219,
      221,
      195,
      217,
      246,
      244,
      250,
      263,
      262,
      241,
      252,
      244,
      2,
      240,
      197,
      139,
      16,
      18,
      208,
      223,
      239,
      186,
      120,
      119,
      135,
      107,
      125,
      126,
      148,
      3,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1,
      1
   };
   private int ah;
   private int ai;
   private int aj;
   private int ak;
   private boolean al = false;
   private int am;
   private int an;
   private static int ao;

   public MapScr() {
      super.c = new Command1(TextGame.ah, this, 1000, null);
      super.b = new Command1(TextGame.fa, this, 1001, null);
      super.a = new Command1("Chuyển đến", this, 14004, null);
      ao = -1;
   }

   private void resetCMLim() {
      if (this.i) {
         super.a = null;
      } else {
         super.a = new Command1("Chuyển đến", this, 14004, null);
      }

      int var1 = mGraphics.getImageWidth(TileMap.imgWaterfall);
      this.aj = (GameCanvas.aa - var1) / 2;
      this.ak = (GameCanvas.ab - 20 - mGraphics.getImageHeight(TileMap.imgWaterfall)) / 2;
      if (this.aj < 0) {
         this.aj = 0;
      }

      if (this.ak < 0) {
         this.ak = 0;
      }

      if (this.i) {
         aa = var1 + 20 - GameCanvas.aa;
         ab = mGraphics.getImageHeight(TileMap.imgWaterfall) + 40 - GameCanvas.ab;
         this.ah = var1 + 20;
         this.ai = var1 + 40;
         if (this.ai < GameCanvas.ab - 26) {
            this.ai = GameCanvas.ab - 26;
         }

         if (this.ah < GameCanvas.aa) {
            this.ah = GameCanvas.aa;
         }

         o = this.aj + Char.getMyChar().cx1 / 12;
         p = this.ak + Char.getMyChar().cy1 / 12;
      } else {
         aa = 340 - GameCanvas.aa;
         ab = 340 - GameCanvas.ab;
         o = af[TileMap.mapID] + ad;
         p = ag[TileMap.mapID] + ae;
         this.ah = 330 + ad;
         this.ai = 310 + ae;
      }

      this.ah -= 10;
      this.ai -= 10;
      if (aa < 0) {
         aa = 0;
      }

      if (ab < 0) {
         ab = 0;
      }

      z = 0;
      y = 0;
      t = 0;
      s = 0;
      s = o - GameCanvas.ac;
      t = p - GameCanvas.ad;
   }

   public static MapScr gI() {
      if (h == null) {
         h = new MapScr();
      }

      return h;
   }

   @Override
   public final void update() {
      super.update();
      SmallImage.SmallImage();
      TileMap.freeTilemap();
      super.c = new Command1(TextGame.ah, this, 1000, null);
      super.b = new Command1(TextGame.fa, this, 1001, null);
      super.a = new Command1("Chuyển đến", this, 14004, null);
      if (j == null) {
         j = GameCanvas.loadImage("/wm.png");
         k = GameCanvas.loadImage("/u/x.png");
         l = GameCanvas.loadImage("/u/wpt1.png");
         m = mGraphics.getImageHeight(j);
         n = mGraphics.getImageHeight(j);
      }

      if (GameCanvas.aa > m) {
         ad = GameCanvas.ac - m / 2 - 12;
      }

      if (GameCanvas.ab > n) {
         ae = GameCanvas.ad - n / 2;
      }

      this.resetCMLim();
      findMapNearestPoint();
      mFont.r.freeImage();
      mFont.t.freeImage();
      mFont.q.freeImage();
      mFont.s.freeImage();
      mFont.s.freeImage();
      mFont.p.freeImage();
      mFont.g.freeImage();
      mFont.m.freeImage();
      mFont.h.freeImage();
      mFont.n.freeImage();
      mFont.l.freeImage();
      mFont.b.freeImage();
      mFont.c.freeImage();
      mFont.a.freeImage();
      mFont.e.freeImage();
      System.gc();
      ao = -1;
   }

   @Override
   public final void checkTimeUseImg() {
      super.checkTimeUseImg();
      j = null;
      k = null;
      System.gc();
      TileMap.useTileImage();
      SmallImage.loadBigImage();
      mFont.r.reloadImage();
      mFont.t.reloadImage();
      mFont.q.reloadImage();
      mFont.s.reloadImage();
      mFont.s.reloadImage();
      mFont.p.reloadImage();
      mFont.g.reloadImage();
      mFont.m.reloadImage();
      mFont.h.reloadImage();
      mFont.n.reloadImage();
      mFont.l.reloadImage();
      mFont.b.reloadImage();
      mFont.c.reloadImage();
      mFont.a.reloadImage();
      mFont.e.reloadImage();
   }

   @Override
   public final void paint(mGraphics var1) {
      boolean var2 = false;
      var1.setColor(0);
      var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
      var1.translate(10, 10);
      var1.translate(-y, -z);
      if (this.i) {
         var1.drawImage(TileMap.imgWaterfall, this.aj, this.ak, 0);

         for (int var5 = 0; var5 < GameScr.vMob.size(); var5++) {
            Mob var8;
            int var3 = (var8 = (Mob)GameScr.vMob.elementAt(var5)).x1 / 12;
            int var4 = var8.y1 / 12;
            if (var8.level < Char.getMyChar().cLevel - 2) {
               var1.setColor(11184810);
            } else if (var8.level > Char.getMyChar().cLevel + 2) {
               var1.setColor(16711680);
            } else {
               var1.setColor(16776960);
            }

            var1.fillRect(this.aj + var3 - 1, this.ak + var4 - 1, 3, 3);
         }

         for (int var21 = 0; var21 < GameScr.vParty.size(); var21++) {
            Party var26;
            if ((var26 = (Party)GameScr.vParty.elementAt(var21)).f != null && var26.f != Char.getMyChar()) {
               int var9 = var26.f.cx1 / 12;
               int var16 = var26.f.cy1 / 12;
               if (GameCanvas.w % 10 < 8) {
                  var1.setColor(16777215);
                  var1.fillRect(this.aj + var9 - 2, this.ak + var16 - 2, 5, 5);
                  var1.setColor(65280);
                  var1.fillRect(this.aj + var9 - 1, this.ak + var16 - 1, 3, 3);
               }
            }
         }

         GameScr.gI();
         GameScr.getTaskNpcId();

         for (int var6 = 0; var6 < GameScr.vNpc.size(); var6++) {
            Npc var27;
            int var10 = (var27 = (Npc)GameScr.vNpc.elementAt(var6)).cx1 / 12;
            int var17 = var27.cy1 / 12;
            var1.setColor(16777215);
            var1.fillRect(this.aj + var10 - 2, this.ak + var17 - 2, 5, 5);
            var1.setColor(65280);
            var1.fillRect(this.aj + var10 - 1, this.ak + var17 - 1, 3, 3);
            var1.drawImage(k, this.aj + var10, this.ak + var17, 3);
            var2 = true;
         }

         for (byte var7 = 0; var7 < TileMap.t.size(); var7++) {
            Waypoint var28;
            int var11 = ((var28 = (Waypoint)TileMap.t.elementAt(var7)).a + var28.c) / 2 / 12;
            int var18 = (var28.b + var28.d) / 2 / 12;
            if (GameCanvas.w % 10 < 8) {
               var1.setColor(0);
               var1.fillRect(this.aj + var11 - 2, this.ak + var18 - 2, 5, 5);
               var1.setColor(16777215);
               var1.fillRect(this.aj + var11 - 1, this.ak + var18 - 1, 3, 3);
            }
         }

         int var12 = Char.getMyChar().cx1 / 12;
         int var19 = Char.getMyChar().cy1 / 12;
         var1.setColor(16777215);
         var1.fillRect(this.aj + var12 - 2, this.ak + var19 - 2, 5, 5);
         if (GameCanvas.w % 10 > 5) {
            var1.setColor(255);
            var1.fillRect(this.aj + var12 - 1, this.ak + var19 - 1, 3, 3);
         }

         var1.drawImage(l, o - 2, p, 0);
         super.paint(var1);
         if (!var2) {
            mFont.i.drawString(var1, TileMap.mapName, 10, GameCanvas.ab - 17, 0);
         }
      } else {
         if (GameCanvas.aa > m && GameCanvas.ab > n) {
            var1.drawImage(j, GameCanvas.ac, GameCanvas.ad, StaticObj.g);
         } else if (GameCanvas.aa > m) {
            var1.drawImage(j, GameCanvas.ac, 0, StaticObj.a);
         } else if (GameCanvas.ab > n) {
            var1.drawImage(j, 0, GameCanvas.ad, StaticObj.h);
         } else {
            var1.drawImage(j, 0, 0, 0);
         }

         if (TileMap.mapID < TileMap.u.length && TileMap.mapID >= 0) {
            int var13 = 0;
            if (af[TileMap.mapID] != 1 || ag[TileMap.mapID] != 1) {
               var13 = af[TileMap.mapID] < 100 ? 0 : (af[TileMap.mapID] > 200 ? 1 : 2);
               GameCanvas.paintShukiren(af[TileMap.mapID] + ad, ag[TileMap.mapID] + ae, var1, false);
            }

            int var22 = 0;
            if (ac >= 0) {
               var13 = af[ac] < 100 ? 0 : (af[ac] > 200 ? 1 : 2);
               mFont.i.drawString(var1, TileMap.u[ac], af[ac] + ad, ag[ac] + ae - 20, var13, mFont.k);
               var1.drawImage(k, af[ac] + ad, ag[ac] + ae, 3);
               var2 = true;
               var22 = ag[ac] - 20;
            } else if (af[TileMap.mapID] != 1 || ag[TileMap.mapID] != 1) {
               var22 = ag[TileMap.mapID] - 20;
               mFont.j.drawString(var1, TileMap.u[TileMap.mapID], af[TileMap.mapID] + ad, ag[TileMap.mapID] + ae - 20, var13, mFont.k);
            }

            for (int var23 = 0; var23 < Char.getMyChar().dw.size(); var23++) {
               TaskOrder var29;
               if ((var29 = (TaskOrder)Char.getMyChar().dw.elementAt(var23)).g >= 0 && var29.g < af.length) {
                  var1.drawImage(k, af[var29.g] + ad, ag[var29.g] + ae, 3);
               }
            }

            if (q >= 0 && (ac < 0 && TileMap.mapID != q || ac >= 0 && q != ac)) {
               var13 = af[q] < 100 ? 0 : (af[q] > 200 ? 1 : 2);
               int var24 = af[q];
               int var20;
               if ((var20 = ag[q] - 20) > var22 && var20 - var22 < 30) {
                  var20 += 40;
               }

               if (var20 < var22 && var22 - var20 < 20) {
                  var20 -= 5;
               }

               mFont.j.drawString(var1, TileMap.u[q], var24 + ad, var20 + ae, var13, mFont.k);
            }
         }

         var1.drawImage(l, o - 2, p, 0);
         var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
         super.paint(var1);
      }

      if (q > 0) {
         int var25 = var2 ? 18 : 5;
         mFont.j.drawString(var1, "Map ID: " + q, 5, var25, 0, mFont.k);
      }

      if (var2) {
         var1.drawImage(k, 10, 10, 3);
         mFont.i.drawString(var1, TextGame.hx, 20, 5, 0);
      }
   }

   @Override
   public final void updateKey() {
      super.updateKey();
      if (++r > 10000) {
         r = 0;
      }

      if (y != s || z != t) {
         u = s - y << 1;
         v = t - z << 1;
         w = w + u;
         y = y + (w >> 4);
         w &= 15;
         x = x + v;
         z = z + (x >> 4);
         x &= 15;
         if (y < 0) {
            y = 0;
         }

         if (y > aa) {
            y = aa;
         }

         if (z < 0) {
            z = 0;
         }

         if (z > ab) {
            z = ab;
         }
      }

      boolean var1 = false;
      if (GameCanvas.o[2]) {
         if ((p -= 4) < ae - 10) {
            p = ae - 10;
         }

         var1 = true;
      }

      if (GameCanvas.o[8]) {
         if ((p += 4) > this.ai) {
            p = this.ai;
         }

         var1 = true;
      }

      if (GameCanvas.o[4]) {
         if ((o -= 4) < ad - 10) {
            o = ad - 10;
         }

         var1 = true;
      }

      if (GameCanvas.o[6]) {
         if ((o += 4) > this.ah) {
            o = this.ah;
         }

         var1 = true;
      }

      if (var1) {
         s = o - GameCanvas.ac;
         t = p - GameCanvas.ad;
         findMapNearestPoint();
      }

      GameScr.gI();
      ac = GameScr.getTaskMapId();
      if (GameCanvas.q && GameCanvas.t < GameCanvas.ab - mScreen.f) {
         GameCanvas.q = false;
         this.al = true;
         this.am = GameCanvas.s;
         this.an = GameCanvas.t;
      } else if (GameCanvas.p && this.al) {
         s = s - (GameCanvas.s - this.am);
         t = t - (GameCanvas.t - this.an);
         if (s < 0) {
            s = 0;
         }

         if (t < 0) {
            t = 0;
         }

         if (s > aa) {
            s = aa;
         }

         if (t > ab) {
            t = ab;
         }

         y = s;
         z = t;
         this.am = GameCanvas.s;
         this.an = GameCanvas.t;
      }

      if (GameCanvas.r) {
         int var2 = GameCanvas.u - GameCanvas.s;
         int var3 = GameCanvas.v - GameCanvas.t;
         if (var2 < 10 && var3 < 10) {
            o = y + GameCanvas.u - 8;
            p = z + GameCanvas.v - 8;
            findMapNearestPoint();
         }

         this.al = false;
         GameCanvas.r = false;
      }

      if (GameCanvas.g && GameCanvas.aa >= 320) {
         super.a.f = GameCanvas.aa / 2 - 160;
         super.b.f = GameCanvas.aa / 2 - 35;
         super.c.f = GameCanvas.aa / 2 + 88;
         super.a.g = super.b.g = super.c.g = GameCanvas.ab - 26;
      }
   }

   private static void findMapNearestPoint() {
      ao = q;
      q = -1;

      for (int var0 = 0; var0 < af.length; var0++) {
         if (Res.abs(o - (af[var0] + ad)) < 10 && Res.abs(p - (ag[var0] + ae)) < 10) {
            q = var0;
            if (ao != -1 && ao == q) {
               Service.gI().adminMove(q);
               ao = -1;
               q = -1;
               return;
            }
            break;
         }
      }
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 1000:
            if (Char.getMyChar().cHP <= 0 || Char.getMyChar().statusMe == 14) {
               super.b = GameScr.gI().fj;
               Char.getMyChar().cHP = 0;
            }

            GameScr.gI().update();
            return;
         case 1001:
            this.i = !this.i;
            this.resetCMLim();
            return;
         case 14004:
            new Thread(new goto_map(q)).start();
      }
   }
}
