package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.protocol.Service;
import nso.screen.GameScr;

public class AutoGiaoDich extends Auto {
   private String ingame;
   private int idvp;
   private long lastmoi;
   private static final long INVITE_GAP_MS = 1000L;
   private static final long CONFIRM_DELAY_MS = 1000L;

   public AutoGiaoDich(String var1, int var2) {
      super.reset();
      this.ingame = var1;
      this.idvp = var2;
   }

   public Item[] getItemTrade(int var1, int var2) {
      Item[] var3 = Char.getMyChar().arrItemBag;
      Item[] var4 = new Item[12];
      int var5 = 0;

      for (int var6 = 0; var6 < var3.length; var6++) {
         if (var3[var6] != null && var3[var6].template.id == var2 && !var3[var6].isLock && var1 > 0) {
            var4[var5++] = var3[var6];
            var1--;
         }
      }

      return var4;
   }

   @Override
   protected void auto() {
      if (check_dead(Char.getMyChar())) {
         hoisinh(false);
      } else if (Code.check_item(this.idvp)) {
         Item[] var1 = new Item[12];
         Char var2;
         if ((var2 = AutoUtil.charInMap(this.ingame)) != null) {
            if (Math.abs(var2.cx1 - Char.getMyChar().cx1) > 50 || Math.abs(var2.cy1 - Char.getMyChar().cy1) > 50) {
               Char.move(var2.cx1, var2.cy1);
            } else if (!GameScr.cs && System.currentTimeMillis() - this.lastmoi >= 1000L) {
               Service.gI().tradeInvite(var2.idChar);
               this.lastmoi = System.currentTimeMillis();
            }
         }

         if (GameScr.cs) {
            int var3 = Code.solg_vp(this.idvp) >= 12 ? 12 : Code.solg_vp(this.idvp);
            GameScr.gI().dj = 0;
            var1 = this.getItemTrade(var3, this.idvp);
            GameScr.cc = var1;
            Service.gI().tradeItemLock(0, GameScr.cc);
            GameScr.gI().dh = 1;
            long var4 = System.currentTimeMillis();

            while (System.currentTimeMillis() - var4 < 1000L) {
               AutoUtil.sleep(100L);
               if (!GameScr.cs) {
                  return;
               }
            }

            Service.gI().tradeAccept();
            GameScr.gI().dh = 1;
            var4 = System.currentTimeMillis();

            for (int var6 = 0; var6 < 12; var6++) {
               if (var1[var6] != null) {
                  int var7 = var1[var6].indexUI;
                  Char.getMyChar().arrItemBag[var7] = null;
               }
            }

            while (GameScr.cs) {
               AutoUtil.sleep(200L);
            }
         }
      } else {
         Code.popup_chat("Đã giao dịch hết vp");
         Code.mode = null;
      }
   }

   @Override
   public String toString() {
      return "Auto giao dịch: " + this.idvp + "/" + this.ingame;
   }
}
