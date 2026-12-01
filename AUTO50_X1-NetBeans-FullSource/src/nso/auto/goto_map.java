package nso.auto;

import nso.app.GameCanvas;
import nso.net.Session_ME;
import nso.screen.GameScr;
import nso.world.TileMap;

public class goto_map implements Runnable {
   private final int a;

   public goto_map(int var1) {
      this.a = var1;
   }

   @Override
   public final void run() {
      try {
         TileMap.goMap(this.a);
      } catch (Exception var2) {
         var2.printStackTrace();
      }

      System.gc();
      if (Session_ME.gI().f) {
         GameScr.gI().update();
      }

      GameCanvas.readPart();
      GameCanvas.f = false;
   }
}
