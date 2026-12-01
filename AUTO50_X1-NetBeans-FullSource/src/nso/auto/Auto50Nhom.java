package nso.auto;

import nso.model.Char;
import nso.model.Party;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.Res;
import nso.world.Npc;
import nso.world.TileMap;

final class Auto50Nhom {
   static final String TIEN_TO = "as50";
   static final long NHIP_PHAT_MS = 10000L;
   static final long HAN_TIN_HIEU_MS = 25000L;
   static final int BK_QUAI = 200;
   static final int BK_DO = 250;
   static final int BK_VUNG = 250;
   static final int VE_DX = 120;
   static final int VE_DY = 80;
   static final long VE_GAP_MS = 700L;
   static final long BAM_RANH_MS = 30000L;
   static final int DOI_KHU_MAX = 3;
   static final long DOI_KHU_NGHI_MS = 60000L;
   static final long TAP_KET_MAX_MS = 30000L;
   static final long TAP_KET_CHO_TIN_MS = 3000L;
   static final int THANH_VIEN_MAX = 5;
   static final int TT_RIENG = 0;
   static final int TT_THEO_KHU = 1;
   static final int TT_CUNG_KHU = 2;
   static final int TT_BAM = 3;
   private int trangThai = 0;
   private int ax;
   private int ay;
   private boolean trongVung;
   private int khuTruong = -1;
   private String lyDo = "";
   private int truongPhatCho;
   private Auto50NhomPolicy.YDinh ydDaPhat;
   private int khuDaPhat = -1;
   private long phatAt;
   private int siSoCu;
   private String sigTu;
   private int sigLoai;
   private int sigTask;
   private int sigBuoc;
   private int sigMap;
   private int sigKhu;
   private int sigLv;
   private long sigAt;
   private String chuKyBam = "";
   private boolean bamBo;
   private long coQuaiAt;
   private long veTruongAt;
   private int dkMap = -1;
   private int dkKhu = -1;
   private int dkLan;
   private long dkNghiToi;
   private String mCu = "";
   private long mAt;
   private boolean mDangNhom;
   private final String[] tvTen = new String[5];
   private final int[] tvLoai = new int[5];
   private final int[] tvTask = new int[5];
   private final int[] tvBuoc = new int[5];
   private final int[] tvMap = new int[5];
   private final int[] tvKhu = new int[5];
   private final boolean[] tvSanSang = new boolean[5];
   private final long[] tvAt = new long[5];
   private String tkKhoa = "";
   private long tkMoAt;
   private String tkXongKhoa = "";
   private boolean giuDanh;
   private String logCu = "";

   int trangThai() {
      return this.trangThai;
   }

   boolean dangBam() {
      return this.trangThai == 3;
   }

   boolean khuDoTruongQuyet() {
      return this.trangThai != 0;
   }

   int khuTruong() {
      return this.khuTruong;
   }

   void batDauTick() {
      this.trangThai = 0;
      this.ax = 0;
      this.ay = 0;
      this.trongVung = false;
      this.khuTruong = -1;
      this.lyDo = "";
      this.truongPhatCho = 0;
      this.giuDanh = false;
   }

   boolean giuDanh() {
      return this.giuDanh;
   }

   void nhan(String var1, String[] var2) {
      Char var3 = Char.getMyChar();
      if (var3 != null && var3.cName != null && var1 != null && !var1.equals(var3.cName) && var2 != null && var2.length >= 2) {
         if (var2[1].equals("L")) {
            this.nhanL(var1, var2);
         } else if (var2[1].equals("M")) {
            this.nhanM(var1, var2);
         }
      }
   }

   private void nhanM(String var1, String[] var2) {
      if (Auto.isLeader() && chiSoTrongNhom(var1) > 0) {
         int[] var3 = docSo(var2, 2, 6);
         if (var3 != null && var3[0] >= 0 && var3[0] <= 3 && var3[4] >= 0) {
            int var4 = this.oThanhVien(var1);
            this.tvTen[var4] = var1;
            this.tvLoai[var4] = var3[0];
            this.tvTask[var4] = var3[1];
            this.tvBuoc[var4] = var3[2];
            this.tvMap[var4] = var3[3];
            this.tvKhu[var4] = var3[4];
            this.tvSanSang[var4] = var3[5] == 1;
            this.tvAt[var4] = System.currentTimeMillis();
            AS50Log.giu(
               "NHOM_NHAN_M tu "
                  + var1
                  + ": "
                  + Auto50NhomPolicy.tenLoai(var3[0])
                  + " t"
                  + var3[1]
                  + " b"
                  + var3[2]
                  + " map"
                  + var3[3]
                  + " khu"
                  + var3[4]
                  + " san sang="
                  + var3[5]
            );
         }
      }
   }

