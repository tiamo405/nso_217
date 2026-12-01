package nso.app;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.auto.Code;
import nso.auto.TraceTask1011;
import nso.chat.ChatPopup;
import nso.chat.ChatTextField;
import nso.graphics.Paint;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.license.LicenseGuard;
import nso.model.Char;
import nso.model.Item;
import nso.model.Position;
import nso.net.Client;
import nso.net.Relogin;
import nso.net.Session_ME;
import nso.persistence.RMS;
import nso.protocol.Readmsg;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.screen.LanguageScr;
import nso.screen.LoginScr;
import nso.screen.NewScr;
import nso.screen.RegisterScr;
import nso.screen.SelectServerScr;
import nso.ui.ChildCanvas;
import nso.ui.Command1;
import nso.ui.Dialog;
import nso.ui.IActionListener;
import nso.ui.InfoDlg;
import nso.ui.InfoMe;
import nso.ui.Input2Dlg;
import nso.ui.InputDlg;
import nso.ui.Menu;
import nso.ui.MotherCanvas;
import nso.ui.MsgDlg;
import nso.ui.Scroll;
import nso.ui.mScreen;
import nso.util.Log;
import nso.util.MyVector;
import nso.util.NinjaUtil;
import nso.util.Res;
import nso.world.StaticObj;
import nso.world.TileMap;

public final class GameCanvas extends ChildCanvas implements IActionListener, Runnable {
   public static boolean a = false;
   public static boolean c = true;
   public static boolean d = true;
   public static boolean e = false;
   public static boolean f;
   public static boolean g = false;
   public static boolean h;
   public static boolean i;
   public static boolean j;
   public static GameCanvas instance;
   public static Readmsg l;
   public static volatile boolean m;
   public static volatile long runtimePermit;
   public static boolean[] n = new boolean[14];
   private static boolean[] ba = new boolean[14];
   public static boolean[] o = new boolean[14];
   public static boolean p;
   public static boolean q;
   public static boolean r;
   public static int s;
   public static int t;
   public static int u;
   public static int v;
   private static Position[] bb = new Position[4];
   public static int w;
   public static int x;
   public static boolean y;
   public static boolean z;
   private static long bc;
   private static long bd;
   private static boolean be;
   public static int aa;
   public static int ab;
   public static int ac;
   public static int ad;
   public static mScreen currentScreen;
   public static Menu af = new Menu();
   public static SelectServerScr ag;
   public static LoginScr ah;
   public static LanguageScr ai;
   public static Dialog aj;
   public static MsgDlg ak;
   public static InputDlg al;
   public static Input2Dlg am;
   public static Paint an;
   private static Image[] bf;
   private static int bg;
   private static int bh = 0;
   public static int ap;
   private static int[] bi;
   private mGraphics bj = new mGraphics();
   private static boolean bk;
   private static int bl;
   private static int bm;
   private static int bn;
   private static int bo;
   private static int bp;
   private static int bq;
   private static int br;
   private static Image bs;
   private static Image bt;
   public static Image[] aq = new Image[2];
   public static int ar;
   public static int as;
   private static int[] bu;
   private static int[] bv;
   private static int bw;
   private static int bx;
   public static int at = -1;
   private static long by = 0L;
   public static int au;
   private static int[] bz;
   private int[] ca;
   private int[] cb;
   private int[] cc;
   private static int[] cd;
   private static int[] ce;
   private static int[] cf;
   private static Image[] cg;
   private static Image ch;
   private static Image[][] ci;
   private boolean cj;
   public static boolean av = false;
   public static boolean isKiemduyet_info = false;
   public static RegisterScr regScr;
   private static int xKd = aa;
   public static Image imgPlus12;
   public static Image ay;
   public static Image[] az;
   public static int giaylogin;
   public static volatile int delaychuyenkhu;
   public static String loginStatusText;
   public static String loginStatusPre;
   public static String loginStatusPost;
   public static long timesau;
   public static long timetrc;

   public GameCanvas() {
      boolean var1 = true;
      MotherCanvas.a.setFullScreenMode(true);
      MotherCanvas.a.setChildCanvas(this);
      aa = MotherCanvas.a.getWidth_new();
      ab = MotherCanvas.a.getHeight_new();
      ac = aa / 2;
      ad = ab / 2;
      be = System.getProperty("microedition.platform").indexOf("RIM") == 0;
      if (MotherCanvas.a.hasPointerEvents()) {
         g = true;
         if (aa >= 240) {
            h = true;
         }

         if (aa < 320) {
            i = true;
         }

         if (aa >= 320) {
            j = true;
         }
      }

      ak = new MsgDlg();
      if (ab <= 160) {
         Paint.f = 15;
         mScreen.f = 17;
      }

      l = new Readmsg();
      instance = this;
      System.gc();
      an = new Paint();
      if (!a) {
         if (ci == null) {
            ci = new Image[2][5];

            for (int var2 = 0; var2 < 2; var2++) {
               for (int var3 = 0; var3 < 5; var3++) {
                  ci[var2][var3] = loadImage("/e/d" + var2 + var3 + ".png");
               }
            }
         }

         this.ca = new int[2];
         this.cb = new int[2];
         this.cc = new int[2];
         this.cc[0] = this.cc[1] = -1;
      }

      loadWaterSplash();
      TextGame.setLanguage(0);
      TileMap.loadAllTileImages();
      ch = loadImage("/u/f.png");
      if (g) {
         for (int var4 = 0; var4 < 2; var4++) {
            aq[var4] = loadImage("/hd/bd" + var4 + ".png");
         }

         ar = mGraphics.getImageWidth(aq[0]);
         as = mGraphics.getImageHeight(aq[0]);
         mGraphics.getImageWidth(aq[1]);
         mGraphics.getImageHeight(aq[1]);
      } else if (RMS.loadRMSInt("lowGraphic") == 1) {
         a = true;
      }

      SmallImage.loadBigImage();
      if (MotherCanvas.a.hasPointerEvents()) {
         new MyVector();
      }

      mScreen.checkTimeUseData();
      ai = new LanguageScr();
   }

   public static GameCanvas gI() {
      if (instance == null) {
         instance = new GameCanvas();
      }

      return instance;
   }

   public static void keyPress(int var0) {
      String var1 = "socket://" + GameMidlet.d + ":" + GameMidlet.c;
      if (be) {
         if (!d) {
            var1 = var1 + ";interface=wifi";
         } else {
            var1 = var1 + ";deviceside=true";
         }
      }

      Session_ME.gI().connect(var1);
   }

