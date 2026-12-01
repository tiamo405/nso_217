package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.model.TaskOrder;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.world.TileMap;

final class TaskTaThu50 {
   private static final int NPC = 25;
   static final int MENU_TA_THU = 2;
   private static final int OPT_NHAN = 0;
   private static final int OPT_NOP = 2;
   private static final int LENH_TA_THU = 268;
   private static final long NGHI_SAU_LENH_MS = 60000L;
   private static final long NGHI_HET_LUOT_MS = 3600000L;
   private long npcAt = 0L;
   private long nghiToi = 0L;
   private int xinFail = 0;
   private boolean ptDaKhoa = false;
   private boolean ptCu = false;

   void resetAfterLogin() {
      this.npcAt = 0L;
      this.xinFail = 0;
   }

   boolean dangKhoaKhu() {
      TaskOrder var1 = Char.get_nvhn(1);
      return var1 != null && var1.b < var1.c && TileMap.mapID == var1.g;
   }

   void khoaParty() {
      if (!this.ptDaKhoa) {
         this.ptDaKhoa = true;
         this.ptCu = Code.autoPtOn;
         Code.autoPtOn = false;
         AS50Log.evt("TATHU_KHOA_NHOM", "tam tat Code.autoPtOn de xin order (server doi solo), luu lai gia tri cu = " + this.ptCu);
      }
   }

   void traQuyenParty() {
      if (this.ptDaKhoa) {
         this.ptDaKhoa = false;
         Code.autoPtOn = this.ptCu;
         AS50Log.evt("TATHU_TRA_NHOM", "tra Code.autoPtOn ve gia tri cu = " + this.ptCu);
      }
   }

   boolean dangKhoaParty() {
      return this.ptDaKhoa;
   }

   void traQuyenPartyNeuHetCuaSo(Char var1) {
      if (this.ptDaKhoa) {
         boolean var2 = var1.ctaskId == 30 && var1.ca != null && var1.ca.a == 2 && Char.get_nvhn(1) == null && System.currentTimeMillis() >= this.nghiToi;
         if (!var2) {
            this.traQuyenParty();
         }
      }
   }

   private static int mapTruong(Char var0) {
      int var1 = var0.nClass == null ? 0 : var0.nClass.a;
      if (var1 != 3 && var1 != 4) {
         return var1 != 5 && var1 != 6 ? 1 : 27;
      } else {
         return 72;
      }
   }

   void tick(AutoNv var1, Char var2) {
      long var3 = System.currentTimeMillis();
      TaskOrder var5 = Char.get_nvhn(1);
      if (var5 != null) {
         this.xinFail = 0;
         this.traQuyenParty();
         if (var5.b < var5.c) {
            if (TileMap.mapID != var5.g) {
               AS50Log.pha(
                  "T30_TATHU_DI_MAP", "order mob=" + var5.f + " map=" + var5.g + " khu can %5=0 (dang map " + TileMap.mapID + " khu " + TileMap.zoneID + ")"
               );
               var1.remap(var5.g, khuTaThu(), -1, -1);
            } else if (TileMap.zoneID % 5 != 0) {
               AS50Log.pha("T30_TATHU_DOI_KHU", "khu " + TileMap.zoneID + " khong chia het 5 -> sang khu " + khuTaThu());
               var1.remap(var5.g, khuTaThu(), -1, -1);
            } else {
               AS50Log.pha("T30_TATHU_DANH", "mob=" + var5.f + " " + var5.b + "/" + var5.c + " khu " + TileMap.zoneID);
               var1.danhMobTaThu(var5.f);
            }
         } else {
            int var8 = mapTruong(var2);
            if (!TileMap.isTruong(TileMap.mapID)) {
               var1.remap(var8, -2, -1, -1);
            } else if (var3 - this.npcAt < 2000L) {
               AutoUtil.sleep(200L);
            } else if (Code.solg_hanhtrang() < 1) {
               var1.donTuiChoNhiemVu(var2, 1);
            } else if (var1.syncFi()) {
               this.npcAt = var3;
               AS50Log.pha("T30_TATHU_NOP", "order " + var5.b + "/" + var5.c + " -> nop o NPC 25");
               AS50Log.pkt("menu", "npc=25 group=" + var1.nhomTaThu() + " opt=" + 2 + " (nop ta thu; opt 1 la HUY, tuyet doi khong gui)");
               AutoNv.bamNpc(25, var1.nhomTaThu(), 2);
               AutoSignal.waitNpcEffect();
            }
         }
      } else if (var3 < this.nghiToi) {
         this.traQuyenParty();
         AS50Log.pha("T30_TATHU_CHO", "con " + (this.nghiToi - var3) / 1000L + "s moi xin lai -> cay cho");
         var1.cayChoNhiemVuNgay(var2);
      } else {
         this.khoaParty();
         if (GameScr.vParty.size() > 0) {
            AS50Log.pha("T30_TATHU_ROI_NHOM", "con " + GameScr.vParty.size() + " nguoi trong nhom, server doi solo");
            AS50Log.pkt("outParty", "roi nhom de xin order ta thu");
            Service.gI().outParty();
            AutoUtil.sleep(1000L);
         } else {
            int var6 = mapTruong(var2);
            if (!TileMap.isTruong(TileMap.mapID)) {
               var1.remap(var6, -2, -1, -1);
            } else if (var3 - this.npcAt < 5000L) {
               AutoUtil.sleep(200L);
            } else if (var1.syncFi()) {
               this.npcAt = var3;
               if (++this.xinFail > 3) {
                  this.xinFail = 0;
                  Item var7;
                  if ((var7 = Code.get_item(268)) != null) {
                     AS50Log.pkt("useItem", "Ta thu lenh 268 slot=" + var7.indexUI + " (xin 3 lan khong ra order) -> nghi 1 phut roi thu lai");
                     Service.gI().useItem(var7.indexUI);
                     this.nghiToi = var3 + 60000L;
                  } else {
                     AS50Log.evt("TATHU_HET_LUOT", "xin 3 lan khong ra order va khong co lenh 268 -> coi nhu het luot, nghi 60 phut");
                     this.nghiToi = var3 + 3600000L;
                  }

                  this.traQuyenParty();
               } else {
                  AS50Log.pha("T30_TATHU_XIN", "chua co order loai 1 -> xin lan " + this.xinFail + "/3");
                  AS50Log.pkt("menu", "npc=25 group=" + var1.nhomTaThu() + " opt=" + 0 + " (xin ta thu; opt 1 la HUY, tuyet doi khong gui)");
                  AutoNv.bamNpc(25, var1.nhomTaThu(), 0);
                  AutoSignal.waitNpcEffect();
               }
            }
         }
      }
   }

   private static int khuTaThu() {
      return TileMap.zoneID % 5 == 0 ? TileMap.zoneID : 5;
   }
}
