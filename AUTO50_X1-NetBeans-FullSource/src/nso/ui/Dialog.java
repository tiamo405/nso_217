package nso.ui;

import nso.app.GameCanvas;
import nso.graphics.Paint;
import nso.graphics.mGraphics;

public abstract class Dialog {
   Command1 c;
   public Command1 d;
   Command1 e;

   public void paint(mGraphics var1) {
      var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
      var1.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
      Paint.paintfillDefaultBg(var1);
      Paint.paintCmdBar(var1, this.c, this.d, this.e);
   }

   public void keyPress(int var1) {
      switch (var1) {
         case -39:
         case -2:
            GameCanvas.o[8] = true;
            GameCanvas.n[8] = true;
            return;
         case -38:
         case -1:
            GameCanvas.o[2] = true;
            GameCanvas.n[2] = true;
            return;
         case -22:
         case -7:
            GameCanvas.o[13] = true;
            GameCanvas.n[13] = true;
            return;
         case -21:
         case -6:
            GameCanvas.o[12] = true;
            GameCanvas.n[12] = true;
            return;
         case -5:
         case 10:
            GameCanvas.o[5] = true;
            GameCanvas.n[5] = true;
            return;
      }
   }

   public void update() {
      if (this.d != null && (GameCanvas.n[5] || mScreen.getCmdPointerLast(this.d))) {
         GameCanvas.n[5] = false;
         GameCanvas.q = false;
         mScreen.g = -1;
         GameCanvas.r = false;
         if (this.d != null) {
            this.d.performAction();
         }

         mScreen.g = -1;
      }

      if (this.c != null && (GameCanvas.n[12] || mScreen.getCmdPointerLast(this.c))) {
         GameCanvas.n[12] = false;
         GameCanvas.q = false;
         mScreen.g = -1;
         GameCanvas.r = false;
         if (this.c != null) {
            this.c.performAction();
         }

         mScreen.g = -1;
      }

      if (this.e != null && (GameCanvas.n[13] || mScreen.getCmdPointerLast(this.e))) {
         GameCanvas.n[13] = false;
         GameCanvas.q = false;
         GameCanvas.r = false;
         mScreen.g = -1;
         if (this.e != null) {
            this.e.performAction();
         }

         mScreen.g = -1;
      }

      GameCanvas.clearKeyPressed();
      GameCanvas.clearKeyHold();
   }
}