   public static void checkTimeUseImg() {
      aa = MotherCanvas.a.getWidth_new();
      ab = MotherCanvas.a.getHeight_new();
      ac = aa / 2;
      ad = ab / 2;
      ah = new LoginScr();
      ag = new SelectServerScr();
      regScr = new RegisterScr();
      al = new InputDlg();
      am = new Input2Dlg();
   }

   public final void checkTimeUseData() {
      new Thread(this).start();
   }

   @Override
   public final void run() {
      LicenseGuard var1 = LicenseGuard.instance;
      if (var1 != null && var1.isValidForConnect()) {
         if (LicenseGuard.outcomeLatch != 0) {
            long var2 = runtimePermit;
            if (var2 != 0L && (var2 == LicenseGuard.grantRuntime || var2 == LicenseGuard.grantRuntimePrev)) {
               try {
                  Thread.sleep(10L);
               } catch (InterruptedException var15) {
               }

               m = true;

               while (m) {
                  if (!var1.isValid()) {
                     var1.terminate();
                     return;
                  }

                  var2 = runtimePermit;
                  if (var2 == 0L || var2 != LicenseGuard.grantRuntime && var2 != LicenseGuard.grantRuntimePrev) {
                     return;
                  }

                  if (LicenseGuard.outcomeLatch == 0) {
                     return;
                  }

                  try {
                     if (giaylogin > 0 && (timesau = System.currentTimeMillis()) - timetrc >= 1000L) {
                        if (--giaylogin == 0) {
                           Log.login("[TICK] giaylogin=0 → Relogin.start()");
                           TraceTask1011.reloginCooldownRestart(0);
                           Relogin.start();
                        }

                        timetrc = timesau;
                     }

                     long var4;
                     if ((var4 = System.currentTimeMillis()) - bc >= 780L && !y) {
                        bc = var4;
                        y = true;
                     } else {
                        y = false;
                     }

                     if (var4 - bd >= 7800L && !z) {
                        bd = var4;
                        z = true;
                     } else {
                        z = false;
                     }

                     if (x > 0) {
                        x--;
                     }

                     mScreen.count++;
                     if (mScreen.count >= 60) {
                        mScreen.count = 0;
                     }

                     if (++w > 10000) {
                        if (System.currentTimeMillis() - by > 20000L && currentScreen == ah) {
                           GameMidlet.g.notifyDestroyed();
                        }

                        w = 0;
                     }

                     if (Client.isServerListReady()) {
                        Client.loadChatFromMultipleLinks();
                        aj = null;
                        String var6 = Client.applyServerListResult();
                        if (var6 != null) {
                           startWaitDlg(var6);
                        } else {
                           ak.setInfo(TextGame.UPDATE_LINKSV_OK, (Command1)null, new Command1(TextGame.bx, instance, 8882, null), (Command1)null);
                           aj = ak;
                        }
                     }

                     if (currentScreen != null) {
                        if (aj != null) {
                           aj.update();
                        } else if (af.a) {
                           af.checkTimeUseImg();
                           af.update();
                        }

                        if (!f) {
                           currentScreen.loadSplashScr();
                        }

                        currentScreen.updateKey();
                     }

                     long var18 = System.currentTimeMillis();
                     if (Timer.c && var18 > Timer.b) {
                        Timer.c = false;

                        try {
                           if (Timer.a > 0) {
                              GameScr.gI().perform(Timer.a, null);
                           }
                        } catch (Exception var14) {
                           var14.printStackTrace();
                        }
                     }

                     if (InfoDlg.b > 0 && --InfoDlg.b == 0) {
                        InfoDlg.hide();
                     }

                     if (this.cj) {
                        this.kobiet();
                     }

                     MotherCanvas.a.repaint();
                     MotherCanvas.a.serviceRepaints();
                     long var8 = System.currentTimeMillis() - var4;

                     try {
                        long var10 = Code.speedGame;
                        if (var8 < var10) {
                           Thread.sleep(var10 - var8);
                        } else {
                           Thread.sleep(1L);
                        }
                     } catch (InterruptedException var13) {
                     }
                  } catch (Exception var16) {
                     try {
                        Thread.sleep(1000L);
                     } catch (InterruptedException var12) {
                        var12.printStackTrace();
                     }

                     var16.printStackTrace();
                  }
               }
            }
         }
      }
   }

