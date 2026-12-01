package nso.auto;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Vector;
import nso.model.Char;
import nso.model.Item;
import nso.model.Skill;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.Res;
import nso.world.Npc;
import nso.world.TileMap;

public final class SettingNv {
   public static final String KEY_CFG = "As50Cfg";
   public static final String KEY_STATE = "As50St";
   private static final int SCHEMA = 2;
   public static final int LEVEL_DICH = 50;
   public static int phai = 1;
   public static boolean tuSatOn = true;
   public static boolean thucAnOn = true;
   public static boolean tiemNangOn = true;
   public static boolean kyNangOn = true;
   public static int yenGiu = 10000;
   public static boolean dapDoOn = true;
   public static boolean logoutOn = true;
   public static boolean banDaOn = true;
   public static int[] tiemNang = new int[]{5, 0, 3, 2};
   public static String kyNangRule = "";
   private static int[][] kyNangParsed = null;
   private static boolean cfgLoaded = false;
   private static boolean cfgCoRecord = false;
   private static final int[][] TN_PHAI = new int[][]{{5, 0, 4, 1}, {5, 0, 4, 1}, {0, 0, 3, 7}, {5, 0, 4, 1}, {0, 0, 4, 6}, {6, 0, 4, 0}, {0, 0, 4, 6}};
   private static final int[][] KN_THUONG = new int[][]{{10, 10, 15, 25}, {30, 30}, {50, 50, 60}};
   private static final int[][] KN_QUAT = new int[][]{{10, 10, 15, 20}, {30, 30, 35}, {50, 50, 60}};
   static final int[] SACH_BASE = new int[]{0, 40, 49, 58, 67, 76, 85};
   static final int[] SACH_LV15 = new int[]{-1, 41, 50, 59, 68, 77, 86};
   static final int[] SACH_LV20 = new int[]{-1, 42, 51, 60, 69, 78, 87};
   static final int[] VUKHI_PHAI = new int[]{0, 94, 114, 99, 109, 105, 119};
   private static final int[] LANG_LUU = new int[]{
      0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 32, 32, 32, 32, 32, 32, 32, 48, 48, 48, 48, 10, 10, 10, 10, 10
   };
   static final int BINH_MUA_T20 = 50;
   static final int BINH_VAO_T20 = 40;
   static final int BINH_MUA_T23 = 100;
   static final int BINH_VAO_T23 = 80;
   static final int BINH_ID_T20 = 14;
   static final int BINH_ID_T23 = 15;
   private static final int SHOP_IDX_BINH_NHO = 1;
   private static final int SHOP_IDX_BINH_VUA = 2;
   private static final int GIA_BINH_NHO = 300;
   private static final int GIA_BINH_VUA = 500;
   private static volatile boolean thieuYen = false;
   private static volatile int yenLucThieu = 0;
   private static volatile int oCanThem = 0;
   private boolean stLoaded = false;
   private String stName = null;
   private int langLuu = 0;
   private int muaMask = 0;
   private boolean snapped = false;
   private boolean sDungThucAn;
   private int sBandThucAn;
   private long logChetAt = 0L;
   private long banDaAt = 0L;
   private long congDiemAt = 0L;
   private int knAckId = -1;
   private int knAckPoint = 0;
   private int knAckSPoint = 0;
   private long knAckAt = 0L;
   private boolean knChuaAp = false;
   private long tuiSachAt = 0L;
   private long macVkAt = 0L;
   private long macVkNghiAt = 0L;
   private int macVkFail = 0;
   private long banDoCuAt = 0L;
   private long donRacGuiAt = 0L;
   private int donRacOLucGui = -1;
   private int donRacFail = 0;
   private long donTuiAt = 0L;
   private long luuAt = 0L;
   private long cho5At = 0L;
   private long muaBinhTuSatAt = 0L;
   private long binhAt = 0L;
   private int binhTruoc = 0;
   private int binhFail = 0;
   private long binhNghiAt = 0L;
   private long loBinhAt = 0L;
   private int loBinhTruoc = 0;
   private int loBinhFail = 0;
   private long loBinhNghiAt = 0L;
   private long loBinhTuSatAt = 0L;
   private long muaAt = 0L;
   private int muaFail = 0;
   private long muaNghiAt = 0L;
   private long muaTuSatAt = 0L;
   private long dungHpAt = 0L;
   private long dungMpAt = 0L;
   private int catNgocCho = 0;
   private long catNgocAt = 0L;
   private long catNgocTuSatAt = 0L;
   private boolean catNgocBoQua = false;

   private static int[] muaCfg(int var0) {
      if (var0 == 13) {
         return new int[]{1, 14, 6, 19, 20, 5};
      } else if (var0 == 17) {
         return new int[]{1, 14, -1, -1, 50, 15};
      } else {
         return var0 == 19 ? new int[]{1, 14, -1, -1, 20, 5} : null;
      }
   }

   public static void baoThieuYen(int var0) {
      thieuYen = true;
      yenLucThieu = var0;
      AS50Log.evt("YEN_THIEU", "server bao khong du yen (yen=" + var0 + ") -> khoa moi viec mua toi khi yen TANG");
   }

   static boolean dangHetYen(Char var0) {
      if (!thieuYen) {
         return false;
      } else if (var0.yen > yenLucThieu) {
         thieuYen = false;
         AS50Log.evt("YEN_DU_LAI", yenLucThieu + " -> " + var0.yen + ", mo lai quyen mua");
         return false;
      } else {
         return true;
      }
   }

   public static void baoThieuO(int var0) {
      if (var0 > oCanThem) {
         oCanThem = var0;
         AS50Log.evt("TUI_SERVER_DOI_O", var0 + " o trong (dang co " + AS50Log.oTrong() + ")");
      }
   }

   static int oCanThem() {
      return oCanThem;
   }

   static void xoaYeuCauO() {
      oCanThem = 0;
   }

   public static void xoaTinHieuServer() {
      thieuYen = false;
      yenLucThieu = 0;
      oCanThem = 0;
   }

   public static void xuLyTextServer(String var0) {
      if (var0 != null && var0.length() != 0) {
         if (var0.indexOf("Không đủ Yên") < 0 && var0.indexOf("không đủ yên") < 0 && var0.indexOf("Không đủ yên") < 0) {
            if (var0.indexOf("chỗ trống") >= 0 || var0.indexOf("ô trống") >= 0 || var0.indexOf("ít nhất") >= 0 || var0.indexOf("Hành trang đầy") >= 0) {
               baoThieuO(soOTrongText(var0));
            }
         } else {
            Char var1 = Char.getMyChar();
            baoThieuYen(var1 == null ? 0 : var1.yen);
         }
      }
   }

   private static int soOTrongText(String var0) {
      for (int var1 = 0; var1 < var0.length(); var1++) {
         char var2 = var0.charAt(var1);
         if (var2 >= '0' && var2 <= '9') {
            int var3 = 0;

            while (var1 < var0.length() && (var2 = var0.charAt(var1)) >= '0' && var2 <= '9') {
               var3 = var3 * 10 + (var2 - '0');
               var1++;
               if (var3 > 40) {
                  return 4;
               }
            }

            return var3 > 0 ? var3 : 4;
         }
      }

      return 4;
   }

