package nso.ui;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import nso.graphics.mGraphics;

public final class MotherCanvas extends Canvas {
   public static MotherCanvas a;
   public ChildCanvas b;
   private int c = 1;
   private int d;
   private int e;

   public MotherCanvas() {
      this.setFullScreenMode(true);
      mGraphics.b = 1;
   }

   public final void setChildCanvas(ChildCanvas var1) {
      this.b = var1;
   }

   protected final void paint(Graphics var1) {
      this.b.doPaint(var1);
   }

   protected final void keyPressed(int var1) {
      this.b.keyPressed(var1);
   }

   protected final void keyReleased(int var1) {
      this.b.mapKeyPress(var1);
   }

   protected final void pointerDragged(int var1, int var2) {
      var1 /= this.c;
      var2 /= this.c;
      this.b.pointerDragged(var1, var2);
   }

   protected final void pointerPressed(int var1, int var2) {
      var1 /= this.c;
      var2 /= this.c;
      this.b.setPopupSize(var1, var2);
   }

   protected final void pointerReleased(int var1, int var2) {
      var1 /= this.c;
      var2 /= this.c;
      this.b.pointerReleased(var1, var2);
   }

   public final int getHeight_new() {
      return this.c == 1 ? this.getHeight() : this.e;
   }

   public final int getWidth_new() {
      return this.c == 1 ? this.getWidth() : this.d;
   }
}
