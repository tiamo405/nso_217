package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.model.ItemOption;

public final class ItemFilterPolicy {
   public static final int SKIP_NULL = 0;
   public static final int KEEP_UPGRADED = 1;
   public static final int FILTER_MANUAL_LIST = 2;
   public static final int SKIP_KEEP_FINAL = 3;
   public static final int WAIT_ACTION_COOLDOWN = 4;
   public static final int FILTER_LOW_STONE = 5;
   public static final int KEEP_FINAL = 6;
   public static final int FILTER_LOW_EQUIP = 7;
   public static final int KEEP_LOW_EQUIP = 8;
   public static final int NEED_INFO = 9;
   public static final int KEEP_OPTION_85 = 10;
   public static final int KEEP_DIVINE_PRICED = 11;
   public static final int FILTER_DIVINE_ZERO_PRICE = 12;
   public static final int FILTER_5Y = 13;
   public static final int FILTER_NO_CATEGORY_2 = 14;
   public static final int FILTER_TYPE1_MISSING_0_1 = 15;
   public static final int FILTER_TYPE1_MISSING_8_9 = 16;
   public static final int FILTER_TYPE1_MISSING_10 = 17;
   public static final int FILTER_MISSING_6_7 = 18;
   public static final int FILTER_FEWER_TWO_CATEGORY_0 = 19;
   public static final int FILTER_TYPE8_MISSING_16 = 20;
   public static final int SKIP_NOT_AT_VILLAGE = 21;
   public static final int SKIP_ITEM_LOCKED_DROP = 22;
   public static final int SKIP_AUTO_NV10 = 23;
   public static final int SKIP_PK = 24;
   public static final int SKIP_NOT_TANSAT = 25;
   public static final int SKIP_LOCKED = 26;
   public static final int SKIP_NOT_MODE3_CANDIDATE = 27;
   public static final int SKIP_UPGRADED = 28;
   public static final int SELL_MANY = 29;
   public static final int KEEP_NOT_5Y = 30;
   public static final int IN_FLIGHT = 31;
   public static final int SLOT_MISMATCH = 32;
   public static final int SKIP_AUTO50 = 33;
   public static final long ACTION_COOLDOWN_MS = 5000L;
   public static final long INFO_RETRY_MS = 5000L;

   private ItemFilterPolicy() {
   }

   public static boolean isFilterDecision(int var0) {
      return var0 == 2
         || var0 == 5
         || var0 == 7
         || var0 == 12
         || var0 == 13
         || var0 == 14
         || var0 == 15
         || var0 == 16
         || var0 == 17
         || var0 == 18
         || var0 == 19
         || var0 == 20;
   }

   public static boolean isKeepFinalDecision(int var0) {
      return var0 == 1 || var0 == 10 || var0 == 11 || var0 == 6;
   }

   public static boolean containsManualDeleteId(short var0) {
      short[] var1 = Code.listItemDel;

      for (int var2 = 0; var2 < var1.length; var2++) {
         if (var1[var2] > 0 && var0 == var1[var2]) {
            return true;
         }
      }

      return false;
   }

   public static int classifyCommon(Item var0, long var1) {
      if (var0 != null && var0.template != null) {
         byte var3 = var0.template.type;
         short var4 = var0.template.id;
         if (var3 == 26) {
            return var4 >= 0 && var4 <= 3 ? 5 : 6;
         } else if (var0.upgrade > 0 && var0.template.level < 100) {
            return 1;
         } else if (containsManualDeleteId(var4)) {
            return 2;
         } else if (var0.filterKeepFinal) {
            return 3;
         } else if (var1 - var0.filterLastActionAt < 5000L) {
            return 4;
         } else if (var3 < 10 || var3 >= 29 && var3 <= 32) {
            if (var3 < 10 && !Char.nhat_tbi) {
               return var0.template.level < 50 && var4 <= 780 ? 7 : 8;
            } else if (!var0.filterInfoLoaded) {
               return 9;
            } else if (hasOptionId(var0, 85)) {
               return 10;
            } else if (var3 >= 29 && var3 <= 32) {
               return var0.saleCoinLock != 0 ? 11 : 12;
            } else if (var0.saleCoinLock == 5 && var4 <= 780) {
               return 13;
            } else if (countOptionCategory(var0, 2) == 0) {
               return 14;
            } else if (var3 == 1) {
               if (!hasOptionId(var0, 0) || !hasOptionId(var0, 1)) {
                  return 15;
               } else if (!hasOptionId(var0, 8) && !hasOptionId(var0, 9)) {
                  return 16;
               } else {
                  return !hasOptionId(var0, 10) ? 17 : 6;
               }
            } else if (!hasOptionId(var0, 6) || !hasOptionId(var0, 7)) {
               return 18;
            } else if (countOptionCategory(var0, 0) < 2) {
               return 19;
            } else {
               return var3 == 8 && !hasOptionId(var0, 16) ? 20 : 6;
            }
         } else {
            return 6;
         }
      } else {
         return 0;
      }
   }

