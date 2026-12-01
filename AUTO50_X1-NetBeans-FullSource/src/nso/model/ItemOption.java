package nso.model;

import nso.model.template.ItemOptionTemplate;
import nso.screen.GameScr;
import nso.util.NinjaUtil;

public final class ItemOption {
   public int a;
   public byte b;
   public ItemOptionTemplate c;

   public ItemOption() {
   }

   public ItemOption(int var1, int var2) {
      this.a = var2;
      this.c = GameScr.ay[var1];
   }

   public final String getOptionString() {
      if (this.c.c == 9) {
         String var1 = getValuePercent(this.a);
         return NinjaUtil.replace(this.c.b, "#", var1);
      } else {
         return NinjaUtil.replace(this.c.b, "#", String.valueOf(this.a));
      }
   }

   private static String getValuePercent(int var0) {
      if (var0 % 100 == 0) {
         return String.valueOf(var0 / 100);
      } else {
         return var0 % 10 == 0 ? var0 / 100 + "." + var0 % 100 / 10 : var0 / 100 + "." + var0 % 100 / 10 + var0 % 10;
      }
   }

   public final String getOptionShopString() {
      String var1 = null;
      boolean var2 = false;
      if (this.c.a == 0 || this.c.a == 1 || this.c.a == 21 || this.c.a == 22 || this.c.a == 23 || this.c.a == 24 || this.c.a == 25 || this.c.a == 26) {
         int var8 = this.a - 50 + 1;
         var1 = NinjaUtil.replace(this.c.b, "#", String.valueOf(this.a)) + " (" + var8 + "-" + this.a + ")";
      } else if (this.c.a == 6 || this.c.a == 7 || this.c.a == 8 || this.c.a == 9 || this.c.a == 19) {
         int var7 = this.a - 10 + 1;
         var1 = NinjaUtil.replace(this.c.b, "#", String.valueOf(this.a)) + " (" + var7 + "-" + this.a + ")";
      } else if (this.c.a == 2
         || this.c.a == 3
         || this.c.a == 4
         || this.c.a == 5
         || this.c.a == 10
         || this.c.a == 11
         || this.c.a == 12
         || this.c.a == 13
         || this.c.a == 14
         || this.c.a == 15
         || this.c.a == 17
         || this.c.a == 18
         || this.c.a == 20) {
         int var6 = this.a - 5 + 1;
         var1 = NinjaUtil.replace(this.c.b, "#", String.valueOf(this.a)) + " (" + var6 + "-" + this.a + ")";
      } else if (this.c.a == 16) {
         int var3 = this.a - 3 + 1;
         var1 = NinjaUtil.replace(this.c.b, "#", String.valueOf(this.a)) + " (" + var3 + "-" + this.a + ")";
      } else if (this.c.c == 9) {
         var1 = getValuePercent(this.a);
         var1 = NinjaUtil.replace(this.c.b, "#", var1);
      } else {
         var1 = NinjaUtil.replace(this.c.b, "#", String.valueOf(this.a));
      }

      return var1;
   }
}