   public static int phaiHieuLuc() {
      Char var0 = Char.getMyChar();
      int var1 = var0 != null && var0.nClass != null ? var0.nClass.a : 0;
      if (var1 >= 1 && var1 <= 6) {
         return var1;
      } else {
         return phai >= 1 && phai <= 6 ? phai : 1;
      }
   }

   public static int[] tiemNangTheoPhai(int var0) {
      return TN_PHAI[var0 >= 1 && var0 <= 6 ? var0 : 1];
   }

   public static int[][] kyNangTheoPhai(int var0) {
      return var0 == 6 ? KN_QUAT : KN_THUONG;
   }

   public static String moTaKyNang(int var0) {
      int[][] var1 = kyNangTheoPhai(var0);
      StringBuffer var2 = new StringBuffer();

      for (int var3 = 0; var3 < var1.length; var3++) {
         if (var3 > 0) {
            var2.append(" | ");
         }

         var2.append("lv").append(var1[var3][0]).append(": ");

         for (int var4 = 1; var4 < var1[var3].length; var4++) {
            if (var4 > 1) {
               var2.append(",");
            }

            var2.append(var1[var3][var4]);
         }
      }

      return var2.toString();
   }

   public static String ruleTheoPhai(int var0) {
      int[][] var1 = kyNangTheoPhai(var0);
      StringBuffer var2 = new StringBuffer();

      for (int var3 = 0; var3 < var1.length; var3++) {
         if (var3 > 0) {
            var2.append(';');
         }

         var2.append(var1[var3][0]).append('-');

         for (int var4 = 1; var4 < var1[var3].length; var4++) {
            if (var4 > 1) {
               var2.append(',');
            }

            var2.append(var1[var3][var4]);
         }
      }

      return var2.toString();
   }

   public static String moTaTiemNang(int var0) {
      return moTa(tiemNangTheoPhai(var0));
   }

   public static int[] saoTiemNangTheoPhai(int var0) {
      int[] var1 = tiemNangTheoPhai(var0);
      int[] var2 = new int[4];
      System.arraycopy(var1, 0, var2, 0, 4);
      return var2;
   }

   public static String moTa(int[] var0) {
      return "SM " + var0[0] + " - TP " + var0[1] + " - TL " + var0[2] + " - Chakra " + var0[3];
   }

   public static int[] tiemNangHieuLuc() {
      int var0 = 0;

      for (int var1 = 0; var1 < 4 && var1 < tiemNang.length; var1++) {
         var0 += tiemNang[var1] > 0 ? tiemNang[var1] : 0;
      }

      return var0 > 0 ? tiemNang : tiemNangTheoPhai(phaiHieuLuc());
   }

   public static int[][] kyNangHieuLuc() {
      return kyNangParsed != null ? kyNangParsed : kyNangTheoPhai(phaiHieuLuc());
   }

   public static String moTaKyNangHieuLuc() {
      return kyNangParsed != null ? "tu nhap: " + kyNangRule : moTaKyNang(phaiHieuLuc());
   }

   public static boolean parseRule() {
      kyNangParsed = null;
      String var0 = kyNangRule == null ? "" : kyNangRule.trim();
      if (var0.length() == 0) {
         return true;
      } else {
         Vector var1 = new Vector();
         String[] var2 = split(var0.replace('\n', ';'), ';');

         for (int var3 = 0; var3 < var2.length; var3++) {
            String var4 = var2[var3].trim();
            if (var4.length() != 0) {
               String[] var5 = split(var4, '-');
               if (var5.length == 2) {
                  try {
                     int var6 = Integer.parseInt(var5[0].trim());
                     String[] var7 = split(var5[1].trim().replace(' ', ','), ',');
                     Vector var8 = new Vector();
                     var8.addElement(new Integer(var6));

                     for (int var9 = 0; var9 < var7.length; var9++) {
                        if (var7[var9].trim().length() > 0) {
                           var8.addElement(new Integer(Integer.parseInt(var7[var9].trim())));
                        }
                     }

                     if (var8.size() >= 2) {
                        int[] var13 = new int[var8.size()];

                        for (int var10 = 0; var10 < var13.length; var10++) {
                           var13[var10] = (Integer)var8.elementAt(var10);
                        }

                        var1.addElement(var13);
                     }
                  } catch (Exception var11) {
                  }
               }
            }
         }

         if (var1.size() == 0) {
            return false;
         } else {
            kyNangParsed = new int[var1.size()][];

            for (int var12 = 0; var12 < kyNangParsed.length; var12++) {
               kyNangParsed[var12] = (int[])var1.elementAt(var12);
            }

            return true;
         }
      }
   }

   static String[] split(String var0, char var1) {
      Vector var2 = new Vector();
      int var3 = 0;

      for (int var4 = 0; var4 < var0.length(); var4++) {
         if (var0.charAt(var4) == var1) {
            var2.addElement(var0.substring(var3, var4));
            var3 = var4 + 1;
         }
      }

      var2.addElement(var0.substring(var3));
      String[] var6 = new String[var2.size()];

      for (int var5 = 0; var5 < var6.length; var5++) {
         var6[var5] = (String)var2.elementAt(var5);
      }

      return var6;
   }

   public static boolean daCoCauHinh() {
      loadCfg();
      return cfgCoRecord;
   }

   public static void loadCfg() {
      if (!cfgLoaded) {
         cfgLoaded = true;

         try {
            byte[] var0 = RMS.loadRMS("As50Cfg");
            if (var0 == null || var0.length == 0) {
               return;
            }

            DataInputStream var1 = new DataInputStream(new ByteArrayInputStream(var0));
            int var2 = var1.readByte() & 255;
            if (var2 < 1) {
               return;
            }

            cfgCoRecord = true;
            phai = var1.readByte();
            tuSatOn = var1.readBoolean();
            thucAnOn = var1.readBoolean();
            tiemNangOn = var1.readBoolean();
            kyNangOn = var1.readBoolean();
            yenGiu = var1.readInt();

            try {
               dapDoOn = var1.readBoolean();
               logoutOn = var1.readBoolean();
               banDaOn = var1.readBoolean();
               int[] var3 = new int[4];

               for (int var4 = 0; var4 < 4; var4++) {
                  var3[var4] = var1.readByte();
               }

               tiemNang = var3;
               kyNangRule = var1.readUTF();
            } catch (Exception var5) {
            }

            var1.close();
         } catch (Exception var6) {
         }

         if (phai < 1 || phai > 6) {
            phai = 1;
         }

         if (yenGiu < 0) {
            yenGiu = 0;
         }

         for (int var7 = 0; var7 < 4; var7++) {
            if (tiemNang[var7] < 0) {
               tiemNang[var7] = 0;
            }
         }

         if (!parseRule()) {
            kyNangRule = "";
            parseRule();
         }
      }
   }

   public static void saveCfg() {
      try {
         ByteArrayOutputStream var0 = new ByteArrayOutputStream();
         DataOutputStream var1 = new DataOutputStream(var0);
         var1.writeByte(2);
         var1.writeByte((byte)(phai >= 1 && phai <= 6 ? phai : 1));
         var1.writeBoolean(tuSatOn);
         var1.writeBoolean(thucAnOn);
         var1.writeBoolean(tiemNangOn);
         var1.writeBoolean(kyNangOn);
         var1.writeInt(yenGiu < 0 ? 0 : yenGiu);
         var1.writeBoolean(dapDoOn);
         var1.writeBoolean(logoutOn);
         var1.writeBoolean(banDaOn);

         for (int var2 = 0; var2 < 4; var2++) {
            int var3 = var2 < tiemNang.length ? tiemNang[var2] : 0;
            var1.writeByte((byte)(var3 < 0 ? 0 : (var3 > 100 ? 100 : var3)));
         }

         var1.writeUTF(kyNangRule == null ? "" : kyNangRule);
         var1.flush();
         RMS.saveRMS("As50Cfg", var0.toByteArray());
         cfgLoaded = true;
         cfgCoRecord = true;
      } catch (Exception var4) {
      }
   }

