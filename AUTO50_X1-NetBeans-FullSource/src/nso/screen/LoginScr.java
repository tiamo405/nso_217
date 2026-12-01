package nso.screen;

import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.Menu;
import nso.ui.MotherCanvas;
import nso.ui.TField;
import nso.ui.mScreen;
import nso.util.MyVector;
import nso.world.TileMap;

public final class LoginScr extends mScreen implements IActionListener {
   private TField j;
   private TField k;
   private TField l;
   private TField m;
   private static LoginScr n;
   private int o;
   private int p;
   private int q;
   private int r;
   private boolean s = false;
   private boolean t = false;
   private Command1 u;
   private Command1 v;
   private Command1 w;
   private Command1 x;
   public static Image h;
   private int y;
   private String[] z;
   private int aa = -1;
   private int ab = 2;
   private int ac = 0;
   private int ad = -40;
   private int ae = 1;
   private String af = "";
   public static String version = "1.2";

   @Override
   public final void update() {
      if (RMS.loadRMSString("random") == null) {
         RMS.saveRMSString("random", SelectServerScr.randomNumberlist());
      }

      this.q = -50;
      this.t = false;
      GameScr.j = GameCanvas.ab;
      if (GameCanvas.at == 2) {
         GameCanvas.loadBG(0);
      } else {
         GameCanvas.loadBG(TileMap.versionMap);
      }

      super.update();
      if (GameScr.instance != null) {
         GameScr.instance = null;
      }

      if (GameCanvas.af != null) {
         GameCanvas.af = new Menu();
      }

      GameCanvas.d = false;
      super.a = this.x = new Command1(TextGame.cj, this, 2005, null);
      GameScr.x.removeAllElements();
   }

   public final void switchToMe(boolean var1) {
      this.t = true;
      this.q = -50;
      GameScr.j = GameCanvas.ab;
      if (GameCanvas.at == 2) {
         GameCanvas.loadBG(0);
      } else {
         GameCanvas.loadBG(TileMap.versionMap);
      }

      super.update();
      if (GameScr.instance != null) {
         GameScr.instance = null;
      }

      if (GameCanvas.af != null) {
         GameCanvas.af = new Menu();
      }

      GameCanvas.d = false;
      super.a = this.x = new Command1("Hủy", this, 20051, null);
   }

   public LoginScr() {
      n = this;
      this.t = false;
      if ((TileMap.versionMap = (byte)(System.currentTimeMillis() % 9L)) == 5 || TileMap.versionMap == 6) {
         TileMap.versionMap = 4;
      }

      GameScr.loadCamera(true);
      GameScr.p = 100;
      if (GameCanvas.ab > 200) {
         this.r = GameCanvas.ad - 80;
      } else {
         this.r = GameCanvas.ad - 65;
      }

      this.q = -50;
      this.p = GameCanvas.aa - 30;
      if (this.p < 135) {
         this.p = 135;
      }

      if (this.p > 155) {
         this.p = 155;
      }

      this.y = GameCanvas.ad - mScreen.d - 5;
      if (GameCanvas.ab <= 160) {
         this.y = 20;
      }

      this.j = new TField();
      this.j.k = TextGame.by;
      this.j.a = GameCanvas.ac - 20 - 57;
      this.j.b = this.y;
      this.j.c = this.p;
      this.j.d = mScreen.d + 2;
      this.j.e = true;
      this.j.setIputType(3);
      TField.j = GameMidlet.g;
      TField.i = MotherCanvas.a;
      this.k = new TField();
      this.k.k = TextGame.bz;
      this.k.a = GameCanvas.ac - 20 - 57;
      this.k.b = this.y += 35;
      this.k.c = this.p;
      this.k.d = mScreen.d + 2;
      this.k.e = false;
      this.k.setIputType(2);
      this.l = new TField();
      this.l.k = TextGame.cf;
      this.l.a = GameCanvas.ac - 20 - 57;
      this.l.b = this.y += 35;
      this.l.c = this.p;
      this.l.d = mScreen.d + 2;
      this.l.e = false;
      this.l.setIputType(2);
      this.m = new TField();
      this.m.k = "Email/Số di động";
      this.m.a = GameCanvas.ac - 20 - 57;
      this.m.b = this.y += 35;
      this.m.c = this.p;
      this.m.d = mScreen.d + 2;
      this.m.e = false;
      this.m.setIputType(3);
      this.s = true;
      if (SelectServerScr.h != null) {
         if (SelectServerScr.h.startsWith("tmpusr")) {
            this.j.setTemplate("");
            this.k.setTemplate("");
         } else {
            this.j.setTemplate(SelectServerScr.h);
            this.k.setTemplate(SelectServerScr.i);
         }
      }

      this.o = 0;
      this.u = new Command1(TextGame.bx, this, 2000, null);
      this.v = new Command1(TextGame.cg, this, 2001, null);
      this.w = new Command1(TextGame.ci, this, 2002, null);
      new Command1(TextGame.cj, this, 2004, null);
      if (!this.t) {
         super.a = this.x = new Command1(TextGame.cj, this, 2005, null);
      } else {
         super.a = this.x = new Command1(TextGame.dd, this, 20051, null);
      }

      if (GameCanvas.g && GameCanvas.aa >= 320) {
         super.b = null;
         super.c = this.u;
      } else {
         super.b = this.u;
         super.c = this.j.l;
      }
   }

