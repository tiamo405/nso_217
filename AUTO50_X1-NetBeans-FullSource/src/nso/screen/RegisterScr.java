package nso.screen;

import nso.app.GameCanvas;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.Scroll;
import nso.ui.ScrollResult;
import nso.ui.TField;
import nso.ui.mScreen;

public final class RegisterScr extends mScreen implements IActionListener {
   public static RegisterScr h;
   private int j;
   private int k;
   private int l;
   private int m;
   private int n;
   private int o;
   private int p;
   private TField[] q = new TField[7];
   private String[] r = new String[]{
      "Họ và tên",
      "Ngày-tháng-năm sinh",
      "Địa chỉ thường trú",
      "CMND",
      "Ngày cấp(dd-mm-yyyy)",
      "Nơi cấp",
      "Số điện thoại, địa chỉ thư điện tử (nếu có).",
      "* Dưới 18 tuổi chỉ có thể chơi 180p 1 ngày"
   };
   private String[] s = new String[]{"", "", "", "", "", "", "", ""};
   public Scroll i = new Scroll();

   public RegisterScr() {
      h = this;
      this.j = GameCanvas.ac - 100;
      this.k = 10;
      this.l = 200;
      this.m = GameCanvas.ab - 40;
      this.n = this.l - 40;
      this.o = GameCanvas.ac - this.n / 2;

      for (int var1 = 0; var1 < this.q.length; var1++) {
         this.q[var1] = new TField();
         this.q[var1].k = this.r[var1];
         this.q[var1].a = this.o;
         this.q[var1].b = (var1 + 1) * 50;
         this.q[var1].c = this.n;
         this.q[var1].d = mScreen.d + 2;
         this.q[var1].e = false;
         this.q[var1].setIputType(3);
         this.q[var1].setTemplate(this.s[var1]);
         if (var1 == 0) {
            this.q[var1].e = true;
         }
      }

      super.a = new Command1(TextGame.ci, this, 1, null);
   }

   @Override
   public final void loadSplashScr() {
      super.loadSplashScr();
      if (++GameScr.p > GameCanvas.aa * 3 + 100) {
         GameScr.p = 100;
      }

      for (int var1 = 0; var1 < this.q.length; var1++) {
         this.q[var1].checkTimeUseData();
      }

      new ScrollResult();
      ScrollResult var2 = null;
      if ((var2 = this.i.updateKeyScrollUpDown()).a || var2.c) {
         this.p = (byte)var2.b;
      }

      this.i.updatecm();
      var2.getClass();
      if (this.p == -1) {
         for (int var3 = 0; var3 < this.q.length; var3++) {
            this.q[var3].e = false;
         }
      }
   }

   @Override
   public final void keyPress(int var1) {
      super.keyPress(var1);

      for (int var2 = 0; var2 < this.q.length; var2++) {
         if (this.q[var2].e) {
            this.q[var2].keyPress(var1);
         }
      }
   }

   @Override
   public final void updateKey() {
      if (GameCanvas.n[2]) {
         this.p--;
         if (this.p < 0) {
            this.p = this.r.length;
         }

         this.i.moveTo(this.p * this.i.h);
      } else if (GameCanvas.n[8]) {
         this.p++;
         if (this.p > this.r.length) {
            this.p = 0;
         }

         this.i.moveTo(this.p * this.i.h);
      }

      if (GameCanvas.n[2] || GameCanvas.n[8]) {
         GameCanvas.clearKeyPressed();

         for (int var1 = 0; var1 < this.q.length; var1++) {
            this.q[var1].e = false;
         }

         if (this.p < this.q.length) {
            this.q[this.p].e = true;
         }

         this.i.moveTo(this.p * this.i.h);
      }

      if (GameCanvas.isPointerHoldIn(this.j, this.k, this.l, this.m) && GameCanvas.r) {
         for (int var2 = 0; var2 < this.q.length; var2++) {
            if (GameCanvas.isPointerHoldIn(this.q[var2].a, this.q[var2].b, this.q[var2].c, this.q[var2].d)) {
               this.p = var2;
            }
         }
      }

      super.updateKey();
      GameCanvas.clearKeyPressed();
   }

   @Override
   public final void paint(mGraphics var1) {
      var1.setColor(0);
      var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
      GameCanvas.paint(var1);
      Paint.paintFrame(this.j, this.k, this.l, this.m, var1);
      mFont.e.drawString(var1, TextGame.ci, GameCanvas.ac, this.k + 10, 2);
      this.i.setStyle(this.r.length, 50, this.j, this.k + 25, this.l, this.m - 25, true, 0);
      this.i.setClip(var1, this.j, this.k + 25, this.l, this.m - 25);

      for (int var2 = 0; var2 < this.r.length; var2++) {
         if (var2 != this.r.length - 1) {
            mFont.j.drawString(var1, this.r[var2], GameCanvas.ac, (var2 + 1) * 50 - 13, 2);
         } else {
            mFont.l.drawString(var1, this.r[var2], GameCanvas.ac, (var2 + 1) * 50 - 13, 2);
         }
      }

      for (int var3 = 0; var3 < this.q.length; var3++) {
         this.q[var3].paint_NonSetClip(var1);
      }

      super.paint(var1);
   }

   @Override
   public final void update() {
      super.update();
      this.i.clear();
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 1:
            Service.gI()
               .info_Kiemduyet(
                  this.q[0].getTemplate(),
                  this.q[1].getTemplate(),
                  this.q[2].getTemplate(),
                  this.q[3].getTemplate(),
                  this.q[4].getTemplate(),
                  this.q[5].getTemplate(),
                  this.q[6].getTemplate()
               );
            GameCanvas.isKiemduyet_info = false;
            GameScr.gI().update();
      }
   }
}