   static int chiSoTrongNhom(String var0) {
      for (int var1 = 0; var1 < GameScr.vParty.size(); var1++) {
         Party var2 = (Party)GameScr.vParty.elementAt(var1);
         if (var2 != null && var0.equals(var2.d)) {
            return var1;
         }
      }

      return -1;
   }

   private int oThanhVien(String var1) {
      int var2 = -1;
      int var3 = 0;

      for (int var4 = 0; var4 < 5; var4++) {
         if (var1.equals(this.tvTen[var4])) {
            return var4;
         }

         if (this.tvTen[var4] == null && var2 < 0) {
            var2 = var4;
         }

         if (this.tvAt[var4] < this.tvAt[var3]) {
            var3 = var4;
         }
      }

      return var2 >= 0 ? var2 : var3;
   }

   private void nhanL(String var1, String[] var2) {
      if (!Auto.isLeader() && GameScr.vParty.size() != 0 && var1.equals(((Party)GameScr.vParty.firstElement()).d)) {
         if (Code.ig_lead == null || Code.ig_lead.equals(var1)) {
            int[] var3 = docSo(var2, 2, 6);
            if (var3 != null && var3[0] >= 1 && var3[0] <= 3 && var3[3] >= 0 && var3[4] >= 0 && var3[5] > 0) {
               this.sigTu = var1;
               this.sigLoai = var3[0];
               this.sigTask = var3[1];
               this.sigBuoc = var3[2];
               this.sigMap = var3[3];
               this.sigKhu = var3[4];
               this.sigLv = var3[5];
               this.sigAt = System.currentTimeMillis();
               AS50Log.giu(
                  "NHOM_NHAN tu "
                     + var1
                     + ": "
                     + Auto50NhomPolicy.tenLoai(var3[0])
                     + " t"
                     + var3[1]
                     + " b"
                     + var3[2]
                     + " map"
                     + var3[3]
                     + " khu"
                     + var3[4]
                     + " lv"
                     + var3[5]
               );
            }
         }
      }
   }

   static int[] docSo(String[] var0, int var1, int var2) {
      if (var0 != null && var0.length >= var1 + var2) {
         int[] var3 = new int[var2];

         for (int var4 = 0; var4 < var2; var4++) {
            try {
               var3[var4] = Integer.parseInt(var0[var1 + var4]);
            } catch (Exception var6) {
               return null;
            }
         }

         return var3;
      } else {
         return null;
      }
   }

   boolean coTinHieuConHan(long var1) {
      return this.sigAt > 0L && var1 - this.sigAt <= 25000L;
   }

   void dongBo(Char var1, Auto50NhomPolicy.YDinh var2, boolean var3, boolean var4) {
      if (var2 != null && !var2.laRieng()) {
         if (!Code.autoPtOn || Code.ig_lead == null || GameScr.vParty.size() <= 1) {
            this.rieng("khong co nhom (autoPtOn=" + Code.autoPtOn + ", ig_lead=" + Code.ig_lead + ", party=" + GameScr.vParty.size() + ")");
         } else if (Auto.check_dead(var1) || AutoNv.laDun(TileMap.mapID) || var4) {
            this.rieng("chet / dun / khoa ta thu");
         } else if (Auto.isLeader()) {
            this.truongTick(var1, var2, var3);
         } else {
            this.thanhVienTick(var1, var2);
            this.phatMNeuCan(var1, var2);
         }
      } else {
         this.rieng("y dinh RIENG");
      }
   }

