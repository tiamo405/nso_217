package nso.model;

import nso.model.template.SkillOptionTemplate;
import nso.util.NinjaUtil;

public final class SkillOption {
   public int a;
   public SkillOptionTemplate b;
   private String c;

   public final String getOptionString() {
      if (this.c == null) {
         if (this.b.a != 62 && this.b.a != 64 && this.b.a != 70) {
            this.c = NinjaUtil.replace(this.b.b, "#", String.valueOf(this.a));
         } else {
            float var1 = this.a / 1000.0F;
            this.c = NinjaUtil.replace(this.b.b, "#", String.valueOf(var1));
         }
      }

      return this.c;
   }
}
