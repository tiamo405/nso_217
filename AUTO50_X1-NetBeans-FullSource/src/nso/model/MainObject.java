package nso.model;

import nso.effect.DataSkillEff;
import nso.graphics.mGraphics;
import nso.util.MyVector;

public class MainObject {
   public MyVector a = new MyVector();

   public final void paintTopDataEff(mGraphics var1, int var2, int var3, int var4) {
      for (int var5 = 0; var5 < this.a.size(); var5++) {
         DataSkillEff var6;
         if ((var6 = (DataSkillEff)this.a.elementAt(var5)) != null) {
            int var7 = var3;
            if (var6.f) {
               var7 = var3 + var4 + 4;
            }

            var6.paintTopEff(var1, var2, var7);
         }
      }
   }

   public final void paintBottomDataEff(mGraphics var1, int var2, int var3, int var4) {
      for (int var5 = 0; var5 < this.a.size(); var5++) {
         DataSkillEff var6;
         if ((var6 = (DataSkillEff)this.a.elementAt(var5)) != null) {
            int var7 = var3;
            if (var6.f) {
               var7 = var3 + var4 + 4;
            }

            var6.paintBottomEff(var1, var2, var7);
         }
      }
   }

   public final void updateDataEff(byte var1, int var2) {
      for (int var3 = 0; var3 < this.a.size(); var3++) {
         DataSkillEff var4;
         if ((var4 = (DataSkillEff)this.a.elementAt(var3)) != null) {
            var4.update();
            if (var4.s) {
               this.a.removeElement(var4);
            }
         }
      }

      if (var1 == 0 && var2 == 14) {
         this.a.removeAllElements();
      }

      if (var1 == 1 && var2 == 0) {
         this.a.removeAllElements();
      }
   }

   public final void updateDataEffChar(byte var1, int var2) {
      for (int var3 = 0; var3 < this.a.size(); var3++) {
         DataSkillEff var4;
         if ((var4 = (DataSkillEff)this.a.elementAt(var3)) != null) {
            var4.update();
            if (var4.s) {
               this.a.removeElement(var4);
            }
         }
      }

      if (var1 == 0 && var2 == 14) {
         this.a.removeAllElements();
      }

      if (var1 == 1 && var2 == 0) {
         this.a.removeAllElements();
      }
   }
}
