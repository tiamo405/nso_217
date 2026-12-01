package nso.ui;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.util.MyVector;

public final class Input2Dlg extends Dialog implements IActionListener {
   private String[] f;
   public TField a;
   public TField b;
   private int g;
   private int h;
   private int i;
   private int j;

   public Input2Dlg() {
      new Command1("", 1000, null);
      this.a = new TField();
      this.b = new TField();
   }

   public final void setTitle(String var1, String var2) {
      this.j = mFont.o.setColor(var1) > mFont.o.setColor(var2) ? mFont.o.setColor(var1) : mFont.o.setColor(var2);
      this.g = 40;
      this.h = 0;
      if (GameCanvas.aa <= 176) {
         this.g = 10;
      }

      this.a.a = this.g + this.j + 10;
      this.a.b = GameCanvas.ab - 2 * mScreen.d - 50;
      this.a.c = GameCanvas.aa - 2 * this.g - this.j - 20;
      this.a.d = mScreen.d + 2;
      this.a.e = true;
      this.a.f = var1;
      this.b.a = this.g + this.j + 10;
      this.b.b = GameCanvas.ab - mScreen.d - 43;
      this.b.c = GameCanvas.aa - 2 * this.g - this.j - 20;
      this.b.d = mScreen.d + 2;
      this.b.f = var2;
      super.e = this.a.l;
   }

   public final void show(String var1, Command1 var2, Command1 var3, int var4, int var5) {
      this.a.setTemplate("");
      this.a.setIputType(var4);
      this.b.setTemplate("");
      this.b.setIputType(var5);
      this.f = mFont.o.splitStrInLine(var1, GameCanvas.aa - this.g * 3);
      MyVector var6 = mFont.o.splitFontVector(var1, GameCanvas.aa - this.g * 3);
      this.i = var6.size();
      super.c = var2;
      super.d = var3;
      GameCanvas.aj = this;
   }

   @Override
   public final void paint(mGraphics var1) {
      GameCanvas.an
         .paintInputDlg(var1, this.g, GameCanvas.ab - 85 - mScreen.f - this.i * 13, GameCanvas.aa - (this.g << 1), 80 + this.i * 13, this.f, (Image)null);
      mFont.o.drawString(var1, this.a.f + ": ", this.a.a - this.j - 5, this.a.b + 5, 0);
      this.a.paint(var1);
      var1.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
      mFont.o.drawString(var1, this.b.f + ": ", this.b.a - this.j - 5, this.b.b + 5, 0);
      this.b.paint(var1);
      super.paint(var1);
   }

   @Override
   public final void keyPress(int var1) {
      if (this.h == 0) {
         this.a.keyPress(var1);
      } else {
         this.b.keyPress(var1);
      }

      super.keyPress(var1);
   }

   @Override
   public final void update() {
      if (GameCanvas.n[2]) {
         this.h = 0;
      }

      if (GameCanvas.n[8]) {
         this.h = 1;
      }

      if (this.h == 0) {
         this.a.e = true;
         this.b.e = false;
         super.e = this.a.l;
         this.a.checkTimeUseData();
      } else {
         this.a.e = false;
         this.b.e = true;
         super.e = this.b.l;
         this.b.checkTimeUseData();
      }

      if (GameCanvas.g && GameCanvas.r && GameCanvas.q) {
         if (GameCanvas.isPointerHoldIn(this.a.a, this.a.b, this.a.c, this.a.d)) {
            this.h = 0;
         }

         if (GameCanvas.isPointerHoldIn(this.b.a, this.b.b, this.b.c, this.b.d)) {
            this.h = 1;
         }
      }

      if (super.c != null) {
         super.c.f = GameCanvas.aa / 2 - 160;
         super.c.g = GameCanvas.ab - 26;
      }

      if (super.d != null) {
         super.d.f = GameCanvas.aa / 2 - 35;
         super.d.g = GameCanvas.ab - 26;
      }

      if (super.e != null) {
         super.e.f = GameCanvas.aa / 2 + 88;
         super.e.g = GameCanvas.ab - 26;
      }

      super.update();
   }

   @Override
   public final void perform(int var1, Object var2) {
   }
}
