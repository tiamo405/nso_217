package nso.auto;

import nso.app.GameCanvas;
import nso.model.Item;
import nso.protocol.Service;
import nso.screen.GameScr;

public class Open_All implements Runnable {
   private Item a;
   private long time;

   Open_All(Item var1) {
      this.a = var1;
   }

   @Override
   public final void run() {
      try {
         int var1 = 0;

         do {
            if (!(GameCanvas.currentScreen instanceof GameScr)) {
               return;
            }

            if (System.currentTimeMillis() - this.time >= AutoMenu.speedAll) {
               Service.gI().useItem(this.a.indexUI);
               Thread.sleep(AutoMenu.speedAll);
               this.time = System.currentTimeMillis();
               if (++var1 >= this.a.quantity) {
                  break;
               }
            }
         } while (Code.solg_hanhtrang() > 0);
      } catch (InterruptedException var2) {
      }
   }
}
