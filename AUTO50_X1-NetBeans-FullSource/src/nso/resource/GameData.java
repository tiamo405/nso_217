package nso.resource;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.graphics.ImageIcon;
import nso.net.Session_ME;
import nso.persistence.RMS;
import nso.protocol.Controller;
import nso.protocol.Service;
import nso.util.mHashtable;

public final class GameData {
   public static mHashtable b = new mHashtable();
   public static mHashtable c = new mHashtable();

   public static ImageIcon getImgIcon(short var0) {
      try {
         ImageIcon var1;
         if ((var1 = (ImageIcon)b.conskey(String.valueOf((int)var0))) == null || var1 != null && var1.a == null) {
            if (var1 == null) {
               var1 = new ImageIcon();
               b.put(String.valueOf((int)var0), var1);
            }

            var1.a = Controller.createImage(RMS.loadRMS("effect " + var0));
            if (var1.a == null && System.currentTimeMillis() / 1000L - var1.b > 10L) {
               var1.b = (int)(System.currentTimeMillis() / 1000L);
               if (var0 >= 0) {
                  var1.a = GameCanvas.loadImage("/eff_auto/" + var0 + ".png");
               }

               if (var1.a == null && Session_ME.gI().isConnected()) {
                  Service.gI().doGetImgIcon(var0);
                  var1.b = (int)(System.currentTimeMillis() / 1000L);
               }

               System.currentTimeMillis();
            }
         } else {
            System.currentTimeMillis();
         }

         return var1;
      } catch (Exception var2) {
         return null;
      }
   }

   public static void setImgIcon(short var0, byte[] var1) {
      try {
         ImageIcon var2;
         if ((var2 = (ImageIcon)b.conskey(String.valueOf((int)var0))) == null) {
            var2 = new ImageIcon();
         }

         b.put(String.valueOf((int)var0), var2);
         if (var1.length > 0) {
            var2.a = Image.createImage(var1, 0, var1.length);
         } else {
            var2.b = (int)(System.currentTimeMillis() / 1000L);
         }

         System.currentTimeMillis();
      } catch (Exception var3) {
      }
   }
}