   public static boolean isMode3EquipWindow(Item var0) {
      return var0 != null && var0.template != null && var0.template.type >= 0 && var0.template.type <= 9 && var0.template.id < 780;
   }

   public static int classifyMode3Drop(Item var0, long var1) {
      if (var0 == null || var0.template == null) {
         return 0;
      } else if (var0.isLock) {
         return 26;
      } else if (var0.filterKeepFinal) {
         return 3;
      } else if (var1 - var0.filterLastActionAt < 5000L) {
         return 4;
      } else if (!isMode3EquipWindow(var0)) {
         return 27;
      } else if (!var0.filterInfoLoaded) {
         return 9;
      } else {
         return var0.saleCoinLock == 5 ? 13 : 30;
      }
   }

   public static int classifyMode3Sell(Item var0) {
      if (var0 == null || var0.template == null) {
         return 0;
      } else if (!isMode3EquipWindow(var0)) {
         return 27;
      } else {
         return var0.upgrade > 0 ? 28 : 29;
      }
   }

   public static boolean isMode3SellEligible(Item var0) {
      return classifyMode3Sell(var0) == 29;
   }

   public static String reasonText(int var0) {
      switch (var0) {
         case 0:
            return "SKIP_NULL";
         case 1:
            return "KEEP_UPGRADED";
         case 2:
            return "FILTER_MANUAL_LIST";
         case 3:
            return "SKIP_KEEP_FINAL";
         case 4:
            return "WAIT_ACTION_COOLDOWN";
         case 5:
            return "FILTER_LOW_STONE";
         case 6:
            return "KEEP_FINAL";
         case 7:
            return "FILTER_LOW_EQUIP";
         case 8:
            return "KEEP_LOW_EQUIP";
         case 9:
            return "NEED_INFO";
         case 10:
            return "KEEP_OPTION_85";
         case 11:
            return "KEEP_DIVINE_PRICED";
         case 12:
            return "FILTER_DIVINE_ZERO_PRICE";
         case 13:
            return "FILTER_5Y";
         case 14:
            return "FILTER_NO_CATEGORY_2";
         case 15:
            return "FILTER_TYPE1_MISSING_0_1";
         case 16:
            return "FILTER_TYPE1_MISSING_8_9";
         case 17:
            return "FILTER_TYPE1_MISSING_10";
         case 18:
            return "FILTER_MISSING_6_7";
         case 19:
            return "FILTER_FEWER_TWO_CATEGORY_0";
         case 20:
            return "FILTER_TYPE8_MISSING_16";
         case 21:
            return "SKIP_NOT_AT_VILLAGE";
         case 22:
            return "SKIP_ITEM_LOCKED_DROP";
         case 23:
            return "SKIP_AUTO_NV10";
         case 24:
            return "SKIP_PK";
         case 25:
            return "SKIP_NOT_TANSAT";
         case 26:
            return "SKIP_LOCKED";
         case 27:
            return "SKIP_NOT_MODE3_CANDIDATE";
         case 28:
            return "SKIP_UPGRADED";
         case 29:
            return "SELL_MANY";
         case 30:
            return "KEEP_NOT_5Y";
         case 31:
            return "IN_FLIGHT";
         case 32:
            return "SLOT_MISMATCH";
         case 33:
            return "SKIP_AUTO50";
         default:
            return "UNKNOWN_" + var0;
      }
   }

   private static boolean hasOptionId(Item var0, int var1) {
      if (var0.options == null) {
         return false;
      } else {
         for (int var2 = 0; var2 < var0.options.size(); var2++) {
            ItemOption var3 = (ItemOption)var0.options.elementAt(var2);
            if (var3 != null && var3.c != null && var3.c.a == var1) {
               return true;
            }
         }

         return false;
      }
   }

   private static int countOptionCategory(Item var0, int var1) {
      if (var0.options == null) {
         return 0;
      } else {
         int var2 = 0;

         for (int var3 = 0; var3 < var0.options.size(); var3++) {
            ItemOption var4 = (ItemOption)var0.options.elementAt(var3);
            if (var4 != null && var4.c != null && var4.c.c == var1) {
               var2++;
            }
         }

         return var2;
      }
   }
}
