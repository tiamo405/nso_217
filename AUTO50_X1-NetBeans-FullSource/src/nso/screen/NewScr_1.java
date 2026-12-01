package nso.screen;

import nso.app.GameCanvas;
import nso.ui.mScreen;

public class NewScr_1 extends mScreen {
   @Override
   public final void loadSplashScr() {
      GameCanvas.checkTimeUseImg();
      NewScr.gI().update();
   }
}
