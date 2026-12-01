package nso.auto;

import nso.model.Char;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.world.Npc;
import nso.world.TileMap;

final class chuyenkhu implements Runnable {
   private final int a;

   chuyenkhu(int var1) {
      this.a = var1;
   }

   @Override
   public final void run() {
      Npc var1 = GameScr.npc_i(13);
      int var2 = -1;
      if (var1 != null && var1.statusMe != 15) {
         if (Math.abs(var1.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var1.cy1 - Char.getMyChar().cy1) > 22) {
            Char.move(var1.cx1, var1.cy1);
         }
      } else {
         if (TileMap.mapID != 99 && TileMap.mapID != 103 && TileMap.mapID != 134 && TileMap.mapID != 135 && TileMap.mapID != 136 && TileMap.mapID != 137) {
            return;
         }

         if ((var2 = Code.index_item(37)) < 0 && (var2 = Code.index_item(35)) < 0) {
            return;
         }
      }

      long var3 = Auto.zoneCdRemainMs();
      if (var3 > 0L) {
         AutoUtil.sleep(var3);
      }

      Service.gI().requestChangeZone(this.a, var2);

      try {
         Thread.sleep(100L);
      } catch (InterruptedException var6) {
         var6.printStackTrace();
      }
   }
}
