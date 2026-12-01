package nso.effect;

import nso.model.template.EffectTemplate;

public final class Effect {
   public static EffectTemplate[] a;
   public int b;
   public int c;
   public short d;
   public EffectTemplate e;

   public Effect(byte var1, int var2, int var3, short var4) {
      this.e = a[var1];
      this.b = var2;
      this.c = var3 / 1000;
      this.d = var4;
   }
}
