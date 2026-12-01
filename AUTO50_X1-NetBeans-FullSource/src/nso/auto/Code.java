package nso.auto;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Calendar;
import java.util.TimeZone;
import javax.microedition.lcdui.Display;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.chat.ChatManager;
import nso.chat.ChatPopup;
import nso.effect.Effect;
import nso.effect.Effect2;
import nso.graphics.mFont;
import nso.license.LicenseGuard;
import nso.model.Char;
import nso.model.Item;
import nso.model.ItemTemplate;
import nso.model.ItemTemplates;
import nso.model.Party;
import nso.model.Skill;
import nso.model.TaskOrder;
import nso.model.template.MobTemplate;
import nso.model.template.SkillTemplate;
import nso.net.Relogin;
import nso.net.Session_ME;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.ui.Command1;
import nso.ui.Info;
import nso.util.Log;
import nso.util.MyVector;
import nso.util.NinjaUtil;
import nso.world.Mob;
import nso.world.Npc;
import nso.world.TileMap;

public class Code implements Runnable {
   public static Code get_code = new Code();
   public static boolean isStart = false;
   public static volatile long autoPermit;
   private static Thread current;
   public static Auto mode;
   private static AutoTansat autoTansat = new AutoTansat();
   private static AutoPkam mode_pkam = new AutoPkam();
   public static boolean dck = false;
   public static int[] arr_dck = new int[0];
   public static int index_dck = 0;
   public static String ig_lead = null;
   public static boolean autoPtOn = true;
   public static int autoPtRole = 0;
   private static long timemoinhom = 0L;
   public static MyVector listParty = new MyVector();
   public static volatile boolean followOn;
   public static volatile int followMap;
   public static volatile int followKhu;
   public static volatile String followLeader;
   static long followRxAt;
   static long rosterChangedAt;
   private static boolean groupTsSyncPending;
   private static long lastGroupTsRosterAt;
   static String lastFollowSent;
   private static long lastFollowReqAt;
   private static boolean prevDuDieuKien;
   private static volatile int followZoneIntentMap = -1;
   private static volatile int followZoneIntentKhu = -1;
   private static volatile long followZoneIntentAt;
   private static volatile boolean followZoneConfirmed;
   public static boolean dcvt = RMS.loadRMSInt("phongdcvt") == 1;
   public static int index_dcvt = 0;
   public static MyVector[] x_dcvt = new MyVector[200];
   public static MyVector[] y_dcvt = new MyVector[200];
   public static int x_kts = 0;
   public static int y_kts = 0;
   public static int kcts = -1;
   private static long timeAutoUse = 0L;
   public static MyVector listItemAutoUse = new MyVector();
   public static boolean dongbang_skill = false;
   public static boolean dongbang_quai = false;
   public static volatile boolean toiUu = RMS.loadRMSInt("toiUu") == 1;
   public static boolean fake_cao = false;
   public static boolean fake_ngang = false;
   public static int cao = 5;
   public static int ngang = 40;
   public static boolean pkam = RMS.loadRMSInt("Phongpkam") == 1;
   private static long bw;
   public static short[] listItemDel = new short[30];
   public static short[] listItemPick = new short[30];
   public static final int KC_NHAT_MAC_DINH = 150;
   public static int kc_nhat = 150;
   public static long tdnm = 500L;
   public static int speedGame = 35;
   public static long tele_quai = 10L;
   public static volatile boolean thaotacnhanh;
   public static volatile long zoneRejectAt = 0L;
   public static volatile long zonePartyFullAt = 0L;
   public static volatile long zoneCdAt = 0L;
   public static volatile long partyPauseUntil = 0L;
   public static volatile long partyResumedAt = 0L;
   public static volatile String kickedLead;
   public static volatile long kickedAt = 0L;
   public static boolean show_dcvt = RMS.loadRMSInt("show_dcvt") == 1;
   private static AutoTuDanh aTuDanh = new AutoTuDanh();
   public static boolean isFakeRun = true;
   public static int fakeRun = 10;
   public static boolean hsl = RMS.loadRMSInt("hsl") == 1;
   public static boolean loc_nhom = RMS.loadRMSInt("loc_nhom") == 1;
   private static AutoBuff autoBuff = new AutoBuff();
   private static AutoChoPK autoChoPK = new AutoChoPK();
   private static AutoDanhPK autoDanhPK = new AutoDanhPK();
   public static boolean autoBuffOn = false;
   public static int autoBuffTargetMode = 0;
   public static String autoBuffName = "";
   public static boolean autoBuffBuff = true;
   public static boolean autoBuffHoiSinh = true;
   public static MyVector listItemTL = new MyVector();
   private static final long ITEM_INFO_REQUEST_INTERVAL = 600L;
   private static long lastTinhLuyenInfoRequestAt;
   private static long lastEquipmentInfoRequestAt;
   public static boolean isCuuSat = RMS.loadRMSInt("isCuuSat") == 1;
   public static boolean autoDan = RMS.loadRMSInt("autoDan") == -1 ? false : RMS.loadRMSInt("autoDan") == 1;
   public static int hc_hlct = 0;
   private long time_ktg;
   private static final String AUTO_KTG_MESSAGE = "Phiên bản được mua tại web nsotien.com. Tuyệt đối không tải từ nguồn khác tránh keylog";
   private long time_hlct;
   private boolean kn_cong_chua_ap;
   private int kn_ack_id = -1;
   private int kn_ack_point;
   private long kn_ack_at;
   public static boolean isApk = RMS.loadRMSInt("isApk") == 1;
   public static long delay_tele = 50L;
   public static long time_tele_1 = 200L;
   public static AutoHangDong aDong = new AutoHangDong();
   static Auto_VPSK aVpsk = new Auto_VPSK();
   public static AutoDanhNguoi autoDanhNguoi = new AutoDanhNguoi();
   public static boolean isShowTL = RMS.loadRMSInt("isShowTL") == 1;
   private static AutoNVHN autoNVHN = new AutoNVHN();
   private static AutoTaThu autoTaThu = new AutoTaThu();
   private static AutoPK autoPK = new AutoPK();
   public static NhiemVu53 n53 = new NhiemVu53();
   public static NhiemVu55 n55 = new NhiemVu55();
   public static NhiemVu49 n49 = new NhiemVu49();
   public static int currentBG = 0;
   public static boolean hideBackground = false;
   public static long speedLh = 50L;
   public static int countLh;
   public static boolean connect = RMS.loadRMSInt("nstconnect") == 1;
   public static volatile boolean giuKetNoi = false;
   public static int giuKetNoiMode = 0;
   public static boolean onoffOnEnabled = false;
   public static boolean onoffOffEnabled = false;
   public static int[] onoffOnTimes = new int[]{230};
   public static int[] onoffOffTimes = new int[]{180};
   public static int[] onoffOnDays = new int[0];
   public static int[] onoffOffDays = new int[0];
   public static volatile boolean onoffArmed = false;
   static boolean GKN_LOG = false;
   static long lastSelectSkillKA = 0L;
   static long lastAttackKA = 0L;
   public static long lastGknKeepAlive = 0L;
   private static int gknSavedMapID;
   private static int gknSavedZoneID;
   private static int gknSavedX;
   private static int gknSavedY;
   private static int perCx;
   private static int perCy;
   private static long lastTimeCheck;
   public static boolean isAutoVxmm;
   public static int xuMin = 0;
   public static int xuMax = 0;
   public static String[] bm = new String[]{
      "Hệ thống phiên bản mod NST",
      "- Auto săn boss",
      "- Auto săn tinh anh, thủ lĩnh",
      "- Auto up phân thân, báo boss",
      "- Auto báo vị trí PK người",
      "- Tool up siêu nhẹ",
      "- Còn nhiều bản khác, ae tham khảo tại: nsotien.com"
   };
   public static volatile int autoModeGeneration = 0;
   private static final int MODE_CHAIN_MAX = 32;
   private static final int TS_ORIGIN_LOCAL = 0;
   private static final int TS_ORIGIN_REMOTE_PARTY = 1;
   private static Thread buffCanh;
   private static boolean buffDaDay = false;
   private static final String[] LENH_DAY_MODE = new String[]{
      "layall", "catall", "lay", "cat", "autopk", "nv53", "nv55", "nv49", "att", "anv", "aboss", "ask", "atpk", "akn", "f", "bux", "gd", "nhan", "ak"
   };
   private static AutoNv auto50Node;
   public static boolean autoBuffCfgLoaded = false;
   private static final long HAN_CHOT_MP_MS = 6000L;
   private static long lastLeaderZoneAnnounce = 0L;

   private static int kn_point_cua(int var0) {
      MyVector var1 = Char.getMyChar().vSkill;

      for (int var2 = 0; var2 < var1.size(); var2++) {
         Skill var3;
         if ((var3 = (Skill)var1.elementAt(var2)) != null && var3.template.id == var0) {
            return var3.point;
         }
      }

      return -1;
   }

   private boolean kn_dang_cho_ack() {
      if (this.kn_ack_id < 0) {
         return false;
      } else if (kn_point_cua(this.kn_ack_id) > this.kn_ack_point) {
         this.kn_ack_id = -1;
         this.kn_cong_chua_ap = true;
         return false;
      } else if (System.currentTimeMillis() - this.kn_ack_at > 60000L) {
         this.kn_ack_id = -1;
         return false;
      } else {
         return true;
      }
   }

   public static boolean isDongBangSkillEffective() {
      return toiUu || dongbang_skill;
   }

   public static boolean isDongBangQuaiEffective() {
      return toiUu || dongbang_quai;
   }

   public static boolean shouldRenderEffect() {
      return !toiUu;
   }

   public static boolean shouldRenderMobVithu() {
      return !toiUu;
   }

   public static boolean shouldRenderBackground() {
      return !toiUu;
   }

   public static boolean shouldRenderTilemap() {
      return true;
   }

   public static boolean shouldRenderItemTree() {
      return !toiUu;
   }

   public static boolean shouldRenderOtherChars() {
      return true;
   }

   public static boolean shouldRenderMobs() {
      return true;
   }

   public static void setToiUu(boolean var0) {
      toiUu = var0;
      RMS.saveRMSInt("toiUu", var0 ? 1 : -1);
      if (var0) {
         clearDongBangSkillEffects();

         try {
            for (int var1 = Effect2.a.size() - 1; var1 >= 0; var1--) {
               if (!(Effect2.a.elementAt(var1) instanceof ChatPopup)) {
                  Effect2.a.removeElementAt(var1);
               }
            }

            Effect2.c.removeAllElements();
            Effect2.d.removeAllElements();
         } catch (Exception var2) {
         }
      }

      popup_chat("Tối ưu: " + (var0 ? "Bật" : "Tắt"));
   }

   private static void clearDongBangSkillEffects() {
      try {
         for (int var0 = 0; var0 < GameScr.vCharInMap.size(); var0++) {
            Char var1 = (Char)GameScr.vCharInMap.elementAt(var0);
            if (var1 != null) {
               var1.clearSkillVisualOnly();
            }
         }
      } catch (Exception var2) {
      }
   }

   public static void popup_chat(String var0) {
      ChatPopup.addChatPopupMultiLine("[NST] " + var0, 0, Char.getMyChar());
   }

   public static void checkBot(String var0) {
      Char var1 = Char.getMyChar();
      Char var2 = AutoUtil.charInMap(var0);
      if (var2 == null) {
         popup_chat("Bot " + var0 + " lỗi. Bỏ qua");
      } else {
         if (Math.abs(var1.cx1 - var2.cx1) > 50 || Math.abs(var1.cy1 - var2.cy1) > 50) {
            Char.move(var2.cx1, var2.cy1);
            AutoUtil.sleep(100L);
         }

         Service.gI().tradeInvite(var2.idChar);
         long var3 = System.currentTimeMillis();

         while (!GameScr.cs) {
            if (System.currentTimeMillis() - var3 >= 2000L) {
               popup_chat("Bot " + var2.cName + " lỗi. Bỏ qua");
               return;
            }

            AutoUtil.sleep(100L);
         }

         int var5 = NinjaUtil.randomRange(xuMin, xuMax);
         GameScr.gI().dj = var5;
         GameScr.cc = new Item[12];
         Service.gI().tradeItemLock(var5, GameScr.cc);
         GameScr.gI().dh = 1;
         long var6 = System.currentTimeMillis();

         while (GameScr.gI().di != 1) {
            if (System.currentTimeMillis() - var6 >= 2000L) {
               Service.gI().cancelTrade();
               popup_chat("Bot " + var2.cName + " lỗi. Bỏ qua");
               return;
            }

            AutoUtil.sleep(100L);
         }

         Service.gI().tradeAccept();
         var6 = System.currentTimeMillis();

         while (GameScr.gI().di != 2) {
            if (System.currentTimeMillis() - var6 >= 1000L) {
               Service.gI().cancelTrade();
               return;
            }

            AutoUtil.sleep(100L);
         }
      }
   }

   static void gknLog(String var0) {
      if (GKN_LOG) {
         System.out.println(var0);
      }
   }

   private static void gkn_openSetting() {
      Display.getDisplay(GameMidlet.g).setCurrent(new SettingGKN());
   }

   private static void gkn_run() {
      if (giuKetNoiMode == 0) {
         gkn_taiCho();
      } else if (giuKetNoiMode == 1) {
         long var0 = System.currentTimeMillis();
         if (var0 - lastGknKeepAlive >= 600000L) {
            gkn_sangMap();
         }
      }
   }

