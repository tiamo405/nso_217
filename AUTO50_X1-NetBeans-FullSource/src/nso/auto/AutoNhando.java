package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.world.TileMap;

public class AutoNhando extends Auto {
   AutoNhando() {
      super.reset();
      this.map_auto = TileMap.mapID;
      this.khu_auto = TileMap.zoneID;
   }

   @Override
   protected void auto() {
      if (check_dead(Char.getMyChar())) {
         hoisinh(false);
      } else if (this.map_auto != TileMap.mapID || this.khu_auto != TileMap.zoneID) {
         this.remap(this.map_auto, this.khu_auto, -1, -1);
      } else if (GameScr.cs) {
         GameScr.gI().dj = 0;
         GameScr.cc = new Item[12];
         Service.gI().tradeItemLock(0, GameScr.cc);
         GameScr.gI().dh = 1;

         while (GameScr.gI().di != 1) {
            AutoUtil.sleep(100L);
            if (!GameScr.cs) {
               return;
            }
         }

         long var1 = System.currentTimeMillis();

         while (System.currentTimeMillis() - var1 < 5000L) {
            AutoUtil.sleep(100L);
            if (!GameScr.cs) {
               return;
            }
         }

         Service.gI().tradeAccept();
         GameScr.gI().dh = 2;

         while (GameScr.cs) {
            AutoUtil.sleep(100L);
         }
      }
   }

   @Override
   public String toString() {
      return "Auto nhận đồ";
   }
}
