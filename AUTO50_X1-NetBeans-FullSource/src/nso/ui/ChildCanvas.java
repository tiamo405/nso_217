package nso.ui;

import javax.microedition.lcdui.Graphics;

public abstract class ChildCanvas {
   protected abstract void doPaint(Graphics var1);

   public abstract void keyPressed(int var1);

   public abstract void mapKeyPress(int var1);

   protected abstract void pointerDragged(int var1, int var2);

   protected abstract void setPopupSize(int var1, int var2);

   protected abstract void pointerReleased(int var1, int var2);
}
