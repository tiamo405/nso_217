package nso.auto;

import nso.model.Char;
import nso.model.TaskOrder;
import nso.world.TileMap;

final class TaskAuto50 {
   private static final int NPC = 25;
   static final int MENU_NGAY = 1;
   private static final int OPT_NHAN = 0;
   private static final int OPT_NOP = 2;
   private static final int OPT_DI_LAM = 3;
   private static final String TEXT_HET_LUOT = "Hôm nay con đã làm hết nhiệm vụ ta giao. Hãy quay lại vào ngày hôm sau.";
   private static final String TEXT_LAN_THU = "Đây là lần nhận nhiệm vụ thứ ";
   private static final String TEXT_TOI_DA = " trong ngày hôm nay. Mỗi ngày được nhận tối đa 20 lần con nhé.";
   private static final long CUA_SO_TEXT_MS = 6000L;
   private static final long NGHI_HET_LUOT_MS = 3600000L;
   private long yeuCauAt = 0L;
   private long npcAt = 0L;
   private long nghiToi = 0L;
   private int luot = 0;
   private boolean hetLuot = false;

   void reset() {
      this.yeuCauAt = 0L;
      this.npcAt = 0L;
      this.nghiToi = 0L;
      this.luot = 0;
      this.hetLuot = false;
   }

   void resetAfterLogin() {
      this.yeuCauAt = 0L;
      this.npcAt = 0L;
   }

   void onServerText(String var1) {
      if (var1 != null && System.currentTimeMillis() - this.yeuCauAt <= 6000L) {
         AS50Log.evt("NVNGAY_TEXT", "nhan text NPC 25 trong cua so 6000ms: " + var1);
         if (var1.equals("Hôm nay con đã làm hết nhiệm vụ ta giao. Hãy quay lại vào ngày hôm sau.")) {
            this.hetLuot = true;
            this.nghiToi = System.currentTimeMillis() + 3600000L;
            AS50Log.evt("NVNGAY_HET_LUOT", "server bao het luot -> cay cho, thu lai sau 60 phut");
            AutoSignal.signalNpcQuest();
         } else {
            int var2 = var1.indexOf("Đây là lần nhận nhiệm vụ thứ ");
            int var3 = var1.indexOf(" trong ngày hôm nay. Mỗi ngày được nhận tối đa 20 lần con nhé.");
            if (var2 >= 0 && var3 > var2) {
               try {
                  int var4 = this.luot;
                  this.luot = Integer.parseInt(var1.substring(var2 + "Đây là lần nhận nhiệm vụ thứ ".length(), var3).trim());
                  this.hetLuot = false;
                  AS50Log.evt("NVNGAY_LUOT", var4 + " -> " + this.luot + "/20");
               } catch (NumberFormatException var5) {
               }
            }
         }
      }
   }

   static int mapTruong(Char var0) {
      int var1 = var0.nClass == null ? 0 : var0.nClass.a;
      if (var1 != 3 && var1 != 4) {
         return var1 != 5 && var1 != 6 ? 1 : 27;
      } else {
         return 72;
      }
   }

   void tick(AutoNv var1, Char var2) {
      long var3 = System.currentTimeMillis();
      TaskOrder var5 = Char.get_nvhn(0);
      if (var5 == null && this.hetLuot && var3 < this.nghiToi) {
         AS50Log.pha("T30_NVNGAY_CHO", "het luot, con " + (this.nghiToi - var3) / 1000L + "s moi thu lai -> cay cho");
         var1.cayChoNhiemVuNgay(var2);
      } else {
         if (var5 == null && var3 >= this.nghiToi) {
            this.hetLuot = false;
         }

         if (var5 == null || var5.b >= var5.c) {
            int var6 = mapTruong(var2);
            if (TileMap.mapID == var6 || TileMap.isTruong(TileMap.mapID)) {
               if (var3 - this.npcAt < 2000L) {
                  AutoUtil.sleep(200L);
               } else if (var1.syncFi()) {
                  if (var5 != null) {
                     if (Code.solg_hanhtrang() < 1) {
                        var1.donTuiChoNhiemVu(var2, 1);
                     } else {
                        this.npcAt = var3;
                        this.yeuCauAt = var3;
                        AS50Log.pha("T30_NVNGAY_NOP", "order " + var5.b + "/" + var5.c + " -> nop o NPC 25");
                        AS50Log.pkt("menu", "npc=25 group=" + var1.nhomNvNgay() + " opt=" + 2 + " (nop NV ngay)");
                        Code.popup_chat("Hoàn thành nhiệm vụ ngày " + this.luot + "/20");
                        AutoNv.bamNpc(25, var1.nhomNvNgay(), 2);
                        AutoSignal.waitNpcQuest();
                     }
                  } else if (Code.solg_hanhtrang() < 1) {
                     var1.donTuiChoNhiemVu(var2, 1);
                  } else {
                     this.npcAt = var3;
                     this.yeuCauAt = var3;
                     AS50Log.pha("T30_NVNGAY_NHAN", "chua co order loai 0 -> xin luot " + (this.luot + 1) + "/20");
                     AS50Log.pkt("menu", "npc=25 group=" + var1.nhomNvNgay() + " opt=" + 0 + " (nhan NV ngay)");
                     Code.popup_chat("Nhận nhiệm vụ ngày " + (this.luot + 1) + "/20");
                     AutoNv.bamNpc(25, var1.nhomNvNgay(), 0);
                     AutoSignal.waitNpcQuest();
                  }
               }
            } else if (var5 != null && SettingNv.tuSatOn && var1.coTheNgat(var2) && !TileMap.isLang(TileMap.mapID)) {
               AS50Log.pha(
                  "T30_NVNGAY_TU_SAT", "xong order " + var5.b + "/" + var5.c + " o map " + TileMap.mapID + " -> tu sat ve truong cho nhanh (y ban goc)"
               );
               Auto.tusat_vdmq();
            } else {
               var1.remap(var6, -2, -1, -1);
            }
         } else if (TileMap.mapID == var5.g) {
            AS50Log.pha("T30_NVNGAY_DANH", "order mob=" + var5.f + " map=" + var5.g + " " + var5.b + "/" + var5.c);
            var1.danhMobNhiemVuNgay(var5.f);
         } else if (!TileMap.isTruong(TileMap.mapID)) {
            var1.remap(mapTruong(var2), -2, -1, -1);
         } else {
            if (var3 - this.npcAt >= 2000L) {
               if (!var1.syncFi()) {
                  return;
               }

               this.npcAt = var3;
               AS50Log.pha("T30_NVNGAY_DI_LAM", "order mob=" + var5.f + " map=" + var5.g + ", dang o map " + TileMap.mapID + " -> nho NPC 25 dua di");
               AS50Log.pkt("menu", "npc=25 group=" + var1.nhomNvNgay() + " opt=" + 3 + " (di lam NV ngay)");
               Code.popup_chat("Đi làm nhiệm vụ ngày " + this.luot + "/20");
               var1.henChonKhu(var5.g);
               AutoNv.bamNpc(25, var1.nhomNvNgay(), 3);
               AutoSignal.waitNpcEffect();
               TileMap.waitMapLoad();
            }
         }
      }
   }
}
