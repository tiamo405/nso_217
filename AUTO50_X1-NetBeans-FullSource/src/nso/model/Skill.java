package nso.model;

import nso.app.GameCanvas;
import nso.auto.Code;
import nso.graphics.SmallImage;
import nso.graphics.mGraphics;
import nso.model.template.SkillTemplate;
import nso.world.StaticObj;

public final class Skill {
   public SkillTemplate template;
   public short skillId;
   public int point;
   public int level;
   public int coolDown;
   public long lastTimeUseThisSkill;
   public int dx;
   public int dy;
   public int maxFight;
   public int manaUse;
   public SkillOption[] k;
   public boolean l = false;

   public final void paint(int var1, int var2, mGraphics var3) {
      SmallImage.drawSmallImage(var3, this.template.e, var1, var2, 0, StaticObj.g);
      long var4;
      if ((var4 = System.currentTimeMillis() - this.lastTimeUseThisSkill) < this.coolDown) {
         var3.setColor(3355443);
         if (this.l && GameCanvas.w % 6 > 2) {
            var3.setColor(4473924);
         }

         int var6 = (int)(var4 * 18L / this.coolDown);
         var3.fillRect(var1 - 9, var2 - 9 + var6, 18, 18 - var6);
      } else {
         this.l = false;
      }
   }

   public final boolean isCooldown() {
      return System.currentTimeMillis() - this.lastTimeUseThisSkill < this.coolDown;
   }

   public final int ngang() {
      return Code.fake_ngang ? Code.ngang : this.dx;
   }

   public final int cao() {
      return Code.fake_cao ? Code.cao : this.dy;
   }
}
