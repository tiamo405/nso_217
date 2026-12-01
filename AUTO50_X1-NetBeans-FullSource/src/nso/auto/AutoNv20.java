package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.model.Skill;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.ui.MotherCanvas;
import nso.util.Res;
import nso.world.TileMap;

public class AutoNv20 extends AutoNv10 {
   private int a;
   private static int[] ab = new int[]{-1, 41, 50, 59, 68, 77, 86};
   private static int[] ac = new int[]{-1, 42, 51, 60, 69, 78, 87};

   private static int af() {
      Item[] var0 = Char.getMyChar().arrItemBag;
      int var1 = 0;

      for (int var2 = 0; var2 < var0.length; var2++) {
         Item var3;
         if ((var3 = var0[var2]) != null && var3.template.type == 26 && var3.template.id <= 4) {
            var1 += GameScr.cy[var3.template.id];
         }
      }

      return var1;
   }

   public AutoNv20() {
      super.reset();
      this.a = 0;
   }

   @Override
   public boolean checkTask(Char var1) {
      return var1.ctaskId >= 17;
   }

   @Override
   public void doTask(Char var1, int var2, byte var3) {
      if (var1.ctaskId < 9) {
         super.doTask(var1, (byte)var2, var3);
      } else {
         switch (var1.ctaskId) {
            case 9:
               if (var1.nClass.a != 0) {
                  if (TileMap.mapID == 28) {
                     this.nhatdo(-1);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(28, -1, -1, -1);
                  return;
               }

               if (this.a == 0) {
                  Code.popup_chat("Hãy vào lớp!");
                  Code.mode = null;
                  return;
               }
            case 10:
               if (var1.ca.a == 0) {
                  if (TileMap.mapID == 28) {
                     this.nhatdo(-1);
                     this.attack(5, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(28, -1, -1, -1);
                  return;
               }

               if (var1.ca.a == 1) {
                  if (TileMap.mapID == 4) {
                     this.nhatdo(-1);
                     this.attack(6, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(4, -1, -1, -1);
                  return;
               }

               if (var1.ca.a == 2) {
                  if (TileMap.mapID == 46) {
                     this.nhatdo(-1);
                     this.attack(7, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(46, -1, -1, -1);
                  return;
               }
               break;
            case 11:
               if (var1.ca.a == 0) {
                  if (TileMap.mapID == 28) {
                     this.nhatdo(-1);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(28, -1, -1, -1);
                  return;
               }

               if (var1.ca.a == 1) {
                  for (int var18 = 0; var18 < GameScr.vCharInMap.size(); var18++) {
                     Char var19;
                     if ((var19 = (Char)GameScr.vCharInMap.elementAt(var18)) != null) {
                        Service.gI().addFriend(var19.cName);
                     }
                  }
               }
               break;
            case 12:
               if (var1.ca.a == 0) {
                  if (TileMap.mapID == 3) {
                     this.nhatdo(-1);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(3, -1, -1, -1);
                  return;
               }

               boolean var7 = false;
               int var15 = -1;
               Item var17 = null;
               if (var1.ca.a == 1) {
                  var7 = true;
                  var15 = new int[]{194, 94, 114, 99, 109, 105, 119}[var1.nClass.a];
                  if ((var17 = var1.arrItemBody[1]) == null) {
                     var7 = false;
                     var17 = Code.get_item(var15);
                  }
               } else if (var1.ca.a == 2) {
                  var7 = true;
                  var15 = 174;
                  if ((var17 = var1.arrItemBody[9]) == null) {
                     var7 = false;
                     var17 = Code.get_item(174);
                  }
               } else if (var1.ca.a == 3) {
                  var7 = true;
                  var15 = var1.cgender == 1 ? 124 : 125;
                  if ((var17 = var1.arrItemBody[8]) == null) {
                     var7 = false;
                     var17 = Code.get_item(var15);
                  }
               }

               if (var17 == null) {
                  if (TileMap.mapID == 4) {
                     this.nhatdo(var15);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(4, -1, -1, -1);
                  return;
               }

               var3 = 0;
               int var8 = 0;
               if (var17.isTypeClothe()) {
                  var3 = (byte)(GameScr.cy[var17.upgrade] / 2);
                  var8 = GameScr.dc[var17.upgrade];
               } else if (var17.isTypeAdorn()) {
                  var3 = (byte)(GameScr.cz[var17.upgrade] / 2);
                  var8 = GameScr.dd[var17.upgrade];
               } else if (var17.isTypeStack()) {
                  var3 = (byte)(GameScr.da[var17.upgrade] / 2);
                  var8 = GameScr.de[var17.upgrade];
               }

               if (var3 << 1 <= af() && var8 << 1 <= var1.yen) {
                  if (TileMap.mapID != 22) {
                     this.remap(22, -2, -1, -1);
                     return;
                  }

                  if (var7) {
                     Service.gI().itemBodyToBag(var17.template.type);
                     AutoUtil.sleep(2000L);
                  }

                  int var20 = var17.upgrade;
                  GameScr.npc_b(6, 0, 0);
                  AutoUtil.sleep(2000L);
                  GameScr.ci = var17;

                  for (int var21 = 0; var21 < 2 && var17.upgrade == var20; var21++) {
                     GameScr.ca = new Item[18];
                     int var11 = 0;
                     int var12 = 0;

                     for (int var6 = 0; var6 < var1.arrItemBag.length && var12 < var3; var6++) {
                        Item var13;
                        if ((var13 = var1.arrItemBag[var6]) != null && var13.template.type == 26 && var13.template.id <= 3) {
                           var1.arrItemBag[var6] = null;
                           GameScr.ca[var11++] = var13;
                           var12 += GameScr.cy[var13.template.id];
                        }
                     }

                     do {
                        AutoUtil.sleep(1000L);
                        Service.gI().upgradeItem(GameScr.ci, GameScr.ca, false);
                        AutoUtil.sleep(2000L);
                     } while (GameScr.ca[0] == null);
                  }

                  GameScr.ci = null;
                  Service.gI().useItem(var17.indexUI);
                  if (var17.upgrade > var20) {
                     AutoSignal.waitNpcEffect();
                     return;
                  }
                  break;
               }

               if (TileMap.mapID == 46) {
                  this.nhatdo(1);
                  this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                  return;
               }

               this.remap(46, -1, -1, -1);
               return;
            case 13:
               if (var1.ca.a == 0) {
                  if (TileMap.mapID == 4) {
                     this.nhatdo(-1);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(4, -1, -1, -1);
                  return;
               }

               int var4 = var1.ca.a == 1 ? 56 : (var1.ca.a == 2 ? 0 : 73);
               if (TileMap.mapID != var4) {
                  if (TileMap.mapID != var2) {
                     this.remap(var2, -2, -1, -1);
                     return;
                  }

                  if (GameScr.mpPotion < 10 && var1.yen >= 300 * (10 - GameScr.mpPotion)) {
                     GameScr.npc_b(3, 0, 0);
                     Service.gI().buyItem(7, 1, 10 - GameScr.mpPotion);
                     AutoUtil.sleep(2000L);
                     return;
                  }

                  GameScr.npc_b(var3, 0, 0);
                  Service.gI().updateActive(var3, 0);
                  TileMap.waitMapLoad();
                  return;
               }

               if (var1.cHP < var1.cMaxHP / 2 && var1.cHP > 0) {
                  BinhHelper.dungBinhHp();
               }

               if (var1.cMP < var1.cMaxMP / 2 && var1.cHP > 0) {
                  BinhHelper.dungBinhMp();
               }

               Char var9;
               if (GameScr.vCharInMap.size() > 0 && (var9 = (Char)GameScr.vCharInMap.elementAt(0)) != null) {
                  Skill var10 = Auto.my_skill;
                  if (Res.abs(var1.cx1 - var9.cx1) > var10.dx || Res.abs(var1.cy1 - var9.cy1) > var10.dy) {
                     if (var1.ca.a == 2) {
                        if (!Char.isInScreen(var9)) {
                           Char.move(974, 240);
                           AutoUtil.sleep(500L);
                           MotherCanvas.a.b.keyPressed(-1);
                           AutoUtil.sleep(250L);
                           MotherCanvas.a.b.mapKeyPress(-1);
                           AutoUtil.sleep(500L);
                           return;
                        }

                        Char.move(var9.cx1 < TileMap.pxw ? var9.cx1 : TileMap.pxw - 50, var9.cy1);
                     } else {
                        Char.move(var9.cx1 < TileMap.pxw ? var9.cx1 : TileMap.pxw - 50, var9.cy1);
                     }
                  }

                  Auto.vect_mons.removeAllElements();
                  Auto.vect_player.removeAllElements();
                  Auto.vect_player.addElement(var9);
                  Service.gI().sendPlayerAttack(Auto.vect_mons, Auto.vect_player, 1);
                  if (System.currentTimeMillis() - var10.lastTimeUseThisSkill >= var10.coolDown) {
                     var10.lastTimeUseThisSkill = System.currentTimeMillis();
                     var10.l = true;
                     return;
                  }
               }
               break;
            case 14:
               Item var16;
               if (var1.cLevel >= 15 && (var16 = Code.get_item(ab[var1.nClass.a])) != null) {
                  Code.popup_chat("Học sách kĩ năng");
                  Service.gI().useItem(var16.indexUI);
                  AutoUtil.sleep(1000L);
               }

               if (var1.ca.a == 0) {
                  if (TileMap.mapID == 29) {
                     this.nhatdo(-1);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(29, -1, -1, -1);
                  return;
               }

               if (var1.ca.a == 1) {
                  if (TileMap.mapID == 29) {
                     if (Code.solg_hanhtrang() > 1) {
                        if (AutoUtil.checkItemExist(212)) {
                           this.nhatdo(212);
                           return;
                        }

                        this.chuyenkhu2(TileMap.zoneID);
                     } else {
                        Code.popup_chat("Hành trang đầy, dừng auto");
                        Code.mode = null;
                     }
                  }

                  this.remap(29, super.khu_auto, -1, -1);
                  return;
               }

               if (var1.ca.a == 2) {
                  if (TileMap.mapID == 40) {
                     this.attack(15, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     this.nhatdo(213);
                     return;
                  }

                  this.remap(40, -1, -1, -1);
                  return;
               }
               break;
            case 15:
               if (var1.ca.a == 0) {
                  if (TileMap.mapID == 63) {
                     this.nhatdo(-1);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(63, -1, -1, -1);
                  return;
               }

               if (TileMap.mapID != var2) {
                  this.remap(var2, -2, -1, -1);
                  return;
               }

               GameScr.npc_b(var3, 0, 0);
               AutoSignal.waitNpcEffect();
               Auto.tusat_vdmq();
               return;
            case 16:
               Item var5;
               if (var1.cLevel >= 20 && (var5 = Code.get_item(ac[var1.nClass.a])) != null) {
                  Code.popup_chat("Học sách kĩ năng");
                  Service.gI().useItem(var5.indexUI);
                  AutoUtil.sleep(1000L);
               }

               if (var1.ca.a == 0) {
                  if (TileMap.mapID == 63) {
                     this.nhatdo(-1);
                     this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(63, -1, -1, -1);
                  return;
               }

               if (var1.ca.a == 1) {
                  if (TileMap.mapID == 63) {
                     this.nhatdo(-1);
                     this.attack(23, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(63, -1, -1, -1);
                  return;
               }

               if (var1.ca.a == 2) {
                  if (TileMap.mapID == 47) {
                     this.nhatdo(-1);
                     this.attack(24, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
                     return;
                  }

                  this.remap(47, -1, -1, -1);
               }
         }
      }
   }

   @Override
   public String toString() {
      return "Auto NV 20";
   }
}
