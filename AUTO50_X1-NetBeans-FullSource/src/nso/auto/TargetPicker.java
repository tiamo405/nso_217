package nso.auto;

import nso.model.Char;
import nso.screen.GameScr;
import nso.util.MyVector;
import nso.util.Res;
import nso.world.Mob;
import nso.world.TileMap;

final class TargetPicker {
   private static final int CLUSTER_X = 110;
   private static final int CLUSTER_Y = 55;
   private static final int MIN_PACK = 3;
   private static final int MAX_CLUSTER_COUNT = 8;
   private static final int LOW_HP_PERCENT = 40;
   private static final long LEFTOVER_WINDOW_MS = 10000L;
   private static final long PAIR_DELAY_MS = 450L;
   private static final long SINGLE_DELAY_MS = 1000L;
   private static long sparseSince;
   private static int lastPackX;
   private static int lastPackY;
   private static long lastPackAt;
   private static int lastMapGeneration;
   private static int lastAutoModeGeneration;
   private static Auto lastModeRef;
   public static int lastScore;
   public static int lastCluster;
   public static String lastReason = "-";

   private TargetPicker() {
   }

   private static void resetIfNewSession() {
      Auto var0 = Code.mode;
      if (lastMapGeneration != TileMap.mapGeneration || lastAutoModeGeneration != Code.autoModeGeneration || lastModeRef != var0) {
         lastMapGeneration = TileMap.mapGeneration;
         lastAutoModeGeneration = Code.autoModeGeneration;
         lastModeRef = var0;
         sparseSince = 0L;
         lastPackX = 0;
         lastPackY = 0;
         lastPackAt = 0L;
      }
   }

   public static Mob select(Auto var0, Mob var1, Char var2, int var3, int var4, Char var5) {
      resetIfNewSession();
      lastScore = -1;
      lastCluster = 0;
      if (var0 != null && var2 != null && !var0.isPhoban && !Code.dcvt) {
         MyVector var6 = GameScr.vMob;
         if (var6 != null && var6.size() != 0) {
            long var7 = System.currentTimeMillis();
            boolean var9 = false;

            for (int var10 = 0; var10 < var6.size(); var10++) {
               Mob var11 = elementAt(var6, var10);
               if (isCandidate(var0, var11, var3, var4, var2, var5)) {
                  int var12 = clusterCount(var11);
                  if (var11.levelBoss > 0 || var12 >= 3) {
                     var9 = true;
                     break;
                  }
               }
            }

            if (var9) {
               sparseSince = 0L;
            } else if (sparseSince == 0L) {
               sparseSince = var7;
            }

            long var24 = sparseSince == 0L ? 0L : var7 - sparseSince;
            Mob var13 = null;
            int var14 = -1;
            int var15 = Integer.MAX_VALUE;
            int var16 = 0;
            boolean var17 = false;

            for (int var23 = 0; var23 < var6.size(); var23++) {
               Mob var18 = elementAt(var6, var23);
               if (isCandidate(var0, var18, var3, var4, var2, var5)) {
                  int var19 = clusterCount(var18);
                  boolean var20 = isLowHpLeftover(var18, var7);
                  int var21 = score(var18.levelBoss, var19, var20, missingHpPercent(var18), var24);
                  if (var21 >= 0) {
                     int var22 = Res.distance(var2.cx1, var2.cy1, var18.i, var18.j);
                     if (var13 == null || var21 > var14 || var21 == var14 && var22 < var15) {
                        var13 = var18;
                        var14 = var21;
                        var15 = var22;
                        var16 = var19;
                        var17 = var20;
                     }
                  }
               }
            }

            lastScore = var14;
            lastCluster = var16;
            if (var13 == null) {
               lastReason = "FALLBACK";
               return var1;
            } else if (var13.levelBoss == 0 && var16 >= 3) {
               lastReason = "PACK";
               lastPackX = var13.i;
               lastPackY = var13.j;
               lastPackAt = var7;
               return clusterAnchor(var0, var13, var3, var4, var2, var5);
            } else {
               lastReason = var13.levelBoss > 0 ? "BOSS" : (var17 ? "LEFTOVER" : (var16 == 2 ? "PAIR" : (var16 == 1 ? "SINGLE" : "KHAC")));
               return var13;
            }
         } else {
            lastReason = "VMOB RONG";
            return null;
         }
      } else {
         lastReason = "TAT";
         return var1;
      }
   }

   public static int score(int var0, int var1, boolean var2, int var3, long var4) {
      if (var0 > 0) {
         return 200000 + var0 * 10000 + var1 * 100;
      } else if (var1 >= 3) {
         return 10000 + var1 * 1000;
      } else if (var2) {
         return 5000 + var3;
      } else if (var1 == 2 && var4 >= 450L) {
         return 3000 + var3;
      } else {
         return var1 == 1 && var4 >= 1000L ? 1000 + var3 : -1;
      }
   }

