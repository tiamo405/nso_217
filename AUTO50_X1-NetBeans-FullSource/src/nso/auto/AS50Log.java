package nso.auto;

import nso.model.Char;
import nso.model.Task;
import nso.util.Log;
import nso.world.TileMap;

public final class AS50Log {
   private static final long GIU_THROTTLE_MS = 15000L;
   private static int sessionId;
   private static String pha = "OFF";
   private static long phaAt;
   private static String giuLast;
   private static long giuAt;
   private static final String[] PKT_DOI_TUI = new String[]{
      "useItem",
      "buyItem",
      "saleItem",
      "upgradeItem",
      "itemBodyToBag",
      "itemBagToBox",
      "crystalCollectLock",
      "upPotential",
      "upSkill",
      "pickItem",
      "getTask",
      "menu",
      "openMenu"
   };
   private static final String[] PKT_KHONG_DOI_TUI = new String[]{"sendPlayerAttack", "outParty", "chatParty", "requestChangeZone"};
   private static int tickDem;
   private static String tickDau;
   private static int tickChongMax;
   private static int tickChongSoLan;

   private AS50Log() {
   }

   public static boolean on() {
      return Log.AS50;
   }

   public static void setOn(boolean var0) {
      Log.AS50 = var0;
   }

   public static int session() {
      return sessionId;
   }

   public static void reset() {
      pha = "OFF";
      phaAt = System.currentTimeMillis();
      giuLast = null;
      giuAt = 0L;
   }

   static int newSession() {
      sessionId++;
      reset();
      return sessionId;
   }

   static String ctx() {
      StringBuffer var0 = new StringBuffer(96);

      try {
         Char var1 = Char.getMyChar();
         if (var1 == null) {
            return "t?/b? lv? m" + TileMap.mapID + " k" + TileMap.zoneID;
         }

         Task var2 = var1.ca;
         var0.append('t').append(var1.ctaskId).append("/b").append(var2 == null ? -1 : var2.a);
         if (var2 != null && var2.b != null && var2.a >= 0 && var2.a < var2.b.length && var2.b[var2.a] != -1) {
            var0.append('(').append(var2.f).append('/').append(var2.b[var2.a]).append(')');
         }

         var0.append(" lv").append(var1.cLevel);
         var0.append(" m").append(TileMap.mapID).append(" k").append(TileMap.zoneID);
         var0.append(" (").append(var1.cx1).append(',').append(var1.cy1).append(')');
         var0.append(" hp=").append(phanTram(var1.cHP, var1.cMaxHP)).append('%');
         var0.append(" mp=").append(phanTram(var1.cMP, var1.cMaxMP)).append('%');
         var0.append(" tui=").append(oTrong()).append('/').append(var1.arrItemBag == null ? 0 : var1.arrItemBag.length);
         var0.append(" yen=").append(var1.yen);
      } catch (Throwable var3) {
         var0.append("ctx-loi");
      }

      return var0.toString();
   }

   static int oTrong() {
      try {
         Char var0 = Char.getMyChar();
         return var0 != null && var0.arrItemBag != null ? Code.solg_hanhtrang() : -1;
      } catch (Throwable var1) {
         return -1;
      }
   }

   private static int phanTram(int var0, int var1) {
      return var1 > 0 ? (int)(var0 * 100L / var1) : -1;
   }

   private static void ghi(String var0, String var1) {
      if (Log.AS50) {
         StringBuffer var2 = new StringBuffer(160);
         var2.append("[AS50] s=").append(sessionId).append(' ').append(ctx());
         var2.append(" p=").append(pha);
         var2.append(" in=").append(phaAt > 0L ? System.currentTimeMillis() - phaAt : 0L).append("ms | ").append(var0);
         if (var1 != null && var1.length() > 0) {
            var2.append(" | ").append(var1);
         }

         Log.as50(var2.toString());
      }
   }