   private void phatMNeuCan(Char var1, Auto50NhomPolicy.YDinh var2) {
      boolean var3 = this.trangThai != 0;
      if (var3 || this.mDangNhom) {
         this.mDangNhom = var3;
         boolean var4 = var3 && this.trangThai == 3 && this.trongVung && !Auto.check_dead(var1);
         String var5 = "as50 M " + (var3 ? var2.loai : 0) + " " + var2.task + " " + var2.buoc + " " + var2.map + " " + TileMap.zoneID + " " + (var4 ? 1 : 0);
         long var6 = System.currentTimeMillis();
         if (!var5.equals(this.mCu) || var6 - this.mAt >= 10000L) {
            this.mCu = var5;
            this.mAt = var6;
            AS50Log.pkt("chatParty", "NHOM_TV_PHAT \"" + var5 + "\"");

            try {
               Service.gI().chatParty(var5);
            } catch (Throwable var9) {
            }
         }
      }
   }

   private void rieng(String var1) {
      this.trangThai = 0;
      this.lyDo = var1;
      this.flip("RIENG: " + var1);
   }

   private void truongTick(Char var1, Auto50NhomPolicy.YDinh var2, boolean var3) {
      int var4 = GameScr.vParty.size();
      if (TileMap.mapID == var2.map && !var3) {
         long var5 = System.currentTimeMillis();
         byte var7 = TileMap.zoneID;
         boolean var8 = !var2.bang(this.ydDaPhat) || var7 != this.khuDaPhat;
         boolean var9 = var4 > this.siSoCu;
         this.siSoCu = var4;
         if (var8 || var9 || var5 - this.phatAt >= 10000L) {
            this.ydDaPhat = var2;
            this.khuDaPhat = var7;
            this.phatAt = var5;
            String var10 = "as50 L " + var2.loai + " " + var2.task + " " + var2.buoc + " " + var2.map + " " + var7 + " " + var1.cLevel;
            AS50Log.pkt(
               "chatParty",
               "NHOM_TRUONG_PHAT \"" + var10 + "\" (nhom " + var4 + ", ly do: " + (var8 ? "doi y dinh/khu" : (var9 ? "co nguoi moi" : "nhip 10s")) + ")"
            );
            Service.gI().chatParty(var10);
         }

         this.truongPhatCho = var4 - 1;
         this.tapKetTick(var1, var2, var7, var4, var5);
         this.flip("TRUONG phat " + var2 + " khu" + var7 + (this.giuDanh ? " | GIU DANH cho tap ket" : ""));
      } else {
         this.siSoCu = var4;
         this.rieng("truong chua on dinh (map " + TileMap.mapID + "/" + var2.map + ", doi khu do=" + var3 + ")");
      }
   }

   void tapKetTick(Char var1, Auto50NhomPolicy.YDinh var2, int var3, int var4, long var5) {
      this.giuDanh = false;
      if (var2.loai != 2 && var2.loai != 3) {
         this.tkMoAt = 0L;
      } else {
         String var7 = var2.task + ":" + var2.buoc + ":" + var3;
         if (!var7.equals(this.tkXongKhoa)) {
            if (var4 <= 1) {
               this.tkXongKhoa = var7;
            } else {
               if (!var7.equals(this.tkKhoa) || this.tkMoAt == 0L) {
                  this.tkKhoa = var7;
                  this.tkMoAt = var5;
                  AS50Log.evt("NHOM_TAP_KET_MO", "t" + var2.task + " b" + var2.buoc + " khu " + var3 + " -> giu danh cho nhom, toi da " + 30L + "s");
               }

               int var8 = 0;
               int var9 = 0;

               for (int var10 = 0; var10 < 5; var10++) {
                  if (this.tvTen[var10] != null
                     && var5 - this.tvAt[var10] <= 25000L
                     && chiSoTrongNhom(this.tvTen[var10]) > 0
                     && this.tvLoai[var10] == var2.loai
                     && this.tvTask[var10] == var2.task
                     && this.tvBuoc[var10] == var2.buoc
                     && this.tvMap[var10] == var2.map) {
                     var8++;
                     if (!this.tvSanSang[var10] || this.tvKhu[var10] != var3 || !thayGanMinh(var1, this.tvTen[var10])) {
                        var9++;
                     }
                  }
               }

               long var13 = var5 - this.tkMoAt;
               String var12 = null;
               if (var13 >= 30000L) {
                  var12 = "het gio";
               } else if (var13 >= 3000L && var8 == 0) {
                  var12 = "khong ai cung buoc";
               } else if (var8 > 0 && var9 == 0) {
                  var12 = "du mat " + var8 + " nguoi";
               }

               if (var12 != null) {
                  this.tkXongKhoa = var7;
                  this.tkMoAt = 0L;
                  AS50Log.evt("NHOM_TAP_KET_THA", "t" + var2.task + " b" + var2.buoc + " khu " + var3 + " sau " + var13 / 1000L + "s (" + var12 + ")");
               } else {
                  this.giuDanh = true;
               }
            }
         }
      }
   }