   private static void gkn_taiCho() {
      long var0 = System.currentTimeMillis();
      Mob var2 = null;
      if (GameScr.vMob != null) {
         for (int var3 = 0; var3 < GameScr.vMob.size(); var3++) {
            Mob var4 = (Mob)GameScr.vMob.elementAt(var3);
            if (var4 != null) {
               var2 = var4;
               break;
            }
         }
      }

      if (var2 != null) {
         Skill var7 = null;
         if (Char.getMyChar().vSkillFight != null && Char.getMyChar().vSkillFight.size() > 0) {
            var7 = (Skill)Char.getMyChar().vSkillFight.elementAt(0);
         }

         if (var7 == null) {
            return;
         }

         if (var0 - lastSelectSkillKA >= 60000L) {
            lastSelectSkillKA = var0;
            Service.gI().selectSkill(var7.template.id);
            gknLog("[GKN_TACHO] selectSkill(" + var7.template.id + ") name=" + var7.template.b);
         }

         long var8 = var7.coolDown + 3000L;
         if (var0 - lastAttackKA >= var8) {
            lastAttackKA = var0;
            MyVector var6 = new MyVector();
            var6.addElement(var2);
            Service.gI().sendPlayerAttack(var6, new MyVector(), 1);
            gknLog("[GKN_TACHO] attack mob.m=" + var2.m + " cooldown=" + var7.coolDown + "ms interval=" + var8 + "ms");
         }
      }
   }

   private static void gkn_sangMap() {
      long var0 = System.currentTimeMillis();
      gknSavedMapID = TileMap.mapID;
      gknSavedZoneID = TileMap.zoneID;
      gknSavedX = Char.getMyChar().cx1;
      gknSavedY = Char.getMyChar().cy1;
      gknLog("[GKN_MAP] === START === map=" + gknSavedMapID + " zone=" + gknSavedZoneID + " pos=(" + gknSavedX + "," + gknSavedY + ")");
      int var2 = gknSavedMapID - 1;
      if (var2 < 0) {
         var2 = gknSavedMapID + 1;
         gknLog("[GKN_MAP] mapID-1 < 0, thử mapID+1=" + var2);
      }

      long var3 = System.currentTimeMillis();
      if (!TileMap.goMap(var2)) {
         gknLog("[GKN_MAP] goMap(" + var2 + ") FAIL, skip");
         lastGknKeepAlive = System.currentTimeMillis();
      } else {
         AutoUtil.sleep(500L);
         gknLog("[GKN_MAP] goMap(" + var2 + ") done " + (System.currentTimeMillis() - var3) + "ms currentMap=" + TileMap.mapID);
         Mob var5 = null;
         if (GameScr.vMob != null) {
            for (int var6 = 0; var6 < GameScr.vMob.size(); var6++) {
               Mob var7 = (Mob)GameScr.vMob.elementAt(var6);
               if (var7 != null && var7.status != 0 && var7.status != 1) {
                  var5 = var7;
                  break;
               }
            }
         }

         if (var5 != null) {
            Skill var11 = Char.getMyChar().myskill;
            if (var11 != null) {
               Service.gI().selectSkill(var11.template.id);
               gknLog("[GKN_MAP] selectSkill(" + var11.template.id + ")");
            }

            Char.move(var5.i, var5.j);
            AutoUtil.sleep(500L);
            MyVector var14 = new MyVector();
            var14.addElement(var5);
            Service.gI().sendPlayerAttack(var14, new MyVector(), 1);
            gknLog("[GKN_MAP] attack #1 mob.m=" + var5.m + " at (" + var5.i + "," + var5.j + ")");
            AutoUtil.sleep(500L);
            Service.gI().sendPlayerAttack(var14, new MyVector(), 1);
            gknLog("[GKN_MAP] attack #2 mob.m=" + var5.m);
            AutoUtil.sleep(300L);
         } else {
            gknLog("[GKN_MAP] WARN no mob on map " + TileMap.mapID);
         }

         var3 = System.currentTimeMillis();
         if (!TileMap.goMap(gknSavedMapID)) {
            gknLog("[GKN_MAP] goMapBack(" + gknSavedMapID + ") FAIL");
         } else {
            AutoUtil.sleep(500L);
            gknLog("[GKN_MAP] goMapBack(" + gknSavedMapID + ") done " + (System.currentTimeMillis() - var3) + "ms");
         }

         if (TileMap.zoneID != gknSavedZoneID) {
            gknLog("[GKN_MAP] changeZone " + TileMap.zoneID + " -> " + gknSavedZoneID);
            int var10;
            if ((var10 = index_item(37)) == -1) {
               var10 = index_item(35);
            }

            if (var10 == -1) {
               Npc var12 = GameScr.npc_i(13);
               if (var12 != null && var12.statusMe != 15) {
                  if (Math.abs(var12.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var12.cy1 - Char.getMyChar().cy1) > 22) {
                     Char.move(var12.cx1, var12.cy1);
                     AutoUtil.sleep(100L);
                  }
               } else {
                  gknLog("[GKN_MAP] WARN no NPC & no item chuyenkhu, skip");
               }
            }

            int var13 = var10 == -1 ? -1 : var10;
            Service.gI().requestChangeZone(gknSavedZoneID, var13);
            TileMap.waitMapLoad(3000L);
            int var15 = 0;

            while (TileMap.zoneID != gknSavedZoneID) {
               var15++;
               if (GameCanvas.delaychuyenkhu > 0) {
                  int var8 = GameCanvas.delaychuyenkhu;
                  GameCanvas.delaychuyenkhu = 0;
                  gknLog("[GKN_MAP] changeZone retry " + var15 + " sleep " + var8 + "s (server cooldown)");
                  AutoUtil.sleep(var8 * 1000L);
               } else if (Auto.zoneCdRemainMs() > 0L) {
                  gknLog("[GKN_MAP] changeZone retry " + var15 + " cho het CD khu");
                  AutoUtil.sleep(Auto.zoneCdRemainMs());
               } else {
                  gknLog("[GKN_MAP] changeZone retry " + var15 + " sleep 3s");
                  AutoUtil.sleep(3000L);
               }

               Service.gI().requestChangeZone(gknSavedZoneID, var13);
               TileMap.waitMapLoad(3000L);
            }

            gknLog("[GKN_MAP] changeZone done, current=" + TileMap.zoneID + " retries=" + var15);
         }

         Char.move(gknSavedX, gknSavedY);
         gknLog("[GKN_MAP] moveTo(" + gknSavedX + "," + gknSavedY + ") done");
         lastGknKeepAlive = System.currentTimeMillis();
         gknLog("[GKN_MAP] === DONE === total=" + (System.currentTimeMillis() - var0) + "ms");
      }
   }

   public void stop() {
      isStart = false;
      if (current != null) {
         current.interrupt();
      }
   }

   public static void f(String var0) {
      for (int var1 = 0; var1 < bm.length; var1++) {
         Service.gI().chatPrivate(var0, bm[var1].trim());
         AutoUtil.sleep(20L);
      }
   }

   public void start() {
      if (!isStart) {
         if (mode != null) {
            mode.resetAfterLogin();
         }

         AutoNv var1 = findAuto50();
         if (var1 != null && var1 != mode) {
            AS50Log.evt("RECONNECT_DUOI_CHUOI", "Auto 50 nam duoi mode " + mode + " -> van lam moi state tam");
            var1.resetAfterLogin();
         }

         Auto.tZoneEntered = System.currentTimeMillis();
         Auto.lastEntryRemap = true;
         Auto.resetZoneSession();
         kickedLead = null;
         kickedAt = 0L;
         isStart = true;
         this.time_ktg = System.currentTimeMillis();
         (current = new Thread(this)).start();
      }
   }

   public static void addmode(Auto var0) {
      var0.mode_temp = mode;
      mode = var0;
      autoModeGeneration++;
   }

   public static void remode() {
      mode = mode.mode_temp;
      autoModeGeneration++;
   }

   public static boolean run_ts(int var0, int var1) {
      return startTansatAsHead(var0, var1, TileMap.zoneID, 0);
   }

   private static boolean startTansatAsHead(int var0, int var1, int var2, int var3) {
      synchronized (Code.class) {
         if (isAuto50Active()) {
            if (var3 == 0) {
               chanKhiAuto50("Tàn sát");
            } else {
               AS50Log.evt("CHAN_MODE", "tu choi Tan sat theo lenh nhom khi Auto 50 dang trong chuoi mode");
            }

            return false;
         } else if (autoBuffTrongChuoi()) {
            if (var3 == 0) {
               popup_chat("Đang Auto buff — tắt buff trước rồi bật Tàn sát");
            }

            return false;
         } else {
            if (var3 == 1) {
               followOn = false;
            }

            mode = null;
            autoTansat.run(var0, var1, var2);
            autoTansat.mode_temp = null;
            mode = autoTansat;
            autoModeGeneration++;
            return true;
         }
      }
   }

   private static boolean memberFollowBusy() {
      if (isPkMode()) {
         return true;
      } else {
         return ItemFilterEngine.isReturnToSellActive() ? true : mode instanceof AutoHangDong;
      }
   }

   private static boolean modeHopLe() {
      return mode instanceof AutoTansat || mode instanceof AutoBuff;
   }

