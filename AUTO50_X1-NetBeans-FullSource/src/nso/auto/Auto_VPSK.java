package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.world.Mob;
import nso.world.TileMap;

public class Auto_VPSK extends Auto {
   private int idvp;
   private int type;
   public static int idboss;

   public void run(int var1, int var2) {
      super.reset();
      this.idvp = var1;
      this.map_auto = TileMap.mapID;
      this.khu_auto = TileMap.zoneID;
      this.type = var2;
   }

   void locdo() {
      Char var1 = Char.getMyChar();

      for (int var2 = 0; var2 < var1.arrItemBag.length; var2++) {
         Item var3 = var1.arrItemBag[var2];
         if (var3 != null && !var3.isLock && ItemFilterPolicy.containsManualDeleteId(var3.template.id) && ItemFilterEngine.sendVpskDrop(var3.indexUI, var3)) {
            AutoUtil.sleep(50L);
         }
      }
   }

   boolean checkdel() {
      Char var1 = Char.getMyChar();

      for (int var2 = 0; var2 < var1.arrItemBag.length; var2++) {
         Item var3 = var1.arrItemBag[var2];

         for (int var4 = 0; var4 < Code.listItemDel.length; var4++) {
            if (var3 != null && Code.listItemDel[var4] > 0 && var3.template.id == Code.listItemDel[var4] && !var3.isLock) {
               return true;
            }
         }
      }

      return false;
   }

   private static Mob boss() {
      Mob var0 = null;

      for (int var1 = 0; var1 < GameScr.vMob.size(); var1++) {
         Mob var2;
         if ((var2 = (Mob)GameScr.vMob.elementAt(var1)).status != 0 && var2.status != 1 && var2.s == idboss) {
            var0 = var2;
         }
      }

      return var0;
   }

   @Override
   protected void auto() {
      if (check_dead(Char.getMyChar())) {
         if (Char.remap) {
            hoisinh(false);
         }
      } else {
         if (Char.getMyChar().isHuman && Char.dung_pthan) {
            this.switchPthan();
            return;
         }

         if (this.map_auto == TileMap.mapID && this.khu_auto == TileMap.zoneID) {
            if (Code.solg_hanhtrang() <= 5) {
               if (this.checkdel()) {
                  this.locdo();
                  AutoUtil.sleep(200L);
               }

               return;
            }

            if (this.type == 0) {
               if (Code.check_item(this.idvp)) {
                  if (boss() == null) {
                     Service.gI().useItem(Code.get_item(this.idvp).indexUI);
                     AutoUtil.sleep(300L);
                  } else {
                     this.attack(idboss, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                  }
               } else {
                  Code.popup_chat("Đã hết vật phẩm cần sử dụng");
                  Code.mode = null;
               }
            }

            if (this.type == 1) {
               if (Code.check_item(this.idvp)) {
                  Service.gI().useItem(Code.get_item(this.idvp).indexUI);
                  AutoUtil.sleep(25L);
               } else {
                  Code.popup_chat("Đã hết vật phẩm cần sử dụng");
                  Code.mode = null;
               }
            }
         } else {
            this.remap(this.map_auto, this.khu_auto, -1, -1);
         }
      }
   }

   @Override
   public String toString() {
      return "Auto vpsk";
   }
}
