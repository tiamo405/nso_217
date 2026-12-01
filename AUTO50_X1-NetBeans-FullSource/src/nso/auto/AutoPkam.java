package nso.auto;

import nso.model.Char;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.MyVector;
import nso.world.TileMap;

public class AutoPkam extends Auto {
   private static long w = 0L;
   private boolean y = false;
   public static Auto a;

   public void runPkamExp() {
      super.reset();
      this.khu_auto = menu_pkam.khudpk;
      this.map_auto = menu_pkam.map;
   }

   @Override
   protected void auto() {
      long var1 = (Char.getMyChar().cExpDown > 0L ? Char.getMyChar().cExpDown : Char.getMyChar().ae) * 100L / GameScr.exps[Char.getMyChar().cLevel];
      if ((Char.getMyChar().cExpDown <= 0L || Math.abs(var1) > 15L) && (Char.getMyChar().cExpDown > 0L || Math.abs(var1) < 0L)) {
         Service.gI().changePk(0);
         Code.popup_chat("Đã pk xong!!");
         if (a != null) {
            Code.mode = a;
            Code.autoModeGeneration++;
            a = null;
            return;
         }

         Code.remode();
      } else {
         if (Char.getMyChar().cPk <= 10 && !this.y) {
            if (check_dead(Char.getMyChar())) {
               hoisinh(true);
               return;
            }

            if (TileMap.mapID == menu_pkam.map && TileMap.zoneID == menu_pkam.khucpk) {
               if (Char.getMyChar().cx1 == menu_pkam.x && Char.getMyChar().cy1 == menu_pkam.y) {
                  if (System.currentTimeMillis() - w >= 300L) {
                     MyVector var3 = new MyVector();

                     for (int var4 = 0; var4 < GameScr.vCharInMap.size(); var4++) {
                        Char var5;
                        if ((var5 = (Char)GameScr.vCharInMap.elementAt(var4)).cHP > 0
                           && Math.abs(Char.getMyChar().cx1 - var5.cx1) <= 50
                           && Math.abs(Char.getMyChar().cy1 - var5.cy1) <= 50
                           && var3.size() <= my_skill.maxFight) {
                           var3.addElement(var5);
                           if (var5.cHP > 0 && Math.abs(Char.getMyChar().cx1 - var5.cx1) <= 50 && Math.abs(Char.getMyChar().cy1 - var5.cy1) <= 50) {
                              Service.gI().sendPlayerAttack(new MyVector(), var3, 2);
                              w = System.currentTimeMillis();
                           }
                        }
                     }
                  }

                  AutoUtil.sleep(100L);
                  return;
               }

               Service.gI().changePk(3);
               if (menu_pkam.x != -1 && menu_pkam.y != -1) {
                  Char.move(menu_pkam.x, menu_pkam.y);
               } else {
                  menu_pkam.x = Char.getMyChar().cx1;
                  menu_pkam.y = Char.getMyChar().cy1;
               }

               AutoUtil.sleep(500L);
               return;
            }

            this.remap(menu_pkam.map, menu_pkam.khucpk, -1, -1);
            return;
         }

         this.y = Char.getMyChar().cPk > 6;
         if (check_dead(Char.getMyChar())) {
            hoisinh(true);
            return;
         }

         if (TileMap.mapID != menu_pkam.map || TileMap.zoneID != menu_pkam.khudpk) {
            this.remap(menu_pkam.map, menu_pkam.khudpk, -1, -1);
            return;
         }

         if (Char.getMyChar().cx1 != menu_pkam.x || Char.getMyChar().cy1 != menu_pkam.y) {
            Service.gI().changePk(3);
            if (menu_pkam.x != -1 && menu_pkam.y != -1) {
               Char.move(menu_pkam.x, menu_pkam.y);
            } else {
               menu_pkam.x = Char.getMyChar().cx1;
               menu_pkam.y = Char.getMyChar().cy1;
            }

            AutoUtil.sleep(500L);
            return;
         }

         Code.gkn();
      }
   }

   @Override
   public String toString() {
      return "Auto PK âm";
   }
}