   private void napState(Char var1) {
      if (!this.stLoaded) {
         this.stLoaded = true;
         this.stName = var1.cName;

         try {
            byte[] var2 = RMS.loadRMS("As50St");
            if (var2 == null || var2.length == 0) {
               return;
            }

            DataInputStream var3 = new DataInputStream(new ByteArrayInputStream(var2));
            String var4 = var3.readUTF();
            int var5 = var3.readInt();
            int var6 = var3.readByte() & 255;
            int var7 = var3.readInt();
            var3.close();
            if (var4.equals(var1.cName) && (var5 == 0 || var5 == var1.idChar)) {
               this.langLuu = var6;
               this.muaMask = var7;
            }
         } catch (Exception var8) {
         }
      }
   }

   private void luuState() {
      try {
         Char var1 = Char.getMyChar();
         ByteArrayOutputStream var2 = new ByteArrayOutputStream();
         DataOutputStream var3 = new DataOutputStream(var2);
         var3.writeUTF(this.stName == null ? "" : this.stName);
         var3.writeInt(var1 == null ? 0 : var1.idChar);
         var3.writeByte((byte)this.langLuu);
         var3.writeInt(this.muaMask);
         var3.flush();
         RMS.saveRMS("As50St", var2.toByteArray());
      } catch (Exception var4) {
      }
   }

   void resetAfterLogin() {
      this.catNgocCho = 0;
      this.catNgocBoQua = false;
      this.knAckId = -1;
      this.knChuaAp = false;
      this.cho5At = 0L;
      this.donRacGuiAt = 0L;
      this.donRacOLucGui = -1;
      this.donRacFail = 0;
      this.loBinhAt = 0L;
      this.loBinhTruoc = 0;
      this.loBinhFail = 0;
      this.macVkAt = 0L;
      this.macVkFail = 0;
      this.macVkNghiAt = 0L;
      xoaTinHieuServer();
   }

   private void snapshot() {
      if (!this.snapped) {
         this.snapped = true;
         this.sDungThucAn = Char.dungthucan;
         this.sBandThucAn = Char.du;
      }
   }

   void restore() {
      if (this.snapped) {
         Char.dungthucan = this.sDungThucAn;
         Char.du = this.sBandThucAn;
         this.snapped = false;
      }
   }

   void epCoBan(Char var1) {
      this.snapshot();
      if (thucAnOn) {
         Char.dungthucan = true;
         Char.du = bandThucAn(var1.cLevel);
      } else {
         Char.dungthucan = false;
      }

      this.ganSkillDanh(var1);
   }

   static int bandThucAn(int var0) {
      if (var0 < 10) {
         return 1;
      } else if (var0 < 20) {
         return 10;
      } else if (var0 < 30) {
         return 20;
      } else {
         return var0 < 40 ? 30 : 40;
      }
   }

   private void ganSkillDanh(Char var1) {
      int[] var2 = var1.cLevel >= 34 ? new int[]{30, 10} : new int[]{10};
      Skill var3 = null;

      for (int var4 = 0; var4 < var2.length && var3 == null; var4++) {
         var3 = skillTheoMoc(var1, var2[var4]);
      }

      if (var3 == null) {
         var3 = skillDanhBatKy(var1);
      }

      if (var3 != null && var3 != Auto.my_skill) {
         Auto.my_skill = var3;
         var1.myskill = var3;
         AS50Log.evt(
            "SKILL_DANH",
            "id="
               + var3.template.id
               + " moc "
               + mocGoc(var3)
               + " (lv"
               + var1.cLevel
               + " -> band "
               + (var1.cLevel >= 34 ? "34-50 uu tien moc 30" : "10-33 uu tien moc 10")
               + ", tam "
               + var3.dx
               + "x"
               + var3.dy
               + ")"
         );
      }
   }

   static Skill skillTheoMoc(Char var0, int var1) {
      for (int var2 = 0; var2 < var0.vSkill.size(); var2++) {
         Skill var3;
         if ((var3 = (Skill)var0.vSkill.elementAt(var2)) != null && var3.template != null && var3.template.type == 1 && mocGoc(var3) == var1 && daHoc(var3)) {
            return var3;
         }
      }

      return null;
   }

   static Skill skillDanhBatKy(Char var0) {
      Skill var1 = null;
      int var2 = -1;
      int var3 = -1;

      for (int var4 = 0; var4 < var0.vSkill.size(); var4++) {
         Skill var5;
         if ((var5 = (Skill)var0.vSkill.elementAt(var4)) != null && var5.template != null && var5.template.type == 1 && daHoc(var5) && laMocChuan(mocGoc(var5))
            )
          {
            int var6 = mocGoc(var5);
            if (var5.point > var2 || var5.point == var2 && var6 > var3) {
               var2 = var5.point;
               var3 = var6;
               var1 = var5;
            }
         }
      }

      return var1;
   }

   private static boolean daHoc(Skill var0) {
      return var0.template.maxPoint == 0 || var0.point > 0;
   }

   private static boolean laMocChuan(int var0) {
      return var0 == 10 || var0 == 20 || var0 == 30 || var0 == 50 || var0 == 70 || var0 == 80 || var0 == 100;
   }

   static int mocGoc(Skill var0) {
      return var0.template != null && var0.template.g != null && var0.template.g.length > 0 ? var0.template.g[0].level : 0;
   }

   boolean tickDauVong(Char var1, boolean var2) {
      if (Auto.check_dead(var1)) {
         if (System.currentTimeMillis() - this.logChetAt > 5000L) {
            this.logChetAt = System.currentTimeMillis();
            AS50Log.pha("CHET", "hp=" + var1.cHP + " statusMe=" + var1.statusMe + " -> hoi sinh");
         }

         Auto.hoisinh(true);
         return true;
      } else if (this.donRacTheoServer(var1)) {
         return true;
      } else {
         this.tickCongDiem(var1);
         this.tickTuiSach(var1);
         this.macVuKhiPhai(var1);
         this.tickBanDa(var1, var2);
         this.banDoCu(var1);
         if (this.muaThucAn(var1, var2)) {
            return true;
         } else {
            this.epDungBinh(var1);
            return this.catNgoc(var1, var2);
         }
      }
   }