   public static LoginScr doAskForGPRS() {
      return n;
   }

   private static void doSetGPRS(boolean var0) {
      GameCanvas.d = var0;
      RMS.saveRMSInt("isGPRS", var0 ? 1 : 2);
   }

   private void doGetForgetPass(String var1) {
      GameMidlet.d = GameMidlet.m[0];
      GameCanvas.startOKDlg(TextGame.dj);
      GameCanvas.keyPress(3);
      GameCanvas.startOKDlg(TextGame.dk);
      Service.gI().setClientType();
      Service.gI().requestRegisterNew(var1, this.k.getTemplate(), this.m.getTemplate());
   }

   @Override
   public final void loadSplashScr() {
      if (++GameScr.p > GameCanvas.aa * 3 + 100) {
         GameScr.p = 100;
      }

      this.j.checkTimeUseData();
      this.k.checkTimeUseData();
      if (this.t) {
         this.l.checkTimeUseData();
         this.m.checkTimeUseData();
      }

      if (this.r != this.q) {
         this.q = this.q + (this.r - this.q >> 1);
      }

      if (GameCanvas.g) {
         super.b = null;
         if (this.t) {
            super.c = this.w;
         } else {
            super.c = this.u;
         }
      } else if (this.t) {
         super.b = this.w;
      } else if (this.o == 2) {
         super.b = this.v;
         if (this.s) {
            super.b.a = TextGame.ch;
         } else {
            super.b.a = TextGame.cg;
         }
      } else {
         super.b = this.u;
      }

      if (this.ac >= 0) {
         this.ad = this.ad + this.ae * this.ac;
         this.ac = this.ac + this.ae * this.ab;
         if (this.ac <= 0) {
            this.ae = -this.ae;
         }

         if (this.ad > 0) {
            this.ae = -this.ae;
            this.ac = this.ac - 2 * this.ab;
         }
      }

      if (this.aa >= 0 && GameCanvas.w % 100 == 0) {
         this.aa++;
         if (this.aa >= TextGame.x.length) {
            this.aa = 0;
         }

         this.z = mFont.i.splitStrInLine(TextGame.x[this.aa], GameCanvas.aa - 40);
      }
   }

   @Override
   public final void keyPress(int var1) {
      if (this.j.e) {
         this.j.keyPress(var1);
      } else if (this.k.e) {
         this.k.keyPress(var1);
      } else if (this.t && this.l.e) {
         this.l.keyPress(var1);
      } else if (this.t && this.m.e) {
         this.m.keyPress(var1);
      }

      super.keyPress(var1);
   }

   @Override
   public final void checkTimeUseImg() {
      super.checkTimeUseImg();
   }

