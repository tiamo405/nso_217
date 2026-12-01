package nso.model;

import nso.util.MyVector;

public final class Clan_ThanThu {
   public String a = "";
   public byte b;
   public short c;
   public short d;
   public int e = -1;
   public String f = "";
   public MyVector g = new MyVector();
   public int h = -1;
   public int i = -1;
   public long j;

   public Clan_ThanThu(String var1, byte var2, short var3, short var4, int var5, String var6, MyVector var7, int var8, int var9) {
      this.a = var1;
      this.c = var3;
      this.d = var4;
      this.e = var5;
      this.f = var6;
      this.g = var7;
      this.h = var8;
      this.i = var9;
      this.j = System.currentTimeMillis();
      this.b = var2;
   }
}
