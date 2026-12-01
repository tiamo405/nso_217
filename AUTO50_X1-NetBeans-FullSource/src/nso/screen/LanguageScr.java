package nso.screen;

import nso.app.GameCanvas;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.persistence.RMS;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.mScreen;
import nso.world.TileMap;

public final class LanguageScr extends mScreen implements IActionListener {
   private int h;
   private int i;
   private int j;
   private int k;
   private int l = -1;

   @Override
   public final void update() {
      GameScr.j = GameCanvas.ab;
      if (GameCanvas.at == 2) {
         GameCanvas.loadBG(0);
      } else {
         GameCanvas.loadBG(TileMap.versionMap);
      }

      super.update();
      if (GameScr.instance != null) {
         GameScr.instance = null;
      }

      if ((TileMap.versionMap = (byte)(System.currentTimeMillis() % 9L)) == 5 || TileMap.versionMap == 6) {
         TileMap.versionMap = 4;
      }

      GameScr.loadCamera(true);
      GameScr.p = 100;
      this.h = 170;
      this.i = 175;
      if (GameCanvas.aa == 128 || GameCanvas.ab <= 208) {
         this.h = 126;
         this.i = 160;
      }

      this.j = GameCanvas.aa / 2 - this.h / 2;
      this.k = GameCanvas.ab / 2 - this.i / 2;
      if (GameCanvas.ab <= 250) {
         this.k -= 10;
      }

      super.b = new Command1(GameCanvas.g ? "" : TextGame.bx, this, 1000, null);
      super.c = new Command1(TextGame.bv, GameCanvas.instance, 8885, null);
      this.l = -1;
      if (!GameCanvas.g) {
         this.l = 0;
      }

      if (GameCanvas.g && GameCanvas.aa >= 320) {
         super.b.f = GameCanvas.aa / 2 - 35;
         super.c.f = GameCanvas.aa / 2 + 88;
         super.b.g = super.c.g = GameCanvas.ab - 26;
      }
   }

   @Override
   public final void paint(mGraphics var1) {
      var1.setColor(0);
      var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
      GameCanvas.paint(var1);
      Paint.paintFrame(this.j, this.k, this.h, this.i, var1);
      var1.setColor(Paint.c);
      var1.fillRoundRect(GameCanvas.ac - mFont.o.setColor(TextGame.ad) / 2 - 12, this.k + 7, mFont.o.setColor(TextGame.ad) + 22, 24, 6, 6);
      var1.setColor(Paint.b);
      var1.drawRoundRect(GameCanvas.ac - mFont.o.setColor(TextGame.ad) / 2 - 12, this.k + 7, mFont.o.setColor(TextGame.ad) + 22, 24, 6, 6);
      mFont.o.drawString(var1, TextGame.ad, GameCanvas.ac, this.k + 12, 2);
      String[] var2 = TextGame.af;
      int var3 = this.k + 50;

      for (int var4 = 0; var4 < var2.length; var4++) {
         var1.setColor(Paint.c);
         var1.fillRect(this.j + 10, var3 + var4 * 35, this.h - 20, 28);
         var1.setColor(5720393);
         var1.drawRect(this.j + 10, var3 + var4 * 35, this.h - 20, 28);
         if (var4 == this.l) {
            var1.setColor(Paint.b);
            var1.fillRect(this.j + 10, var3 + var4 * 35, this.h - 20, 28);
            var1.setColor(11053224);
            var1.drawRect(this.j + 10, var3 + var4 * 35, this.h - 20, 28);
         }

         mFont.e.drawString(var1, var2[var4], this.j + this.h / 2, var3 + var4 * 35 + 8, 2);
      }

      super.paint(var1);
      Paint.paintCmdBar(var1, super.a, super.b, super.c);
   }

   public static void saveLanguageID(int var0) {
      RMS.saveRMSInt("indLanguage", var0);
   }

   public static int loadLanguageID() {
      boolean var0 = false;
      return RMS.loadRMSInt("indLanguage");
   }

   @Override
   public final void loadSplashScr() {
      if (++GameScr.p > GameCanvas.aa * 3 + 100) {
         GameScr.p = 100;
      }

      super.loadSplashScr();
   }

   @Override
   public final void updateKey() {
      if (GameCanvas.n[2] || GameCanvas.n[4] || GameCanvas.n[6] || GameCanvas.n[8]) {
         this.l = this.l == 0 ? 1 : 0;
      }

      if (GameCanvas.r && GameCanvas.isPointerHoldIn(this.j + 10, this.k + 45, this.h - 10, 70)) {
         if (GameCanvas.q) {
            this.l = (GameCanvas.t - (this.k + 45)) / 35;
         }

         this.perform(1000, null);
      }

      super.updateKey();
      GameCanvas.clearKeyPressed();
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 1000:
            GameCanvas.aj = null;
            RMS.clearRMS();
            GameCanvas.checkTimeUseImg();
            SelectServerScr.loadInfoIp(0);
            GameCanvas.ag.update();
      }
   }
}
