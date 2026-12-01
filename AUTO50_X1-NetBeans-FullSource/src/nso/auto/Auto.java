package nso.auto;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import nso.app.GameCanvas;
import nso.effect.Effect;
import nso.effect.EffectPaint;
import nso.effect.Lightning;
import nso.effect.SkillPaint;
import nso.model.Char;
import nso.model.EPosition;
import nso.model.ItemTemplate;
import nso.model.ItemTemplates;
import nso.model.Party;
import nso.model.Skill;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.Log;
import nso.util.MpCastLedger;
import nso.util.MyVector;
import nso.util.Res;
import nso.world.ItemMap;
import nso.world.Mob;
import nso.world.Npc;
import nso.world.TileMap;

public abstract class Auto {
   public boolean danh_nhom;
   public boolean isPhoban;
   public int map_auto;
   public int khu_auto;
   public static Skill my_skill;
   public int x_auto;
   public int y_auto;
   private int x_temp;
   private int y_temp;
   public Auto mode_temp;
   public static MyVector vect_mons = new MyVector();
   public static MyVector vect_player = new MyVector();
   public static MyVector vect_item_map = new MyVector();
   private static boolean chohoisinh = false;
   private static long time_chohoisinh = 0L;
   private static final long CHO_QUAT_MS = 2000L;
   private static final long HS_FALLBACK_THROTTLE_MS = 3000L;
   private static boolean hsQuatHetHan = false;
   private static long hsFallbackSentAt = 0L;
   public static MyVector listMob = new MyVector();
   public static MyVector listPk = new MyVector();
   protected long s = 0L;
   private static boolean tusat = false;
   private static long tusatAt = 0L;
   private static int tusatMana = 0;
   private static int tusatGen = 0;
   public long time_start_auto;
   private long time_tele;
   public static volatile long tZoneEntered = 0L;
   public static volatile boolean lastEntryRemap = false;
   private static long tLastZoneSend = 0L;
   private static final long CD_REMAP = 5000L;
   private static final long CD_INPLACE_NOITEM = 10000L;
   private static final long CD_INPLACE_ITEM = 5000L;
   private static long logLastAtk = 0L;
   private byte ac;
   private ByteArrayInputStream ad;
   private DataInputStream ae;
   private boolean bat_pk;
   private long time_hlct;
   private static long zoneServerWaitUntil = 0L;
   private static long zoneServerWaitAt = 0L;
   static final long SERVER_CD_MARGIN_MS = 300L;
   static final int ZONE_MAX_RETRY = 2;
   static final long PARTY_PAUSE_MS = 60000L;
   static final long KICK_HOLD_MS = 20000L;
   private static int ckMap = -999;
   private static int ck1RetryTarget = -1;
   private static int ck1RetryCount = 0;
   private static boolean ck1FallbackCk2 = false;
   private static final MyVector ck1FailedZones = new MyVector();
   private static int ck1FallbackZone = -1;
   private static int ck1ResumeZone = -1;
   private static boolean ck1GaveUp = false;
   private static long partyFullSeen = 0L;
   private static final MyVector partyFullZones = new MyVector();
   public static volatile boolean choKetQuaKhu = false;
   private boolean nepkHit;

   public static synchronized void ghiNhanThieuMp(int var0) {
      if (tusat) {
         if (tusatMana <= 0 && var0 > 0) {
            tusatMana = var0;
         }
      } else {
         tusat = true;
         tusatAt = System.currentTimeMillis();
         tusatMana = var0;
         tusatGen++;
      }
   }

   public static synchronized void xoaThieuMp() {
      tusat = false;
      tusatAt = 0L;
      tusatMana = 0;
      tusatGen++;
   }

   public static synchronized int layGenThieuMp() {
      return tusat ? tusatGen : -1;
   }

   public static synchronized long layMocThieuMp(int var0) {
      return tusat && tusatGen == var0 ? tusatAt : 0L;
   }

   public static synchronized int layManaThieuMp(int var0) {
      return tusat && tusatGen == var0 ? tusatMana : 0;
   }

   public static synchronized boolean xoaThieuMpNeuDungGen(int var0) {
      if (tusat && tusatGen == var0) {
         xoaThieuMp();
         return true;
      } else {
         return false;
      }
   }

   public final void setCommandId(byte var1) {
      this.ac = var1;
   }

   public final void setCommandData(byte[] var1) {
      this.ad = new ByteArrayInputStream(var1);
      this.ae = new DataInputStream(this.ad);
   }

   protected final void runCommand() {
      try {
         switch (this.ac) {
            case 4:
            case 60:
            case 61:
               if (Char.getMyChar().idChar == this.ae.readInt()) {
                  int var1 = MpCastLedger.tieuCast();
                  if (var1 > 0) {
                     Char var2 = Char.getMyChar();
                     var2.cMP -= var1;
                     if (var2.cMP < 0) {
                        var2.cMP = 0;
                     }
                  }
               }
         }
      } catch (Exception var3) {
      }
   }

   public void reset() {
      TraceTask1011.autoStart(this);
      Code.autoModeGeneration++;
      this.map_auto = -1;
      this.khu_auto = -1;
      this.mode_temp = null;
      my_skill = Char.getMyChar().myskill;
      if (!(this instanceof AutoBuff)) {
         ScreenSettingSkill.applyConfiguredSkills();
      }

      Code.index_dcvt = -1;
      Code.index_dck = 0;
      this.time_start_auto = System.currentTimeMillis();
      xoaThieuMp();
      xoaStateChoQuat();
      this.danh_nhom = false;
      this.resetAfterLogin();
   }

   protected void resetAfterLogin() {
   }

   public final int mobTypeMask(boolean var1, boolean var2, boolean var3) {
      if (this.mucPhoban()) {
         return -1;
      } else {
         byte var4 = 0;
         if (var1) {
            var4 = 1;
         }

         if (var2) {
            var4 |= 2;
         }

         if (var3) {
            var4 |= 4;
         }

         return var4;
      }
   }

   public static void add_Mob(Mob var0) {
      if (var0.isBoss || var0.status != 0 && var0.levelBoss != 3 && var0.maxHp != var0.getTemplate().f) {
         if (!var0.isBoss && var0.levelBoss == 0) {
            if (var0.maxHp == 10 * var0.getTemplate().f) {
               var0.levelBoss = 1;
            } else {
               if (var0.maxHp != 100 * var0.getTemplate().f && var0.s != 89) {
                  return;
               }

               var0.levelBoss = 2;
            }
         }

         if (!listMob.contains(var0)) {
            listMob.addElement(var0);
         }
      }
   }

   public static void remove_Mob(Mob var0) {
      listMob.removeElement(var0);
   }

   public static void removeall_Mob() {
      listMob.removeAllElements();
   }

   public static void add_Pk(Char var0) {
      if (var0 != Char.getMyChar()) {
         if (listPk.contains(var0)) {
            if (var0.cTypePk != 3 && var0.dc != Char.getMyChar().idChar) {
               listPk.removeElement(var0);
            }
         } else if (var0.cTypePk == 3 || var0.dc == Char.getMyChar().idChar) {
            listPk.addElement(var0);
         }
      }
   }

   public static void removeall_Pk() {
      listPk.removeAllElements();
   }

   protected static boolean isDead() {
      return check_dead(Char.getMyChar());
   }

   public static boolean check_dead(Char var0) {
      return var0.cHP <= 0 || var0.statusMe == 14 || var0.statusMe == 5;
   }

   public int mucMap() {
      return Code.followActive() ? Code.followMap : this.map_auto;
   }

   public int mucKhu() {
      return Code.followActive() ? Code.followKhu : this.khu_auto;
   }

   public boolean mucPhoban() {
      return TileMap.isPhuBan(this.mucMap());
   }

   public int mucX() {
      return Code.followActive() ? -1 : this.x_auto;
   }

   public int mucY() {
      return Code.followActive() ? -1 : this.y_auto;
   }

   public boolean dangTheoTruong() {
      return Code.followActive();
   }

   public long lastMobAttackAt() {
      return this.s;
   }