   static boolean oLangHoacTruong() {
      return TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID);
   }

   static int langCumNhiemVu(Char var0) {
      return var0.ctaskId >= 0 && var0.ctaskId < LANG_LUU.length ? LANG_LUU[var0.ctaskId] : 0;
   }

   private void tickBanDa(Char var1, boolean var2) {
      if (!dapDoOn && banDaOn && !var2 && var1.ctaskId != 12 && oLangHoacTruong()) {
         long var3 = System.currentTimeMillis();
         if (var3 - this.banDaAt >= 3000L) {
            boolean var5 = false;

            for (int var6 = 0; var6 < var1.arrItemBag.length; var6++) {
               Item var7;
               if ((var7 = var1.arrItemBag[var6]) != null && var7.template != null && var7.template.type == 26 && !var7.isExpires) {
                  AS50Log.pkt("saleItem", "ban da id=" + var7.template.id + " slot=" + var7.indexUI + " x" + var7.quantity + " (tat dap do, bat ban da)");
                  Service.gI().saleItemBackground(var7.indexUI, var7.quantity);
                  var5 = true;
               }
            }

            if (var5) {
               this.banDaAt = var3;
            }
         }
      }
   }

   private void tickCongDiem(Char var1) {
      long var2 = System.currentTimeMillis();
      if (var2 - this.congDiemAt >= 2000L) {
         this.congDiemAt = var2;
         if (tiemNangOn && var1.pPoint > 0) {
            int[] var4 = tiemNangHieuLuc();
            int var5 = var1.pPoint;
            boolean var6 = false;

            for (int var7 = 0; var7 < 4 && var5 > 0; var7++) {
               int var8 = var4[var7] < var5 ? var4[var7] : var5;
               if (var8 > 0) {
                  AS50Log.pkt("upPotential", "o " + var7 + " +" + var8 + " (bang " + moTa(var4) + ", con " + (var5 - var8) + " diem)");
                  Service.gI().upPotential(var7, var8);
                  var5 -= var8;
                  var6 = true;
               }
            }

            if (!var6 && var1.ctaskId == 9) {
               AS50Log.pkt("upPotential", "task 9 ket neu con diem -> don tam " + var1.pPoint + " diem vao o 0");
               Service.gI().upPotential(0, var1.pPoint);
            }

            AutoSignal.waitPotential();
         }

         if (kyNangOn) {
            boolean var9 = false;
            if (var1.sPoint > 0 && !this.dangChoAckKn(var1)) {
               var9 = this.congTheoHang(var1);
            }

            if (!var9 && this.knChuaAp && logoutOn) {
               if (AutoNv.safeToInterrupt(var1)) {
                  this.knChuaAp = false;
                  AS50Log.evt("KN_RELOGIN", "het dot cong -> dang nhap lai de ap diem");
                  AutoNv.reloginApDiem();
               } else {
                  AS50Log.giu("KN: co diem chua ap nhung CHUA an toan de ngat (dun/ho tong/wait/dang dap)");
               }
            }
         }
      }
   }

   private boolean congTheoHang(Char var1) {
      int[][] var2 = kyNangHieuLuc();
      int[] var3 = null;

      for (int var4 = 0; var4 < var2.length; var4++) {
         if (var2[var4][0] <= var1.cLevel && (var3 == null || var2[var4][0] > var3[0])) {
            var3 = var2[var4];
         }
      }

      if (var3 == null) {
         Skill var8 = skillChuanMocCaoNhat(var1);
         return var8 != null && this.congVaoSkill(var1, var8);
      } else {
         for (int var7 = 1; var7 < var3.length; var7++) {
            for (int var5 = 0; var5 < var1.vSkill.size(); var5++) {
               Skill var6;
               if ((var6 = (Skill)var1.vSkill.elementAt(var5)) != null && var6.template != null && mocGoc(var6) == var3[var7] && this.congVaoSkill(var1, var6)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   static Skill skillChuanMocCaoNhat(Char var0) {
      Skill var1 = null;
      int var2 = -1;

      for (int var3 = 0; var3 < var0.vSkill.size(); var3++) {
         Skill var4;
         if ((var4 = (Skill)var0.vSkill.elementAt(var3)) != null
            && var4.template != null
            && var4.template.type == 1
            && laMocChuan(mocGoc(var4))
            && mocGoc(var4) > var2) {
            var2 = mocGoc(var4);
            var1 = var4;
         }
      }

      return var1;
   }

   private boolean congVaoSkill(Char var1, Skill var2) {
      if (var2.point < var2.template.maxPoint && var1.sPoint > 0) {
         int var3 = 0;

         for (int var4 = var2.point + 1;
            var4 <= var2.template.maxPoint && var2.template.g[var4].level <= var1.cLevel && var3 < var1.sPoint && var3 < 127;
            var4++
         ) {
            var3++;
         }

         if (var3 <= 0) {
            return false;
         } else {
            byte var8 = var2.template.id;
            int var5 = var2.point;
            int var6 = var1.sPoint;
            AS50Log.pkt(
               "upSkill",
               "id="
                  + var8
                  + " moc "
                  + mocGoc(var2)
                  + " x"
                  + var3
                  + " (point "
                  + var5
                  + " -> "
                  + (var5 + var3)
                  + "/"
                  + var2.template.maxPoint
                  + ", sPoint con "
                  + var1.sPoint
                  + ", lv nhan vat "
                  + var1.cLevel
                  + ")"
            );
            Service.gI().upSkill(var8, var3);

            for (int var7 = 0; var7 < 20 && diemCuaSkill(var1, var8) <= var5; var7++) {
               AutoUtil.sleep(100L);
            }

            if (diemCuaSkill(var1, var8) > var5) {
               this.knChuaAp = true;
               AS50Log.evt("KN_AN", "id=" + var8 + " point " + var5 + " -> " + diemCuaSkill(var1, var8));
            } else {
               this.knAckId = var8;
               this.knAckPoint = var5;
               this.knAckSPoint = var6;
               this.knAckAt = System.currentTimeMillis();
               AS50Log.evt("KN_CHO_ACK", "id=" + var8 + " point van " + var5 + " -> khoa gui tiep (gui lai se lech moc, server VAN tru diem)");
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean dangChoAckKn(Char var1) {
      if (this.knAckId < 0) {
         return false;
      } else if (diemCuaSkill(var1, this.knAckId) > this.knAckPoint) {
         this.knAckId = -1;
         this.knChuaAp = true;
         return false;
      } else if (System.currentTimeMillis() - this.knAckAt > 60000L) {
         if (var1.sPoint < this.knAckSPoint) {
            AS50Log.giu(
               "KN_ACK: sPoint "
                  + this.knAckSPoint
                  + " -> "
                  + var1.sPoint
                  + " ma point id="
                  + this.knAckId
                  + " van "
                  + this.knAckPoint
                  + " -> giu khoa toi khi dang nhap lai"
            );
            return true;
         } else {
            AS50Log.choHong(
               "KN_ACK",
               System.currentTimeMillis() - this.knAckAt,
               60000L,
               "id=" + this.knAckId + " point van " + this.knAckPoint + ", sPoint chua bi tru -> tha khoa, gui lai"
            );
            this.knAckId = -1;
            return false;
         }
      } else {
         return true;
      }
   }

   private static int diemCuaSkill(Char var0, int var1) {
      for (int var2 = 0; var2 < var0.vSkill.size(); var2++) {
         Skill var3;
         if ((var3 = (Skill)var0.vSkill.elementAt(var2)) != null && var3.template != null && var3.template.id == var1) {
            return var3.point;
         }
      }

      return -1;
   }

   private void tickTuiSach(Char var1) {
      long var2 = System.currentTimeMillis();
      if (var2 - this.tuiSachAt >= 5000L) {
         this.tuiSachAt = var2;
         Item var4;
         if (var1.arrItemBag.length == 30 && (var4 = Code.get_item(215)) != null) {
            AS50Log.pkt("useItem", "tui vai 215 slot=" + var4.indexUI + " (30 o -> 36 o), cho ACK -91");
            Service.gI().useItem(var4.indexUI);
         } else if (var1.arrItemBag.length == 36 && (var4 = Code.get_item(229)) != null) {
            AS50Log.pkt("useItem", "tui vai 229 slot=" + var4.indexUI + " (36 o -> 42 o), cho ACK -91");
            Service.gI().useItem(var4.indexUI);
         } else {
            int var5 = var1.nClass == null ? 0 : var1.nClass.a;
            if (var5 >= 1 && var5 <= 6) {
               for (int var6 = 0; var6 <= 8; var6++) {
                  Item var7;
                  if ((var7 = Code.get_item(SACH_BASE[var5] + var6)) != null && var1.cLevel >= var7.template.level) {
                     AS50Log.pkt(
                        "useItem",
                        "hoc sach id="
                           + var7.template.id
                           + " (cuon "
                           + var6
                           + "/8 cua phai "
                           + var5
                           + ", moc lv"
                           + var7.template.level
                           + ", dang lv"
                           + var1.cLevel
                           + ")"
                     );
                     Code.popup_chat("Học sách kĩ năng");
                     Service.gI().useItem(var7.indexUI);
                     return;
                  }
               }
            }
         }
      }
   }

   void hocSach(Char var1, int var2, int var3) {
      Item var4;
      if (var2 > 0 && var1.cLevel >= var3 && (var4 = Code.get_item(var2)) != null) {
         AS50Log.pkt("useItem", "hoc sach bat buoc id=" + var2 + " (moc lv" + var3 + ")");
         Code.popup_chat("Học sách kĩ năng");
         Service.gI().useItem(var4.indexUI);
         AutoUtil.sleep(1000L);
      }
   }

   private void macVuKhiPhai(Char var1) {
      int var2 = var1.nClass == null ? 0 : var1.nClass.a;
      if (var2 >= 1 && var2 <= 6) {
         if (var1.arrItemBody != null && var1.arrItemBody.length > 1 && var1.arrItemBody[1] != null) {
            this.macVkFail = 0;
            this.macVkNghiAt = 0L;
         } else {
            long var3 = System.currentTimeMillis();
            if (this.macVkNghiAt != 0L) {
               if (var3 - this.macVkNghiAt < 60000L) {
                  return;
               }

               this.macVkNghiAt = 0L;
               this.macVkFail = 0;
            }

            if (var3 - this.macVkAt >= 5000L) {
               Item var5;
               if ((var5 = Code.get_item(VUKHI_PHAI[var2])) != null && var1.cLevel >= var5.template.level) {
                  if (this.macVkAt != 0L && ++this.macVkFail >= 3) {
                     this.macVkNghiAt = var3;
                     AS50Log.evt("MACVK_HONG", "3 nhip khong len nguoi (id=" + VUKHI_PHAI[var2] + ") -> nghi 60s");
                  } else {
                     this.macVkAt = var3;
                     Service.gI().useItem(var5.indexUI);
                     AS50Log.pkt(
                        "useItem",
                        "mac lai vu khi phai " + var2 + " id=" + VUKHI_PHAI[var2] + " slot=" + var5.indexUI + " (nen tu lanh: co class ma tay khong)"
                     );
                  }
               }
            }
         }
      }
   }

   private void banDoCu(Char var1) {
      if (var1.ctaskId >= 15) {
         if (TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID)) {
            long var2 = System.currentTimeMillis();
            if (var2 - this.banDoCuAt >= 3000L) {
               this.banDoCuAt = var2;

               for (int var4 = 0; var4 < var1.arrItemBag.length; var4++) {
                  Item var5;
                  if ((var5 = var1.arrItemBag[var4]) != null && !var5.isExpires && !DapDo50.duocBaoVe(var1, var5)) {
                     boolean var6 = var5.template.type < 10 && var5.template.level <= 30 && var5.upgrade == 0;
                     boolean var7 = var5.template.type == 18 && var5.template.level < Char.du;
                     if (var6 || var7) {
                        AS50Log.pkt(
                           "saleItem",
                           "ban do cu id="
                              + var5.template.id
                              + " lv"
                              + var5.template.level
                              + " slot="
                              + var5.indexUI
                              + " x"
                              + (var6 ? 1 : var5.quantity)
                              + (var6 ? " (trang bi <=30)" : " (thuc an band cu)")
                        );
                        Service.gI().saleItemBackground(var5.indexUI, var6 ? 1 : var5.quantity);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean donRacTheoServer(Char var1) {
      int var2 = oCanThem();
      if (var2 <= 0) {
         return false;
      } else if (!TileMap.isLang(TileMap.mapID) && !TileMap.isTruong(TileMap.mapID)) {
         return false;
      } else {
         int var3 = Code.solg_hanhtrang();
         if (var3 >= var2) {
            xoaYeuCauO();
            this.donRacGuiAt = 0L;
            this.donRacFail = 0;
            return false;
         } else {
            long var4 = System.currentTimeMillis();
            if (this.donRacGuiAt != 0L) {
               if (var3 > this.donRacOLucGui) {
                  this.donRacGuiAt = 0L;
                  this.donRacFail = 0;
               } else {
                  if (var4 - this.donRacGuiAt < 3000L) {
                     return true;
                  }

                  if (++this.donRacFail >= 3) {
                     AS50Log.evt("DONRAC_HONG", "3 luot ban ma so o van " + var3 + "/" + var2);
                     xoaYeuCauO();
                     this.donRacGuiAt = 0L;
                     this.donRacFail = 0;
                     AutoNv.hardStop(
                        "TUI: ban 3 luot ma so o khong tang (" + var3 + "/" + var2 + ")", "Hành trang đầy, bán đồ không giải phóng được ô — dừng Auto 50"
                     );
                     return true;
                  }

                  this.donRacGuiAt = 0L;
               }
            }

            Item var6;
            if ((var6 = DapDo50.daTierThapNhat(var1)) != null) {
               AS50Log.pkt(
                  "saleItem",
                  "ban DUNG 1 vien da cap"
                     + (var6.template.id + 1)
                     + " slot="
                     + var6.indexUI
                     + " (can "
                     + var2
                     + " o, dang "
                     + var3
                     + ") -> cho ACK lam so o tang roi moi ban tiep"
               );
               Service.gI().saleItemBackground(var6.indexUI, 1);
               this.donRacGuiAt = var4;
               this.donRacOLucGui = var3;
               return true;
            } else {
               if (this.donTui(var1, var2) == 0) {
                  xoaYeuCauO();
                  AutoNv.hardStop("TUI: het da/rac an toan de ban (" + var3 + "/" + var2 + ")", "Hành trang đầy, không còn đồ an toàn để bán — dừng Auto 50");
               }

               return true;
            }
         }
      }
   }

   int donTui(Char var1, int var2) {
      if (!oLangHoacTruong()) {
         AS50Log.giu("DON_TUI: map " + TileMap.mapID + " khong phai lang/truong -> khong ban, cho ve lang");
         AutoUtil.sleep(200L);
         return -1;
      } else {
         long var3 = System.currentTimeMillis();
         if (var3 - this.donTuiAt < 3000L) {
            AutoUtil.sleep(200L);
            return -1;
         } else {
            this.donTuiAt = var3;
            int var5 = 0;

            for (int var6 = 0; var6 < var1.arrItemBag.length; var6++) {
               Item var7;
               if ((var7 = var1.arrItemBag[var6]) != null && !var7.isExpires && !DapDo50.duocBaoVe(var1, var7)) {
                  boolean var8 = var7.template.type < 10 && var7.upgrade == 0 && !var7.isLock;
                  boolean var9 = var7.template.type == 18 && var7.template.level < Char.du;
                  if (var8 || var9) {
                     AS50Log.pkt(
                        "saleItem",
                        "rac id="
                           + var7.template.id
                           + " type="
                           + var7.template.type
                           + " lv"
                           + var7.template.level
                           + " slot="
                           + var7.indexUI
                           + " x"
                           + (var8 ? 1 : var7.quantity)
                     );
                     Service.gI().saleItemBackground(var7.indexUI, var8 ? 1 : var7.quantity);
                     var5++;
                     AutoUtil.sleep(150L);
                  }
               }
            }

            if (var5 == 0) {
               AS50Log.evt("DON_TUI_VAN_CUOI", "khong con rac an toan -> xa da tier thap");
               var5 = DapDo50.banDaBotKhiDay(var1);
            }

            AS50Log.evt("DON_TUI_XONG", "can " + var2 + " o (dang " + Code.solg_hanhtrang() + ") -> da ban " + var5 + " mon");
            return var5;
         }
      }
   }

   boolean luuToaDoNeuCan(AutoNv var1, Char var2) {
      this.napState(var2);
      int var3 = AutoNv.dangChoLv(var2) ? 48 : (var2.ctaskId >= 0 && var2.ctaskId < LANG_LUU.length ? LANG_LUU[var2.ctaskId] : 0);
      if (var3 == 0 || var3 == this.langLuu) {
         return false;
      } else if (TileMap.mapID != var3) {
         AS50Log.pha("LUU_TOA_DO_DI_LANG", "cum task " + var2.ctaskId + " can lang " + var3 + " (da luu " + this.langLuu + ") -> di tu map " + TileMap.mapID);
         var1.remap(var3, -2, -1, -1);
         return true;
      } else {
         long var4 = System.currentTimeMillis();
         if (GameScr.npc_i(5) == null) {
            if (this.cho5At == 0L) {
               this.cho5At = var4;
            } else if (var4 - this.cho5At >= 15000L) {
               this.cho5At = 0L;
               this.langLuu = var3;
               this.luuState();
               AS50Log.choHong("LUU_TOA_DO", 15000L, 15000L, "map " + var3 + " khong thay NPC 5 -> giu diem hoi sinh cu, chay tiep");
               return false;
            }

            AutoUtil.sleep(200L);
            return true;
         } else {
            this.cho5At = 0L;
            if (var4 - this.luuAt < 2000L) {
               AutoUtil.sleep(200L);
               return true;
            } else {
               this.luuAt = var4;
               AS50Log.pkt("menu", "npc=5 menu=1 opt=0 (luu toa do lang " + var3 + " cho cum task " + var2.ctaskId + ")");
               AutoNv.bamNpc(5, 1, 0);
               AutoSignal.waitNpcEffect();
               this.langLuu = var3;
               this.luuState();
               AS50Log.evt("LUU_TOA_DO", "lang " + var3 + " (task " + var2.ctaskId + "), da ghi RMS As50St");
               return true;
            }
         }
      }
   }

   static int demBinh(Char var0, int var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.arrItemBag.length; var3++) {
         Item var4;
         if ((var4 = var0.arrItemBag[var3]) != null && var4.template.id == var1) {
            var2 += var4.quantity > 0 ? var4.quantity : 1;
         }
      }

      return var2;
   }

   static int demBinhDun(Char var0, int var1) {
      return demBinh(var0, var1 == 20 ? 14 : 15);
   }

   static int binhCanVaoDun(int var0) {
      return var0 == 20 ? 40 : 80;
   }

   boolean muaBinhNeuCan(Char var1, boolean var2) {
      if (var1.ctaskId != 20 && var1.ctaskId != 23) {
         int[] var3 = muaCfg(var1.ctaskId);
         if (var3 != null && !var2 && var1.cHP > 0) {
            int var4 = var3[4];
            int var5 = var3[5];
            int var6 = demBinh(var1, var3[1]);
            if (var6 >= var4) {
               this.binhAt = 0L;
               this.binhFail = 0;
               return false;
            } else {
               boolean var7 = TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID);
               if (var6 > var5 && !var7) {
                  return false;
               } else if (dangHetYen(var1)) {
                  return false;
               } else {
                  int var8 = var4 - var6;
                  long var9 = var8 * 300L * (var3[2] >= 0 ? 2L : 1L) * 12L / 10L;
                  if (var1.yen < var9) {
                     AS50Log.giu(
                        "MUA_BINH t"
                           + var1.ctaskId
                           + ": thieu tien — can "
                           + var9
                           + " yen (thieu "
                           + var8
                           + " binh x "
                           + 300
                           + " x bien 1.2), dang co "
                           + var1.yen
                           + " -> di cay kiem yen"
                     );
                     return false;
                  } else {
                     long var11 = System.currentTimeMillis();
                     if (this.binhNghiAt != 0L) {
                        if (var11 - this.binhNghiAt < 600000L) {
                           return false;
                        }

                        this.binhNghiAt = 0L;
                        this.binhFail = 0;
                        this.binhAt = 0L;
                     }

                     if (!var7) {
                        if (!AutoNv.laDun(TileMap.mapID) && tuSatOn) {
                           if (var11 - this.muaBinhTuSatAt < 8000L) {
                              return true;
                           } else {
                              this.muaBinhTuSatAt = var11;
                              AS50Log.pha(
                                 "MUA_BINH_TU_SAT",
                                 "task "
                                    + var1.ctaskId
                                    + " con "
                                    + var6
                                    + "/"
                                    + var4
                                    + " binh id"
                                    + var3[1]
                                    + " (nguong can "
                                    + var5
                                    + ") o map "
                                    + TileMap.mapID
                                    + " -> tu sat ve lang mua bu"
                              );
                              Auto.tusat_vdmq();
                              return true;
                           }
                        } else {
                           return false;
                        }
                     } else if (GameScr.npc_i(3) == null) {
                        return false;
                     } else if (var11 - this.binhAt < 4000L) {
                        return true;
                     } else {
                        if (this.binhAt != 0L) {
                           if (var6 > this.binhTruoc) {
                              this.binhFail = 0;
                           } else if (++this.binhFail >= 3) {
                              this.binhNghiAt = var11;
                              AS50Log.evt(
                                 "MUA_BINH_HONG",
                                 "t" + var1.ctaskId + " 3 luot mua ma so binh khong tang (" + this.binhTruoc + " -> " + var6 + ") -> nghi 10 phut"
                              );
                              return false;
                           }
                        }

                        int var13 = var3[2] < 0 ? 1 : 2;
                        if (Code.solg_hanhtrang() >= var13) {
                           this.binhAt = var11;
                           this.binhTruoc = var6;
                           AS50Log.pha(
                              "MUA_BINH_T" + var1.ctaskId,
                              "mua bu "
                                 + var8
                                 + " HP id"
                                 + var3[1]
                                 + " (co "
                                 + var6
                                 + "/"
                                 + var4
                                 + ", nguong can "
                                 + var5
                                 + ")"
                                 + (var3[2] >= 0 ? " + " + var8 + " MP id" + var3[3] : " (KHONG mua MP)")
                                 + " tai NPC 3"
                           );
                           AS50Log.pkt("menu+buyItem", "npc=3 | typeUI=7 idx=" + var3[0] + " x" + var8 + " (HP id" + var3[1] + ")");
                           AutoNv.bamNpc(3, 0, 0);
                           Service.gI().buyItem(7, var3[0], var8);
                           AutoUtil.sleep(1000L);
                           if (var3[2] >= 0) {
                              AS50Log.pkt("menu+buyItem", "npc=3 | typeUI=7 idx=" + var3[2] + " x" + var8 + " (MP id" + var3[3] + ")");
                              AutoNv.bamNpc(3, 0, 0);
                              Service.gI().buyItem(7, var3[2], var8);
                              AutoUtil.sleep(1000L);
                           }

                           AS50Log.evt(
                              "MUA_BINH_XONG",
                              "t" + var1.ctaskId + " | HP id" + var3[1] + " trong tui=" + demBinh(var1, var3[1]) + "/" + var4 + " | yen con " + var1.yen
                           );
                           return true;
                        } else if (this.donTui(var1, var13) != 0) {
                           return true;
                        } else {
                           if (++this.binhFail >= 3) {
                              this.binhNghiAt = var11;
                              AS50Log.evt(
                                 "MUA_BINH_HONG",
                                 "t" + var1.ctaskId + " khong don duoc " + var13 + " o trong tui (dang " + Code.solg_hanhtrang() + ") -> nghi 10 phut"
                              );
                           }

                           return false;
                        }
                     }
                  }
               }
            }
         } else {
            return false;
         }
      } else {
         return this.loBinhDun(var1, var2);
      }
   }

   private boolean loBinhDun(Char var1, boolean var2) {
      if (!var2 && var1.cHP > 0) {
         int var3 = var1.ctaskId;
         if (var1.ca == null || var1.ca.a < 1 || var1.cLevel < AutoNv.lvCho(var3)) {
            return false;
         } else if (var3 == 23 && !DapDo50.vuKhiDuVaoDun(var1)) {
            Item var15 = DapDo50.vuKhiDangMac(var1);
            AS50Log.giu(
               "LOBINH t23: hoan mua — vu khi dang mac "
                  + (var15 == null ? "TAY KHONG" : "id" + var15.template.id + " +" + var15.upgrade)
                  + " chua dat +"
                  + 4
                  + " (binh la viec CUOI)"
            );
            return false;
         } else {
            int var4 = var3 == 20 ? 14 : 15;
            int var5 = var3 == 20 ? 50 : 100;
            int var6 = binhCanVaoDun(var3);
            int var7 = demBinh(var1, var4);
            if (var7 >= var5) {
               this.loBinhAt = 0L;
               this.loBinhFail = 0;
               return false;
            } else {
               boolean var8 = TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID);
               if (var7 >= var6 && !var8) {
                  AS50Log.giu(
                     "LOBINH t"
                        + var3
                        + ": con "
                        + var7
                        + " binh >= nguong vao dun "
                        + var6
                        + " va dang o ngoai lang -> KHONG quay ve mua bu (chong ping-pong)"
                  );
                  return false;
               } else {
                  int var9 = var5 - var7;
                  int var10 = var3 == 20 ? 300 : 500;
                  long var11 = (long)var9 * var10 * 12L / 10L;
                  if (var1.yen < var11) {
                     AS50Log.giu(
                        "LOBINH t"
                           + var3
                           + ": thieu tien tron lo — can "
                           + var11
                           + " yen (thieu "
                           + var9
                           + " binh x "
                           + var10
                           + " x bien 1.2), dang co "
                           + var1.yen
                           + " -> di cay kiem yen"
                     );
                     return false;
                  } else if (dangHetYen(var1)) {
                     return false;
                  } else {
                     long var13 = System.currentTimeMillis();
                     if (this.loBinhNghiAt != 0L) {
                        if (var13 - this.loBinhNghiAt < 600000L) {
                           return false;
                        }

                        this.loBinhNghiAt = 0L;
                        this.loBinhFail = 0;
                        this.loBinhAt = 0L;
                     }

                     if (!var8) {
                        if (AutoNv.laDun(TileMap.mapID) || !tuSatOn) {
                           return false;
                        } else if (var3 == 23 && Code.check_item(231)) {
                           return false;
                        } else if (var13 - this.loBinhTuSatAt < 8000L) {
                           return true;
                        } else {
                           this.loBinhTuSatAt = var13;
                           AS50Log.pha("LOBINH_TU_SAT_T" + var3, "ve lang mua " + var9 + " binh (co " + var7 + "/" + var5 + ", yen=" + var1.yen + ")");
                           Auto.tusat_vdmq();
                           return true;
                        }
                     } else if (GameScr.npc_i(3) == null) {
                        return false;
                     } else if (var13 - this.loBinhAt < 4000L) {
                        return true;
                     } else {
                        if (this.loBinhAt != 0L) {
                           if (var7 > this.loBinhTruoc) {
                              this.loBinhFail = 0;
                           } else if (++this.loBinhFail >= 3) {
                              this.loBinhNghiAt = var13;
                              AS50Log.evt(
                                 "LOBINH_HONG", "t" + var3 + " 3 luot mua ma so binh khong tang (" + this.loBinhTruoc + " -> " + var7 + ") -> nghi 10 phut"
                              );
                              return false;
                           }
                        }

                        if (var7 == 0 && Code.solg_hanhtrang() < 1) {
                           return this.donTui(var1, 1) != 0;
                        } else {
                           this.loBinhAt = var13;
                           this.loBinhTruoc = var7;
                           AS50Log.pha(
                              "LOBINH_MUA_T" + var3,
                              "MOT lenh mua " + var9 + " binh id" + var4 + " (co " + var7 + "/" + var5 + ", nguong vao dun " + var6 + ", yen=" + var1.yen + ")"
                           );
                           AS50Log.pkt("menu+buyItem", "npc=3 | typeUI=7 idx=" + (var3 == 20 ? 1 : 2) + " x" + var9);
                           AutoNv.bamNpc(3, 0, 0);
                           Service.gI().buyItem(7, var3 == 20 ? 1 : 2, var9);
                           AutoUtil.sleep(1000L);
                           AS50Log.evt(
                              "LOBINH_SAU_MUA", "t" + var3 + " binh id" + var4 + " trong tui=" + demBinh(var1, var4) + "/" + var5 + " | yen con " + var1.yen
                           );
                           return true;
                        }
                     }
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   private boolean muaThucAn(Char var1, boolean var2) {
      if (thucAnOn && !var2) {
         int var3 = bandThucAn(var1.cLevel);
         if (demThucAn(var1, var3) > 0 || var1.ctaskId <= 3 || var1.cLevel < 10) {
            this.muaFail = 0;
            this.muaAt = 0L;
            return false;
         } else if (dangHetYen(var1)) {
            return false;
         } else {
            long var4 = System.currentTimeMillis();
            if (this.muaNghiAt != 0L) {
               if (var4 - this.muaNghiAt < 600000L) {
                  return false;
               }

               this.muaNghiAt = 0L;
               this.muaFail = 0;
               this.muaAt = 0L;
            }

            if (TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID)) {
               if (var4 - this.muaAt < 4000L || Code.solg_hanhtrang() < 2) {
                  return false;
               } else if (this.muaAt != 0L && ++this.muaFail >= 3) {
                  this.muaNghiAt = var4;
                  AS50Log.evt("THUC_AN_HONG", "3 luot mua ma tui van 0 mon band " + var3 + " -> nghi 10 phut (thieu yen?)");
                  return false;
               } else {
                  this.muaAt = var4;
                  int var6 = var3 == 1 ? 0 : var3 / 10;
                  AS50Log.pkt(
                     "menu+buyItem",
                     "npc=4 | typeUI=9 idx=" + var6 + " x2 (thuc an band " + var3 + ", Char.du=" + Char.du + ", dungthucan=" + Char.dungthucan + ")"
                  );
                  AutoNv.bamNpc(4, 0, 0);
                  Service.gI().buyItem(9, var6, 2);
                  AutoUtil.sleep(500L);
                  return false;
               }
            } else if (var1.cHP > 0 && !AutoNv.laDun(TileMap.mapID) && tuSatOn && !AutoNv.buocNhayCam(var1)) {
               if (var4 - this.muaTuSatAt < 8000L) {
                  return false;
               } else {
                  this.muaTuSatAt = var4;
                  AS50Log.pha("THUC_AN_TU_SAT", "het thuc an band " + var3 + " o map " + TileMap.mapID + " -> tu sat ve lang");
                  Auto.tusat_vdmq();
                  return true;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private static int demThucAn(Char var0, int var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.arrItemBag.length; var3++) {
         Item var4;
         if ((var4 = var0.arrItemBag[var3]) != null && var4.template.type == 18 && var4.template.level == var1) {
            var2 += var4.quantity > 0 ? var4.quantity : 1;
         }
      }

      return var2;
   }

   void epDungBinh(Char var1) {
      if (var1.cHP > 0) {
         int var2 = nguongHp(var1);
         int var3 = nguongMp(var1);
         long var4 = System.currentTimeMillis();
         if (var2 > 0 && var1.cMaxHP > 0 && var1.cHP * 100L / var1.cMaxHP <= var2 && var4 - this.dungHpAt >= 1000L) {
            if (dungBinhTheoId(var1, 14, 15, 16)) {
               this.dungHpAt = var4;
               AS50Log.evt(
                  "UONG_HP",
                  "hp "
                     + var1.cHP
                     + "/"
                     + var1.cMaxHP
                     + " <= "
                     + var2
                     + "% ("
                     + nguonNguong(var1)
                     + ") | con id14="
                     + demBinh(var1, 14)
                     + " id15="
                     + demBinh(var1, 15)
               );
            } else {
               AS50Log.giu("HET BINH HP: hp " + var1.cHP + "/" + var1.cMaxHP + " <= " + var2 + "% ma tui khong co binh");
            }
         }

         if (var3 > 0 && var1.cMaxMP > 0 && var1.cMP * 100L / var1.cMaxMP <= var3 && var4 - this.dungMpAt >= 1000L) {
            if (dungBinhTheoId(var1, 19, 20, 17)) {
               this.dungMpAt = var4;
               AS50Log.evt(
                  "UONG_MP",
                  "mp "
                     + var1.cMP
                     + "/"
                     + var1.cMaxMP
                     + " <= "
                     + var3
                     + "% ("
                     + nguonNguong(var1)
                     + ") | con id19="
                     + demBinh(var1, 19)
                     + " id20="
                     + demBinh(var1, 20)
               );
            } else {
               AS50Log.giu("HET BINH MP: mp " + var1.cMP + "/" + var1.cMaxMP + " <= " + var3 + "% ma tui khong co binh");
            }
         }
      }
   }

   private static String nguonNguong(Char var0) {
      if (var0.ctaskId == 13) {
         return "task 13 co dinh 50/50";
      } else if (AutoNv.dangTrongBuocNhiemVu(var0)) {
         return var0.ctaskId == 23 ? "buoc nhiem vu t23: HP70/MP50" : "buoc nhiem vu 17-32: HP60/MP50";
      } else {
         return "nguong nguoi dung (dunghp=" + Char.dunghp + " ds=" + Char.ds + ", dungmp=" + Char.dungmp + " dt=" + Char.dt + ")";
      }
   }

   static int nguongHp(Char var0) {
      if (var0.ctaskId == 13) {
         return 50;
      } else if (AutoNv.dangTrongBuocNhiemVu(var0)) {
         return var0.ctaskId == 23 ? 70 : 60;
      } else {
         return Char.dunghp ? Char.ds : 0;
      }
   }

   static int nguongMp(Char var0) {
      if (var0.ctaskId != 13 && !AutoNv.dangTrongBuocNhiemVu(var0)) {
         return Char.dungmp ? Char.dt : 0;
      } else {
         return 50;
      }
   }

   private static boolean dungBinhTheoId(Char var0, int var1, int var2, int var3) {
      Item var4;
      if ((var4 = Code.get_item(var1)) == null) {
         var4 = Code.get_item(var2);
      }

      if (var4 != null) {
         Service.gI().useItem(var4.indexUI);
         return true;
      } else {
         return var0.doUsePotion(var3);
      }
   }

   private boolean catNgoc(Char var1, boolean var2) {
      if (!this.catNgocBoQua && !var2) {
         if (this.catNgocCho != 0) {
            if (Code.check_item(this.catNgocCho)) {
               if (System.currentTimeMillis() - this.catNgocAt > 3000L) {
                  AS50Log.choHong("CAT_NGOC", 3000L, 3000L, "id=" + this.catNgocCho + " van con trong tui (ruong day?) -> BO QUA, khong hard-stop");
                  this.catNgocBoQua = true;
                  this.catNgocCho = 0;
                  return false;
               }

               return true;
            }

            AS50Log.choXong("CAT_NGOC", System.currentTimeMillis() - this.catNgocAt, 3000L);
            this.catNgocCho = 0;
         }

         int var3 = -1;

         for (int var4 = 222; var4 <= 228 && var3 < 0; var4++) {
            if (Code.check_item(var4)) {
               var3 = var4;
            }
         }

         if (var3 < 0) {
            return false;
         } else {
            Npc var7;
            if ((var7 = GameScr.npc_i(5)) != null) {
               if (Res.distance(var1.cx1, var1.cy1, var7.cx1, var7.cy1) > 90) {
                  Char.move(var7.cx1, var7.cy1);
                  return true;
               } else {
                  Item var8;
                  if ((var8 = Code.get_item(var3)) == null) {
                     return false;
                  } else {
                     AS50Log.pkt("itemBagToBox", "ngoc id=" + var3 + " slot=" + var8.indexUI + " vao ruong (indexUI THAT, server chi doi dung gan NPC 5)");
                     Service.gI().itemBagToBox(var8.indexUI);
                     this.catNgocCho = var3;
                     this.catNgocAt = System.currentTimeMillis();
                     AS50Log.choBatDau("CAT_NGOC", 3000L);
                     return true;
                  }
               }
            } else if (var1.cHP > 0 && !AutoNv.laDun(TileMap.mapID) && tuSatOn && !AutoNv.buocNhayCam(var1)) {
               long var5 = System.currentTimeMillis();
               if (var5 - this.catNgocTuSatAt < 8000L) {
                  return false;
               } else {
                  this.catNgocTuSatAt = var5;
                  AS50Log.pha("CAT_NGOC_TU_SAT", "co ngoc " + var3 + " ma map " + TileMap.mapID + " khong co NPC 5 -> tu sat ve lang");
                  Auto.tusat_vdmq();
                  return true;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }
}
