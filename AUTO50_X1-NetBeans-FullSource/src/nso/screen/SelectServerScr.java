package nso.screen;

import java.util.Calendar;
import java.util.TimeZone;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.auto.Code;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.net.AutoAccLogin;
import nso.net.Relogin;
import nso.net.Session_ME;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.mScreen;
import nso.util.Log;
import nso.util.MyVector;
import nso.util.Res;
import nso.world.TileMap;

public final class SelectServerScr extends mScreen implements IActionListener {
   private int l;
   private int m;
   private int n;
   private int o;
   private int p = -1;
   private static String[] q;
   public static String h = RMS.loadRMSString("acc");
   public static String i = RMS.loadRMSString("pass");
   public static String j = "";
   public static String k = "";
   private static Command1 r = null;
   private static Command1 s = null;
   private static Command1 t = null;
   private static Command1 u = null;
   private static Command1[][] w = (Command1[][])null;
   private static int x;

   public static void loadIP() {
      if ((x = RMS.loadRMSInt("indServer")) >= 0 && x <= GameMidlet.l.length - 1) {
         loadInfoIp(x);
      } else {
         loadInfoIp(0);
      }
   }

   public static void loadInfoIp(int var0) {
      if (Session_ME.gI().isConnected()) {
         Session_ME.gI().close();
      }

      x = var0;
      RMS.saveRMSInt("indServer", var0);
      GameMidlet.d = GameMidlet.m[x];
      GameMidlet.c = GameMidlet.n[x];
      GameMidlet.h = GameMidlet.o[x];
      TextGame.setLanguage(0);
      GameCanvas.af.b = GameMidlet.q[x];
   }

   @Override
   public final void update() {
      GameCanvas.av = RMS.loadRMSInt("isKiemduyet") == 0;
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

      if ((TileMap.versionMap = (byte)(System.currentTimeMillis() % 9L)) == 5 || TileMap.versionMap == 6) {
         TileMap.versionMap = 4;
      }

      GameScr.loadCamera(true);
      GameScr.p = 100;
      this.l = 170;
      this.m = 175;
      if (GameCanvas.aa == 128 || GameCanvas.ab <= 208) {
         this.l = 126;
         this.m = 160;
      }

      this.n = GameCanvas.aa / 2 - this.l / 2;
      this.o = GameCanvas.ab / 2 - this.m / 2;
      if (GameCanvas.ab <= 250) {
         this.o -= 10;
      }

      super.c = new Command1("Thoát", GameCanvas.instance, 8885, null);
      super.a = null;
      this.p = -1;
      if (!GameCanvas.g) {
         this.p = 0;
      }

      if (GameCanvas.g && GameCanvas.aa >= 320) {
         super.c.f = GameCanvas.aa / 2 + 88;
      }

      if (r == null) {
         r = new Command1(GameCanvas.g ? "" : TextGame.bx, this, 1000, null);
         s = new Command1(GameCanvas.g ? "" : TextGame.bx, this, 1001, null);
         u = new Command1(GameCanvas.g ? "" : TextGame.bx, this, 1002, null);
         t = new Command1(GameCanvas.g ? "" : TextGame.bx, this, 1003, null);
         w = new Command1[][]{{r, s, u}, {t, r, s, u}};
      }

      if ((h == null || h.equals("")) && j.equals("")) {
         q = new String[]{TextGame.sc, TextGame.se, TextGame.sf};
      } else {
         q = new String[]{TextGame.sd, TextGame.sc, TextGame.se, TextGame.sf};
      }

      GameCanvas.af.b = 0;
      GameMidlet.d = GameMidlet.m[0];
      if (RMS.loadRMSInt("indServer") > -1 && RMS.loadRMSInt("indServer") < GameMidlet.m.length) {
         GameCanvas.af.b = RMS.loadRMSInt("indServer");
         GameMidlet.d = GameMidlet.m[RMS.loadRMSInt("indServer")];
      }

      if (RMS.loadRMSString("random") == null) {
         RMS.saveRMSString("random", randomNumberlist());
      }
   }