   private static boolean thayGanMinh(Char var0, String var1) {
      for (int var2 = 0; var2 < GameScr.vCharInMap.size(); var2++) {
         Char var3 = (Char)GameScr.vCharInMap.elementAt(var2);
         if (var3 != null && var3 != var0 && var1.equals(var3.cName)) {
            return trongBanKinh(var3.cx1, var3.cy1, var0.cx1, var0.cy1, 250);
         }
      }

      return false;
   }

   void datThanhVienChoTest(String var1, int var2, int var3, int var4, int var5, int var6, boolean var7, long var8) {
      int var10 = this.oThanhVien(var1);
      this.tvTen[var10] = var1;
      this.tvLoai[var10] = var2;
      this.tvTask[var10] = var3;
      this.tvBuoc[var10] = var4;
      this.tvMap[var10] = var5;
      this.tvKhu[var10] = var6;
      this.tvSanSang[var10] = var7;
      this.tvAt[var10] = var8;
   }

   String tinMCuoi() {
      return this.mCu;
   }

   boolean coThanhVien(String var1) {
      for (int var2 = 0; var2 < 5; var2++) {
         if (var1.equals(this.tvTen[var2])) {
            return true;
         }
      }

      return false;
   }

   private void thanhVienTick(Char var1, Auto50NhomPolicy.YDinh var2) {
      long var3 = System.currentTimeMillis();
      if (!this.coTinHieuConHan(var3)) {
         this.rieng("khong co tin hieu truong trong 25s");
      } else {
         Party var5 = (Party)GameScr.vParty.firstElement();
         if (this.sigTu == null || !this.sigTu.equals(var5.d)) {
            this.rieng("tin hieu tu " + this.sigTu + " khong phai truong hien tai " + var5.d);
         } else if (!Auto50NhomPolicy.tuongThich(var2, this.sigLoai, this.sigTask, this.sigBuoc, this.sigMap, this.sigLv, var1.cLevel)) {
            this.rieng(
               "lech: minh "
                  + var2
                  + " / truong "
                  + Auto50NhomPolicy.tenLoai(this.sigLoai)
                  + " t"
                  + this.sigTask
                  + " b"
                  + this.sigBuoc
                  + " map"
                  + this.sigMap
                  + " lv"
                  + this.sigLv
            );
         } else if (TileMap.mapID != this.sigMap) {
            this.rieng("chua toi map " + this.sigMap + ", tu di duong rieng");
         } else {
            this.khuTruong = this.sigKhu;
            String var6 = this.sigTask + ":" + this.sigBuoc + ":" + this.sigKhu;
            if (!var6.equals(this.chuKyBam)) {
               this.chuKyBam = var6;
               this.bamBo = false;
               this.coQuaiAt = var3;
            }

            if (TileMap.zoneID != this.sigKhu) {
               this.trangThai = 1;
               this.flip("THEO_KHU " + TileMap.zoneID + " -> " + this.sigKhu);
            } else {
               Char var7 = timTruongTrenMap(var1, var5.a);
               if (var7 == null) {
                  this.coQuaiAt = var3;
                  this.trangThai = 2;
                  this.flip("CUNG_KHU " + this.sigKhu + ", chua thay truong tren map");
               } else if (this.bamBo) {
                  this.trangThai = 2;
                  this.flip("CUNG_KHU " + this.sigKhu + ", tam bo bam (lau khong co quai quanh truong)");
               } else if (var3 - this.coQuaiAt > 30000L) {
                  this.bamBo = true;
                  this.trangThai = 2;
                  AS50Log.evt("NHOM_BO_BAM", "30s khong co quai/do hop le quanh truong -> danh tu do trong khu " + this.sigKhu + ", khong tu doi khu");
               } else {
                  this.trangThai = 3;
                  this.ax = var7.cx1;
                  this.ay = var7.cy1;
                  this.trongVung = trongBanKinh(var1.cx1, var1.cy1, this.ax, this.ay, 250);
                  this.flip(
                     "BAM truong "
                        + var5.d
                        + " khu"
                        + this.sigKhu
                        + " "
                        + Auto50NhomPolicy.tenLoai(this.sigLoai)
                        + " t"
                        + this.sigTask
                        + " b"
                        + this.sigBuoc
                        + (this.trongVung ? "" : " (dang toi)")
                  );
               }
            }
         }
      }
   }

