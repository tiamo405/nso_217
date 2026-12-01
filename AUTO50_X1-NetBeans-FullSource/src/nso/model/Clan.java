package nso.model;

import nso.resource.TextGame;
import nso.util.MyVector;
import nso.util.NinjaUtil;

public final class Clan {
   public String a = "";
   public int b;
   public int c;
   public int d;
   public int e;
   public int f;
   public int g;
   public int h;
   public int i;
   public String j = "";
   public String k = "";
   public String l = "";
   public String m = "";
   public int n;
   public int o;
   public Item[] p;

   public Clan() {
      new MyVector();
   }

   public final void writeLog(String var1) {
      String[] var2 = NinjaUtil.split(var1, "\n");
      this.l = "";

      try {
         for (int var3 = 0; var3 < var2.length; var3++) {
            String var4;
            if (!(var4 = var2[var3].trim()).equals("")) {
               try {
                  String[] var5;
                  String var6 = (var5 = NinjaUtil.split(var4, ","))[0];
                  int var7;
                  if ((var7 = Integer.parseInt(var5[1])) == 0) {
                     var6 = "c0" + var6;
                     var6 = var6 + TextGame.mj[1] + " " + NinjaUtil.numberToString(var5[2]) + " " + TextGame.mj[0] + " " + var5[3];
                  } else if (var7 == 1) {
                     var6 = "c1" + var6;
                     var6 = var6 + " " + TextGame.mj[2] + " " + NinjaUtil.numberToString(var5[2]) + " " + TextGame.mj[0] + " " + var5[3];
                  } else if (var7 == 2) {
                     var6 = "c2" + var6;
                     var6 = var6 + " " + TextGame.mj[3] + " " + NinjaUtil.numberToString(var5[2]) + " " + TextGame.mj[0] + " " + var5[3];
                  } else if (var7 == 3) {
                     var6 = "c1" + var6;
                     var6 = var6 + " " + TextGame.mj[4] + " " + NinjaUtil.numberToString(var5[2]) + " " + TextGame.mj[0] + " " + var5[3];
                  } else if (var7 == 4) {
                     var6 = "c1" + var6;
                     var6 = var6 + TextGame.mj[5] + " " + NinjaUtil.numberToString(var5[2]) + " " + TextGame.mj[0] + " " + var5[3];
                  } else if (var7 == 5) {
                     var6 = "c2" + var6;
                     var6 = var6 + " " + TextGame.mj[6] + " " + NinjaUtil.numberToString(var5[2]) + " " + TextGame.mj[0] + " " + var5[3];
                  }

                  this.l = this.l + var6 + "\n";
               } catch (Exception var8) {
               }
            }
         }
      } catch (Exception var9) {
      }
   }
}
