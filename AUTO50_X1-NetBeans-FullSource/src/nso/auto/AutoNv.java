package nso.auto;

import nso.auto.Auto50NhomPolicy.YDinh;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.model.Item;
import nso.model.NpcTemplate;
import nso.model.Task;
import nso.model.TaskOrder;
import nso.net.Relogin;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.Res;
import nso.world.ItemMap;
import nso.world.Mob;
import nso.world.Npc;
import nso.world.TileMap;

public final class AutoNv extends Auto {
   public static final int TASK_CUOI = 32;
   public static final int MAP_CAY_CUOI = 16;
   static volatile AutoNv hienTai;
   private static final int[] MAP_PHAI = new int[]{0, 1, 1, 72, 72, 27, 27};
   private static final int[] NPC_PHAI = new int[]{0, 9, 9, 10, 10, 11, 11};
   private static final int[] MENU_PHAI = new int[]{0, 0, 1, 0, 1, 0, 1};
   private static final int[] SACH_LV10 = new int[]{-1, 40, 49, 58, 67, 76, 85};
   private static final int[] VUKHI_EP = new int[]{194, 94, 114, 99, 109, 105, 119};
   private static final int[] DAP_AN_T1 = new int[]{-1, 0, 1, 2, 0};
   private static final int[] DAP_AN_T7 = new int[]{-1, 1, 0, 1, 1, 2, 2, 0, 2, 2, 1, 0, 1, 2, 2, 1};
   private static final int[] REMAP_T6 = new int[]{-1, 2, 71, 26};
   private static final int[] GATE_LV = new int[]{
      0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 25, 26, 27, 29, 30, 32, 34, 35, 37, 38, 39, 41, 43, 45, 47, 49
   };
   private static final int[] MAP_UP = new int[]{
      0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 33, 33, 33, 34, 34, 34, 34, 52, 52, 64, 64, 15, 15, 15, 16, 16
   };
   private static final int[] LV_CHO = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 41, 0, 0, 0, 0, 0, 0, 0, 0, 0};
   private static final int JAIAN_LUOT_MAX = 15;
   private static final int NUOC_X = 1885;
   private static final int NUOC_Y = 336;
   private static final int NUOC_BK_QUAI = 100;
   private static final int NPC_RIKUDOU = 25;
   final SettingNv setting = new SettingNv();
   private final DapDo50 dapDo = new DapDo50();
   private final TaskAuto50 nvNgay = new TaskAuto50();
   private final TaskTaThu50 taThu = new TaskTaThu50();
   final Auto50Nhom nhom = new Auto50Nhom();
   private boolean daDung = false;
   private boolean daHoanTat = false;
   private String lyDoDung = "";
   private long gateChoAt = 0L;
   private long npcAt = 0L;
   private int jaianBam = 0;
   private int jaianLuot = 0;
   private boolean jaianCoClone = false;
   private boolean jaianKhuDaChon = false;
   private int waitFail = 0;
   private int waitKey = -1;
   private int cauLan = 0;
   private int settleKey = -1;
   private long settleAt = 0L;
   private long doiKhuAt = 0L;
   private long doiKhuHongAt = 0L;
   private long nopThieuOTu = 0L;
   private long nopThieuOAt = 0L;
   private int logTask = -99;
   private int logIndex = -99;
   private int logLevel = -1;
   private long logStuckAt = System.currentTimeMillis();
   private short logCount = -1;
   private long logExAt = 0L;
   private static volatile int phienKetNoi = 0;
   int monThaoRa = 0;
   int oThaoRa = -1;
   int macLaiThu = 0;
   private int khuChoMap = 0;
   private long khuChoAt = 0L;
   private boolean fiOk = false;
   private int fiCache = -1;
   private boolean t9DaBanRac = false;
   private long t12MacLaiAt = 0L;
   private boolean t9PrepDaGui = false;
   private boolean t9JoinDaGui = false;
   private long t9JoinAt = 0L;
   private boolean t9DaDungSach = false;
   static final int DA_TOI_DA_MOI_LUOT = 18;
   private static final long ACK_THAO_MS = 4000L;
   private static final long ACK_NANG_MS = 8000L;
   private static final int MAC_LAI_TOI_DA = 6;
   private static volatile int luotChay = 0;
   static final int NANG_LEN = 0;
   static final int NANG_TRUOT = 1;
   static final int NANG_KHONG_RO = 2;
   private static final long KHONG_RO_KHOA_MS = 60000L;
   private static long khongRoTu = 0L;
   private static int khongRoPhien = -1;
   static final int MAC_KHONG_CAN = 0;
   static final int MAC_XONG = 1;
   static final int MAC_MAT_MON = 2;
   static final int MAC_BO = 3;
   static final int MAC_GUI = 4;

   public AutoNv() {
      hienTai = this;
      danhDauLuotMoi();
      xoaKhongRo();
      super.reset();
      SettingNv.xoaTinHieuServer();
      AS50Log.newSession();
      AS50Log.evt(
         "BAT",
         "dich lv50 | phai form="
            + SettingNv.phai
            + " hieuluc="
            + SettingNv.phaiHieuLuc()
            + " | tuSat="
            + SettingNv.tuSatOn
            + " thucAn="
            + SettingNv.thucAnOn
            + " tiemNang="
            + SettingNv.tiemNangOn
            + " kyNang="
            + SettingNv.kyNangOn
            + " dapDo="
            + SettingNv.dapDoOn
            + " banDa="
            + SettingNv.banDaOn
            + " loginLai="
            + SettingNv.logoutOn
            + " yenGiu="
            + SettingNv.yenGiu
            + " | tiemNang="
            + SettingNv.moTa(SettingNv.tiemNangHieuLuc())
            + " | kyNang="
            + SettingNv.moTaKyNangHieuLuc()
      );
   }

   public static boolean laDun(int var0) {
      return var0 == 74 || var0 == 78 || var0 == 56 || var0 == 0 || var0 == 73 || TileMap.isPhuBan(var0);
   }

   static int lvCho(int var0) {
      return var0 >= 0 && var0 < LV_CHO.length ? LV_CHO[var0] : 0;
   }

   static int gateLv(int var0) {
      return var0 >= 0 && var0 < GATE_LV.length ? GATE_LV[var0] : 0;
   }

   static int mapCay(Char var0) {
      return mapCay(var0.ctaskId, var0.cLevel);
   }

   static int mapCay(int var0, int var1) {
      if (var0 > 32) {
         return 16;
      } else {
         return var0 > 0 && var0 < MAP_UP.length && MAP_UP[var0] > 0 ? MAP_UP[var0] : mapTheoLevel(var1);
      }
   }

   static int mapTheoLevel(int var0) {
      return var0 < 37 ? 52 : 64;
   }

   static boolean dangChoLv(Char var0) {
      Task var1 = var0.ca;
      return var1 != null && var1.a >= 1 && var1.a < var1.e.length - 1 && var0.cLevel < lvCho(var0.ctaskId) && TileMap.mapID != 78;
   }

   static boolean dangTrongBuocNhiemVu(Char var0) {
      Task var1 = var0.ca;
      return var0.ctaskId >= 17 && var0.ctaskId <= 32 && var1 != null && var1.a >= 1 && var0.cLevel >= lvCho(var0.ctaskId);
   }

   static boolean buocNhayCam(Char var0) {
      int var1 = var0.ctaskId;
      return var1 == 17 || var1 == 19 || var1 == 24 || var1 == 26 || var1 == 32;
   }

   static void hardStop(String var0, String var1) {
      AutoNv var2 = hienTai;
      if (var2 != null) {
         var2.dung(var0, var1);
      }
   }

   static boolean safeToInterrupt(Char var0) {
      AutoNv var1 = hienTai;
      return var1 != null && var1.coTheNgat(var0);
   }

   static void reloginApDiem() {
      TraceTask1011.reloginSessionStart("AS50_AP_KY_NANG");
      Relogin.start();
   }

   public static void onNpcText(int var0, String var1) {
      AutoNv var2 = hienTai;
      if (var2 != null && var0 == 25) {
         var2.nvNgay.onServerText(var1);
      }
   }

   boolean coTheNgat(Char var1) {
      if (var1.cHP <= 0 || this.dapDo.holdsControl()) {
         return false;
      } else if (laDun(TileMap.mapID)) {
         return false;
      } else {
         return var1.ctaskId == 17 && TileMap.mapID == 33 ? false : !buocNhayCam(var1);
      }
   }

   static void bamNpc(int var0, int var1, int var2) {
      Npc var3 = GameScr.npc_i(var0);
      if (var3 == null) {
         AS50Log.giu("BAM NPC " + var0 + ": khong thay tren map " + TileMap.mapID + " -> khong gui");
      } else {
         Char.move(var3.cx1, var3.cy1);
         Char.getMyChar().npcFocus = var3;
         Service.gI().openMenu(var0);
         Service.gI().menu((byte)0, var0, var1, var2);
      }
   }

   int nhomNvNgay() {
      return GameScr.fiNpc25;
   }

   int nhomTaThu() {
      return GameScr.fiNpc25 + 1;
   }

   boolean syncFi() {
      if (this.fiOk && GameScr.fiNpc25 == this.fiCache) {
         return true;
      } else {
         Npc var1 = GameScr.npc_i(25);
         if (var1 == null) {
            AS50Log.giu("RIKUDOU: khong thay NPC 25 o map " + TileMap.mapID + " -> chua do duoc nhom menu");
            return false;
         } else {
            Char.move(var1.cx1, var1.cy1);
            Char.getMyChar().npcFocus = var1;
            GameScr.fiNpc25 = -1;
            AS50Log.pkt("openMenu", "npc=25 (do so muc dong truoc bang menu)");
            Service.gI().openMenu(25);
            AutoSignal.waitNpcEffect();
            if (GameScr.fiNpc25 < 0) {
               GameScr.fiNpc25 = 1;
               AS50Log.evt("RIKUDOU_CHUA_DO", "mo bang NPC 25 ma khong thay goi cmd 40 ve -> tick sau thu lai");
               return false;
            } else {
               this.fiOk = true;
               this.fiCache = GameScr.fiNpc25;
               AS50Log.evt("RIKUDOU_FI", "so muc dong=" + GameScr.fiNpc25 + " -> NV ngay=nhom " + this.nhomNvNgay() + ", ta thu=nhom " + this.nhomTaThu());
               return true;
            }
         }
      }
   }

   public static int paintTask(mGraphics var0, int var1, int var2) {
      Char var3 = Char.getMyChar();
      if (var3 == null) {
         return var2;
      } else {
         Task var4 = var3.ca;
         if (var4 != null) {
            if (var4.c != null) {
               for (int var8 = 0; var8 < var4.c.length; var8++) {
                  var2 += 12;
                  mFont.j.drawString(var0, var4.c[var8], var1, var2, 0, mFont.k);
               }
            }

            if (var4.e != null) {
               for (int var9 = 0; var9 < var4.e.length; var9++) {
                  if (var4.e[var9] != null) {
                     String var10 = "- " + var4.e[var9];
                     if (var4.b != null && var9 < var4.b.length && var4.b[var9] != -1) {
                        if (var4.a == var9) {
                           var10 = var10 + " " + var4.f + "/" + var4.b[var9];
                        } else if (var4.a > var9) {
                           var10 = var10 + " " + var4.b[var9] + "/" + var4.b[var9];
                        } else {
                           var10 = var10 + " 0/" + var4.b[var9];
                        }
                     }

                     var2 += 12;
                     (var4.a == var9 ? mFont.l : mFont.j).drawString(var0, var10, var1, var2, 0, mFont.k);
                  }
               }
            }

            return paintNhom(var0, var1, var2);
         } else {
            TaskOrder var5 = Char.get_nvhn(0);
            if (var5 != null && var5.d != null) {
               int var7 = var2 + 12;
               mFont.j.drawString(var0, var5.d, var1, var7, 0, mFont.k);
               var2 = var7 + 12;
               String var6 = var5.f >= 0 && Mob.b != null && var5.f < Mob.b.length && Mob.b[var5.f] != null && Mob.b[var5.f].g != null
                  ? "Đánh " + Mob.b[var5.f].g + " "
                  : "";
               (var5.b >= var5.c ? mFont.j : mFont.l).drawString(var0, "- " + var6 + var5.b + "/" + var5.c, var1, var2, 0, mFont.k);
            }

            return var2;
         }
      }
   }

   private static int paintNhom(mGraphics var0, int var1, int var2) {
      AutoNv var3 = hienTai;
      String var4 = var3 == null ? null : var3.nhom.moTa();
      if (var4 != null) {
         var2 += 12;
         mFont.h.drawString(var0, var4, var1, var2, 0, mFont.k);
      }

      return var2;
   }

   public static void nhanTinHieuNhom(String var0, String[] var1) {
      AutoNv var2 = hienTai;
      if (var2 != null && Code.auto50DangTick()) {
         var2.nhom.nhan(var0, var1);
      }
   }

   String dongDung() {
      if (!this.daDung) {
         return null;
      } else {
         return this.daHoanTat ? "Auto 50 hoàn tất" : "Auto 50 dừng: " + this.lyDoDung;
      }
   }

   @Override
   protected void auto() {
      try {
         this.tick();
      } catch (Throwable var5) {
         if (System.currentTimeMillis() - this.logExAt > 5000L) {
            this.logExAt = System.currentTimeMillis();
            StackTraceElement[] var2 = var5.getStackTrace();
            StringBuffer var3 = new StringBuffer();

            for (int var4 = 0; var4 < var2.length && var4 < 5; var4++) {
               var3.append(var2[var4].getClassName()).append(".").append(var2[var4].getMethodName()).append(" <- ");
            }

            AS50Log.evt("LOI", var5 + " @ " + var3);
         }
      }
   }

   private void tick() {
      Char var1 = Char.getMyChar();
      if (var1 != null && var1.nClass != null && !this.daDung) {
         hienTai = this;
         AS50Log.tickMo();
         this.nhom.batDauTick();
         this.setting.epCoBan(var1);
         this.logState(var1);
         this.taThu.traQuyenPartyNeuHetCuaSo(var1);
         if (!this.khoiPhucMonDaThao(var1)) {
            if (this.xong(var1)) {
               this.daHoanTat = true;
               AS50Log.pha("HOAN_TAT", "lv " + var1.cLevel + ">=" + 50 + " va task " + var1.ctaskId + ">32");
               this.dung("XONG: lv " + var1.cLevel + " task " + var1.ctaskId + " -> tat Auto 50", "Auto 50 hoàn tất: đã đạt level 50");
            } else {
               boolean var2 = this.dapDo.holdsControl();
               if (!this.setting.tickDauVong(var1, var2)) {
                  if (!this.dapDo.dapCoHoi(this, var1)) {
                     if (var1.ctaskId != 13 || !this.setting.muaBinhNeuCan(var1, var2)) {
                        if (var1.ctaskId >= 17) {
                           this.cotTruyen2(var1);
                        } else if (var1.ctaskId != 9 || var1.nClass.a != 0 && var1.cLevel >= 10) {
                           byte var3 = GameScr.getTaskMapId();
                           byte var4 = GameScr.getTaskNpcId();
                           if (var1.ca != null && var1.ca.a < var1.ca.e.length - 1) {
                              AS50Log.giu("PHA_A_T" + var1.ctaskId + "_B" + var1.ca.a + " mapNV=" + var3 + " npcNV=" + var4);
                              this.buoc1(var1, var3, var4);
                           } else {
                              AS50Log.giu("PHA_A_NHANNOP task=" + var1.ctaskId + " buoc cuoi/chua co task, mapNV=" + var3 + " npcNV=" + var4);
                              this.nhanNop(var1, var3, var4);
                           }
                        } else {
                           this.vaoPhai(var1);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   static boolean dieuKienHoanTat(int var0, int var1) {
      return var0 >= 50 && var1 > 32;
   }

   private boolean xong(Char var1) {
      return dieuKienHoanTat(var1.cLevel, var1.ctaskId);
   }

   private void buoc1(Char var1, byte var2, byte var3) {
      int var4 = var1.ca.a;
      switch (var1.ctaskId) {
         case 0:
            this.noiChuyen(var3);
            return;
         case 1:
            if (var4 == 0) {
               bamNpc(var3, 0, 0);
               Service.gI().getTask(var3, 1, -1);
               AutoSignal.waitNpcEffect();
               return;
            }

            if (var4 < DAP_AN_T1.length) {
               this.traLoi(var3, DAP_AN_T1[var4]);
            }

            return;
         case 2:
            if (var4 == 0) {
               Item var8;
               if ((var8 = Code.get_item(194)) != null) {
                  Service.gI().useItem(var8.indexUI);
               }

               AutoSignal.waitNpcEffect();
               return;
            }

            this.lamBuoc(22, 0, -1, 1);
            return;
         case 3:
            if (var4 == 0) {
               AutoUtil.sleep(2000L);
               bamNpc(4, 0, 0);
               Service.gI().buyItem(9, 0, 3);
               AutoSignal.waitNpcEffect();
               return;
            } else {
               if (var4 == 1) {
                  Item var5;
                  if ((var5 = Code.get_item(23)) != null) {
                     Service.gI().useItem(var5.indexUI);
                  }

                  AutoSignal.waitNpcEffect();
                  return;
               }

               this.lamBuoc(23, var4 == 2 ? 1 : 2, -1, 1);
               return;
            }
         case 4:
            if (var4 == 0) {
               this.lamBuoc(21, -1, -1, 1);
            } else if (var4 == 1) {
               this.lamBuoc(21, 3, 209, 1);
            } else {
               this.lamBuoc(23, 4, 210, 1);
            }

            return;
         case 5:
            if (var4 == 0) {
               this.lamBuoc(20, 3, -1, 1);
            } else {
               this.lamBuoc(20, 54, 211, 1);
            }

            return;
         case 6:
            if (var4 == 0) {
               this.lamBuoc(26, -1, -1, 1);
            } else if (var4 < REMAP_T6.length) {
               this.remap(REMAP_T6[var4], -2, -1, -1);
               AutoUtil.sleep(500L);
            }

            return;
         case 7:
            if (var4 == 0) {
               this.lamBuoc(71, -1, -1, 1);
               return;
            } else {
               if (var4 >= DAP_AN_T7.length) {
                  return;
               }

               if (var4 == 1) {
                  this.remap(var2, -2, -1, -1);
               }

               if (var4 == 1 || var4 == 6 || var4 == 11) {
                  bamNpc(var3, 0, 0);
               }

               this.traLoi(var3, DAP_AN_T7[var4]);
               return;
            }
         case 8:
            if (var4 == 0) {
               this.lamBuoc(26, -1, -1, 1);
               return;
            }

            this.remap(var2, -2, -1, -1);
            this.noiChuyen(var3);
            return;
         case 9:
            if (!this.t9DaBanRac && this.banRacTask9(var1)) {
               return;
            }

            this.lamBuoc(28, -1, -1, this.maskCaiDat());
            return;
         case 10:
            if (var4 == 0) {
               this.lamBuoc(28, 5, -1, maskNhiemVu());
            } else if (var4 == 1) {
               this.lamBuoc(4, 6, -1, maskNhiemVu());
            } else {
               this.lamBuoc(46, 7, -1, maskNhiemVu());
            }

            return;
         case 11:
            if (var4 == 0) {
               this.lamBuoc(28, -1, -1, this.maskCaiDat());
               return;
            } else {
               for (int var6 = 0; var6 < GameScr.vCharInMap.size(); var6++) {
                  Char var7;
                  if ((var7 = (Char)GameScr.vCharInMap.elementAt(var6)) != null
                     && var7.isHumanz()
                     && !var7.isNhanbanz()
                     && var7.cName != null
                     && !var7.cName.equals(var1.cName)) {
                     Service.gI().addFriend(var7.cName);
                  }
               }

               return;
            }
         case 12:
            this.nangCapDo(var1, var4);
            return;
         case 13:
            this.thachDau(var1, var2, var3, var4);
            return;
         case 14:
            this.setting.hocSach(var1, SettingNv.SACH_LV15[SettingNv.phaiHieuLuc()], 15);
            if (var4 == 0) {
               this.lamBuoc(29, -1, -1, this.maskCaiDat());
               return;
            } else if (var4 == 1) {
               if (TileMap.mapID != 29) {
                  this.remap(29, -1, -1, -1);
                  return;
               } else if (Code.solg_hanhtrang() <= 1) {
                  this.donTuiHoacDung(var1, 2);
                  return;
               } else {
                  if (!this.vaoNhanhNhom(var1, 29) && !this.giuDanhChoTapKet()) {
                     if (this.coVatPhamRoi(212)) {
                        this.nhatTheoId(212);
                     } else if (this.nhom.dangBam()) {
                        this.veTruongKhiHetMucTieu("het do 212");
                     } else {
                        this.doiKhuKhiHetMob();
                     }

                     return;
                  }

                  return;
               }
            } else {
               if (TileMap.mapID == 40) {
                  if (this.vaoNhanhNhom(var1, 40) || this.giuDanhChoTapKet()) {
                     return;
                  }

                  this.nhatTheoId(213);
                  this.danhQuai(15, maskNhiemVu());
               } else {
                  this.remap(40, -1, -1, -1);
               }

               return;
            }
         case 15:
            if (var4 == 0) {
               this.lamBuoc(63, -1, -1, this.maskCaiDat());
               return;
            } else {
               if (TileMap.mapID != var2) {
                  this.remap(var2, -2, -1, -1);
                  return;
               }

               bamNpc(var3, 0, 0);
               AutoSignal.waitNpcEffect();
               if (SettingNv.tuSatOn) {
                  tusat_vdmq();
               }

               return;
            }
         case 16:
            this.setting.hocSach(var1, SettingNv.SACH_LV20[SettingNv.phaiHieuLuc()], 20);
            if (var4 == 0) {
               this.lamBuoc(63, -1, -1, this.maskCaiDat());
            } else if (var4 == 1) {
               this.lamBuoc(63, 23, -1, maskNhiemVu());
            } else {
               this.lamBuoc(47, 24, -1, maskNhiemVu());
            }

            return;
      }
   }

   private void traLoi(int var1, int var2) {
      if (var2 >= 0) {
         AS50Log.pkt("getTask", "npc=" + var1 + " dapAn=" + var2);
         Service.gI().getTask(var1, var2, -1);
         AutoSignal.waitNpcEffect();
      }
   }

   private void noiChuyen(int var1) {
      if (var1 >= 0 && Npc.arrNpcTemplate != null && var1 < Npc.arrNpcTemplate.length) {
         NpcTemplate var2 = Npc.arrNpcTemplate[var1];
         if (var2 != null && var2.menu != null) {
            for (int var3 = 0; var3 < var2.menu.length; var3++) {
               if (var2.menu[var3] != null && var2.menu[var3].length > 0 && "Nói chuyện".equals(var2.menu[var3][0])) {
                  AS50Log.pkt("menu", "npc=" + var1 + " menu=" + var3 + " opt=0 (do dong \"Noi chuyen\")");
                  bamNpc(var1, var3, 0);
                  AutoSignal.waitNpcEffect();
                  AutoUtil.sleep(500L);
                  return;
               }
            }

            if (var2.menu.length > 0) {
               AS50Log.giu("NPC " + var1 + " co bang menu (" + var2.menu.length + " muc) nhung khong co \"Noi chuyen\" -> khong bam bua");
               return;
            }
         }

         AS50Log.pkt("menu", "npc=" + var1 + " menu=0 opt=0 (fallback: server chua gui bang menu)");
         bamNpc(var1, 0, 0);
         AutoSignal.waitNpcEffect();
      }
   }

   private void vaoPhai(Char var1) {
      if (var1.cLevel < 10) {
         AS50Log.pha("T9_CAY_LV10", "lv " + var1.cLevel + "/10 -> cay map 26");
         this.lamBuoc(26, -1, -1, 1);
      } else {
         int var2 = SettingNv.phai >= 1 && SettingNv.phai <= 6 ? SettingNv.phai : 1;
         int var3 = MAP_PHAI[var2];
         if (TileMap.mapID != var3) {
            AS50Log.pha("T9_DI_MAP_PHAI", "phai=" + var2 + " map " + TileMap.mapID + " -> " + var3);
            this.remap(var3, -2, -1, -1);
         } else {
            int var4 = SettingNv.VUKHI_PHAI[var2];
            Item var5;
            if ((var5 = Code.get_item(var4)) != null) {
               AS50Log.pha("T9_DA_VAO_PHAI", "co vu khi phai " + var4 + " trong tui, classId server=" + var1.nClass.a);
               this.t9PrepDaGui = true;
               this.t9JoinDaGui = true;
               if (!this.t9DaDungSach) {
                  long var10 = System.currentTimeMillis();
                  if (var10 - this.npcAt < 2000L) {
                     return;
                  }

                  this.npcAt = var10;
                  Item var12;
                  if ((var12 = Code.get_item(SACH_LV10[var2])) != null) {
                     Service.gI().useItem(var12.indexUI);
                  }

                  Service.gI().useItem(var5.indexUI);
                  this.t9DaDungSach = true;
                  AS50Log.evt(
                     "T9_JOIN_OK", "phai=" + var2 + " -> dung sach " + SACH_LV10[var2] + " + mac vu khi " + var4 + " (classId server=" + var1.nClass.a + ")"
                  );
               }
            } else {
               long var6 = System.currentTimeMillis();
               if (this.t9PrepDaGui) {
                  if (this.t9JoinDaGui) {
                     if (var6 - this.t9JoinAt < 15000L) {
                        return;
                     }

                     this.t9JoinDaGui = false;
                     AS50Log.choHong(
                        "T9_ACK_VUKHI_PHAI",
                        System.currentTimeMillis() - this.t9JoinAt,
                        15000L,
                        "khong thay vu khi " + SettingNv.VUKHI_PHAI[var2] + " trong tui -> tick sau thu lai"
                     );
                  }

                  Item var11;
                  if (var1.arrItemBody != null && var1.arrItemBody.length > 1 && (var11 = var1.arrItemBody[1]) != null) {
                     if (var6 - this.npcAt >= 2000L) {
                        this.npcAt = var6;
                        if (Code.solg_hanhtrang() < 1) {
                           this.donTuiHoacDung(var1, 2);
                        } else {
                           AS50Log.pkt(
                              "itemBodyToBag",
                              "go vu khi cu id="
                                 + var11.template.id
                                 + " type="
                                 + var11.template.type
                                 + " +"
                                 + var11.upgrade
                                 + " (server doi tay khong moi cho nhap phai)"
                           );
                           Service.gI().itemBodyToBag(var11.template.type);
                           AutoUtil.sleep(2000L);
                        }
                     }
                  } else if (Code.solg_hanhtrang() < 2) {
                     AS50Log.pha("T9_DON_TUI", "can 2 o trong de nhan vu khi phai, dang co " + Code.solg_hanhtrang());
                     this.donTuiHoacDung(var1, 2);
                  } else if (GameScr.npc_i(NPC_PHAI[var2]) == null) {
                     AS50Log.giu("T9: chua thay NPC phai " + NPC_PHAI[var2] + " o map " + TileMap.mapID);
                  } else if (var6 - this.npcAt >= 2000L) {
                     AS50Log.pha("T9_NHAP_HOC", "phai=" + var2 + " NPC=" + NPC_PHAI[var2] + " menu=1 opt=" + MENU_PHAI[var2]);
                     this.npcAt = var6;
                     AS50Log.pkt("menu", "npc=" + NPC_PHAI[var2] + " menu=1 opt=" + MENU_PHAI[var2] + " (nhap hoc phai " + var2 + ")");
                     bamNpc(NPC_PHAI[var2], 1, MENU_PHAI[var2]);
                     AutoSignal.waitNpcEffect();
                     this.t9JoinDaGui = true;
                     this.t9JoinAt = var6;
                     AS50Log.choBatDau("T9_ACK_VUKHI_PHAI", 15000L);
                  }
               } else if (GameScr.npc_i(5) == null) {
                  AS50Log.giu("T9: chua thay NPC 5 o map " + TileMap.mapID + " -> cho map load");
               } else {
                  AS50Log.pha("T9_CHUAN_BI", "NPC 5 luu toa do + dung qua tan thu");
                  AS50Log.pkt("menu", "npc=5 menu=1 opt=0 (luu toa do truoc khi nhap phai)");
                  bamNpc(5, 1, 0);
                  AutoSignal.waitNpcEffect();

                  for (int var8 = 0; var8 < var1.arrItemBag.length; var8++) {
                     Item var9;
                     if ((var9 = var1.arrItemBag[var8]) != null && (var9.template.type == 22 || var9.template.type == 27)) {
                        Service.gI().useItem(var9.indexUI);
                     }
                  }

                  this.t9PrepDaGui = true;
               }
            }
         }
      }
   }

   private boolean banRacTask9(Char var1) {
      if (GameScr.npc_i(4) == null) {
         this.t9DaBanRac = true;
         return false;
      } else {
         long var2 = System.currentTimeMillis();
         if (var2 - this.npcAt < 2000L) {
            AutoUtil.sleep(200L);
            return true;
         } else {
            this.npcAt = var2;
            int var4 = 0;

            for (int var5 = 0; var5 < var1.arrItemBag.length; var5++) {
               Item var6;
               if ((var6 = var1.arrItemBag[var5]) != null && var6.template != null && !var6.isExpires && !DapDo50.duocBaoVe(var1, var6)) {
                  boolean var7 = var6.template.type < 10 || var6.template.type == 16 || var6.template.type == 17 || var6.template.id == 23;
                  if (var7) {
                     if (var4 == 0) {
                        AS50Log.pkt("menu", "npc=4 menu=0 opt=0 (mo shop ban rac tan thu sau khi vao phai)");
                        bamNpc(4, 0, 0);
                        AutoUtil.sleep(300L);
                     }

                     AS50Log.pkt(
                        "saleItem",
                        "rac tan thu id="
                           + var6.template.id
                           + " type="
                           + var6.template.type
                           + " slot="
                           + var6.indexUI
                           + " x"
                           + (var6.template.type < 10 ? 1 : var6.quantity)
                     );
                     Service.gI().saleItemBackground(var6.indexUI, var6.template.type < 10 ? 1 : var6.quantity);
                     var4++;
                     AutoUtil.sleep(150L);
                  }
               }
            }

            this.t9DaBanRac = true;
            AS50Log.evt("T9_BAN_RAC", "da ban " + var4 + " mon tan thu sau khi vao phai");
            return var4 > 0;
         }
      }
   }

   private void nangCapDo(Char var1, int var2) {
      if (var2 == 0) {
         this.lamBuoc(3, -1, -1, this.maskCaiDat());
      } else {
         int var3 = var2 == 1 ? VUKHI_EP[var1.nClass.a] : (var2 == 2 ? 174 : (var1.cgender == 1 ? 124 : 125));
         Item var4 = DapDo50.trenNguoi(var1, var3);
         boolean var5 = var4 != null;
         if (var4 == null) {
            var4 = Code.get_item(var3);
         }

         if (var4 != null && var4.upgrade >= 1) {
            long var9 = System.currentTimeMillis();
            if (!var5) {
               if (var9 - this.npcAt >= 2000L) {
                  this.npcAt = var9;
                  AS50Log.pha(
                     "T12_MAC_MON", "mon id=" + var3 + " +" + var4.upgrade + " dang o tui slot=" + var4.indexUI + " -> mac len de server chuyen buoc " + var2
                  );
                  AS50Log.pkt("useItem", "mac mon nhiem vu t12 id=" + var3 + " +" + var4.upgrade + " slot=" + var4.indexUI);
                  Service.gI().useItem(var4.indexUI);
                  AutoSignal.waitNpcEffect();
               }
            } else if (var9 - this.t12MacLaiAt < 10000L) {
               AS50Log.giu("T12: mon id=" + var3 + " +" + var4.upgrade + " dang mac ma buoc " + var2 + " chua doi -> cho server, 10s sau thao ra mac lai");
            } else {
               this.t12MacLaiAt = var9;
               if (Code.solg_hanhtrang() < 1) {
                  this.donTuiHoacDung(var1, 1);
               } else {
                  AS50Log.pha(
                     "T12_THAO_MAC_LAI",
                     "mon id=" + var3 + " +" + var4.upgrade + " dang mac ma buoc " + var2 + " chua doi -> thao xuong tui roi mac lai cho server kiem tra lai"
                  );
                  AS50Log.pkt("itemBodyToBag", "thao mon nhiem vu t12 id=" + var3 + " type=" + var4.template.type);
                  this.monThaoRa = var3;
                  this.oThaoRa = var4.template.type;
                  this.macLaiThu = 0;
                  Service.gI().itemBodyToBag(var4.template.type);
                  AutoUtil.sleep(1500L);
                  this.khoiPhucMonDaThao(var1);
               }
            }
         } else if (var4 == null) {
            AS50Log.pha("T12_TIM_MON", "buoc=" + var2 + " chua co mon id=" + var3 + " -> farm map 4");
            if (TileMap.mapID == 4) {
               if (var3 > 0) {
                  this.nhatTheoId(var3);
               } else {
                  this.nhatdo(-1);
               }

               this.danhQuai(-1, this.maskCaiDat());
            } else {
               this.remap(4, -1, -1, -1);
            }
         } else {
            int var6 = 0;
            int var7 = 0;
            if (var4.isTypeClothe()) {
               var6 = GameScr.cy[var4.upgrade] / 2;
               var7 = GameScr.dc[var4.upgrade];
            } else if (var4.isTypeAdorn()) {
               var6 = GameScr.cz[var4.upgrade] / 2;
               var7 = GameScr.dd[var4.upgrade];
            } else if (var4.isTypeStack()) {
               var6 = GameScr.da[var4.upgrade] / 2;
               var7 = GameScr.de[var4.upgrade];
            }

            int var8 = DapDo50.tongTrongSoDa(var1, 3);
            if (var6 << 1 <= var8 && var7 << 1 <= var1.yen) {
               AS50Log.pha(
                  "T12_EP_MAP22",
                  "mon id="
                     + var4.template.id
                     + " +"
                     + var4.upgrade
                     + (var5 ? " (dang mac)" : " (trong tui)")
                     + " canDa="
                     + var6
                     + " coDa="
                     + var8
                     + " canYen="
                     + var7
                     + " coYen="
                     + var1.yen
               );
               if (TileMap.mapID != 22) {
                  this.remap(22, -2, -1, -1);
               } else {
                  this.epMotMon(var1, var4, var5, var6, 3);
               }
            } else {
               AS50Log.pha(
                  "T12_GOM_DA_MAP46",
                  "mon id="
                     + var4.template.id
                     + " +"
                     + var4.upgrade
                     + " canDa="
                     + (var6 << 1)
                     + " coDa="
                     + var8
                     + " canYen="
                     + (var7 << 1)
                     + " coYen="
                     + var1.yen
               );
               if (TileMap.mapID == 46) {
                  this.nhatTheoId(1);
                  this.danhQuai(-1, this.maskCaiDat());
               } else {
                  this.remap(46, -1, -1, -1);
               }
            }
         }
      }
   }

   private void thachDau(Char var1, byte var2, byte var3, int var4) {
      if (var4 == 0) {
         this.lamBuoc(4, -1, -1, this.maskCaiDat());
      } else {
         int var5 = var4 == 1 ? 56 : (var4 == 2 ? 0 : 73);
         if (TileMap.mapID != var5) {
            if (TileMap.mapID != var2) {
               this.remap(var2, -2, -1, -1);
            } else {
               long var9 = System.currentTimeMillis();
               if (var9 - this.npcAt < 2000L) {
                  AutoUtil.sleep(200L);
               } else {
                  this.npcAt = var9;
                  AS50Log.pha(
                     "T13_VAO_MAP_DAU",
                     "buoc=" + var4 + " map dau=" + var5 + " qua NPC " + var3 + " (mo bang openMenu+menu, KHONG dung packet doi mat khau cap 2)"
                  );
                  AS50Log.pkt("openMenu+menu", "npc=" + var3 + " menu=0 opt=0");
                  bamNpc(var3, 0, 0);
                  AutoSignal.waitNpcEffect();
                  TileMap.waitMapLoad();
               }
            }
         } else {
            Char var6 = null;

            for (int var7 = 0; var7 < GameScr.vCharInMap.size() && var6 == null; var7++) {
               Char var8;
               if ((var8 = (Char)GameScr.vCharInMap.elementAt(var7)) != null && var8.cHP > 0) {
                  var6 = var8;
               }
            }

            if (var6 == null) {
               if (var5 != 0 || Res.abs(var1.cx1 - 974) <= 30 && Res.abs(var1.cy1 - 240) <= 20) {
                  AS50Log.giu("T13: map " + var5 + " chua thay doi thu nao trong vCharInMap");
               } else {
                  AS50Log.pha("T13_DI_DIEM_CHO", "map 0 chua thay doi thu -> toi (974,240), clampX=" + clampX(974) + " bienMap=" + TileMap.pxw);
                  Char.move(clampX(974), 240);
               }

               AutoUtil.sleep(300L);
            } else {
               int var10 = 50;
               int var11 = 48;
               if (Auto.my_skill != null && (Auto.my_skill.dx > 0 || Auto.my_skill.dy > 0)) {
                  var10 = Auto.my_skill.dx;
                  var11 = Auto.my_skill.dy;
               }

               if (Res.abs(var1.cx1 - var6.cx1) <= var10 && Res.abs(var1.cy1 - var6.cy1) <= var11) {
                  AS50Log.pha("T13_DANH", "doiThu hp=" + var6.cHP + " tam=" + var10 + "x" + var11);
                  if (Auto.my_skill == null || System.currentTimeMillis() - Auto.my_skill.lastTimeUseThisSkill >= Auto.my_skill.coolDown) {
                     vect_mons.removeAllElements();
                     vect_player.removeAllElements();
                     vect_player.addElement(var6);
                     if (Auto.my_skill != null) {
                        Service.gI().selectSkill(Auto.my_skill.template.id);
                     }

                     AS50Log.pkt(
                        "sendPlayerAttack",
                        "doi thu id=" + var6.idChar + " hp=" + var6.cHP + " skill=" + (Auto.my_skill == null ? -1 : Auto.my_skill.template.id)
                     );
                     Service.gI().sendPlayerAttack(vect_mons, vect_player, 1);
                     if (Auto.my_skill != null) {
                        Auto.my_skill.lastTimeUseThisSkill = System.currentTimeMillis();
                        Auto.my_skill.l = true;
                     }
                  }
               } else {
                  AS50Log.pha(
                     "T13_AP_SAT",
                     "doiThu=("
                        + var6.cx1
                        + ","
                        + var6.cy1
                        + ") hp="
                        + var6.cHP
                        + " lech="
                        + Res.abs(var1.cx1 - var6.cx1)
                        + "x"
                        + Res.abs(var1.cy1 - var6.cy1)
                        + " tam="
                        + var10
                        + "x"
                        + var11
                        + " clampX="
                        + clampX(var6.cx1)
                  );
                  Char.move(clampX(var6.cx1), var6.cy1);
                  AutoUtil.sleep(200L);
               }
            }
         }
      }
   }

   private static int clampX(int var0) {
      int var1 = TileMap.pxw - 50;
      if (var1 > 0 && var0 > var1) {
         return var1;
      } else {
         return var0 < 24 ? 24 : var0;
      }
   }

   private void cotTruyen2(Char var1) {
      if (var1.ctaskId > 32) {
         AS50Log.pha("CAY_NOT_LEVEL", "task " + var1.ctaskId + ">32, lv " + var1.cLevel + "/" + 50 + " -> cay thuan map " + 16);
         this.farmTaiMap(var1, 16);
      } else if (!this.setting.luuToaDoNeuCan(this, var1)) {
         boolean var2 = this.dapDo.holdsControl();
         if (!this.setting.muaBinhNeuCan(var1, var2)) {
            Task var3 = var1.ca;
            if (var3 != null && var3.a == 0) {
               if (var1.cLevel < gateLv(var1.ctaskId)) {
                  this.gateChoAt = 0L;
                  this.cayGate(var1);
               } else {
                  if (this.gateChoAt == 0L) {
                     this.gateChoAt = System.currentTimeMillis();
                  }

                  if (System.currentTimeMillis() - this.gateChoAt < 10000L) {
                     AS50Log.pha(
                        "GATE_CHO_PACKET", "du gate lv" + gateLv(var1.ctaskId) + " (dang lv" + var1.cLevel + ") ma buoc van 0 -> cho packet task toi 10s"
                     );
                     AutoUtil.sleep(500L);
                  } else {
                     int var7 = mapCay(var1);
                     AS50Log.pha("GATE_DANH_LAY_EXP", "du gate lv" + var1.cLevel + " ma buoc=0 qua 10s -> danh map " + var7 + " cho server tu day buoc");
                     this.lamBuoc(var7, -1, -1, this.maskCaiDat());
                  }
               }
            } else {
               this.gateChoAt = 0L;
               if (dangChoLv(var1)) {
                  int var6 = mapTheoLevel(var1.cLevel);
                  AS50Log.pha(
                     "CHO_LV_" + lvCho(var1.ctaskId),
                     "t" + var1.ctaskId + " buoc giua doi lv" + lvCho(var1.ctaskId) + " (dang lv" + var1.cLevel + ") -> cay map " + var6
                  );
                  this.farmTaiMap(var1, var6);
               } else {
                  byte var4 = GameScr.getTaskMapId();
                  byte var5 = GameScr.getTaskNpcId();
                  if (var3 != null && var3.a < var3.e.length - 1) {
                     this.buoc2(var1, var3.a);
                  } else {
                     this.nhanNop(var1, var4, var5);
                  }
               }
            }
         }
      }
   }

   private void cayGate(Char var1) {
      int var2 = mapCay(var1);
      AS50Log.pha("CAY_GATE_T" + var1.ctaskId, "gate lv" + gateLv(var1.ctaskId) + ", dang lv" + var1.cLevel + " -> up map " + var2);
      this.farmTaiMap(var1, var2);
   }

   private void farmTaiMap(Char var1, int var2) {
      if (!this.dapDo.tryPreempt(this, var1)) {
         if (TileMap.mapID != var2) {
            AS50Log.giu("CAY: di map " + TileMap.mapID + " -> " + var2 + " (toi noi se chon khu it nguoi)");
            this.henChonKhu(var2);
            this.remap(var2, -1, -1, -1);
         } else if (!this.vaoNhanhNhom(var1, var2)) {
            if (!this.chonKhuKhiVuaToi(var2)) {
               this.nhatThuong();
               if (!this.dapDo.tryPickupSafe(this, var1)) {
                  this.danhQuai(-1, this.maskCaiDat());
               }
            }
         }
      }
   }

   private boolean vaoNhanhNhom(Char var1, int var2) {
      int var3 = var1.ca == null ? -1 : var1.ca.a;
      YDinh var4 = Auto50NhomPolicy.phanLoai(var1.ctaskId, var3, var1.cLevel, dangChoLv(var1));
      if (var4.map != var2) {
         var4 = Auto50NhomPolicy.RIENG_YD;
      }

      this.nhom.dongBo(var1, var4, this.khuChoMap == var2, this.taThu.dangKhoaParty());
      if (this.nhom.trangThai() == 1) {
         this.khuChoMap = 0;
         return this.nhom.theoKhuTruong();
      } else {
         return false;
      }
   }

   private boolean giuDanhChoTapKet() {
      if (!this.nhom.giuDanh()) {
         return false;
      } else {
         AS50Log.giu("NHOM_TAP_KET: giu danh/nhat cho thanh vien toi (toi da 30s)");
         AutoUtil.sleep(200L);
         return true;
      }
   }

   private void nhatThuong() {
      if (this.nhom.dangBam()) {
         this.nhatQuanhTruong();
      } else {
         this.nhatdo(-1);
      }
   }

   private void nhatQuanhTruong() {
      Char var1 = Char.getMyChar();
      if (!isTanghinh()) {
         for (int var2 = 0; var2 < GameScr.vItemMap.size(); var2++) {
            ItemMap var3;
            if ((var3 = (ItemMap)GameScr.vItemMap.elementAt(var2)) != null
               && !var3.k
               && var3.template != null
               && Code.check_nhatdo(var3.template)
               && Code.solg_hanhtrang() > 2
               && this.nhom.doOk(var3.xEnd, var3.yEnd)
               && (Code.kc_nhat < 0 || Res.distance(var1.cx1, var1.cy1, var3.xEnd, var3.yEnd) < Code.kc_nhat)
               && !this.nhatMotMon(var1, var3, var3.template.id)) {
               return;
            }
         }
      }
   }

   void henChonKhu(int var1) {
      if (this.khuChoMap != var1) {
         this.khuChoMap = var1;
         this.khuChoAt = 0L;
      }
   }

   private boolean chonKhuKhiVuaToi(int var1) {
      if (this.khuChoMap != var1) {
         return false;
      } else if (this.nhom.khuDoTruongQuyet()) {
         this.khuChoMap = 0;
         AS50Log.giu("NHOM_CHAN_DOI_KHU: khu do truong quyet (khu truong " + this.nhom.khuTruong() + "), bo chon khu it nguoi");
         return false;
      } else {
         if (this.khuChoAt == 0L) {
            this.khuChoAt = System.currentTimeMillis();
         }

         if (!Code.dck && !laDun(var1) && !this.taThu.dangKhoaKhu()) {
            if (System.currentTimeMillis() - this.khuChoAt > 20000L) {
               this.khuChoMap = 0;
               AS50Log.evt("DEN_MAP_BO_CHON_KHU", "map " + var1 + " qua 20s chua doi duoc khu -> cay khu hien tai " + TileMap.zoneID);
               return false;
            } else {
               byte var2 = TileMap.zoneID;
               Npc var3 = GameScr.npc_i(13);
               Char var4 = Char.getMyChar();
               AS50Log.giu(
                  "DEN_MAP: toi map "
                     + var1
                     + " khu "
                     + var2
                     + " -> chon khu it nguoi (thu lai moi tick, han 20s) | cot NPC13="
                     + (var3 == null ? "KHONG co tren map" : "x" + var3.cx1 + (var4 == null ? "" : " cach " + Res.abs(var3.cx1 - var4.cx1) + "px"))
                     + " | lenh bai 37/35="
                     + (coLenhBaiKhu(var4) ? "co" : "khong")
               );
               this.chuyenkhu2(var2);
               if (TileMap.zoneID != var2) {
                  this.khuChoMap = 0;
                  AS50Log.evt("DEN_MAP_KHU_OK", var2 + " -> " + TileMap.zoneID);
                  return true;
               } else {
                  return false;
               }
            }
         } else {
            this.khuChoMap = 0;
            return false;
         }
      }
   }

   private static boolean coLenhBaiKhu(Char var0) {
      if (var0 != null && var0.arrItemBag != null) {
         for (int var1 = 0; var1 < var0.arrItemBag.length; var1++) {
            Item var2 = var0.arrItemBag[var1];
            if (var2 != null && var2.template != null && (var2.template.id == 37 || var2.template.id == 35)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void buoc2(Char var1, int var2) {
      if (Code.solg_hanhtrang() <= 1) {
         AS50Log.pha("PHA2_DON_TUI", "tui chi con " + Code.solg_hanhtrang() + " o, buoc giua can >=2");
         this.donTuiHoacDung(var1, 2);
      } else {
         AS50Log.giu("PHA2_T" + var1.ctaskId + "_B" + var2 + " vao nhanh xu ly buoc giua");
         switch (var1.ctaskId) {
            case 17:
               this.hoTongJaian(var1);
               return;
            case 18:
               this.lamBuoc(var2 == 1 ? 50 : 11, var2 == 1 ? 26 : 27, var2 == 1 ? 216 : 217, maskNhiemVu());
               return;
            case 19:
               this.layNuoc(var1);
               return;
            case 20:
               this.phoBan74(var1);
               return;
            case 21:
               this.lamBuoc(var2 == 1 ? 12 : 34, var2 == 1 ? 30 : 31, -1, maskNhiemVu());
               return;
            case 22:
               this.lamBuoc(35, 33, 230, maskNhiemVu());
               return;
            case 23:
               this.diaDao78(var1);
               return;
            case 24:
               this.daoBaoVat(var1);
               return;
            case 25:
               this.lamBuoc(var2 == 1 ? 13 : 52, var2 == 1 ? 37 : 38, -1, maskNhiemVu());
               return;
            case 26:
               this.nhatChoWait(var1);
               return;
            case 27:
               if (!Code.check_item(237)) {
                  AS50Log.pha("T27_CHO_ON_DINH", "khong thay 237 trong tui -> cho model on dinh 2s roi moi ket luan");
                  if (this.thieuOnDinh(2700)) {
                     this.dung(
                        "T27: het tinh the 237 -> HARD-STOP (nhat 238 se -1000hp/lan ma khong cong tien do)", "Task 27: hết tinh thể băng — dừng Auto 50"
                     );
                  }

                  return;
               }

               this.xoaSettle();
               this.lamBuoc(14, 41, 238, maskNhiemVu());
               return;
            case 28:
               this.lamBuoc(var2 == 1 ? 14 : 15, var2 == 1 ? 42 : 43, -1, maskNhiemVu());
               return;
            case 29:
               this.lamBuoc(15, 44, -1, maskNhiemVu());
               return;
            case 30:
               if (var2 == 1) {
                  this.nvNgay.tick(this, var1);
               } else {
                  this.taThu.tick(this, var1);
               }

               return;
            case 31:
               this.lamBuoc(var2 == 1 ? 16 : 68, var2 == 1 ? 47 : 48, var2 == 1 ? 264 : 265, maskNhiemVu());
               return;
            case 32:
               this.cauCa(var1);
               return;
         }
      }
   }

   private void nhanNop(Char var1, byte var2, byte var3) {
      if (var2 >= 0) {
         if (TileMap.mapID != var2) {
            if (SettingNv.tuSatOn && this.coTheNgat(var1) && !TileMap.isLang(TileMap.mapID) && !TileMap.isTruong(TileMap.mapID)) {
               AS50Log.evt("NHANNOP_TU_SAT", "tu map " + TileMap.mapID + " ve cum NPC map " + var2 + " cho nhanh");
               tusat_vdmq();
            } else {
               this.remap(var2, -2, -1, -1);
            }
         } else {
            int var4 = this.oCanCo();
            if (Code.solg_hanhtrang() < var4) {
               int var5 = this.setting.donTui(var1, var4);
               if (var5 != 0) {
                  return;
               }

               if (Code.solg_hanhtrang() < 1) {
                  this.dung("NHANNOP: het do rac de ban, con 0 o", "Hành trang đầy, không còn đồ để bán — dừng Auto 50");
                  return;
               }

               long var6 = System.currentTimeMillis();
               if (this.nopThieuOTu == 0L) {
                  this.nopThieuOTu = var6;
               } else if (var6 - this.nopThieuOTu >= 300000L) {
                  this.dung(
                     "NHANNOP: 5 phut thieu o van khong nhan/nop duoc (" + Code.solg_hanhtrang() + "/" + var4 + ")",
                     "Hành trang đầy, nhận/nộp nhiệm vụ không được — dừng Auto 50"
                  );
                  return;
               }

               if (var6 - this.nopThieuOAt >= 60000L) {
                  this.nopThieuOAt = var6;
                  AS50Log.evt("NHANNOP_THIEU_O", "con " + Code.solg_hanhtrang() + "/" + var4 + " o, het do ban -> van bam nhan/nop t" + var1.ctaskId);
               }
            } else {
               this.nopThieuOTu = 0L;
            }

            long var8 = System.currentTimeMillis();
            if (var8 - this.npcAt < 2000L) {
               AutoUtil.sleep(200L);
            } else {
               this.npcAt = var8;
               AS50Log.pkt("menu+getTask", "npc=" + var3 + " menu=0 opt=0 (nhan/nop task " + var1.ctaskId + ", tui=" + Code.solg_hanhtrang() + "/" + var4 + ")");
               bamNpc(var3, 0, 0);
               Service.gI().getTask(var3, 0, -1);
               AutoSignal.waitNpcEffect();
               this.khu_auto = -1;
            }
         }
      }
   }

   static int oCanCo(int var0) {
      return var0 == 32 ? 6 : 3;
   }

   int oCanCo() {
      Char var1 = Char.getMyChar();
      return oCanCo(var1 == null ? -1 : var1.ctaskId);
   }

   private void hoTongJaian(Char var1) {
      if (TileMap.mapID != 33) {
         this.remap(33, -2, -1, -1);
      } else if (var1.pthan == null && !coPhanThan(var1)) {
         Char var2 = timClone(var1);
         if (var2 == null) {
            if (this.jaianCoClone) {
               this.jaianCoClone = false;
               this.jaianKhuDaChon = false;
               if (++this.jaianLuot > 15) {
                  this.dung(
                     "T17: ho tong Jaian hong " + this.jaianLuot + " luot ma buoc chua qua",
                     "Task 17: hộ tống Jaian hỏng " + this.jaianLuot + " lượt — dừng Auto 50"
                  );
                  return;
               }
            }

            if (!this.jaianKhuDaChon) {
               this.jaianKhuDaChon = true;
               this.khuChoMap = 0;
               this.henChonKhu(33);
            }

            if (!this.chonKhuKhiVuaToi(33)) {
               if (this.khuChoMap != 33) {
                  long var5 = System.currentTimeMillis();
                  if (var5 - this.npcAt < 2000L) {
                     AutoUtil.sleep(200L);
                  } else {
                     this.npcAt = var5;
                     if (++this.jaianBam > 10) {
                        this.dung("T17: bam NPC 17 " + this.jaianBam + " lan khong ra clone", "Task 17: không gọi được Jaian — dừng Auto 50");
                     } else {
                        AS50Log.pkt(
                           "menu",
                           "npc=17 menu=0 opt=0 (goi Jaian o khu "
                              + TileMap.zoneID
                              + ", bam lan "
                              + this.jaianBam
                              + "/10, luot ho tong "
                              + (this.jaianLuot + 1)
                              + "/"
                              + 15
                              + ")"
                        );
                        bamNpc(17, 0, 0);
                        AutoSignal.waitNpcEffect();
                     }
                  }
               }
            }
         } else {
            this.jaianBam = 0;
            this.jaianCoClone = true;
            Mob var3 = timQuaiQuanh(var2.cx1, var2.cy1, 150, false);
            int var4 = var2.cx1 - var1.cx1;
            AS50Log.giu(
               "T17: clone x="
                  + var2.cx1
                  + " hp="
                  + var2.cHP
                  + " | char x="
                  + var1.cx1
                  + " lech="
                  + var4
                  + " (hong khi >400) | con "
                  + (var2.cx1 - 48)
                  + "px toi dich | quai quanh clone="
                  + (var3 == null ? "sach" : var3.s + " cach " + Res.distance(var2.cx1, var2.cy1, var3.i, var3.j))
            );
            if (var3 != null && Res.abs(var4) <= 250) {
               AS50Log.pha("T17_DON_QUAI", "don quai id=" + var3.s + " quanh clone trong ban kinh 150");
               this.danhMob(var3);
            } else {
               AS50Log.pha("T17_BAM_CLONE", "lech=" + var4 + " > 250 hoac da sach quai -> bam theo clone");
               Char.moveToNearStand(var2.cx1, var2.cy1);
               AutoUtil.sleep(100L);
            }
         }
      } else {
         AS50Log.pha("T17_VUONG_PHAN_THAN", "co phan than tren map -> NPC 17 khong sinh clone Jaian");
         Code.popup_chat("Task 17: tắt phân thân rồi bật lại Auto 50");
         AutoUtil.sleep(2000L);
      }
   }

   private static Char timClone(Char var0) {
      for (int var1 = 0; var1 < GameScr.vCharInMap.size(); var1++) {
         Char var2;
         if ((var2 = (Char)GameScr.vCharInMap.elementAt(var1)) != null && var2.idChar == -var0.idChar) {
            return var2;
         }
      }

      return null;
   }

   private static boolean coPhanThan(Char var0) {
      for (int var1 = 0; var1 < GameScr.vCharInMap.size(); var1++) {
         Char var2;
         if ((var2 = (Char)GameScr.vCharInMap.elementAt(var1)) != null && !var2.isHumanz() && var2.cName != null && var2.cName.equals(var0.cName)) {
            return true;
         }
      }

      return false;
   }

   private void layNuoc(Char var1) {
      short var2 = var1.ca != null && var1.ca.a < var1.ca.b.length ? var1.ca.b[var1.ca.a] : -1;
      if (var2 > 0 && Char.getQuantityItem(220) >= var2) {
         this.dung(
            "T19: tui da co " + Char.getQuantityItem(220) + " binh nuoc >= muc tieu " + var2, "Task 19: đã đủ hoặc dư bình nước — bán bớt rồi bật lại Auto 50"
         );
      } else if (TileMap.mapID != 63) {
         this.remap(63, -2, -1, -1);
      } else {
         Item var3;
         if ((var3 = Code.get_item(219)) == null) {
            if (this.thieuOnDinh(1900)) {
               this.dung("T19: het binh rong 219", "Task 19: hết bình rỗng — dừng Auto 50");
            }
         } else {
            this.xoaSettle();
            Mob var4 = timQuaiQuanh(1885, 336, 100, false);
            if (var4 != null) {
               AS50Log.pha(
                  "T19_DON_QUAI_KHE_NUOC",
                  "quai id=" + var4.s + " tai (" + var4.i + "," + var4.j + ") trong " + 100 + "px quanh (" + 1885 + "," + 336 + ") se huy wait"
               );
               this.danhMob(var4);
            } else {
               AS50Log.pha(
                  "T19_MUC_NUOC",
                  "muc tieu " + (var2 > 0 ? var2 : -1) + " binh 220, dang co " + Char.getQuantityItem(220) + ", binh rong 219 con " + Char.getQuantityItem(219)
               );
               Char.moveToNearStand(1885, 336);
               int var5 = Char.getQuantityItem(220);
               AS50Log.pkt("useItem", "binh rong 219 slot=" + var3.indexUI + " dung tai (" + var1.cx1 + "," + var1.cy1 + ")");
               AS50Log.choBatDau("T19_WAIT_MUC_NUOC", 4000L);
               long var6 = System.currentTimeMillis();
               Service.gI().useItem(var3.indexUI);
               AutoUtil.sleep(4000L);
               int var8 = Char.getQuantityItem(220);
               if (var8 > var5) {
                  this.waitFail = 0;
                  AS50Log.choXong("T19_WAIT_MUC_NUOC", System.currentTimeMillis() - var6, 4000L);
                  AS50Log.evt("T19_NUOC", var8 + "/" + (var2 > 0 ? var2 : 50));
               } else {
                  AS50Log.choHong("T19_WAIT_MUC_NUOC", System.currentTimeMillis() - var6, 4000L, "so binh 220 khong tang (" + var5 + " -> " + var8 + ")");
                  this.waitHong("T19 lay nuoc", 5);
               }
            }
         }
      }
   }

   private void phoBan74(Char var1) {
      if (TileMap.mapID == 74) {
         AS50Log.pha("T20_TRONG_DUN74", "nhat riu 221 + danh mob 69");
         this.nhatTheoId(221);
         this.danhQuai(69, -1);
      } else {
         int var2 = SettingNv.demBinhDun(var1, 20);
         if (var2 < SettingNv.binhCanVaoDun(20)) {
            AS50Log.pha("T20_CHO_DU_BINH", "binh HP id14 " + var2 + "/" + SettingNv.binhCanVaoDun(20) + " (muc mua " + 50 + ") -> cay them");
            this.farmTaiMap(var1, mapCay(var1));
         } else if (TileMap.mapID != 8) {
            this.remap(8, -2, -1, -1);
         } else {
            long var3 = System.currentTimeMillis();
            if (var3 - this.npcAt < 2000L) {
               AutoUtil.sleep(200L);
            } else {
               this.npcAt = var3;
               AS50Log.pha("T20_VAO_DUN74", "du binh " + var2 + "/" + SettingNv.binhCanVaoDun(20) + " -> bam NPC 15");
               AS50Log.pkt("menu", "npc=15 menu=0 opt=0 (vao pho ban 74)");
               bamNpc(15, 0, 0);
               AutoSignal.waitNpcEffect();
            }
         }
      }
   }

   private void diaDao78(Char var1) {
      if (TileMap.mapID == 78) {
         AS50Log.pha("T23_TRONG_DIA_DAO", "nhat 232 + quet SACH moi loai quai (mask -1)");
         this.nhatTheoId(232);
         this.danhQuai(-1, -1);
      } else {
         Item var2 = Code.get_item(231);
         if (var2 == null) {
            int var3 = SettingNv.demBinhDun(var1, 23);
            boolean var4 = DapDo50.vuKhiDuVaoDun(var1);
            if (var3 < SettingNv.binhCanVaoDun(23) || !var4) {
               Item var7 = DapDo50.vuKhiDangMac(var1);
               AS50Log.pha(
                  "T23_CHO_DU_DIEU_KIEN",
                  "binh id15 "
                     + var3
                     + "/"
                     + SettingNv.binhCanVaoDun(23)
                     + " (muc mua "
                     + 100
                     + ") | vu khi dang mac "
                     + (var7 == null ? "TAY KHONG" : "id" + var7.template.id + " +" + var7.upgrade)
                     + " can +"
                     + 4
                     + " -> "
                     + (var4 ? "OK" : "CHUA DU")
                     + " -> cay map "
                     + mapTheoLevel(var1.cLevel)
               );
               this.farmTaiMap(var1, mapTheoLevel(var1.cLevel));
            } else if (TileMap.mapID != 48) {
               this.remap(48, -2, -1, -1);
            } else {
               long var5 = System.currentTimeMillis();
               if (var5 - this.npcAt < 2000L) {
                  AutoUtil.sleep(200L);
               } else {
                  this.npcAt = var5;
                  AS50Log.pha("T23_XIN_CHIA", "du dieu kien -> xin chia 231 o NPC 23 (map 48)");
                  AS50Log.pkt("menu", "npc=23 menu=0 opt=0 (xin chia khoa co quan 231)");
                  bamNpc(23, 0, 0);
                  AutoSignal.waitNpcEffect();
               }
            }
         } else if (TileMap.mapID != 35) {
            this.remap(35, -2, -1, -1);
         } else {
            AS50Log.pha("T23_DUNG_CHIA", "co chia 231 slot=" + var2.indexUI + " -> di (1824,432) map 35");
            Char.moveToNearStand(1824, 432);
            AS50Log.pkt("useItem", "chia 231 slot=" + var2.indexUI + " tai (1824,432)");
            AS50Log.choBatDau("T23_VAO_DIA_DAO", 2000L);
            Service.gI().useItem(var2.indexUI);
            AutoUtil.sleep(2000L);
            if (TileMap.mapID != 78) {
               AS50Log.choHong(
                  "T23_VAO_DIA_DAO",
                  2000L,
                  2000L,
                  "van o map "
                     + TileMap.mapID
                     + ", con chia="
                     + Code.check_item(231)
                     + " (chia bi tru truoc khi mo dun: dun day = mat chia, tick sau tu xin lai)"
               );
            }
         }
      }
   }

   private void daoBaoVat(Char var1) {
      Item var2;
      byte var3;
      short var4;
      short var5;
      if ((var2 = Code.get_item(233)) != null) {
         var3 = 66;
         var4 = 48;
         var5 = 360;
      } else if ((var2 = Code.get_item(234)) != null) {
         var3 = 13;
         var4 = 528;
         var5 = 456;
      } else {
         if ((var2 = Code.get_item(235)) == null) {
            if (this.thieuOnDinh(2400)) {
               this.dung("T24: khong con dia do 233/234/235", "Task 24: mất địa đồ — dừng Auto 50");
            }

            return;
         }

         var3 = 52;
         var4 = 1260;
         var5 = 432;
      }

      this.xoaSettle();
      AS50Log.pha("T24_DIA_DO_" + var2.template.id, "dia do " + var2.template.id + " -> map " + var3 + " diem dao (" + var4 + "," + var5 + ")");
      if (TileMap.mapID != var3) {
         this.remap(var3, -2, -1, -1);
      } else {
         Mob var6 = timQuaiQuanh(var4, var5, 200, false);
         if (var6 != null) {
            AS50Log.pha("T24_DON_QUAI", "quai id=" + var6.s + " quanh diem dao se huy wait");
            this.danhMob(var6);
         } else {
            Char.moveToNearStand(var4, var5);
            int var7 = var1.ca == null ? -1 : var1.ca.a;
            AS50Log.pkt("useItem", "dia do " + var2.template.id + " slot=" + var2.indexUI + " tai (" + var4 + "," + var5 + ")");
            AS50Log.choBatDau("T24_WAIT_DAO", 7000L);
            long var8 = System.currentTimeMillis();
            Service.gI().useItem(var2.indexUI);
            AutoUtil.sleep(7000L);
            if (var1.ca != null && var1.ca.a == var7) {
               AS50Log.choHong("T24_WAIT_DAO", System.currentTimeMillis() - var8, 7000L, "buoc van = " + var7 + " (dao 50%/lan nen truot la binh thuong)");
               this.waitHong("T24 dao bao vat", 20);
            } else {
               this.waitFail = 0;
               AS50Log.choXong("T24_WAIT_DAO", System.currentTimeMillis() - var8, 7000L);
               AS50Log.evt("T24_DAO_TRUNG", "buoc " + var7 + " -> " + (var1.ca == null ? -1 : var1.ca.a));
            }
         }
      }
   }

   private void nhatChoWait(Char var1) {
      if (TileMap.mapID != 64) {
         this.remap(64, -2, -1, -1);
      } else {
         ItemMap var2 = null;
         int var3 = -1;

         for (int var4 = 0; var4 < GameScr.vItemMap.size(); var4++) {
            ItemMap var5;
            if ((var5 = (ItemMap)GameScr.vItemMap.elementAt(var4)) != null && !var5.k && var5.template != null && var5.template.id == 236) {
               int var6 = Res.distance(var1.cx1, var1.cy1, var5.xEnd, var5.yEnd);
               if (var3 == -1 || var6 < var3) {
                  var3 = var6;
                  var2 = var5;
               }
            }
         }

         if (var2 == null) {
            AS50Log.giu("T26: ca 4 cho deu trong -> cho respawn (~24s)");
            AutoUtil.sleep(1000L);
         } else {
            Mob var8 = timQuaiQuanh(var2.xEnd, var2.yEnd, 200, true);
            if (var8 != null) {
               AS50Log.pha("T26_DON_QUAI", "quai id=" + var8.s + " quanh tinh the se huy wait (ne thu linh)");
               this.danhMob(var8);
            } else {
               AS50Log.pha("T26_NHAT_TINH_THE", "tinh the 236 map#" + var2.itemMapID + " tai (" + var2.xEnd + "," + var2.yEnd + ") cach " + var3 + "px");
               Char.move(var2.xEnd, TileMap.findStandY(var2.xEnd, var2.yEnd));
               var1.itemFocus = var2;
               short var9 = var1.ca == null ? -1 : var1.ca.f;
               AS50Log.pkt("pickItem", "DUNG MOT goi cho item map#" + var2.itemMapID + " (goi thu hai trong luc con wait se cong tien do hai lan)");
               AS50Log.choBatDau("T26_WAIT_NHAT", 4500L);
               long var10 = System.currentTimeMillis();
               Service.gI().pickItem(var2.itemMapID);
               AutoUtil.sleep(4500L);
               if (var1.ca != null && var1.ca.a == 1 && var1.ca.f <= var9) {
                  AS50Log.choHong("T26_WAIT_NHAT", System.currentTimeMillis() - var10, 4500L, "dem van " + var9);
                  this.waitHong("T26 tinh the bang", 5);
               } else {
                  this.waitFail = 0;
                  var2.k = true;
                  AS50Log.choXong("T26_WAIT_NHAT", System.currentTimeMillis() - var10, 4500L);
                  AS50Log.evt("T26_BANG", var9 + " -> " + (var1.ca == null ? -1 : var1.ca.f));
               }
            }
         }
      }
   }

   private void cauCa(Char var1) {
      if (TileMap.mapID != 38) {
         this.remap(38, -2, -1, -1);
      } else {
         Item var2;
         if ((var2 = Code.get_item(266)) == null) {
            long var6 = System.currentTimeMillis();
            if (var6 - this.npcAt < 2000L) {
               AutoUtil.sleep(200L);
            } else {
               this.npcAt = var6;
               AS50Log.pha("T32_XIN_CAN", "het can cau 266 -> xin lai mien phi o NPC 20");
               AS50Log.pkt("menu", "npc=20 menu=0 opt=0 (xin can cau 266)");
               bamNpc(20, 0, 0);
               AutoSignal.waitNpcEffect();
            }
         } else {
            AS50Log.pha("T32_CAU", "can 266 slot=" + var2.indexUI + " -> di (180,348), da cau " + this.cauLan + " lan");
            Char.moveToNearStand(180, 348);
            int var3 = var1.ca == null ? -1 : var1.ca.a;
            AS50Log.pkt("useItem", "can cau 266 slot=" + var2.indexUI + " tai (180,348)");
            AS50Log.choBatDau("T32_WAIT_CAU", 4000L);
            long var4 = System.currentTimeMillis();
            Service.gI().useItem(var2.indexUI);
            AutoUtil.sleep(4000L);
            if (var1.ca == null || var1.ca.a != var3) {
               this.waitFail = 0;
               AS50Log.choXong("T32_WAIT_CAU", System.currentTimeMillis() - var4, 4000L);
               AS50Log.evt("T32_XONG_BUOC", "ra guoc sau " + this.cauLan + " lan cau");
            } else if (!Code.check_item(266)) {
               this.waitFail = 0;
               this.cauLan++;
               AS50Log.giu("T32: can da mat = wait chay xong, chi la truot (lan " + this.cauLan + ", ky vong ~50)");
            } else {
               AS50Log.choHong("T32_WAIT_CAU", System.currentTimeMillis() - var4, 4000L, "can 266 VAN CON = wait bi huy giua chung");
               this.waitHong("T32 cau ca", 5);
            }
         }
      }
   }

   private void lamBuoc(int var1, int var2, int var3, int var4) {
      if (TileMap.mapID != var1) {
         AS50Log.giu("DI MAP: " + TileMap.mapID + " -> " + var1 + " (toi noi se chon khu it nguoi)");
         this.henChonKhu(var1);
         this.remap(var1, -1, -1, -1);
      } else if (!this.vaoNhanhNhom(Char.getMyChar(), var1)) {
         if (!this.chonKhuKhiVuaToi(var1)) {
            if (!this.giuDanhChoTapKet()) {
               if (var3 > 0) {
                  this.nhatTheoId(var3);
               } else {
                  this.nhatThuong();
               }

               if (!this.dapDo.tryPickupSafe(this, Char.getMyChar())) {
                  this.danhQuai(var2, var4);
               }
            }
         }
      }
   }

   private int maskCaiDat() {
      return this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh);
   }

   private static int maskNhiemVu() {
      return 3;
   }

   private void danhQuai(int var1, int var2) {
      Char var3 = Char.getMyChar();
      Mob var4 = var3.mobFocus;
      if (var4 == null
         || var4.hp <= 0
         || var4.status == 0
         || var4.status == 1
         || var1 != -1 && var4.s != var1
         || !maskOk(var4.levelBoss, var2)
         || KichYen.checkMob(var4)
         || !conTrenMap(var4)
         || !this.nhom.quaiOk(var4.i, var4.j)) {
         var4 = this.timQuai(var1, var2);
      }

      if (var4 == null) {
         if (this.nhom.dangBam()) {
            this.veTruongKhiHetMucTieu("het quai");
         } else {
            AS50Log.giu(
               "HET QUAI: mobId=" + var1 + " mask=" + var2 + " o map " + TileMap.mapID + " khu " + TileMap.zoneID + " (vMob=" + GameScr.vMob.size() + ")"
            );
            this.doiKhuKhiHetMob();
         }
      } else {
         this.nhom.ghiCoQuai();
         this.danhMob(var4);
      }
   }

   private void danhMob(Mob var1) {
      Char var2 = Char.getMyChar();
      var2.mobFocus = var1;
      if (Res.abs(var2.cx1 - var1.i) > 30 || Res.abs(var2.cy1 - var1.j) > 20) {
         if (Char.move(var1.i, TileMap.findStandY(var1.i, var1.j))) {
            AS50Log.giu(
               "AP SAT quai#"
                  + var1.m
                  + " tpl="
                  + var1.s
                  + " tier="
                  + var1.levelBoss
                  + " hp="
                  + var1.hp
                  + " tai ("
                  + var1.i
                  + ","
                  + var1.j
                  + ") cach "
                  + Res.distance(var2.cx1, var2.cy1, var1.i, var1.j)
                  + "px"
            );
            AutoUtil.sleep(100L);
            return;
         }

         AS50Log.giu("AP SAT HONG quai#" + var1.m + " tpl=" + var1.s + " tai (" + var1.i + "," + var1.j + ") -> van nha engine danh thu");
      }

      this.attack(-1, -1, var1);
   }

   private void veTruongKhiHetMucTieu(String var1) {
      Char var2 = Char.getMyChar();
      if (this.nhom.nenVeTruong(var2)) {
         AS50Log.giu("NHOM_VE_TRUONG: " + var1 + " quanh truong -> buoc ve truong");
         Char.move(this.nhom.ax(), TileMap.findStandY(this.nhom.ax(), this.nhom.ay()));
         AutoUtil.sleep(100L);
      } else {
         AS50Log.giu("NHOM_CHO: " + var1 + " quanh truong -> cho, khong doi khu");
         AutoUtil.sleep(200L);
      }
   }

   private static boolean conTrenMap(Mob var0) {
      for (int var1 = 0; var1 < GameScr.vMob.size(); var1++) {
         if (GameScr.vMob.elementAt(var1) == var0) {
            return true;
         }
      }

      return false;
   }

   private Mob timQuai(int var1, int var2) {
      Char var3 = Char.getMyChar();
      Mob var4 = null;
      int var5 = -1;

      for (int var6 = 0; var6 < GameScr.vMob.size(); var6++) {
         Mob var7;
         if ((var7 = (Mob)GameScr.vMob.elementAt(var6)) != null
            && var7.hp > 0
            && var7.status != 0
            && var7.status != 1
            && (var1 == -1 || var7.s == var1)
            && maskOk(var7.levelBoss, var2)
            && !KichYen.checkMob(var7)
            && this.nhom.quaiOk(var7.i, var7.j)) {
            int var8 = Res.distance(var3.cx1, var3.cy1, var7.i, var7.j);
            if (var5 == -1 || var8 < var5) {
               var5 = var8;
               var4 = var7;
            }
         }
      }

      return var4;
   }

   private static Mob timQuaiQuanh(int var0, int var1, int var2, boolean var3) {
      Char var4 = Char.getMyChar();
      Mob var5 = null;
      int var6 = -1;

      for (int var7 = 0; var7 < GameScr.vMob.size(); var7++) {
         Mob var8;
         if ((var8 = (Mob)GameScr.vMob.elementAt(var7)) != null
            && var8.hp > 0
            && var8.status != 0
            && var8.status != 1
            && !KichYen.checkMob(var8)
            && (!var3 || var8.levelBoss <= 1 && !var8.isBoss)
            && Res.distance(var0, var1, var8.i, var8.j) <= var2) {
            int var9 = Res.distance(var4.cx1, var4.cy1, var8.i, var8.j);
            if (var6 == -1 || var9 < var6) {
               var6 = var9;
               var5 = var8;
            }
         }
      }

      return var5;
   }

   private static boolean maskOk(int var0, int var1) {
      return var1 < 0 || var0 == 0 && (var1 & 1) > 0 || var0 == 1 && (var1 & 2) > 0 || var0 == 2 && (var1 & 4) > 0 || var0 == 3 && (var1 & 8) > 0;
   }

   private void doiKhuKhiHetMob() {
      if (this.nhom.khuDoTruongQuyet()) {
         AS50Log.giu("NHOM_CHAN_DOI_KHU: het quai nhung khu do truong quyet (khu truong " + this.nhom.khuTruong() + ")");
         AutoUtil.sleep(300L);
      } else if (!laDun(TileMap.mapID) && !this.taThu.dangKhoaKhu() && !buocNhayCam(Char.getMyChar())) {
         long var1 = System.currentTimeMillis();
         if (var1 - this.lastMobAttackAt() >= 1000L && var1 - this.doiKhuHongAt >= 30000L && var1 - this.doiKhuAt >= 20000L) {
            this.doiKhuAt = var1;
            byte var3 = TileMap.zoneID;
            AS50Log.evt("DOI_KHU", "het quai -> chon khu it nguoi, dang o khu " + var3 + " map " + TileMap.mapID);
            this.chuyenkhu2(var3);
            if (TileMap.zoneID == var3) {
               this.doiKhuHongAt = System.currentTimeMillis();
               AS50Log.evt("DOI_KHU_HONG", "van o khu " + var3 + " sau " + (System.currentTimeMillis() - var1) + "ms -> backoff 30s");
            } else {
               AS50Log.evt("DOI_KHU_OK", var3 + " -> " + TileMap.zoneID);
            }
         } else {
            AS50Log.giu(
               "DOI KHU HOAN: dwell="
                  + (var1 - this.lastMobAttackAt())
                  + "/1000ms backoffHong="
                  + (this.doiKhuHongAt == 0L ? -1L : var1 - this.doiKhuHongAt)
                  + "/30000ms throttle="
                  + (this.doiKhuAt == 0L ? -1L : var1 - this.doiKhuAt)
                  + "/20000ms"
            );
            AutoUtil.sleep(300L);
         }
      } else {
         AS50Log.giu(
            "DOI KHU BI CAM: "
               + (laDun(TileMap.mapID) ? "dang trong dun" : (this.taThu.dangKhoaKhu() ? "ta thu dang khoa khu %5" : "buoc nhay cam (wait/ho tong)"))
         );
         AutoUtil.sleep(300L);
      }
   }

   void nhatTheoId(int var1) {
      Char var2 = Char.getMyChar();

      for (int var3 = 0; var3 < GameScr.vItemMap.size(); var3++) {
         ItemMap var4;
         if ((var4 = (ItemMap)GameScr.vItemMap.elementAt(var3)) != null
            && !var4.k
            && var4.template != null
            && var4.template.id == var1
            && (Code.solg_hanhtrang() > 1 || var4.template.isUpToUp && Code.check_item(var1))
            && this.nhom.doOk(var4.xEnd, var4.yEnd)
            && !this.nhatMotMon(var2, var4, var1)) {
            return;
         }
      }
   }

   private boolean nhatMotMon(Char var1, ItemMap var2, int var3) {
      this.nhom.ghiCoQuai();
      Char.move(var2.xEnd, TileMap.findStandY(var2.xEnd, var2.yEnd));
      AutoUtil.sleep(100L);
      var1.itemFocus = var2;
      int var4 = 0;

      boolean var5;
      for (var5 = false; var4 < 4 && var2.status != 2 && !var2.k; var4++) {
         Service.gI().pickItem(var2.itemMapID);
         if (AutoSignal.waitPickItem()) {
            var5 = true;
            break;
         }

         if (var1.cHP <= 0) {
            AS50Log.evt("NHAT_BO", "chet giua chung khi nhat id=" + var3);
            return false;
         }
      }

      AS50Log.evt(
         "NHAT",
         "id="
            + var3
            + " map#"
            + var2.itemMapID
            + " tai ("
            + var2.xEnd
            + ","
            + var2.yEnd
            + ") sau "
            + (var4 + 1)
            + " goi, server "
            + (var5 ? "co" : "KHONG")
            + " hoi dap, tui="
            + Code.solg_hanhtrang()
      );
      var2.k = true;
      var2.l = System.currentTimeMillis();
      return true;
   }

   void cayChoNhiemVuNgay(Char var1) {
      this.farmTaiMap(var1, mapCay(var1));
   }

   void danhMobNhiemVuNgay(int var1) {
      this.nhatdo(-1);
      this.danhQuai(var1, 1);
   }

   void danhMobTaThu(int var1) {
      this.danhQuai(var1, 8);
   }

   void donTuiChoNhiemVu(Char var1, int var2) {
      this.donTuiHoacDung(var1, var2);
   }

   private boolean coVatPhamRoi(int var1) {
      for (int var2 = 0; var2 < GameScr.vItemMap.size(); var2++) {
         ItemMap var3;
         if ((var3 = (ItemMap)GameScr.vItemMap.elementAt(var2)) != null
            && !var3.k
            && var3.template != null
            && var3.template.id == var1
            && this.nhom.doOk(var3.xEnd, var3.yEnd)) {
            return true;
         }
      }

      return false;
   }

   private void donTuiHoacDung(Char var1, int var2) {
      if (!SettingNv.oLangHoacTruong()) {
         this.veLangDeBan(var1, var2);
      } else {
         AS50Log.evt("DON_TUI", "can " + var2 + " o, dang co " + Code.solg_hanhtrang());
         if (this.setting.donTui(var1, var2) == 0) {
            this.dung("TUI: het do rac de ban (" + Code.solg_hanhtrang() + "/" + var2 + ")", "Hành trang đầy, không còn đồ để bán — dừng Auto 50");
         }
      }
   }

   private void veLangDeBan(Char var1, int var2) {
      int var3 = SettingNv.langCumNhiemVu(var1);
      if (var3 == 0) {
         var3 = TaskAuto50.mapTruong(var1);
      }

      AS50Log.giu(
         "DON_TUI_VE_LANG: tui "
            + Code.solg_hanhtrang()
            + "/"
            + var2
            + " o, map "
            + TileMap.mapID
            + " khong phai lang/truong -> ve map "
            + var3
            + " roi moi ban"
      );
      if (SettingNv.tuSatOn && this.coTheNgat(var1)) {
         tusat_vdmq();
      } else {
         this.remap(var3, -2, -1, -1);
      }
   }

   private boolean thieuOnDinh(int var1) {
      if (var1 != this.settleKey) {
         this.settleKey = var1;
         this.settleAt = System.currentTimeMillis();
         AS50Log.evt("SETTLE_BAT_DAU", "key=" + var1 + " -> cho 2000ms roi moi ket luan mat vat pham");
      }

      boolean var2 = System.currentTimeMillis() - this.settleAt >= 2000L;
      if (var2) {
         AS50Log.evt("SETTLE_DU", "key=" + var1 + " da on dinh " + (System.currentTimeMillis() - this.settleAt) + "ms");
      }

      return var2;
   }

   private void xoaSettle() {
      this.settleKey = -1;
      this.settleAt = 0L;
   }

   private void waitHong(String var1, int var2) {
      Char var3 = Char.getMyChar();
      int var4 = var3.ctaskId * 100 + (var3.ca == null ? 0 : var3.ca.a);
      if (var4 != this.waitKey) {
         this.waitKey = var4;
         this.waitFail = 0;
      }

      this.waitFail++;
      AS50Log.evt("WAIT_HONG", var1 + " lan " + this.waitFail + "/" + var2 + " (doi khu o " + var2 + ", dung o " + var2 * 2 + ")");
      if (this.waitFail == var2) {
         AS50Log.evt("WAIT_HONG_DOI_KHU", var1 + " " + this.waitFail + " lan lien tiep -> doi khu " + TileMap.zoneID);
         this.chuyenkhu2(TileMap.zoneID);
      } else if (this.waitFail >= var2 * 2) {
         this.dung(var1 + ": van ket sau doi khu (" + this.waitFail + " lan)", "Auto 50 kẹt ở " + var1 + " — dừng auto");
      }
   }

   static int luotChay() {
      return luotChay;
   }

   static void danhDauLuotMoi() {
      luotChay++;
   }

   static int phienKetNoi() {
      return phienKetNoi;
   }

   static boolean giaoDichConHieuLuc(AutoNv var0, int var1, int var2) {
      return var1 == luotChay && phienConHieuLuc(var2) && var0 != null && !var0.daDung && hienTai == var0;
   }

   static void datKhongRo(int var0) {
      khongRoTu = System.currentTimeMillis();
      khongRoPhien = var0;
   }

   static void xoaKhongRo() {
      khongRoTu = 0L;
      khongRoPhien = -1;
   }

   static boolean dangKhoaVaoKhongRo() {
      if (khongRoTu == 0L) {
         return false;
      } else if (khongRoPhien != phienKetNoi) {
         xoaKhongRo();
         return false;
      } else if (System.currentTimeMillis() - khongRoTu >= 60000L) {
         xoaKhongRo();
         return false;
      } else {
         return true;
      }
   }

   static long khongRoConLaiMs() {
      return khongRoTu == 0L ? 0L : 60000L - (System.currentTimeMillis() - khongRoTu);
   }

   static int quyetMacLai(Char var0, int var1, int var2, int var3) {
      if (var1 == 0) {
         return 0;
      } else if (var2 >= 0
         && var0.arrItemBody != null
         && var2 < var0.arrItemBody.length
         && var0.arrItemBody[var2] != null
         && var0.arrItemBody[var2].template.id == var1) {
         return 1;
      } else if (timTrongTui(var0, var1) == null) {
         return 2;
      } else {
         return var3 >= 6 ? 3 : 4;
      }
   }

   static Item timTrongTui(Char var0, int var1) {
      if (var0.arrItemBag == null) {
         return null;
      } else {
         for (int var2 = 0; var2 < var0.arrItemBag.length; var2++) {
            if (var0.arrItemBag[var2] != null && var0.arrItemBag[var2].template.id == var1) {
               return var0.arrItemBag[var2];
            }
         }

         return null;
      }
   }

   static void danhDauPhienMoi() {
      phienKetNoi++;
   }

   private boolean khoiPhucMonDaThao(Char var1) {
      int var2 = this.monThaoRa;
      int var3 = quyetMacLai(var1, var2, this.oThaoRa, this.macLaiThu);
      if (var3 == 0) {
         return false;
      } else if (var3 == 1) {
         AS50Log.evt("MAC_LAI_XONG", "id=" + var2 + " da tro lai o body " + this.oThaoRa + " sau " + this.macLaiThu + " lan gui");
         this.quenMonThaoRa();
         return false;
      } else if (var3 == 2) {
         AS50Log.evt("MAC_LAI_MAT_MON", "id=" + var2 + " khong con o ca tui lan nguoi -> thoi theo doi");
         this.quenMonThaoRa();
         return false;
      } else if (var3 == 3) {
         AS50Log.evt("MAC_LAI_BO", "id=" + var2 + " gui " + 6 + " lan van khong len nguoi -> de trong tui, khong chan vong auto");
         this.quenMonThaoRa();
         return false;
      } else {
         Item var4 = timTrongTui(var1, var2);
         this.macLaiThu++;
         AS50Log.pha(
            "MAC_LAI_MON_DA_THAO",
            "id="
               + var2
               + " +"
               + var4.upgrade
               + " dang o tui slot="
               + var4.indexUI
               + " -> mac lai vao o body "
               + this.oThaoRa
               + " (lan "
               + this.macLaiThu
               + "/"
               + 6
               + ")"
         );
         AS50Log.pkt("useItem", "mac lai id=" + var2 + " slot=" + var4.indexUI + " (slot doc lai tu tui, khong dung slot cu)");
         Service.gI().useItem(var4.indexUI);
         AutoUtil.sleep(1000L);
         return true;
      }
   }

   static boolean phienConHieuLuc(int var0) {
      return var0 == phienKetNoi;
   }

   static boolean ackNangDaVe(Item[] var0) {
      return var0 == null || var0[0] == null;
   }

   static boolean luotNangThanhCong(Item[] var0, Item var1, int var2) {
      return ackNangDaVe(var0) && var1 != null && var1.upgrade > var2;
   }

   static int ketLuotNang(Item[] var0, Item var1, int var2) {
      if (!ackNangDaVe(var0)) {
         return 2;
      } else {
         return luotNangThanhCong(var0, var1, var2) ? 0 : 1;
      }
   }

   static boolean choPhepLuotKe(int var0) {
      return var0 == 1;
   }

   private void macLaiRoiHuy(Char var1) {
      if (this.monThaoRa != 0) {
         AS50Log.evt("EP_HUY_NHUNG_MAC_LAI", "huy giao dich nhung id=" + this.monThaoRa + " dang nam duoi tui -> van mac lai cho nguoi dung");
         this.khoiPhucMonDaThao(var1);
      }
   }

   private void quenMonThaoRa() {
      this.monThaoRa = 0;
      this.oThaoRa = -1;
      this.macLaiThu = 0;
   }

   static Item timLaiMon(Char var0, int var1, int var2) {
      return var2 >= 0
            && var0.arrItemBody != null
            && var2 < var0.arrItemBody.length
            && var0.arrItemBody[var2] != null
            && var0.arrItemBody[var2].template.id == var1
         ? var0.arrItemBody[var2]
         : timTrongTui(var0, var1);
   }

   static boolean conDungO(Char var0, Item var1) {
      return var1 != null && var1.indexUI >= 0 && var1.indexUI < var0.arrItemBag.length && var0.arrItemBag[var1.indexUI] == var1;
   }

   static Item[] gomDa(Char var0, int var1, int var2) {
      if (var1 > 0 && var0.arrItemBag != null) {
         boolean[] var3 = new boolean[var0.arrItemBag.length];
         Item[] var4 = new Item[18];
         int var5 = 0;
         int var6 = var1;

         while (var6 > 0 && var5 < 18) {
            int var7 = -1;
            int var8 = -1;

            for (int var9 = 0; var9 < var0.arrItemBag.length; var9++) {
               int var10;
               if (!var3[var9] && (var10 = trongSoVien(var0, var9, var2)) > 0 && var10 <= var6 && var10 > var8) {
                  var7 = var9;
                  var8 = var10;
               }
            }

            if (var7 < 0) {
               int var12 = Integer.MAX_VALUE;

               for (int var13 = 0; var13 < var0.arrItemBag.length; var13++) {
                  int var11;
                  if (!var3[var13] && (var11 = trongSoVien(var0, var13, var2)) > 0 && var11 < var12) {
                     var12 = var11;
                     var7 = var13;
                     var8 = var11;
                  }
               }
            }

            if (var7 < 0) {
               break;
            }

            var3[var7] = true;
            var4[var5++] = var0.arrItemBag[var7];
            var6 -= var8;
         }

         return var6 > 0 ? null : var4;
      } else {
         return null;
      }
   }

   private static int trongSoVien(Char var0, int var1, int var2) {
      Item var3 = var0.arrItemBag[var1];
      if (var3 != null && var3.template.type == 26 && var3.indexUI == var1) {
         short var4 = var3.template.id;
         return var4 >= 0 && var4 <= var2 && var4 < GameScr.cx.length ? GameScr.cx[var4] : 0;
      } else {
         return 0;
      }
   }

   static int tongTrongSo(Item[] var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.length && var0[var2] != null; var2++) {
         short var3 = var0[var2].template.id;
         if (var3 >= 0 && var3 < GameScr.cx.length) {
            var1 += GameScr.cx[var3];
         }
      }

      return var1;
   }

   static int demVien(Item[] var0) {
      int var1 = 0;

      while (var1 < var0.length && var0[var1] != null) {
         var1++;
      }

      return var1;
   }

   static void traDaVeTui(Char var0) {
      if (GameScr.ca != null) {
         for (int var1 = 0; var1 < GameScr.ca.length; var1++) {
            Item var2 = GameScr.ca[var1];
            if (var2 != null && var2.indexUI >= 0 && var2.indexUI < var0.arrItemBag.length && var0.arrItemBag[var2.indexUI] == null) {
               var0.arrItemBag[var2.indexUI] = var2;
            }

            GameScr.ca[var1] = null;
         }
      }
   }

   boolean epMotMon(Char var1, Item var2, boolean var3, int var4, int var5) {
      int var6 = phienKetNoi;
      int var7 = luotChay;
      short var8 = var2.template.id;
      byte var9 = var2.template.type;
      if (dangKhoaVaoKhongRo()) {
         AS50Log.giu("EP HOAN: luot nang truoc khong ro ket qua, cho model dong bo, con " + khongRoConLaiMs() / 1000L + "s");
         return false;
      } else {
         AS50Log.evt(
            "EP_BAT_DAU",
            "id="
               + var8
               + " +"
               + var2.upgrade
               + "/"
               + var2.getUpMax()
               + (var3 ? " (dang mac)" : " (trong tui)")
               + " canTrongSo="
               + var4
               + " daToiDa=id"
               + var5
               + " coTrongSo="
               + DapDo50.tongTrongSoDa(var1, var5)
               + " yen="
               + var1.yen
               + " map="
               + TileMap.mapID
         );
         if (var3) {
            if (Code.solg_hanhtrang() < 1) {
               AS50Log.evt("EP_BO", "het o thao body xuong tui -> gui nang luc nay se nang nham chi so");
               return false;
            }

            AS50Log.pkt("itemBodyToBag", "thao id=" + var8 + " type=" + var9);
            this.monThaoRa = var8;
            this.oThaoRa = var9;
            this.macLaiThu = 0;
            Service.gI().itemBodyToBag(var9);
            AS50Log.choBatDau("ACK_THAO", 4000L);
            long var10 = System.currentTimeMillis();
            var2 = null;

            while (System.currentTimeMillis() - var10 < 4000L) {
               AutoUtil.sleep(200L);
               if (!giaoDichConHieuLuc(this, var7, var6) || (var2 = Code.get_item(var8)) != null) {
                  break;
               }
            }

            if (var2 == null) {
               AS50Log.choHong(
                  "ACK_THAO", System.currentTimeMillis() - var10, 4000L, "khong thay id=" + var8 + " trong tui -> KHONG gui nang, vong sau doc lai model"
               );
               return false;
            }

            AS50Log.choXong("ACK_THAO", System.currentTimeMillis() - var10, 4000L);
         }

         if (!giaoDichConHieuLuc(this, var7, var6)) {
            AS50Log.evt("EP_BO", "luot chay/phien da doi ngay sau khi thao -> huy giao dich, chua gui packet nang nao");
            this.macLaiRoiHuy(var1);
            return false;
         } else {
            int var14 = var2.upgrade;
            AS50Log.pkt("menu", "npc=6 menu=0 opt=0 (mo tab nang cap)");
            bamNpc(6, 0, 0);
            AutoUtil.sleep(2000L);
            boolean var11 = false;

            for (int var12 = 0; var12 < 2 && !var11; var12++) {
               if (!giaoDichConHieuLuc(this, var7, var6)) {
                  AS50Log.evt("EP_BO", "luot chay/phien da doi giua chung -> dung gui them packet nang");
                  break;
               }

               if ((var2 = timLaiMon(var1, var8, var3 ? var9 : -1)) == null) {
                  AS50Log.evt("EP_BO", "vong " + (var12 + 1) + "/2: khong tim lai duoc id=" + var8 + " trong model");
                  break;
               }

               if (var2.upgrade > var14) {
                  var11 = true;
                  break;
               }

               int var13 = this.guiMotLuotNang(var1, var2, var8, var14, var4, var5, var6, var7, var12);
               if (var13 == 0) {
                  var11 = true;
                  break;
               }

               if (!choPhepLuotKe(var13)) {
                  break;
               }
            }

            GameScr.ci = null;
            if (var3) {
               this.khoiPhucMonDaThao(var1);
            } else if (var11 && var2 != null && var2.template != null && var1.cLevel >= var2.template.level) {
               AS50Log.evt("EP_MAC_LEN", "id=" + var8 + " +" + var2.upgrade + " ep trong tui xong -> mac len (o body " + var9 + ")");
               this.monThaoRa = var8;
               this.oThaoRa = var9;
               this.macLaiThu = 0;
               this.khoiPhucMonDaThao(var1);
            }

            AS50Log.evt(
               var11 ? "EP_OK" : "EP_TRUOT",
               "id="
                  + var8
                  + " +"
                  + var14
                  + " -> +"
                  + (var2 == null ? var14 : var2.upgrade)
                  + " | yen con "
                  + var1.yen
                  + " | da con (id<="
                  + var5
                  + ") trong so "
                  + DapDo50.tongTrongSoDa(var1, var5)
            );
            if (var11) {
               AutoSignal.waitNpcEffect();
            }

            return var11;
         }
      }
   }

   private int guiMotLuotNang(Char var1, Item var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9) {
      Item[] var10 = gomDa(var1, var5, var6);
      if (var10 == null) {
         AS50Log.evt(
            "EP_THIEU_DA",
            "vong "
               + (var9 + 1)
               + "/2: khong dong goi du trong so "
               + var5
               + " trong "
               + 18
               + " o (tong trong so trong tui = "
               + DapDo50.tongTrongSoDa(var1, var6)
               + ") -> KHONG gui luot thieu nguyen lieu"
         );
         return 2;
      } else if (!conDungO(var1, var2)) {
         AS50Log.evt("EP_BO", "mon id=" + var3 + " khong con dung o tui ngay truoc luc gui -> huy luot");
         return 2;
      } else {
         int var11 = demVien(var10);
         int var12 = tongTrongSo(var10);

         for (int var13 = 0; var13 < var11; var13++) {
            if (!conDungO(var1, var10[var13])) {
               AS50Log.evt("EP_BO", "vien da o " + var10[var13].indexUI + " doi cho ngay truoc luc gui -> huy luot");
               return 2;
            }
         }

         if (!giaoDichConHieuLuc(this, var8, var7)) {
            AS50Log.evt("EP_BO", "luot chay/phien doi ngay truoc luc gui -> khong phat packet nang");
            return 2;
         } else {
            GameScr.ca = new Item[18];

            for (int var17 = 0; var17 < var11; var17++) {
               var1.arrItemBag[var10[var17].indexUI] = null;
               GameScr.ca[var17] = var10[var17];
            }

            GameScr.ci = var2;
            AS50Log.pkt(
               "upgradeItem",
               "vong "
                  + (var9 + 1)
                  + "/2: gui MOT lan "
                  + var11
                  + " vien (trong so "
                  + var12
                  + "/"
                  + var5
                  + ") cho id="
                  + var3
                  + " +"
                  + var2.upgrade
                  + " slot="
                  + var2.indexUI
            );
            AS50Log.choBatDau("ACK_NANG", 8000L);
            long var18 = System.currentTimeMillis();

            try {
               Service.gI().upgradeItem(var2, GameScr.ca, false);
            } catch (Throwable var16) {
               AS50Log.evt("EP_GUI_LOI", var16 + " -> packet chua ra mang, tra " + var11 + " vien ve tui");
               traDaVeTui(var1);
               return 2;
            }

            while (GameScr.ca[0] != null && System.currentTimeMillis() - var18 < 8000L) {
               AutoUtil.sleep(200L);
               if (!giaoDichConHieuLuc(this, var8, var7)) {
                  break;
               }
            }

            int var15 = ketLuotNang(GameScr.ca, timLaiMon(var1, var3, this.oThaoRa), var4);
            if (var15 == 2) {
               AS50Log.choHong(
                  "ACK_NANG",
                  System.currentTimeMillis() - var18,
                  8000L,
                  "KHONG RO ket qua - server co the da tieu " + var11 + " vien ma ACK ve muon. KHONG gui them luot nao va KHONG dung lai da trong model"
               );
               donKhayNang();
               datKhongRo(var7);
            } else if (var15 == 0) {
               AS50Log.choXong("ACK_NANG", System.currentTimeMillis() - var18, 8000L);
            } else {
               AS50Log.choXong("ACK_NANG", System.currentTimeMillis() - var18, 8000L);
               AS50Log.evt(
                  "EP_TRUOT_CO_ACK",
                  "server xac nhan luot nay khong len (+" + var4 + " giu nguyen), da tieu " + var11 + " vien -> duoc phep gom da lam luot ke"
               );
            }

            return var15;
         }
      }
   }

   static void donKhayNang() {
      if (GameScr.ca != null) {
         for (int var0 = 0; var0 < GameScr.ca.length; var0++) {
            GameScr.ca[var0] = null;
         }
      }
   }

   void dung(String var1, String var2) {
      if (!this.daDung) {
         this.daDung = true;
         this.lyDoDung = var2;
         AS50Log.evt(this.daHoanTat ? "HOAN_TAT" : "HARD_STOP", var1);
         Code.popup_chat(var2);
         Code.stopAuto50();
      }
   }

   void closeRuntime() {
      this.nhom.xoa();
      this.taThu.traQuyenParty();
      this.nvNgay.reset();
      this.setting.restore();
      SettingNv.xoaTinHieuServer();
      Char var1 = Char.getMyChar();
      if (var1 != null) {
         var1.mobFocus = null;
         var1.itemFocus = null;
      }

      if (hienTai == this) {
         hienTai = null;
      }

      danhDauLuotMoi();
      xoaKhongRo();
      AS50Log.evt(
         "TAT", "cleanup xong" + (this.lyDoDung.length() > 0 ? " | ly do: " + this.lyDoDung : "") + " | da tra Char.dungthucan/Char.du va quyen auto nhom"
      );
      AS50Log.pha("OFF", "cleanup");
   }

   @Override
   protected void resetAfterLogin() {
      this.gateChoAt = 0L;
      this.npcAt = 0L;
      this.jaianBam = 0;
      this.jaianKhuDaChon = false;
      this.waitFail = 0;
      this.waitKey = -1;
      this.doiKhuAt = 0L;
      this.doiKhuHongAt = 0L;
      this.nopThieuOTu = 0L;
      this.nopThieuOAt = 0L;
      this.t9PrepDaGui = false;
      this.t9JoinDaGui = false;
      this.t9JoinAt = 0L;
      this.t9DaDungSach = false;
      this.khuChoMap = 0;
      this.khuChoAt = 0L;
      this.nhom.resetSauLogin();
      this.fiOk = false;
      this.fiCache = -1;
      GameScr.fiNpc25 = 1;
      this.xoaSettle();
      danhDauPhienMoi();
      this.macLaiThu = 0;
      AS50Log.evt(
         "RECONNECT",
         "lam moi state tam: focus, npcAt, wait, gate, task9, settle, doi khu | phien ket noi = "
            + phienKetNoi
            + " | mon cho mac lai = "
            + (this.monThaoRa == 0 ? "khong co" : "id" + this.monThaoRa + " (giu lai de tim lai theo model phien moi)")
      );
      AS50Log.pha("RECONNECT", "dang nhap lai");
      if (this.setting != null) {
         this.setting.resetAfterLogin();
      }

      if (this.dapDo != null) {
         this.dapDo.resetAfterLogin();
      }

      if (this.nvNgay != null) {
         this.nvNgay.resetAfterLogin();
      }

      if (this.taThu != null) {
         this.taThu.resetAfterLogin();
      }
   }

   boolean daHoanTat() {
      return this.daHoanTat;
   }

   public String trangThai() {
      if (this.daDung) {
         return this.daHoanTat ? "Hoàn tất" : "Dừng: " + this.lyDoDung;
      } else {
         return AS50Log.phaHienTai();
      }
   }

   private void logState(Char var1) {
      int var2 = var1.ca == null ? -1 : var1.ca.a;
      long var3 = System.currentTimeMillis();
      if (var1.ctaskId == this.logTask && var2 == this.logIndex && var1.cLevel == this.logLevel) {
         if (var3 - this.logStuckAt > 60000L) {
            this.logStuckAt = var3;
            short var5 = var1.ca == null ? -1 : var1.ca.f;
            boolean var6 = var5 != this.logCount;
            this.logCount = var5;
            Mob var7 = var1.mobFocus;
            AS50Log.evt(
               var6 ? "NHIP_60s" : "KET_60s",
               "dem="
                  + var5
                  + " focus="
                  + (var7 == null ? "null" : "quai#" + var7.m + " tpl=" + var7.s + " hp=" + var7.hp)
                  + " skill="
                  + (Auto.my_skill == null ? "null" : Auto.my_skill.template.id + " tam " + Auto.my_skill.dx + "x" + Auto.my_skill.dy)
                  + " quaiTrenMap="
                  + GameScr.vMob.size()
                  + " doRoi="
                  + GameScr.vItemMap.size()
            );
         }
      } else {
         if (var1.ctaskId != this.logTask || var2 != this.logIndex) {
            this.jaianLuot = 0;
            this.jaianCoClone = false;
            this.jaianKhuDaChon = false;
         }

         this.logTask = var1.ctaskId;
         this.logIndex = var2;
         this.logLevel = var1.cLevel;
         this.logStuckAt = var3;
         AS50Log.evt("TIEN_TRINH", "task=" + this.logTask + " buoc=" + this.logIndex + " lv=" + this.logLevel + " phai=" + var1.nClass.a);
      }
   }

   @Override
   public String toString() {
      Char var1 = Char.getMyChar();
      return var1 == null ? "Auto 50" : "Auto 50: lv " + var1.cLevel + "/" + 50 + " - task " + var1.ctaskId;
   }
}
