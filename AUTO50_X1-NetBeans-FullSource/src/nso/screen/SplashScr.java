package nso.screen;

import nso.app.GameCanvas;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.ui.mScreen;

public final class SplashScr extends mScreen {
   public static int splashScrStat;
   private static final String LOADING = "Đang mở game";
   public static volatile String licenseError;
   public static volatile int licenseRetry;

   @Override
   public final void loadSplashScr() {
      GameCanvas.checkTimeUseImg();
      NewScr.gI().update();
   }

   @Override
   public final void paint(mGraphics var1) {
      var1.setColor(0);
      var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
      mFont.d.drawString(var1, "Tải phiên bản tại: nsotien.com", GameCanvas.ac, GameCanvas.ad - 12, 2);
      String var2 = licenseError;
      if (var2 != null) {
         if (var2.startsWith("E30")) {
            mFont.e.drawString(var1, "Không đọc được mã thiết bị.", GameCanvas.ac, GameCanvas.ad + 6, 2);
            mFont.d.drawString(var1, "Chụp màn hình này gửi hỗ trợ giúp.", GameCanvas.ac, GameCanvas.ad + 20, 2);
         } else if (var2.startsWith("E41")) {
            mFont.e.drawString(var1, "Phiên bản đã cũ.", GameCanvas.ac, GameCanvas.ad + 6, 2);
            mFont.d.drawString(var1, "Tải bản mới tại nsotien.com giúp.", GameCanvas.ac, GameCanvas.ad + 20, 2);
         } else {
            mFont.e.drawString(var1, "Không kết nối được máy chủ.", GameCanvas.ac, GameCanvas.ad + 6, 2);
            mFont.d.drawString(var1, "Kiểm tra mạng rồi mở lại giúp.", GameCanvas.ac, GameCanvas.ad + 20, 2);
         }

         mFont.d.drawString(var1, "Mã hỗ trợ: " + var2, GameCanvas.ac, GameCanvas.ad + 34, 2);
      } else {
         int var3 = licenseRetry;
         if (var3 > 0) {
            mFont.e.drawString(var1, "Đang kết nối lại, lần " + var3, GameCanvas.ac, GameCanvas.ad + 6, 2);
            mFont.d.drawString(var1, "Mạng chậm hoặc máy chủ bận, chờ một lát.", GameCanvas.ac, GameCanvas.ad + 20, 2);
         } else {
            int var4 = GameCanvas.ac - (mFont.e.setColor("Đang mở game...") >> 1);
            mFont.e.drawString(var1, "Đang mở game" + dots(), var4, GameCanvas.ad + 6, 0);
         }
      }
   }

   private static String dots() {
      switch ((int)(System.currentTimeMillis() / 400L % 4L)) {
         case 1:
            return ".";
         case 2:
            return "..";
         case 3:
            return "...";
         default:
            return "";
      }
   }
}
