package nso;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;
import nso.app.GameCanvas;
import nso.auto.AutoUtil;
import nso.auto.Code;
import nso.license.LicenseGuard;
import nso.net.Session_ME;
import nso.persistence.RMS;
import nso.protocol.Controller;
import nso.screen.SelectServerScr;
import nso.screen.SplashScr;
import nso.ui.MotherCanvas;
import nso.util.Log;

public class GameMidlet extends MIDlet {
   public static final String CLIENT_VERSION = "2.5.1";
   public static byte a = 1;
   public static int c = 14444;
   public static String d = "";
   public static GameMidlet g;
   public static byte h = 0;
   public static String[] l;
   public static String[] m;
   public static short[] n;
   public static byte[] o;
   public static int[] q;

   public GameMidlet() {
      LicenseGuard.resetForLaunch();
      AutoUtil.initLog();
      MotherCanvas.a = new MotherCanvas();
      Session_ME.gI().setHandler(Controller.gI());
      g = this;
      new GameCanvas();
      SplashScr.splashScrStat = 0;
      SplashScr.licenseError = null;
      SplashScr.licenseRetry = 0;
      GameCanvas.currentScreen = new SplashScr();
   }

   protected void destroyApp(boolean var1) {
      if (g == this) {
         LicenseGuard.resetForLaunch();
      }
   }

   protected void pauseApp() {
   }

   protected void startApp() {
      if (Log.ON) {
         Log.boot();
      }

      Log.bootTask1011();
      Display.getDisplay(this).setCurrent(MotherCanvas.a);
      if (!GameCanvas.m) {
         LicenseGuard.init();
      }
   }

   public static void showLicenseError(String var0) {
      if (var0 == null || !var0.startsWith("E40") && !var0.startsWith("E53")) {
         try {
            SplashScr.licenseError = var0 != null && var0.length() != 0 ? var0 : "E00";
            if (MotherCanvas.a != null) {
               MotherCanvas.a.repaint();
               MotherCanvas.a.serviceRepaints();
            }
         } catch (Throwable var2) {
         }
      }
   }

   public static void showLicenseRetry(int var0) {
      try {
         SplashScr.licenseRetry = var0;
         if (MotherCanvas.a != null) {
            MotherCanvas.a.repaint();
            MotherCanvas.a.serviceRepaints();
         }
      } catch (Throwable var2) {
      }
   }

   public static void onLicenseActive() {
      LicenseGuard var0 = LicenseGuard.instance;
      if (var0 != null && var0.state == 3 && var0.isValidForConnect()) {
         if (!GameCanvas.m) {
            GameCanvas.gI().checkTimeUseData();
         }

         Code.batBuffCanh();
      } else {
         Log.license("E43_CALLBACK_REJECTED");
      }
   }

   public static void openUrlAndExit(String var0) {
      if (!var0.equals("")) {
         try {
            g.platformRequest(var0);
            g.notifyDestroyed();
         } catch (Exception var2) {
            var2.printStackTrace();
         }
      }
   }

   public static String readFileText(String var0) {
      InputStream var1 = "".getClass().getResourceAsStream("/" + var0);

      String var2;
      try {
         byte[] var3 = new byte[var1.available()];
         var1.read(var3);
         var2 = new String(var3, "UTF-8");
      } catch (Exception var4) {
         var2 = "";
      }

      return var2;
   }

   public static void saveIP() {
      ByteArrayOutputStream var0 = new ByteArrayOutputStream();
      DataOutputStream var1 = new DataOutputStream(var0);

      try {
         var1.writeByte(l.length);

         for (int var2 = 0; var2 < l.length; var2++) {
            var1.writeUTF(l[var2]);
            var1.writeUTF(m[var2]);
            var1.writeShort(n[var2]);
            var1.writeByte(o[var2]);
            var1.writeInt(q[var2]);
         }

         RMS.saveRMS("NJlink", var0.toByteArray());
         var1.close();
         SelectServerScr.loadIP();
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
