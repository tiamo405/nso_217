package nso.auto;

import nso.model.Char;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.world.ItemMap;
import nso.world.TileMap;

public class NhiemVu53 extends Auto {
   private static int index = 0;
   private int[] x = new int[]{535, 760};
   private int[] y = new int[]{528, 504};
   private int[] x_nam = new int[]{503, 745};
   private int[] y_nam = new int[]{528, 480};
   private static int nam_old;

   public void run() {
      super.reset();
      this.map_auto = 42;
      this.khu_auto = 0;
      nam_old = Char.getQuantityItem(347);
   }

   @Override
   protected void auto() {
      if (Auto.isDead()) {
         hoisinh(true);
      } else if (this.map_auto == TileMap.mapID) {
         if (Char.getQuantityItem(347) < 99) {
            if (Char.getMyChar().cx1 == this.x[index] && Char.getMyChar().cy1 == this.y[index]) {
               this.pickItem();
               if (Char.getQuantityItem(347) > nam_old) {
                  nam_old = Char.getQuantityItem(347);
                  index++;
                  if (index >= this.x.length) {
                     index = 0;
                     this.khu_auto++;
                     if (this.khu_auto > 29) {
                        this.khu_auto = 0;
                     }

                     this.chuyenkhu1(this.khu_auto);
                  }
               }
            } else {
               Char.move(this.x[index], this.y[index]);
            }
         } else {
            Code.popup_chat("Xong!");
            Code.mode = null;
         }
      } else {
         this.remap(42, -1, -1, -1);
      }
   }

   void pickItem() {
      for (int var1 = 0; var1 < GameScr.vItemMap.size(); var1++) {
         ItemMap var2;
         if ((var2 = (ItemMap)GameScr.vItemMap.elementAt(var1)) != null
            && !var2.k
            && var2.template.id == 347
            && var2.xEnd == this.x_nam[index]
            && var2.yEnd == this.y_nam[index]) {
            Char.getMyChar().itemFocus = var2;
            Service.gI().pickItem(var2.itemMapID);
         }
      }
   }

   @Override
   public String toString() {
      return "Auto NV 53";
   }
}