   private static Char timTruongTrenMap(Char var0, int var1) {
      for (int var2 = 0; var2 < GameScr.vCharInMap.size(); var2++) {
         Char var3 = (Char)GameScr.vCharInMap.elementAt(var2);
         if (var3 != null && var3 != var0 && var3.idChar == var1 && var3.idChar != var0.idChar) {
            return var3;
         }
      }

      return null;
   }

   static boolean trongBanKinh(int var0, int var1, int var2, int var3, int var4) {
      return Res.abs(var0 - var2) <= var4 && Res.abs(var1 - var3) <= var4;
   }

   boolean quaiOk(int var1, int var2) {
      return this.trangThai != 3 || trongBanKinh(var1, var2, this.ax, this.ay, 200);
   }

   boolean doOk(int var1, int var2) {
      return this.trangThai != 3 || trongBanKinh(var1, var2, this.ax, this.ay, 250);
   }

   void ghiCoQuai() {
      this.coQuaiAt = System.currentTimeMillis();
   }

   static boolean canVeTruong(int var0, int var1) {
      return Res.abs(var0) > 120 || Res.abs(var1) > 80;
   }

   boolean nenVeTruong(Char var1) {
      if (this.trangThai == 3 && canVeTruong(var1.cx1 - this.ax, var1.cy1 - this.ay)) {
         long var2 = System.currentTimeMillis();
         if (var2 - this.veTruongAt < 700L) {
            return false;
         } else {
            this.veTruongAt = var2;
            return true;
         }
      } else {
         return false;
      }
   }

   int ax() {
      return this.ax;
   }

   int ay() {
      return this.ay;
   }

   boolean dkChoPhepGui(int var1, int var2, long var3) {
      if (var1 != this.dkMap || var2 != this.dkKhu) {
         this.dkMap = var1;
         this.dkKhu = var2;
         this.dkLan = 0;
         this.dkNghiToi = 0L;
      }

      return var3 >= this.dkNghiToi;
   }

   void dkGhiKetQua(boolean var1, long var2) {
      if (var1) {
         this.dkLan = 0;
         this.dkNghiToi = 0L;
      } else {
         this.dkLan++;
         if (this.dkLan >= 3) {
            this.dkNghiToi = var2 + 60000L;
            this.dkLan = 0;
         }
      }
   }

   int dkLan() {
      return this.dkLan;
   }

   long dkNghiToi() {
      return this.dkNghiToi;
   }

   private void dkNghi(long var1, String var3) {
      this.dkNghiToi = var1 + 60000L;
      this.dkLan = 0;
      AS50Log.evt("NHOM_THEO_KHU_NGHI", var3 + " -> nghi " + 60L + "s, danh tai khu " + TileMap.zoneID);
   }

