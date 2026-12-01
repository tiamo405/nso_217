package nso.world;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.auto.Auto;
import nso.auto.Code;
import nso.effect.EffectAuto;
import nso.effect.MonsterDart;
import nso.effect.ServerEffect;
import nso.graphics.Frame;
import nso.graphics.ImageInfo;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.model.MainObject;
import nso.model.template.MobTemplate;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.util.MyVector;
import nso.util.Res;

public final class Mob extends MainObject {
   public static MobTemplate[] b;
   public int hp;
   public int maxHp;
   public int x1;
   public int y1;
   private int frame;
   public int dir = 1;
   private int dirV = 1;
   public int status;
   private int ag;
   private int ah;
   private int ai;
   public int i;
   public int j;
   public int k;
   public int l;
   private int aj;
   public short m;
   public boolean n;
   public boolean o;
   public boolean p;
   public boolean q;
   public boolean r;
   private MyVector ak = new MyVector();
   public int s;
   private Char al;
   private BuNhin am;
   public int dame;
   public int dameMp;
   public int sys;
   private int typeAtt;
   public short levelBoss;
   public short level;
   public boolean isBoss;
   private long timeStartDie = 0L;
   private int frameIndex = 0;
   public static Char CharAtt;
   public static MyVector vEggMonter = new MyVector();
   private static EggMonters egg;
   private static long as;
   private boolean at;
   public boolean aa = true;
   private long au;
   public Char ab;
   private boolean av;
   private boolean aw;
   public Char ac;
   public boolean ad;
   private Mob ax;
   private Char ay;
   private short az;
   private byte ba;
   private byte bb;
   private byte bc;
   private static byte[][] bd = new byte[][]{
      {3, 4, 5, 6},
      new byte[1],
      {2, 2, 2, 2, 3, 3, 3, 3},
      {0, 1},
      {0, 1},
      {3, 4, 5},
      new byte[1],
      {3, 3, 4, 4, 5, 5},
      new byte[1],
      {3, 4, 5},
      {0, 1, 2, 3, 4},
      {3, 4, 5},
      {4, 5, 6},
      new byte[1],
      {0, 1},
      {0, 1},
      {3, 3, 4, 4, 5, 5},
      {0, 1, 2},
      {0, 1, 2},
      {5, 6, 7, 8},
      {0, 1, 2},
      {0, 1, 2},
      {0, 1, 2},
      {3, 4, 5, 6},
      {0, 1, 2},
      {0, 1, 2, 3},
      {0, 1, 2},
      {0, 1, 2},
      {0, 1, 2},
      {0, 1, 2},
      new byte[1],
      new byte[1],
      new byte[1],
      new byte[1],
      {0, 1, 2},
      new byte[1],
      new byte[1],
      {0, 0, 1, 1, 2, 2},
      {0, 0, 1, 1, 2, 2, 3, 3, 4, 4},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 1},
      {0, 1}
   };
   private static byte[][] be = new byte[][]{
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      new byte[1]
   };
   private static byte[][] bf = new byte[][]{
      {5, 4, 3, 2, 1},
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      {5, 4, 3, 2, 1},
      {5, 4, 3, 2, 1},
      {5, 4, 3, 2, 1},
      new byte[0],
      {5, 4, 3, 2, 1},
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      new byte[0],
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      {0, 0, 1, 1, 2, 2, 3, 3},
      new byte[1]
   };
   private int bg;

   public Mob(
      short var1,
      boolean var2,
      boolean var3,
      boolean var4,
      boolean var5,
      boolean var6,
      int var7,
      int var8,
      int var9,
      int var10,
      int var11,
      short var12,
      short var13,
      byte var14,
      byte var15,
      boolean var16,
      boolean var17
   ) {
      byte[] var10000 = new byte[]{-1, 1};
      this.ad = false;
      this.bc = -1;
      this.bg = 0;
      this.n = var2;
      this.o = var3;
      this.p = var4;
      this.q = var5;
      this.r = var6;
      this.sys = var8;
      this.m = var1;
      this.s = var7;
      this.hp = var9;
      this.level = (short)var10;
      this.i = this.x1 = var12;
      this.j = this.y1 = var13;
      if (var7 != 168 && var7 != 179 && var7 != 175 && var7 != 177 && var7 != 202) {
         this.status = var14;
      } else {
         this.status = 8;
      }

      this.maxHp = var11;
      this.levelBoss = var15;
      this.isBoss = var16;
      if (var7 == 202) {
         egg = new EggMonters(this.i, this.j - 100);
         vEggMonter.addElement(egg);
         EggMonters.f = this;
      }

      if (b[var7].h == null) {
         b[var7].h = new Image[0];
         Service.gI().requestModTemplate(var7);
      }

      as = Res.random(2000, 3500);
      this.at = var17;
   }

   public final void update() {
      MobTemplate var1 = b[this.s];
      boolean var2 = var1 != null && var1.h != null && (this.isBoss || this.frame < var1.h.length && var1.h[this.frame] != null) && this.status != 0;
      if (var2) {
         if (this.al == null && (this.s == 168 || this.s == 179 || this.s == 175)) {
            this.status = 8;
         }

         if (this.ak != null || b[this.s].a == 0) {
            if (this.status != 3 && this.aa) {
               if (this.al != null) {
                  this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                  this.al = null;
               }

               this.aa = false;
            }

            if (this.hp <= 0 && this.m != -1) {
               this.status = 1;
            }

            label957:
            switch (this.status) {
               case 1:
                  this.n = false;
                  this.o = false;
                  this.p = false;
                  this.q = false;
                  this.r = false;
                  if (this.s != 98 && this.s != 99) {
                     this.ag++;
                     this.y1 = this.y1 + this.ag;
                     if (CharAtt != null) {
                        if (CharAtt.myskill != null) {
                           if (CharAtt.myskill.template.id > 72) {
                              if (GameCanvas.w % 9 == 0) {
                                 if (this.ah > 1) {
                                    this.ah += 5;
                                 } else if (this.ah < -1) {
                                    this.ah -= 5;
                                 }
                              }
                           } else if (GameCanvas.w % 2 == 0) {
                              if (this.ah > 1) {
                                 this.ah--;
                              } else if (this.ah < -1) {
                                 this.ah++;
                              }
                           }
                        }
                     } else if (Char.getMyChar() != null && Char.getMyChar().myskill != null) {
                        if (Char.getMyChar().myskill.template.id > 72) {
                           if (GameCanvas.w % 9 == 0) {
                              if (this.ah > 1) {
                                 this.ah += 5;
                              } else if (this.ah < -1) {
                                 this.ah -= 5;
                              }
                           }
                        } else if (GameCanvas.w % 2 == 0) {
                           if (this.ah > 1) {
                              this.ah--;
                           } else if (this.ah < -1) {
                              this.ah++;
                           }
                        }
                     }

                     this.x1 = this.x1 + this.ah;
                     int var9;
                     Mob var11;
                     if (this.s == 209 || this.s == 210) {
                        var11 = this;
                        var9 = 6;
                     } else if (this.s == 168 || this.s == 176 || this.s == 177 || this.s == 179 || this.s == 180 || this.s == 191) {
                        var11 = this;
                        var9 = 7;
                     } else if (this.s == 178 || this.s == 181 || this.s == 183 || this.s == 185 || this.s == 188 || this.s == 192 || this.s == 194) {
                        var11 = this;
                        var9 = 4;
                     } else if (this.s == 173 || this.s == 184) {
                        var11 = this;
                        var9 = 6;
                     } else if (this.s == 175) {
                        var11 = this;
                        var9 = 8;
                     } else if (this.s == 170 || this.s == 195 || this.s == 196 || this.s == 197 || this.s == 186 || this.s == 189 || this.s == 190) {
                        var11 = this;
                        var9 = 3;
                     } else if (this.s == 187) {
                        var11 = this;
                        var9 = 9;
                     } else if (this.s == 193) {
                        var11 = this;
                        var9 = 5;
                     } else if (this.s == 174) {
                        var11 = this;
                        var9 = 10;
                     } else {
                        var11 = this;
                        var9 = this.isBoss ? 10 : 2;
                     }

                     var11.frame = var9;
                     if (this.y1 > GameScr.gssye * 24 || this.x1 < GameScr.gssx * 24 || this.x1 > GameScr.gssxe * 24) {
                        this.ag = 0;
                        this.ah = 0;
                        this.x1 = this.y1 = 0;
                        this.hp = this.getTemplate().f;
                        this.status = 0;
                        if (this.s < 168) {
                           this.frame = 0;
                        } else {
                           this.frame = this.setFrameAppear(GameCanvas.w);
                        }

                        this.aj = 0;
                        return;
                     }

                     if (this.ai == 0 && (TileMap.tileTypeAtPixel(this.x1, this.y1) & 2) == 2) {
                        this.ag = this.ag > 4 ? -4 : -this.ag;
                        this.ai = 16;
                     }

                     if (this.ai > 0) {
                        this.ai--;
                     }
                  } else if (System.currentTimeMillis() - this.timeStartDie > 1200L) {
                     this.status = 0;
                  }
                  break;
               case 2:
                  this.aj = 0;
                  if (!this.isBoss || this.s <= 210) {
                     switch (b[this.s].c) {
                        case 0:
                        case 1:
                        case 2:
                        case 3:
                           if (this.s == 209 || this.s == 210) {
                              this.frame = 1;
                           } else if (this.s == 173
                              || this.s == 175
                              || this.s == 176
                              || this.s == 177
                              || this.s == 179
                              || this.s == 180
                              || this.s == 181
                              || this.s == 183
                              || this.s == 184
                              || this.s == 185) {
                              this.frame = 1;
                           } else if (this.s == 168 || this.s == 179) {
                              this.frame = 6;
                           } else if (this.s == 174) {
                              this.frame = 4;
                           } else {
                              int var13 = this.s;
                              boolean var15 = true;
                              this.frame = 0;
                           }

                           this.ag++;
                           if (this.ag > 10 + this.m % 10 && System.currentTimeMillis() - (this.au + as) >= 0L) {
                              this.status = 5;
                           }

                           if (this.isBoss) {
                              this.frame = GameCanvas.w % 101 > 1 ? 0 : 1;
                           }
                           break label957;
                        case 4:
                        case 5:
                           if (!this.isBoss) {
                              if (this.s < 168) {
                                 this.frame = GameCanvas.w % 4 > 1 ? 0 : 1;
                              } else {
                                 this.frame = this.setFrameMove(GameCanvas.w);
                              }
                           } else {
                              this.frame = b[this.s].k[this.frameIndex];
                           }

                           this.ag++;
                           if (this.ag > this.m % 3) {
                              this.status = 5;
                           }
                     }
                  } else if (b[this.s].k != null) {
                     this.ag++;
                     if (GameCanvas.w % 2 == 0) {
                        this.frameIndex++;
                     }

                     if (this.frameIndex >= b[this.s].k.length) {
                        this.frameIndex = 0;
                     }

                     this.frame = b[this.s].k[this.frameIndex];
                     if (this.ag > 10 + this.m % 10 && System.currentTimeMillis() - (this.au + as) >= 0L) {
                        this.status = 5;
                        this.ag = 0;
                     }
                  }
                  break;
               case 3:
                  if (this.ax != null || this.ay != null) {
                     this.updateAttk_Thunuoi();
                  } else if (this.az < 0) {
                     if (this.isBoss && this.s > 210) {
                        if (b[this.s].l != null) {
                           if (this.ag == 0) {
                              int var12 = 0;
                              int var14 = 0;
                              if (this.typeAtt == 0) {
                                 var12 = this.al.cx1;
                                 var14 = this.al.cy1;
                              } else if (this.typeAtt == 1) {
                                 var12 = this.am.a;
                                 var14 = this.am.b;
                              }

                              if (GameCanvas.w % 2 == 0) {
                                 this.frameIndex++;
                              }

                              if (Res.abs(var12 - this.x1) >= 48 && Res.abs(var14 - this.y1) >= 10) {
                                 if (this.frameIndex >= b[this.s].l[1].length) {
                                    this.ag = 1;
                                    this.frameIndex = 0;
                                 }

                                 this.frame = b[this.s].l[1][this.frameIndex];
                              } else {
                                 if (this.frameIndex >= b[this.s].l[0].length) {
                                    this.ag = 1;
                                    this.frameIndex = 0;
                                 }

                                 this.frame = b[this.s].l[0][this.frameIndex];
                              }
                           } else if (this.ag == 1) {
                              if (b[this.s].c != 0 && !this.o && !this.q && !this.r) {
                                 this.x1 = this.x1 + (this.i - this.x1) / 4;
                                 this.y1 = this.y1 + (this.j - this.y1) / 4;
                              }

                              if (Res.abs(this.i - this.x1) < 5 && Res.abs(this.j - this.y1) < 5) {
                                 this.status = 2;
                                 this.frameIndex = 0;
                                 this.ag = 0;
                                 this.ah = 0;
                              }
                           }
                        }
                     } else {
                        int var3;
                        Mob var4;
                        if (this.s == 209 || this.s == 210) {
                           var4 = this;
                           var3 = 6;
                        } else if (this.s == 176 || this.s == 177 || this.s == 179) {
                           var4 = this;
                           var3 = 6;
                        } else if (this.s == 175) {
                           var4 = this;
                           var3 = 7;
                        } else if (this.s == 180
                           || this.s == 181
                           || this.s == 183
                           || this.s == 184
                           || this.s == 173
                           || this.s == 188
                           || this.s == 192
                           || this.s == 194
                           || this.s == 202) {
                           var4 = this;
                           var3 = 3;
                        } else if (this.s == 193) {
                           var4 = this;
                           var3 = 4;
                        } else if (this.s != 187 && this.s != 168 && this.s != 175 && this.s != 176 && this.s != 179 && this.s != 174) {
                           var4 = this;
                           var3 = GameCanvas.w % 4 > 1 ? (b[this.s].c == 5 ? 3 : 0) : 1;
                        } else {
                           var4 = this;
                           var3 = this.setFrameAtt(GameCanvas.w);
                        }

                        var4.frame = var3;
                        if (this.ag == 0) {
                           int var5 = 0;
                           int var6 = 0;
                           if (this.typeAtt == 0) {
                              var5 = this.al.cx1;
                              var6 = this.al.cy1;
                           } else if (this.typeAtt == 1) {
                              var5 = this.am.a;
                              var6 = this.am.b;
                           }

                           if (Res.abs(var5 - this.x1) < 24 || Res.abs(var5 - this.x1) < 5 || b[this.s].c == 0) {
                              if (this.s == 168 || this.s == 176 || this.s == 177 || this.s == 179) {
                                 var4 = this;
                                 var3 = 6;
                              } else if (this.s == 175) {
                                 var4 = this;
                                 var3 = 7;
                              } else {
                                 label1054: {
                                    if (this.s != 180 && this.s != 181 && this.s != 183 && this.s != 184 && this.s != 173 && this.s != 202) {
                                       if (this.s == 187 || this.s == 168 || this.s == 179 || this.s == 174) {
                                          var4 = this;
                                          var3 = this.setFrameAtt(GameCanvas.w);
                                          break label1054;
                                       }

                                       var4 = this;
                                       if (b[this.s].h.length == 3) {
                                          var3 = 0;
                                          break label1054;
                                       }
                                    } else {
                                       var4 = this;
                                    }

                                    var3 = 3;
                                 }
                              }

                              var4.frame = var3;
                           }

                           if (this.isBoss && (Res.abs(var5 - this.x1) < 48 || Res.abs(var5 - this.x1) < 10 || b[this.s].c == 0)) {
                              this.frame = b[this.s].h.length == 3 ? 0 : 3;
                           }

                           if (this.isBoss) {
                              this.frameIndex++;
                              if (Res.abs(var5 - this.x1) >= 48 && Res.abs(var6 - this.y1) >= 10) {
                                 if (this.frameIndex >= b[this.s].l[1].length) {
                                    this.frameIndex = 0;
                                 }

                                 this.frame = b[this.s].l[1][this.frameIndex];
                              } else {
                                 if (this.frameIndex >= b[this.s].l[0].length) {
                                    this.frameIndex = 0;
                                 }

                                 this.frame = b[this.s].l[0][this.frameIndex];
                              }
                           }

                           if (this.frame == 3 || this.frame == 6 || this.frame == 7) {
                              this.ag = 1;
                           }

                           if (b[this.s].c != 0 && !this.o && this.q && this.r) {
                              this.x1 = this.x1 + (var5 - this.x1) / 3;
                           }

                           if (this.x1 > this.i + b[this.s].a) {
                              this.ag = 1;
                           }

                           if (this.x1 < this.i - b[this.s].a) {
                              this.ag = 1;
                           }

                           if ((b[this.s].c == 4 || b[this.s].c == 5) && !this.o) {
                              this.y1 = this.y1 + (var6 - this.y1) / 20;
                           }

                           this.ah++;
                           label802:
                           if (this.isBoss && Res.abs(var5 - this.x1) < 48 && Res.abs(var6 - this.y1) < 15
                              || Res.abs(var5 - this.x1) < 12 && Res.abs(var6 - this.y1) < 12
                              || this.ah > 12
                              || this.ag == 1
                              || b != null
                                 && b[this.s].l != null
                                 && this.frameIndex == b[this.s].l[0].length - 2
                                 && (this.getTemplate().e == 166 || this.getTemplate().e == 167)) {
                              this.ag = 1;
                              if (this.typeAtt == 0) {
                                 if (this.isBoss && Res.abs(var5 - this.x1) < 48 && Res.abs(var6 - this.y1) < 15) {
                                    this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                    this.aa = false;
                                    if (this.getTemplate().e == 210) {
                                       if (this.al.cx1 > this.x1) {
                                          ServerEffect.addServerEffect(142, this.x1, this.y1, 1);
                                       } else {
                                          ServerEffect.addServerEffect(142, this.x1, this.y1, 1, (byte)-1);
                                       }
                                       break label802;
                                    }

                                    if (this.getTemplate().e == 209) {
                                       if (this.al.cx1 > this.x1) {
                                          ServerEffect.addServerEffect(108, this.x1, this.y1, 1);
                                       } else {
                                          ServerEffect.addServerEffect(108, this.x1, this.y1, 1, (byte)-1);
                                       }
                                       break label802;
                                    }

                                    if (this.getTemplate().e == 114) {
                                       ServerEffect.addServerEffect(79, this.al, 3);
                                       break label802;
                                    }

                                    if (this.getTemplate().e == 115) {
                                       if (this.al == Char.getMyChar()) {
                                          GameScr.ez = 1;
                                       }

                                       GameScr.fa = 0;
                                       ServerEffect.addServerEffect(81, this.al.cx1, this.j + TileMap.size, 2);
                                       ServerEffect.addServerEffect(81, this.al.cx1 - 40, this.j + TileMap.size, 2);
                                       ServerEffect.addServerEffect(81, this.al.cx1 + 40, this.j + TileMap.size, 2);
                                       break label802;
                                    }

                                    if (this.getTemplate().e == 116) {
                                       if (this.al == Char.getMyChar()) {
                                          GameScr.ez = 1;
                                          GameScr.fa = 0;
                                       }

                                       if (this.al.cx1 > this.x1) {
                                          ServerEffect.addServerEffect(86, this.x1, this.y1 - this.l / 2 + 5, 1);
                                       } else {
                                          ServerEffect.addServerEffect(88, this.x1, this.y1 - this.l / 2 + 5, 1);
                                       }

                                       ServerEffect.addServerEffect(87, this.al.cx1, this.al.cy1 - this.al.bg / 2, 2);
                                       ServerEffect.addServerEffect(87, this.al.cx1 - 40, this.al.cy1 - this.al.bg / 2, 2);
                                       ServerEffect.addServerEffect(87, this.al.cx1 + 40, this.al.cy1 - this.al.bg / 2, 2);
                                       break label802;
                                    }

                                    if (this.getTemplate().e == 138) {
                                       if (this.al.cx1 > this.x1) {
                                          ServerEffect.addServerEffect(89, this.x1 + this.k / 2, this.y1 - this.l / 2 - 5, 1);
                                       } else {
                                          ServerEffect.addServerEffect(89, this.x1 - this.k / 2, this.y1 - this.l / 2 - 5, 1, (byte)-1);
                                       }

                                       ServerEffect.addServerEffect(90, this.al, 2);
                                       break label802;
                                    }

                                    if (this.getTemplate().e == 139) {
                                       if (this.al == Char.getMyChar()) {
                                          GameScr.ez = 1;
                                          GameScr.fa = 0;
                                       }

                                       ServerEffect.addServerEffect(91, this.al, 2);
                                       break label802;
                                    }

                                    if (this.getTemplate().e != 140 && this.getTemplate().e != 161) {
                                       if (this.getTemplate().e != 141 && this.getTemplate().e != 162) {
                                          if (this.getTemplate().e != 144 && this.getTemplate().e != 163) {
                                             if (this.getTemplate().e == 160) {
                                                if (this.al.cx1 > this.x1) {
                                                   ServerEffect.addServerEffect(123, this.x1 + this.k / 2, this.y1 - 5, 1);
                                                } else {
                                                   ServerEffect.addServerEffect(123, this.x1 - this.k / 2, this.y1 - 5, 1, (byte)-1);
                                                }

                                                ServerEffect.addServerEffect(91, this.al, 1);
                                                break label802;
                                             }

                                             if (this.getTemplate().e != 164 && this.getTemplate().e != 165) {
                                                if (this.getTemplate().e == 167) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(125, this.x1 + this.k / 2, this.y1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(125, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                   }
                                                } else if (this.getTemplate().e == 166) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(108, this.x1 + this.k / 2, this.y1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(108, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                   }
                                                } else if (this.getTemplate().e == 198) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(143, this.x1 + this.k / 2, this.y1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(143, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                   }
                                                } else if (this.getTemplate().e == 199) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(144, this.x1 + this.k / 2, this.y1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(144, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                   }
                                                } else if (this.getTemplate().e == 200) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(142, this.x1 + this.k / 2, this.y1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(142, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                   }
                                                } else if (this.getTemplate().e == 201) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(144, this.x1 + this.k / 2, this.y1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(144, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                   }
                                                } else if (this.getTemplate().e == 203) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(159, this.x1 + this.k / 2, this.y1, 1);
                                                      ServerEffect.addServerEffect(156, this.al.cx1, this.al.cy1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(159, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                      ServerEffect.addServerEffect(156, this.al.cx1, this.al.cy1, -1);
                                                   }
                                                } else if (this.getTemplate().e == 204) {
                                                   if (this.al.cx1 > this.x1) {
                                                      ServerEffect.addServerEffect(159, this.x1 + this.k / 2, this.y1, 1);
                                                      ServerEffect.addServerEffect(173, this.al.cx1, this.al.cy1, 1);
                                                   } else {
                                                      ServerEffect.addServerEffect(159, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                                      ServerEffect.addServerEffect(173, this.al.cx1, this.al.cy1, -1);
                                                   }
                                                }
                                                break label802;
                                             }

                                             if (this.al.cx1 > this.x1) {
                                                ServerEffect.addServerEffect(125, this.x1 + this.k / 2, this.y1, 1);
                                             } else {
                                                ServerEffect.addServerEffect(125, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                             }

                                             ServerEffect.addServerEffect(90, this.al, 1);
                                             break label802;
                                          }

                                          if (this.al == Char.getMyChar()) {
                                             GameScr.ez = 1;
                                             GameScr.fa = 0;
                                          }

                                          ServerEffect.addServerEffect(112, this.al, 2);
                                          ServerEffect.addServerEffect(109, this.al.cx1 - 40, this.al.cy1 - 40, 1);
                                          ServerEffect.addServerEffect(109, this.al.cx1 + 40, this.al.cy1 - 40, 1);
                                          ServerEffect.addServerEffect(109, this.al.cx1 - 20, this.al.cy1, 2);
                                          ServerEffect.addServerEffect(109, this.al.cx1 + 20, this.al.cy1, 2);
                                          break label802;
                                       }

                                       if (this.al.cx1 > this.x1) {
                                          ServerEffect.addServerEffect(108, this.x1 + this.k / 2, this.y1, 1);
                                       } else {
                                          ServerEffect.addServerEffect(108, this.x1 - this.k / 2, this.y1, 1, (byte)-1);
                                       }

                                       ServerEffect.addServerEffect(122, this.x1, this.y1, 1, (byte)this.dir);
                                       ServerEffect.addServerEffect(91, this.al, 1);
                                       break label802;
                                    }

                                    if (this.al == Char.getMyChar()) {
                                       GameScr.ez = 1;
                                       GameScr.fa = 0;
                                    }

                                    ServerEffect.addServerEffect(112, this.al, 2);
                                    ServerEffect.addServerEffect(109, this.al.cx1 - 40, this.al.cy1 - 40, 1);
                                    ServerEffect.addServerEffect(109, this.al.cx1 + 40, this.al.cy1 - 40, 1);
                                    ServerEffect.addServerEffect(109, this.al.cx1 - 20, this.al.cy1, 2);
                                    ServerEffect.addServerEffect(109, this.al.cx1 + 20, this.al.cy1, 2);
                                    break label802;
                                 }

                                 if (Res.abs(var5 - this.x1) >= 24 || Res.abs(var6 - this.y1) >= 15) {
                                    if (this.isBoss) {
                                       if (this.getTemplate().e == 210) {
                                          if (this.al.cx1 > this.x1) {
                                             ServerEffect.addServerEffect(178, this.al.cx1, this.al.cy1, 1);
                                          } else {
                                             ServerEffect.addServerEffect(178, this.al.cx1, this.al.cy1, 1, (byte)-1);
                                          }
                                       } else if (this.getTemplate().e == 209) {
                                          if (this.al.cx1 > this.x1) {
                                             ServerEffect.addServerEffect(179, this.al.cx1, this.al.cy1, 1);
                                          } else {
                                             ServerEffect.addServerEffect(179, this.al.cx1, this.al.cy1, 1, (byte)-1);
                                          }
                                       } else if (this.getTemplate().e == 114 || this.getTemplate().e == 115) {
                                          MonsterDart.addMonsterDart(
                                             this.x1 + (this.dir - 1) * 15,
                                             this.y1 - 20,
                                             this.isBoss,
                                             this.levelBoss,
                                             this.getTemplate().e,
                                             this.dame,
                                             this.dameMp,
                                             this.al
                                          );
                                       } else if (this.getTemplate().e == 116) {
                                          ServerEffect.addServerEffect(84, this.al, 2);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 138) {
                                          if (this.al == Char.getMyChar()) {
                                             GameScr.ez = 1;
                                             GameScr.fa = 0;
                                          }

                                          ServerEffect.addServerEffect(83, this.al, 2);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 139) {
                                          MonsterDart.addMonsterDart(
                                             this.x1 + (this.dir - 1) * 30,
                                             this.y1 - 30,
                                             this.isBoss,
                                             this.levelBoss,
                                             this.getTemplate().e,
                                             this.dame,
                                             this.dameMp,
                                             this.al
                                          );
                                       } else if (this.getTemplate().e == 140 || this.getTemplate().e == 161) {
                                          if (this.al == Char.getMyChar()) {
                                             GameScr.ez = 1;
                                             GameScr.fa = 0;
                                          }

                                          ServerEffect.addServerEffect(110, this.al, 2);
                                          ServerEffect.addServerEffect(104, this.al.cx1 - 20, this.al.cy1, 2);
                                          ServerEffect.addServerEffect(104, this.al.cx1 + 20, this.al.cy1, 2);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 141 || this.getTemplate().e == 162) {
                                          if (this.al == Char.getMyChar()) {
                                             GameScr.ez = 1;
                                             GameScr.fa = 0;
                                          }

                                          ServerEffect.addServerEffect(121, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 144 || this.getTemplate().e == 163) {
                                          MonsterDart.addMonsterDart(
                                             this.x1 + (this.dir - 1) * 15,
                                             this.y1 - 20,
                                             this.isBoss,
                                             this.levelBoss,
                                             this.getTemplate().e,
                                             this.dame,
                                             this.dameMp,
                                             this.al
                                          );
                                       } else if (this.getTemplate().e == 160) {
                                          ServerEffect.addServerEffect(124, this.al, 2);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 164 || this.getTemplate().e == 165) {
                                          ServerEffect.addServerEffect(126, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 167) {
                                          ServerEffect.addServerEffect(112, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(112, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(112, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 166) {
                                          ServerEffect.addServerEffect(92, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(92, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(92, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 198) {
                                          ServerEffect.addServerEffect(142, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(142, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(142, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 199) {
                                          ServerEffect.addServerEffect(143, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(143, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(143, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 200) {
                                          ServerEffect.addServerEffect(144, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(144, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(144, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 201) {
                                          ServerEffect.addServerEffect(108, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(108, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(108, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 203) {
                                          ServerEffect.addServerEffect(149, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(149, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(149, this.al, 1);
                                          ServerEffect.addServerEffect(156, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       } else if (this.getTemplate().e == 204) {
                                          ServerEffect.addServerEffect(153, this.al.cx1 + 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(153, this.al.cx1 - 5, this.al.cy1, 1);
                                          ServerEffect.addServerEffect(153, this.al, 1);
                                          ServerEffect.addServerEffect(173, this.al, 1);
                                          this.aa = false;
                                          this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                                       }
                                    } else {
                                       MonsterDart.addMonsterDart(
                                          this.x1 - 5, this.y1 + this.dir * 10, this.isBoss, this.level, this.getTemplate().e, this.dame, this.dameMp, this.al
                                       );
                                    }

                                    this.aa = false;
                                    break label802;
                                 }

                                 this.al.doInjure(this.dame, this.dameMp, this.isBoss, this.getTemplate().e);
                              } else {
                                 if (this.typeAtt != 1) {
                                    break label802;
                                 }

                                 if (Res.abs(var5 - this.x1) < 24 && Res.abs(var6 - this.y1) < 15) {
                                    this.am.d = true;
                                 } else if (this.isBoss) {
                                    MonsterDart.addMonsterDart(this.x1 - 5, this.y1 + this.dir * 10 - 20, this.am);
                                 } else {
                                    MonsterDart.addMonsterDart(this.x1 - 5, this.y1 + this.dir * 10, this.am);
                                 }
                              }

                              this.aa = false;
                           }

                           this.dir = this.x1 < var5 ? 1 : -1;
                        } else if (this.ag == 1) {
                           if (b[this.s].c != 0 && !this.o && !this.q && !this.r) {
                              this.x1 = this.x1 + (this.i - this.x1) / 4;
                              this.y1 = this.y1 + (this.j - this.y1) / 4;
                           }

                           if (Res.abs(this.i - this.x1) < 5 && Res.abs(this.j - this.y1) < 5) {
                              this.status = 2;
                              this.ag = 0;
                              this.ah = 0;
                           }
                        }
                     }
                  } else {
                     this.updateTypeMobAttk();
                  }
                  break;
               case 4:
                  this.aj = 0;
                  this.frame = 0;
                  this.ag++;
                  if (this.ag > 40 + this.m % 5) {
                     this.y1 -= 2;
                     this.status = 5;
                     this.ag = 0;
                  }
                  break;
               case 5:
                  try {
                     if (GameCanvas.w % 4 == 0 && this.isBoss) {
                        this.frameIndex++;
                        if (this.frameIndex > b[this.s].k.length - 1) {
                           this.frameIndex = 0;
                        }
                     }
                  } catch (Exception var7) {
                  }

                  this.aj = 0;
                  this.updateMobAttack();
                  break;
               case 6:
                  this.aj = 0;
                  this.ag++;
                  this.y1 = this.y1 + this.ag;
                  if (this.y1 >= this.j) {
                     this.y1 = this.j;
                     this.ag = 0;
                     this.status = 5;
                  }
                  break;
               case 7:
                  this.updateInjure();
                  break;
               case 8:
                  this.frame = 0;
                  break;
               case 9:
                  this.frame = this.setFrameDisappear(GameCanvas.w);
                  if (this.frame == 1) {
                     this.status = 8;
                  }
            }

            this.setatk_mob();
            if (this.at && this.hp <= 0) {
               GameScr.vMob.removeElement(this);
               if (this.levelBoss > 0) {
                  Auto.remove_Mob(this);
               }
            }

            this.updateDataEff((byte)1, this.status);
         }
      }
   }

   public final void setInjure() {
      if (this.hp > 0) {
         this.aj = 4;
         this.status = 7;
      }
   }

   public final void setAttack(Char var1) {
      this.aa = true;
      this.al = var1;
      this.ag = 0;
      this.ah = 0;
      this.status = 3;
      if (this.s == 209 || this.s == 210) {
         this.frameIndex = 0;
      } else if (this.s == 168 || this.s == 176 || this.s == 177 || this.s == 179) {
         this.frameIndex = 6;
      } else if (this.s == 169 || this.s == 171 || this.s == 172 || this.s == 182) {
         this.frameIndex = 2;
      } else if (this.s == 175) {
         this.frameIndex = 7;
      } else if (this.s == 181 || this.s == 185 || this.s == 188 || this.s == 194 || this.s == 192) {
         this.frameIndex = 3;
      } else if (this.s == 183 || this.s == 170 || this.s == 193) {
         this.frameIndex = 4;
      } else if (this.s != 187 && this.s != 168 && this.s != 175 && this.s != 176 && this.s != 179 && this.s != 174) {
         this.frameIndex = 0;
      } else {
         this.frameIndex = this.setFrameAtt(GameCanvas.w);
      }

      this.typeAtt = 0;
   }

   public final void setAttack(BuNhin var1) {
      this.am = var1;
      this.ag = 0;
      this.ah = 0;
      this.status = 3;
      this.typeAtt = 1;
   }

   private void updateInjure() {
      if (!Code.isDongBangQuaiEffective()) {
         this.frame = this.isBoss
            ? (
               this.getTemplate().e == 204
                  ? 9
                  : (this.getTemplate().e == 203 ? 9 : (this.getTemplate().e == 139 ? 4 : (this.getTemplate().e == 160 ? 12 : 10)))
            )
            : 2;
         if (this.getTemplate().e == 209 || this.getTemplate().e == 210) {
            this.frame = 3;
         } else if (this.getTemplate().e == 141) {
            this.frame = 13;
         } else if (this.getTemplate().e == 169
            || this.getTemplate().e == 170
            || this.getTemplate().e == 171
            || this.getTemplate().e == 172
            || this.getTemplate().e == 182) {
            this.frame = 3;
         } else if (this.getTemplate().e == 168
            || this.getTemplate().e == 176
            || this.getTemplate().e == 177
            || this.getTemplate().e == 179
            || this.getTemplate().e == 180) {
            this.frame = 7;
         } else if (this.getTemplate().e == 173 || this.getTemplate().e == 184) {
            this.frame = 6;
         } else if (this.getTemplate().e == 181 || this.getTemplate().e == 178 || this.getTemplate().e == 185 || this.getTemplate().e == 202) {
            this.frame = 4;
         } else if (this.getTemplate().e == 174) {
            this.frame = 10;
         } else if (this.getTemplate().e == 183) {
            this.frame = 5;
         } else if (this.getTemplate().e == 175) {
            this.frame = 8;
         }

         this.aj--;
         if (this.aj > 0) {
            if (b[this.s].c != 0 && this.x1 > this.i - b[this.s].a) {
               b[this.s].getClass();
            }
         } else {
            if ((this.ac == null || !this.ad) && this.hp != 0) {
               this.status = 5;
               if (this.ac != null) {
                  this.dir = -this.ac.cdir;
                  if (Res.abs(this.x1 - this.ac.cx1) < 24) {
                     this.status = 2;
                  }
               }

               this.ag = this.ah = this.ai = 0;
               this.aj = 0;
            } else {
               this.status = 1;
               this.ah = this.ac.cdir << 3;
               this.ag = -5;
               this.ai = 0;
            }

            this.ac = null;
         }
      }
   }

   private void updateTypeMobAttk() {
      if (this.ag == 0) {
         boolean var1 = false;
         boolean var2 = false;
         int var3 = this.al.cx1;
         int var4 = this.al.cy1;
         this.typeAtt = this.ba;
         if (b[this.s].b > 0) {
            this.dir = this.x1 >= var3 ? 0 : 1;
         }

         if (this.isBoss) {
            this.frameIndex++;
            if (this.frameIndex >= b[this.s].l[this.typeAtt].length) {
               this.frameIndex = 0;
               this.status = 2;
               this.ax = null;
               this.ay = null;
               this.ag = 0;
               this.ah = 0;
            }

            if (this.frameIndex == b[this.s].l[this.typeAtt].length - 1) {
               if (this.bb == 0) {
                  ServerEffect.addServerEffect(this.az, var3, var4, 1, (byte)(this.dir == 0 ? -1 : 1));
               } else if (this.bb == 1 && this.az > -1) {
                  EffectAuto.addEffectAuto(this.az, var3, var4, (byte)1, (short)-1, this.dir == 0 ? -1 : 1);
               }
            }

            this.frame = b[this.s].l[this.ba][this.frameIndex];
         } else {
            ServerEffect.addServerEffect(this.az, var3, var4, 1, (byte)(this.dir == 0 ? -1 : 1));
         }

         if (b[this.s].c != 0 && !this.o && this.q && this.r) {
            this.x1 = this.x1 + (var3 - this.x1) / 3;
         }

         if (this.x1 > this.i + b[this.s].a) {
            this.ag = 1;
         }

         if (this.x1 < this.i - b[this.s].a) {
            this.ag = 1;
            return;
         }
      } else if (this.ag == 1) {
         if (b[this.s].c != 0 && !this.o && !this.q && !this.r) {
            this.x1 = this.x1 + (this.i - this.x1) / 4;
            this.y1 = this.y1 + (this.j - this.y1) / 4;
         }

         if (Res.abs(this.i - this.x1) < 5 && Res.abs(this.j - this.y1) < 5) {
            this.status = 2;
            this.frameIndex = 0;
            this.ag = 0;
            this.ah = 0;
         }
      }
   }

   public static int getDistance(int var0, int var1, int var2, int var3) {
      int var4 = var0 - var2;
      int var5 = var1 - var3;
      int var6 = var4 * var4 + var5 * var5;
      if (var6 <= 0) {
         return 0;
      } else {
         int var7 = (var6 + 1) / 2;

         int var8;
         do {
            var8 = var7;
            var7 = var7 / 2 + var6 / (var7 * 2);
         } while (Math.abs(var8 - var7) > 1);

         return var7;
      }
   }

   private void updateMobAttack() {
      try {
         if (!Code.isDongBangQuaiEffective()) {
            if (this.ad) {
               this.status = 1;
               this.ah = this.ac.cdir << 3;
               this.ag = -5;
               this.ai = 0;
            }

            if (!this.q) {
               if (!this.o && !this.r) {
                  switch (b[this.s].c) {
                     case 0:
                        if (this.s == 176) {
                           this.status = 9;
                        }

                        this.frame = 0;
                        return;
                     case 1:
                     case 2:
                     case 3:
                        byte var8 = b[this.s].b;
                        if (b[this.s].b == 1) {
                           if (GameCanvas.w % 2 == 1) {
                              return;
                           }
                        } else if (var8 > 2) {
                           var8 = (byte)(var8 + this.m % 2);
                        } else if (GameCanvas.w % 2 == 1 && b[this.s].b != 0) {
                           var8--;
                        }

                        this.x1 = this.x1 + var8 * this.dir;
                        if (Res.random(0, b[this.s].a) == b[this.s].a / 3) {
                           this.status = 2;
                           this.au = System.currentTimeMillis();
                        }

                        if (this.x1 > this.i + b[this.s].a) {
                           this.dir = -1;
                           if (this.s == 168 || this.s == 177) {
                              this.status = 9;
                              this.ag = 0;
                           }
                        } else if (this.x1 < this.i - b[this.s].a) {
                           this.dir = 1;
                           if (this.s == 168 || this.s == 177) {
                              this.status = 9;
                              this.ag = 0;
                           }
                        }

                        if (!this.isBoss) {
                           if (this.s < 168) {
                              this.frame = GameCanvas.w % 4 > 1 ? 0 : 1;
                              return;
                           }

                           this.frame = this.setFrameMove(GameCanvas.w);
                           return;
                        }

                        this.frame = b[this.s].k[this.frameIndex];
                        return;
                     case 4:
                        if (this.s < 236) {
                           byte var7 = (byte)(b[this.s].b + this.m % 2);
                           this.x1 = this.x1 + var7 * this.dir;
                           if (GameCanvas.w % 10 > 2 && this.s != 205 && this.s != 206 && this.s != 207 && this.s != 208) {
                              this.bc = -1;
                              this.y1 = this.y1 + var7 * this.dirV;
                           }

                           if (this.x1 > this.i + b[this.s].a) {
                              this.dir = -1;
                              if (this.s == 179 || this.s == 175) {
                                 this.status = 9;
                              }

                              this.ag = 0;
                           } else if (this.x1 < this.i - b[this.s].a) {
                              this.dir = 1;
                              if (this.s == 179 || this.s == 175) {
                                 this.status = 9;
                              }

                              this.ag = 0;
                           }

                           if (this.y1 > this.j + 24) {
                              this.dirV = -1;
                           } else if (this.y1 < this.j - (20 + GameCanvas.w % 10)) {
                              this.dirV = 1;
                           }

                           if (this.isBoss) {
                              this.frame = b[this.s].k[this.frameIndex];
                              return;
                           }

                           if (this.s < 168) {
                              this.frame = GameCanvas.w % 4 > 1 ? 0 : 1;
                           } else {
                              this.frame = this.setFrameMove(GameCanvas.w);
                           }

                           return;
                        }

                        if (this.ab != null) {
                           byte var5 = b[this.s].b;
                           byte var2 = b[this.s].b;
                           if (this.ab.statusMe != 1 && this.ab.statusMe != 6 && getDistance(this.x1, this.y1, this.ab.cx1, this.ab.cy1) > b[this.s].a) {
                              var5 = (byte)(b[this.s].b + 2);
                           }

                           var5 = (byte)(var5 + this.m % 2);
                           var2 = (byte)(var2 + this.m % 2);
                           if (this.ab.statusMe != 1 && this.ab.statusMe != 6) {
                              this.aw = false;
                              this.av = false;
                              if (this.x1 <= this.i + b[this.s].a) {
                                 if (this.x1 < this.i - b[this.s].a) {
                                    this.dir = 1;
                                    if (this.s == 179 || this.s == 175) {
                                       this.status = 9;
                                    }

                                    this.ag = 0;
                                 }
                              } else {
                                 this.dir = -1;
                                 if (this.s == 179 || this.s == 175) {
                                    this.status = 9;
                                 }

                                 this.ag = 0;
                              }
                           } else if (this.x1 - this.i >= b[this.s].a) {
                              this.av = true;
                              this.aw = false;
                           } else if (this.i - this.x1 >= b[this.s].a) {
                              this.aw = true;
                              this.av = false;
                           }

                           if (this.av) {
                              this.dir = -1;
                           }

                           if (this.aw) {
                              this.dir = 1;
                           }

                           this.x1 = this.x1 + var5 * this.dir;
                           if (GameCanvas.w % 10 > 2 && this.s != 205 && this.s != 206 && this.s != 207 && this.s != 208) {
                              this.bc = -1;
                              this.y1 = this.y1 + var2 * this.dirV;
                           }

                           if (this.y1 > this.j + 24) {
                              this.dirV = -1;
                           } else if (this.y1 < this.j - (20 + GameCanvas.w % 10)) {
                              this.dirV = 1;
                           }

                           if (!this.isBoss) {
                              if (this.s < 168) {
                                 this.frame = GameCanvas.w % 4 > 1 ? 0 : 1;
                                 return;
                              }

                              this.frame = this.setFrameMove(GameCanvas.w);
                           }
                        }

                        return;
                     case 5:
                        byte var1 = (byte)(b[this.s].b + this.m % 2);
                        this.x1 = this.x1 + var1 * this.dir;
                        var1 = (byte)(var1 + (GameCanvas.w + this.m) % 2);
                        if (GameCanvas.w % 10 > 2) {
                           this.y1 = this.y1 + var1 * this.dirV;
                        }

                        if (this.x1 > this.i + b[this.s].a) {
                           this.dir = -1;
                           if (this.s != 179 && this.s != 175) {
                              this.status = 2;
                           } else {
                              this.status = 9;
                           }

                           this.ag = 0;
                        } else if (this.x1 < this.i - b[this.s].a) {
                           this.dir = 1;
                           if (this.s != 179 && this.s != 175) {
                              this.status = 2;
                           } else {
                              this.status = 9;
                           }

                           this.ag = 0;
                        }

                        if (this.y1 > this.j + 24) {
                           this.dirV = -1;
                        } else if (this.y1 < this.j - (20 + GameCanvas.w % 10)) {
                           this.dirV = 1;
                        }

                        if (TileMap.tileTypeAt(this.x1, this.y1, 2)) {
                           if (GameCanvas.w % 10 > 5) {
                              this.y1 = TileMap.tileYofPixel(this.y1);
                              this.status = 4;
                              this.ag = 0;
                           }

                           this.dirV = -1;
                        }

                        if (!this.isBoss) {
                           if (this.s < 168) {
                              this.frame = GameCanvas.w % 4 > 1 ? 3 : 1;
                              return;
                           }

                           this.frame = this.setFrameMove(GameCanvas.w);
                           return;
                        }

                        this.frame = b[this.s].k[this.frameIndex];
                  }
               } else {
                  this.frame = 0;
               }
            }
         }
      } catch (Exception var3) {
      }
   }

   public final MobTemplate getTemplate() {
      return b[this.s];
   }

   public final boolean isPaint() {
      if (this.x1 < GameScr.p) {
         return false;
      } else if (this.x1 > GameScr.p + GameScr.i) {
         return false;
      } else if (this.y1 < GameScr.q) {
         return false;
      } else if (this.y1 > GameScr.q + GameScr.j + 30) {
         return false;
      } else if (b[this.s] == null) {
         return false;
      } else {
         if (!this.isBoss) {
            if (this.frame >= b[this.s].h.length) {
               return false;
            }

            if (b[this.s].h[this.frame] == null) {
               return false;
            }

            if (this.s != 179 && this.s != 175 && this.s != 202) {
               if (this.s == 176 && (this.frame == 1 || this.frame == 0)) {
                  return false;
               }
            } else if (this.status == 8) {
               return false;
            }
         }

         return this.status != 0;
      }
   }

   public static boolean check() {
      return Char.getMyChar().cHpNew <= 0 || Char.getMyChar().statusMe == 14 || Char.getMyChar().statusMe == 5;
   }

   public static Mob getMob() {
      Mob var0 = null;

      for (int var1 = 0; var1 < GameScr.vMob.size(); var1++) {
         if (((Mob)GameScr.vMob.elementAt(var1)).status != 0
            && ((Mob)GameScr.vMob.elementAt(var1)).status != 1
            && ((Mob)GameScr.vMob.elementAt(var1)).hp > 0
            && ((Mob)GameScr.vMob.elementAt(var1)).level != 3) {
            var0 = (Mob)GameScr.vMob.elementAt(var1);
         }
      }

      if (!var0.isBoss && var0.level != 3) {
         Auto.d(var0);
      }

      return var0;
   }

   public final void paint(mGraphics var1) {
      if (this.isPaint()) {
         int var2 = this.y1;
         if (this.s == 205 || this.s == 206 || this.s == 207 || this.s == 208) {
            this.bc++;
            if (this.bc > Char.en.length - 1) {
               this.bc = 0;
            }
         }

         if (this.bc > -1) {
            var2 += Char.en[this.bc];
         }

         MobTemplate var3 = b[this.s];
         if (!this.isBoss) {
            if (this.k == 0) {
               this.k = mGraphics.getImageWidth(var3.h[0]);
            }

            if (this.l == 0) {
               this.l = mGraphics.getImageHeight(var3.h[0]);
            }
         } else {
            this.k = 40;
            this.l = 40;
         }

         this.paintBottomDataEff(var1, this.x1, var2, 0);

         try {
            int var4 = this.dir > 0 ? 0 : 2;
            if (this.s == 219) {
               var4 = 0;
            }

            if ((this.s == 98 || this.s == 99) && this.status == 1) {
               long var30;
               if ((var30 = System.currentTimeMillis()) - this.timeStartDie < 400L) {
                  var1.drawRegion(
                     var3.h[this.frame],
                     0,
                     0,
                     mGraphics.getImageWidth(var3.h[this.frame]),
                     mGraphics.getImageHeight(var3.h[this.frame]),
                     var4,
                     this.x1,
                     var2,
                     StaticObj.d
                  );
               } else if (var30 - this.timeStartDie < 800L) {
                  var1.drawRegion(
                     var3.h[this.frame],
                     0,
                     0,
                     mGraphics.getImageWidth(var3.h[this.frame]),
                     3 * mGraphics.getImageHeight(var3.h[this.frame]) / 5,
                     var4,
                     this.x1,
                     var2,
                     StaticObj.d
                  );
               } else if (var30 - this.timeStartDie < 1200L) {
                  var1.drawRegion(
                     var3.h[this.frame],
                     0,
                     0,
                     mGraphics.getImageWidth(var3.h[this.frame]),
                     mGraphics.getImageHeight(var3.h[this.frame]) / 3,
                     var4,
                     this.x1,
                     var2,
                     StaticObj.d
                  );
               }

               if (GameCanvas.w % 8 < 2) {
                  SmallImage.drawSmallImage(var1, 457, this.x1, var2, 0, StaticObj.d);
               } else if (GameCanvas.w % 8 < 4) {
                  SmallImage.drawSmallImage(var1, 458, this.x1, var2, 0, StaticObj.d);
               } else if (GameCanvas.w % 8 < 6) {
                  SmallImage.drawSmallImage(var1, 459, this.x1, var2, 0, StaticObj.d);
               }
            } else if (this.isBoss) {
               if (this.getTemplate().j != null) {
                  if (this.s < 236) {
                     Frame var29 = this.getTemplate().j[this.frame];

                     for (int var22 = 0; var22 < var29.a.length; var22++) {
                        MobTemplate var35 = this.getTemplate();
                        byte var6 = var29.c[var22];
                        ImageInfo var40 = var35.i[var6];
                        if (this.dir > 0) {
                           var1.drawRegion(
                              this.getTemplate().h[0], var40.a, var40.b, var40.c, var40.d, 0, this.x1 + var29.a[var22], var2 + var29.b[var22] - 1, 20
                           );
                        } else {
                           var1.drawRegion(
                              this.getTemplate().h[0], var40.a, var40.b, var40.c, var40.d, 2, this.x1 - var29.a[var22], var2 + var29.b[var22] - 1, 24
                           );
                        }
                     }
                  } else {
                     mGraphics var9 = var1;
                     Mob var10 = this;

                     try {
                        if (GameCanvas.w % 2 == 0 && var10.status != 3) {
                           var10.bg++;
                           if (var10.bg > var10.getTemplate().k.length - 1) {
                              var10.bg = 0;
                           }

                           var10.frame = var10.getTemplate().k[var10.bg];
                        }

                        Frame var7 = var10.getTemplate().j[var10.frame];

                        for (int var5 = 0; var5 < var7.a.length; var5++) {
                           if (var7.e[var5] != 0) {
                              MobTemplate var8 = var10.getTemplate();
                              int var11 = var7.c[var5];
                              ImageInfo var12;
                              var11 = (var12 = var8.i[var11]).a;
                              int var13 = var12.b;
                              int var14 = var12.c;
                              int var15 = var12.d;
                              int var16 = var7.a[var5];
                              short var17 = var7.b[var5];
                              if (var11 > var10.getTemplate().h[0].getWidth()) {
                                 var11 = 0;
                              }

                              if (var13 > var10.getTemplate().h[0].getHeight()) {
                                 var13 = 0;
                              }

                              if (var11 + var14 > var10.getTemplate().h[0].getWidth()) {
                                 var14 = var10.getTemplate().h[0].getWidth() - var11;
                              }

                              if (var13 + var15 > var10.getTemplate().h[0].getHeight()) {
                                 var15 = var10.getTemplate().h[0].getHeight() - var13;
                              }

                              int var18 = var7.d[var5] == 1 ? 2 : 0;
                              if (var10.dir == 1) {
                                 if (var18 == 2) {
                                    var18 = 0;
                                    var16 += var14;
                                 } else {
                                    var18 = 2;
                                    var16 = -(var16 + var14);
                                 }
                              }

                              var9.drawRegion(var10.getTemplate().h[0], var11, var13, var14, var15, var18, var10.x1 + var16, var10.y1 + var17, 0);
                           }
                        }
                     } catch (Exception var19) {
                        var19.printStackTrace();
                        System.err.println("Err paintTopMobNew:" + this.s);
                     }

                     this.paintBottomMobNew(var1);
                  }
               }
            } else if (this.s == 168 && this.status != 8) {
               var1.drawRegion(
                  var3.h[this.frame],
                  0,
                  0,
                  mGraphics.getImageWidth(var3.h[this.frame]),
                  mGraphics.getImageHeight(var3.h[this.frame]),
                  var4,
                  this.x1,
                  var2,
                  StaticObj.d
               );
            } else {
               var1.drawRegion(
                  var3.h[this.frame],
                  0,
                  0,
                  mGraphics.getImageWidth(var3.h[this.frame]),
                  mGraphics.getImageHeight(var3.h[this.frame]),
                  var4,
                  this.x1,
                  var2,
                  StaticObj.d
               );
            }

            this.paintTopDataEff(var1, this.x1, var2, 0);
         } catch (Exception var20) {
            var20.printStackTrace();
         }

         int var21 = var2;
         if (Char.getMyChar().mobFocus != null && Char.getMyChar().mobFocus.equals(this) && this.status != 1) {
            if (this.isBoss) {
               int var31 = this.maxHp;
               if (this.maxHp < this.hp) {
                  var31 = this.hp;
               }

               int var23 = (int)(this.hp * 100L / var31);
               int var36 = this.k;
               byte var27 = 4;
               if (this.levelBoss == 1 || this.levelBoss == 2 || this.levelBoss == 3 || this.isBoss) {
                  var27 = 6;
                  var36 += var36 / 2;
               }

               var36 += 2;
               if ((var23 = var36 * var23 / 100) < 2) {
                  var23 = 2;
               }

               if (this.s == 140 || this.s == 160) {
                  var21 = var2 - 20;
               }

               if (this.s != 142 && this.s != 143) {
                  var1.setColor(16777215);
                  var1.fillRect(this.x1 - var36 / 2 - 1, var21 - this.l - 12, var36, var27);
                  var1.setColor(this.getHPColor());
                  var1.fillRect(this.x1 - var36 / 2 - 1, var21 - this.l - 12, var23, var27);
                  var1.setColor(0);
                  var1.drawRect(this.x1 - var36 / 2 - 1, var21 - this.l - 12, var36, var27);
               } else {
                  SmallImage.drawSmallImage(var1, 988, this.x1, var21 - this.l, 0, 33);
               }
            } else {
               int var32 = this.maxHp;
               if (this.maxHp < this.hp) {
                  var32 = this.hp;
               }

               int var25 = (int)(this.hp * 100L / var32);
               int var38 = this.k;
               if (this.s > 167) {
                  var38 = this.k / 2;
               }

               byte var28 = 4;
               if (this.levelBoss == 1 || this.levelBoss == 2 || this.levelBoss == 3 || this.isBoss) {
                  var28 = 6;
                  var38 += var38 / 2;
               }

               var38 += 2;
               if ((var25 = var38 * var25 / 100) < 2) {
                  var25 = 2;
               }

               if (this.s == 140 || this.s == 160) {
                  var21 = var2 - 20;
               }

               if (this.s != 142 && this.s != 143) {
                  var1.setColor(16777215);
                  var1.fillRect(this.x1 - var38 / 2 - 1, var21 - this.l - 12, var38, var28);
                  var1.setColor(this.getHPColor());
                  var1.fillRect(this.x1 - var38 / 2 - 1, var21 - this.l - 12, var25, var28);
                  var1.setColor(0);
                  var1.drawRect(this.x1 - var38 / 2 - 1, var21 - this.l - 12, var38, var28);
               } else {
                  SmallImage.drawSmallImage(var1, 988, this.x1, var21 - this.l, 0, 33);
               }
            }

            if (this.levelBoss > 0) {
               if (this.levelBoss == 1) {
                  mFont.j.drawString(var1, TextGame.ja[this.levelBoss], this.x1, var21 - this.l - 26, 2, mFont.k);
               } else if (this.levelBoss == 2) {
                  mFont.j.drawString(var1, TextGame.ja[this.levelBoss], this.x1, var21 - this.l - 26, 2, mFont.k);
               } else if (this.levelBoss == 3) {
                  mFont.h.drawString(var1, TextGame.ja[this.levelBoss], this.x1, var21 - this.l - 26, 2, mFont.k);
               }

               if (this.n) {
                  SmallImage.drawSmallImage(var1, 494, this.x1, var21 - this.l - 28, 0, 33);
               }
            } else if (this.n) {
               SmallImage.drawSmallImage(var1, 494, this.x1, var21 - this.l - 15, 0, 33);
            }
         } else if (this.levelBoss > 0) {
            if (this.levelBoss == 1) {
               mFont.j.drawString(var1, TextGame.ja[this.levelBoss], this.x1, var2 - this.l - 20, 2, mFont.k);
            } else if (this.levelBoss == 2) {
               mFont.j.drawString(var1, TextGame.ja[this.levelBoss], this.x1, var2 - this.l - 20, 2, mFont.k);
            } else if (this.levelBoss == 3) {
               mFont.h.drawString(var1, TextGame.ja[this.levelBoss], this.x1, var2 - this.l - 20, 2, mFont.k);
            }

            if (this.n) {
               SmallImage.drawSmallImage(var1, 494, this.x1, var2 - this.l - 22, 0, 33);
            }
         } else if (this.n) {
            SmallImage.drawSmallImage(var1, 494, this.x1, var2 - this.l - 5, 0, 33);
         }

         if (this.o) {
            if (GameCanvas.w % 2 == 0) {
               SmallImage.drawSmallImage(var1, 1082, this.x1, var2 - this.l / 2, 0, 3);
            } else {
               SmallImage.drawSmallImage(var1, 1084, this.x1, var2 - this.l / 2, 0, 3);
            }
         }

         if (this.q) {
            SmallImage.drawSmallImage(var1, 290, this.x1, var2, 0, 33);
         }

         if (this.r) {
            int var33;
            if ((var33 = GameCanvas.w % 6) == 0 || var33 == 1) {
               SmallImage.drawSmallImage(var1, 998, this.x1, var2 - this.l - 5, 0, 3);
            } else if (var33 == 2 || var33 == 3) {
               SmallImage.drawSmallImage(var1, 999, this.x1, var2 - this.l - 5, 0, 3);
            } else if (var33 == 4 || var33 == 5) {
               SmallImage.drawSmallImage(var1, 1000, this.x1, var2 - this.l - 5, 0, 3);
            }
         }

         if (this.p) {
            int var34;
            if ((var34 = GameCanvas.w % 16) == 0) {
               SmallImage.drawSmallImage(var1, 1013, this.x1 - this.k / 2, var2 - this.l + this.l / 4, 0, 3);
               return;
            }

            if (var34 == 1) {
               SmallImage.drawSmallImage(var1, 1014, this.x1 - this.k / 2, var2 - this.l + this.l / 4, 0, 3);
               return;
            }

            if (var34 == 2) {
               SmallImage.drawSmallImage(var1, 1015, this.x1 - this.k / 2, var2 - this.l + this.l / 4, 0, 3);
               return;
            }

            if (var34 == 3) {
               SmallImage.drawSmallImage(var1, 1016, this.x1 - this.k / 2, var2 - this.l + this.l / 4, 0, 3);
               return;
            }

            if (var34 == 4) {
               SmallImage.drawSmallImage(var1, 1013, this.x1 + this.k / 2, var2 - this.l, 0, 3);
               return;
            }

            if (var34 == 5) {
               SmallImage.drawSmallImage(var1, 1014, this.x1 + this.k / 2, var2 - this.l, 0, 3);
               return;
            }

            if (var34 == 6) {
               SmallImage.drawSmallImage(var1, 1015, this.x1 + this.k / 2, var2 - this.l, 0, 3);
               return;
            }

            if (var34 == 7) {
               SmallImage.drawSmallImage(var1, 1016, this.x1 + this.k / 2, var2 - this.l, 0, 3);
               return;
            }

            if (var34 == 8) {
               SmallImage.drawSmallImage(var1, 1013, this.x1 - this.k / 2, var2, 0, 3);
               return;
            }

            if (var34 == 9) {
               SmallImage.drawSmallImage(var1, 1014, this.x1 - this.k / 2, var2, 0, 3);
               return;
            }

            if (var34 == 10) {
               SmallImage.drawSmallImage(var1, 1015, this.x1 - this.k / 2, var2, 0, 3);
               return;
            }

            if (var34 == 11) {
               SmallImage.drawSmallImage(var1, 1016, this.x1 - this.k / 2, var2, 0, 3);
               return;
            }

            if (var34 == 12) {
               SmallImage.drawSmallImage(var1, 1013, this.x1 + this.k / 2, var2 - this.l / 4, 0, 3);
               return;
            }

            if (var34 == 13) {
               SmallImage.drawSmallImage(var1, 1014, this.x1 + this.k / 2, var2 - this.l / 4, 0, 3);
               return;
            }

            if (var34 == 14) {
               SmallImage.drawSmallImage(var1, 1015, this.x1 + this.k / 2, var2 - this.l / 4, 0, 3);
               return;
            }

            if (var34 == 15) {
               SmallImage.drawSmallImage(var1, 1016, this.x1 + this.k / 2, var2 - this.l / 4, 0, 3);
            }
         }
      }
   }

   public final int getHPColor() {
      if (this.sys <= 1) {
         return 16711680;
      } else if (this.sys == 2) {
         return 33023;
      } else {
         return this.sys == 3 ? 7443811 : 16711680;
      }
   }

   public final void startDie() {
      this.hp = 0;
      this.timeStartDie = System.currentTimeMillis();
      if (this.ac != null) {
         this.ad = true;
      } else {
         this.ad = true;
         this.hp = 0;
         this.status = 1;
         this.ag = -5;
         this.ah = -this.dir << 2;
         this.ai = 0;
      }
   }

   public final void attackOtherMob(Mob var1) {
      this.ax = var1;
   }

   public final void attackOtherChar(Char var1) {
      this.ay = var1;
   }

   private void setatk_mob() {
      if (this.ax != null) {
         if (this.isBoss) {
            this.status = 3;
         } else {
            int var1 = this.ax.x1 - this.x1;
            int var2 = this.ax.y1 - this.y1;
            this.x1 += var1 / 4;
            this.y1 += var2 / 4;
            this.dir = this.x1 >= this.ax.x1 ? 0 : 1;
            if (this.ax.status == 1 || this.ax.status == 0 || Res.abs(var1) < 20 && Res.abs(var2) < 20) {
               if (this.bb == 0) {
                  ServerEffect.addServerEffect(this.az == -1 ? 59 : this.az, this.ax.x1, this.ax.y1, this.dir == 0 ? -1 : 1);
               } else if (this.bb == 1 && this.az > -1) {
                  EffectAuto.addEffectAuto(this.az, this.ax.x1, this.ax.y1, (byte)1, (short)-1, this.dir == 0 ? -1 : 1);
               }

               this.ax = null;
            }
         }
      }

      if (this.ay != null) {
         if (this.isBoss) {
            this.status = 3;
            return;
         }

         int var3 = this.ay.cx1 - this.x1;
         int var4 = this.ay.cy1 - this.y1;
         this.x1 += var3 / 4;
         this.y1 += var4 / 4;
         this.dir = this.x1 >= this.ay.cx1 ? 0 : 1;
         if (this.ay.statusMe == 5 || this.ay.statusMe == 14 || Res.abs(var3) < 20 && Res.abs(var4) < 20) {
            if (this.bb == 0) {
               ServerEffect.addServerEffect(this.az == -1 ? 59 : this.az, this.ay.cx1, this.ay.cy1, this.dir == 0 ? -1 : 1);
            } else if (this.bb == 1 && this.az > -1) {
               EffectAuto.addEffectAuto(this.az, this.ay.cx1, this.ay.cy1, (byte)1, (short)-1, this.dir == 0 ? -1 : 1);
            }

            this.ay = null;
         }
      }
   }

   public final void setTypeAtk(short var1, byte var2, byte var3) {
      this.az = var1;
      this.ba = var2;
      this.bb = var3;
   }

   public final void attackOtherInRange() {
      if (this.s == 116) {
         ServerEffect.addServerEffect(84, Char.getMyChar(), 1);
      } else if (this.s == 115) {
         ServerEffect.addServerEffect(81, Char.getMyChar(), 1);
      } else if (this.s == 138) {
         ServerEffect.addServerEffect(90, Char.getMyChar(), 1);
      } else if (this.s == 139) {
         ServerEffect.addServerEffect(91, Char.getMyChar(), 1);
      } else if (this.s == 140 || this.s == 161) {
         ServerEffect.addServerEffect(110, Char.getMyChar(), 2);
      } else if (this.s == 141 || this.s == 162) {
         ServerEffect.addServerEffect(121, Char.getMyChar(), 1);
      } else if (this.s == 144 || this.s == 163) {
         ServerEffect.addServerEffect(121, Char.getMyChar(), 1);
      } else if (this.s == 160) {
         ServerEffect.addServerEffect(124, Char.getMyChar(), 1);
      } else if (this.s == 164 || this.s == 165) {
         ServerEffect.addServerEffect(126, this.al, 1);
      } else if (this.s == 166) {
         ServerEffect.addServerEffect(103, this.al, 1);
      } else if (this.s == 166) {
         ServerEffect.addServerEffect(105, this.al, 1);
      }
   }

   private int setFrameMove(int var1) {
      var1 %= bd[this.s - 168].length;
      return this.s != 198 && this.s != 199 && this.s != 200 && this.s != 201 && this.s != 203 && this.s != 204 ? bd[this.s - 168][var1] : 0;
   }

   private int setFrameAppear(int var1) {
      try {
         var1 %= be[this.s - 168].length;
         return be[this.s - 168][var1];
      } catch (Exception var3) {
         return 0;
      }
   }

   private int setFrameAtt(int var1) {
      var1 %= 5;
      if (this.s == 178) {
         switch (var1) {
            case 0:
               return 5;
            case 1:
               return 6;
            case 2:
               return 7;
            case 3:
               return 8;
         }
      } else if (this.s == 168) {
         switch (var1) {
            case 0:
               return 1;
            case 1:
               return 2;
            case 2:
               return 3;
            case 3:
               return 4;
            case 4:
               return 5;
         }
      } else if (this.s == 179) {
         switch (var1) {
            case 0:
               return 0;
            case 1:
               return 2;
            case 2:
               return 3;
            case 3:
               return 4;
            case 4:
               return 5;
         }
      } else if (this.s == 175) {
         switch (var1) {
            case 0:
               return 0;
            case 1:
               return 2;
            case 2:
               return 3;
            case 3:
               return 4;
            case 4:
               return 5;
         }
      } else if (this.s == 176) {
         switch (var1) {
            case 0:
               return 2;
            case 1:
               return 3;
            case 2:
               return 4;
            case 3:
               return 5;
            case 4:
               return 6;
         }
      } else if (this.s == 177) {
         switch (var1) {
            case 0:
               return 1;
            case 1:
               return 2;
            case 2:
               return 3;
            case 3:
               return 4;
            case 4:
               return 5;
         }
      } else if (this.s == 174) {
         switch (var1) {
            case 0:
               return 5;
            case 1:
               return 6;
            case 2:
               return 7;
            case 3:
               return 8;
            case 4:
               return 9;
         }
      }

      return 0;
   }

   private int setFrameDisappear(int var1) {
      try {
         var1 %= bf[this.s - 168].length;
         return bf[this.s - 168][var1];
      } catch (Exception var3) {
         return 0;
      }
   }

   private void updateAttk_Thunuoi() {
      if (this.ag == 0) {
         int var1 = 0;
         int var2 = 0;
         if (this.ax != null) {
            var1 = this.ax.x1;
            var2 = this.ax.y1;
         }

         if (this.ay != null) {
            var1 = this.ay.cx1;
            var2 = this.ay.cy1;
         }

         this.typeAtt = this.ba;
         this.dir = this.x1 >= var1 ? 0 : 1;
         if (this.isBoss) {
            this.frameIndex++;
            if (this.frameIndex >= b[this.s].l[this.typeAtt].length) {
               this.frameIndex = 0;
               this.status = 2;
               this.ax = null;
               this.ay = null;
               this.ag = 0;
               this.ah = 0;
            }

            if (this.frameIndex == b[this.s].l[this.typeAtt].length - 2) {
               if (this.bb == 0) {
                  ServerEffect.addServerEffect(this.az == -1 ? 59 : this.az, var1, var2, 1, (byte)(this.dir == 0 ? -1 : 1));
               } else if (this.bb == 1 && this.az > -1) {
                  EffectAuto.addEffectAuto(this.az, var1, var2, (byte)1, (short)-1, this.dir == 0 ? -1 : 1);
               }
            }

            this.frame = b[this.s].l[this.ba][this.frameIndex];
         }

         if (b[this.s].c != 0 && !this.o && this.q && this.r) {
            this.x1 = this.x1 + (var1 - this.x1) / 3;
         }

         if (this.x1 > this.i + b[this.s].a) {
            this.ag = 1;
         }

         if (this.x1 < this.i - b[this.s].a) {
            this.ag = 1;
            return;
         }
      } else if (this.ag == 1) {
         if (b[this.s].c != 0 && !this.o && !this.q && !this.r) {
            this.x1 = this.x1 + (this.i - this.x1) / 4;
            this.y1 = this.y1 + (this.j - this.y1) / 4;
         }

         if (Res.abs(this.i - this.x1) < 5 && Res.abs(this.j - this.y1) < 5) {
            this.status = 2;
            this.frameIndex = 0;
            this.ag = 0;
            this.ah = 0;
         }
      }
   }

   public static Mob get_Mob(int var0) {
      for (int var1 = GameScr.vMob.size() - 1; var1 >= 0; var1--) {
         Mob var2;
         if ((var2 = (Mob)GameScr.vMob.elementAt(var1)) != null && var2.m == var0) {
            return var2;
         }
      }

      return null;
   }

   public final void paintBoTomMobNew(mGraphics var1, int var2, int var3) {
      try {
         if (GameCanvas.w % 2 == 0 && this.status != 3) {
            this.bg++;
            if (this.bg > this.getTemplate().k.length - 1) {
               this.bg = 0;
            }

            this.frame = this.getTemplate().k[this.bg];
         }

         Frame var4 = this.getTemplate().j[this.frame];

         for (int var5 = 0; var5 < var4.a.length; var5++) {
            if (var4.e[var5] != 0) {
               MobTemplate var6 = this.getTemplate();
               int var7 = var4.c[var5];
               ImageInfo var8;
               var7 = (var8 = var6.i[var7]).a;
               int var9 = var8.b;
               int var10 = var8.c;
               int var11 = var8.d;
               int var12 = var4.a[var5];
               short var13 = var4.b[var5];
               if (var7 > this.getTemplate().h[0].getWidth()) {
                  var7 = 0;
               }

               if (var9 > this.getTemplate().h[0].getHeight()) {
                  var9 = 0;
               }

               if (var7 + var10 > this.getTemplate().h[0].getWidth()) {
                  var10 = this.getTemplate().h[0].getWidth() - var7;
               }

               if (var9 + var11 > this.getTemplate().h[0].getHeight()) {
                  var11 = this.getTemplate().h[0].getHeight() - var9;
               }

               var12 = -(var12 + var10);
               var1.drawRegion(this.getTemplate().h[0], var7, var9, var10, var11, 2, var2 + var12, var3 + var13, 0);
            }
         }
      } catch (Exception var14) {
         var14.printStackTrace();
         System.err.println("Err paintTopMobNew:" + this.s);
      }
   }

   public final void paintTopMobNew(mGraphics var1, int var2, int var3) {
      try {
         Frame var4 = this.getTemplate().j[this.frame];

         for (int var5 = 0; var5 < var4.a.length; var5++) {
            if (var4.e[var5] == 0) {
               MobTemplate var6 = this.getTemplate();
               int var7 = var4.c[var5];
               ImageInfo var8;
               var7 = (var8 = var6.i[var7]).a;
               int var9 = var8.b;
               int var10 = var8.c;
               int var11 = var8.d;
               int var12 = var4.a[var5];
               short var13 = var4.b[var5];
               if (var7 > this.getTemplate().h[0].getWidth()) {
                  var7 = 0;
               }

               if (var9 > this.getTemplate().h[0].getHeight()) {
                  var9 = 0;
               }

               if (var7 + var10 > this.getTemplate().h[0].getWidth()) {
                  var10 = this.getTemplate().h[0].getWidth() - var7;
               }

               if (var9 + var11 > this.getTemplate().h[0].getHeight()) {
                  var11 = this.getTemplate().h[0].getHeight() - var9;
               }

               var12 = -(var12 + var10);
               var1.drawRegion(this.getTemplate().h[0], var7, var9, var10, var11, 2, var2 + var12, var3 + var13, 0);
            }
         }
      } catch (Exception var14) {
         var14.printStackTrace();
         System.err.println("Err DataSkillEff  paintBottomEff:" + this.s);
      }
   }

   private void paintBottomMobNew(mGraphics var1) {
      try {
         Frame var2 = this.getTemplate().j[this.frame];

         for (int var3 = 0; var3 < var2.a.length; var3++) {
            if (var2.e[var3] == 0) {
               MobTemplate var4 = this.getTemplate();
               int var5 = var2.c[var3];
               ImageInfo var6;
               var5 = (var6 = var4.i[var5]).a;
               int var7 = var6.b;
               int var8 = var6.c;
               int var9 = var6.d;
               int var10 = var2.a[var3];
               short var11 = var2.b[var3];
               if (var5 > this.getTemplate().h[0].getWidth()) {
                  var5 = 0;
               }

               if (var7 > this.getTemplate().h[0].getHeight()) {
                  var7 = 0;
               }

               if (var5 + var8 > this.getTemplate().h[0].getWidth()) {
                  var8 = this.getTemplate().h[0].getWidth() - var5;
               }

               if (var7 + var9 > this.getTemplate().h[0].getHeight()) {
                  var9 = this.getTemplate().h[0].getHeight() - var7;
               }

               int var12 = var2.d[var3] == 1 ? 2 : 0;
               if (this.dir == 1) {
                  if (var12 == 2) {
                     var12 = 0;
                     var10 += var8;
                  } else {
                     var12 = 2;
                     var10 = -(var10 + var8);
                  }
               }

               var1.drawRegion(this.getTemplate().h[0], var5, var7, var8, var9, var12, this.x1 + var10, this.y1 + var11, 0);
            }
         }
      } catch (Exception var13) {
         var13.printStackTrace();
         System.err.println("Err DataSkillEff  paintBottomEff:" + this.s);
      }
   }

   public static Mob b123(int var0) {
      for (int var1 = GameScr.vMob.size() - 1; var1 >= 0; var1--) {
         Mob var2;
         if ((var2 = (Mob)GameScr.vMob.elementAt(var1)) != null && var2.level == var0 && !var2.isBoss) {
            return var2;
         }
      }

      return null;
   }
}
