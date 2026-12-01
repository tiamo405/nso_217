package nso.auto;

final class Auto50NhomPolicy {
   static final int RIENG = 0;
   static final int CAY_EXP = 1;
   static final int DANH_CHIA = 2;
   static final int NHAT_CHIA = 3;
   static final int LECH_CAP = 12;
   static final Auto50NhomPolicy.YDinh RIENG_YD = new Auto50NhomPolicy.YDinh(0, -1, -1, -1);

   private Auto50NhomPolicy() {
   }

   static String tenLoai(int var0) {
      switch (var0) {
         case 1:
            return "CAY_EXP";
         case 2:
            return "DANH_CHIA";
         case 3:
            return "NHAT_CHIA";
         default:
            return "RIENG";
      }
   }

   static Auto50NhomPolicy.YDinh phanLoai(int var0, int var1, int var2, boolean var3) {
      if (var0 > 32) {
         return new Auto50NhomPolicy.YDinh(1, var0, -1, 16);
      } else {
         if (var0 >= 17) {
            if (var1 == 0) {
               return new Auto50NhomPolicy.YDinh(1, var0, 0, AutoNv.mapCay(var0, var2));
            }

            if (var3) {
               return new Auto50NhomPolicy.YDinh(1, var0, var1, AutoNv.mapTheoLevel(var2));
            }
         }

         if (var0 == 9) {
            return new Auto50NhomPolicy.YDinh(1, 9, var1, var2 < 10 ? 26 : 28);
         } else {
            switch (var0) {
               case 2:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(2, 2, 1, 22) : RIENG_YD;
               case 3:
                  return var1 != 2 && var1 != 3 ? RIENG_YD : new Auto50NhomPolicy.YDinh(2, 3, var1, 23);
               case 4:
                  return var1 == 0
                     ? new Auto50NhomPolicy.YDinh(1, 4, 0, 21)
                     : (var1 == 1 ? new Auto50NhomPolicy.YDinh(3, 4, 1, 21) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(3, 4, 2, 23) : RIENG_YD));
               case 5:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 5, 0, 20) : (var1 == 1 ? new Auto50NhomPolicy.YDinh(3, 5, 1, 20) : RIENG_YD);
               case 6:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 6, 0, 26) : RIENG_YD;
               case 7:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 7, 0, 71) : RIENG_YD;
               case 8:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 8, 0, 26) : RIENG_YD;
               case 9:
               case 17:
               case 19:
               case 20:
               case 23:
               case 24:
               case 26:
               case 27:
               case 30:
               default:
                  return RIENG_YD;
               case 10:
                  return var1 == 0
                     ? new Auto50NhomPolicy.YDinh(2, 10, 0, 28)
                     : (var1 == 1 ? new Auto50NhomPolicy.YDinh(2, 10, 1, 4) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(2, 10, 2, 46) : RIENG_YD));
               case 11:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 11, 0, 28) : RIENG_YD;
               case 12:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 12, 0, 3) : RIENG_YD;
               case 13:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 13, 0, 4) : RIENG_YD;
               case 14:
                  return var1 == 0
                     ? new Auto50NhomPolicy.YDinh(1, 14, 0, 29)
                     : (var1 == 1 ? new Auto50NhomPolicy.YDinh(3, 14, 1, 29) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(3, 14, 2, 40) : RIENG_YD));
               case 15:
                  return var1 == 0 ? new Auto50NhomPolicy.YDinh(1, 15, 0, 63) : RIENG_YD;
               case 16:
                  return var1 == 0
                     ? new Auto50NhomPolicy.YDinh(1, 16, 0, 63)
                     : (var1 == 1 ? new Auto50NhomPolicy.YDinh(2, 16, 1, 63) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(2, 16, 2, 47) : RIENG_YD));
               case 18:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(3, 18, 1, 50) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(3, 18, 2, 11) : RIENG_YD);
               case 21:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(2, 21, 1, 12) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(2, 21, 2, 34) : RIENG_YD);
               case 22:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(3, 22, 1, 35) : RIENG_YD;
               case 25:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(2, 25, 1, 13) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(2, 25, 2, 52) : RIENG_YD);
               case 28:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(2, 28, 1, 14) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(2, 28, 2, 15) : RIENG_YD);
               case 29:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(2, 29, 1, 15) : RIENG_YD;
               case 31:
                  return var1 == 1 ? new Auto50NhomPolicy.YDinh(3, 31, 1, 16) : (var1 == 2 ? new Auto50NhomPolicy.YDinh(3, 31, 2, 68) : RIENG_YD);
            }
         }
      }
   }

   static boolean tuongThich(Auto50NhomPolicy.YDinh var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var0 == null || var0.laRieng() || var1 == 0) {
         return false;
      } else {
         return var1 == 1
            ? var0.loai == 1 && var0.map == var4 && Math.abs(var6 - var5) <= 12
            : var0.loai == var1 && var0.task == var2 && var0.buoc == var3 && var0.map == var4;
      }
   }

   static final class YDinh {
      final int loai;
      final int task;
      final int buoc;
      final int map;

      YDinh(int var1, int var2, int var3, int var4) {
         this.loai = var1;
         this.task = var2;
         this.buoc = var3;
         this.map = var4;
      }

      boolean laRieng() {
         return this.loai == 0;
      }

      boolean bang(Auto50NhomPolicy.YDinh var1) {
         return var1 != null && var1.loai == this.loai && var1.task == this.task && var1.buoc == this.buoc && var1.map == this.map;
      }

      @Override
      public String toString() {
         return Auto50NhomPolicy.tenLoai(this.loai) + " t" + this.task + " b" + this.buoc + " map" + this.map;
      }
   }
}