   @Override
   public final void paint(mGraphics var1) {
      var1.setColor(0);
      var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
      var1.drawImage(LoginScr.h, GameCanvas.ac - LoginScr.h.getWidth() / 2, this.o + 10 - LoginScr.h.getHeight() / 2, 0);
      if (!GameCanvas.g && GameCanvas.af.b == -1) {
         GameCanvas.af.b = 0;
      }

      int var2 = this.o + 50;

      for (int var3 = 0; var3 < q.length; var3++) {
         var1.setColor(Paint.c);
         var1.fillRect(this.n + 10, var2 + var3 * 35, this.l - 20, 28);
         Paint.paintFrameBorder(this.n + 10, var2 + var3 * 35, this.l - 20, 28, var1);
         if (var3 == this.p) {
            var1.setColor(Paint.b);
            var1.fillRect(this.n + 10, var2 + var3 * 35, this.l - 20, 28);
            Paint.paintFrameBorder(this.n + 10, var2 + var3 * 35, this.l - 20, 28, var1);
         }

         if (var3 < q.length) {
            if (h.equals("") && j.equals("")) {
               if (var3 == 2) {
                  String var6 = GameMidlet.l[RMS.loadRMSInt("indServer")];
                  mFont.e.drawString(var1, q[var3] + var6, this.n + this.l / 2, var2 + var3 * 35 + 8, 2);
               } else {
                  mFont.e.drawString(var1, q[var3], this.n + this.l / 2, var2 + var3 * 35 + 8, 2);
               }
            } else if (var3 == 0) {
               mFont.e
                  .drawString(
                     var1, q[var3] + (!j.equals("") ? ": " + j : (h.startsWith("tmpusr") ? "" : ": " + h)), this.n + this.l / 2, var2 + var3 * 35 + 8, 2
                  );
            } else if (var3 == 3) {
               String var4 = GameMidlet.l[RMS.loadRMSInt("indServer")];
               mFont.e.drawString(var1, q[var3] + var4, this.n + this.l / 2, var2 + var3 * 35 + 8, 2);
            } else {
               mFont.e.drawString(var1, q[var3], this.n + this.l / 2, var2 + var3 * 35 + 8, 2);
            }
         }
      }

      if (Code.onoffOnEnabled && Code.onoffArmed && Code.onoffOnTimes.length > 0 && GameCanvas.aj == null) {
         Calendar var5 = Calendar.getInstance();
         var5.setTimeZone(TimeZone.getTimeZone("GMT+7"));
         String var7 = pad2(var5.get(11)) + ":" + pad2(var5.get(12)) + ":" + pad2(var5.get(13));
         mFont.j.drawString(var1, "Auto Login: " + Code.onoffNextOnStr(), 5, 5, 0, mFont.k);
         mFont.j.drawString(var1, "Bây giờ là: " + var7, 5, 17, 0, mFont.k);
      }

      if (GameCanvas.aj == null) {
         Paint.paintCmdBar(var1, super.a, super.b, super.c);
      }

      super.paint(var1);
   }

   @Override
   public final void loadSplashScr() {
      if (h.equals("") && j.equals("")) {
         if (this.p > -1 && this.p < w[0].length) {
            super.b = w[0][this.p];
         }
      } else if (this.p > -1 && this.p < w[1].length) {
         super.b = w[1][this.p];
      }

      if (++GameScr.p > GameCanvas.aa * 3 + 100) {
         GameScr.p = 100;
      }

      super.loadSplashScr();
      if (Code.onoffOnEnabled && Code.onoffOnTimes.length > 0 && Code.mode != null) {
         if (!Code.onoffArmed) {
            Code.onoffArmed = true;
            Code.onoffOnDays = Code.onoffSnapshot(Code.onoffOnTimes);
         }

         Calendar var1 = Calendar.getInstance();
         var1.setTimeZone(TimeZone.getTimeZone("GMT+7"));
         int var2 = var1.get(5);
         int var3 = var1.get(11) * 60 + var1.get(12);

         for (int var4 = 0; var4 < Code.onoffOnTimes.length; var4++) {
            if (Code.onoffOnDays[var4] != var2 && var3 >= Code.onoffOnTimes[var4]) {
               Code.onoffOnDays[var4] = var2;
               if (!Code.onoffOffEnabled || !Code.onoffContains(Code.onoffOffTimes, Code.onoffOnTimes[var4])) {
                  Code.onoffArmed = false;
                  Relogin.scheduledOff = false;
                  Relogin.userCancelled = false;
                  Relogin.start();
                  break;
               }
            }
         }
      } else if (Code.onoffArmed) {
         Code.onoffArmed = false;
      }

      AutoAccLogin.tryLogin(this);
   }

