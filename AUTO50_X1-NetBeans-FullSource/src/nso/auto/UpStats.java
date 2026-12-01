package nso.auto;

import nso.model.Char;
import nso.screen.GameScr;

public final class UpStats {
   private static final int MAIN = 0;
   private static final int CLONE = 1;
   private static final long TAT_AUTO_MS = 1000L;
   static long timeOverride;
   private static long yenGained;
   private static final long[] netExp = new long[2];
   private static final long[] farmMs = new long[2];
   private static final long[] lastExp = new long[]{-1L, -1L};
   private static int lastBody = -1;
   private static long lastTick;
   private static long modeNullSince;
   private static boolean daTat = true;
   private static int phien;

   private UpStats() {
   }

   static long now() {
      return timeOverride != 0L ? timeOverride : System.currentTimeMillis();
   }

   private static void reset() {
      yenGained = 0L;

      for (int var0 = 0; var0 < 2; var0++) {
         netExp[var0] = 0L;
         farmMs[var0] = 0L;
         lastExp[var0] = -1L;
      }

      lastBody = -1;
      lastTick = 0L;
      phien++;
   }

   static void resetForTest() {
      timeOverride = 0L;
      modeNullSince = 0L;
      daTat = true;
      reset();
   }

   public static void tick(Auto var0, boolean var1) {
      long var2 = now();
      if (var0 == null) {
         if (modeNullSince == 0L) {
            modeNullSince = var2;
         } else if (var2 - modeNullSince > 1000L) {
            daTat = true;
         }

         lastTick = 0L;
      } else {
         modeNullSince = 0L;
         if (daTat) {
            daTat = false;
            reset();
         }

         Char var4 = Char.getMyChar();
         if (var1 && var4 != null) {
            int var5 = body(var4);
            if (var5 == lastBody) {
               long var6 = var2 - lastTick;
               if (lastTick != 0L && var6 > 0L) {
                  farmMs[var5] = farmMs[var5] + var6;
               }

               if (lastExp[var5] >= 0L) {
                  netExp[var5] = netExp[var5] + (var4.cEXP - lastExp[var5]);
               }
            }

            lastExp[var5] = var4.cEXP;
            lastBody = var5;
            lastTick = var2;
         } else {
            lastTick = 0L;
            lastBody = -1;
         }
      }
   }

   public static void onYen(int var0) {
      if (var0 > 0) {
         yenGained += var0;
      }
   }

   private static int body(Char var0) {
      return var0.isHumanz() ? 0 : 1;
   }

   private static int curBody() {
      Char var0 = Char.getMyChar();
      return var0 == null ? 0 : body(var0);
   }

   private static long perHour(long var0, long var2) {
      return var2 > 0L ? (long)(var0 * 3600000.0 / var2) : 0L;
   }

   public static int phien() {
      return phien;
   }

   public static long yenGained() {
      return yenGained;
   }

   public static int farmSec() {
      return (int)((farmMs[0] + farmMs[1]) / 1000L);
   }

   public static long yenPerHour() {
      return perHour(yenGained, farmMs[0] + farmMs[1]);
   }

   public static long expGained() {
      return netExp[curBody()];
   }

   public static int bodyFarmSec() {
      return (int)(farmMs[curBody()] / 1000L);
   }

   public static long expPerHour() {
      int var0 = curBody();
      return perHour(netExp[var0], farmMs[var0]);
   }

   public static long pctX100(long var0) {
      Char var2 = Char.getMyChar();
      long[] var3 = GameScr.exps;
      return var2 != null && var3 != null && var2.cLevel >= 0 && var2.cLevel < var3.length && var3[var2.cLevel] > 0L
         ? (long)(var0 * 10000.0 / var3[var2.cLevel])
         : 0L;
   }

   public static long pctPerHourX100() {
      return pctX100(expPerHour());
   }
}
