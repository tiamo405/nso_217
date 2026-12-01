package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.world.ItemMap;
import nso.world.TileMap;

public final class DapDo50 {
   private static final int[] VK_LV30 = new int[]{0, 96, 116, 101, 111, 106, 121};
   private static final int[][] SET_3X = new int[][]{
      {128, 129, 31}, {176, 176, 32}, {138, 139, 33}, {181, 181, 34}, {148, 149, 35}, {186, 186, 36}, {158, 159, 37}, {191, 191, 38}, {168, 169, 39}
   };
   public static final int UP_DUN78 = 4;
   public static final int UP_CAN_BANG = 8;
   public static final int DA_THUONG_MAX = 7;
   public static final int LUYEN_TIER_MAX = 6;
   private static final int LEVEL_BAT_DAU = 30;
   private static final int[] MAP_THO_REN = new int[]{10, 17, 22, 32, 38, 43, 48};
   private int monChoMacLai = 0;
   private long logAt = 0L;

   void resetAfterLogin() {
      if (this.monChoMacLai != 0) {
         AS50Log.evt("DAPDO_RECONNECT", "giu lai mon cho mac lai id=" + this.monChoMacLai + " de tim lai theo model phien moi");
      }
   }

   static int[] idWanted(Char var0) {
      int[] var1 = new int[10];
      boolean var2 = var0.cgender == 1;

      for (int var3 = 0; var3 < 9; var3++) {
         var1[var3] = var2 ? SET_3X[var3][0] : SET_3X[var3][1];
      }

      var1[9] = VK_LV30[SettingNv.phaiHieuLuc()];
      return var1;
   }

   private static int levelMac(int var0) {
      for (int var1 = 0; var1 < 9; var1++) {
         if (SET_3X[var1][0] == var0 || SET_3X[var1][1] == var0) {
            return SET_3X[var1][2];
         }
      }

      return 30;
   }

   static boolean laWanted(Char var0, int var1) {
      int[] var2 = idWanted(var0);

      for (int var3 = 0; var3 < var2.length; var3++) {
         if (var2[var3] == var1) {
            return true;
         }
      }

      return false;
   }

   static boolean duocBaoVe(Char var0, Item var1) {
      if (var1 != null && var1.template != null) {
         short var2 = var1.template.id;
         byte var3 = var1.template.type;
         if (laWanted(var0, var2)) {
            return true;
         } else if (var2 == 194 && var0.ctaskId <= 2) {
            return true;
         } else {
            int var4 = var0.nClass == null ? 0 : var0.nClass.a;
            if (var4 > 0 && var4 < SettingNv.VUKHI_PHAI.length && var2 == SettingNv.VUKHI_PHAI[var4]) {
               return true;
            } else if (var3 == 26) {
               return true;
            } else if (var3 == 27 || var1.template.b()) {
               return true;
            } else if (var2 == 14 || var2 == 15 || var2 == 19 || var2 == 20) {
               return true;
            } else if (var2 == 215 || var2 == 229) {
               return true;
            } else if (var2 >= 222 && var2 <= 228) {
               return true;
            } else {
               Item var5 = vuKhiDangMac(var0);
               return var5 != null && var5.template.id == var2;
            }
         }
      } else {
         return false;
      }
   }

   static Item vuKhiDangMac(Char var0) {
      return var0.arrItemBody != null && var0.arrItemBody.length > 1 ? var0.arrItemBody[1] : null;
   }

   public static boolean vuKhiDuVaoDun(Char var0) {
      Item var1 = vuKhiDangMac(var0);
      return var1 != null && var1.upgrade >= 4;
   }

   static Item trenNguoi(Char var0, int var1) {
      if (var0.arrItemBody == null) {
         return null;
      } else {
         for (int var2 = 0; var2 < var0.arrItemBody.length; var2++) {
            Item var3;
            if ((var3 = var0.arrItemBody[var2]) != null && var3.template != null && var3.template.id == var1) {
               return var3;
            }
         }

         return null;
      }
   }