   @Override
   public final void paint(mGraphics var1) {
      var1.setColor(0);
      var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
      int var2 = this.j.b - 45;
      if (GameCanvas.ab <= 220) {
         var2 += 5;
      }

      if (GameCanvas.aj == null) {
         if (this.t) {
            Paint.paintFrame(GameCanvas.ac - 85, this.j.b - 15, 170, 150, var1);
         } else {
            Paint.paintFrame(GameCanvas.ac - 85, this.j.b - 15, 170, 90, var1);
         }

         if (GameCanvas.ab > 160 && h != null) {
            var1.drawImage(h, GameCanvas.ac, var2 - 2, 3);
         }

         this.j.paint(var1);
         this.k.paint(var1);
         if (this.t) {
            this.l.paint(var1);
            this.m.paint(var1);
         }

         var1.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
         boolean var3 = false;
         if (GameCanvas.aa > 200) {
            if (this.j.getTemplate().equals("")) {
               if (!this.j.e) {
                  mFont.e.drawString(var1, TextGame.by, this.j.a + 5, this.j.b + 7, 0);
               } else {
                  mFont.k.drawString(var1, TextGame.by, this.j.a + 5, this.j.b + 7, 0);
               }
            }

            if (this.k.getTemplate().equals("")) {
               if (!this.k.e) {
                  mFont.e.drawString(var1, TextGame.bz, this.k.a + 5, this.k.b + 7, 0);
               } else {
                  mFont.k.drawString(var1, TextGame.bz, this.k.a + 5, this.k.b + 7, 0);
               }
            }

            if (this.t) {
               if (this.l.getTemplate().equals("")) {
                  if (!this.l.e) {
                     mFont.e.drawString(var1, TextGame.ca, this.l.a + 5, this.l.b + 7, 0);
                     mFont.e.drawString(var1, TextGame.bz, this.l.a + 50, this.l.b + 7, 0);
                  } else {
                     mFont.k.drawString(var1, TextGame.ca, this.l.a + 5, this.l.b + 7, 0);
                     mFont.k.drawString(var1, TextGame.bz, this.l.a + 50, this.l.b + 7, 0);
                  }
               }

               if (this.m.getTemplate().equals("")) {
                  if (!this.m.e) {
                     mFont.e.drawString(var1, "Email/số di động", this.m.a + 5, this.m.b + 5, 0);
                  } else {
                     mFont.k.drawString(var1, "Email/số di động", this.m.a + 5, this.m.b + 5, 0);
                  }
               }
            }
         } else {
            if (this.j.getTemplate().equals("")) {
               mFont.e.drawString(var1, TextGame.cb, this.j.a - 35, this.j.b + 7, 0);
            }

            if (this.k.getTemplate().equals("")) {
               mFont.e.drawString(var1, TextGame.cc, this.k.a - 35, this.k.b + 7, 0);
            }

            if (this.t) {
               mFont.e.drawString(var1, TextGame.cd, this.l.a - 35, this.l.b - 1, 0);
               mFont.e.drawString(var1, TextGame.cc, this.l.a - 35, this.l.b + 13, 0);
               mFont.e.drawString(var1, "Email/số di động", this.m.a - 35, this.m.b + 5, 0);
            }
         }
      } else if (this.z != null) {
         for (int var4 = 0; var4 < this.z.length; var4++) {
            mFont.i.drawString(var1, this.z[var4], GameCanvas.aa / 2, this.j.b - 15 + var4 * 10, 2, mFont.k);
         }
      }

      mFont.k.drawString(var1, "2.5.1", GameCanvas.aa - 5, 5, 1);
      super.paint(var1);
   }

