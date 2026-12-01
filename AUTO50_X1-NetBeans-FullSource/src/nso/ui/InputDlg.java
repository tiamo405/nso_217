package nso.ui;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.resource.TextGame;

public final class InputDlg extends Dialog {
   private String[] b;
   public TField a;
   private int f = 40;

   public InputDlg() {
      if (GameCanvas.aa <= 176) {
         this.f = 10;
      }

      this.a = new TField();
      this.a.a = this.f + 10;
      this.a.b = GameCanvas.ab - mScreen.d - 43;
      this.a.c = GameCanvas.aa - 2 * (this.f + 10);
      this.a.d = mScreen.d + 2;
      this.a.e = true;
      super.e = this.a.l;
   }

   public final void show(String var1, Command1 var2, int var3) {
      try {
         this.a.setTemplate("");
         this.a.setIputType(var3);
         this.b = mFont.o.splitStrInLine(var1, GameCanvas.aa - (this.f << 1));
         super.c = new Command1(TextGame.ah, GameCanvas.gI(), 8882, null);
         super.d = var2;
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

         GameCanvas.aj = this;
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public final void showNoCancel(String var1, Command1 var2, int var3) {
      try {
         this.a.setTemplate("");
         this.a.setIputType(var3);
         this.b = mFont.o.splitStrInLine(var1, GameCanvas.aa - (this.f << 1));
         this.d = var2;
         this.e = null;
         if (this.d != null) {
            this.d.f = GameCanvas.aa / 2 - 35;
            this.d.g = GameCanvas.ab - 26;
         }

         GameCanvas.aj = this;
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   @Override
   public final void paint(mGraphics var1) {
      GameCanvas.an.paintInputDlg(var1, this.f, GameCanvas.ab - 77 - mScreen.f, GameCanvas.aa - (this.f << 1), 69, this.b, (Image)null);
      this.a.paint(var1);
      super.paint(var1);
   }

   @Override
   public final void keyPress(int var1) {
      this.a.keyPress(var1);
      super.keyPress(var1);
   }

   @Override
   public final void update() {
      this.a.checkTimeUseData();
      super.update();
   }
}
