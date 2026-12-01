package nso.auto;

import nso.protocol.Service;
import nso.screen.GameScr;

public class AutoLatHinh implements Runnable {
   public final int count;

   public AutoLatHinh(int var1) {
      this.count = var1;
   }

   @Override
   public void run() {
      for (int var1 = 0; var1 < this.count; var1++) {
         GameScr.npc_b(30, 0, 0);
         GameScr.indexSelect = 0;
         Service.gI().selectCard();

         try {
            Thread.sleep(Code.speedLh);
         } catch (InterruptedException var3) {
            var3.printStackTrace();
         }

         if (var1 > Code.countLh) {
            break;
         }
      }
   }
}