   @Override
   public final void updateKey() {
      if (GameCanvas.n[2] || GameCanvas.n[4]) {
         this.p--;
         if (this.p < 0) {
            this.p = q.length - 1;
         }
      } else if (GameCanvas.n[8] || GameCanvas.n[6]) {
         this.p++;
         if (this.p > q.length - 1) {
            this.p = 0;
         }
      }

      if (GameCanvas.r && GameCanvas.isPointerHoldIn(this.n + 10, this.o + 45, this.l - 10, 170)) {
         if (GameCanvas.q) {
            this.p = (GameCanvas.t - (this.o + 45)) / 35;
         }

         if (h.equals("") && j.equals("")) {
            if (this.p > -1 && this.p < w[0].length) {
               w[0][this.p].performAction();
            }
         } else if (this.p > -1 && this.p < w[1].length) {
            w[1][this.p].performAction();
         }
      }

      super.updateKey();
      GameCanvas.clearKeyPressed();
   }

   private void loadIndexServer() {
      if (!Session_ME.gI().f) {
         GameCanvas.keyPress(5);
      }

      GameCanvas.readEfect();
   }

   public static boolean isVirtualAcc() {
      return h != null && (h.startsWith("tmpusr") || h.equals(""));
   }

   public static String randomNumberlist() {
      String var0 = "";

      for (int var1 = 0; var1 < 12; var1++) {
         String var2 = Integer.toString(Res.random(0, 9));
         var0 = var0 + var2;
      }

      return var0;
   }

   @Override
   public final void perform(int var1, Object var2) {
      if (var1 >= 20000) {
         if (Session_ME.gI().isConnected()) {
            Session_ME.gI().close();
         }

         int var3 = var1 - 20000;
         GameCanvas.af.a = false;
         GameMidlet.d = GameMidlet.m[var3];
         GameMidlet.c = GameMidlet.n[var3];
         GameMidlet.h = GameMidlet.o[var3];
         RMS.saveRMSInt("indServer", var3);
         GameCanvas.af.b = var3;
      } else {
         switch (var1) {
            case 1000:
               if (isVirtualAcc() && !h.equals("")) {
                  GameCanvas.startYesNoDlg(
                     TextGame.sb, new Command1(TextGame.sd, this, 10001, null), new Command1(TextGame.bu, GameCanvas.instance, 8882, null)
                  );
                  return;
               }

               this.loadIndexServer();
               Service.gI().login("-1", "12345", "2.5.1");
               return;
            case 1001:
               if (isVirtualAcc() && !h.equals("") && j.equals("")) {
                  GameCanvas.startYesNoDlg(
                     TextGame.sb, new Command1(TextGame.sg, this, 10004, null), new Command1(TextGame.bu, GameCanvas.instance, 8882, null)
                  );
                  return;
               }

               GameCanvas.ah.update();
               return;
            case 1002:
               SelectServerScr var6 = this;
               MyVector var4 = new MyVector();

               for (int var5 = 0; var5 < GameMidlet.l.length; var5++) {
                  var4.addElement(new Command1(GameMidlet.l[var5], var6, var5 + 20000, null));
               }

               GameCanvas.af.startAt(var4);
               if (RMS.loadRMSInt("indServer") != -1 && !GameCanvas.g) {
                  GameCanvas.af.b = GameMidlet.q[RMS.loadRMSInt("indServer")];
               }

               return;
            case 1003:
               Relogin.userCancelled = false;
               this.loadIndexServer();
               if (!j.equals("")) {
                  h = j;
                  i = k;
                  j = "";
                  k = "";
                  RMS.saveRMSString("acc", h);
                  RMS.saveRMSString("pass", i);
               }

               Log.login("[LOGIN] tay acc=\"" + h + "\" ver=" + "2.5.1" + " connected=" + Session_ME.gI().isConnected());
               Service.gI().login(h, i, "2.5.1");
               return;
            case 10001:
               Relogin.userCancelled = false;
               this.loadIndexServer();
               Service.gI().login("-1", "12345", "2.5.1");
               if (!j.equals("")) {
                  h = j;
                  i = k;
                  j = "";
                  k = "";
                  RMS.saveRMSString("acc", h);
                  RMS.saveRMSString("pass", i);
                  return;
               }
            default:
               return;
            case 10004:
               GameCanvas.aj = null;
               GameCanvas.ah.update();
         }
      }
   }

   private static String pad2(int var0) {
      return var0 < 10 ? "0" + var0 : "" + var0;
   }

   static {
      if (h == null) {
         h = "";
      }

      if (i == null) {
         i = "";
      }
   }
}
