package nso.util;

import nso.model.Char;

public final class MpCastLedger {
   private static final int CAP = 8;
   private static final long ENTRY_TTL_MS = 3000L;
   private static final long TOKEN_TTL_MS = 1000L;
   private static final int[] mana = new int[8];
   private static final long[] tGui = new long[8];
   private static final boolean[] daTru = new boolean[8];
   private static int head = 0;
   private static int size = 0;
   private static int tokenMana = 0;
   private static long tokenAt = 0L;

   private MpCastLedger() {
   }

   public static synchronized void danhDauDaTru(int var0) {
      tokenMana = var0;
      tokenAt = System.currentTimeMillis();
   }

   public static synchronized void ghiCast(int var0) {
      long var1 = System.currentTimeMillis();
      boolean var3 = false;
      if (tokenAt != 0L && var1 - tokenAt <= 1000L) {
         var3 = true;
         var0 = tokenMana;
      }

      tokenAt = 0L;
      tokenMana = 0;
      if (size == 8) {
         head = (head + 1) % 8;
         size--;
      }

      int var4 = (head + size) % 8;
      mana[var4] = var0;
      tGui[var4] = var1;
      daTru[var4] = var3;
      size++;
   }

   private static void boBanGhiQuaHan(long var0) {
      while (size > 0 && var0 - tGui[head] > 3000L) {
         head = (head + 1) % 8;
         size--;
      }
   }

   public static synchronized int tieuCast() {
      long var0 = System.currentTimeMillis();
      boBanGhiQuaHan(var0);
      if (size == 0) {
         return 0;
      } else {
         int var2 = daTru[head] ? 0 : mana[head];
         head = (head + 1) % 8;
         size--;
         return var2;
      }
   }

   public static synchronized int tuChoiCast() {
      long var0 = System.currentTimeMillis();
      boBanGhiQuaHan(var0);
      if (size == 0) {
         return 0;
      } else {
         int var2 = mana[head];
         boolean var3 = daTru[head];
         head = (head + 1) % 8;
         size--;
         if (var3 && var2 > 0) {
            Char var4 = Char.getMyChar();
            var4.cMP += var2;
            if (var4.cMP > var4.cMaxMP) {
               var4.cMP = var4.cMaxMP;
            }
         }

         return var2;
      }
   }

   public static synchronized void reset() {
      head = 0;
      size = 0;
      tokenAt = 0L;
      tokenMana = 0;
   }
}
