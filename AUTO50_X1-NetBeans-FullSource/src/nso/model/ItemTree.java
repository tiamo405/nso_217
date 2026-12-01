package nso.model;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.graphics.mGraphics;
import nso.world.TileMap;

public final class ItemTree {
   public int a;
   private int b;
   private int c;

   public ItemTree(int var1, int var2) {
      this.b = var1 * 24 + 12;
      this.c = var2 * 24 + 24 + 3;
   }

   private Object getImageFromHash() {
      Object var1;
      return (var1 = TileMap.w.getValue(String.valueOf(this.a))) != null ? var1 : null;
   }

   public final void paint(mGraphics var1) {
      if (!GameCanvas.a && this.getImageFromHash() != null) {
         var1.drawImage((Image)this.getImageFromHash(), this.b, this.c, 33);
      }
   }
}