   @Override
   public final void updateKey() {
      if (GameCanvas.n[2]) {
         this.o--;
         if (this.o < 0) {
            this.o = 3;
         }
      } else if (GameCanvas.n[8]) {
         this.o++;
         if (this.o > 3) {
            this.o = 0;
         }
      }

      if (GameCanvas.n[2] || GameCanvas.n[8]) {
         GameCanvas.clearKeyPressed();
         if (this.o == 1) {
            this.j.e = false;
            this.k.e = true;
            this.l.e = false;
            this.m.e = false;
            super.c = this.k.l;
         } else if (this.o == 0) {
            this.j.e = true;
            this.k.e = false;
            this.l.e = false;
            this.m.e = false;
            super.c = this.j.l;
         } else {
            this.j.e = false;
            this.k.e = false;
            if (this.t) {
               if (this.o == 2) {
                  this.l.e = true;
                  this.m.e = false;
                  super.c = this.l.l;
               } else if (this.o == 3) {
                  this.m.e = true;
                  this.l.e = false;
                  super.c = this.m.l;
               }
            }
         }
      }

      if (GameCanvas.r) {
         if (GameCanvas.isPointerHoldIn(this.j.a, this.j.b, this.j.c, this.j.d)) {
            this.o = 0;
         } else if (GameCanvas.isPointerHoldIn(this.k.a, this.k.b, this.k.c, this.k.d)) {
            this.o = 1;
         } else {
            if (this.t) {
               if (GameCanvas.isPointerHoldIn(this.l.a, this.l.b, this.l.c, this.l.d)) {
                  this.o = 2;
               } else if (GameCanvas.isPointerHoldIn(this.m.a, this.m.b, this.m.c, this.m.d)) {
                  this.o = 3;
               }
            } else if (GameCanvas.isPointerHoldIn(this.j.a - 20, GameCanvas.ad + 40, 80, 20)) {
               this.s = !this.s;
            }

            this.o = 2;
         }
      }

      super.updateKey();
      GameCanvas.clearKeyPressed();
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 1002:
            this.t = true;
            this.l.e = false;
            this.m.e = false;
            this.k.e = false;
            this.j.e = true;
            super.c = this.j.l;
            super.a = new Command1(TextGame.dd, this, 10021, null);
            return;
         case 1003:
            try {
               GameMidlet.g.platformRequest("http://ninjaschool.vn");
               return;
            } catch (Exception var6) {
               var6.printStackTrace();
               return;
            }
         case 1004:
            MyVector var4 = new MyVector();
            int var7 = RMS.loadRMSInt("lowGraphic");
            if (!GameCanvas.g) {
               if (var7 == 1) {
                  var4.addElement(new Command1(TextGame.ck, this, 10041, null));
               } else {
                  var4.addElement(new Command1(TextGame.cl, this, 10042, null));
               }
            }

            var4.addElement(new Command1(TextGame.ad, this, 1006, null));
            if (GameCanvas.currentScreen == this) {
               var4.addElement(new Command1(TextGame.ae, this, 1009, null));
            }

            GameCanvas.af.startAt(var4);
            return;
         case 1005:
            GameCanvas.startYesNoDlg(TextGame.ct, new Command1("3G/Wifi", this, 3000, null), new Command1("GPRS", this, 3001, null));
            return;
         case 1006:
            GameCanvas.startYesNoDlg(TextGame.ag, new Command1(TextGame.dc, this, 10061, null), new Command1(TextGame.bu, GameCanvas.gI(), 8882, null));
            return;
         case 1009:
            RMS.clearRMS();
            return;
         case 2000:
            if (!this.j.getTemplate().equals("") && !this.k.getTemplate().equals("")) {
               SelectServerScr.j = this.j.getTemplate();
               SelectServerScr.k = this.k.getTemplate();
            }

            GameCanvas.ag.update();
            return;
         case 2001:
            if (this.s) {
               this.s = false;
               return;
            }

            this.s = true;
            return;
         case 2002:
            if (this.j.getTemplate().equals("")) {
               GameCanvas.actRemoveWaitAcceptFriend(TextGame.cm);
            } else {
               char[] var8 = this.j.getTemplate().toCharArray();

               for (int var3 = 0; var3 < var8.length; var3++) {
                  if (!TField.setNormal(var8[var3])) {
                     GameCanvas.actRemoveWaitAcceptFriend(TextGame.cn);
                     return;
                  }
               }

               if (this.k.getTemplate().equals("")) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.co);
               } else if (this.l.getTemplate().equals("")) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.cp);
               } else {
                  this.l.getTemplate().equals("");
                  if (this.j.getTemplate().length() < 5) {
                     GameCanvas.actRemoveWaitAcceptFriend(TextGame.cq);
                  } else if (!this.k.getTemplate().equals(this.l.getTemplate())) {
                     GameCanvas.actRemoveWaitAcceptFriend(TextGame.cr);
                  } else {
                     if (!this.m.getTemplate().equals("")) {
                        GameCanvas.ak
                           .setInfo(
                              TextGame.cs[0] + " " + this.j.getTemplate() + ", " + TextGame.cs[1],
                              new Command1(TextGame.dc, this, 4000, null),
                              (Command1)null,
                              new Command1(TextGame.bu, GameCanvas.instance, 8882, null)
                           );
                        GameCanvas.aj = GameCanvas.ak;
                        return;
                     }

                     GameCanvas.startYesNoDlg(
                        "Bạn chưa nhập Email/số di động, Email/số di động giúp bạn lấy lại mật khẩu khi mất mật khẩu",
                        new Command1(TextGame.ay, this, 4001, null),
                        new Command1(TextGame.bu, GameCanvas.instance, 8882, null)
                     );
                  }
               }
            }
            break;
         case 2003:
            GameMidlet.openUrlAndExit("http://dd.ninjaschool.vn/app/index.php?for=event&do=resetpass");
            return;
         case 2004:
            GameCanvas.al.show(TextGame.jz, new Command1(TextGame.bx, this, 20041, null), 0);
            return;
         case 2005:
            GameCanvas.startYesNoDlg(
               "Bạn có muốn reset mật khẩu không?", new Command1(TextGame.bx, this, 20052, null), new Command1(TextGame.bu, GameCanvas.instance, 8882, null)
            );
            return;
         case 3000:
            doSetGPRS(false);
            GameCanvas.readPart();
            return;
         case 3001:
            doSetGPRS(true);
            GameCanvas.readPart();
            return;
         case 4000:
            this.doGetForgetPass(this.j.getTemplate());
            return;
         case 4001:
            this.doGetForgetPass(this.j.getTemplate());
            break;
         case 10021:
            this.t = false;
            this.l.e = false;
            this.k.e = false;
            this.j.e = true;
            super.c = this.j.l;
            super.a = this.x;
            return;
         case 10041:
            RMS.saveRMSInt("lowGraphic", 0);
            GameCanvas.startOK(TextGame.ce, 8885, null);
            return;
         case 10042:
            RMS.saveRMSInt("lowGraphic", 1);
            GameCanvas.startOK(TextGame.ce, 8885, null);
            return;
         case 10061:
            GameCanvas.readPart();
            LanguageScr.saveLanguageID(-1);
            GameMidlet.g.notifyDestroyed();
            return;
         case 20041:
            this.af = GameCanvas.al.a.getTemplate().toString();
            GameCanvas.readPart();
            if (this.af.equals("")) {
               GameCanvas.actRemoveWaitAcceptFriend(TextGame.cm);
               return;
            }

            GameCanvas.startYesNoDlg(TextGame.cu, new Command1(TextGame.bh, this, 200421, null), new Command1(TextGame.bu, this, 200422, null));
            return;
         case 20051:
            GameScr.gI().update();
            return;
         case 20052:
            GameMidlet.openUrlAndExit("http://dd.ninjaschool.vn/app/index.php?for=event&do=resetpass");
            return;
         case 200421:
            GameCanvas.readPart();
            String var5 = this.af;
            GameMidlet.d = GameMidlet.m[0];
            GameCanvas.startOKDlg(TextGame.dj);
            GameCanvas.keyPress(1);
            GameCanvas.startOKDlg(TextGame.y);
            Service.gI().requestForgetPass(var5);
            return;
         case 200422:
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.replaceParam(TextGame.pa, this.af));
            return;
      }
   }
}