   boolean theoKhuTruong() {
      long var1 = System.currentTimeMillis();
      int var3 = this.khuTruong;
      if (!this.dkChoPhepGui(TileMap.mapID, var3, var1)) {
         this.trangThai = 2;
         this.flip("CUNG_KHU (dang nghi doi khu, khu truong " + var3 + ")");
         return false;
      } else {
         Char var4 = Char.getMyChar();
         if (!Auto.isDead() && var4 != null) {
            int var5;
            if ((var5 = Code.index_item(37)) == -1) {
               var5 = Code.index_item(35);
            }

            long var6 = Auto.zoneGateRemainMs(var5 != -1);
            if (var6 > 0L) {
               AS50Log.giu("NHOM_THEO_KHU cho CD doi khu (khu " + TileMap.zoneID + " -> " + var3 + ")");
               AutoUtil.sleep(100L);
               return true;
            } else {
               Npc var8 = GameScr.npc_i(13);
               if (var8 != null && var8.statusMe != 15) {
                  if (var5 == -1) {
                     if (Res.abs(var8.cx1 - var4.cx1) > 22 || Res.abs(var8.cy1 - var4.cy1) > 22) {
                        Char.move(var8.cx1, var8.cy1);
                        AutoUtil.sleep(100L);
                     }

                     if (Res.abs(var8.cx1 - var4.cx1) > 22 || Res.abs(var8.cy1 - var4.cy1) > 22) {
                        AS50Log.giu("NHOM_THEO_KHU di toi cot NPC13 x" + var8.cx1);
                        return true;
                     }
                  }
               } else if (var5 == -1
                  || TileMap.mapID != 99
                     && TileMap.mapID != 103
                     && TileMap.mapID != 134
                     && TileMap.mapID != 135
                     && TileMap.mapID != 136
                     && TileMap.mapID != 137) {
                  this.dkNghi(var1, "map " + TileMap.mapID + " khong co cot NPC13 va khong co lenh bai 37/35");
                  this.trangThai = 2;
                  return false;
               }

               if (Auto.autoStopped()) {
                  return true;
               } else {
                  byte var9 = TileMap.zoneID;
                  AS50Log.pkt(
                     "requestChangeZone",
                     "NHOM_THEO_KHU " + var9 + " -> " + var3 + " lan " + (this.dkLan + 1) + "/" + 3 + " (lenh bai=" + (var5 != -1 ? "co" : "khong") + ")"
                  );
                  boolean var10 = Auto.guiDoiKhuVaCho(var3, var5);
                  this.dkGhiKetQua(var10, System.currentTimeMillis());
                  if (var10) {
                     AS50Log.evt("NHOM_THEO_KHU_OK", var9 + " -> " + TileMap.zoneID);
                  } else {
                     AS50Log.evt("NHOM_THEO_KHU_HONG", "van o khu " + TileMap.zoneID + (this.dkNghiToi > var1 ? " -> du 3 lan, nghi 60s" : ""));
                  }

                  return true;
               }
            }
         } else {
            return true;
         }
      }
   }

   void resetSauLogin() {
      this.sigAt = 0L;
      this.sigTu = null;
      this.ydDaPhat = null;
      this.khuDaPhat = -1;
      this.phatAt = 0L;
      this.siSoCu = 0;
      this.chuKyBam = "";
      this.bamBo = false;
      this.coQuaiAt = 0L;
      this.veTruongAt = 0L;
      this.dkMap = -1;
      this.dkKhu = -1;
      this.dkLan = 0;
      this.dkNghiToi = 0L;
      this.mCu = "";
      this.mAt = 0L;
      this.mDangNhom = false;

      for (int var1 = 0; var1 < 5; var1++) {
         this.tvTen[var1] = null;
         this.tvAt[var1] = 0L;
      }

      this.tkKhoa = "";
      this.tkMoAt = 0L;
      this.tkXongKhoa = "";
      this.batDauTick();
      this.logCu = "";
   }

   void xoa() {
      this.resetSauLogin();
   }

   String moTa() {
      switch (this.trangThai) {
         case 1:
            return "Nhóm: theo trưởng sang khu " + this.khuTruong;
         case 2:
            return "Nhóm: cùng khu " + this.khuTruong + " với trưởng";
         case 3:
            return "Thành viên theo trưởng khu " + this.khuTruong + (this.trongVung ? "" : " (đang tới)");
         default:
            return this.truongPhatCho > 0 ? "Trưởng nhóm gửi lệnh cho " + this.truongPhatCho + " người" : null;
      }
   }

   private void flip(String var1) {
      if (!var1.equals(this.logCu)) {
         this.logCu = var1;
         AS50Log.evt("NHOM", var1);
      }
   }
}