   public void kobiet() {
      this.cj = false;
      ag.update();

      try {
         Char.resetStaticFlags();
         GameScr.clearGameScr();
         GameScr.resetAllvector();
         readPart();
         InfoDlg.hide();
         GameScr.loadCamera(true);
         GameScr.p = 100;
         loadBG(TileMap.versionMap);
         GameScr.vParty.removeAllElements();
         GameScr.vClan.removeAllElements();
         GameScr.vFriend.removeAllElements();
         GameScr.vEnemies.removeAllElements();
         Char.be = null;
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   public static void getTemplate() {
      if (e && --ap < 0) {
         e = false;
      }
   }

   public static void updateBG() {
      if (!a && bs != null) {
         for (int var0 = 0; var0 < bu.length; var0++) {
            if (w % (var0 + 2 << 3) == 0) {
               bu[var0]++;
               if (bu[var0] > GameScr.i + (mGraphics.getImageWidth(bs) >> 1)) {
                  bu[var0] = -(mGraphics.getImageWidth(bs) >> 1);
               }
            }
         }
      }
   }

   public static void paint(mGraphics var0) {
      if (Code.hideBackground) {
         var0.setColor(0);
         var0.fillRect(0, 0, GameScr.i, GameScr.j);
      } else {
         if (Code.currentBG == 1 || Code.currentBG == 2) {
            var0.setColor(0);
            var0.fillRect(0, 0, GameScr.i, GameScr.j);
         } else if (e) {
            if (w % 10 > 7) {
               var0.setColor(16777215);
            } else {
               var0.setColor(0);
            }

            var0.fillRect(0, 0, GameScr.i, GameScr.j);
         } else if (bk && !a && bf != null) {
            var0.setColor(bg);
            var0.fillRect(0, 0, GameScr.i, bl);
            if (at >= 0 && at <= 1) {
               if (bf[0] != null) {
                  for (int var12 = -((GameScr.p >> 1) % 24); var12 < GameScr.i; var12 += 24) {
                     var0.drawImage(bf[0], var12, bm, 0);
                  }
               }

               if (bf[1] != null) {
                  for (int var13 = -((GameScr.p >> 2) % 24); var13 < GameScr.i; var13 += 24) {
                     var0.drawImage(bf[1], var13, bn, 0);
                  }
               }

               if (bf[3] != null) {
                  for (int var14 = -((GameScr.p >> 4) % 64); var14 < GameScr.i; var14 += 64) {
                     var0.drawImage(bf[3], var14, bp, 0);
                  }
               }

               if (bt != null) {
                  var0.drawImage(bt, bw, bx, 3);
               }

               if (bs != null) {
                  for (int var15 = 0; var15 < 2; var15++) {
                     var0.drawImage(bs, bu[var15], bv[var15], 3);
                  }
               }

               if (bf[2] != null) {
                  for (int var16 = -((GameScr.p >> 3) % 192); var16 < GameScr.i; var16 += 192) {
                     var0.drawImage(bf[2], var16, bo, 0);
                  }

                  return;
               }
            } else if (at >= 2 && at <= 6) {
               if (bt != null) {
                  var0.drawImage(bt, bw, bx, 3);
               }

               if (bs != null) {
                  for (int var7 = 0; var7 < bu.length; var7++) {
                     var0.drawImage(bs, bu[var7], bv[var7], 3);
                  }
               }

               if (at != 2) {
                  if (bf[3] != null) {
                     for (int var8 = -((GameScr.p >> bz[3]) % bi[3]); var8 < GameScr.i; var8 += bi[3]) {
                        var0.drawImage(bf[3], var8, bp, 0);
                     }
                  }

                  if (bf[2] != null) {
                     for (int var9 = -((GameScr.p >> bz[2]) % bi[2]); var9 < GameScr.i; var9 += bi[2]) {
                        var0.drawImage(bf[2], var9, bo, 0);
                     }
                  }

                  if (bf[1] != null) {
                     for (int var10 = -((GameScr.p >> bz[1]) % bi[1]); var10 < GameScr.i; var10 += bi[1]) {
                        var0.drawImage(bf[1], var10, br, 0);
                     }
                  }

                  if (bf[0] != null) {
                     for (int var11 = -((GameScr.p >> bz[0]) % bi[0]); var11 < GameScr.i; var11 += bi[0]) {
                        var0.drawImage(bf[0], var11, bq, 0);
                     }

                     return;
                  }
               }
            } else if (at >= 7 && at <= 16) {
               var0.setColor(bg);
               var0.fillRect(0, 0, GameScr.i, GameScr.j);
               if (at != 8 && bf[3] != null) {
                  for (int var1 = -((GameScr.p >> bz[3]) % bi[3]); var1 < GameScr.i; var1 += bi[3]) {
                     if (at != 11 && at != 12) {
                        var0.drawImage(bf[3], var1, bp, 0);
                     } else {
                        var0.drawImage(bf[3], var1, GameScr.j - mGraphics.getImageHeight(bf[3]), 0);
                     }
                  }
               }

               if (at != 8 && at != 11 && at != 12 && bf[2] != null) {
                  if (TileMap.mapID == 45) {
                     var0.drawImage(bf[2], GameScr.i, bo, 0);
                  } else {
                     for (int var2 = -((GameScr.p >> bz[2]) % bi[2]); var2 < GameScr.i; var2 += bi[2]) {
                        if (at == 14) {
                           var0.drawImage(bf[2], var2, bo + 12, 0);
                        } else {
                           var0.drawImage(bf[2], var2, bo, 0);
                        }
                     }
                  }
               }

               if (at != 11 && at != 12 && bf[1] != null && TileMap.mapID != 52) {
                  for (int var3 = -((GameScr.p >> bz[1]) % bi[1]); var3 < GameScr.i; var3 += bi[1]) {
                     var0.drawImage(bf[1], var3, br, 0);
                  }
               }

               if (TileMap.mapID == 45 || TileMap.mapID == 55) {
                  var0.setColor(1114112);
                  var0.fillRect(0, bq + 20, GameScr.i, GameScr.j);
               }

               if (bf[0] != null) {
                  for (int var4 = -((GameScr.p >> bz[0]) % bi[0]); var4 < GameScr.i; var4 += bi[0]) {
                     var0.drawImage(bf[0], var4, bq, 0);
                  }
               }

               if (bs != null) {
                  if (at != 13 && at != 15) {
                     for (int var6 = 0; var6 < 2; var6++) {
                        var0.drawImage(bs, bu[var6], bv[var6], 3);
                     }

                     return;
                  }

                  for (int var5 = 0; var5 < 2; var5++) {
                     var0.drawImage(bs, bu[var5], bv[var5] - 130, 3);
                  }

                  return;
               }
            }
         } else {
            var0.setColor(bg);
            var0.fillRect(0, 0, GameScr.i, GameScr.j);
         }
      }
   }

   public static void resetBg() {
      bf = null;
      bs = null;
      bt = null;
   }

   public static void loadBG(int var0) {
      byte var1;
      byte var2;
      byte var3;
      label219: {
         var1 = 0;
         var2 = 0;
         var3 = 0;
         at = var0;
         switch (var0) {
            case 0:
            case 1:
            default:
               break label219;
            case 2:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 3:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 4:
               var1 = 9;
               var2 = 6;
               break;
            case 5:
               bz = new int[]{1, 1, 1, 1};
               break label219;
            case 6:
               var1 = 12;
               break;
            case 7:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 8:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 9:
               var1 = 16;
               var2 = 10;
               var3 = 6;
               break;
            case 10:
               bz = new int[]{1, 1, 1, 1};
               break label219;
            case 11:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 12:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 13:
               var1 = 60;
               break;
            case 14:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 15:
               bz = new int[]{1, 2, 3, 4};
               break label219;
            case 16:
         }

         bz = new int[]{1, 2, 3, 4};
      }

      if (Code.hideBackground) {
         bg = 0;
         bf = null;
         bi = new int[4];
         bs = null;
         bt = null;
         bk = false;
         bl = GameScr.j;
         bm = GameScr.j;
         bn = GameScr.j;
         bo = GameScr.j;
         bp = GameScr.j;
         bq = GameScr.j;
         br = GameScr.j;
         bw = 3 * GameScr.i / 4;
         bx = bl / 3;
         bu = new int[]{GameScr.i / 3, 2 * GameScr.i / 3};
         bv = new int[]{bl / 2 - 8, bl / 2 + 8};
      } else {
         bg = StaticObj.j[at];

         try {
            if (!a) {
               bf = new Image[4];
               bi = new int[4];

               for (int var4 = 0; var4 < 4; var4++) {
                  try {
                     if (StaticObj.i[at][var4] != -1) {
                        bf[var4] = loadImage("/bg/bg" + var4 + StaticObj.i[at][var4] + ".png");
                     }
                  } catch (Exception var6) {
                     var6.printStackTrace();
                  }

                  if (bf[var4] != null) {
                     bi[var4] = mGraphics.getImageWidth(bf[var4]);
                  }
               }

               if (at == 10) {
                  bf[1] = loadImage("/bg/bg09.png");
                  bf[2] = loadImage("/bg/bg09.png");
                  bi[1] = mGraphics.getImageWidth(bf[1]);
                  bi[2] = mGraphics.getImageWidth(bf[2]);
               }

               if (at == 12) {
                  bf[3] = loadImage("/bg/bg39.png");
                  bi[3] = mGraphics.getImageWidth(bf[3]);
               }

               if (at == 14) {
                  if (g) {
                     br = (bq = ab - mGraphics.getImageHeight(bf[0])) - mGraphics.getImageHeight(bf[1]);
                  } else {
                     br = (bq = ab - mGraphics.getImageHeight(bf[0]) - 45) - mGraphics.getImageHeight(bf[1]);
                  }
               }

               if (at == 15 && g) {
                  br = (bq = ab - mGraphics.getImageHeight(bf[0])) - mGraphics.getImageHeight(bf[1]) + 100;
               }

               if (at == 16) {
                  if (g) {
                     br = (bq = ab - mGraphics.getImageHeight(bf[0])) - mGraphics.getImageHeight(bf[1]) + 100;
                  } else {
                     br = (bq = ab - mGraphics.getImageHeight(bf[0]) - 40) - mGraphics.getImageHeight(bf[1]) + 100;
                  }
               }
            }

            if (at >= 0 && at <= 1) {
               bs = loadImage("/bg/cl0.png");
               bt = loadImage("/bg/sun0.png");
            } else {
               bs = null;
               bt = null;
            }

            if (at == 2) {
               bs = loadImage("/bg/cl1.png");
               bt = loadImage("/bg/sun1.png");
            }

            if (at == 7 || at == 11 || at == 12) {
               if (TileMap.mapID == 20) {
                  bs = null;
               } else {
                  bs = loadImage("/bg/cl0.png");
               }
            }

            if (var0 == 13 || var0 == 15) {
               bs = loadImage("/bg/cl2.png");
            }
         } catch (Exception var7) {
            var7.printStackTrace();
         }

         bk = false;
         if (!a) {
            bk = true;
            if (bf[0] != null && bf[1] != null && bf[2] != null) {
               bl = GameScr.j - (mGraphics.getImageHeight(bf[0]) + mGraphics.getImageHeight(bf[1]) + mGraphics.getImageHeight(bf[2])) + 11;
            }

            if (bf[0] != null) {
               bm = GameScr.j - mGraphics.getImageHeight(bf[0]);
            }

            if (bf[1] != null) {
               bn = bm - mGraphics.getImageHeight(bf[1]);
            }

            if (bf[2] != null) {
               bo = bn - mGraphics.getImageHeight(bf[2]);
            }

            if (bf[3] != null) {
               bp = bn - mGraphics.getImageHeight(bf[3]) - 10;
            }

            if (at >= 2 && at <= 13) {
               int var8;
               bq = var8 = GameScr.j - mGraphics.getImageHeight(bf[0]);
               if (bf[1] != null) {
                  var8 = var8 - mGraphics.getImageHeight(bf[1]) + var1;
               }

               br = var8;
               if (bf[3] != null) {
                  var8 = var8 - mGraphics.getImageHeight(bf[3]) + var3;
               }

               bp = var8;
               bl = var8;
               if (bf[2] != null) {
                  bo = br - mGraphics.getImageHeight(bf[2]) + var2;
               }

               if (at == 2) {
                  bl = ab;
               }
            }
         }

         boolean var5 = false;
         int var9;
         if (at >= 2 && at <= 12) {
            var9 = 2 * GameScr.j / 3 - br;
         } else {
            var9 = 2 * GameScr.j / 3 - bn;
         }

         if (var9 < 0) {
            var9 = 0;
         }

         if (TileMap.mapID == 48 && TileMap.mapID == 51) {
            bq += var9;
         }

         if (at >= 2 && at <= 6) {
            br += var9;
         }

         bl += var9;
         bm += var9;
         bn += var9;
         bo += var9;
         bp += var9;
         bw = 3 * GameScr.i / 4;
         bx = bl / 3;
         bu = new int[2];
         bv = new int[2];
         bu[0] = GameScr.i / 3;
         bv[0] = bl / 2 - 8;
         bu[1] = 2 * GameScr.i / 3;
         bv[1] = bl / 2 + 8;
         if (at == 2) {
            bx = bl / 5;
            bu = new int[5];
            bv = new int[5];
            bu[0] = GameScr.i / 3;
            bv[0] = bl / 3 - 35;
            bu[1] = 3 * GameScr.i / 4;
            bv[1] = bl / 3 + 12;
            bu[2] = GameScr.i / 3 - 15;
            bv[2] = bl / 3 + 12;
            bu[3] = GameScr.i / 15;
            bv[3] = bl / 2 + 12;
            bu[4] = 2 * GameScr.i / 3 + 25;
            bv[4] = bl / 3 + 12;
         }

         if (!a) {
            if (at == 8) {
               bq = br = GameScr.m - 50;
            }

            if (at == 10 && bf[3] != null) {
               bp = bo - mGraphics.getImageHeight(bf[3]);
            }

            if (at == 11 || at == 12) {
               bp = 0;
            }
         }
      }
   }

   @Override
   public final void keyPressed(int var1) {
      by = System.currentTimeMillis();
      if (var1 >= 48 && var1 <= 57 || var1 >= 65 && var1 <= 122 || var1 == 10 || var1 == 8 || var1 == 13 || var1 == 32) {
         au = var1;
      }

      if (aj != null) {
         aj.keyPress(var1);
         au = 0;
      } else {
         currentScreen.keyPress(var1);
         switch (var1) {
            case -39:
            case -2:
               if (currentScreen instanceof GameScr) {
                  Char.getMyChar();
               }

               o[8] = true;
               n[8] = true;
               return;
            case -38:
            case -1:
               if (currentScreen instanceof GameScr) {
                  Char.getMyChar();
               }

               o[2] = true;
               n[2] = true;
               return;
            case -22:
            case -7:
               o[13] = true;
               n[13] = true;
               return;
            case -21:
            case -6:
               o[12] = true;
               n[12] = true;
               return;
            case -5:
            case 10:
               if (ChatTextField.update().b) {
                  ChatTextField.update().perform(8000, null);
                  return;
               }

               if (currentScreen instanceof GameScr) {
                  Char.getMyChar();
               }

               if (!GameScr.isPaintUI() && Char.getMyChar().charFocus != null) {
                  Char.move(Char.getMyChar().charFocus.cx1, Char.getMyChar().charFocus.cy1);
               }

               o[5] = true;
               n[5] = true;
               return;
            case -4:
               if (currentScreen instanceof GameScr) {
                  Char.getMyChar();
               }

               o[6] = true;
               n[6] = true;
               return;
            case -3:
               if (currentScreen instanceof GameScr) {
                  Char.getMyChar();
               }

               o[4] = true;
               n[4] = true;
               return;
            case 35:
               o[11] = true;
               n[11] = true;
               return;
            case 42:
               o[10] = true;
               n[10] = true;
               return;
            case 48:
               o[0] = true;
               n[0] = true;
               return;
            case 49:
               if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
                  o[1] = true;
                  n[1] = true;
               }

               return;
            case 50:
               if (currentScreen == GameScr.instance && c && !ChatTextField.update().b && !GameScr.cn) {
                  o[2] = true;
                  n[2] = true;
               }

               return;
            case 51:
               if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
                  o[3] = true;
                  n[3] = true;
               }

               return;
            case 52:
               if (currentScreen == GameScr.instance && c && !ChatTextField.update().b && !GameScr.cn) {
                  o[4] = true;
                  n[4] = true;
               }

               return;
            case 53:
               if (currentScreen == GameScr.instance && c && !ChatTextField.update().b && !GameScr.cn) {
                  o[5] = true;
                  n[5] = true;
               }
            case -37:
            case -36:
            case -35:
            case -34:
            case -33:
            case -32:
            case -31:
            case -30:
            case -29:
            case -28:
            case -27:
            case -26:
            case -25:
            case -24:
            case -23:
            case -20:
            case -19:
            case -18:
            case -17:
            case -16:
            case -15:
            case -14:
            case -13:
            case -12:
            case -11:
            case -10:
            case -9:
            case -8:
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
            case 26:
            case 27:
            case 28:
            case 29:
            case 30:
            case 31:
            case 32:
            case 33:
            case 34:
            case 36:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 43:
            case 44:
            case 45:
            case 46:
            case 47:
            default:
               return;
            case 54:
               if (currentScreen == GameScr.instance && c && !ChatTextField.update().b && !GameScr.cn) {
                  o[6] = true;
                  n[6] = true;
               }

               return;
            case 55:
               o[7] = true;
               n[7] = true;
               return;
            case 56:
               if (currentScreen == GameScr.instance && c && !ChatTextField.update().b && !GameScr.cn) {
                  o[8] = true;
                  n[8] = true;
               }

               return;
            case 57:
               o[9] = true;
               n[9] = true;
         }
      }
   }

