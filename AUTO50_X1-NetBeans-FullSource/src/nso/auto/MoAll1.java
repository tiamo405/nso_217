package nso.auto;

import nso.app.GameCanvas;
import nso.model.Item;
import nso.protocol.Service;
import nso.screen.GameScr;

public class MoAll1 implements Runnable {
   int count = 0;
   Item item;
   private long time;

   public MoAll1(Item var1) {
      this.item = var1;
   }

   @Override
   public void run() {
      while (this.count < AutoMenu.solgmoall && GameCanvas.currentScreen instanceof GameScr && Code.solg_hanhtrang() > 0) {
         if (System.currentTimeMillis() - this.time >= AutoMenu.speedAll) {
            Service.gI().useItem(this.item.indexUI);
            this.count++;
            AutoUtil.sleep(AutoMenu.speedAll);
            this.time = System.currentTimeMillis();
         }
      }
   }
}