   public static boolean banViecRieng() {
      if (isPkMode()) {
         return true;
      } else {
         return ItemFilterEngine.isReturnToSellActive() ? true : TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID);
      }
   }

   public static boolean followActive() {
      if (!followOn || !Char.danhtheonhom) {
         return false;
      } else if (GameScr.vParty.size() == 0) {
         return false;
      } else if (Auto.isLeader()) {
         return false;
      } else {
         String var0 = ((Party)GameScr.vParty.firstElement()).d;
         if (followLeader == null || !followLeader.equals(var0)) {
            return false;
         } else {
            return memberFollowBusy() ? false : modeHopLe();
         }
      }
   }

   private static boolean groupFollowAllowed() {
      return Char.danhtheonhom && Auto.isLeader() && GameScr.vParty.size() > 1 && mode instanceof AutoTansat && ((AutoTansat)mode).danh_nhom && !banViecRieng();
   }

   static void armLeaderFollowZone(int var0, int var1) {
      if (groupFollowAllowed() && !Auto.check_dead(Char.getMyChar())) {
         followZoneIntentMap = var0;
         followZoneIntentKhu = var1;
         followZoneIntentAt = System.currentTimeMillis();
         followZoneConfirmed = false;
         System.out.println("[GROUP] FOLLOW_ARM map=" + var0 + " khu=" + var1);
      }
   }

   public static void onServerMapZoneConfirmed(int var0, int var1) {
      if (followZoneIntentMap == var0 && followZoneIntentKhu == var1) {
         if (lastFollowSent != null
            && groupFollowAllowed()
            && !Auto.check_dead(Char.getMyChar())
            && !groupTsSyncPending
            && rosterChangedAt <= lastGroupTsRosterAt) {
            if (Log.MAP) {
               Log.map("FOLLOW -18 truong xac nhan khu " + var1 + " -> phat follow cho nhom ngay");
            }

            try {
               publishFollowConfirmed("doi-khu-server-xac-nhan");
               clearLeaderFollowZoneIntent();
               return;
            } catch (Throwable var3) {
            }
         }

         followZoneConfirmed = true;
      }
   }

   private static void clearLeaderFollowZoneIntent() {
      followZoneIntentMap = -1;
      followZoneIntentKhu = -1;
      followZoneIntentAt = 0L;
      followZoneConfirmed = false;
   }

   private static void publishFollowConfirmed(String var0) {
      String var1 = "follow 1 " + TileMap.mapID + " " + TileMap.zoneID;
      Service.gI().chatParty(var1);
      lastFollowSent = var1;
      System.out.println("[GROUP] FOLLOW_SEND reason=" + var0 + " map=" + TileMap.mapID + " khu=" + TileMap.zoneID);
   }

   private static void beginGroupFollowSession() {
      lastFollowSent = null;
      clearLeaderFollowZoneIntent();
   }

   public static void releaseFollowAtCurrentLocation() {
      if (followOn) {
         if (mode != null && !banViecRieng()) {
            mode.map_auto = TileMap.mapID;
            mode.khu_auto = TileMap.zoneID;
            mode.isPhoban = TileMap.isPhuBan(TileMap.mapID);
            mode.x_auto = -1;
            mode.y_auto = -1;
         }

         followOn = false;
      }
   }

   public static boolean rebroadcastGroupTansat() {
      if (Char.danhtheonhom && Auto.isLeader() && GameScr.vParty.size() > 1 && mode instanceof AutoTansat && ((AutoTansat)mode).danh_nhom && !banViecRieng()) {
         AutoTansat var0 = (AutoTansat)mode;
         if (var0.map_auto >= 0 && TileMap.mapID == var0.map_auto && (var0.khu_auto < 0 || TileMap.zoneID == var0.khu_auto)) {
            Service.gI().chatParty("ts " + TileMap.mapID + " " + TileMap.zoneID + " " + var0.id);
            groupTsSyncPending = false;
            lastGroupTsRosterAt = rosterChangedAt;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void onRosterChanged() {
      rosterChangedAt = System.currentTimeMillis();
      groupTsSyncPending = true;
   }

   public static void requestGroupTansatSync() {
      groupTsSyncPending = true;
   }

   public static boolean ghiNhanTuChoiKhu(String var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.trim();
         if (var1.endsWith(".")) {
            var1 = var1.substring(0, var1.length() - 1);
         }

         boolean var2 = var1.indexOf("Khu vực này đã đầy") >= 0;
         boolean var3 = var1.equals("Số nhóm trong khu vực này đã đạt tối đa");
         if (!var2 && !var3) {
            return false;
         } else {
            long var4 = System.currentTimeMillis();
            zoneRejectAt = var4;
            if (var3) {
               zonePartyFullAt = var4;
            }

            return true;
         }
      }
   }

   public static void ghiNhanCdKhuServer() {
      zoneCdAt = System.currentTimeMillis();
   }

   public static boolean dangNghiNhom() {
      return System.currentTimeMillis() < partyPauseUntil;
   }

   static void moiNhomNgay() {
      timemoinhom = 0L;
   }

   public static void ghiNhanBiDuoi() {
      String var0 = GameScr.vParty.size() > 0 ? ((Party)GameScr.vParty.firstElement()).d : ig_lead;
      Char var1 = Char.getMyChar();
      if (var0 != null && (var1 == null || !var0.equals(var1.cName))) {
         kickedLead = var0;
         kickedAt = System.currentTimeMillis();
      }
   }

   static boolean dangGiuSauKhiBiDuoi() {
      return kickedAt > 0L && System.currentTimeMillis() - kickedAt < 20000L;
   }

   public static boolean laTruongVuaDuoi(String var0) {
      return var0 != null && var0.equals(kickedLead);
   }

   public static void daVaoNhom() {
      kickedLead = null;
      kickedAt = 0L;
   }

   static void nhipNhom() {
      if (groupFollowAllowed()) {
         if (followZoneIntentAt > 0L && System.currentTimeMillis() - followZoneIntentAt > 30000L) {
            clearLeaderFollowZoneIntent();
         }

         if (!groupTsSyncPending && rosterChangedAt <= lastGroupTsRosterAt || !rebroadcastGroupTansat()) {
            if (lastFollowSent != null && followZoneConfirmed) {
               if (!Auto.check_dead(Char.getMyChar()) && TileMap.mapID == followZoneIntentMap && TileMap.zoneID == followZoneIntentKhu) {
                  publishFollowConfirmed("doi-khu-server-xac-nhan");
               }

               clearLeaderFollowZoneIntent();
            } else {
               boolean var0 = TileMap.mapID == mode.map_auto
                  && (mode.khu_auto < 0 || TileMap.zoneID == mode.khu_auto)
                  && mode.lastMobAttackAt() >= Math.max(Auto.tZoneEntered, mode.time_start_auto);
               if (var0) {
                  if (lastFollowSent == null) {
                     publishFollowConfirmed("khoi-dong-da-danh-o-dich");
                     clearLeaderFollowZoneIntent();
                  }
               }
            }
         }
      }
   }

   static void theoNhomTick() {
      boolean var0 = Char.danhtheonhom && GameScr.vParty.size() > 0 && !Auto.isLeader();
      if (!var0) {
         if (followOn) {
            releaseFollowAtCurrentLocation();
         }

         prevDuDieuKien = false;
      } else {
         boolean var1 = !memberFollowBusy() && (mode == null || modeHopLe());
         if (!prevDuDieuKien && var1) {
            long var2 = System.currentTimeMillis();
            if (var2 - lastFollowReqAt > 2000L) {
               Service.gI().chatParty("follow?");
               lastFollowReqAt = var2;
            }
         }

         prevDuDieuKien = var1;
         if (var1 && rosterChangedAt > lastFollowReqAt) {
            long var4 = System.currentTimeMillis();
            if (var4 - lastFollowReqAt > 2000L) {
               Service.gI().chatParty("follow?");
               lastFollowReqAt = var4;
            }
         }
      }
   }

   private static void runBuff(boolean var0, boolean var1) {
      if (!chanKhiAuto50("Auto buff")) {
         autoBuff.setup(TileMap.mapID, TileMap.zoneID, var0, var1);
         addmode(autoBuff);
      }
   }

   public static void toggleAutoChoPK() {
      if (mode instanceof AutoChoPK || !chanKhiAuto50("Auto chờ PK")) {
         if (mode instanceof AutoChoPK) {
            mode = null;
            popup_chat("Tắt auto chờ PK");
         } else {
            autoChoPK.runChoPK();
            addmode(autoChoPK);
            popup_chat("Bật auto chờ PK");
         }
      }
   }

   public static void toggleAutoDanhPK() {
      if (mode instanceof AutoDanhPK || !chanKhiAuto50("Auto đánh PK")) {
         if (mode instanceof AutoDanhPK) {
            mode = null;
            popup_chat("Tắt auto đánh PK");
         } else {
            autoDanhPK.runDanhPK();
            addmode(autoDanhPK);
            popup_chat("Bật auto đánh PK");
         }
      }
   }

   public static void stopBotPkIfRunning() {
      if (mode instanceof AutoChoPK || mode instanceof AutoDanhPK) {
         mode = null;
      }
   }

   private static void runBuffFromForm() {
      if (!chanKhiAuto50("Auto buff")) {
         autoBuff.setup(TileMap.mapID, TileMap.zoneID, autoBuffBuff, autoBuffHoiSinh, autoBuffTargetMode, autoBuffName);
         if (!(mode instanceof AutoBuff)) {
            addmode(autoBuff);
         }

         popup_chat(autoBuffTargetMode == 0 ? "Auto buff: Trưởng nhóm" : "Auto buff: " + autoBuffName);
         if (Log.BUFF) {
            Log.buff(
               "DAY AutoBuff vao chuoi mode | map="
                  + TileMap.mapID
                  + " khu="
                  + TileMap.zoneID
                  + " | che do="
                  + (autoBuffTargetMode == 0 ? "truong nhom" : "nick \"" + autoBuffName + "\"")
                  + " | buff="
                  + autoBuffBuff
                  + " hoisinh="
                  + autoBuffHoiSinh
            );
         }
      }
   }

   public static void startAutoBuffFromForm() {
      batAutoBuff();
      batBuffCanh();
   }

   public static void stopAutoBuffFromForm() {
      tatAutoBuff();
   }

   public static synchronized void batAutoBuff() {
      if (!trongGameBuff()) {
         popup_chat("Chưa vào game");
      } else {
         if (!isStart) {
            get_code.start();
         }

         runBuffFromForm();
         buffDaDay = true;
      }
   }

   public static synchronized void tatAutoBuff() {
      buffDaDay = false;
      goAutoBuffKhoiChuoi();
      popup_chat("Đã tắt Auto buff");
      if (Log.BUFF) {
         Log.buff("GO AutoBuff khoi chuoi mode (nguoi choi/lenh tat)");
      }
   }

   public static synchronized void batBuffCanh() {
      if (buffCanh == null) {
         buffCanh = new Thread(new Code$1());
         buffCanh.setDaemon(true);
         buffCanh.start();
      }
   }

   static void vongCanhBuff() {
      try {
         for (int var0 = 0; var0 < 5 && !autoBuffCfgLoaded; var0++) {
            try {
               loadAutoBuffCfg();
               if (autoBuffCfgLoaded) {
                  break;
               }

               Thread.sleep(1000L);
            } catch (Throwable var7) {
            }
         }

         while (autoBuffOn) {
            try {
               Thread.sleep(2000L);
               if (!trongGameBuff()) {
                  buffDaDay = false;
               } else if (!autoBuffTrongChuoi()) {
                  if (buffDaDay) {
                     buffDaDay = false;
                     tatVaLuuAutoBuff();
                  } else if (Char.getMyChar().nClass.a == 6 && (autoBuffTargetMode != 1 || autoBuffName != null && autoBuffName.length() != 0)) {
                     batAutoBuff();
                  }
               }
            } catch (Throwable var6) {
            }
         }
      } finally {
         ketThucBuffCanh();
      }
   }

   private static synchronized void ketThucBuffCanh() {
      buffCanh = null;
      if (autoBuffOn) {
         batBuffCanh();
      }
   }

   private static boolean trongGameBuff() {
      Char var0 = Char.getMyChar();
      return var0 != null && var0.nClass != null;
   }

   private static void tatVaLuuAutoBuff() {
      autoBuffOn = false;
      saveAutoBuffCfg();
      popup_chat("Tắt Auto - tắt luôn Auto buff");
      if (Log.BUFF) {
         Log.buff("!!! WATCHDOG: AutoBuff bien mat khoi chuoi mode sau khi da day -> TAT cau hinh + luu RMS, tu day KHONG buff nua");
      }
   }

   public static boolean autoBuffTrongChuoi() {
      return timTrongChuoi(AutoBuff.class) != null;
   }

   private static Auto timTrongChuoi(Class var0) {
      Auto var1 = mode;

      for (int var2 = 0; var1 != null && var2 < 32; var2++) {
         if (var0.isInstance(var1)) {
            return var1;
         }

         var1 = var1.mode_temp;
      }

      return null;
   }

   public static void goAutoBuffKhoiChuoi() {
      Auto var0 = mode;
      if (var0 != null) {
         if (var0 instanceof AutoBuff) {
            mode = var0.mode_temp;
            autoModeGeneration++;
         } else {
            while (var0.mode_temp != null) {
               if (var0.mode_temp instanceof AutoBuff) {
                  var0.mode_temp = var0.mode_temp.mode_temp;
                  return;
               }

               var0 = var0.mode_temp;
            }
         }
      }
   }

   private static boolean chanLenhAuto50(String var0) {
      if (!isAuto50Active()) {
         return false;
      } else {
         for (int var1 = 0; var1 < LENH_DAY_MODE.length; var1++) {
            if (LENH_DAY_MODE[var1].equals(var0)) {
               return chanKhiAuto50("lệnh \"" + var0 + "\"");
            }
         }

         return false;
      }
   }

   public static AutoNv findAuto50() {
      return (AutoNv)timTrongChuoi(AutoNv.class);
   }

   public static boolean isAuto50Active() {
      return findAuto50() != null;
   }

   public static boolean auto50DangTick() {
      return mode instanceof AutoNv;
   }

   public static boolean chanKhiAuto50(String var0) {
      if (!isAuto50Active()) {
         return false;
      } else {
         popup_chat("Đang chạy Auto 50 — tắt Auto 50 trước rồi mới bật " + var0);
         AS50Log.evt("CHAN_MODE", "tu choi bat \"" + var0 + "\" khi Auto 50 dang trong chuoi mode");
         return true;
      }
   }

   public static void startAuto50() {
      if (isAuto50Active()) {
         popup_chat("Auto 50 đang chạy");
      } else {
         SettingNv.loadCfg();
         if (!SettingNv.daCoCauHinh()) {
            SettingNv.tiemNangOn = true;
            SettingNv.kyNangOn = true;
            SettingNv.tiemNang = SettingNv.saoTiemNangTheoPhai(SettingNv.phai);
            SettingNv.saveCfg();
         }

         ItemFilterEngine.resetSession("AUTO50_START");
         AutoNv var0 = new AutoNv();
         addmode(var0);
         auto50Node = var0;
         AS50Log.evt(
            "START",
            "mode truoc = " + (var0.mode_temp == null ? "khong co" : var0.mode_temp.toString()) + " | log ghi ra as50_base_<nick>.txt, tat bang chat aslog"
         );
         if (!SettingNv.kyNangOn) {
            popup_chat("Cảnh báo: đang tắt cộng kỹ năng, task 9 có thể kẹt");
         }

         popup_chat("Bật Auto 50 — đích level 50");
      }
   }

   public static void stopAuto50() {
      goAuto50KhoiChuoi();
      dongAuto50();
   }

   public static void toggleAuto50() {
      if (isAuto50Active()) {
         stopAuto50();
         popup_chat("Tắt Auto 50");
      } else {
         startAuto50();
      }
   }

   private static void goAuto50KhoiChuoi() {
      Auto var0 = mode;
      if (var0 != null) {
         if (var0 instanceof AutoNv) {
            mode = var0.mode_temp;
            autoModeGeneration++;
         } else {
            for (int var1 = 0; var0.mode_temp != null && var1 < 32; var1++) {
               if (var0.mode_temp instanceof AutoNv) {
                  var0.mode_temp = var0.mode_temp.mode_temp;
                  autoModeGeneration++;
                  return;
               }

               var0 = var0.mode_temp;
            }
         }
      }
   }

   static void dongAuto50() {
      AutoNv var0 = auto50Node;
      if (var0 != null) {
         auto50Node = null;
         AS50Log.evt("STOP", "go node Auto 50 khoi chuoi, mode con lai = " + (mode == null ? "khong co" : mode.toString()));
         var0.closeRuntime();
      }
   }

   public static String lyDoDungAuto50() {
      AutoNv var0 = findAuto50();
      return var0 == null ? null : var0.dongDung();
   }

   public static String trangThaiAuto50() {
      AutoNv var0 = findAuto50();
      return var0 == null ? "Tắt" : var0.trangThai();
   }

   static void auto50Watchdog() {
      AutoNv var0 = findAuto50();
      if (var0 != null) {
         auto50Node = var0;
      } else if (auto50Node != null) {
         AS50Log.evt("WATCHDOG", "Auto 50 khong con trong chuoi mode -> cleanup ngay");
         dongAuto50();
      }
   }

   public static void saveAutoBuffCfg() {
      try {
         ByteArrayOutputStream var0 = new ByteArrayOutputStream();
         DataOutputStream var1 = new DataOutputStream(var0);
         var1.writeBoolean(autoBuffOn);
         var1.writeByte((byte)autoBuffTargetMode);
         var1.writeUTF(autoBuffName == null ? "" : autoBuffName);
         var1.writeBoolean(autoBuffBuff);
         var1.writeBoolean(autoBuffHoiSinh);
         var1.flush();
         RMS.saveRMS("autoBuffCfg", var0.toByteArray());
      } catch (Exception var2) {
      }
   }

   public static void loadAutoBuffCfg() {
      if (!autoBuffCfgLoaded) {
         try {
            byte[] var0 = RMS.loadRMS("autoBuffCfg");
            if (var0 == null || var0.length == 0) {
               autoBuffCfgLoaded = true;
               return;
            }

            DataInputStream var1 = new DataInputStream(new ByteArrayInputStream(var0));
            autoBuffOn = var1.readBoolean();
            autoBuffTargetMode = var1.readByte() & 255;
            if (autoBuffTargetMode != 0 && autoBuffTargetMode != 1) {
               autoBuffTargetMode = 0;
            }

            autoBuffName = var1.readUTF();
            if (autoBuffName == null) {
               autoBuffName = "";
            }

            autoBuffCfgLoaded = true;
            autoBuffBuff = var1.readBoolean();
            autoBuffHoiSinh = var1.readBoolean();
         } catch (Exception var2) {
         }
      }
   }

   public static void a(byte var0, byte[] var1) {
      if (mode != null) {
         try {
            mode.setCommandId(var0);
            mode.setCommandData(var1);
            mode.runCommand();
            return;
         } catch (Exception var3) {
         }
      }
   }

   public static boolean check_tinhluyen(Item var0) {
      return listItemTL.contains(var0);
   }

   public static void add_tinhluyen(Item var0) {
      if (!listItemTL.contains(var0)) {
         listItemTL.addElement(var0);
      }
   }

   public static void xoa_tinhluyen(Item var0) {
      listItemTL.removeElement(var0);
   }

   public static void update_tinhluyen() {
      Char var0 = Char.getMyChar();

      for (int var1 = 0; var1 < listItemTL.size(); var1++) {
         Item var2;
         if ((var2 = (Item)listItemTL.elementAt(var1)).indexUI >= 0 && var2.indexUI < var0.arrItemBag.length) {
            if (var0.arrItemBag[var2.indexUI] == null
               || (var0.arrItemBag[var2.indexUI].lvTL() < 0 || var0.arrItemBag[var2.indexUI].lvTL() >= 9) && var0.arrItemBag[var2.indexUI].lvTL() != -1) {
               listItemTL.removeElementAt(var1--);
            } else {
               listItemTL.setElementAt(var0.arrItemBag[var2.indexUI], var1);
            }
         }
      }
   }

   public static MyVector h(int var0) {
      Item[] var1 = Char.getMyChar().arrItemBag;
      MyVector var2 = new MyVector();

      for (int var3 = 0; var3 < var1.length; var3++) {
         Item var4;
         if ((var4 = var1[var3]) != null && var4.template.id == var0) {
            var2.addElement(var4);
         }
      }

      return var2;
   }

   private static void tinhluyen() {
      if (listItemTL.size() > 0) {
         long var0 = System.currentTimeMillis();
         int[] var2 = new int[]{150000, 247500, 408375, 673819, 1111801, 2056832, 4010822, 7420021, 12243035};
         byte[] var3 = new byte[]{3, 5, 9, 4, 7, 10, 5, 7, 9};

         for (int var4 = 0; var4 < listItemTL.size(); var4++) {
            Item var5;
            int var6 = (var5 = (Item)listItemTL.elementAt(var4)).lvTL();
            if (var6 == -1) {
               if (var0 - lastTinhLuyenInfoRequestAt >= 600L) {
                  var5.y_tl = var0;
                  var5.w_tl = true;
                  lastTinhLuyenInfoRequestAt = var0;
                  Service.gI().requestItemInfo(3, var5.indexUI);
                  TraceTask1011.itemInfoReq("TL", "TL", 3, var5.indexUI);
               }
            } else if (var5.w_tl) {
               if (System.currentTimeMillis() - var5.y_tl > 2000L || var5.x_tl < var6) {
                  var5.w_tl = false;
               }
            } else if (var6 >= 0 && var6 < 9) {
               MyVector var7 = h(var6 < 3 ? 455 : (var6 < 6 ? 456 : 457));
               int var8 = var2[var6];
               byte var9 = var3[var6];
               if (Char.getMyChar().yen >= var8 && var7.size() >= var9) {
                  Item[] var10 = new Item[24];

                  for (int var12 = 0; var12 < var9; var12++) {
                     Item var11 = (Item)var7.elementAt(var7.size() - 1);
                     var10[var12] = var11;
                     Char.getMyChar().arrItemBag[var11.indexUI] = null;
                     var7.removeElementAt(var7.size() - 1);
                  }

                  Service.gI().tinhluyen(var5, var10);
                  var5.w_tl = true;
                  var5.x_tl = var6;
                  var5.y_tl = System.currentTimeMillis();
                  var5.options.removeAllElements();
               }
            } else {
               listItemTL.removeElementAt(var4--);
            }
         }
      }
   }

   private static int check_thucan(int var0) {
      int var1 = 0;
      Char var2 = Char.getMyChar();

      for (int var3 = 0; var3 < var2.arrItemBag.length; var3++) {
         Item var4;
         if ((var4 = var2.arrItemBag[var3]) != null && var4.template.type == 18 && var4.template.level == var0) {
            var1++;
         }
      }

      return var1;
   }

   public static int solg_hanhtrang() {
      Item[] var0 = Char.getMyChar().arrItemBag;
      int var1 = 0;

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] == null) {
            var1++;
         }
      }

      return var1;
   }

   public static int solg_ruong() {
      Item[] var0 = Char.getMyChar().arrItemBox;
      int var1 = 0;

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] == null) {
            var1++;
         }
      }

      return var1;
   }

   public static boolean check_nhom1(String var0) {
      for (int var1 = 0; var1 < listParty.size(); var1++) {
         if (var0.equals(listParty.elementAt(var1))) {
            return true;
         }
      }

      return false;
   }

   public static boolean check_nhom2(String var0) {
      if (ig_lead != null && !check_nhom3(var0)) {
         String var1;
         if ((var1 = Char.getMyChar().cName).equals(ig_lead)) {
            if (check_nhom1(var0)) {
               return true;
            }
         } else if (GameScr.vParty.size() > 1 && var1.equals(((Party)GameScr.vParty.firstElement()).d) && var0.equals(ig_lead)) {
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean check_nhom3(String var0) {
      if (var0.equals(Char.getMyChar().cName)) {
         return true;
      } else {
         for (int var1 = 0; var1 < GameScr.vParty.size(); var1++) {
            if (((Party)GameScr.vParty.elementAt(var1)).d.equals(var0)) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean tudung_check(int var0) {
      return listItemAutoUse.contains(new Integer(var0));
   }

   public static void tudung_add(int var0) {
      Integer var1 = new Integer(var0);
      if (!listItemAutoUse.contains(var1)) {
         listItemAutoUse.addElement(var1);
      }
   }

   public static void tudung_remove(int var0) {
      listItemAutoUse.removeElement(new Integer(var0));
   }

   private static void tusat_hetmp() {
      int var0 = Auto.layGenThieuMp();
      if (var0 >= 0) {
         Char var1 = Char.getMyChar();
         if (var1.cHP <= 0) {
            Auto.xoaThieuMpNeuDungGen(var0);
         } else {
            int var2 = Auto.layManaThieuMp(var0);
            int var3 = var2 > 0 ? var2 : (var1.myskill != null ? var1.myskill.manaUse : 0);
            if (var3 > 0 && var1.cMP < var3) {
               BinhHelper.dungBinhMp();
               long var4 = Auto.layMocThieuMp(var0);
               if (var4 != 0L) {
                  if (System.currentTimeMillis() - var4 >= 6000L || !BinhHelper.dangChoBinhMp()) {
                     if (Auto.xoaThieuMpNeuDungGen(var0)) {
                        if (Char.tusathetmp) {
                           Auto.tusat_vdmq();
                        }
                     }
                  }
               }
            } else {
               Auto.xoaThieuMpNeuDungGen(var0);
            }
         }
      }
   }

   static void mua_thucan() {
      Char var0 = Char.getMyChar();
      int var1 = solg_hanhtrang();
      if ((TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID))
         && Char.automuathucan
         && var1 > 1
         && var0.ctaskId > 3
         && Char.du <= 50
         && check_thucan(Char.du) == 0) {
         int var2 = 2;

         for (int var3 = 0; var3 < var0.by.size(); var3++) {
            if (((Effect)var0.by.elementAt(var3)).e.b == 0) {
               var2--;
               break;
            }
         }

         AutoUtil.sleep(200L);
         GameScr.npc_b(4, 0, 0);
         AutoUtil.sleep(200L);
         if (Char.du == 50) {
            Service.gI().buyItem(9, 7, var2);
         } else {
            Service.gI().buyItem(9, Char.du / 10, var2);
         }

         AutoUtil.sleep(200L);
      }
   }

   public static boolean check_nhom(String var0) {
      for (int var1 = 0; var1 < GameScr.vParty.size(); var1++) {
         String var2 = ((Party)GameScr.vParty.elementAt(var1)).d;
         if (var2.equals(var0)) {
            return true;
         }
      }

      return false;
   }

   static void party() {
      if (autoPtOn && !dangNghiNhom()) {
         if (ig_lead != null && System.currentTimeMillis() - timemoinhom > 5000L) {
            if (ig_lead != null && ig_lead.length() > 0) {
               if (ig_lead.equals(Char.getMyChar().cName)) {
                  if (GameScr.vParty.size() == 0) {
                     Service.gI().createParty();
                     AutoUtil.sleep(50L);
                  }

                  if (listParty.size() > 0) {
                     for (int var0 = 0; var0 < listParty.size(); var0++) {
                        String var1 = (String)listParty.elementAt(var0);
                        if (!check_nhom(var1)) {
                           Service.gI().addParty(var1);
                           AutoUtil.sleep(50L);
                        }
                     }
                  }
               } else if (GameScr.vParty.size() <= 0) {
                  Service.gI().pleaseInputParty(ig_lead);
               } else if (ig_lead != null && !ig_lead.equals(((Party)GameScr.vParty.firstElement()).d)) {
                  Service.gI().outParty();
               }
            }

            timemoinhom = System.currentTimeMillis();
         }
      }
   }

   static void tudung() {
      Char var0 = Char.getMyChar();
      if (System.currentTimeMillis() - timeAutoUse > 2000L) {
         label37:
         for (int var1 = 0; var1 < listItemAutoUse.size(); var1++) {
            int var2;
            ItemTemplate var3 = ItemTemplates.getPart((short)(var2 = (Integer)listItemAutoUse.elementAt(var1)));
            if (check_item(var2)) {
               for (int var4 = 0; var4 < var0.by.size(); var4++) {
                  Effect var5;
                  if ((var5 = (Effect)var0.by.elementAt(var4)) != null && var5.e.c == var3.iconID) {
                     continue label37;
                  }
               }

               int var6;
               if ((var6 = index_item(var2)) >= 0) {
                  Service.gI().useItem(var6);
                  continue;
               }
            }

            listItemAutoUse.removeElementAt(var1);
            var1--;
         }

         timeAutoUse = System.currentTimeMillis();
      }
   }

   static void dunghpmp() {
      if (Char.getMyChar().cMP < Char.getMyChar().cMaxMP * Char.dt / 100) {
         BinhHelper.dungBinhMp();
      }

      if (Char.getMyChar().cHP < Char.getMyChar().cMaxHP * Char.ds / 100) {
         BinhHelper.dungBinhHp();
      }
   }

   public static boolean check_solg_da() {
      for (int var0 = 0; var0 < Char.lv_luyenda - 1; var0++) {
         if (solg_vp(var0) >= 4) {
            return true;
         }
      }

      return false;
   }

   public static void luyen_thach() {
      if (Char.autottt && solg_hanhtrang() > 0) {
         MyVector var0 = h(455);

         while (var0.size() >= 9) {
            Item[] var1 = new Item[24];

            for (int var3 = 0; var3 < 9; var3++) {
               Item var2 = (Item)var0.elementAt(var0.size() - 1);
               var1[var3] = var2;
               Char.getMyChar().arrItemBag[var2.indexUI] = null;
               var0.removeElementAt(var0.size() - 1);
            }

            Service.gI().luyenthach(var1);
         }
      }

      if (Char.autottc && solg_hanhtrang() > 0) {
         MyVector var4 = h(456);

         while (var4.size() >= 9) {
            Item[] var5 = new Item[24];

            for (int var7 = 0; var7 < 9; var7++) {
               Item var6 = (Item)var4.elementAt(var4.size() - 1);
               var5[var7] = var6;
               Char.getMyChar().arrItemBag[var6.indexUI] = null;
               var4.removeElementAt(var4.size() - 1);
            }

            Service.gI().luyenthach(var5);
         }
      }
   }

   @Override
   public void run() {
      while (isStart) {
         LicenseGuard var1 = LicenseGuard.instance;
         if (var1 == null) {
            return;
         }

         if (!var1.isValid()) {
            var1.terminate();
            return;
         }

         if (LicenseGuard.outcomeLatch == 0) {
            return;
         }

         long var2 = autoPermit;
         if (var2 == 0L || var2 != LicenseGuard.grantAuto && var2 != LicenseGuard.grantAutoPrev) {
            return;
         }

         try {
            long var4 = System.currentTimeMillis();
            UpStats.tick(mode, GameCanvas.currentScreen instanceof GameScr && Session_ME.gI().isConnected());
            if (thaotacnhanh) {
               thaotacnhanh = false;
               long var21 = 3000L + (long)(Math.random() * 2000.0);
               System.out.println("[AUTO] Thao tác quá nhanh -> sleep " + var21 + "ms");
               AutoUtil.sleep(var21);
            } else {
               announceLeaderZone();
               auto50Watchdog();
               if (mode != null) {
                  if (pkam
                     && !auto50DangTick()
                     && !(mode instanceof AutoPkam)
                     && !(mode instanceof AutoChoPK)
                     && !(mode instanceof AutoDanhPK)
                     && Char.getMyChar().ae * 100L / GameScr.exps[Char.getMyChar().cLevel] >= menu_pkam.ptpk) {
                     AutoPkam.a = mode;
                     mode_pkam.runPkamExp();
                     addmode(mode_pkam);
                     continue;
                  }

                  if (hc_hlct > 0 && Char.getMyChar().cPk >= hc_hlct && System.currentTimeMillis() - this.time_hlct >= 1200L && get_item(257) != null) {
                     this.time_hlct = System.currentTimeMillis();
                     Service.gI().useItem(get_item(257).indexUI);
                  }

                  if (!auto50DangTick()) {
                     ScreenSettingSkill.applyConfiguredSkills(mode instanceof AutoBuff);
                  }

                  if (mode instanceof AutoDanhNguoi) {
                     if (autoDanhNguoi.type_akn != 1 && (Char.getMyChar().myskill == null || Char.getMyChar().myskill.template.id != Auto.my_skill.template.id)
                        )
                      {
                        Char.getMyChar().myskill = Auto.my_skill;
                     }
                  } else if (Auto.my_skill != null && (Char.getMyChar().myskill == null || Char.getMyChar().myskill.template.id != Auto.my_skill.template.id)) {
                     Char.getMyChar().myskill = Auto.my_skill;
                  }

                  if (autoDan) {
                     Auto.autodan();
                  }

                  if (Char.getMyChar().cHP > 0 && Auto.coStateChoQuat()) {
                     Auto.xoaStateChoQuat();
                  }

                  boolean var8 = ItemFilterEngine.tickReturnSaleBeforeAuto();
                  if (!var8) {
                     mode.auto();
                  }

                  boolean var9 = auto50DangTick();
                  if (!var9) {
                     dunghpmp();
                     tusat_hetmp();
                     tinhluyen();
                  }

                  ItemFilterEngine.tick();
                  ItemFilterEngine.tryReturnToSell();
                  if (!var9) {
                     mua_thucan();
                     luyen_thach();
                  }

                  if (Char.autoCongKyNang && mode instanceof AutoNv20) {
                     boolean var11 = false;
                     if (Char.getMyChar().sPoint > 0
                        && !this.kn_dang_cho_ack()
                        && Auto.my_skill != null
                        && Auto.my_skill.point < Auto.my_skill.template.maxPoint) {
                        SkillTemplate var12 = Auto.my_skill.template;
                        int var13 = 0;

                        for (int var14 = Auto.my_skill.point + 1;
                           var14 <= var12.maxPoint && var12.g[var14].level <= Char.getMyChar().cLevel && var13 < Char.getMyChar().sPoint;
                           var14++
                        ) {
                           var13++;
                        }

                        if (var13 > 0) {
                           int var30 = kn_point_cua(var12.id);
                           Service.gI().upSkill(var12.id, var13);
                           var11 = true;

                           for (int var15 = 0; var15 < 30 && kn_point_cua(var12.id) <= var30; var15++) {
                              AutoUtil.sleep(100L);
                           }

                           if (kn_point_cua(var12.id) > var30) {
                              this.kn_cong_chua_ap = true;
                           } else {
                              this.kn_ack_id = var12.id;
                              this.kn_ack_point = var30;
                              this.kn_ack_at = System.currentTimeMillis();
                           }
                        }
                     }

                     if (!var11 && this.kn_cong_chua_ap) {
                        this.kn_cong_chua_ap = false;
                        TraceTask1011.reloginSessionStart("OUT_IN_AP_KY_NANG");
                        Relogin.start();
                     }
                  }

                  if (Char.autoCongTiemNang && Char.getMyChar().pPoint > 0 && mode instanceof AutoNv20) {
                     int var6 = Char.getMyChar().isUseLongRangeWeapon() ? 3 : 0;
                     if (Char.getMyChar().pPoint >= 100) {
                        Service.gI().upPotential(2, 40);
                        Service.gI().upPotential(var6, 60);
                     } else {
                        Service.gI().upPotential(var6, Char.getMyChar().pPoint);
                     }

                     AutoSignal.waitPotential();
                  }

                  if (!var9
                     && (TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID))
                     && Char.luyen_da
                     && solg_hanhtrang() > 0
                     && solg_hanhtrang() < 10
                     && Char.getMyChar().ctaskId > 9
                     && check_solg_da()) {
                     boolean var24;
                     if (var24 = TileMap.isTruong(TileMap.mapID)) {
                        Item var7;
                        if ((var7 = get_item(37)) == null && (var7 = get_item(35)) == null) {
                           GameScr.npc_b(4, 0, 0);
                           AutoUtil.sleep(100L);
                           Service.gI().buyItem(9, 6, 1);
                           AutoUtil.sleep(2000L);
                           var7 = get_item(35);
                        }

                        if (var7 != null) {
                           Service.gI().useItemChangeMap(var7.indexUI, 5);
                           TileMap.waitMapLoad();
                        }
                     }

                     if (TileMap.isLang(TileMap.mapID)) {
                        GameScr.npc_b(6, 1, 1);
                        AutoUtil.sleep(2000L);
                        MyVector var28 = new MyVector();

                        label344:
                        for (int var31 = 0; var31 < Char.lv_luyenda - 1; var31++) {
                           var28.removeAllElements();

                           for (int var25 = 0; var25 < Char.getMyChar().arrItemBag.length; var25++) {
                              Item var32;
                              if ((var32 = Char.getMyChar().arrItemBag[var25]) != null && var32.template.id == var31) {
                                 var28.addElement(var32);
                              }
                           }

                           while (var28.size() >= 4) {
                              byte var26 = 1;

                              for (int var16 = var31;
                                 var16 < Char.lv_luyenda - 1 && GameScr.db[var16] <= Char.getMyChar().yen && var26 << 2 <= var28.size() && var26 < 16;
                                 var16++
                              ) {
                                 var26 <<= 2;
                              }

                              if (var26 == 1) {
                                 break label344;
                              }

                              GameScr.bz = new Item[24];

                              for (int var34 = 0; var34 < var26; var34++) {
                                 Item var33 = (Item)var28.elementAt(0);
                                 GameScr.bz[var34] = var33;
                                 Char.getMyChar().arrItemBag[var33.indexUI] = null;
                                 var28.removeElementAt(0);
                              }

                              Service.gI().crystalCollectLock(GameScr.bz);
                              AutoUtil.sleep(2000L);
                              if (GameScr.bz[0] != null) {
                                 Char.getMyChar().arrItemBag[GameScr.bz[0].indexUI] = GameScr.bz[0];
                              }
                           }
                        }

                        GameCanvas.readPart();
                     }

                     if (Char.getMyChar().arrItemBox == null) {
                        Service.gI().requestItem(4);
                        AutoUtil.sleep(7000L);
                     }

                     if (GameScr.npc_i(5) != null
                        && (Math.abs(GameScr.npc_i(5).cx1 - Char.getMyChar().cx1) > 22 || Math.abs(GameScr.npc_i(5).cy1 - Char.getMyChar().cy1) > 22)) {
                        Char.move(GameScr.npc_i(5).cx1, GameScr.npc_i(5).cy1);
                     }

                     GameScr.gI().doOpenUI(4);
                     int var10 = 0;

                     for (int var27 = solg_ruong(); var10 < Char.getMyChar().arrItemBag.length; var10++) {
                        Item var29;
                        if ((var29 = Char.getMyChar().arrItemBag[var10]) != null && var29.template.id == Char.lv_luyenda - 1 && var27 > 0) {
                           Service.gI().itemBagToBox(var29.indexUI);
                           var27--;
                        }
                     }

                     if (var24) {
                        Auto.tusat_vdmq();
                     }

                     if (Char.luyen_da) {
                        GameScr.gI().doBag();
                        Service.gI().bagSort();
                        GameScr.gI().resetButton();
                     }
                  }

                  if (GameCanvas.currentScreen instanceof GameScr && connect) {
                     if (Char.getMyChar().cx1 != perCx || Char.getMyChar().cy1 != perCy) {
                        lastTimeCheck = System.currentTimeMillis();
                        perCx = Char.getMyChar().cx1;
                        perCy = Char.getMyChar().cy1;
                     }

                     if (System.currentTimeMillis() - lastTimeCheck >= 300000L && !Mob.check()) {
                        Mob.getMob();
                        AutoUtil.sleep(500L);
                        Char.move(perCx, perCy);
                        lastTimeCheck = System.currentTimeMillis();
                     }
                  }

                  if (pkam && !var9 && Char.getMyChar().ae * 100L / GameScr.exps[Char.getMyChar().cLevel] >= 90L) {
                     mode = null;
                     Session_ME.gI().close();
                     GameCanvas.instance.resetToLoginScr();
                  }
               }

               if (GameCanvas.currentScreen instanceof GameScr && giuKetNoi) {
                  gkn_run();
               }

               autoOnOff_tick();
               party();
               nhipNhom();
               theoNhomTick();
               tudung();
               if (GameScr.cr) {
                  if (GameScr.aw == 4) {
                     for (int var19 = 0; var19 < 16; var19++) {
                        Item var22;
                        if ((var22 = Char.getMyChar().arrItemBody[var19]) != null
                           && var22.options == null
                           && System.currentTimeMillis() - lastEquipmentInfoRequestAt >= 600L) {
                           lastEquipmentInfoRequestAt = System.currentTimeMillis();
                           Service.gI().requestItemInfo(var22.typeUI, var22.indexUI);
                           TraceTask1011.itemInfoReq("EQUIPMENT", "BODY", var22.typeUI, var22.indexUI);
                           break;
                        }
                     }
                  }

                  if (GameScr.aw == 5) {
                     for (int var20 = 0; var20 < 5; var20++) {
                        Item var23;
                        if ((var23 = Char.getMyChar().arrItemMounts[var20]) != null
                           && var23.options == null
                           && System.currentTimeMillis() - lastEquipmentInfoRequestAt >= 600L) {
                           lastEquipmentInfoRequestAt = System.currentTimeMillis();
                           Service.gI().requestItemInfo(var23.typeUI, var23.indexUI);
                           TraceTask1011.itemInfoReq("EQUIPMENT", "MOUNT", var23.typeUI, var23.indexUI);
                           break;
                        }
                     }
                  }
               }

               TraceTask1011.tick();
               if (System.currentTimeMillis() - this.time_ktg >= 600000L) {
                  this.time_ktg = System.currentTimeMillis();
                  Info.addInfo("Phiên bản được mua tại web nsotien.com. Tuyệt đối không tải từ nguồn khác tránh keylog", 80, mFont.d);
                  ChatManager.gI().addChat(TextGame.ok[0], "admin", "Phiên bản được mua tại web nsotien.com. Tuyệt đối không tải từ nguồn khác tránh keylog");
               }

               long var18;
               Thread.sleep((var18 = System.currentTimeMillis() - var4) < 100L ? 100L - var18 : 1L);
            }
         } catch (Exception var17) {
         }
      }
   }

   private static boolean dangODiemNhatDo() {
      if (!TileMap.isLang(TileMap.mapID) && !TileMap.isTruong(TileMap.mapID)) {
         popup_chat("Bạn cần phải đứng ở làng hoặc trường");
         return false;
      } else {
         return true;
      }
   }

   public static boolean lenhchat(String var0) {
      int var1 = 0;
      StringBuffer var2 = new StringBuffer();
      StringBuffer var3 = new StringBuffer();

      for (int var4 = 0; var4 < var0.length(); var4++) {
         char var5;
         if ((var5 = var0.charAt(var4)) >= '0' && var5 <= '9' || var5 == ' ') {
            while (var4 < var0.length() && (var5 = var0.charAt(var4)) >= '0' && var5 <= '9') {
               var3.append(var5);
               var4++;
            }
            break;
         }

         var2.append(var5);
      }

      String var17 = var2.toString().toLowerCase();
      if (var3.length() > 0) {
         try {
            var1 = Integer.parseInt(var3.toString());
         } catch (Exception var14) {
         }
      }

      if (chanLenhAuto50(var17) || chanLenhAuto50(var0)) {
         return true;
      } else if (var17.equals("layall")) {
         if (dangODiemNhatDo()) {
            addmode(new AutoLayDo(-1));
         }

         return true;
      } else if (var17.equals("catall")) {
         if (dangODiemNhatDo()) {
            addmode(new AutoCatDo(-1));
         }

         return true;
      } else if (var17.equals("lay")) {
         if (dangODiemNhatDo()) {
            addmode(new AutoLayDo(var1));
         }

         return true;
      } else if (var17.equals("cat")) {
         if (dangODiemNhatDo()) {
            addmode(new AutoCatDo(var1));
         }

         return true;
      } else if (var17.equals("autopk")) {
         autoPK.start();
         addmode(autoPK);
         return true;
      } else if (var0.equals("nv53")) {
         n53.run();
         addmode(n53);
         return true;
      } else if (var0.equals("nv55")) {
         n55.run();
         addmode(n55);
         return true;
      } else if (var0.equals("nv49")) {
         n49.run();
         addmode(n49);
         return true;
      } else if (var17.equals("att")) {
         autoTaThu.resetQuest();
         addmode(autoTaThu);
         return true;
      } else if (var17.equals("anv")) {
         autoNVHN.resetQuest();
         addmode(autoNVHN);
         return true;
      } else if (var17.equals("boss")) {
         Auto_VPSK.idboss = var1;
         popup_chat("Auto đánh boss khi ăn vpsk: " + Auto_VPSK.idboss);
         return true;
      } else if (var17.equals("aboss")) {
         aVpsk.run(var1, 0);
         addmode(aVpsk);
         return true;
      } else if (var17.equals("ask")) {
         aVpsk.run(var1, 1);
         addmode(aVpsk);
         return true;
      } else if (var17.equals("hd")) {
         new MenuHangDong().show();
         return true;
      } else if (var17.equals("cd")) {
         Display.getDisplay(GameMidlet.g).setCurrent(new Setting());
         return true;
      } else if (var17.equals("ky")) {
         Display.getDisplay(GameMidlet.g).setCurrent(new KichYen());
         return true;
      } else if (var17.equals("akn3")) {
         isApk = AutoUtil.toggleSetting(isApk, "auto PK lại những ig PK mình ", "isApk");
         return true;
      } else if (var17.equals("nst") || var0.equals("as50")) {
         toggleAuto50();
         return true;
      } else if (var17.equals("st") || var17.equals("cdas")) {
         FormAs50.show();
         return true;
      } else if (var0.equals("as10")) {
         if (chanKhiAuto50("Auto 10")) {
            return true;
         } else {
            addmode(new AutoNv10());
            return true;
         }
      } else if (var0.equals("as20")) {
         if (chanKhiAuto50("Auto 20")) {
            return true;
         } else {
            addmode(new AutoNv20());
            return true;
         }
      } else if (var17.equals("hlct")) {
         if (var1 <= 0) {
            popup_chat("Tắt auto hlct");
            hc_hlct = -1;
            RMS.saveRMSInt("hc_hlct", -1);
         } else {
            hc_hlct = var1;
            popup_chat("Auto hlct khi hc >= " + hc_hlct);
            RMS.saveRMSString("hc_hlct", String.valueOf(hc_hlct));
         }

         return true;
      } else if (var17.equals("adan")) {
         autoDan = AutoUtil.toggleSetting(autoDan, "auto dùng đan", "autoDan");
         return true;
      } else if (var17.equals("cs")) {
         isCuuSat = AutoUtil.toggleSetting(isCuuSat, "auto cừu sát theo ds pk", "isCuuSat");
         return true;
      } else if (var17.equals("ln")) {
         loc_nhom = AutoUtil.toggleSetting(loc_nhom, "auto lọc lời mời", "loc_nhom");
         return true;
      } else if (var17.equals("ktko")) {
         ListKO.gI().show();
         return true;
      } else if (var17.contains("lha")) {
         if (var1 == 0) {
            popup_chat("Chưa nhập số phiếu cần lật");
            return true;
         } else {
            GameScr.gI().doOpenUI(38);
            new Thread(new AutoLatHinh(var1)).start();
            popup_chat("Auto Lật " + var1 + " Phiếu Tốc độ " + speedLh);
            return true;
         }
      } else if (var17.equals("akn")) {
         if (var1 == 1) {
            popup_chat("Bật auto đánh người");
         } else if (var1 == 0) {
            popup_chat("Bật tự đánh người");
         } else if (var1 == 2) {
            popup_chat("Bật auto đánh người theo ListPk");
         }

         autoDanhNguoi.start(var1);
         addmode(autoDanhNguoi);
         return true;
      } else if (var17.equals("f")) {
         popup_chat("Bật Buff HS Xa");
         runBuff(true, true);
         return true;
      } else if (var17.equals("bux")) {
         popup_chat("Bật Buff Xa");
         runBuff(true, false);
         return true;
      } else if (var17.equals("hd")) {
         new MenuHangDong().show();
         return true;
      } else if (var17.equals("s")) {
         if (var1 > 0) {
            isFakeRun = true;
            fakeRun = var1;
            popup_chat("Tốc độ chạy: " + fakeRun);
         } else {
            popup_chat("Lỗi fake giày");
         }

         return true;
      } else if (var17.equals("pt")) {
         if (!Char.getMyChar().cName.equals(ig_lead)) {
            popup_chat("Bạn không phải trưởng nhóm");
            return true;
         } else {
            popup_chat("PT nhóm");

            for (int var15 = 0; var15 < listParty.size(); var15++) {
               String var20;
               if (!check_nhom3(var20 = (String)listParty.elementAt(var15))) {
                  Service.gI().addParty(var20);
               }
            }

            return true;
         }
      } else if (var17.equals("gd")) {
         if (Char.getMyChar().charFocus != null) {
            addmode(new AutoGiaoDich(Char.getMyChar().charFocus.cName, var1));
         } else {
            popup_chat("Hãy chỉ vào nhân vật cần giao dịch");
         }

         return true;
      } else if (var17.equals("nhan")) {
         addmode(new AutoNhando());
         return true;
      } else if (var17.equals("ltd")) {
         if (!TileMap.isLang(TileMap.mapID) && !TileMap.isTruong(TileMap.mapID)) {
            popup_chat("Hãy đứng ở trường hoặc làng");
         } else {
            GameScr.npc_h(5);
            Service.gI().openMenu(5);
            Service.gI().menu((byte)0, 5, 1, 0);
         }

         return true;
      } else if (var17.equals("locdo")) {
         AutoMenu.showLocDoMenu();
         return true;
      } else if (var17.equals("hsl")) {
         hsl = AutoUtil.toggleSetting(hsl, "auto hồi sinh lượng", "hsl");
         return true;
      } else if (var17.equals("f")) {
         GameScr.gI().doOpenUI(var1);
         return true;
      } else if (var17.equals("ak")) {
         if (mode == aTuDanh) {
            popup_chat("Tắt tự đánh");
            mode = null;
         } else {
            popup_chat("Bật tự đánh");
            aTuDanh.start();
            addmode(aTuDanh);
         }

         return true;
      } else if (var17.equals("dck")) {
         if (dck = !dck) {
            popup_chat("Tắt đánh chuyển khu");
         } else {
            popup_chat("Bật đánh chuyển khu");
            GameCanvas.al.show("Khu", new Command1("Đặt", 1241), 1);
            GameCanvas.al.a.setTemplate(k());
         }

         return true;
      } else if (var17.equals("ta")) {
         GameScr.gI().doOpenUI(9);
         return true;
      } else if (var17.equals("kts")) {
         if (var1 == 0) {
            var1 = -1;
         }

         popup_chat("KC Tàn sát " + var1);
         x_kts = Char.getMyChar().cx1;
         y_kts = Char.getMyChar().cy1;
         kcts = var1;
         return true;
      } else if (var17.equals("ait")) {
         ItemTemplate var19 = ItemTemplates.getPart((short)var1);
         if (var19 != null) {
            them(listItemPick, var19.id);
         }

         popup_chat("Thêm " + var19.name + " vào ds nhặt");
         return true;
      } else if (var17.equals("dcvt")) {
         if (dcvt) {
            RMS.saveRMSInt("phongdcvt", -1);
            popup_chat("Tắt đánh chuyển vị trí");
         } else {
            RMS.saveRMSInt("phongdcvt", 1);
            popup_chat("Bật đánh chuyển vị trí");
         }

         dcvt = !dcvt;
         if (Auto.isLeader()) {
            Service.gI().chatParty("dcvt " + (dcvt ? 1 : 0));
         }

         return true;
      } else if (var17.equals("avt")) {
         x_dcvt[TileMap.mapID].addElement(new Integer(Char.getMyChar().cx1));
         y_dcvt[TileMap.mapID].addElement(new Integer(Char.getMyChar().cy1));
         savevt();
         popup_chat("Thêm vị trí " + x_dcvt[TileMap.mapID].size() + " tại map: " + TileMap.mapID);
         if (Auto.isLeader()) {
            Service.gI().chatParty("avt " + Char.getMyChar().cx1 + " " + Char.getMyChar().cy1);
         }

         return true;
      } else if (var17.equals("dvt")) {
         x_dcvt[TileMap.mapID].removeAllElements();
         y_dcvt[TileMap.mapID].removeAllElements();
         savevt();
         popup_chat("Xoá tất cả vị trí tại map: " + String.valueOf(TileMap.mapID));
         if (Auto.isLeader()) {
            Service.gI().chatParty("dvt ");
         }

         return true;
      } else if (var17.equals("x")) {
         kc_nhat = var1 == 0 ? 150 : var1;
         popup_chat("Khoảng cách nhặt vp: " + kc_nhat);
         return true;
      } else if (var17.equals("pkam")) {
         if (pkam) {
            RMS.saveRMSInt("Phongpkam", -1);
            popup_chat("Tắt giữ lv và pk âm");
         } else {
            RMS.saveRMSInt("Phongpkam", 1);
            popup_chat("Bật giữ lv và pk âm");
         }

         pkam = !pkam;
         return true;
      } else if (var17.equals("a")) {
         Display.getDisplay(GameMidlet.g).setCurrent(new menu_pkam());
         return true;
      } else if (var17.equals("atpk")) {
         mode_pkam.runPkamExp();
         addmode(mode_pkam);
         popup_chat("Đi pk âm exp ngay lập tức");
         return true;
      } else if (var17.equals("atn")) {
         FormAutoNhom.show();
         return true;
      } else if (var17.equals("atb")) {
         FormAutoBuff.show();
         return true;
      } else if (var17.equals("v")) {
         Service.gI().luckyDraw((short)101, "", (byte)0);
         return true;
      } else if (var17.equals("t")) {
         popup_chat("Thêm nhóm");
         Char var18 = Char.getMyChar().charFocus;
         if (var18 != null) {
            if (!listParty.contains(var18.cName)) {
               listParty.addElement(var18.cName);
            }

            Service.gI().addParty(var18.cName);
         } else {
            String[] var24 = split_string(var0, " ");
            if (var24.length == 2) {
               if (!listParty.contains(var24[1])) {
                  listParty.addElement(var24[1]);
               }
            } else {
               popup_chat("Sai cú pháp");
            }

            Service.gI().addParty(var24[1]);
         }

         return true;
      } else if (var17.equals("cn")) {
         popup_chat("Xóa nhóm");
         ig_lead = null;
         listParty.removeAllElements();
         savenhom();
         return true;
      } else if (var17.equals("sn")) {
         savenhom();
         popup_chat("Lưu nhóm");
         return true;
      } else if (var17.equals("cy")) {
         if (mode != null) {
            long var23 = UpStats.yenGained();
            int var27 = UpStats.farmSec();
            if (var27 > 0) {
               popup_chat("Up " + var23 + " trong " + NinjaUtil.getTime(var27) + " perh=" + UpStats.yenPerHour());
            } else {
               popup_chat("Vừa mới bắt đầu");
            }
         } else {
            popup_chat("Bạn chưa up yên");
         }

         return true;
      } else if (var17.equals("clv")) {
         if (mode != null) {
            long var22 = UpStats.expGained();
            int var26 = UpStats.bodyFarmSec();
            if (var26 > 0) {
               float var10 = (float)UpStats.pctX100(var22) / 100.0F;
               long var11 = UpStats.expPerHour();
               float var13 = (float)UpStats.pctPerHourX100() / 100.0F;
               popup_chat("Up " + var22 + " - " + var10 + "% trong " + NinjaUtil.getTime(var26) + " perh=" + var11 + " - " + var13 + "%");
            } else {
               popup_chat("Vừa mới bắt đầu");
            }
         } else {
            popup_chat("Bạn chưa up level");
         }

         return true;
      } else if (var17.equals("b")) {
         gkn_openSetting();
         return true;
      } else if (var17.equals("n")) {
         if (var1 == 0) {
            var1 = 100;
         }

         popup_chat("Fake tầm ngang " + var1);
         fake_ngang = true;
         ngang = var1;
         return true;
      } else if (var17.equals("c")) {
         if (var1 == 0) {
            var1 = 100;
         }

         popup_chat("Fake tầm cao " + var1);
         fake_cao = true;
         cao = var1;
         return true;
      } else if (var17.equals("d")) {
         if (var1 == 0) {
            var1 = 50;
         }

         popup_chat("Độn thổ " + var1);
         Char.move(Char.getMyChar().cx1, Char.getMyChar().cy1 + var1);
         return true;
      } else if (var17.equals("u")) {
         if (var1 == 0) {
            var1 = 50;
         }

         popup_chat("Khinh công " + var1);
         Char.move(Char.getMyChar().cx1, Char.getMyChar().cy1 - var1);
         return true;
      } else if (var17.equals("l")) {
         if (var1 == 0) {
            var1 = 50;
         }

         popup_chat("Dịch trái " + var1);
         Char.move(Char.getMyChar().cx1 - var1, Char.getMyChar().cy1);
         return true;
      } else if (var17.equals("r")) {
         if (var1 == 0) {
            var1 = 50;
         }

         popup_chat("Dịch phải " + var1);
         Char.move(Char.getMyChar().cx1 + var1, Char.getMyChar().cy1);
         return true;
      } else if (var17.equals("fz") || var17.equals("bang")) {
         popup_chat("Đóng băng");
         dongbang_quai = true;
         dongbang_skill = true;
         return true;
      } else if (var17.equals("fs") || var17.equals("bangs")) {
         popup_chat("Đóng băng skill");
         dongbang_skill = true;
         return true;
      } else if (var17.equals("fb") || var17.equals("bangb")) {
         popup_chat("Đóng băng quái và boss");
         dongbang_quai = true;
         return true;
      } else if (var17.equals("pbang")) {
         popup_chat("Phá băng");
         dongbang_quai = false;
         dongbang_skill = false;
         return true;
      } else if (var17.equals("g")) {
         Char var6 = Char.getMyChar();
         if (var6.charFocus != null) {
            popup_chat("MoveTo " + var6.charFocus.cName);
            Char.move(var6.charFocus.cx1, var6.charFocus.cy1);
         } else if (var6.npcFocus != null) {
            popup_chat("MoveTo " + var6.npcFocus.cName);
            Char.move(var6.npcFocus.cx1, var6.npcFocus.cy1);
         } else if (var6.mobFocus != null) {
            popup_chat("MoveTo " + var6.mobFocus.getTemplate().g);
            Char.move(var6.mobFocus.i, var6.mobFocus.j);
         } else if (var6.itemFocus != null) {
            popup_chat("MoveTo " + var6.itemFocus.template.name);
            Char.move(var6.itemFocus.x, var6.itemFocus.y);
         }

         return true;
      } else if (var17.equals("ts")) {
         if (giuKetNoi) {
            giuKetNoi = false;
            popup_chat("Tắt auto giữ kết nối");
         }

         Mob var21;
         if ((var21 = Mob.b123(var1)) == null) {
            if (run_ts(-1, TileMap.mapID)) {
               popup_chat("Tàn sát all");
            }
         } else if (run_ts(var21.s, TileMap.mapID)) {
            popup_chat("Tàn sát " + var21.getTemplate().g + " lv " + var1);
         }

         return true;
      } else if (var17.equals("tsn")) {
         if (giuKetNoi) {
            giuKetNoi = false;
            popup_chat("Tắt auto giữ kết nối");
         }

         if (GameScr.vParty.size() <= 0 || ((Party)GameScr.vParty.firstElement()).a != Char.getMyChar().idChar) {
            popup_chat("Chưa có nhóm hoặc ko phải nhóm trưởng");
         } else {
            Mob var7;
            if ((var7 = Mob.b123(var1)) == null) {
               if (run_ts(-1, TileMap.mapID)) {
                  autoTansat.danh_nhom = true;
                  beginGroupFollowSession();
                  rebroadcastGroupTansat();
                  popup_chat("Tàn sát nhóm all");
               }
            } else if (run_ts(var7.s, TileMap.mapID)) {
               autoTansat.danh_nhom = true;
               beginGroupFollowSession();
               rebroadcastGroupTansat();
               popup_chat("Tàn sát nhóm " + var7.getTemplate().g + " lv " + var1);
            }
         }

         return true;
      } else if (var17.equals("tsx")) {
         if (giuKetNoi) {
            giuKetNoi = false;
            popup_chat("Tắt auto giữ kết nối");
         }

         MobTemplate var25 = var1 >= 0 && var1 < Mob.b.length ? Mob.b[var1] : null;
         if (var25 == null) {
            if (run_ts(-1, TileMap.mapID)) {
               popup_chat("Tàn sát all");
            }
         } else if (run_ts(var25.e, TileMap.mapID)) {
            popup_chat("Tàn sát " + var25.g + " id " + var1);
         }

         return true;
      } else if (!var17.equals("tsnx")) {
         if (var17.equals("die")) {
            tusat();
            return true;
         } else if (var17.equals("gm")) {
            new Thread(new goto_map(var1)).start();
            return true;
         } else if (var17.equals("p") || var17.equals("e")) {
            popup_chat("Tắt auto");
            mode = null;
            return true;
         } else if (var17.equals("k")) {
            new Thread(new chuyenkhu(var1)).start();
            return true;
         } else if (var17.equals("nm")) {
            popup_chat("Next map: " + var1);
            TileMap.nextMap(var1, -1);
            return true;
         } else if (var17.equals("npc")) {
            if (var1 < Npc.arrNpcTemplate.length) {
               popup_chat("Act NPC: " + Npc.arrNpcTemplate[var1].name);
               GameScr.npc_h(var1);
            }

            return true;
         } else if (var17.equals("hs")) {
            popup_chat("Next to Hirosaki");
            new Thread(new goto_map(1)).start();
            return true;
         } else if (var17.equals("hr")) {
            popup_chat("Next to Haruna");
            new Thread(new goto_map(27)).start();
            return true;
         } else if (var17.equals("oz")) {
            popup_chat("Next to Ozawa(Oozaka)");
            new Thread(new goto_map(72)).start();
            return true;
         } else if (var17.equals("kj")) {
            popup_chat("Next to Kojin");
            new Thread(new goto_map(10)).start();
            return true;
         } else if (var17.equals("sz")) {
            popup_chat("Next to Sanzu");
            new Thread(new goto_map(17)).start();
            return true;
         } else if (var17.equals("tn")) {
            popup_chat("Next to Tone");
            new Thread(new goto_map(22)).start();
            return true;
         } else if (var17.equals("lc")) {
            popup_chat("Next to Chài");
            new Thread(new goto_map(32)).start();
            return true;
         } else if (var17.equals("ck")) {
            popup_chat("Next to Chakumi");
            new Thread(new goto_map(38)).start();
            return true;
         } else if (var17.equals("eg")) {
            popup_chat("Next to Echigo");
            new Thread(new goto_map(43)).start();
            return true;
         } else if (var17.equals("os")) {
            popup_chat("Next to Oshin");
            new Thread(new goto_map(48)).start();
            return true;
         } else if (var17.equals("mnvp")) {
            popup_chat("Next to Map Nhiệm Vụ Phụ");
            TaskOrder var9;
            if ((var9 = Char.get_nvhn(0)) != null) {
               new Thread(new goto_map(var9.g)).start();
            }

            return true;
         } else {
            return false;
         }
      } else {
         if (giuKetNoi) {
            giuKetNoi = false;
            popup_chat("Tắt auto giữ kết nối");
         }

         if (GameScr.vParty.size() > 0 && ((Party)GameScr.vParty.firstElement()).a == Char.getMyChar().idChar) {
            MobTemplate var8 = var1 >= 0 && var1 < Mob.b.length ? Mob.b[var1] : null;
            if (var8 == null) {
               if (run_ts(-1, TileMap.mapID)) {
                  autoTansat.danh_nhom = true;
                  beginGroupFollowSession();
                  rebroadcastGroupTansat();
                  popup_chat("Tàn sát nhóm all");
               }
            } else if (run_ts(var8.e, TileMap.mapID)) {
               autoTansat.danh_nhom = true;
               beginGroupFollowSession();
               rebroadcastGroupTansat();
               popup_chat("Tàn sát nhóm " + var8.g + " id " + var1);
            }
         } else {
            popup_chat("Chưa có nhóm hoặc ko phải nhóm trưởng");
         }

         return true;
      }
   }

   public static void tusat() {
      Char var0 = Char.getMyChar();
      if (!check_item(37) && !check_item(35)) {
         Npc var1;
         if ((var1 = GameScr.npc_i(13)) != null && Math.abs(var1.cx1 - var0.cx1) <= 200 && Math.abs(var1.cy1 - var0.cy1) <= 200) {
            Char.move(var1.cx1 > 200 ? var1.cx1 - 200 : var1.cx1 + 200, var1.cy1);
         }

         Service.gI().openUIZone();
      } else {
         Char.move(var0.cx1, TileMap.pxh);
      }
   }

   public static boolean isPkMode() {
      return mode instanceof AutoPkam || mode instanceof AutoChoPK || mode instanceof AutoDanhPK;
   }

   public static boolean check_nhatdo(ItemTemplate var0) {
      for (int var1 = 0; var1 < listItemPick.length; var1++) {
         if (listItemPick[var1] > -1 && var0.id == listItemPick[var1]) {
            return true;
         }
      }

      if (var0.type == 26) {
         return Char.nhat_da && var0.id >= Char.lv_da - 1;
      } else if (var0.type != 16 && var0.type != 17) {
         if (var0.type == 19) {
            return Char.nhat_yen;
         } else if (var0.isTypeBody()) {
            return Char.nhat_tbi && var0.level >= Char.lv_tbi;
         } else if (var0.b()) {
            return Char.nhat_vpnv;
         } else {
            return var0.type == 27 && var0.name.startsWith("Sách võ công") ? Char.nhat_svc : false;
         }
      } else {
         return Char.nhat_hpmp && var0.level >= Char.lv_hpmp;
      }
   }

   public static boolean check_item(int var0) {
      Item[] var1 = Char.getMyChar().arrItemBag;

      for (int var2 = 0; var2 < var1.length; var2++) {
         if (var1[var2] != null && var1[var2].template.id == var0) {
            return true;
         }
      }

      return false;
   }

   public static Item get_item(int var0) {
      Item[] var1 = Char.getMyChar().arrItemBag;

      for (int var2 = 0; var2 < var1.length; var2++) {
         if (var1[var2] != null && var1[var2].template.id == var0) {
            return var1[var2];
         }
      }

      return null;
   }

   public static int index_item(int var0) {
      Item[] var1 = Char.getMyChar().arrItemBag;

      for (int var2 = 0; var2 < var1.length; var2++) {
         if (var1[var2] != null && var1[var2].template.id == var0) {
            return var2;
         }
      }

      return -1;
   }

   public static int solg_vp(int var0) {
      Item[] var1 = Char.getMyChar().arrItemBag;
      int var2 = 0;

      for (int var3 = 0; var3 < var1.length; var3++) {
         if (var1[var3] != null && var1[var3].template.id == var0) {
            if (var1[var3].template.isUpToUp) {
               var2 += var1[var3].quantity;
            } else {
               var2++;
            }
         }
      }

      return var2;
   }

   public static String[] split_string(String var0, String var1) {
      int var2 = 0;
      int var3 = var1.length();

      for (int var4 = var0.indexOf(var1, 0); var4 != -1; var2++) {
         var4 += var3;
         var4 = var0.indexOf(var1, var4);
      }

      String[] var5 = new String[var2 + 1];
      int var9 = var0.indexOf(var1);
      int var6 = 0;

      int var7;
      for (var7 = 0; var9 != -1; var7++) {
         var5[var7] = var0.substring(var6, var9);
         var6 = var9 + var3;
         var9 = var0.indexOf(var1, var6);
      }

      var5[var7] = var0.substring(var6, var0.length());
      return var5;
   }

   public static int[] onoffParse(String var0) {
      int[] var1 = new int[0];
      if (var0 != null && var0.trim().length() > 0) {
         String[] var2 = split_string(var0.trim(), ",");
         var1 = new int[var2.length];
         int var3 = 0;

         for (int var4 = 0; var4 < var2.length; var4++) {
            try {
               String var5 = var2[var4].trim();
               int var6 = var5.indexOf(58);
               if (var6 > 0) {
                  int var7 = Integer.parseInt(var5.substring(0, var6).trim());
                  int var8 = Integer.parseInt(var5.substring(var6 + 1).trim());
                  if (var7 >= 0 && var7 <= 23 && var8 >= 0 && var8 <= 59) {
                     var1[var3++] = var7 * 60 + var8;
                  }
               }
            } catch (Exception var9) {
            }
         }

         int[] var11 = new int[var3];
         System.arraycopy(var1, 0, var11, 0, var3);
         return var11;
      } else {
         return var1;
      }
   }

   public static String onoffToStr(int[] var0) {
      if (var0.length == 0) {
         return "-";
      } else {
         StringBuffer var1 = new StringBuffer();

         for (int var2 = 0; var2 < var0.length; var2++) {
            if (var2 > 0) {
               var1.append(',');
            }

            var1.append(var0[var2] / 60).append(':');
            int var3 = var0[var2] % 60;
            if (var3 < 10) {
               var1.append('0');
            }

            var1.append(var3);
         }

         return var1.toString();
      }
   }

   public static boolean onoffContains(int[] var0, int var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] == var1) {
            return true;
         }
      }

      return false;
   }

   public static int[] onoffSnapshot(int[] var0) {
      int[] var1 = new int[var0.length];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = advCC_calcDay(var0[var2] / 60, var0[var2] % 60);
      }

      return var1;
   }

   public static String onoffNextOnStr() {
      Calendar var0 = Calendar.getInstance();
      var0.setTimeZone(TimeZone.getTimeZone("GMT+7"));
      int var1 = var0.get(11) * 60 + var0.get(12);
      int var2 = var0.get(5);
      int var3 = -1;
      int var4 = -1;

      for (int var5 = 0; var5 < onoffOnTimes.length; var5++) {
         int var6 = onoffOnTimes[var5];
         if (var4 < 0 || var6 < var4) {
            var4 = var6;
         }

         if (var5 < onoffOnDays.length && onoffOnDays[var5] != var2 && var6 >= var1 && (var3 < 0 || var6 < var3)) {
            var3 = var6;
         }
      }

      int var7 = var3 >= 0 ? var3 : var4;
      return var7 < 0 ? "-" : onoffToStr(new int[]{var7});
   }

   public static int advCC_calcDay(int var0, int var1) {
      Calendar var2 = Calendar.getInstance();
      var2.setTimeZone(TimeZone.getTimeZone("GMT+7"));
      if (var0 >= 0 && var1 >= 0) {
         int var3 = var2.get(11);
         int var4 = var2.get(12);
         if (var0 == 0) {
            return var3 == 0 && var4 < var1 ? var2.get(5) - 1 : var2.get(5);
         } else {
            return var3 >= var0 && (var3 != var0 || var4 >= var1) ? var2.get(5) : var2.get(5) - 1;
         }
      } else {
         return var2.get(5);
      }
   }

   private static void autoOnOff_tick() {
      if (onoffOffEnabled && onoffOffTimes.length != 0) {
         Calendar var0 = Calendar.getInstance();
         var0.setTimeZone(TimeZone.getTimeZone("GMT+7"));
         int var1 = var0.get(5);
         int var2 = var0.get(11) * 60 + var0.get(12);

         for (int var3 = 0; var3 < onoffOffTimes.length; var3++) {
            if (onoffOffDays[var3] != var1 && var2 >= onoffOffTimes[var3]) {
               onoffOffDays[var3] = var1;
               if (onoffOnEnabled && onoffOnTimes.length > 0) {
                  onoffArmed = true;
                  onoffOnDays = onoffSnapshot(onoffOnTimes);
               }

               Relogin.scheduledOff = true;
               Session_ME.gI().close();
               GameCanvas.instance.resetToLoginScr();
               return;
            }
         }
      }
   }

   public static void loadAutoOnOff() {
      String var0 = RMS.loadRMSString("autoOnOff");
      if (var0 != null && var0.length() > 0) {
         if (var0.startsWith("v2;")) {
            String[] var8 = split_string(var0, ";");
            if (var8.length > 1) {
               onoffOnEnabled = var8[1].equals("1");
            }

            if (var8.length > 2) {
               onoffOffEnabled = var8[2].equals("1");
            }

            if (var8.length > 3 && !var8[3].equals("-")) {
               onoffOnTimes = onoffParse(var8[3]);
            }

            if (var8.length > 4 && !var8[4].equals("-")) {
               onoffOffTimes = onoffParse(var8[4]);
            }
         } else {
            String[] var1 = split_string(var0, ";");

            try {
               int var2 = Integer.parseInt(var1[0]);
               int var3 = Integer.parseInt(var1[1]);
               int var4 = Integer.parseInt(var1[2]);
               int var5 = Integer.parseInt(var1[3]);
               boolean var6 = var1.length > 4 && (var1[4].equals("1") || var1[4].equalsIgnoreCase("true"));
               if (var2 >= 0) {
                  onoffOffTimes = new int[]{var2 * 60 + var3};
               }

               if (var4 >= 0) {
                  onoffOnTimes = new int[]{var4 * 60 + var5};
               }

               onoffOffEnabled = var6 && onoffOffTimes.length > 0;
               onoffOnEnabled = var6 && onoffOnTimes.length > 0;
            } catch (Exception var7) {
            }
         }

         onoffOffDays = onoffSnapshot(onoffOffTimes);
         onoffOnDays = onoffSnapshot(onoffOnTimes);
      }
   }

   public static void saveAutoPt() {
      try {
         RMS.saveRMS("autoPt", new byte[]{(byte)(autoPtOn ? 1 : 0), (byte)autoPtRole});
      } catch (Exception var1) {
      }
   }

   public static void loadAutoPt() {
      try {
         byte[] var0 = RMS.loadRMS("autoPt");
         if (var0 != null && var0.length >= 2) {
            autoPtOn = var0[0] != 0;
            autoPtRole = var0[1] & 255;
            if (autoPtRole != 0 && autoPtRole != 1) {
               autoPtRole = 0;
            }
         }
      } catch (Exception var1) {
      }
   }

   public static void savenhom() {
      ByteArrayOutputStream var0 = new ByteArrayOutputStream();
      DataOutputStream var1 = new DataOutputStream(var0);

      try {
         var1.writeUTF(ig_lead == null ? "" : ig_lead);
         var1.writeByte(listParty.size());

         for (int var2 = 0; var2 < listParty.size(); var2++) {
            var1.writeUTF((String)listParty.elementAt(var2));
         }

         var1.flush();
         var0.flush();
         RMS.saveRMS("PhongGroup", var0.toByteArray());
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public static void gkn() {
      if (System.currentTimeMillis() - bw > 60000L) {
         bw = System.currentTimeMillis();
         MyVector var0;
         (var0 = new MyVector()).addElement(Char.getMyChar());
         Service.gI().sendPlayerAttack(new MyVector(), var0, 2);
      }
   }

   public static void them(short[] var0, short var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] == var1) {
            return;
         }
      }

      int var5 = -1;

      for (int var3 = 0; var3 < var0.length; var3++) {
         if (var0[var3] < 0) {
            var5 = var3;
            break;
         }
      }

      if (var5 == -1) {
         var5 = var0.length;
         short[] var6;
         System.arraycopy(var6 = new short[var0.length + 10], 0, var0, 0, var0.length);

         for (int var4 = var0.length; var4 < var6.length; var4++) {
            var6[var4] = -1;
         }

         var0 = var6;
      }

      var0[var5] = var1;
   }

   public static boolean check_list(short[] var0, short var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] == var1) {
            return true;
         }
      }

      return false;
   }

   public static void sapxep(short[] var0) {
      for (int var1 = 0; var1 < var0.length; var1++) {
         if (var0[var1] > 0) {
            for (int var2 = 0; var2 <= var1; var2++) {
               if (var0[var2] == -1) {
                  var0[var2] = var0[var1];
                  var0[var1] = -1;
                  break;
               }
            }
         }
      }
   }

   public static void xoa(short[] var0, short var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] == var1) {
            var0[var2] = -1;
         }
      }
   }

   private static void loadvt() {
      String var0;
      if ((var0 = RMS.loadRMSString("phongVT")) != null) {
         try {
            String[] var1 = split_string(var0, "_");

            for (int var2 = 0; var2 < var1.length; var2++) {
               try {
                  if (var1[var2].length() > 0) {
                     String[] var3 = split_string(var1[var2], ",");
                     int var4 = Integer.parseInt(var3[0]);
                     String[] var5 = split_string(var3[1], "@");
                     x_dcvt[var4].removeAllElements();
                     y_dcvt[var4].removeAllElements();

                     for (int var6 = 0; var6 < var5.length; var6++) {
                        try {
                           if (var5[var2].length() > 0) {
                              String[] var7 = split_string(var5[var6], ".");
                              x_dcvt[var4].addElement(new Integer(Integer.parseInt(var7[0])));
                              y_dcvt[var4].addElement(new Integer(Integer.parseInt(var7[1])));
                           }
                        } catch (Exception var8) {
                        }
                     }
                  }
               } catch (Exception var9) {
               }
            }
         } catch (Exception var10) {
         }
      }
   }

   private static void savevt() {
      String var0 = "";

      for (int var1 = 0; var1 < x_dcvt.length; var1++) {
         if (x_dcvt[var1].size() > 0) {
            String var2 = "";

            for (int var3 = 0; var3 < x_dcvt[var1].size(); var3++) {
               var2 = var2 + x_dcvt[var1].elementAt(var3) + ".";
               var2 = var2 + y_dcvt[var1].elementAt(var3) + "@";
            }

            var0 = var0 + var1 + "," + var2 + "_";
         }
      }

      RMS.saveRMSString("phongVT", var0);
   }

   public static String k() {
      String var0 = "";

      for (int var1 = 0; var1 < arr_dck.length; var1++) {
         var0 = var0 + (var1 == arr_dck.length - 1 ? String.valueOf(arr_dck[var1]) : arr_dck[var1] + " ");
      }

      return var0;
   }

   public static void e(String var0) {
      String[] var1;
      arr_dck = new int[(var1 = split_string(var0, " ")).length];

      for (int var2 = 0; var2 < var1.length; var2++) {
         try {
            arr_dck[var2] = Integer.parseInt(var1[var2]);
         } catch (Exception var4) {
            arr_dck[var2] = -1;
         }
      }
   }

   public static void rep_sms(String var0, String var1) {
      ChatManager.gI().addChat(var0, Char.getMyChar().displayName(), var1);
      Service.gI().chatPrivate(var0, var1);
      AutoUtil.sleep(20L);
   }

   public static void chatrieng(String var0, String var1) {
      if (var1.equals("check") && mode != null) {
         rep_sms(var0, "Tôi 1h up được " + UpStats.yenPerHour() + " yên");
         float var2 = (float)UpStats.pctPerHourX100() / 100.0F;
         rep_sms(var0, "Tôi 1h up được " + var2 + "%");
         rep_sms(var0, "Map up: " + TileMap.mapName + " khu " + TileMap.zoneID);
         rep_sms(var0, "Auto PK âm: " + (pkam ? "Có" : "Không"));
         rep_sms(var0, "Auto hang động: " + (MenuHangDong.autohd ? "Có" : "Không"));
         rep_sms(var0, String.format("Yên hiện tại: %,d", Char.getMyChar().yen));
         rep_sms(var0, "Lever hiện tại: " + Char.getMyChar().cLevel);
      }
   }

   static void announceLeaderZone() {
      if (GameCanvas.currentScreen instanceof GameScr) {
         if (Char.getMyChar() != null && Char.getMyChar().cName != null) {
            if (!(mode instanceof AutoPkam) && !(mode instanceof AutoChoPK) && !(mode instanceof AutoDanhPK)) {
               if (Auto.isLeader() && GameScr.vParty.size() > 1) {
                  if (!TileMap.isLang(TileMap.mapID) && !TileMap.isTruong(TileMap.mapID)) {
                     long var0 = System.currentTimeMillis();
                     if (var0 - lastLeaderZoneAnnounce >= 120000L) {
                        lastLeaderZoneAnnounce = var0;
                        Service.gI().chatParty("bufzone " + TileMap.mapID + " " + TileMap.zoneID);
                     }
                  }
               }
            }
         }
      }
   }

   public static void chatnhom(String var0, String var1) {
      String[] var2 = split_string(var1, " ");
      if (var2.length > 0 && var2[0].equals("as50")) {
         AutoNv.nhanTinHieuNhom(var0, var2);
      } else {
         if (!Auto.isLeader()) {
            if (var2[0].equals("bufzone")) {
               if (mode instanceof AutoBuff && var2.length >= 3) {
                  mode.map_auto = AutoUtil.str2Int(var2[1]);
                  mode.khu_auto = AutoUtil.str2Int(var2[2]);
                  mode.isPhoban = TileMap.isPhuBan(mode.map_auto);
               }

               return;
            }

            if (var2[0].equals("ts")) {
               if (!Char.danhtheonhom) {
                  return;
               }

               if (GameScr.vParty.size() == 0) {
                  return;
               }

               String var8 = ((Party)GameScr.vParty.firstElement()).d;
               if (!var8.equals(var0)) {
                  return;
               }

               if (ig_lead != null && !ig_lead.equals(var0)) {
                  return;
               }

               if (var2.length < 4) {
                  return;
               }

               int var11 = AutoUtil.str2Int(var2[1]);
               int var5 = AutoUtil.str2Int(var2[2]);
               int var6 = AutoUtil.str2Int(var2[3]);
               if (var11 < 0) {
                  return;
               }

               if (memberFollowBusy()) {
                  followOn = true;
                  followMap = var11;
                  followKhu = var5;
                  followLeader = var0;
                  followRxAt = System.currentTimeMillis();
                  return;
               }

               followOn = false;
               Auto var7 = timTrongChuoi(AutoBuff.class);
               if (var7 != null) {
                  var7.map_auto = var11;
                  var7.khu_auto = var5;
                  var7.isPhoban = TileMap.isPhuBan(var11);
                  return;
               }

               startTansatAsHead(var6, var11, var5, 1);
               return;
            }

            if (var2[0].equals("follow")) {
               boolean var3 = Char.danhtheonhom && GameScr.vParty.size() > 0 && !Auto.isLeader();
               if (!var3) {
                  return;
               }

               String var4 = ((Party)GameScr.vParty.firstElement()).d;
               if (!var4.equals(var0)) {
                  return;
               }

               if (ig_lead != null && !ig_lead.equals(var0)) {
                  return;
               }

               if (var2.length >= 3 && var2[1].equals("1")) {
                  followOn = true;
                  followMap = AutoUtil.str2Int(var2[2]);
                  followKhu = var2.length >= 4 ? AutoUtil.str2Int(var2[3]) : -1;
                  followLeader = var0;
                  followRxAt = System.currentTimeMillis();
               } else if (var2.length >= 2 && var2[1].equals("0")) {
                  releaseFollowAtCurrentLocation();
               }

               return;
            }

            if (var2[0].equals("dcvt")) {
               dcvt = Integer.parseInt(var2[1]) == 1;
               return;
            }

            if (var2[0].equals("avt")) {
               popup_chat("Thêm vị trí " + x_dcvt[TileMap.mapID].size() + " tại map " + TileMap.mapID);
               x_dcvt[TileMap.mapID].addElement(Integer.valueOf(var2[1]));
               y_dcvt[TileMap.mapID].addElement(Integer.valueOf(var2[2]));
               savevt();
               return;
            }

            if (var2[0].equals("dvt")) {
               popup_chat("Xoá tất cả vị trí tại map " + String.valueOf(TileMap.mapID));
               x_dcvt[TileMap.mapID].removeAllElements();
               y_dcvt[TileMap.mapID].removeAllElements();
               savevt();
               return;
            }

            if (mode != null) {
               if (var2[0].equals("khu")) {
                  mode.khu_auto = AutoUtil.str2Int(var2[1]);
                  return;
               }

               if (var2[0].equals("map")) {
                  mode.map_auto = AutoUtil.str2Int(var2[1]);
                  return;
               }
            }
         } else {
            if (var2[0].equals("follow?")) {
               for (int var9 = 0; var9 < GameScr.vParty.size(); var9++) {
                  if (((Party)GameScr.vParty.elementAt(var9)).d.equals(var0)) {
                     groupTsSyncPending = true;
                     return;
                  }
               }
            }

            if (var2[0].equals("ts?")) {
               for (int var10 = 0; var10 < GameScr.vParty.size(); var10++) {
                  if (((Party)GameScr.vParty.elementAt(var10)).d.equals(var0)) {
                     requestGroupTansatSync();
                     return;
                  }
               }
            }
         }
      }
   }

   static {
      if (RMS.loadRMS("PhongGroup") != null) {
         try {
            ByteArrayInputStream var0 = new ByteArrayInputStream(RMS.loadRMS("PhongGroup"));
            DataInputStream var1;
            if ((ig_lead = (var1 = new DataInputStream(var0)).readUTF()).equals("")) {
               ig_lead = null;
            }

            byte var2 = var1.readByte();

            for (byte var3 = 0; var3 < var2; var3++) {
               listParty.addElement(var1.readUTF());
            }

            var1.close();
            var0.close();
         } catch (Exception var13) {
         }
      }

      for (int var14 = 0; var14 < listItemDel.length; var14++) {
         listItemDel[var14] = -1;
      }

      for (int var15 = 0; var15 < listItemPick.length; var15++) {
         listItemPick[var15] = -1;
      }

      for (int var16 = 0; var16 < x_dcvt.length; var16++) {
         x_dcvt[var16] = new MyVector();
         y_dcvt[var16] = new MyVector();
      }

      if (RMS.loadRMSString("nextmap") != null) {
         try {
            tdnm = Long.parseLong(RMS.loadRMSString("nextmap"));
         } catch (Exception var12) {
         }
      }

      if (RMS.loadRMSString("speedGame") != null) {
         try {
            speedGame = Integer.parseInt(RMS.loadRMSString("speedGame"));
         } catch (Exception var11) {
         }
      }

      if (RMS.loadRMSString("tele_quai") != null) {
         try {
            tele_quai = Long.parseLong(RMS.loadRMSString("tele_quai"));
         } catch (Exception var10) {
         }
      }

      if (speedGame < 1) {
         speedGame = 1;
      }

      if (tele_quai < 0L) {
         tele_quai = 0L;
      }

      if (tdnm < 0L) {
         tdnm = 0L;
      }

      if (RMS.loadRMSString("hc_hlct") != null) {
         try {
            hc_hlct = Integer.parseInt(RMS.loadRMSString("hc_hlct"));
         } catch (Exception var9) {
         }
      }

      if (RMS.loadRMSString("delay_tele") != null) {
         try {
            delay_tele = Long.parseLong(RMS.loadRMSString("delay_tele"));
         } catch (Exception var8) {
         }
      }

      if (RMS.loadRMSString("time_tele_1") != null) {
         try {
            time_tele_1 = Long.parseLong(RMS.loadRMSString("time_tele_1"));
         } catch (Exception var7) {
         }
      }

      if (RMS.loadRMSString("time_lat_hinh") != null) {
         try {
            speedLh = Long.parseLong(RMS.loadRMSString("time_lat_hinh"));
         } catch (Exception var6) {
         }
      }

      if (RMS.loadRMSString("currentBG") != null) {
         try {
            currentBG = Integer.parseInt(RMS.loadRMSString("currentBG"));
         } catch (Exception var5) {
         }
      }

      if (RMS.loadRMSString("SettingCave") != null) {
         String[] var17 = split_string(RMS.loadRMSString("SettingCave"), ";");

         try {
            MenuHangDong.gio_hd = Integer.parseInt(var17[0]);
            MenuHangDong.phut_hd = Integer.parseInt(var17[1]);
            MenuHangDong.gio_hd_lbhd = Integer.parseInt(var17[2]);
            MenuHangDong.phut_hd_lbhd = Integer.parseInt(var17[3]);
         } catch (Exception var4) {
         }
      }

      loadvt();
      menu_pkam.load_pkam();
      Setting.load();
      KichYen.loadKichYen();
      ScreenSettingSkill.loadSettings();
      loadAutoPt();
      loadAutoBuffCfg();
      ItemFilterEngine.loadConfig();
      loadAutoOnOff();
   }
}
