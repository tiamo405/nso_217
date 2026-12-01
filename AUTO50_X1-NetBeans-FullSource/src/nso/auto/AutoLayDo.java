package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.protocol.Service;
import nso.screen.GameScr;

public class AutoLayDo extends Auto {
   private int idvp;

   public AutoLayDo(int var1) {
      this.reset();
      this.idvp = var1;
   }

   @Override
   protected void auto() {
      if (check_dead(Char.getMyChar())) {
         hoisinh(false);
      } else {
         if (GameScr.npc_i(5) != null
            && (Math.abs(GameScr.npc_i(5).cx1 - Char.getMyChar().cx1) > 22 || Math.abs(GameScr.npc_i(5).cy1 - Char.getMyChar().cy1) > 22)) {
            Char.move(GameScr.npc_i(5).cx1, GameScr.npc_i(5).cy1);
         }

         GameScr.gI().doOpenUI(4);
         if (Code.solg_hanhtrang() > 0) {
            for (int var1 = 0; var1 < Char.getMyChar().arrItemBox.length; var1++) {
               Item var2 = Char.getMyChar().arrItemBox[var1];
               if (this.idvp == -1) {
                  if (var2 != null) {
                     Service.gI().itemBoxToBag(var2.indexUI);
                     AutoUtil.sleep(10L);
                  }
               } else if (var2 != null && var2.template.id == this.idvp) {
                  Service.gI().itemBoxToBag(var2.indexUI);
                  AutoUtil.sleep(10L);
               }
            }
         }

         AutoUtil.sleep(1000L);
         Code.mode = null;
      }
   }

   @Override
   public String toString() {
      return "Lấy đồ";
   }
}
