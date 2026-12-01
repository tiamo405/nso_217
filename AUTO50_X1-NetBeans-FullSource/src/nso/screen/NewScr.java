package nso.screen;

import java.io.ByteArrayInputStream;
import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.graphics.mGraphics;
import nso.net.Client;
import nso.persistence.RMS;
import nso.ui.Command1;
import nso.ui.mScreen;
import nso.util.MyVector;
import nso.world.TileMap;

public class NewScr extends mScreen {
   private static NewScr b;
   private static String d = null;
   public static MyVector listText = new MyVector();

   public static NewScr gI() {
      LoginScr.h = onOSkill(getByteFromFile("x1/tt.png", 1));
      listText = new MyVector();
      if (b == null) {
         b = new NewScr();
      }

      return b;
   }

   private static byte[] getByteFromFile(String var0, int var1) {
      if (GameMidlet.readFileText(var0) == null) {
         return null;
      } else {
         String[] var2 = GameMidlet.readFileText(var0).split("_nsotien_");
         String[] var3 = var2[var1].split(",");
         byte[] var4 = new byte[var3.length];

         for (int var5 = 0; var5 < var3.length; var5++) {
            if (!var3[var5].equals("")) {
               try {
                  var4[var5] = Byte.parseByte(var3[var5]);
               } catch (Exception var7) {
               }
            }
         }

         return var4;
      }
   }

   private static Image onOSkill(byte[] var0) {
      ByteArrayInputStream var1 = new ByteArrayInputStream(var0);

      try {
         return Image.createImage(var1);
      } catch (Exception var3) {
         return null;
      }
   }

   @Override
   public final void update() {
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
      if (d == null) {
         d = "NsoTien Tv";
      }

      Client.fakeStart();
   }

   @Override
   public final void paint(mGraphics var1) {
      var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
      var1.setClip(0, 0, GameCanvas.aa, GameCanvas.ab + 1);
      var1.setColor(0);
      var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
   }

   public final void show() {
      byte[] var1 = RMS.loadRMS("data_key");
      if (var1 != null) {
         Client.gI.startActive();
      } else {
         GameCanvas.al.showNoCancel("Nhập key kích hoạt", new Command1("OK", GameCanvas.instance, 2042001, null), 0);
         GameCanvas.al.a.setTemplate("");
      }
   }

   @Override
   public final void loadSplashScr() {
      super.loadSplashScr();
   }
}
