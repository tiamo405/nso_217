package nso.auto;

import nso.model.Char;
import nso.model.Skill;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.Log;
import nso.util.MyVector;
import nso.util.Res;
import nso.world.ItemMap;
import nso.world.Mob;

final class ItemMagnet {
   private static final int SERVER_PICKUP_RANGE = 115;
   private static final long MIN_REQUEST_INTERVAL_MS = 300L;
   private static final long SKILL_READY_GUARD_MS = 150L;
   private static long lastRequestAt;

   private ItemMagnet() {
   }

   public static void collect(Auto var0, int var1) {
      Char var2 = Char.getMyChar();
      MyVector var3 = GameScr.vItemMap;
      if (var0 != null && var2 != null && var3 != null && var3.size() != 0 && var2.cHP > 0) {
         long var4 = System.currentTimeMillis();
         if (Log.ITEM && var4 - lastRequestAt < 300L) {
            Log.item("HUT hoan: con " + (300L - (var4 - lastRequestAt)) + "ms nhip 300ms");
         } else if (Log.ITEM && skillNeedsPriority(var2, var4)) {
            Log.item("HUT hoan: nhuong don (skill sap hoi trong 150ms) | " + skillDebug(var2, var4));
         }

         if (var4 - lastRequestAt >= 300L && !skillNeedsPriority(var2, var4)) {
            int var6 = Code.kc_nhat;
            if (var6 <= 0 || var6 > 115) {
               var6 = 115;
            }

            ItemMap var7 = null;
            int var8 = Integer.MAX_VALUE;

            for (int var9 = 0; var9 < var3.size(); var9++) {
               ItemMap var10 = elementAt(var3, var9);
               if (eligible(var10, var2, var1)) {
                  int var11 = Res.distance(var2.cx1, var2.cy1, var10.xEnd, var10.yEnd);
                  if (var11 < var6 && var11 < var8) {
                     var7 = var10;
                     var8 = var11;
                  }
               }
            }

            if (var7 != null) {
               if (Log.ITEM) {
                  Log.item(
                     "HUT do id="
                        + var7.template.id
                        + " map#"
                        + var7.itemMapID
                        + " cach "
                        + var8
                        + "px (tam hut "
                        + var6
                        + "px) | KHONG di chuyen | cach lan hut truoc "
                        + (lastRequestAt == 0L ? 0L : var4 - lastRequestAt)
                        + "ms"
                  );
               }

               lastRequestAt = var4;
               var7.k = true;
               var7.l = var4;
               Service.gI().pickItem(var7.itemMapID);
            }
         }
      }
   }

   private static String skillDebug(Char var0, long var1) {
      Mob var3 = var0.mobFocus;
      Skill var4 = Auto.my_skill;
      String var5 = var4 == null
         ? "my_skill=null"
         : "my_skill="
            + var4.template.id
            + " cd="
            + var4.coolDown
            + "ms troi="
            + (var1 - var4.lastTimeUseThisSkill)
            + "ms con="
            + (var4.coolDown - (var1 - var4.lastTimeUseThisSkill))
            + "ms";
      return var5
         + " | myskill="
         + (var0.myskill == null ? "null" : String.valueOf(var0.myskill.template.id))
         + " | muc tieu="
         + (var3 == null ? "khong" : "quai#" + var3.m + " hp=" + var3.hp + " status=" + var3.status);
   }

   private static boolean skillNeedsPriority(Char var0, long var1) {
      Mob var3 = var0.mobFocus;
      if (var3 != null && var3.hp > 0 && var3.status != 0 && var3.status != 1) {
         Skill var4 = Auto.my_skill;
         if (var4 == null) {
            return true;
         } else {
            long var5 = var4.coolDown - (var1 - var4.lastTimeUseThisSkill);
            return var5 <= 150L;
         }
      } else {
         return false;
      }
   }

   private static boolean eligible(ItemMap var0, Char var1, int var2) {
      if (var0 == null || var0.k || var0.status == 2 || var0.template == null) {
         return false;
      } else if (var1.nClass.a == 1 && var0.template.id == 218) {
         return true;
      } else {
         return !Code.check_nhatdo(var0.template) && var0.template.id != var2
            ? false
            : Code.solg_hanhtrang() > 2 || var0.template.type == 19 || var0.template.isUpToUp && Code.check_item(var0.template.id);
      }
   }

   private static ItemMap elementAt(MyVector var0, int var1) {
      try {
         return (ItemMap)var0.elementAt(var1);
      } catch (RuntimeException var3) {
         return null;
      }
   }
}
