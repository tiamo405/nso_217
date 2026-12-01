package nso.model;

import nso.graphics.mFont;

public final class Task {
   public int a;
   public short[] b;
   public String[] c;
   public String[] d;
   public String[] e;
   public short f;

   public Task(short var1, byte var2, String var3, String var4, String[] var5, short[] var6, short var7) {
      this.a = var2;
      this.c = mFont.e.splitStrInLine(var3, 155);
      this.d = mFont.g.splitStrInLine(var4, 155);
      this.e = var5;
      this.b = var6;
      this.f = var7;
   }
}
