package nso.auto;

import nso.model.Char;
import nso.world.TileMap;

public class AutoChoPK extends Auto {
   public void runChoPK() {
      super.reset();
      this.map_auto = menu_pkam.map;
      this.khu_auto = menu_pkam.khucpk;
      this.x_auto = menu_pkam.x;
      this.y_auto = menu_pkam.y;
   }

   @Override
   protected void auto() {
      if (check_dead(Char.getMyChar())) {
         hoisinh(true);
      } else if (TileMap.mapID != this.map_auto || TileMap.zoneID != this.khu_auto) {
         this.remap(this.map_auto, this.khu_auto, -1, -1);
      } else if (Char.getMyChar().cx1 == menu_pkam.x && Char.getMyChar().cy1 == menu_pkam.y) {
         Code.gkn();
      } else {
         if (menu_pkam.x != -1 && menu_pkam.y != -1) {
            Char.move(menu_pkam.x, menu_pkam.y);
         } else {
            menu_pkam.x = Char.getMyChar().cx1;
            menu_pkam.y = Char.getMyChar().cy1;
         }

         AutoUtil.sleep(500L);
      }
   }

   @Override
   public String toString() {
      return "Auto chờ PK";
   }
}
