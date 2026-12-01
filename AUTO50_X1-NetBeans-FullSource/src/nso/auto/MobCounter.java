package nso.auto;

import nso.effect.Effect;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.model.Item;
import nso.screen.GameScr;
import nso.util.MyVector;
import nso.util.NinjaUtil;
import nso.world.Mob;

public final class MobCounter {
   private MobCounter() {
   }

   public static int draw(mGraphics var0, int var1, int var2) {
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;
      MyVector var6 = GameScr.vMob;
      if (var0 != null && var6 != null) {
         for (int var7 = 0; var7 < var6.size(); var7++) {
            Mob var8 = elementAt(var6, var7);
            if (var8 != null && var8.hp > 0 && var8.status != 0 && var8.status != 1) {
               if (var8.levelBoss == 0) {
                  var3++;
               } else if (var8.levelBoss == 1) {
                  var4++;
               } else if (var8.levelBoss == 2) {
                  var5++;
               }
            }
         }

         StringBuffer var17 = new StringBuffer("Quái/TA/TL: ");
         var17.append(var3).append(" / ");
         var17.append(var4).append(" / ");
         var17.append(var5);
         var2 += 12;
         mFont.j.drawString(var0, var17.toString(), var1, var2, 0, mFont.k);
         Char var18 = Char.getMyChar();
         Char var9 = var18 == null ? null : var18.pthan;
         if (var9 != null) {
            int var10 = 0;
            if (var18.arrItemBag != null) {
               for (int var11 = 0; var11 < var18.arrItemBag.length; var11++) {
                  Item var12 = var18.arrItemBag[var11];
                  if (var12 != null && var12.template != null && var12.template.id == 545) {
                     var10 += var12.quantity;
                  }
               }
            }

            int var19 = 0;
            int var20 = (int)(System.currentTimeMillis() / 1000L);
            if (var9.by != null) {
               for (int var13 = 0; var13 < var9.by.size(); var13++) {
                  Effect var14 = (Effect)var9.by.elementAt(var13);
                  if (var14 != null && var14.e != null && var14.e.b == 0) {
                     if (var14.b < 1000000000) {
                        var14.b = var20 - var14.b;
                     }

                     var19 = var14.c - (var20 - var14.b);
                     if (var19 < 0) {
                        var19 = 0;
                     }
                     break;
                  }
               }
            }

            int var15 = var2 + 12;
            mFont.j.drawString(var0, "PTL: " + var10, var1, var15, 0, mFont.k);
            int var16 = var15 + 12;
            mFont.j.drawString(var0, "HP PT: " + var9.cHP + "/" + var9.cMaxHP, var1, var16, 0, mFont.k);
            var2 = var16 + 12;
            mFont.j.drawString(var0, "TA PT: " + NinjaUtil.getTime(var19), var1, var2, 0, mFont.k);
         }
      }

      return var2;
   }

   private static Mob elementAt(MyVector var0, int var1) {
      try {
         return (Mob)var0.elementAt(var1);
      } catch (RuntimeException var3) {
         return null;
      }
   }
}
