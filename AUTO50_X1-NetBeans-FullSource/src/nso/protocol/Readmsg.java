package nso.protocol;

import nso.model.Char;
import nso.model.Item;
import nso.model.ItemOption;
import nso.model.ItemTemplates;
import nso.net.Message;
import nso.screen.GameScr;
import nso.ui.TimecountDown;
import nso.util.MyVector;
import nso.world.Mob;

public final class Readmsg {
   public final void onVithuInfo(Message var1) {
      try {
         switch (var1.reader().readByte()) {
            case 0:
               Message var29 = var1;

               try {
                  Object var23 = null;
                  int var25 = var29.reader().readInt();
                  Char var30;
                  if (Char.getMyChar().idChar == var25) {
                     var30 = Char.getMyChar();
                  } else {
                     var30 = GameScr.findCharInMap(var25);
                  }

                  if (var30 != null) {
                     var30.cf = new Item[5];

                     for (int var31 = 0; var31 < var30.cf.length; var31++) {
                        short var32;
                        if ((var32 = var29.reader().readShort()) > -1) {
                           var30.cf[var31] = new Item();
                           var30.cf[var31].indexUI = var31;
                           var30.cf[var31].typeUI = 51;
                           var30.cf[var31].template = ItemTemplates.getPart(var32);
                           var30.cf[var31].upgrade = var29.reader().readByte();
                           var30.cf[var31].expires = var29.reader().readLong();
                           var30.cf[var31].sys = var29.reader().readByte();
                           byte var33 = var29.reader().readByte();
                           var30.cf[var31].options = new MyVector();

                           for (int var28 = 0; var28 < var33; var28++) {
                              var30.cf[var31].options.addElement(new ItemOption(var29.reader().readUnsignedByte(), var29.reader().readInt()));
                           }
                        }
                     }
                  }
                  break;
               } catch (Exception var18) {
                  return;
               }
            case 1:
               Message var5 = var1;

               try {
                  Object var22 = null;
                  int var24 = var5.reader().readInt();
                  Char var6;
                  if (Char.getMyChar().idChar == var24) {
                     var6 = Char.getMyChar();
                  } else {
                     var6 = GameScr.findCharInMap(var24);
                  }

                  if (var6 != null) {
                     short var7 = var5.reader().readShort();
                     short var8 = var5.reader().readByte();
                     if (var7 > 0) {
                        short var26 = (short)var6.cx1;
                        short var27 = (short)(var6.cy1 - 40);
                        var6.mobVithu = new Mob(
                           (short)-1, false, false, false, false, false, var7, 1, 0, 0, 0, var26, (short)var27, (byte)4, (byte)0, var8 != 0, false
                        );
                        var6.mobVithu.status = 5;
                     } else {
                        var6.mobVithu = null;
                     }
                  }
                  break;
               } catch (Exception var17) {
                  var17.printStackTrace();
                  return;
               }
            case 2:
               var1 = var1;

               try {
                  short var2 = var1.reader().readShort();
                  String var9 = var1.reader().readUTF();
                  int var10 = var1.reader().readInt();
                  short var3 = var1.reader().readShort();
                  byte var4 = var1.reader().readByte();
                  if (var10 >= 0) {
                     short var11 = (short)var2;
                     int var12 = 0;

                     TimecountDown var13;
                     while (true) {
                        if (var12 >= GameScr.x.size()) {
                           var13 = null;
                           break;
                        }

                        TimecountDown var14;
                        if ((var14 = (TimecountDown)GameScr.x.elementAt(var12)) != null && var14.d == var11) {
                           var13 = var14;
                           break;
                        }

                        var12++;
                     }

                     TimecountDown var34 = var13;
                     if (var13 == null) {
                        var34 = new TimecountDown((short)var2, var3, var10, var9, (byte)var4);
                        GameScr.x.addElement(var34);
                     }

                     if (var34 != null) {
                        var34.b = var9;
                        var34.e = var3;
                        long var15 = var10;
                        var34.a = System.currentTimeMillis() + var15 * 1000L;
                        if (var4 == -2) {
                           var34.c = true;
                           break;
                        }
                     }
                  }
               } catch (Exception var19) {
               }

               return;
            default:
               return;
         }
      } catch (Exception var20) {
      }
   }
}