   private static int trongSoCan(Item var0) {
      if (var0.isTypeClothe()) {
         return GameScr.cy[var0.upgrade] / 2;
      } else if (var0.isTypeAdorn()) {
         return GameScr.cz[var0.upgrade] / 2;
      } else {
         return var0.isTypeStack() ? GameScr.da[var0.upgrade] / 2 : 0;
      }
   }

   private static int yenCan(Item var0) {
      if (var0.isTypeClothe()) {
         return GameScr.dc[var0.upgrade];
      } else if (var0.isTypeAdorn()) {
         return GameScr.dd[var0.upgrade];
      } else {
         return var0.isTypeStack() ? GameScr.de[var0.upgrade] : 0;
      }
   }

   static int tongTrongSoDa(Char var0, int var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.arrItemBag.length; var3++) {
         Item var4;
         if ((var4 = var0.arrItemBag[var3]) != null && var4.template.type == 26 && var4.template.id <= var1 && var4.template.id < GameScr.cx.length) {
            var2 += GameScr.cx[var4.template.id];
         }
      }

      return var2;
   }

   private static int demDaTier(Char var0, int var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.arrItemBag.length; var3++) {
         Item var4;
         if ((var4 = var0.arrItemBag[var3]) != null && var4.template.type == 26 && var4.template.id == var1) {
            var2++;
         }
      }

      return var2;
   }

   static Item daTierThapNhat(Char var0) {
      Item var1 = null;

      for (int var2 = 0; var2 < var0.arrItemBag.length; var2++) {
         Item var3;
         if ((var3 = var0.arrItemBag[var2]) != null && var3.template.type == 26 && (var1 == null || var3.template.id < var1.template.id)) {
            var1 = var3;
         }
      }

      return var1;
   }

   private static boolean conDaTrongTui(Char var0) {
      return daTierThapNhat(var0) != null;
   }

   static int banDaBotKhiDay(Char var0) {
      Item var1 = daTierThapNhat(var0);
      if (var1 == null) {
         return 0;
      } else {
         short var2 = var1.template.id;
         int var3 = 0;

         for (int var4 = 0; var4 < var0.arrItemBag.length; var4++) {
            Item var5;
            if ((var5 = var0.arrItemBag[var4]) != null && var5.template.type == 26 && var5.template.id == var2) {
               Service.gI().saleItemBackground(var5.indexUI, 1);
               var3++;
               AutoUtil.sleep(150L);
            }
         }

         if (var3 > 0) {
            AS50Log.evt("XA_DA", "ban " + var3 + " vien cap" + (var2 + 1) + " (tui day ma khong dap/luyen duoc) -> tui con " + Code.solg_hanhtrang() + " o");
         }

         return var3;
      }
   }

   private static boolean dangTask23(Char var0) {
      return var0.ctaskId == 23;
   }

   private static int mucTieuUp(Char var0) {
      return dangTask23(var0) ? 4 : 8;
   }

   private Item monCanDap(Char var1) {
      int var2 = mucTieuUp(var1);
      if (dangTask23(var1)) {
         Item var7 = vuKhiDangMac(var1);
         return var7 != null && var7.upgrade < var2 && var7.upgrade < var7.getUpMax() ? var7 : null;
      } else {
         int[] var3 = idWanted(var1);
         Item var4 = null;

         for (int var5 = 0; var5 < var3.length; var5++) {
            Item var6;
            if ((var6 = trenNguoi(var1, var3[var5])) != null
               && var6.upgrade < var2
               && var6.upgrade < var6.getUpMax()
               && (var4 == null || var6.upgrade < var4.upgrade)) {
               var4 = var6;
            }
         }

         return var4;
      }
   }

   private boolean coViecDap(Char var1) {
      Item var2;
      if ((var2 = this.monCanDap(var1)) == null) {
         return false;
      } else {
         int var3 = trongSoCan(var2);
         int var4 = yenCan(var2);
         return var3 > 0 && tongTrongSoDa(var1, 7) >= var3 << 1 && (long)var1.yen - (var4 << 1) >= SettingNv.yenGiu;
      }
   }

   private static int tierLuyen(Char var0) {
      for (int var1 = 0; var1 <= 6; var1++) {
         if (demDaTier(var0, var1) >= 4 && GameScr.db != null && var1 + 1 < GameScr.db.length && (long)GameScr.db[var1 + 1] + SettingNv.yenGiu <= var0.yen) {
            return var1;
         }
      }

      return -1;
   }

   private boolean coViecLuyen(Char var1) {
      return tierLuyen(var1) != -1;
   }

   boolean holdsControl() {
      return this.monChoMacLai != 0;
   }

   boolean wantsControl(Char var1) {
      if (var1.cLevel < 30 || !SettingNv.dapDoOn) {
         return false;
      } else {
         return this.monChoMacLai != 0 ? true : Code.solg_hanhtrang() <= 5 && (this.coViecDap(var1) || this.coViecLuyen(var1) || conDaTrongTui(var1));
      }
   }

   private static boolean coThoRen(int var0) {
      for (int var1 = 0; var1 < MAP_THO_REN.length; var1++) {
         if (MAP_THO_REN[var1] == var0) {
            return true;
         }
      }

      return false;
   }

   private boolean macLaiMonVuaDap(Char var1) {
      if (this.monChoMacLai == 0) {
         return false;
      } else if (trenNguoi(var1, this.monChoMacLai) != null) {
         this.monChoMacLai = 0;
         return false;
      } else {
         Item var2;
         if ((var2 = Code.get_item(this.monChoMacLai)) != null) {
            AS50Log.pkt("useItem", "mac lai mon vua dap id=" + this.monChoMacLai + " +" + var2.upgrade + " slot=" + var2.indexUI);
            Service.gI().useItem(var2.indexUI);
            AutoUtil.sleep(500L);
         } else {
            AS50Log.evt("DAPDO_MAT_MON", "id=" + this.monChoMacLai + " khong con o ca tui lan nguoi -> thoi");
            this.monChoMacLai = 0;
         }

         return true;
      }
   }

   boolean dapCoHoi(AutoNv var1, Char var2) {
      if (var2.cLevel < 30 || var2.ctaskId == 12) {
         return false;
      } else if (this.macLaiMonVuaDap(var2)) {
         return true;
      } else if (!SettingNv.dapDoOn) {
         return false;
      } else {
         return !coThoRen(TileMap.mapID) ? false : this.lamMotViec(var1, var2, false);
      }
   }

   boolean tryPreempt(AutoNv var1, Char var2) {
      if (var2.cLevel < 30 || var2.ctaskId == 12) {
         return false;
      } else if (this.macLaiMonVuaDap(var2)) {
         return true;
      } else if (!SettingNv.dapDoOn) {
         return false;
      } else {
         boolean var3 = Code.solg_hanhtrang() <= 5;
         if (coThoRen(TileMap.mapID)) {
            return this.lamMotViec(var1, var2, var3);
         } else if (var3 && (this.coViecDap(var2) || this.coViecLuyen(var2) || conDaTrongTui(var2))) {
            if (TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID)) {
               AS50Log.pha("DAPDO_DI_THO_REN", "map " + TileMap.mapID + " khong co tho ren -> di map 22 (tui con " + Code.solg_hanhtrang() + " o)");
               var1.remap(22, -2, -1, -1);
            } else if (SettingNv.tuSatOn) {
               AS50Log.pha("DAPDO_TU_SAT", "tui con " + Code.solg_hanhtrang() + " o (<=5) va co viec dap/luyen/xa da -> tu sat ve lang");
               Auto.tusat_vdmq();
            } else {
               AS50Log.pha("DAPDO_DI_THO_REN", "tui chat ma tat tu sat -> di map 22");
               var1.remap(22, -2, -1, -1);
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private boolean lamMotViec(AutoNv var1, Char var2, boolean var3) {
      Item var4 = this.monCanDap(var2);
      if (var4 != null && this.coViecDap(var2) && Code.solg_hanhtrang() >= 1) {
         int var5 = trongSoCan(var4);
         short var6 = var4.template.id;
         boolean var7 = trenNguoi(var2, var6) != null;
         AS50Log.pha(
            dangTask23(var2) ? "DAPDO_T23_VUKHI" : "DAPDO_CAN_BANG",
            "muc tieu +"
               + mucTieuUp(var2)
               + " | mon id="
               + var6
               + " +"
               + var4.upgrade
               + " "
               + (var7 ? "dang mac" : "trong tui")
               + " | canTrongSo="
               + var5
               + " coTrongSo(id<="
               + 7
               + ")="
               + tongTrongSoDa(var2, 7)
               + " | canYen="
               + yenCan(var4)
               + " yen="
               + var2.yen
               + " giuLai="
               + SettingNv.yenGiu
         );
         var1.epMotMon(var2, var4, var7, var5, 7);
         if (trenNguoi(var2, var6) == null) {
            this.monChoMacLai = var6;
         }

         return true;
      } else if (this.coViecLuyen(var2)) {
         this.luyenMotLuot(var2);
         return true;
      } else if (var3 && banDaBotKhiDay(var2) != 0) {
         return true;
      } else {
         if (var4 != null) {
            AS50Log.giu(
               "DAPDO: co mon id="
                  + var4.template.id
                  + " +"
                  + var4.upgrade
                  + "/"
                  + mucTieuUp(var2)
                  + " nhung chua du - canTrongSo="
                  + trongSoCan(var4)
                  + " co="
                  + tongTrongSoDa(var2, 7)
                  + " | canYen="
                  + (yenCan(var4) << 1)
                  + " co="
                  + var2.yen
                  + " giuLai="
                  + SettingNv.yenGiu
            );
         }

         return false;
      }
   }

   private void luyenMotLuot(Char var1) {
      int var2 = tierLuyen(var1);
      if (var2 >= 0 && Code.solg_hanhtrang() >= 1) {
         AS50Log.pha("LUYEN_DA", "gop 4 vien tier " + var2 + " -> tier " + (var2 + 1) + " (tran nguon " + 6 + " de khong tao da quy id>=8)");
         AS50Log.pkt("menu", "npc=6 menu=1 opt=0 (mo tab luyen da KHOA, khop goi crystalCollectLock - server ThoRen menu1 opt0)");
         AutoNv.bamNpc(6, 1, 0);
         AutoUtil.sleep(2000L);
         GameScr.bz = new Item[24];
         Item[] var3 = new Item[4];
         int[] var4 = new int[4];
         int var5 = 0;

         for (int var6 = 0; var6 < var1.arrItemBag.length && var5 < 4; var6++) {
            Item var7;
            if ((var7 = var1.arrItemBag[var6]) != null && var7.template.type == 26 && var7.template.id == var2) {
               GameScr.bz[var5] = var7;
               var3[var5] = var7;
               var4[var5] = var7.indexUI;
               var1.arrItemBag[var7.indexUI] = null;
               var5++;
            }
         }

         if (var5 < 4) {
            AS50Log.evt("LUYEN_BO", "chi gom duoc " + var5 + "/4 vien tier " + var2 + " -> tra ve tui");

            for (int var11 = 0; var11 < var5; var11++) {
               var1.arrItemBag[var4[var11]] = var3[var11];
               GameScr.bz[var11] = null;
            }
         } else {
            AS50Log.pkt("crystalCollectLock", "4 vien tier " + var2 + " slot=" + var4[0] + "," + var4[1] + "," + var4[2] + "," + var4[3]);
            Item var10 = GameScr.bz[0];
            Service.gI().crystalCollectLock(GameScr.bz);
            AutoUtil.sleep(2000L);
            Item var12 = GameScr.bz[0];
            boolean var8 = var12 != null && var12 != var10 && var12.template != null && var12.template.id == var2 + 1;
            if (var8) {
               var1.arrItemBag[var12.indexUI] = var12;
               GameScr.bz[0] = null;
            } else {
               for (int var9 = 0; var9 < 4; var9++) {
                  if (var3[var9] != null) {
                     var1.arrItemBag[var4[var9]] = var3[var9];
                  }

                  GameScr.bz[var9] = null;
               }
            }

            AS50Log.evt(
               var8 ? "LUYEN_OK" : "LUYEN_TU_CHOI",
               "4 vien cap"
                  + (var2 + 1)
                  + " -> cap"
                  + (var2 + 2)
                  + " | phi="
                  + (GameScr.db != null && var2 + 1 < GameScr.db.length ? GameScr.db[var2 + 1] : -1)
                  + " yen="
                  + var1.yen
                  + " giuLai="
                  + SettingNv.yenGiu
                  + (var8 ? "" : " -> da TRA 4 vien ve tui, khong mat da")
            );
         }
      } else {
         AS50Log.giu("LUYEN BO: tier=" + var2 + " tui=" + Code.solg_hanhtrang() + " o");
      }
   }

   boolean tryPickupSafe(AutoNv var1, Char var2) {
      if (var2.cLevel >= 30 && var2.ctaskId != 12 && SettingNv.dapDoOn) {
         int[] var3 = idWanted(var2);

         for (int var4 = 0; var4 < var3.length; var4++) {
            Item var5;
            if (var2.cLevel >= levelMac(var3[var4]) && trenNguoi(var2, var3[var4]) == null && (var5 = Code.get_item(var3[var4])) != null) {
               AS50Log.pkt(
                  "useItem",
                  "mac do WANTED id="
                     + var3[var4]
                     + " +"
                     + var5.upgrade
                     + " slot="
                     + var5.indexUI
                     + " (lv mac "
                     + levelMac(var3[var4])
                     + ", dang lv"
                     + var2.cLevel
                     + ")"
               );
               Service.gI().useItem(var5.indexUI);
               AutoUtil.sleep(300L);
               return true;
            }
         }

         if (Code.solg_hanhtrang() <= var1.oCanCo() + 2) {
            return false;
         } else {
            for (int var6 = 0; var6 < var3.length; var6++) {
               if (trenNguoi(var2, var3[var6]) == null && !Code.check_item(var3[var6]) && this.coDuoiDat(var1, var3[var6])) {
                  var1.nhatTheoId(var3[var6]);
                  return true;
               }
            }

            if (dangTask23(var2) && vuKhiDuVaoDun(var2)) {
               AS50Log.giu("DAPDO: task 23 vu khi da +4 -> DUNG nhat them da");
               return false;
            } else {
               int var7;
               if ((var7 = this.daDuoiDat(var1)) >= 0) {
                  AS50Log.evt("NHAT_DA", "da cap" + (var7 + 1) + " (id=" + var7 + ") duoi dat, de danh dap");
                  var1.nhatTheoId(var7);
                  return true;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   private boolean coDuoiDat(AutoNv var1, int var2) {
      for (int var3 = 0; var3 < GameScr.vItemMap.size(); var3++) {
         ItemMap var4;
         if ((var4 = (ItemMap)GameScr.vItemMap.elementAt(var3)) != null
            && !var4.k
            && var4.template != null
            && var4.template.id == var2
            && var1.nhom.doOk(var4.xEnd, var4.yEnd)) {
            return true;
         }
      }

      return false;
   }

   private int daDuoiDat(AutoNv var1) {
      for (int var2 = 0; var2 < GameScr.vItemMap.size(); var2++) {
         ItemMap var3;
         if ((var3 = (ItemMap)GameScr.vItemMap.elementAt(var2)) != null
            && !var3.k
            && var3.template != null
            && var3.template.type == 26
            && var3.template.id <= 7
            && var1.nhom.doOk(var3.xEnd, var3.yEnd)) {
            return var3.template.id;
         }
      }

      return -1;
   }
}
