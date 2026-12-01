package nso.screen;

import nso.app.GameCanvas;
import nso.auto.ItemFilterEngine;
import nso.graphics.Paint;
import nso.graphics.Part;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.net.AutoAccLogin;
import nso.net.Relogin;
import nso.net.Session_ME;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.mScreen;
import nso.util.Log;
import nso.world.TileMap;

public final class SelectCharScr extends mScreen implements IActionListener {
   private static SelectCharScr r;
   private int s;
   private int t;
   private int u;
   private int v;
   private int w;
   public int h;
   public int[] i;
   public int[] j;
   public int[] k;
   public int[] l;
   public int[] m;
   public String[] n;
   public String[] o;
   public byte[] p;
   private Command1 x;
   private int y;
   public boolean q = true;
   public static String ig_login = "";

   public static SelectCharScr loadIP() {
      if (r == null) {
         r = new SelectCharScr();
      }

      return r;
   }

   public SelectCharScr() {
      this.s = 48;
      this.t = 85;
      if (GameCanvas.aa < 160) {
         this.s = 32;
      }

      this.u = 7;
      this.v = (GameCanvas.aa - 3 * this.s >> 1) - 5;
      this.w = GameCanvas.ad - (this.t >> 1) + 10;
      if (GameCanvas.g && GameCanvas.aa > 200) {
         this.s = 74;
         this.u = 25;
         this.t = 110;
         this.v = (GameCanvas.aa - 3 * this.s >> 1) - 20;
         this.w = GameCanvas.ad - (this.t >> 1);
         if (GameCanvas.aa < 320) {
            this.u = 6;
            this.v = (GameCanvas.aa - 3 * this.s >> 1) - 6;
         }
      }

      super.a = null;
      this.x = new Command1(TextGame.doa, this, 1000, null);
      super.b = new Command1("", this, 1000, null);
      super.c = new Command1(TextGame.bv, this, 1001, null);
      super.a = this.x;
      if (GameCanvas.g) {
         super.b = null;
         super.a = null;
      }

      if (GameCanvas.g && GameCanvas.aa >= 320) {
         super.c.f = GameCanvas.aa / 2 + 88;
         super.c.g = GameCanvas.ab - 26;
      }
   }

   private void gI() {
      if (this.n[this.h] != null) {
         Log.login("[SELCHAR] chọn char \"" + this.n[this.h] + "\" → selectCharToPlay");
         ItemFilterEngine.resetSession("SELECT_CHAR");
         Relogin.userCancelled = false;
         ig_login = this.n[this.h];
         Service.gI().selectCharToPlay(this.n[this.h]);
         GameCanvas.startOKDlg(TextGame.y);
         GameCanvas.f = true;
      } else {
         CreateCharScr.resetBg().update();
      }
   }

   @Override
   public final void updateKey() {
      super.updateKey();
      if (GameCanvas.n[6]) {
         this.h++;
         if (this.h >= 3) {
            this.h = 0;
         }
      }

      if (GameCanvas.n[4]) {
         this.h--;
         if (this.h < 0) {
            this.h = 2;
         }
      }

      if (GameCanvas.p && GameCanvas.isPointerHoldIn(this.v, this.w, 3 * (this.s + this.u), this.t)) {
         int var1;
         if ((var1 = (GameCanvas.s - this.v) / (this.s + this.u)) > 2) {
            var1 = 2;
         }

         if (var1 < 0) {
            var1 = 0;
         }

         this.h = var1;
      }

      if (GameCanvas.r) {
         if (GameCanvas.isPointerHoldIn(this.v, this.w, 3 * (this.s + this.u), this.t)) {
            this.y = 5;
         } else {
            this.h = -1;
         }
      }

      GameCanvas.clearKeyHold();
      GameCanvas.clearKeyPressed();
   }

   @Override
   public final void loadSplashScr() {
      if (++GameScr.p > GameCanvas.aa * 3 + 100) {
         GameScr.p = 100;
      }

      AutoAccLogin.trySelectFirstChar(this);
      if (this.y > 0) {
         this.y--;
         if (this.y == 0 && this.h >= 0) {
            this.gI();
         }
      }
   }

   @Override
   public final void update() {
      TileMap.freeTilemap();
      System.gc();
      super.update();

      for (int var1 = 0; var1 < this.n.length; var1++) {
         if (this.n[var1] != null) {
            this.q = false;
            break;
         }
      }

      if (this.q) {
         CreateCharScr.resetBg().update();
      }
   }

