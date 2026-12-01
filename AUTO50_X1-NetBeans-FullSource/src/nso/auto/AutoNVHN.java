package nso.auto;

import nso.model.Char;
import nso.model.TaskOrder;
import nso.screen.GameScr;
import nso.world.Mob;
import nso.world.TileMap;

public final class AutoNVHN extends Auto {
   public static boolean a;
   private static String[] w;
   private static int x;
   private TaskOrder y;

   private static void initMessages() {
      a = false;
      w = new String[]{
         "Hôm nay con đã làm hết nhiệm vụ ta giao. Hãy quay lại vào ngày hôm sau.",
         "Đây là lần nhận nhiệm vụ thứ ",
         " trong ngày hôm nay. Mỗi ngày được nhận tối đa 20 lần con nhé."
      };
   }

   public static void onServerMessage(String var0) {
      if (var0.equals(w[0])) {
         x = 21;
         AutoSignal.signalNpcQuest();
      } else {
         int var1;
         if ((var1 = var0.indexOf(w[1])) >= 0) {
            var0 = var0.substring(var1 + w[1].length(), var0.indexOf(w[2])).trim();

            try {
               x = Integer.parseInt(var0);
               return;
            } catch (NumberFormatException var3) {
            }
         }
      }
   }

   public final void resetQuest() {
      x = 0;
      this.y = Char.get_nvhn(0);
      super.reset();
      if (TileMap.isTruong(TileMap.mapID)) {
         super.map_auto = TileMap.mapID;
      } else {
         super.map_auto = 1;
      }
   }

   @Override
   public final void resetAfterLogin() {
      this.y = Char.get_nvhn(0);
   }

   @Override
   public final void auto() {
      if (x <= 20) {
         if (check_dead(Char.getMyChar())) {
            Auto.hoisinh(false);
            return;
         }

         if (TileMap.isTruong(TileMap.mapID)) {
            if (this.y == null) {
               Code.popup_chat("Nhận NV " + (x + 1) + "/20");
               GameScr.npc_b(25, 1, 0);
               AutoSignal.waitNpcQuest();
               this.y = Char.get_nvhn(0);
               return;
            }

            if (this.y.b >= this.y.c) {
               if (Code.solg_hanhtrang() <= 0) {
                  Code.popup_chat("Hành trang đầy");
                  return;
               }

               Code.popup_chat("Hoàn thành NV " + x + "/20");
               GameScr.npc_b(25, 1, 2);
               this.y = null;
               return;
            }

            Code.popup_chat("Đi làm NV " + x + "/20");
            GameScr.npc_b(25, 1, 3);
            TileMap.useTileImage();
            this.chuyenkhu1(super.khu_auto);
            return;
         }

         if (this.y != null && TileMap.mapID == this.y.g) {
            if (this.y.b >= this.y.c) {
               Auto.tusat_vdmq();
               return;
            }

            this.attack(this.y.f, 1);
            if (a) {
               Code.popup_chat("Nhiệm vụ " + x + "/20: " + this.y.b + "/" + this.y.c + " " + Mob.b[this.y.f].g);
               a = false;
               return;
            }

            return;
         }

         if (TileMap.mapID != super.map_auto) {
            if (!TileMap.isTruong(super.map_auto)) {
               super.map_auto = 1;
            }

            this.remap(super.map_auto, -2, -1, -1);
            return;
         }
      } else {
         Code.popup_chat("Hoàn thành!");
         Code.remode();
      }
   }

   @Override
   public final String toString() {
      return "Auto Nhiệm vụ hằng ngày: " + x + "/20";
   }

   static {
      initMessages();
   }
}