   static void pha(String var0, String var1) {
      if (var0 == null) {
         var0 = "?";
      }

      if (!var0.equals(pha)) {
         String var2 = pha;
         long var3 = phaAt;
         if (Log.AS50) {
            StringBuffer var5 = new StringBuffer(160);
            var5.append("[AS50] s=").append(sessionId).append(' ').append(ctx());
            var5.append(" p=").append(var2).append(" in=").append(var3 > 0L ? System.currentTimeMillis() - var3 : 0L);
            var5.append("ms | PHA | ").append(var2).append(" -> ").append(var0);
            if (var1 != null && var1.length() > 0) {
               var5.append(" | ").append(var1);
            }

            Log.as50(var5.toString());
         }

         pha = var0;
         phaAt = System.currentTimeMillis();
         giuLast = null;
      }
   }

   static String phaHienTai() {
      return pha;
   }

   static void evt(String var0, String var1) {
      ghi(var0, var1);
   }

   static void evt(String var0) {
      ghi(var0, null);
   }

   static void pkt(String var0, String var1) {
      demNeuDoiTui(var0);
      ghi("PKT " + var0, var1);
   }

   static boolean laPacketDoiTui(String var0) {
      if (var0 == null) {
         return false;
      } else {
         for (int var1 = 0; var1 < PKT_DOI_TUI.length; var1++) {
            if (var0.indexOf(PKT_DOI_TUI[var1]) >= 0) {
               return true;
            }
         }

         return false;
      }
   }

   static boolean laPacketDaKhaiKhongDoiTui(String var0) {
      if (var0 == null) {
         return false;
      } else {
         for (int var1 = 0; var1 < PKT_KHONG_DOI_TUI.length; var1++) {
            if (var0.indexOf(PKT_KHONG_DOI_TUI[var1]) >= 0) {
               return true;
            }
         }

         return false;
      }
   }

   private static void demNeuDoiTui(String var0) {
      if (laPacketDoiTui(var0)) {
         tickDem++;
         tickDau = tickDau == null ? var0 : tickDau + " + " + var0;
      }
   }

   static void tickMo() {
      if (tickDem >= 2) {
         tickChongSoLan++;
         if (tickDem > tickChongMax) {
            tickChongMax = tickDem;
         }

         ghi(
            "TICK_CHONG_PACKET",
            tickDem
               + " packet doi tui/menu trong CUNG mot tick: "
               + tickDau
               + " | lan chong thu "
               + tickChongSoLan
               + ", nhieu nhat tu truoc toi nay "
               + tickChongMax
         );
      }

      tickDem = 0;
      tickDau = null;
   }

   static int tickDem() {
      return tickDem;
   }

   static int tickChongSoLan() {
      return tickChongSoLan;
   }

   static int tickChongMax() {
      return tickChongMax;
   }

   static void tickXoaDo() {
      tickDem = 0;
      tickDau = null;
      tickChongMax = 0;
      tickChongSoLan = 0;
   }

   static void giu(String var0) {
      long var1 = System.currentTimeMillis();
      if (var0 == null || !var0.equals(giuLast) || var1 - giuAt >= 15000L) {
         giuLast = var0;
         giuAt = var1;
         ghi("GIU", var0);
      }
   }

   static void nghi(String var0, long var1) {
      if (!Log.AS50) {
         AutoUtil.sleep(var1);
      } else {
         long var3 = System.currentTimeMillis();
         AutoUtil.sleep(var1);
         ghi("NGHI", var0 + " xin=" + var1 + "ms that=" + (System.currentTimeMillis() - var3) + "ms");
      }
   }

   static void choBatDau(String var0, long var1) {
      ghi("CHO_BAT_DAU", var0 + " han=" + var1 + "ms");
   }

   static void choXong(String var0, long var1, long var3) {
      ghi("CHO_XONG", var0 + " mat=" + var1 + "ms han=" + var3 + "ms");
   }

   static void choHong(String var0, long var1, long var3, String var5) {
      ghi("CHO_HONG", var0 + " mat=" + var1 + "ms han=" + var3 + "ms" + (var5 == null ? "" : " vi=" + var5));
   }

   public static void log(String var0) {
      ghi("TIN", var0);
   }
}
