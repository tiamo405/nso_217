package nso.auto;

import nso.model.Char;
import nso.world.TileMap;

public class AutoDanhNguoi extends Auto {
   public int type_akn;

   public void start(int var1) {
      super.reset();
      this.map_auto = TileMap.mapID;
      this.khu_auto = TileMap.zoneID;
      this.type_akn = var1;
   }

   @Override
   protected void auto() {
      if (check_dead(Char.getMyChar())) {
         hoisinh(true);
      } else {
         if (Char.remap && (TileMap.mapID != this.map_auto || TileMap.zoneID != this.khu_auto)) {
            this.remap(this.map_auto, this.khu_auto, -1, -1);
            return;
         }

         this.akn(this.type_akn);
      }
   }

   @Override
   public String toString() {
      return "Auto đánh người(" + (this.type_akn == 1 ? "Tele" : "Di chuyển") + ")";
   }
}