   @Override
   public final void paint(mGraphics var1) {
      GameCanvas.paint(var1);

      for (int var2 = 0; var2 < 3; var2++) {
         if (this.h == var2) {
            Paint.paintLineRoom(this.v + var2 * (this.s + this.u), this.w, this.s, this.t, var1);
         } else {
            Paint.paintCheckPass(this.v + var2 * (this.s + this.u), this.w, this.s, this.t, var1);
         }

         Paint.paintFrameBorder(this.v + var2 * (this.s + this.u), this.w, this.s, this.t, var1);
      }

      for (int var10 = 0; var10 < 3; var10++) {
         if (this.n[var10] != null) {
            Part var3 = GameScr.ac[this.i[var10]];
            Part var4 = GameScr.ac[this.j[var10]];
            Part var5 = GameScr.ac[this.k[var10]];
            Part var6 = GameScr.ac[this.l[var10]];
            if (var3.a != null && var3.a.length >= 8) {
               for (int var7 = 0; var7 < var3.a.length; var7++) {
                  if (var3.a[var7] == null || !SmallImage.isExitsImage(var3.a[var7].a)) {
                     Char.getMyChar();
                     var3 = Char.getDefaultHead(this.p[var10]);
                     break;
                  }
               }
            } else {
               Char.getMyChar();
               var3 = Char.getDefaultHead(this.p[var10]);
            }

            int var11 = this.v + var10 * (this.s + this.u) + this.s / 2;
            boolean var8 = false;
            if (!GameCanvas.g) {
               int var9 = this.w + this.t / 2 + 16;
               SmallImage.drawSmallImage(
                  var1,
                  var6.a[Char.ea[0][3][0]].a,
                  var11 + Char.ea[0][3][1] + var6.a[Char.ea[0][3][0]].b,
                  var9 - Char.ea[0][3][2] + var6.a[Char.ea[0][3][0]].c,
                  0,
                  0
               );
               SmallImage.drawSmallImage(
                  var1,
                  var4.a[Char.ea[0][1][0]].a,
                  var11 + Char.ea[0][1][1] + var4.a[Char.ea[0][1][0]].b,
                  var9 - Char.ea[0][1][2] + var4.a[Char.ea[0][1][0]].c,
                  0,
                  0
               );
               SmallImage.drawSmallImage(
                  var1,
                  var5.a[Char.ea[0][2][0]].a,
                  var11 + Char.ea[0][2][1] + var5.a[Char.ea[0][2][0]].b,
                  var9 - Char.ea[0][2][2] + var5.a[Char.ea[0][2][0]].c,
                  0,
                  0
               );
               SmallImage.drawSmallImage(
                  var1,
                  var3.a[Char.ea[0][0][0]].a,
                  var11 + Char.ea[0][0][1] + var3.a[Char.ea[0][0][0]].b,
                  var9 - Char.ea[0][0][2] + var3.a[Char.ea[0][0][0]].c,
                  0,
                  0
               );
               if (this.h == var10) {
                  mFont.o.drawString(var1, TextGame.mq[0] + ": " + this.n[var10], GameCanvas.ac, this.w - 45, 2);
                  mFont.e.drawString(var1, TextGame.mq[1] + ": " + this.m[var10], GameCanvas.ac, this.w - 28, 2, mFont.b);
                  mFont.e.drawString(var1, this.o[var10], GameCanvas.ac, this.w - 16, 2, mFont.b);
               }
            } else {
               int var12 = this.w + this.t / 2 - 5;
               SmallImage.drawSmallImage(
                  var1,
                  var6.a[Char.ea[0][3][0]].a,
                  var11 + Char.ea[0][3][1] + var6.a[Char.ea[0][3][0]].b,
                  var12 - Char.ea[0][3][2] + var6.a[Char.ea[0][3][0]].c,
                  0,
                  0
               );
               SmallImage.drawSmallImage(
                  var1,
                  var4.a[Char.ea[0][1][0]].a,
                  var11 + Char.ea[0][1][1] + var4.a[Char.ea[0][1][0]].b,
                  var12 - Char.ea[0][1][2] + var4.a[Char.ea[0][1][0]].c,
                  0,
                  0
               );
               SmallImage.drawSmallImage(
                  var1,
                  var5.a[Char.ea[0][2][0]].a,
                  var11 + Char.ea[0][2][1] + var5.a[Char.ea[0][2][0]].b,
                  var12 - Char.ea[0][2][2] + var5.a[Char.ea[0][2][0]].c,
                  0,
                  0
               );
               SmallImage.drawSmallImage(
                  var1,
                  var3.a[Char.ea[0][0][0]].a,
                  var11 + Char.ea[0][0][1] + var3.a[Char.ea[0][0][0]].b,
                  var12 - Char.ea[0][0][2] + var3.a[Char.ea[0][0][0]].c,
                  0,
                  0
               );
               mFont.o.drawString(var1, this.n[var10], var11, this.w + this.t / 2 + 5, 2);
               mFont.e.drawString(var1, TextGame.mq[1] + ": " + this.m[var10], var11, this.w + this.t / 2 + 22, 2);
               if (GameCanvas.aa > 200) {
                  mFont.e.drawString(var1, this.o[var10], var11, this.w + this.t / 2 + 34, 2);
               }
            }
         }
      }

      super.paint(var1);
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 1000:
            this.gI();
            return;
         case 1001:
            Session_ME.gI().close();
            GameCanvas.instance.resetToLoginScr();
      }
   }
}