   protected Mob mobTruong() {
      if (!this.dangTheoTruong()) {
         return null;
      } else if (GameScr.vParty.size() == 0) {
         return null;
      } else {
         Char var1 = ((Party)GameScr.vParty.firstElement()).f;
         if (var1 != null && var1.cHP > 0) {
            Mob var2 = var1.mobFocus;
            if (var2 != null && var2.hp > 0 && var2.status != 0 && var2.status != 1) {
               for (int var3 = 0; var3 < GameScr.vMob.size(); var3++) {
                  if (GameScr.vMob.elementAt(var3) == var2) {
                     return var2;
                  }
               }

               return null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   protected final Mob getSanTaTlPriorityMob(int var1, int var2) {
      if (Char.santatl && !this.mucPhoban()) {
         boolean var3 = (var2 & 2) != 0;
         boolean var4 = (var2 & 4) != 0;

         for (int var5 = 0; var5 < listMob.size(); var5++) {
            Mob var6 = (Mob)listMob.elementAt(var5);
            if (var6.hp > 0
               && var6.status != 0
               && var6.status != 1
               && !this.check_thulinh(var2, var6.x1, var6.y1)
               && !this.check_nepk(var6.x1, var6.y1)
               && check_quai1(var6, var1)
               && (var3 && var6.levelBoss == 1 || var4 && var6.levelBoss == 2)
               && !KichYen.checkMob(var6)) {
               return var6;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   protected final Mob getMobNearCheckpoint(int var1, int var2, int var3, int var4, int var5, int var6) {
      Mob var7 = null;
      int var8 = -1;

      for (int var9 = 0; var9 < GameScr.vMob.size(); var9++) {
         Mob var10 = (Mob)GameScr.vMob.elementAt(var9);
         if (var10 != null
            && var10.hp > 0
            && var10.status != 0
            && var10.status != 1
            && check_quai1(var10, var3)
            && check_quai2(var10.levelBoss, var4)
            && !KichYen.checkMob(var10)
            && !this.check_thulinh(var4, var10.x1, var10.y1)
            && !this.check_nepk(var10.x1, var10.y1)) {
            int var11 = Math.abs(var10.x1 - var1);
            int var12 = Math.abs(var10.y1 - var2);
            if (var11 <= var5 && var12 <= var6) {
               int var13 = var11 > var12 ? var11 : var12;
               if (var8 < 0 || var13 < var8) {
                  var7 = var10;
                  var8 = var13;
               }
            }
         }
      }

      return var7;
   }

   public void remap(int var1, int var2, int var3, int var4) {
      if (Log.MAP) {
         Log.map("REMAP muon map=" + var1 + " khu=" + var2 + " (" + var3 + "," + var4 + ") | dang " + Log.where());
      }

      if ((var1 < 139 || var1 > 148) && TileMap.mapID >= 139 && TileMap.mapID <= 148) {
         tusat_vdmq();
      } else if (TileMap.mapID != var1) {
         if (!TileMap.goMap(var1)) {
            if (TileMap.isLangCo(var1)) {
               AutoUtil.sleep(100L);
            }

            return;
         }

         AutoUtil.sleep(100L);
      } else if (TileMap.zoneID != var2) {
         if (var2 == -1) {
            if (Code.dck) {
               int[] var5 = Code.arr_dck;
               Code.index_dck = 0;
               this.chuyenkhu1(var5[0]);
            } else {
               this.chuyenkhu2(var2);
            }
         } else if (var2 >= 0) {
            this.chuyenkhu1(var2);
         }
      } else if (var3 > 0 && var4 > 0) {
         if (this instanceof AutoTuDanh) {
            Char.move(var3, var4);
            return;
         }

         this.get_mob_focus(get_dxdy_mob(var3, var4));
      }
   }

   protected static void tusat_vdmq() {
      Char var0 = Char.getMyChar();
      if (!Code.check_item(37) && !Code.check_item(35)) {
         Npc var1;
         if ((var1 = GameScr.npc_i(13)) != null && Math.abs(var1.cx1 - var0.cx1) <= 400 && Math.abs(var1.cy1 - var0.cy1) <= 400) {
            Char.move(var1.cx1 > 400 ? var1.cx1 - 400 : var1.cx1 + 400, var1.cy1);
         }

         Service.gI().openUIZone();
      } else {
         Char.move(var0.cx1, TileMap.pxh);
      }

      long var3 = System.currentTimeMillis();

      while (var0.cHP > 0 && System.currentTimeMillis() - var3 < 5000L) {
         AutoUtil.sleep(100L);
      }
   }

   public static boolean coStateChoQuat() {
      return chohoisinh || hsQuatHetHan || hsFallbackSentAt != 0L;
   }

   public static void xoaStateChoQuat() {
      chohoisinh = false;
      time_chohoisinh = 0L;
      hsQuatHetHan = false;
      hsFallbackSentAt = 0L;
   }

   private static void hoisinhKhongChan() {
      long var0 = System.currentTimeMillis();
      if (hsFallbackSentAt == 0L || var0 - hsFallbackSentAt >= 3000L) {
         hsFallbackSentAt = var0;
         listMob.removeAllElements();
         xoaThieuMp();
         Service.gI().returnTownFromDead();
      }
   }

   protected static void hoisinh(boolean var0) {
      Char var1 = Char.getMyChar();
      if (Code.hsl && var1.luong > 0) {
         listMob.removeAllElements();
         xoaThieuMp();
         AutoUtil.isReviving = true;
         Service.gI().wakeUpFromDead();
         AutoUtil.isReviving = false;
      } else {
         if (var0) {
            if (chohoisinh) {
               if (System.currentTimeMillis() - time_chohoisinh < 2000L) {
                  return;
               }

               chohoisinh = false;
               hsQuatHetHan = true;
            } else if (!hsQuatHetHan && Char.danhtheonhom && GameScr.vParty.size() > 0) {
               for (int var2 = 0; var2 < GameScr.vParty.size(); var2++) {
                  Party var3;
                  if ((var3 = (Party)GameScr.vParty.elementAt(var2)).a != var1.idChar && var3.f != null && var3.f.cHP > 0 && var3.f.nClass.a == 6) {
                     Code.popup_chat("Chờ hồi sinh");
                     time_chohoisinh = System.currentTimeMillis();
                     chohoisinh = true;
                     return;
                  }
               }
            }

            if (hsQuatHetHan) {
               hoisinhKhongChan();
               return;
            }
         }

         listMob.removeAllElements();
         xoaThieuMp();
         AutoUtil.isReviving = true;
         Service.gI().returnTownFromDead();
         TileMap.waitMapLoad();
         AutoUtil.isReviving = false;
      }
   }

   private static void consumeServerZoneDelay() {
      int var0 = GameCanvas.delaychuyenkhu;
      if (var0 > 0) {
         GameCanvas.delaychuyenkhu = 0;
         long var1 = Code.zoneCdAt > 0L ? Code.zoneCdAt : System.currentTimeMillis();
         zoneServerWaitAt = var1;
         zoneServerWaitUntil = var1 + var0 * 1000L + 300L;
      }
   }

   private static long zoneRemainMs(boolean var0) {
      consumeServerZoneDelay();
      long var1 = System.currentTimeMillis();
      if (tLastZoneSend > 0L && Code.zoneCdAt >= tLastZoneSend && zoneServerWaitAt == Code.zoneCdAt) {
         return zoneServerWaitUntil - var1;
      } else {
         long var3 = lastEntryRemap ? 5000L : (var0 ? 5000L : 10000L);
         long var5 = Math.max(Math.max(tZoneEntered, tLastZoneSend), Code.zoneRejectAt);
         return var5 + var3 - var1;
      }
   }

   static long zoneGateRemainMs(boolean var0) {
      long var1 = zoneRemainMs(var0);
      return var1 < 0L ? 0L : var1;
   }

   static boolean guiDoiKhuVaCho(int var0, int var1) {
      choKetQuaKhu = true;

      try {
         Service.gI().requestChangeZone(var0, var1);
         tLastZoneSend = System.currentTimeMillis();
         TileMap.waitMapLoad(3000L);
      } finally {
         choKetQuaKhu = false;
      }

      return TileMap.zoneID == var0;
   }

   static boolean zoneHasItem() {
      return Code.index_item(37) != -1 || Code.index_item(35) != -1;
   }

   static long zoneCdRemainMs() {
      return zoneGateRemainMs(zoneHasItem());
   }

   static boolean zoneCdReady() {
      return zoneCdRemainMs() <= 0L;
   }

   public static int zoneCdRemainSec() {
      return (int)((zoneCdRemainMs() + 999L) / 1000L);
   }

   public static String zoneCdText() {
      int var0 = zoneCdRemainSec();
      return var0 > 0 ? "ZONE LOADING: " + var0 + "s" : "ZONE READY";
   }

   static boolean autoStopped() {
      return !Code.isStart || Code.mode == null;
   }

   static void resetZoneRetry() {
      ck1RetryTarget = -1;
      ck1RetryCount = 0;
      ck1FallbackCk2 = false;
      ck1FailedZones.removeAllElements();
      ck1FallbackZone = -1;
      ck1GaveUp = false;
      resumeParty();
   }

   static void resetZoneSession() {
      resetZoneRetry();
      partyFullZones.removeAllElements();
      partyFullSeen = Code.zonePartyFullAt;
      Code.partyPauseUntil = 0L;
   }

   static void resumeParty() {
      if (Code.partyPauseUntil > 0L) {
         Code.partyPauseUntil = 0L;
         Code.partyResumedAt = System.currentTimeMillis();
         Code.moiNhomNgay();
      }
   }

   private boolean coTheVaoMotMinh() {
      Char var1 = Char.getMyChar();
      return this instanceof AutoTansat
         && Code.autoPtOn
         && Code.autoPtRole == 0
         && var1 != null
         && var1.cName != null
         && var1.cName.equals(Code.ig_lead)
         && GameScr.vParty.size() > 1
         && isLeader();
   }

   private boolean theoTruongDoiKhu() {
      return this.dangTheoTruong() || Code.dangGiuSauKhiBiDuoi();
   }

   private static Integer khoaKhu(int var0) {
      return new Integer(TileMap.mapID * 1000 + var0);
   }

   private void ghiNhanNhomToiDa(int var1) {
      long var2 = Code.zonePartyFullAt;
      if (var2 != partyFullSeen) {
         partyFullSeen = var2;
         if (tLastZoneSend != 0L && var2 >= tLastZoneSend && this.coTheVaoMotMinh()) {
            Integer var4 = khoaKhu(var1);
            if (!partyFullZones.contains(var4)) {
               partyFullZones.addElement(var4);
            }

            if (Log.MAP) {
               Log.map("KHU " + var1 + " du so nhom -> lan gui ke duoi thanh vien, vao 1 minh roi moi lai");
            }
         }
      }
   }

   private void vaoMotMinhNeuDaBietDay(int var1) {
      if (this.coTheVaoMotMinh() && System.currentTimeMillis() >= Code.partyPauseUntil && partyFullZones.contains(khoaKhu(var1))) {
         Code.partyPauseUntil = System.currentTimeMillis() + 60000L;
         int var2 = GameScr.vParty.size() - 1;

         for (int var3 = 0; var3 < var2; var3++) {
            Service.gI().moveMember(1);
         }

         if (Log.MAP) {
            Log.map("KHU " + var1 + " da biet du nhom -> duoi " + var2 + " thanh vien truoc khi doi khu");
         }
      }
   }

   private void oLaiKhu() {
      if (ck1FailedZones.size() > 0 && this instanceof AutoTansat) {
         ck1GaveUp = true;
      }

      resumeParty();
      this.khu_auto = TileMap.zoneID;
      ck1FallbackCk2 = false;
   }

   protected void chuyenkhu1(int var1) {
      if (!isDead()) {
         if (TileMap.zoneID == var1) {
            ck1RetryTarget = -1;
            ck1RetryCount = 0;
            ck1FallbackCk2 = false;
            resumeParty();
         } else {
            if (TileMap.mapID != ckMap) {
               ckMap = TileMap.mapID;
               resetZoneRetry();
            }

            if (ck1RetryTarget != var1) {
               ck1RetryTarget = var1;
               ck1RetryCount = 0;
               ck1FallbackCk2 = false;
            }

            if (ck1FallbackCk2 && !this.theoTruongDoiKhu()) {
               this.chuyenkhu2(TileMap.zoneID);
            } else {
               int var2;
               if ((var2 = Code.index_item(37)) == -1) {
                  var2 = Code.index_item(35);
               }

               boolean var3 = var2 != -1;
               int var4 = var1 == ck1FallbackZone ? 1 : 2;
               this.ghiNhanNhomToiDa(var1);
               long var5 = zoneGateRemainMs(var3);
               if (ck1RetryCount >= var4 && !this.theoTruongDoiKhu() && var5 <= 0L) {
                  if (ck1FailedZones.size() == 0) {
                     ck1ResumeZone = var1;
                  }

                  Integer var13 = new Integer(var1);
                  if (!ck1FailedZones.contains(var13)) {
                     ck1FailedZones.addElement(var13);
                  }

                  if (var1 == ck1FallbackZone) {
                     if (Log.MAP) {
                        Log.map("KHU it nguoi " + var1 + " cung khong vao duoc -> o lai khu " + TileMap.zoneID + " danh quai, het quai thu lai");
                     }

                     this.oLaiKhu();
                  } else {
                     ck1FallbackCk2 = true;
                     System.out.println("[chuyenkhu1] Khu " + var1 + " thử đủ " + var4 + " lần không vào được -> chọn khu ÍT NGƯỜI");
                     this.chuyenkhu2(TileMap.zoneID);
                  }
               } else if (var5 > 0L) {
                  if (Log.MAP) {
                     Log.map("KHU1 cho CD con " + var5 + "ms (khu " + TileMap.zoneID + " -> " + var1 + ", item=" + (var3 ? "co" : "khong") + ")");
                  }

                  AutoUtil.sleep(100L);
               } else {
                  Npc var7 = GameScr.npc_i(13);
                  if (var7 != null && var7.statusMe != 15) {
                     if (var2 == -1) {
                        if (Math.abs(var7.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var7.cy1 - Char.getMyChar().cy1) > 22) {
                           Char.move(var7.cx1, var7.cy1);
                           AutoUtil.sleep(100L);
                        }

                        if (Math.abs(var7.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var7.cy1 - Char.getMyChar().cy1) > 22) {
                           return;
                        }
                     }
                  } else {
                     if (TileMap.mapID != 99
                        && TileMap.mapID != 103
                        && TileMap.mapID != 134
                        && TileMap.mapID != 135
                        && TileMap.mapID != 136
                        && TileMap.mapID != 137) {
                        return;
                     }

                     if (var2 < 0) {
                        return;
                     }
                  }

                  if (!autoStopped() && !isDead()) {
                     this.vaoMotMinhNeuDaBietDay(var1);
                     System.out.println("[chuyenkhu1] SEND khu " + var1 + " (lần " + (ck1RetryCount + 1) + "/" + var4 + ")");
                     if (Log.MAP) {
                        Log.map(
                           "KHU1 GUI doi khu "
                              + TileMap.zoneID
                              + " -> "
                              + var1
                              + " (lan "
                              + (ck1RetryCount + 1)
                              + "/"
                              + var4
                              + ", item="
                              + (var3 ? "co" : "khong")
                              + ")"
                        );
                     }

                     if (this instanceof AutoTansat && this.danh_nhom) {
                        Code.armLeaderFollowZone(TileMap.mapID, var1);
                     }

                     long var8 = System.currentTimeMillis();
                     choKetQuaKhu = true;

                     try {
                        Service.gI().requestChangeZone(var1, var2);
                        tLastZoneSend = System.currentTimeMillis();
                        ck1RetryCount++;
                        TileMap.waitMapLoad(3000L);
                     } finally {
                        choKetQuaKhu = false;
                     }

                     if (Log.MAP) {
                        Log.map(
                           "KHU1 ket qua sau "
                              + (System.currentTimeMillis() - var8)
                              + "ms -> dang o khu "
                              + TileMap.zoneID
                              + (TileMap.zoneID == var1 ? " OK" : " CHUA VAO")
                        );
                     }

                     if (TileMap.zoneID == var1) {
                        this.khu_auto = var1;
                        ck1RetryTarget = -1;
                        ck1RetryCount = 0;
                        resumeParty();
                     } else if (Code.zoneCdAt >= var8 && ck1RetryCount > 0) {
                        ck1RetryCount--;
                     }
                  }
               }
            }
         }
      }
   }

   protected final void chuyenkhu2(int var1) {
      if (!this.theoTruongDoiKhu()) {
         if (!this.danh_nhom || Code.ig_lead == null || Char.getMyChar().cName.equals(Code.ig_lead)) {
            if (isDead()) {
               return;
            }

            int var2;
            if ((var2 = Code.index_item(37)) == -1) {
               var2 = Code.index_item(35);
            }

            boolean var3 = var2 != -1;
            if (zoneGateRemainMs(var3) > 0L) {
               this.khu_auto = TileMap.zoneID;
               AutoUtil.sleep(100L);
               return;
            }

            GameScr var4 = GameScr.gI();
            Npc var5 = GameScr.npc_i(13);
            if (var5 != null && var5.statusMe != 15) {
               if (var2 == -1) {
                  if (Math.abs(var5.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var5.cy1 - Char.getMyChar().cy1) > 22) {
                     Char.move(var5.cx1, var5.cy1);
                     AutoUtil.sleep(100L);
                  }

                  if (Math.abs(var5.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var5.cy1 - Char.getMyChar().cy1) > 22) {
                     return;
                  }
               }
            } else if (TileMap.mapID != 99
               && TileMap.mapID != 103
               && TileMap.mapID != 134
               && TileMap.mapID != 135
               && TileMap.mapID != 136
               && TileMap.mapID != 137) {
               this.oLaiKhu();
               return;
            }

            if (autoStopped() || isDead()) {
               return;
            }

            if (var2 != -1) {
               GameScr.gI().doOpenUIZone();
            } else {
               var2 = -1;
               Service.gI().openUIZone();
            }

            for (int var6 = 0; var6 < 50; var6++) {
               AutoUtil.sleep(100L);
               if (GameScr.gI().iu != null) {
                  break;
               }
            }

            if (GameScr.gI().iu == null) {
               this.oLaiKhu();
               return;
            }

            int var13 = -1;
            if (var1 < 0) {
               var1 = var4.iu.length - 1;
            } else if (var1 >= var4.iu.length) {
               var1 = 0;
            }

            if (this instanceof AutoTaThu) {
               var13 = (var1 / 5 + 1) * 5 % var4.iu.length;
            } else {
               int var7 = -1;

               for (int var8 = (var1 + 1) % var4.iu.length; var8 != var1; var8 = (var8 + 1) % var4.iu.length) {
                  if (!ck1FailedZones.contains(new Integer(var8)) && (var7 == -1 || var4.iu[var8] < var7)) {
                     var13 = var8;
                     var7 = var4.iu[var8];
                  }
               }
            }

            if (var13 < 0 || var13 == TileMap.zoneID) {
               this.oLaiKhu();
               return;
            }

            boolean var14 = ck1FallbackCk2;
            if (var14) {
               ck1FallbackZone = var13;
            }

            this.vaoMotMinhNeuDaBietDay(var13);
            System.out.println("[chuyenkhu2] SEND khu " + var13);
            if (Log.MAP) {
               Log.map("KHU2 GUI khu it nguoi " + TileMap.zoneID + " -> " + var13);
            }

            if (this instanceof AutoTansat && this.danh_nhom) {
               Code.armLeaderFollowZone(TileMap.mapID, var13);
            }

            long var15 = System.currentTimeMillis();
            choKetQuaKhu = true;

            try {
               Service.gI().requestChangeZone(var13, var2);
               tLastZoneSend = System.currentTimeMillis();
               TileMap.waitMapLoad(3000L);
            } finally {
               choKetQuaKhu = false;
            }

            if (Log.MAP) {
               Log.map(
                  "KHU2 ket qua sau "
                     + (System.currentTimeMillis() - var15)
                     + "ms -> dang o khu "
                     + TileMap.zoneID
                     + (TileMap.zoneID == var13 ? " OK" : " CHUA VAO")
               );
            }

            ck1FallbackCk2 = false;
            if (TileMap.zoneID == var13) {
               this.khu_auto = var13;
               ck1RetryTarget = -1;
               ck1RetryCount = 0;
               resumeParty();
               if (this.isMyPartyLeader()) {
                  Service.gI().chatParty("khu " + var13);
               }
            } else if (this instanceof AutoTansat) {
               this.khu_auto = var13;
               ck1RetryTarget = var13;
               ck1RetryCount = Code.zoneCdAt >= var15 ? 0 : 1;
            } else {
               this.khu_auto = TileMap.zoneID;
            }
         }
      }
   }

   private boolean thuLaiKhuGocNeuBoCuoc() {
      if (ck1GaveUp && this instanceof AutoTansat) {
         int var1 = ck1ResumeZone;
         resetZoneRetry();
         if (var1 >= 0) {
            this.khu_auto = var1;
         }

         if (Log.MAP) {
            Log.map("KHU het quai -> thu vao lai khu " + var1);
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean isMyPartyLeader() {
      return this.danh_nhom && GameScr.vParty.size() > 0 && ((Party)GameScr.vParty.firstElement()).a == Char.getMyChar().idChar;
   }

   public static boolean isLeader() {
      return GameScr.vParty.size() > 0 && ((Party)GameScr.vParty.firstElement()).a == Char.getMyChar().idChar;
   }

   protected final void get_mob_focus(Mob var1) {
      if (var1 != null) {
         int var2 = var1.i;
         int var3 = var1.j;
         Char var4 = Char.getMyChar();
         if (TileMap.mapID == 35) {
            if (var1.i == 1428 && var1.j == 528) {
               var2 = 1452;
               var3 = 552;
            } else if (var1.i == 1284 && var1.j == 528) {
               var2 = 1308;
               var3 = 552;
            } else if (var1.i == 1836 && var1.j == 648) {
               var2 = 1812;
               var3 = 672;
            }
         } else if (TileMap.mapID == 37) {
            if ((var1.i == 876 || var1.i == 900) && var1.j == 408) {
               var2 = 900;
               var3 = 432;
            } else if ((var1.i == 828 || var1.i == 852) && var1.j == 360) {
               var2 = 852;
               var3 = 384;
            } else if ((var1.i == 924 || var1.i == 876) && var1.j == 624) {
               var2 = 924;
               var3 = 648;
            } else if (var1.i == 732 && var1.j == 600 || var1.i == 756 && var1.j == 576) {
               var2 = 756;
               var3 = 600;
            }
         }

         int var5 = var4.cx1;
         int var6 = var4.cy1;
         int var7 = Res.distance(var5, var6, var1.x1, var1.y1);
         long var8 = System.currentTimeMillis();
         if (Char.moveToNearStand(var2, var3)) {
            long var10 = System.currentTimeMillis();
            this.x_temp = this.x_auto;
            this.y_temp = this.y_auto;
            this.x_auto = var4.cx1;
            this.y_auto = var4.cy1;
            var4.mobFocus = var1;
            AutoUtil.sleep(Code.tele_quai);
            if (Log.MOB) {
               Log.mob(
                  "APSAT quai#"
                     + var1.m
                     + " tpl="
                     + var1.s
                     + " ("
                     + var5
                     + ","
                     + var6
                     + ")->("
                     + var4.cx1
                     + ","
                     + var4.cy1
                     + ") cach "
                     + var7
                     + "px | move "
                     + (var10 - var8)
                     + "ms + tele_quai "
                     + Code.tele_quai
                     + "ms"
               );
            }

            return;
         }

         if (Log.MOB) {
            Log.mob("APSAT HONG quai#" + var1.m + " tpl=" + var1.s + " tai (" + var1.x1 + "," + var1.y1 + ") cach " + var7 + "px -> bo muc tieu");
         }

         var4.mobFocus = null;
      }
   }

   private boolean check_thulinh(int var1, int var2, int var3) {
      if (var1 >= 4) {
         return false;
      } else {
         for (int var4 = 0; var4 < listMob.size(); var4++) {
            Mob var5;
            if ((var5 = (Mob)listMob.elementAt(var4)).levelBoss != 0 && var5.hp > 0 && var5.status != 0) {
               boolean var6;
               if (var5.levelBoss == 3) {
                  var6 = false;
               } else if ((!var5.isBoss || (var1 & 6) == 6) && (var5.levelBoss != 1 || (var1 & 2) != 0) && (var5.levelBoss != 2 || (var1 & 4) != 0)) {
                  var6 = false;
               } else {
                  var6 = true;
               }

               if (var6 && Res.abs(var2 - var5.i) <= 200 && Res.abs(var3 - var5.j) <= 100) {
                  return true;
               }
            } else {
               listMob.removeElement(var5);
               var4--;
            }
         }

         return false;
      }
   }

   private boolean check_nepk(int var1, int var2) {
      if (Char.nepk) {
         for (int var3 = 0; var3 < listPk.size(); var3++) {
            Char var4;
            if (!check_dead(var4 = (Char)listPk.elementAt(var3)) && Res.abs(var1 - var4.cx1) <= 300 && Res.abs(var2 - var4.cy1) <= 300) {
               this.nepkHit = true;
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public final boolean targetSafe(int var1, Mob var2) {
      return !this.check_thulinh(var1, var2.x1, var2.y1) && !this.check_nepk(var2.x1, var2.y1);
   }

   protected final void dcvt(int var1, boolean var2) {
      this.nepkHit = false;
      if (Code.index_dcvt < 0 || Code.index_dcvt >= Code.x_dcvt[TileMap.mapID].size()) {
         Code.index_dcvt = 0;
      }

      while (true) {
         int var3 = (Integer)Code.x_dcvt[TileMap.mapID].elementAt(Code.index_dcvt);
         int var4 = (Integer)Code.y_dcvt[TileMap.mapID].elementAt(Code.index_dcvt);
         Mob var5 = get_dxdy_mob(var3, var4);
         if (!this.check_thulinh(var1, var3, var4) && !this.check_nepk(var3, var4) && var5 != null && !this.check_thulinh(var1, var5.x1, var5.y1)) {
            this.x_temp = Char.getMyChar().cx1;
            this.y_temp = Char.getMyChar().cy1;
            Char.move(var3, var4);
            Char.getMyChar().mobFocus = var5;
            Service.gI().sendAttackMobFast(var5.m);
            AutoUtil.sleep(50L);
            return;
         }

         AutoUtil.sleep(50L);
         if (++Code.index_dcvt == Code.x_dcvt[TileMap.mapID].size()) {
            Code.index_dcvt = 0;
            if (Char.chuyenmap && var2 && !this.nepkHit) {
               this.chuyenkhu3();
            }

            if (this.nepkHit) {
               return;
            }
         }
      }
   }

   private void chuyenkhu3() {
      if (!this.thuLaiKhuGocNeuBoCuoc()) {
         if (Log.MAP) {
            Log.map("KHU3 het quai -> xoay khu | " + Log.where() + " CD con " + zoneCdRemainMs() + "ms");
         }

         if (Code.dck) {
            int var1 = Code.arr_dck[Code.index_dck];
            if (TileMap.zoneID != var1) {
               this.chuyenkhu1(var1);
               if (TileMap.zoneID == var1 && this.isMyPartyLeader()) {
                  Service.gI().chatParty("khu " + var1);
               }

               return;
            }

            Code.index_dck++;
            if (Code.index_dck >= Code.arr_dck.length) {
               Code.index_dck = 0;
            }
         } else {
            this.chuyenkhu2(TileMap.zoneID);
         }
      }
   }

   protected static Mob get_dxdy_mob(int var0, int var1) {
      Mob var2 = null;
      Char var3 = Char.getMyChar();
      int var4 = var0 - var3.getdxSkill() - 10;
      int var5 = var0 + var3.getdxSkill() + 10;
      int var6 = var1 - var3.getdySkill() - (var3.nClass.a != 0 && var3.nClass.a != 1 && var3.nClass.a != 3 && var3.nClass.a != 5 ? 0 : 40);
      int var7;
      if ((var7 = var1 + var3.getdySkill()) > var1 + 30) {
         var7 = var1 + 30;
      }

      int var8 = -1;

      for (int var9 = 0; var9 < GameScr.vMob.size(); var9++) {
         Mob var10 = (Mob)GameScr.vMob.elementAt(var9);
         int var11 = Math.abs(var0 - var10.x1);
         int var12 = Math.abs(var1 - var10.y1);
         var11 = var11 > var12 ? var11 : var12;
         if (var4 <= var10.x1
            && var10.x1 <= var5
            && var6 <= var10.y1
            && var10.y1 <= var7
            && var10.status != 0
            && var10.status != 1
            && (var8 == -1 || var11 < var8)) {
            var2 = var10;
            var8 = var11;
         }
      }

      return var2;
   }

   private static boolean check_quai1(Mob var0, int var1) {
      return (var0.s != 202 || var0.status != 8) && var0.s != 225 ? var1 < 0 || var0.s == var1 : false;
   }

   private static boolean check_quai2(int var0, int var1) {
      return var1 < 0 || var0 == 0 && (var1 & 1) > 0 || var0 == 1 && (var1 & 2) > 0 || var0 == 2 && (var1 & 4) > 0 || var0 == 3 && (var1 & 8) > 0;
   }

   protected Mob get_mob(Char var1, int var2, int var3, Char var4, boolean var5) {
      if (Code.dcvt && Code.x_dcvt[TileMap.mapID].size() > 0) {
         this.dcvt(var3, var5);
         return get_dxdy_mob(var1.cx1, var1.cy1);
      } else {
         Char var6 = var4;
         int var7 = var3;
         int var8 = var2;
         var3 = var1.cy1;
         var2 = var1.cx1;
         Auto var9 = this;
         int var10 = -1;
         int var11 = -1;
         int var12 = -1;
         Mob var13 = null;
         MyVector var14 = GameScr.vMob;
         int var15 = 0;

         Mob var16;
         while (true) {
            if (var15 >= var14.size()) {
               var16 = var13;
               break;
            }

            Mob var17;
            if ((var17 = (Mob)var14.elementAt(var15)) != null
               && var17.hp > 0
               && var17.status != 0
               && var17.status != 1
               && check_quai1(var17, var8)
               && check_quai2(var17.levelBoss, var7)
               && !KichYen.checkMob(var17)
               && (var6 == null || var6.idChar == Char.getMyChar().idChar || Res.distance(var17.i, var17.j, var6.cx1, var6.cy1) <= 1000)
               && !var9.check_thulinh(var7, var17.x1, var17.y1)
               && !var9.check_nepk(var17.x1, var17.y1)) {
               if (var9.mucPhoban()) {
                  if (var9.mucMap() != 157 && var9.mucMap() != 158 && var9.mucMap() != 159) {
                     if (var10 == -1 || var17.levelBoss < var12 || var17.j < var10 || var17.j == var10 && var17.i < var11) {
                        var12 = var17.levelBoss;
                        var10 = var17.j;
                        var11 = var17.i;
                        var13 = var17;
                     }
                  } else if (var17.isBoss) {
                     var16 = var17;
                     break;
                  }
               } else if (Code.kcts == -1 || Res.distance(Code.x_kts, Code.y_kts, var17.i, var17.j) <= Code.kcts) {
                  MyVector var20 = var14;
                  Mob var21 = var17;
                  int var22 = 0;
                  Char var23 = Char.getMyChar();
                  int var24 = var23.getdxSkill();
                  int var25 = var23.getdySkill();

                  for (int var26 = 0; var26 < var20.size(); var26++) {
                     Mob var27;
                     if ((var27 = (Mob)var20.elementAt(var26)) != null
                        && var27.hp > 0
                        && var27.status != 0
                        && var27.status != 1
                        && !KichYen.checkMob(var27)
                        && Res.abs(var27.x1 - var21.x1) <= var24
                        && Res.abs(var27.y1 - var21.y1) <= var25) {
                        var22++;
                     }
                  }

                  if (var22 > 15) {
                     var22 = 15;
                  }

                  var22 = var21.levelBoss << 4 | var22 & 15;
                  int var33 = var6 != null && var6.idChar != Char.getMyChar().idChar
                     ? Res.distance(var6.cx1, var6.cy1, var17.i, var17.j)
                     : Res.distance(var2, var3, var17.i, var17.j);
                  if (var22 > var12 || var22 == var12 && var33 < var10) {
                     var12 = var22;
                     var10 = var33;
                     var13 = var17;
                  }
               }
            }

            var15++;
         }

         Mob var31 = var16;
         if (var16 != null) {
            var16 = TargetPicker.select(this, var16, var1, var8, var7, var6);
         }

         if (Log.MOB) {
            if (var16 != null) {
               Log.mob(
                  "CHON quai#"
                     + var16.m
                     + " tpl="
                     + var16.s
                     + " loai="
                     + var16.levelBoss
                     + " hp="
                     + var16.hp
                     + "/"
                     + var16.maxHp
                     + " tai ("
                     + var16.x1
                     + ","
                     + var16.y1
                     + ") cach "
                     + Res.distance(var2, var3, var16.i, var16.j)
                     + "px | diem goc="
                     + var12
                     + " (cum goc="
                     + (var12 & 15)
                     + ") | V8 doi muc tieu: "
                     + (var31 == var16 ? "khong" : "CO (goc quai#" + var31.m + ")")
                     + " | V8 diem="
                     + TargetPicker.lastScore
                     + " cum="
                     + TargetPicker.lastCluster
                     + " ly do="
                     + TargetPicker.lastReason
                     + " | song/tong="
                     + Log.mobAlive()
                     + "/"
                     + var14.size()
               );
            } else {
               Log.mob("CHON khong ra quai | song/tong=" + Log.mobAlive() + "/" + var14.size() + " | " + Log.where());
            }
         }

         if (var16 != null) {
            if (TileMap.isLangCo(TileMap.mapID)) {
               if (!var16.isBoss) {
                  this.get_mob_focus(var16);
                  return var16;
               } else {
                  Object var30 = null;
                  return null;
               }
            } else {
               this.get_mob_focus(var16);
               return var16;
            }
         } else {
            if (System.currentTimeMillis() - this.s >= 1000L && !this.check_itemmap()) {
               if (this.mucPhoban()) {
                  if (!this.dangTheoTruong()) {
                     int var18;
                     if ((var18 = TileMap.getNextPhuBanMap(TileMap.mapID)) >= 0) {
                        this.map_auto = var18;
                     }

                     this.x_auto = this.y_auto = -1;
                  }
               } else if (var5 && (Char.chuyenmap || ck1GaveUp && this instanceof AutoTansat) && !this.nepkHit && zoneCdReady()) {
                  this.chuyenkhu3();
               }
            }

            return null;
         }
      }
   }

   protected boolean check_itemmap() {
      Char var1 = Char.getMyChar();
      int var2 = Code.kc_nhat < 0 ? -1 : Code.kc_nhat;

      for (int var3 = 0; var3 < GameScr.vItemMap.size(); var3++) {
         ItemMap var4;
         if (!(var4 = (ItemMap)GameScr.vItemMap.elementAt(var3)).k
            && (
               var1.nClass.a == 1 && var4.template.id == 218
                  || var4.template.type == 19
                  || Code.check_nhatdo(var4.template) && (Code.solg_hanhtrang() > 2 || var4.template.isUpToUp && Code.check_item(var4.template.id))
            )
            && (var2 < 0 || Res.distance(var1.cx1, var1.cy1, var4.xEnd, var4.yEnd) < var2)
            && !this.check_nepk(var4.xEnd, var4.yEnd)) {
            return true;
         }
      }

      return false;
   }

   static Char CharCanPK() {
      for (int var0 = 0; var0 < GameScr.vCharInMap.size(); var0++) {
         Char var1 = (Char)GameScr.vCharInMap.elementAt(var0);
         if (var1 != null && !var1.isNhanbanz() && (var1.cTypePk == 3 || Char.getMyChar().idChar == var1.dc || var1.cTypePk == 1)) {
            return var1;
         }
      }

      return null;
   }

   protected final void attack(int var1, int var2) {
      this.attack(var1, var2, null);
   }

   protected final void attack(int var1, int var2, Mob var3) {
      this.nepkHit = false;
      Char var4 = Char.getMyChar();
      Char var5 = this.danh_nhom && GameScr.vParty.size() > 0 ? ((Party)GameScr.vParty.firstElement()).f : null;
      boolean var6 = !this.danh_nhom || Code.ig_lead == null || var4.cName.equals(Code.ig_lead) && AutoUtil.isPartyFull();
      Mob var7 = var4.mobFocus;
      if (Code.dcvt && Code.x_dcvt[TileMap.mapID].size() > 0 && Code.index_dcvt < 0) {
         this.dcvt(var2, var6);
      } else {
         boolean var8 = false;
         if (this.check_thulinh(var2, var4.cx1, var4.cy1) || this.check_nepk(var4.cx1, var4.cy1) || var7 != null && this.check_thulinh(var2, var7.x1, var7.y1)) {
            Code.popup_chat("Né");
            if (Char.chuyenmap && var6 && !this.nepkHit) {
               this.chuyenkhu3();
               var8 = true;
            } else {
               var8 = false;
            }

            if (var8) {
               return;
            }

            var8 = true;
            var7 = null;
         }

         if (var3 != null) {
            var7 = var3;
         } else if (var7 == null
            || var7.status == 0
            || var7.status == 1
            || var7.hp <= 0
            || KichYen.checkMob(var7)
            || !check_quai1(var7, var1)
            || !check_quai2(var7.levelBoss, var2)
            || System.currentTimeMillis() - this.s > 5000L) {
            if (Log.MOB) {
               Log.mob(
                  "DOITARGET vi "
                     + (
                        var7 == null
                           ? "chua co muc tieu"
                           : (
                              var7.status == 0
                                 ? "quai#" + var7.m + " status=0 (da chet)"
                                 : (
                                    var7.status == 1
                                       ? "quai#" + var7.m + " status=1 (dang chet)"
                                       : (
                                          var7.hp <= 0
                                             ? "quai#" + var7.m + " hp<=0"
                                             : (
                                                KichYen.checkMob(var7)
                                                   ? "quai#" + var7.m + " dinh kich yen"
                                                   : (
                                                      !check_quai1(var7, var1)
                                                         ? "quai#" + var7.m + " sai id"
                                                         : (
                                                            !check_quai2(var7.levelBoss, var2)
                                                               ? "quai#" + var7.m + " sai loai"
                                                               : "qua 5000ms khong ra don (tu " + (System.currentTimeMillis() - this.s) + "ms truoc)"
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               );
            }

            var7 = this.get_mob(var4, var1, var2, var5, var6);
         }

         if (var7 != null && this instanceof AutoTansat && !this.dangTheoTruong()) {
            ((AutoTansat)this).rememberFarmTarget(var7);
         } else if (var7 != null && this instanceof AutoHangDong) {
            ((AutoHangDong)this).rememberNon9xCaveTarget(var7);
         }

         if (var7 == null && var8 && this.x_temp > 0 && this.y_temp > 0) {
            Char.move(this.x_temp, this.y_temp);
         }

         if (Char.danhtheonhom && GameScr.vParty.size() > 0 && var4.nClass.a == 6 && var4.cHP > 0) {
            for (int var10 = 0; var10 < var4.vSkillFight.size(); var10++) {
               Skill var11;
               if ((var11 = (Skill)var4.vSkillFight.elementAt(var10)) != null && var11.template.type == 4) {
                  if (!var11.isCooldown()) {
                     for (int var9 = 0; var9 < GameScr.vParty.size(); var9++) {
                        Party var12;
                        if ((var12 = (Party)GameScr.vParty.elementAt(var9)).a != var4.idChar && var12.f != null && var12.f.cHP <= 0) {
                           Char var13 = var12.f;
                           if (Math.abs(var4.cx1 - var13.cx1) > 50 || Math.abs(var4.cy1 - var13.cy1) > 50) {
                              Char.move(var13.cx1, var13.cy1);
                           }

                           AutoUtil.sleep(500L);
                           Service.gI().buffLive(var12.a);
                           var11.lastTimeUseThisSkill = System.currentTimeMillis();
                           var11.l = true;
                           var4.setAutoSkillPaint(GameScr.aa[var11.template.id], 0);
                           AutoUtil.sleep(1000L);
                           return;
                        }
                     }
                  }
                  break;
               }
            }
         }

         if (var3 == null && Char.santatl && !this.mucPhoban() && (var7 == null || var7.levelBoss == 0 && (var2 & 6) != 0)) {
            boolean var19 = (var2 & 2) != 0;
            var6 = (var2 & 4) != 0;

            for (int var18 = 0; var18 < listMob.size(); var18++) {
               Mob var21;
               if ((var21 = (Mob)listMob.elementAt(var18)).hp > 0
                  && var21.status != 0
                  && var21.status != 1
                  && !this.check_thulinh(var2, var21.x1, var21.y1)
                  && !this.check_nepk(var21.x1, var21.y1)
                  && check_quai1(var21, var1)
                  && (var19 && var21.levelBoss == 1 || var6 && var21.levelBoss == 2)
                  && !KichYen.checkMob(var21)) {
                  var7 = var21;
                  this.get_mob_focus(var21);
                  break;
               }
            }
         }

         if (my_skill != null) {
            Skill var20 = my_skill;
            if (var20.isCooldown()) {
               if (Code.check_item(545) && Char.dung_pthan) {
                  for (int var30 = 0; var30 < var4.vSkill.size(); var30++) {
                     Skill var22;
                     if ((var22 = (Skill)var4.vSkill.elementAt(var30)) != null
                        && var22.template.id >= 67
                        && var22.template.id <= 72
                        && System.currentTimeMillis() - var22.lastTimeUseThisSkill >= var22.coolDown - 300L) {
                        var20 = var22;
                        break;
                     }
                  }
               }

               if (Char.dunghotro) {
                  if (var4.nClass.a == 6) {
                     for (int var31 = 0; var31 < var4.vSkill.size(); var31++) {
                        Skill var23;
                        if ((var23 = (Skill)var4.vSkill.elementAt(var31)) != null
                           && var23.template.type == 2
                           && (var23.template.id < 67 || var23.template.id > 72)
                           && System.currentTimeMillis() - var23.lastTimeUseThisSkill >= var23.coolDown - 300L) {
                           var20 = var23;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var4.nClass.a == 4) {
                     for (int var32 = 0; var32 < var4.vSkill.size(); var32++) {
                        Skill var24;
                        if ((var24 = (Skill)var4.vSkill.elementAt(var32)) != null
                           && var24.template.type == 2
                           && var24.template.type != 31
                           && (var24.template.id < 67 || var24.template.id > 72)
                           && System.currentTimeMillis() - var24.lastTimeUseThisSkill >= var24.coolDown - 300L) {
                           var20 = var24;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var4.nClass.a == 3) {
                     for (int var33 = 0; var33 < var4.vSkill.size(); var33++) {
                        Skill var25;
                        if ((var25 = (Skill)var4.vSkill.elementAt(var33)) != null
                           && var25.template.id == 25
                           && System.currentTimeMillis() - var25.lastTimeUseThisSkill >= var25.coolDown - 300L) {
                           var20 = var25;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var4.nClass.a == 2) {
                     for (int var34 = 0; var34 < var4.vSkill.size(); var34++) {
                        Skill var26;
                        if ((var26 = (Skill)var4.vSkill.elementAt(var34)) != null
                           && (var26.template.id == 13 && !hasEffectTemplate(9) || var26.template.id == 16)
                           && System.currentTimeMillis() - var26.lastTimeUseThisSkill >= var26.coolDown - 300L) {
                           var20 = var26;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var4.nClass.a == 1) {
                     for (int var35 = 0; var35 < var4.vSkill.size(); var35++) {
                        Skill var27;
                        if ((var27 = (Skill)var4.vSkill.elementAt(var35)) != null
                           && (var27.template.id == 7 || var27.template.id == 6)
                           && System.currentTimeMillis() - var27.lastTimeUseThisSkill >= var27.coolDown - 300L) {
                           var20 = var27;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var4.nClass.a == 5) {
                     for (int var36 = 0; var36 < var4.vSkill.size(); var36++) {
                        Skill var28;
                        if ((var28 = (Skill)var4.vSkill.elementAt(var36)) != null
                           && (var28.template.id == 42 || var28.template.id == 43)
                           && System.currentTimeMillis() - var28.lastTimeUseThisSkill >= var28.coolDown - 300L) {
                           var20 = var28;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }
               }
            }

            if (System.currentTimeMillis() - var20.lastTimeUseThisSkill >= var20.coolDown) {
               if (var20.template.type == 2) {
                  Service.gI().selectSkill(var20.template.id);
                  Service.gI().sendUseSkillMyBuff();
                  var20.lastTimeUseThisSkill = System.currentTimeMillis();
                  var20.l = true;
                  AutoUtil.sleep(500L);
                  return;
               }

               if (var7 != null && var7.hp > 0 && (var1 == -1 || var7.s == var1) && check_quai2(var7.levelBoss, var2)) {
                  if (var20.template.type != 1 && var20.template.type != 3
                     || Res.abs(var4.cx1 - var7.i) <= var20.dx + 30 && Res.abs(var4.cy1 - var7.j) <= var20.dy + 30) {
                     int var29 = var20.dx;
                     int var37 = var20.dy;
                     vect_mons.removeAllElements();
                     vect_player.removeAllElements();
                     vect_mons.addElement(var7);

                     for (int var38 = 0; var38 < GameScr.vMob.size() && vect_mons.size() + vect_player.size() < var20.maxFight; var38++) {
                        Mob var14;
                        if ((var14 = (Mob)GameScr.vMob.elementAt(var38)).status != 0
                           && var14.hp > 0
                           && var14.status != 1
                           && !var14.equals(var7)
                           && var7.i - 100 <= var14.i
                           && var14.i <= var7.i + 100
                           && var7.j - 50 <= var14.j
                           && var14.j <= var7.j + 50
                           && check_quai2(var14.levelBoss, var2)
                           && !KichYen.checkMob(var14)
                           && (var1 == -1 || var14.s == var1)) {
                           vect_mons.addElement(var14);
                        }
                     }

                     for (int var39 = 0; var39 < GameScr.vCharInMap.size() && vect_mons.size() + vect_player.size() < var20.maxFight; var39++) {
                        Char var40;
                        if ((var40 = (Char)GameScr.vCharInMap.elementAt(var39)).cHP > 0
                           && var40.statusMe != 14
                           && var40.statusMe != 5
                           && var40.statusMe != 15
                           && (
                              var40.cTypePk == 3
                                 || var4.cTypePk == 3
                                 || var40.cTypePk == 1 && var4.cTypePk == 1
                                 || var4.dc >= 0 && var4.dc == var40.idChar
                                 || var4.db >= 0 && var4.db == var40.idChar
                                 || var40.dc == var4.idChar
                           )
                           && !Code.check_nhom3(var40.cName)
                           && var7.x1 - var29 <= var40.cx1
                           && var40.cx1 <= var7.x1 + var29
                           && var7.y1 - var37 <= var40.cy1
                           && var40.cy1 <= var7.y1 + var37) {
                           vect_player.addElement(var40);
                        }
                     }

                     Service.gI().selectSkill(var20.template.id);
                     Service.gI().sendPlayerAttack(vect_mons, new MyVector(), 1);
                     if (Log.MOB) {
                        long var41 = System.currentTimeMillis();
                        Log.mob(
                           "RADON skill="
                              + var20.template.id
                              + " cd="
                              + var20.coolDown
                              + "ms | trung "
                              + vect_mons.size()
                              + "/"
                              + var20.maxFight
                              + " quai | muc tieu#"
                              + var7.m
                              + " hp="
                              + var7.hp
                              + " cach "
                              + Res.distance(var4.cx1, var4.cy1, var7.i, var7.j)
                              + "px lechX="
                              + Res.abs(var4.cx1 - var7.i)
                              + " lechY="
                              + Res.abs(var4.cy1 - var7.j)
                              + " rangeX="
                              + (var20.dx + 30)
                              + " rangeY="
                              + (var20.dy + 30)
                              + " | nhip that "
                              + (logLastAtk == 0L ? 0L : var41 - logLastAtk)
                              + "ms"
                        );
                        logLastAtk = var41;
                     }

                     var20.lastTimeUseThisSkill = System.currentTimeMillis();
                     var20.l = true;
                     if (!Code.dongbang_skill) {
                        var4.setAutoSkillPaint(GameScr.aa[var20.template.id], 0);
                     }

                     this.s = System.currentTimeMillis();
                     return;
                  }

                  if (Log.MOB) {
                     Log.mob(
                        "NGOAI TAM skill="
                           + var20.template.id
                           + " tam="
                           + var20.dx
                           + "x"
                           + var20.dy
                           + " | quai#"
                           + var7.m
                           + " lech "
                           + Res.abs(var4.cx1 - var7.i)
                           + "x"
                           + Res.abs(var4.cy1 - var7.j)
                           + " -> bo muc tieu"
                     );
                  }

                  var4.mobFocus = null;
                  return;
               }

               return;
            }
         }
      }
   }

   public void nhatdo(int var1) {
      Char var2 = Char.getMyChar();
      if (!isTanghinh()) {
         vect_item_map.removeAllElements();
         int var3 = this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh);

         for (int var4 = 0; var4 < GameScr.vItemMap.size(); var4++) {
            ItemMap var5;
            if (!(var5 = (ItemMap)GameScr.vItemMap.elementAt(var4)).k
               && (
                  var2.nClass.a == 1 && var5.template.id == 218
                     || (Code.check_nhatdo(var5.template) || var5.template.id == var1)
                        && (Code.solg_hanhtrang() > 2 || var5.template.type == 19 || var5.template.isUpToUp && Code.check_item(var5.template.id))
               )
               && !this.check_thulinh(var3, var5.xEnd, var5.yEnd)
               && !this.check_nepk(var5.xEnd, var5.yEnd)
               && (Code.kc_nhat < 0 || Res.distance(var2.cx1, var2.cy1, var5.xEnd, var5.yEnd) < Code.kc_nhat)) {
               vect_item_map.addElement(var5);
            }
         }

         if (vect_item_map.size() > 0) {
            long var20 = System.currentTimeMillis();
            if (Log.ITEM) {
               Log.item("NHATDO bat dau " + vect_item_map.size() + " mon");
            }

            label82:
            for (int var19 = 0; var19 < vect_item_map.size(); var19++) {
               long var8 = System.currentTimeMillis();
               int var10 = Res.distance(var2.cx1, var2.cy1, ((ItemMap)vect_item_map.elementAt(var19)).xEnd, ((ItemMap)vect_item_map.elementAt(var19)).yEnd);
               ItemMap var7 = (ItemMap)vect_item_map.elementAt(var19);
               int var11 = TileMap.findStandY(var7.xEnd, var7.yEnd);
               if (Res.distance(var2.cx1, var2.cy1, var7.xEnd, var11) > 40) {
                  Char.move(var7.xEnd, var11);
               }

               long var12 = System.currentTimeMillis();
               var2.itemFocus = var7;
               int var14 = 0;
               boolean var15 = false;

               for (int var16 = 0; var16 < 4 && var7.status != 2 && !var7.k; var16++) {
                  var14++;
                  long var17 = System.currentTimeMillis();
                  Service.gI().pickItem(var7.itemMapID);
                  if (AutoSignal.waitPickItem()) {
                     var15 = true;
                     if (Log.ITEM) {
                        Log.item(
                           "NHAT id="
                              + var7.template.id
                              + " map#"
                              + var7.itemMapID
                              + " lan "
                              + var14
                              + " -> server bao sau "
                              + (System.currentTimeMillis() - var17)
                              + "ms"
                        );
                     }
                     break;
                  }

                  if (Log.ITEM) {
                     Log.item("NHAT id=" + var7.template.id + " map#" + var7.itemMapID + " lan " + var14 + " -> HET 400ms khong hoi dap");
                  }

                  if (this.check_nepk(var2.cx1, var2.cy1) || var2.cHP <= 0) {
                     break label82;
                  }
               }

               if (Log.ITEM) {
                  Log.item(
                     "XONG 1 mon id="
                        + var7.template.id
                        + " cach "
                        + var10
                        + "px | di toi "
                        + (var12 - var8)
                        + "ms + nhat "
                        + (System.currentTimeMillis() - var12)
                        + "ms ("
                        + var14
                        + " lan, "
                        + (var15 ? "co" : "khong")
                        + " hoi dap) | tong "
                        + (System.currentTimeMillis() - var8)
                        + "ms"
                  );
               }

               var7.k = true;
               var7.l = System.currentTimeMillis();
            }

            var2.mobFocus = null;
            if (Log.ITEM) {
               Log.item("NHATDO ket thuc | TONG " + (System.currentTimeMillis() - var20) + "ms");
            }
         }
      }
   }

   protected static boolean isTanghinh() {
      Char var0;
      if ((var0 = Char.getMyChar()).isHuman) {
         for (int var1 = 0; var1 < var0.by.size(); var1++) {
            Effect var2;
            if ((var2 = (Effect)var0.by.elementAt(var1)) != null && var2.e.b == 12) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean hasEffectTemplate(int var0) {
      Char var1 = Char.getMyChar();

      for (int var2 = 0; var2 < var1.by.size(); var2++) {
         Effect var3;
         if ((var3 = (Effect)var1.by.elementAt(var2)) != null && var3.e.a == var0) {
            return true;
         }
      }

      return false;
   }

   public static void kobiet(SkillPaint var0) {
      if (vect_mons.size() > 0 || vect_player.size() > 0) {
         EffectPaint[] var1 = new EffectPaint[vect_mons.size() + vect_player.size()];

         for (int var2 = 0; var2 < vect_mons.size(); var2++) {
            var1[var2] = new EffectPaint();
            var1[var2].d = GameScr.ad[var0.a - 1];
            var1[var2].b = (Mob)vect_mons.elementAt(var2);
         }

         for (int var6 = 0; var6 < vect_player.size(); var6++) {
            var1[var6 + vect_mons.size()] = new EffectPaint();
            var1[var6 + vect_mons.size()].d = GameScr.ad[var0.a - 1];
            var1[var6 + vect_mons.size()].c = (Char)vect_player.elementAt(var6);
         }

         if (var1.length > 1) {
            EPosition var3 = new EPosition();
            if (var1[0].b != null) {
               var3 = new EPosition(var1[0].b.x1, var1[0].b.y1);
            } else if (var1[0].c != null) {
               var3 = new EPosition(var1[0].c.cx1, var1[0].c.cy1);
            }

            MyVector var4 = new MyVector();

            for (int var5 = 1; var5 < var1.length; var5++) {
               if (var1[var5].b != null) {
                  var4.addElement(new EPosition(var1[var5].b.x1, var1[var5].b.y1));
               } else if (var1[var5].c != null) {
                  var4.addElement(new EPosition(var1[var5].c.cx1, var1[var5].c.cy1));
               }

               if (var5 > 5) {
                  break;
               }
            }

            Lightning.addLight(var4, var3, true, Char.getMyChar().getClassColor());
         }

         Char.getMyChar().hi = var1;
      }
   }

   protected final void switchPthan() {
      if (TileMap.mapID != 22) {
         this.remap(22, -2, -1, -1);
      } else {
         Char var1;
         if ((var1 = Char.getMyChar()).pthan != null) {
            GameScr.npc_b(12, 3, 0);
            AutoUtil.sleep(500L);
         } else {
            for (int var2 = 0; var2 < var1.vSkillFight.size(); var2++) {
               Skill var3;
               if ((var3 = (Skill)var1.vSkillFight.elementAt(var2)) != null && !var3.isCooldown() && var3.template.id >= 67 && var3.template.id <= 72) {
                  Service.gI().selectSkill(var3.template.id);
                  Service.gI().sendUseSkillMyBuff();
                  AutoUtil.sleep(500L);
                  break;
               }
            }

            AutoUtil.sleep(200L);
         }
      }
   }

   private static boolean check_pk(Char var0, Char var1) {
      return var1.statusMe != 14
         && var1.statusMe != 5
         && var1.statusMe != 15
         && (
            var1.cTypePk == 3
               || var0.cTypePk == 3
               || var1.cTypePk == 1 && var0.cTypePk == 1
               || var1.cTypePk == 5 && var0.cTypePk == 4
               || var1.cTypePk == 4 && var0.cTypePk == 5
               || var0.dc >= 0 && var0.dc == var1.idChar
               || var0.db >= 0 && var0.db == var1.idChar
               || var1.dc >= 0 && var1.dc == var0.idChar
         );
   }

   private static Char d(Char var0) {
      int var2 = var0.cx1;
      int var3 = var0.cy1;
      var0 = null;
      Char var4 = Char.getMyChar();
      int var5 = var2 - var4.getdxSkill() - 10;
      int var6 = var2 + var4.getdxSkill() + 10;
      int var7 = var3 - var4.getdySkill() - (var4.nClass.a != 0 && var4.nClass.a != 1 && var4.nClass.a != 3 && var4.nClass.a != 5 ? 0 : 40);
      int var8 = var3 + var4.getdySkill() + (var4.nClass.a != 0 && var4.nClass.a != 1 && var4.nClass.a != 3 && var4.nClass.a != 5 ? 0 : 40);
      int var9 = -1;

      for (int var10 = 0; var10 < GameScr.vCharInMap.size(); var10++) {
         Char var11 = (Char)GameScr.vCharInMap.elementAt(var10);
         int var12 = Math.abs(var2 - var11.cx1);
         int var13 = Math.abs(var3 - var11.cy1);
         var12 = var12 > var13 ? var12 : var13;
         if (var11 != null
            && var5 <= var11.cx1
            && var11.cx1 <= var6
            && var7 <= var11.cy1
            && var11.cy1 <= var8
            && !check_dead(var11)
            && check_pk(var4, var11)
            && !Code.check_nhom3(var11.cName)
            && !ListKO.contains(var11.cName)
            && (var9 == -1 || var12 < var9)) {
            var0 = var11;
            var9 = var12;
         }
      }

      return var0.charFocus = var0;
   }

   private static Char get_char_fullmap() {
      Char var0 = Char.getMyChar();
      Char var1 = null;

      for (int var2 = 0; var2 < GameScr.vCharInMap.size(); var2++) {
         Char var3;
         if ((var3 = (Char)GameScr.vCharInMap.elementAt(var2)).cHP > 0
            && var3.statusMe != 14
            && var3.statusMe != 5
            && var3.statusMe != 15
            && !Code.check_nhom3(var3.cName)
            && !ListKO.contains(var3.cName)) {
            if (TileMap.isMapPK()) {
               if (check_pk(var0, var3)) {
                  var1 = var3;
               }
            } else {
               var1 = var3;
            }
         }
      }

      return var0.charFocus = var1;
   }

   private static Char get_char_fullmap_2() {
      Char var0 = Char.getMyChar();
      Char var1 = null;

      for (int var2 = 0; var2 < GameScr.vCharInMap.size(); var2++) {
         Char var3;
         if ((var3 = (Char)GameScr.vCharInMap.elementAt(var2)).cHP > 0
            && var3.statusMe != 14
            && var3.statusMe != 5
            && var3.statusMe != 15
            && !Code.check_nhom3(var3.cName)
            && !ListKO.contains(var3.cName)
            && ListPK.contains(var3.cName)) {
            var1 = var3;
         }
      }

      return var0.charFocus = var1;
   }

   private static void tele_char(Char var0, long var1) {
      if (var0 != null) {
         Char var3 = Char.getMyChar();
         Char.move(var0.cx1, TileMap.findStandY(var0.cx1, var0.cy1));
         var3.charFocus = var0;
         AutoUtil.sleep(var1);
      }
   }

   private static boolean check_dan(ItemTemplate var0) {
      Char var1 = Char.getMyChar();

      for (int var2 = 0; var2 < var1.by.size(); var2++) {
         Effect var3;
         if ((var3 = (Effect)var1.by.elementAt(var2)) != null && var3.e.c == var0.iconID) {
            return true;
         }
      }

      return false;
   }

   public static void autodan() {
      if (!check_dan(ItemTemplates.getPart((short)275)) && Code.get_item(275) != null) {
         Service.gI().useItem(Code.get_item(275).indexUI);
         AutoUtil.sleep(200L);
         check_dan(ItemTemplates.getPart((short)275));
      } else if (!check_dan(ItemTemplates.getPart((short)276)) && Code.get_item(276) != null) {
         Service.gI().useItem(Code.get_item(276).indexUI);
         AutoUtil.sleep(200L);
         check_dan(ItemTemplates.getPart((short)276));
      } else if (!check_dan(ItemTemplates.getPart((short)277)) && Code.get_item(277) != null) {
         Service.gI().useItem(Code.get_item(277).indexUI);
         AutoUtil.sleep(200L);
         check_dan(ItemTemplates.getPart((short)277));
      } else if (!check_dan(ItemTemplates.getPart((short)278)) && Code.get_item(278) != null) {
         Service.gI().useItem(Code.get_item(278).indexUI);
         AutoUtil.sleep(200L);
         check_dan(ItemTemplates.getPart((short)278));
      }
   }

   public static void d(Mob var0) {
      MyVector var1 = new MyVector();
      if (var0 != null && Char.move(var0.x1, var0.y1)) {
         Char.getMyChar().mobFocus = var0;
         var1.addElement(Char.getMyChar().mobFocus);
         Skill var2 = Char.getMyChar().myskill;
         if (System.currentTimeMillis() - var2.lastTimeUseThisSkill >= var2.coolDown) {
            var2.lastTimeUseThisSkill = System.currentTimeMillis();
            Service.gI().sendPlayerAttack(var1, new MyVector(), 1);
            var2.l = true;
            Char var3 = Char.getMyChar();
            if (!Code.dongbang_skill) {
               var3.setAutoSkillPaint(GameScr.aa[var2.template.id], 0);
            }
         }
      }
   }

   protected void akn(int var1) {
      Char var2 = Char.getMyChar();
      if (!isTanghinh() && !isNoWar()) {
         Char var3 = var2.charFocus;
         if (var3 == null && this.bat_pk) {
            this.bat_pk = false;
            Service.gI().changePk(0);
         }

         if (var2.charFocus == null) {
            if (var1 == 1) {
               get_char_fullmap();
            } else if (var1 == 0) {
               d(var2);
            } else if (var1 == 2 || var1 == 3) {
               get_char_fullmap_2();
            }

            if (var1 == 3 && var2.charFocus == null) {
               this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
               return;
            }
         } else if (my_skill != null) {
            AutoUtil.focusChar(var3);
            Skill var4;
            if (var1 == 1) {
               var4 = Char.getMyChar().myskill;
            } else {
               var4 = my_skill;
            }

            if (my_skill.isCooldown() && var1 != 1) {
               if (var2.nClass.a == 3) {
                  for (int var5 = 0; var5 < var2.vSkill.size(); var5++) {
                     Skill var6;
                     if ((var6 = (Skill)var2.vSkill.elementAt(var5)) != null
                        && var6.template.id == 25
                        && System.currentTimeMillis() - var6.lastTimeUseThisSkill >= var6.coolDown - 300L) {
                        var4 = var6;
                        AutoUtil.sleep(500L);
                     }

                     if ((var6 = (Skill)var2.vSkill.elementAt(var5)) != null
                        && var6.template.id == 24
                        && System.currentTimeMillis() - var6.lastTimeUseThisSkill >= var6.coolDown) {
                        vect_player.removeAllElements();
                        vect_player.addElement(var3);
                        var4 = var6;
                        Service.gI().selectSkill(var6.template.id);
                        Service.gI().sendPlayerAttack(new MyVector(), vect_player, 2);
                        var6.lastTimeUseThisSkill = System.currentTimeMillis();
                        var6.l = true;
                        if (!Code.dongbang_skill) {
                           var2.setAutoSkillPaint(GameScr.aa[var6.template.id], 0);
                        }
                     }
                  }
               }

               if (var2.nClass.a == 1) {
                  for (int var9 = 0; var9 < var2.vSkill.size(); var9++) {
                     Skill var16;
                     if ((var16 = (Skill)var2.vSkill.elementAt(var9)) != null
                        && var16.template.id == 7
                        && System.currentTimeMillis() - var16.lastTimeUseThisSkill >= var16.coolDown - 300L) {
                        var4 = var16;
                        AutoUtil.sleep(500L);
                     }
                  }
               }

               if (var2.nClass.a == 2) {
                  for (int var10 = 0; var10 < var2.vSkill.size(); var10++) {
                     Skill var17;
                     if ((var17 = (Skill)var2.vSkill.elementAt(var10)) != null
                        && var17.template.id == 16
                        && System.currentTimeMillis() - var17.lastTimeUseThisSkill >= var17.coolDown - 300L) {
                        var4 = var17;
                        AutoUtil.sleep(500L);
                     }
                  }
               }

               if (var2.nClass.a == 4) {
                  for (int var11 = 0; var11 < var2.vSkill.size(); var11++) {
                     Skill var18;
                     if ((var18 = (Skill)var2.vSkill.elementAt(var11)) != null
                        && var18.template.id == 34
                        && System.currentTimeMillis() - var18.lastTimeUseThisSkill >= var18.coolDown - 300L) {
                        var4 = var18;
                        AutoUtil.sleep(500L);
                     }
                  }
               }

               if (var2.nClass.a == 5) {
                  for (int var12 = 0; var12 < var2.vSkill.size(); var12++) {
                     Skill var19;
                     if ((var19 = (Skill)var2.vSkill.elementAt(var12)) != null
                        && var19.template.id == 43
                        && System.currentTimeMillis() - var19.lastTimeUseThisSkill >= var19.coolDown - 300L) {
                        var4 = var19;
                        AutoUtil.sleep(500L);
                     }
                  }
               }

               if (var2.nClass.a == 6) {
                  for (int var13 = 0; var13 < var2.vSkill.size(); var13++) {
                     Skill var20;
                     if ((var20 = (Skill)var2.vSkill.elementAt(var13)) != null
                        && var20.template.type == 2
                        && (var20.template.id < 67 || var20.template.id > 72)
                        && System.currentTimeMillis() - var20.lastTimeUseThisSkill >= var20.coolDown - 300L) {
                        var4 = var20;
                        AutoUtil.sleep(500L);
                     }
                  }
               }
            }

            if (var4.template.type == 2) {
               if (System.currentTimeMillis() - var4.lastTimeUseThisSkill >= var4.coolDown) {
                  Service.gI().selectSkill(var4.template.id);
                  Service.gI().sendUseSkillMyBuff();
                  var4.lastTimeUseThisSkill = System.currentTimeMillis();
                  var4.l = true;
                  AutoUtil.sleep(100L);
                  return;
               }
            } else {
               if ((var4.template.type == 1 || var4.template.type == 3) && (Math.abs(var2.cx1 - var3.cx1) > var4.dx || Math.abs(var2.cy1 - var3.cy1) > var4.dy)
                  )
                {
                  if (var1 != 1 && var1 != 2 && var1 != 3 && var1 != -1) {
                     return;
                  }

                  if (System.currentTimeMillis() - this.time_tele >= 300L) {
                     tele_char(var3, 25L);
                     this.time_tele = System.currentTimeMillis();
                     return;
                  }
               }

               autodan();
               if (ListPK.contains(var3.cName) && (var1 == 2 || var1 == 3)) {
                  if (!Code.isCuuSat) {
                     if (var2.cTypePk != 3 && var3.cTypePk != 3) {
                        Service.gI().changePk(3);
                        this.bat_pk = true;
                     }
                  } else if (Char.getMyChar().dc != var3.idChar || Char.getMyChar().idChar != var3.dc) {
                     Service.gI().addCuuSat(var3.idChar);
                  }
               }

               int var21 = var4.dx;
               int var14 = var4.dy;
               vect_player.removeAllElements();
               vect_mons.removeAllElements();
               vect_player.addElement(var3);

               for (int var7 = 0; var7 < GameScr.vCharInMap.size() && vect_mons.size() + vect_player.size() < var4.maxFight; var7++) {
                  Char var8;
                  if ((var8 = (Char)GameScr.vCharInMap.elementAt(var7)).cHP > 0
                     && var8.statusMe != 14
                     && var8.statusMe != 5
                     && var8.statusMe != 15
                     && !var8.equals(var3)
                     && (
                        var8.cTypePk == 3
                           || var2.cTypePk == 3
                           || var8.cTypePk == 1 && var2.cTypePk == 1
                           || var2.dc >= 0 && var2.dc == var8.idChar
                           || var2.db >= 0 && var2.db == var8.idChar
                           || var8.dc == var2.idChar
                     )
                     && !Code.check_nhom3(var8.cName)
                     && !ListKO.contains(var8.cName)
                     && var3.cx1 - var21 <= var8.cx1
                     && var8.cx1 <= var3.cx1 + var21
                     && var3.cy1 - var14 <= var8.cy1
                     && var8.cy1 <= var3.cy1 + var14) {
                     vect_player.addElement(var8);
                  }
               }

               for (int var22 = 0; var22 < GameScr.vMob.size() && vect_mons.size() + vect_player.size() < var4.maxFight; var22++) {
                  Mob var23;
                  if ((var23 = (Mob)GameScr.vMob.elementAt(var22)).status != 0
                     && var23.status != 1
                     && var3.cx1 - 100 <= var23.i
                     && var23.i <= var3.cx1 + 100
                     && var3.cy1 - 50 <= var23.j
                     && var23.j <= var3.cy1 + 50
                     && check_quai2(var23.levelBoss, 8)) {
                     vect_mons.addElement(var23);
                  }
               }

               this.setCommandId(var4.template.id);
               Service.gI().sendPlayerAttack(vect_mons, vect_player, 2);
            }

            if (System.currentTimeMillis() - var4.lastTimeUseThisSkill >= var4.coolDown) {
               var4.lastTimeUseThisSkill = System.currentTimeMillis();
               var4.l = true;
            }
         }
      }
   }

   static boolean isContainPK() {
      for (int var0 = 0; var0 < GameScr.vCharInMap.size(); var0++) {
         Char var1 = (Char)GameScr.vCharInMap.elementAt(var0);
         if (ListPK.contains(var1.cName)) {
            return true;
         }
      }

      return false;
   }

   private static Char get_char_focus() {
      Object var0 = null;
      Char var1 = Char.getMyChar();

      for (int var2 = 0; var2 < GameScr.vCharInMap.size(); var2++) {
         Char var3 = (Char)GameScr.vCharInMap.elementAt(var2);
         if (var3 != null && !check_dead(var3) && var3 != Char.getMyChar()) {
            if (TileMap.isMapPK()) {
               if (!var3.isNhanbanz() && !ListKO.contains(var3.cName) && (var1.cTypePk == 4 && var3.cTypePk == 5 || var1.cTypePk == 5 && var3.cTypePk == 4)) {
                  if (!isContainPK()) {
                     Char.getMyChar().charFocus = var3;
                     return var3;
                  }

                  if (ListPK.contains(var3.cName)) {
                     Char.getMyChar().charFocus = var3;
                     return var3;
                  }
               }
            } else if (!Code.check_nhom3(var3.cName) && !ListKO.contains(var3.cName)) {
               if (Setting.mode_1 == 2) {
                  if (var3.cTypePk == 3 || Char.getMyChar().idChar == var3.dc || var3.cTypePk == 1) {
                     if (Setting.mode_3 == 1) {
                        if (Setting.mode_2 == 1) {
                           if (ListPK.contains(var3.cName) && checkKCPK(var3)) {
                              Char.getMyChar().charFocus = var3;
                              return var3;
                           }
                        } else if (ListPK.contains(var3.cName)) {
                           Char.getMyChar().charFocus = var3;
                           return var3;
                        }
                     } else {
                        if (Setting.mode_2 != 1) {
                           Char.getMyChar().charFocus = var3;
                           return var3;
                        }

                        if (checkKCPK(var3)) {
                           Char.getMyChar().charFocus = var3;
                           return var3;
                        }
                     }
                  }
               } else if (Setting.mode_3 == 1) {
                  if (Setting.mode_2 == 1) {
                     if (ListPK.contains(var3.cName) && checkKCPK(var3)) {
                        Char.getMyChar().charFocus = var3;
                        return var3;
                     }
                  } else if (ListPK.contains(var3.cName)) {
                     Char.getMyChar().charFocus = var3;
                     return var3;
                  }
               } else {
                  if (Setting.mode_2 != 1) {
                     Char.getMyChar().charFocus = var3;
                     return var3;
                  }

                  if (checkKCPK(var3)) {
                     Char.getMyChar().charFocus = var3;
                     return var3;
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean checkKCPK(Char var0) {
      Char var1 = Char.getMyChar();
      int var2 = var1.cx1;
      int var3 = var1.cy1;
      int var4 = var2 - var1.getdxSkill();
      int var5 = var2 + var1.getdxSkill();
      int var6 = var3 - var1.getdySkill();
      int var7 = var3 + var1.getdySkill();
      byte var8 = -1;
      int var9 = Math.abs(var2 - var0.cx1);
      int var10 = Math.abs(var3 - var0.cy1);
      var9 = var9 > var10 ? var9 : var10;
      return var0 != null && var4 <= var0.cx1 && var0.cx1 <= var5 && var6 <= var0.cy1 && var0.cy1 <= var7 && (var8 == -1 || var9 < var8);
   }

   private static boolean checkKCPK(Char var0, Char var1) {
      return Math.abs(var0.cx1 - var1.cx1) <= 50 && Math.abs(var0.cy1 - var1.cy1) <= 50;
   }

   protected static boolean isNoWar() {
      Char var0;
      if ((var0 = Char.getMyChar()).isHuman) {
         for (int var1 = 0; var1 < var0.by.size(); var1++) {
            Effect var2;
            if ((var2 = (Effect)var0.by.elementAt(var1)) != null && var2.e.b == 10 && var2.e.a == 14) {
               return true;
            }
         }
      }

      return false;
   }

   protected final void autopk() {
      Char var1 = Char.getMyChar();
      if (var1.cPk >= Setting.hieuchien && Setting.hlct && System.currentTimeMillis() - this.time_hlct >= 1500L && Code.get_item(257) != null) {
         this.time_hlct = System.currentTimeMillis();
         Service.gI().useItem(Code.get_item(257).indexUI);
      }

      if (!isTanghinh() && !isNoWar()) {
         Char var2 = var1.charFocus;
         vect_player.removeAllElements();
         vect_mons.removeAllElements();
         if (var2 == null) {
            if (Char.getMyChar().cTypePk == 3 && Setting.mode_1 != 3) {
               Service.gI().changePk(0);
            }

            var2 = get_char_focus();
            if (var2 == null && Setting.mode_4 == 0) {
               this.attack(-1, this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh));
               return;
            }

            AutoUtil.focusChar(var2);
            if (Setting.mode_2 == 0) {
               tele_char(var2, 10L);
            }

            return;
         }

         if (Setting.mode_2 == 1 && !checkKCPK(var2)) {
            var1.charFocus = null;
            return;
         }

         if (ListKO.contains(var2.cName)) {
            var1.charFocus = null;
            return;
         }

         if (Setting.mode_3 == 1 && !ListPK.contains(var2.cName)) {
            var1.charFocus = null;
            return;
         }

         if (System.currentTimeMillis() - this.time_tele >= Code.time_tele_1 && Setting.mode_2 == 0) {
            tele_char(var2, Code.delay_tele);
            this.time_tele = System.currentTimeMillis();
         }

         Skill var3 = null;
         if (Char.dunghotro) {
            var3 = my_skill;
         } else {
            var3 = Char.getMyChar().myskill;
         }

         if (var3 != null) {
            if (var3.isCooldown()) {
               if (Code.check_item(545) && Char.dung_pthan && Char.getMyChar().pthan == null) {
                  for (int var4 = 0; var4 < var1.vSkill.size(); var4++) {
                     Skill var5;
                     if ((var5 = (Skill)var1.vSkill.elementAt(var4)) != null
                        && var5.template.id >= 67
                        && var5.template.id <= 72
                        && System.currentTimeMillis() - var5.lastTimeUseThisSkill >= var5.coolDown - 300L) {
                        var3 = var5;
                        AutoUtil.sleep(500L);
                     }
                  }
               }

               if (Char.dunghotro) {
                  if (var1.nClass.a == 3) {
                     for (int var12 = 0; var12 < var1.vSkill.size(); var12++) {
                        Skill var22;
                        if ((var22 = (Skill)var1.vSkill.elementAt(var12)) != null
                           && var22.template.id == 24
                           && System.currentTimeMillis() - var22.lastTimeUseThisSkill >= var22.coolDown) {
                           vect_player.removeAllElements();
                           vect_player.addElement(var2);
                           var3 = var22;
                           Service.gI().selectSkill(var22.template.id);
                           Service.gI().sendPlayerAttack(new MyVector(), vect_player, 2);
                           var22.lastTimeUseThisSkill = System.currentTimeMillis();
                           var22.l = true;
                           if (!Code.dongbang_skill) {
                              var1.setAutoSkillPaint(GameScr.aa[var22.template.id], 0);
                           }
                        }
                     }
                  }

                  if (var1.nClass.a == 6) {
                     for (int var13 = 0; var13 < var1.vSkill.size(); var13++) {
                        Skill var23;
                        if ((var23 = (Skill)var1.vSkill.elementAt(var13)) != null
                           && var23.template.type == 2
                           && (var23.template.id < 67 || var23.template.id > 72)
                           && System.currentTimeMillis() - var23.lastTimeUseThisSkill >= var23.coolDown - 300L) {
                           var3 = var23;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var1.nClass.a == 4) {
                     for (int var14 = 0; var14 < var1.vSkill.size(); var14++) {
                        Skill var24;
                        if ((var24 = (Skill)var1.vSkill.elementAt(var14)) != null
                           && var24.template.type == 2
                           && var24.template.type != 31
                           && (var24.template.id < 67 || var24.template.id > 72)
                           && System.currentTimeMillis() - var24.lastTimeUseThisSkill >= var24.coolDown - 300L) {
                           var3 = var24;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var1.nClass.a == 3) {
                     for (int var15 = 0; var15 < var1.vSkill.size(); var15++) {
                        Skill var25;
                        if ((var25 = (Skill)var1.vSkill.elementAt(var15)) != null
                           && var25.template.id == 25
                           && System.currentTimeMillis() - var25.lastTimeUseThisSkill >= var25.coolDown - 300L) {
                           var3 = var25;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var1.nClass.a == 2) {
                     for (int var16 = 0; var16 < var1.vSkill.size(); var16++) {
                        Skill var26;
                        if ((var26 = (Skill)var1.vSkill.elementAt(var16)) != null
                           && (var26.template.id == 13 || var26.template.id == 16)
                           && System.currentTimeMillis() - var26.lastTimeUseThisSkill >= var26.coolDown - 300L) {
                           var3 = var26;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var1.nClass.a == 1) {
                     for (int var17 = 0; var17 < var1.vSkill.size(); var17++) {
                        Skill var27;
                        if ((var27 = (Skill)var1.vSkill.elementAt(var17)) != null
                           && (var27.template.id == 7 || var27.template.id == 6)
                           && System.currentTimeMillis() - var27.lastTimeUseThisSkill >= var27.coolDown - 300L) {
                           var3 = var27;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var1.nClass.a == 5) {
                     for (int var18 = 0; var18 < var1.vSkill.size(); var18++) {
                        Skill var28;
                        if ((var28 = (Skill)var1.vSkill.elementAt(var18)) != null
                           && (var28.template.id == 42 || var28.template.id == 43)
                           && System.currentTimeMillis() - var28.lastTimeUseThisSkill >= var28.coolDown - 300L) {
                           var3 = var28;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }
               } else {
                  if (var1.nClass.a == 2) {
                     for (int var10 = 0; var10 < var1.vSkill.size(); var10++) {
                        Skill var20;
                        if ((var20 = (Skill)var1.vSkill.elementAt(var10)) != null
                           && var20.template.id == 16
                           && System.currentTimeMillis() - var20.lastTimeUseThisSkill >= var20.coolDown - 300L) {
                           var3 = var20;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }

                  if (var1.nClass.a == 6) {
                     for (int var11 = 0; var11 < var1.vSkill.size(); var11++) {
                        Skill var21;
                        if ((var21 = (Skill)var1.vSkill.elementAt(var11)) != null
                           && (var21.template.id == 51 || var21.template.id == 52)
                           && System.currentTimeMillis() - var21.lastTimeUseThisSkill >= var21.coolDown - 300L) {
                           var3 = var21;
                           AutoUtil.sleep(500L);
                        }
                     }
                  }
               }
            }

            int var19 = var3.dx;
            int var29 = var3.dy;
            if (var3.template.type == 2) {
               Service.gI().selectSkill(var3.template.id);
               Service.gI().sendUseSkillMyBuff();
               var3.lastTimeUseThisSkill = System.currentTimeMillis();
               var3.l = true;
               if (!Code.dongbang_skill) {
                  var1.setAutoSkillPaint(GameScr.aa[var3.template.id], 0);
               }

               AutoUtil.sleep(500L);
               return;
            }

            if (!TileMap.isMapPK()) {
               switch (Setting.mode_1) {
                  case 0:
                     if (Char.getMyChar().dc != var2.idChar || Char.getMyChar().idChar != var2.dc) {
                        Service.gI().addCuuSat(var2.idChar);
                        break;
                     }
                  case 1:
                     if (Char.getMyChar().cTypePk != 3 || var2.cTypePk != 3) {
                        Service.gI().changePk(3);
                        break;
                     }
                  case 3:
                     if (Char.getMyChar().cTypePk != 3) {
                        Service.gI().changePk(3);
                     }
                  case 2:
               }
            }

            vect_player.removeAllElements();
            vect_player.addElement(var2);
            if (Setting.mode_3 == 1) {
               if (Setting.mode_2 != 1) {
                  for (int var35 = 0; var35 < GameScr.vCharInMap.size() && vect_player.size() < var3.maxFight; var35++) {
                     Char var41;
                     if ((var41 = (Char)GameScr.vCharInMap.elementAt(var35)).cHP > 0
                        && var41.statusMe != 14
                        && var41.statusMe != 5
                        && var41.statusMe != 15
                        && !var41.equals(var2)
                        && (
                           var41.cTypePk == 3
                              || var1.cTypePk == 3
                              || var41.cTypePk == 1 && var1.cTypePk == 1
                              || var1.dc >= 0 && var1.dc == var41.idChar
                              || var1.db >= 0 && var1.db == var41.idChar
                        )
                        && !Code.check_nhom3(var41.cName)
                        && !ListKO.contains(var41.cName)
                        && ListPK.contains(var41.cName)) {
                        vect_player.addElement(var41);
                     }
                  }
               } else {
                  for (int var33 = 0; var33 < GameScr.vCharInMap.size() && vect_player.size() < var3.maxFight; var33++) {
                     Char var39;
                     if ((var39 = (Char)GameScr.vCharInMap.elementAt(var33)).cHP > 0
                        && var39.statusMe != 14
                        && var39.statusMe != 5
                        && var39.statusMe != 15
                        && !var39.equals(var1)
                        && (
                           var39.cTypePk == 3
                              || var1.cTypePk == 3
                              || var39.cTypePk == 1 && var1.cTypePk == 1
                              || var1.dc >= 0 && var1.dc == var39.idChar
                              || var1.db >= 0 && var1.db == var39.idChar
                        )
                        && !Code.check_nhom3(var39.cName)
                        && !ListKO.contains(var39.cName)
                        && checkKCPK(var39)
                        && ListPK.contains(var39.cName)) {
                        vect_player.addElement(var39);
                     }
                  }

                  for (int var34 = 0; var34 < GameScr.vCharInMap.size() && vect_player.size() < var3.maxFight; var34++) {
                     Char var40;
                     if ((var40 = (Char)GameScr.vCharInMap.elementAt(var34)).cHP > 0
                        && var40.statusMe != 14
                        && var40.statusMe != 5
                        && var40.statusMe != 15
                        && !var40.equals(var2)
                        && !Code.check_nhom3(var40.cName)
                        && !ListKO.contains(var40.cName)
                        && checkKCPK(var40, var2)) {
                        vect_player.addElement(var40);
                     }
                  }
               }
            } else if (Setting.mode_2 != 1) {
               for (int var31 = 0; var31 < GameScr.vCharInMap.size() && vect_player.size() < var3.maxFight; var31++) {
                  Char var37;
                  if ((var37 = (Char)GameScr.vCharInMap.elementAt(var31)).cHP > 0
                     && var37.statusMe != 14
                     && var37.statusMe != 5
                     && var37.statusMe != 15
                     && !var37.equals(var2)
                     && (
                        var37.cTypePk == 3
                           || var1.cTypePk == 3
                           || var37.cTypePk == 1 && var1.cTypePk == 1
                           || var1.dc >= 0 && var1.dc == var37.idChar
                           || var1.db >= 0 && var1.db == var37.idChar
                     )
                     && !Code.check_nhom3(var37.cName)
                     && !ListKO.contains(var37.cName)
                     && var2.cx1 - var19 <= var37.cx1
                     && var37.cx1 <= var2.cx1 + var19
                     && var2.cy1 - var29 <= var37.cy1
                     && var37.cy1 <= var2.cy1 + var29) {
                     vect_player.addElement(var37);
                  }
               }

               for (int var32 = 0; var32 < GameScr.vCharInMap.size() && vect_player.size() < var3.maxFight; var32++) {
                  Char var38;
                  if ((var38 = (Char)GameScr.vCharInMap.elementAt(var32)).cHP > 0
                     && var38.statusMe != 14
                     && var38.statusMe != 5
                     && var38.statusMe != 15
                     && !var38.equals(var2)
                     && !Code.check_nhom3(var38.cName)
                     && !ListKO.contains(var38.cName)
                     && checkKCPK(var38, var2)) {
                     vect_player.addElement(var38);
                  }
               }
            } else {
               for (int var6 = 0; var6 < GameScr.vCharInMap.size() && vect_player.size() < var3.maxFight; var6++) {
                  Char var7;
                  if ((var7 = (Char)GameScr.vCharInMap.elementAt(var6)).cHP > 0
                     && var7.statusMe != 14
                     && var7.statusMe != 5
                     && var7.statusMe != 15
                     && !var7.equals(var1)
                     && (
                        var7.cTypePk == 3
                           || var1.cTypePk == 3
                           || var7.cTypePk == 1 && var1.cTypePk == 1
                           || var1.dc >= 0 && var1.dc == var7.idChar
                           || var1.db >= 0 && var1.db == var7.idChar
                     )
                     && !Code.check_nhom3(var7.cName)
                     && !ListKO.contains(var7.cName)
                     && checkKCPK(var7)) {
                     vect_player.addElement(var7);
                  }
               }

               for (int var30 = 0; var30 < GameScr.vCharInMap.size() && vect_player.size() < var3.maxFight; var30++) {
                  Char var36;
                  if ((var36 = (Char)GameScr.vCharInMap.elementAt(var30)).cHP > 0
                     && var36.statusMe != 14
                     && var36.statusMe != 5
                     && var36.statusMe != 15
                     && !var36.equals(var2)
                     && !Code.check_nhom3(var36.cName)
                     && !ListKO.contains(var36.cName)
                     && checkKCPK(var36, var2)) {
                     vect_player.addElement(var36);
                  }
               }
            }

            if (vect_player.size() > 0 && System.currentTimeMillis() - var3.lastTimeUseThisSkill >= var3.coolDown) {
               Service.gI().selectSkill(var3.template.id);
               Service.gI().sendPlayerAttack(new MyVector(), vect_player, 2);
               var3.lastTimeUseThisSkill = System.currentTimeMillis();
               var3.l = true;
               if (!Code.dongbang_skill) {
                  var1.setAutoSkillPaint(GameScr.aa[var3.template.id], 0);
               }
            }
         }
      }
   }

   protected abstract void auto();

   @Override
   public abstract String toString();
}