   @Override
   public final void mapKeyPress(int var1) {
      au = 0;
      switch (var1) {
         case -39:
         case -2:
            o[8] = false;
            return;
         case -38:
         case -1:
            o[2] = false;
            return;
         case -22:
         case -7:
            o[13] = false;
            ba[13] = true;
            return;
         case -21:
         case -6:
            o[12] = false;
            ba[12] = true;
            return;
         case -5:
         case 10:
            o[5] = false;
            ba[5] = true;
            return;
         case -4:
            o[6] = false;
            return;
         case -3:
            o[4] = false;
            return;
         case 35:
            o[11] = false;
            ba[11] = true;
            return;
         case 42:
            o[10] = false;
            ba[10] = true;
            return;
         case 48:
            o[0] = false;
            ba[0] = true;
            return;
         case 49:
            if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
               o[1] = false;
               ba[1] = true;
            }

            return;
         case 50:
            if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
               o[2] = false;
               ba[2] = true;
            }

            return;
         case 51:
            if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
               o[3] = false;
               ba[3] = true;
            }

            return;
         case 52:
            if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
               o[4] = false;
               ba[4] = true;
            }

            return;
         case 53:
            if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
               o[5] = false;
               ba[5] = true;
            }
         case -37:
         case -36:
         case -35:
         case -34:
         case -33:
         case -32:
         case -31:
         case -30:
         case -29:
         case -28:
         case -27:
         case -26:
         case -25:
         case -24:
         case -23:
         case -20:
         case -19:
         case -18:
         case -17:
         case -16:
         case -15:
         case -14:
         case -13:
         case -12:
         case -11:
         case -10:
         case -9:
         case -8:
         case 0:
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         default:
            return;
         case 54:
            if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
               o[6] = false;
               ba[6] = true;
            }

            return;
         case 55:
            o[7] = false;
            ba[7] = true;
            return;
         case 56:
            if (currentScreen == GameScr.instance && c && !ChatTextField.update().b) {
               o[8] = false;
               ba[8] = true;
            }

            return;
         case 57:
            o[9] = false;
            ba[9] = true;
      }
   }

   @Override
   protected final void pointerDragged(int var1, int var2) {
      if (Res.abs(var1 - u) >= 10 || Res.abs(var2 - v) >= 10) {
         q = false;
      }

      s = var1;
      t = var2;
      if (++bh > 3) {
         bh = 0;
      }

      bb[bh] = new Position(var1, var2);
   }

   public static boolean resetCMLim() {
      return System.currentTimeMillis() - by >= 800L;
   }

   @Override
   protected final void setPopupSize(int var1, int var2) {
      p = true;
      q = true;
      by = System.currentTimeMillis();
      u = var1;
      v = var2;
      s = var1;
      t = var2;
   }

   @Override
   protected final void pointerReleased(int var1, int var2) {
      p = false;
      r = true;
      mScreen.g = -1;
      s = var1;
      t = var2;
   }

   public static boolean addServerEffect(int var0, int var1, int var2, int var3) {
      int var4 = s + GameScr.p;
      int var5 = GameScr.q + t;
      return !p && !r ? false : var4 >= var0 && var4 <= var0 + var2 && var5 >= var1 && var5 <= var1 + var3;
   }

   public static boolean isPointerInRoll(int var0, int var1, int var2, int var3, Scroll var4) {
      int var5 = s + var4.a;
      int var6 = var4.b + t;
      return !p && !r ? false : var5 >= var0 && var5 <= var0 + var2 && var6 >= var1 && var6 <= var1 + var3;
   }

   public static boolean isPointerHoldIn(int var0, int var1, int var2, int var3) {
      return !p && !r ? false : s >= var0 && s <= var0 + var2 && t >= var1 && t <= var1 + var3;
   }

   public static void clearKeyPressed() {
      for (int var0 = 0; var0 < 14; var0++) {
         n[var0] = false;
      }

      r = false;
   }

   public static void clearKeyHold() {
      for (int var0 = 0; var0 < 14; var0++) {
         o[var0] = false;
      }
   }

   @Override
   protected final void doPaint(Graphics var1) {
      this.bj.a = var1;

      try {
         if (currentScreen != null && !f) {
            currentScreen.paint(this.bj);
            this.bj.setClip(0, 0, aa, ab);
         }

         this.bj.translate(-this.bj.getTranslateX(), -this.bj.getTranslateY());
         this.bj.setClip(0, 0, aa, ab);
         InfoDlg.paint(this.bj);
         if (aj != null) {
            aj.paint(this.bj);
         } else if (af.a) {
            af.paint(this.bj);
         }

         if (giaylogin > 0) {
            loading_withoutbutton(
               loginStatusPre != null
                  ? loginStatusPre + giaylogin + loginStatusPost
                  : (loginStatusText != null ? loginStatusText : "Đăng nhập lại sau " + giaylogin + "s")
            );
         } else if (Relogin.isDisconnect && currentScreen != GameScr.instance) {
            loading_withoutbutton(loginStatusText != null ? loginStatusText : "Đang đăng nhập");
         }

         paintKiemduyet(this.bj);
      } catch (Exception var3) {
      }
   }

   private static void paintKiemduyet(mGraphics var0) {
      if (av) {
         GameScr.resetTranslate(var0);
         if (mFont.d.setColor(TextGame.kiemduyet) > aa && --xKd < -440) {
            xKd = aa;
         }

         var0.setColor(0);
         var0.fillRect(0, 0, aa, 16);
         mFont.d.drawString(var0, TextGame.kiemduyet, xKd + 20, 3, 0);
         var0.drawImage(imgPlus12, 0, 0, 0);
      }
   }

   public static void setLoginStatus(String var0) {
      if (var0 != null) {
         loginStatusText = var0;
         loginStatusPre = null;
         loginStatusPost = null;
         int var1 = var0.indexOf("giây");
         if (var1 < 0) {
            var1 = var0.indexOf("giay");
         }

         if (var1 < 0) {
            for (int var2 = 1; var2 < var0.length(); var2++) {
               if (var0.charAt(var2) == 's' && var0.charAt(var2 - 1) >= '0' && var0.charAt(var2 - 1) <= '9') {
                  var1 = var2;
                  break;
               }
            }
         }

         if (var1 > 0) {
            int var4 = var1;

            while (var4 > 0 && var0.charAt(var4 - 1) == ' ') {
               var4--;
            }

            int var3 = var4;

            while (var3 > 0 && var0.charAt(var3 - 1) >= '0' && var0.charAt(var3 - 1) <= '9') {
               var3--;
            }

            if (var3 < var4) {
               loginStatusPre = var0.substring(0, var3);
               loginStatusPost = var0.substring(var4);
            }
         }
      }
   }

   public static void clearLoginStatus() {
      loginStatusText = null;
      loginStatusPre = null;
      loginStatusPost = null;
   }

   public static void readPart() {
      if (al != null) {
         al.a.setMaxTextLenght(500);
      }

      if (am != null) {
         am.a.setMaxTextLenght(500);
         am.b.setMaxTextLenght(500);
      }

      aj = null;
   }

   public static void actRemoveWaitAcceptFriend(String var0) {
      ak.setInfo(var0, (Command1)null, new Command1(TextGame.bx, instance, 8882, null), (Command1)null);
      aj = ak;
   }

   public static void startOKDlg(String var0, Command1 var1) {
      ak.setInfo(var0, (Command1)null, var1, (Command1)null);
      aj = ak;
   }

   public static void startOKDlg(String var0) {
      ak.setInfo(var0, (Command1)null, new Command1(TextGame.dd, instance, 8882, null), (Command1)null);
      aj = ak;
      ak.a = true;
   }

   public static void readEfect() {
      startOKDlg(TextGame.y);
   }

   public static void startWaitDlg(String var0) {
      ak.b = 500;
      ak.setInfo(var0, (Command1)null, (Command1)null, (Command1)null);
      aj = ak;
      ak.a = true;
   }

   public static void showReconnectDlg(String var0) {
      ak.b = 0;
      ak.setInfo(var0, (Command1)null, new Command1(TextGame.dd, instance, 8899, null), (Command1)null);
      aj = ak;
      ak.a = true;
   }

   public static void startWaitDlg() {
      ak.b = 500;
      ak.setInfo(TextGame.y, (Command1)null, (Command1)null, (Command1)null);
      aj = ak;
      ak.a = true;
   }

   public static void loading_withoutbutton(String var0) {
      ak.b = 500;
      ak.setInfo(var0, (Command1)null, (Command1)null, (Command1)null);
      aj = ak;
      ak.a = true;
   }

   public final void openWeb(String var1, String var2, String var3, String var4) {
      ak.setInfo(var4, new Command1(var1, this, 8881, var3), (Command1)null, new Command1(var2, this, 8882, null));
      aj = ak;
   }

   public final void sendSms(String var1, String var2, short var3, String var4, String var5) {
      MyVector var6;
      (var6 = new MyVector()).addElement(new Short(var3));
      var6.addElement(var4);
      ak.setInfo(var5, new Command1(var1, this, 8883, var6), (Command1)null, new Command1(var2, this, 8882, null));
      aj = ak;
   }

   public static void startOK(String var0, int var1, Object var2) {
      ak.setInfo(var0, (Command1)null, new Command1(TextGame.bx, instance, var1, null, aa / 2 - 35, ab - 50), (Command1)null);
      aj = ak;
   }

   public static void startYesNoDlg(String var0, int var1, Object var2, int var3, Object var4) {
      new StringBuffer("yeso no dilog ").append(var3).toString();
      ak.setInfo(var0, new Command1(TextGame.bh, instance, var1, var2), new Command1("", instance, var1, var2), new Command1(TextGame.bu, instance, var3, var4));
      aj = ak;
   }

   public static void startYesNoDlg(String var0, Command1 var1, Command1 var2) {
      ak.setInfo(var0, var1, (Command1)null, var2);
      aj = ak;
   }

   public static Image loadImage(String var0) {
      if (Code.currentBG != 0) {
         if (Code.currentBG == 2) {
            var0 = "/x" + mGraphics.b + "/x3" + var0;
         } else {
            var0 = "/x" + mGraphics.b + "/x2" + var0;
         }
      } else {
         var0 = "/x" + mGraphics.b + var0;
      }

      Image var1 = null;

      try {
         var1 = Image.createImage(var0);
      } catch (Exception var3) {
      }

      return var1;
   }

   public final boolean startDust(int var1, int var2, int var3) {
      if (a) {
         return false;
      } else {
         var1 = var1 == 1 ? 0 : 1;
         if (this.cc[var1] != -1) {
            return false;
         } else {
            this.cc[var1] = 0;
            this.ca[var1] = var2;
            this.cb[var1] = var3;
            return true;
         }
      }
   }

   private static void loadWaterSplash() {
      if (!a) {
         cg = new Image[3];

         for (int var0 = 0; var0 < 3; var0++) {
            cg[var0] = loadImage("/e/w" + var0 + ".png");
         }

         cd = new int[2];
         ce = new int[2];
         (cf = new int[2])[0] = cf[1] = -1;
      }
   }

   public static boolean startWaterSplash(int var0, int var1) {
      if (a) {
         return false;
      } else {
         int var2 = cf[0] == -1 ? 0 : 1;
         if (cf[var2] != -1) {
            return false;
         } else {
            cf[var2] = 0;
            cd[var2] = var0;
            ce[var2] = var1;
            return true;
         }
      }
   }

   public final void updateWaterSplash() {
      if (!a) {
         for (int var1 = 0; var1 < 2; var1++) {
            if (this.cc[var1] != -1) {
               this.cc[var1]++;
               if (this.cc[var1] >= 5) {
                  this.cc[var1] = -1;
               }

               if (var1 == 0) {
                  this.ca[var1]--;
               } else {
                  this.ca[var1]++;
               }

               this.cb[var1]--;
            }
         }
      }
   }

   public static boolean isPaint(int var0, int var1) {
      if (var0 < GameScr.p) {
         return false;
      } else if (var0 > GameScr.p + GameScr.i) {
         return false;
      } else {
         return var1 < GameScr.q ? false : var1 <= GameScr.q + GameScr.j + 30;
      }
   }

   public final void paintDust(mGraphics var1) {
      if (!a) {
         for (int var2 = 0; var2 < 2; var2++) {
            if (this.cc[var2] != -1 && isPaint(this.ca[var2], this.cb[var2])) {
               var1.drawImage(ci[var2][this.cc[var2]], this.ca[var2], this.cb[var2], 3);
            }
         }
      }
   }

   public static void paintShukiren(int var0, int var1, mGraphics var2, boolean var3) {
      int var4 = w % 3;
      var2.drawRegion(ch, 0, var4 << 4, 16, 16, 0, var0, var1, 3);
   }

   public final void resetToLoginScr() {
      f = false;
      this.cj = true;
   }

   public static boolean isPointer(int var0, int var1, int var2, int var3) {
      return !p && !r ? false : s >= var0 && s <= var0 + var2 && t >= var1 && t <= var1 + var3;
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 1608:
            Service.gI().ChucTet(am.a.getTemplate(), am.b.getTemplate(), (byte)0);
            readPart();
            return;
         case 1700:
            Service.gI().luckyDraw((short)100, al.a.getTemplate(), GameScr.fp);
            readPart();
            break;
         case 2024:
            Client.gI.sendDataMessage();
            return;
         case 8880:
            readPart();
            ai.update();
            return;
         case 8881:
            String var32;
            NinjaUtil.downloadGame(var32 = (String)var2);
            aj = null;
            return;
         case 8882:
            aj = null;
            return;
         case 8883:
            short var46 = (Short)((MyVector)var2).elementAt(0);
            NinjaUtil.sendMsDK((String)((MyVector)var2).elementAt(0), var46);
            aj = null;
            return;
         case 8884:
            readPart();
            ag.update();
            return;
         case 8885:
            GameMidlet.g.notifyDestroyed();
            return;
         case 8886:
            startYesNoDlg(TextGame.sb, new Command1(TextGame.sg, instance, 8880, null), new Command1(TextGame.bu, instance, 8882, null));
            return;
         case 8887:
            readPart();
            int var41 = (Integer)var2;
            Service.gI().addPartyAccept(var41);
            return;
         case 8888:
            int var40 = (Integer)var2;
            Service.gI().addPartyCancel(var40);
            readPart();
            return;
         case 8889:
            String var31 = (String)var2;
            readPart();
            Service.gI().acceptPleaseParty(var31);
            return;
         case 8890:
            readPart();
            Service.gI().sendUIConfirmID((Integer)var2);
            return;
         case 8891:
            Service.gI().sendUIConfirmID(0);
            aj = null;
            return;
         case 8899:
            Relogin.cancelRelogin();
            return;
         case 16081:
            Service.gI().ChucTet(am.a.getTemplate(), am.b.getTemplate(), (byte)1);
            readPart();
            return;
         case 88810:
            int var39 = (Integer)var2;
            readPart();
            Service.gI().acceptInviteTrade(var39);
            return;
         case 88811:
            readPart();
            Service.gI().cancelInviteTrade();
            return;
         case 88812:
            Char var43 = (Char)var2;
            readPart();
            Service.gI().acceptInviteTest(var43.idChar);
            return;
         case 88813:
            readPart();
            Item[] var47 = (Item[])var2;
            Service.gI().crystalCollect(var47);
            return;
         case 88814:
            Item[] var8 = (Item[])var2;
            readPart();
            Service.gI().crystalCollectLock(var8);
            return;
         case 88815:
            GameScr.gI();
            GameScr.doUpgrade();
            return;
         case 88816:
            Service.gI().sendCardInfo(am.a.getTemplate(), am.b.getTemplate());
            readPart();
            return;
         case 88817:
            if (Char.getMyChar().npcFocus != null) {
               Service.gI().menu((byte)0, Char.getMyChar().npcFocus.npcTemplate.npcTemplateId, af.b, 0);
               return;
            }

            Service.gI().menu((byte)0, 0, af.b, 0);
            return;
         case 88818:
            short var45 = (Short)var2;
            Service.gI().textBoxId(var45, al.a.getTemplate());
            readPart();
            return;
         case 88819:
            short var7 = (Short)var2;
            Service.gI().menuId(var7);
            GameScr.gI().doCloseAlert();
            return;
         case 88820:
            String[] var10 = (String[])var2;
            if (Char.getMyChar().npcFocus == null) {
               return;
            }

            Integer var11 = new Integer(af.b);
            if (var10.length <= 1) {
               ChatPopup.addChatPopupOutSide("", 1, Char.getMyChar().npcFocus);
               Service.gI().menu((byte)0, Char.getMyChar().npcFocus.npcTemplate.npcTemplateId, var11, 0);
               return;
            }

            MyVector var12 = new MyVector();

            for (int var48 = 0; var48 < var10.length - 1; var48++) {
               var12.addElement(new Command1(var10[var48 + 1], instance, 88821, var11));
            }

            af.startAt(var12);
            return;
         case 88821:
            int var9 = (Integer)var2;
            ChatPopup.addChatPopupOutSide("", 1, Char.getMyChar().npcFocus);
            Service.gI().menu((byte)0, Char.getMyChar().npcFocus.npcTemplate.npcTemplateId, var9, af.b);
            return;
         case 88822:
            ChatPopup.addChatPopupOutSide("", 1, Char.getMyChar().npcFocus);
            Service.gI().menu((byte)0, Char.getMyChar().npcFocus.npcTemplate.npcTemplateId, af.b, 0);
            return;
         case 88823:
            actRemoveWaitAcceptFriend(TextGame.es);
            return;
         case 88824:
            actRemoveWaitAcceptFriend(TextGame.et);
            return;
         case 88825:
            actRemoveWaitAcceptFriend(TextGame.pt);
            return;
         case 88826:
            actRemoveWaitAcceptFriend(TextGame.pv);
            return;
         case 88827:
            actRemoveWaitAcceptFriend(TextGame.pu);
            return;
         case 88828:
            actRemoveWaitAcceptFriend(TextGame.pw);
            return;
         case 88829:
            String var13;
            if ((var13 = al.a.getTemplate()).equals("")) {
               return;
            }

            Service.gI().changeName(var13, (Integer)var2);
            startOKDlg(TextGame.y);
            return;
         case 88830:
            int var38 = (Integer)var2;
            readPart();
            Service.gI().acceptInviteClan(var38);
            return;
         case 88831:
            int var37 = (Integer)var2;
            readPart();
            Service.gI().acceptPleaseClan(var37);
            return;
         case 88832:
            String var30 = al.a.getTemplate();
            readPart();
            if (!var30.equals("")) {
               Service.gI().changeClanAlert(var30);
               return;
            }
            break;
         case 88833:
            String var29 = al.a.getTemplate();
            readPart();
            if (!var29.equals("")) {
               try {
                  int var36 = Integer.parseInt(var29);
                  if (Char.getMyChar().xu >= var36 && var36 >= 0) {
                     Service.gI().inputCoinClan(var36);
                     return;
                  }

                  InfoMe.addInfo(TextGame.px, 20, mFont.j);
                  return;
               } catch (Exception var21) {
                  return;
               }
            }
            break;
         case 88834:
            String var28 = al.a.getTemplate();
            readPart();
            if (!var28.equals("")) {
               try {
                  int var35;
                  if ((var35 = Integer.parseInt(var28)) <= 0) {
                     return;
                  }

                  Service.gI().outputCoinClan(var35);
                  return;
               } catch (Exception var20) {
                  return;
               }
            }
            break;
         case 88835:
            int var34 = Integer.parseInt((String)var2);
            var1 = Integer.parseInt(al.a.getTemplate());
            aj = null;
            if (var1 >= 1 && var1 < Char.getMyChar().arrItemBag[var34].quantity) {
               Service.gI().inputNumSplit(var34, var1);
               return;
            }

            actRemoveWaitAcceptFriend(TextGame.py);
            return;
         case 88836:
            al.a.setMaxTextLenght(6);
            al.show(TextGame.ox, new Command1(TextGame.dc, instance, 888361, null), 1);
            return;
         case 88837:
            String var27 = al.a.getTemplate();
            readPart();

            try {
               Service.gI().openLockAccProtect(Integer.parseInt(var27.trim()));
               return;
            } catch (Exception var19) {
               return;
            }
         case 88838:
            String var26 = am.a.getTemplate().trim();
            String var44 = am.b.getTemplate().trim();
            readPart();
            if (var26.length() >= 6 && var44.length() >= 6) {
               try {
                  int var33 = Integer.parseInt(var26);
                  var1 = Integer.parseInt(var44);
                  if (var33 >= 99999 && var1 >= 99999) {
                     Service.gI().updateActive(var33, var1);
                     return;
                  }

                  actRemoveWaitAcceptFriend(TextGame.ot);
                  return;
               } catch (Exception var18) {
                  actRemoveWaitAcceptFriend(TextGame.os);
                  return;
               }
            }

            actRemoveWaitAcceptFriend(TextGame.or);
            return;
         case 88839:
            String var25 = al.a.getTemplate();
            readPart();

            try {
               Integer.parseInt(var25);
               startYesNoDlg(TextGame.qa, 888391, var25, 8882, null);
               return;
            } catch (Exception var17) {
               InfoMe.addInfo(TextGame.ou, 20, mFont.j);
               return;
            }
         case 88840:
            Char var42 = (Char)var2;
            readPart();
            Service.gI().acceptInviteTestDun(var42.idChar);
            return;
         case 88841:
            Char var5 = (Char)var2;
            readPart();
            Service.gI().acceptInviteTestGT(var5.idChar);
            return;
         case 88842:
            Service.gI().acceptClanBattlefield();
            return;
         case 88843:
            String var6 = al.a.getTemplate();
            readPart();
            if (var6.equals("")) {
               actRemoveWaitAcceptFriend(TextGame.pz);
               return;
            }

            Service.gI().sendClanItem(var6);
            return;
         case 888181:
            short var4 = (Short)var2;
            Service.gI().SendCapcha((short)var4, al.a.getTemplate());
            readPart();
            return;
         case 888361:
            String var3 = al.a.getTemplate();
            readPart();
            if (var3.length() >= 6 && !var3.equals("")) {
               try {
                  Service.gI().activeAccProtect(Integer.parseInt(var3));
                  return;
               } catch (Exception var16) {
                  actRemoveWaitAcceptFriend(TextGame.os);
                  return;
               }
            }

            actRemoveWaitAcceptFriend(TextGame.or);
            return;
         case 888391:
            try {
               readPart();
               var1 = Integer.parseInt((String)var2);
               Service.gI().clearAccProtect(var1);
               return;
            } catch (Exception var15) {
               return;
            }
         case 2042001:
            Client.gI.startActive();
            return;
         case 2042002:
            aj = null;
            checkTimeUseImg();
            NewScr.gI().update();
            NewScr.gI().show();
            return;
      }
   }

   static {
      new MyVector();
      new MyVector();
   }
}
