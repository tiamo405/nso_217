package nso.model;

import nso.net.Message;
import nso.util.mHashtable;

public final class CharPartInfo {
   public static mHashtable a = new mHashtable();
   public static mHashtable b = new mHashtable();
   public static mHashtable c = new mHashtable();
   public static mHashtable d = new mHashtable();
   public static mHashtable e = new mHashtable();
   public static mHashtable f = new mHashtable();
   private static mHashtable l = new mHashtable();
   public mHashtable g = new mHashtable();
   public static mHashtable h = new mHashtable();
   public int i = 0;
   public int j = 0;
   public int k;

   public static void doSetInfo(Message var0) {
      try {
         c.a.clear();
         a.a.clear();
         b.a.clear();
         f.a.clear();
         d.a.clear();
         e.a.clear();
         h.a.clear();
         int var1 = var0.reader().readUnsignedByte();

         for (int var2 = 0; var2 < var1; var2++) {
            byte var3 = var0.reader().readByte();
            short var4 = var0.reader().readShort();
            short var5 = var0.reader().readShort();
            CharPartInfo var6;
            (var6 = new CharPartInfo()).k = var5;

            for (byte var36 = 0; var36 < var3 - 2; var36 += 3) {
               short var7 = var0.reader().readShort();
               short var8 = var0.reader().readShort();
               short var9 = var0.reader().readShort();
               CharPartInfo var10;
               (var10 = new CharPartInfo()).i = var8;
               var10.j = var9;
               var6.g.put(String.valueOf((int)var7), var10);
            }

            a.put(String.valueOf((int)var4), var6);
         }

         for (int var19 = 0; var19 < var1; var19++) {
            byte var25 = var0.reader().readByte();
            short var29 = var0.reader().readShort();
            short var11 = var0.reader().readShort();
            CharPartInfo var43;
            (var43 = new CharPartInfo()).k = var11;

            for (byte var37 = 0; var37 < var25 - 2; var37 += 3) {
               short var48 = var0.reader().readShort();
               short var53 = var0.reader().readShort();
               short var59 = var0.reader().readShort();
               CharPartInfo var64;
               (var64 = new CharPartInfo()).i = var53;
               var64.j = var59;
               var43.g.put(String.valueOf((int)var48), var64);
            }

            b.put(String.valueOf((int)var29), var43);
         }

         for (int var20 = 0; var20 < var1; var20++) {
            byte var26 = var0.reader().readByte();
            short var30 = var0.reader().readShort();
            short var69 = var0.reader().readShort();
            CharPartInfo var44;
            (var44 = new CharPartInfo()).k = var69;

            for (byte var38 = 0; var38 < var26 - 2; var38 += 3) {
               short var49 = var0.reader().readShort();
               short var54 = var0.reader().readShort();
               short var60 = var0.reader().readShort();
               CharPartInfo var65;
               (var65 = new CharPartInfo()).i = var54;
               var65.j = var60;
               var44.g.put(String.valueOf((int)var49), var65);
            }

            c.put(String.valueOf((int)var30), var44);
         }

         var1 = var0.reader().readUnsignedByte();

         for (byte var21 = 0; var21 < var1; var21 += 2) {
            short var27 = var0.reader().readShort();
            short var31 = var0.reader().readShort();
            CharPartInfo var12;
            (var12 = new CharPartInfo()).k = var31;
            l.put(String.valueOf((int)var27), var12);
         }

         var1 = var0.reader().readUnsignedByte();

         for (int var22 = 0; var22 < var1; var22++) {
            byte var73 = var0.reader().readByte();
            short var32 = var0.reader().readShort();
            short var70 = var0.reader().readShort();
            CharPartInfo var45;
            (var45 = new CharPartInfo()).k = var70;

            for (byte var39 = 0; var39 < var73 - 2; var39 += 3) {
               short var50 = var0.reader().readShort();
               short var55 = var0.reader().readShort();
               short var61 = var0.reader().readShort();
               CharPartInfo var66;
               (var66 = new CharPartInfo()).i = var55;
               var66.j = var61;
               var45.g.put(String.valueOf((int)var50), var66);
            }

            d.put(String.valueOf((int)var32), var45);
         }

         for (int var23 = 0; var23 < var1; var23++) {
            byte var74 = var0.reader().readByte();
            short var33 = var0.reader().readShort();
            short var71 = var0.reader().readShort();
            CharPartInfo var46;
            (var46 = new CharPartInfo()).k = var71;

            for (byte var40 = 0; var40 < var74 - 2; var40 += 3) {
               short var51 = var0.reader().readShort();
               short var56 = var0.reader().readShort();
               short var62 = var0.reader().readShort();
               CharPartInfo var67;
               (var67 = new CharPartInfo()).i = var56;
               var67.j = var62;
               var46.g.put(String.valueOf((int)var51), var67);
            }

            e.put(String.valueOf((int)var33), var46);
         }

         for (int var24 = 0; var24 < var1; var24++) {
            byte var75 = var0.reader().readByte();
            short var34 = var0.reader().readShort();
            short var72 = var0.reader().readShort();
            CharPartInfo var47;
            (var47 = new CharPartInfo()).k = var72;

            for (byte var41 = 0; var41 < var75 - 2; var41 += 3) {
               short var52 = var0.reader().readShort();
               short var57 = var0.reader().readShort();
               short var63 = var0.reader().readShort();
               CharPartInfo var68;
               (var68 = new CharPartInfo()).i = var57;
               var68.j = var63;
               var47.g.put(String.valueOf((int)var52), var68);
            }

            f.put(String.valueOf((int)var34), var47);
         }

         byte var13 = var0.reader().readByte();

         for (int var28 = 0; var28 < var13; var28++) {
            short var35 = var0.reader().readShort();
            int[][] var14 = new int[6][];

            for (int var42 = 0; var42 < 6; var42++) {
               byte var15 = var0.reader().readByte();
               var14[var42] = new int[var15];

               for (int var58 = 0; var58 < var15; var58++) {
                  var14[var42][var58] = var0.reader().readShort();
               }
            }

            h.put(String.valueOf((int)var35), var14);
         }
      } catch (Exception var16) {
      }
   }
}
