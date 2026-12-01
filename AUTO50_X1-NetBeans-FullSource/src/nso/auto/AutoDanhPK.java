package nso.auto;

import nso.model.Char;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.MyVector;
import nso.world.TileMap;

public class AutoDanhPK extends Auto {
   private static long lastAttackTime;

   public void runDanhPK() {
      super.reset();
      this.map_auto = menu_pkam.map;
      this.khu_auto = menu_pkam.khudpk;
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
         this.attackPkTargets();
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

   private void attackPkTargets() {
      if (System.currentTimeMillis() - lastAttackTime >= 300L) {
         int var1 = my_skill != null ? my_skill.maxFight : 1;
         MyVector var2 = new MyVector();
         Char var3 = Char.getMyChar();

         for (int var4 = 0; var4 < GameScr.vCharInMap.size() && var2.size() < var1; var4++) {
            Char var5 = (Char)GameScr.vCharInMap.elementAt(var4);
            if (var5 != null
               && var5.idChar != var3.idChar
               && var5.cHP > 0
               && var5.statusMe != 14
               && var5.statusMe != 5
               && var5.statusMe != 15
               && var5.cTypePk == 3
               && Math.abs(var3.cx1 - var5.cx1) <= 50
               && Math.abs(var3.cy1 - var5.cy1) <= 50
               && !Code.check_nhom3(var5.cName)
               && !ListKO.contains(var5.cName)) {
               var2.addElement(var5);
            }
         }

         if (var2.size() > 0) {
            Service.gI().sendPlayerAttack(new MyVector(), var2, 2);
            lastAttackTime = System.currentTimeMillis();
         }
      }
   }

   @Override
   public String toString() {
      return "Auto đánh PK";
   }
}
