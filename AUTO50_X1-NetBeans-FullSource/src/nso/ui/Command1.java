package nso.ui;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.screen.GameScr;

public final class Command1 {
   public String a;
   public String[] b;
   public IActionListener c;
   public int d;
   public Image e;
   public int f = 0;
   public int g = 0;
   public int h = mScreen.e;
   public int i = mScreen.f;
   public boolean j = false;
   public Object k;

   public Command1(String var1, IActionListener var2, int var3, Object var4, int var5, int var6) {
      this.a = var1;
      this.d = var3;
      this.c = var2;
      this.k = var4;
      this.f = var5;
      this.g = var6;
      this.h = mScreen.e;
      this.i = mScreen.f;
   }

   public Command1(String var1, IActionListener var2, int var3, Object var4) {
      this.a = var1;
      this.d = var3;
      this.c = var2;
      this.k = var4;
   }

   public Command1(String var1, int var2, Object var3) {
      this.a = var1;
      this.d = var2;
      this.k = var3;
   }

   public Command1(String var1, int var2) {
      this.a = var1;
      this.d = var2;
   }

   public Command1(String var1, int var2, int var3, int var4) {
      this.a = var1;
      this.d = 0;
      this.f = var3;
      this.g = var4;
   }

   public final void performAction() {
      if (this.d > 0) {
         if (this.c != null) {
            this.c.perform(this.d, this.k);
            return;
         }

         GameScr.gI().actionPerform(this.d, this.k);
      }
   }

   public final void paint(mGraphics var1) {
      if (this.e != null) {
         var1.drawImage(this.e, this.f + mGraphics.getImageWidth(this.e) / 2, this.g + mGraphics.getImageHeight(this.e) / 2, 3);
      } else {
         if (this.a != "") {
            if (!this.j) {
               var1.drawImage(GameScr.ea, this.f, this.g, 0);
            } else {
               var1.drawImage(GameScr.eb, this.f, this.g, 0);
            }
         }

         mFont.d.drawString(var1, this.a, this.f + 36, this.g + 6, 2);
      }
   }

   public final boolean isClicked() {
      this.j = false;
      if (GameCanvas.isPointerHoldIn(this.f - 3, this.g - 3, this.h + 6, this.i + 6)) {
         if (GameCanvas.p) {
            this.j = true;
         }

         if (GameCanvas.r && GameCanvas.q) {
            return true;
         }
      }

      return false;
   }

   public final void updatePointer() {
      if (this.f > 0 && this.g > 0 && this.isClicked()) {
         this.performAction();
         GameCanvas.p = false;
         this.j = false;
      }
   }
}