   public static boolean inCluster(int var0, int var1, int var2, int var3) {
      return Res.abs(var0 - var2) <= 110 && Res.abs(var1 - var3) <= 55;
   }

   private static Mob clusterAnchor(Auto var0, Mob var1, int var2, int var3, Char var4, Char var5) {
      MyVector var6 = GameScr.vMob;
      long var7 = 0L;
      long var9 = 0L;
      int var11 = 0;

      for (int var12 = 0; var12 < var6.size(); var12++) {
         Mob var13 = elementAt(var6, var12);
         if (var13 != null && var13.levelBoss == 0 && inCluster(var13.i, var13.j, var1.i, var1.j) && isCandidate(var0, var13, var2, var3, var4, var5)) {
            var7 += var13.i;
            var9 += var13.j;
            var11++;
         }
      }

      if (var11 < 2) {
         return var1;
      } else {
         int var20 = (int)(var7 / var11);
         int var14 = (int)(var9 / var11);
         Mob var15 = var1;
         int var16 = Integer.MAX_VALUE;

         for (int var19 = 0; var19 < var6.size(); var19++) {
            Mob var17 = elementAt(var6, var19);
            if (var17 != null && var17.levelBoss == 0 && inCluster(var17.i, var17.j, var1.i, var1.j) && isCandidate(var0, var17, var2, var3, var4, var5)) {
               int var18 = Res.abs(var17.i - var20) + Res.abs(var17.j - var14) * 2;
               if (var18 < var16) {
                  var16 = var18;
                  var15 = var17;
               }
            }
         }

         return var15;
      }
   }

   private static int clusterCount(Mob var0) {
      MyVector var1 = GameScr.vMob;
      int var2 = 0;

      for (int var3 = 0; var3 < var1.size() && var2 < 8; var3++) {
         Mob var4 = elementAt(var1, var3);
         if (isLive(var4) && !KichYen.checkMob(var4) && inCluster(var4.i, var4.j, var0.i, var0.j)) {
            var2++;
         }
      }

      return var2 > 0 ? var2 : 1;
   }

   private static boolean isLowHpLeftover(Mob var0, long var1) {
      return var0.levelBoss == 0
         && lastPackAt > 0L
         && var1 - lastPackAt <= 10000L
         && Res.abs(var0.i - lastPackX) <= 150
         && Res.abs(var0.j - lastPackY) <= 80
         && var0.maxHp > 0
         && var0.hp * 100L <= var0.maxHp * 40L;
   }

   private static int missingHpPercent(Mob var0) {
      if (var0.maxHp <= 0) {
         return 0;
      } else {
         int var1 = (int)(var0.hp * 100L / var0.maxHp);
         if (var1 < 0) {
            var1 = 0;
         } else if (var1 > 100) {
            var1 = 100;
         }

         return 100 - var1;
      }
   }

   private static boolean isCandidate(Auto var0, Mob var1, int var2, int var3, Char var4, Char var5) {
      return isLive(var1)
         && typeEnabled(var1.levelBoss, var3)
         && matchesMonster(var1, var2)
         && !KichYen.checkMob(var1)
         && withinGroupRange(var1, var4, var5)
         && withinConfiguredRange(var1)
         && var0.targetSafe(var3, var1);
   }

   private static boolean isLive(Mob var0) {
      return var0 != null && var0.hp > 0 && var0.status != 0 && var0.status != 1;
   }

   private static boolean typeEnabled(int var0, int var1) {
      return var1 < 0 || var0 == 0 && (var1 & 1) != 0 || var0 == 1 && (var1 & 2) != 0 || var0 == 2 && (var1 & 4) != 0 || var0 == 3 && (var1 & 8) != 0;
   }

   private static boolean matchesMonster(Mob var0, int var1) {
      return var0.s != 225 && (var0.s != 202 || var0.status != 8) ? var1 < 0 || var0.s == var1 : false;
   }

   private static boolean withinGroupRange(Mob var0, Char var1, Char var2) {
      return var2 == null || var2.idChar == var1.idChar || Res.distance(var0.i, var0.j, var2.cx1, var2.cy1) <= 1000;
   }

   private static boolean withinConfiguredRange(Mob var0) {
      return Code.kcts < 0 || Res.distance(Code.x_kts, Code.y_kts, var0.i, var0.j) <= Code.kcts;
   }

   private static Mob elementAt(MyVector var0, int var1) {
      try {
         return (Mob)var0.elementAt(var1);
      } catch (RuntimeException var3) {
         return null;
      }
   }
}
