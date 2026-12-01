package nso.auto;

import nso.effect.Effect;
import nso.model.Char;

public final class BinhHelper {
   private static final long CD_MP = 500L;
   private static final long CD_HP = 2000L;
   private static final long CHO_SERVER_MS = 1000L;
   private static long mpGuiLuc = 0L;
   private static int mpSnapshot = -1;
   private static long hpGuiLuc = 0L;
   private static int hpSnapshot = -1;

   private BinhHelper() {
   }

   private static boolean trangThaiChoPhep(Char var0) {
      return var0 != null && var0.statusMe != 14 && var0.statusMe != 5 && var0.cHP > 0;
   }

   private static boolean dangChoServer(long var0, int var2, int var3, long var4) {
      if (var0 == 0L) {
         return false;
      } else {
         return var3 > var2 ? false : var4 - var0 < 1000L;
      }
   }

   private static boolean dangHoiMau(Char var0) {
      int var1 = (int)(System.currentTimeMillis() / 1000L);

      for (int var2 = 0; var2 < var0.by.size(); var2++) {
         Effect var3;
         if ((var3 = (Effect)var0.by.elementAt(var2)).e.a == 21 && var3.c - (var1 - var3.b) >= 2) {
            return true;
         }
      }

      return false;
   }

   public static boolean dungBinhMp() {
      Char var0 = Char.getMyChar();
      if (Char.dungmp && trangThaiChoPhep(var0)) {
         long var1 = System.currentTimeMillis();
         if (var1 - mpGuiLuc < 500L || dangChoServer(mpGuiLuc, mpSnapshot, var0.cMP, var1)) {
            return false;
         } else if (!var0.doUsePotion(17)) {
            return false;
         } else {
            mpGuiLuc = var1;
            mpSnapshot = var0.cMP;
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean dangChoBinhMp() {
      Char var0 = Char.getMyChar();
      return var0 != null && dangChoServer(mpGuiLuc, mpSnapshot, var0.cMP, System.currentTimeMillis());
   }

   public static boolean dungBinhHp() {
      Char var0 = Char.getMyChar();
      if (Char.dunghp && trangThaiChoPhep(var0)) {
         long var1 = System.currentTimeMillis();
         if (var1 - hpGuiLuc < 2000L || dangChoServer(hpGuiLuc, hpSnapshot, var0.cHP, var1)) {
            return false;
         } else if (!dangHoiMau(var0) && var0.doUsePotion(16)) {
            hpGuiLuc = var1;
            hpSnapshot = var0.cHP;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void reset() {
      mpGuiLuc = 0L;
      mpSnapshot = -1;
      hpGuiLuc = 0L;
      hpSnapshot = -1;
   }
}
