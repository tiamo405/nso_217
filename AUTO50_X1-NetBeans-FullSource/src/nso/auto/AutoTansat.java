package nso.auto;

import nso.model.Char;
import nso.protocol.Service;
import nso.world.Mob;
import nso.world.TileMap;

public class AutoTansat extends Auto {
   public int id;
   private static final long RESUME_CHECKPOINT_TTL_MS = 45000L;
   private static final long RESUME_TARGET_FRESH_MS = 15000L;
   private static final int RESUME_RADIUS_X = 180;
   private static final int RESUME_RADIUS_Y = 100;
   private boolean resumeDeathSeen;
   private boolean resumePending;
   private int resumeMap = -1;
   private int resumeKhu = -1;
   private int resumeX;
   private int resumeY;
   private int resumeFocusM = Integer.MIN_VALUE;
   private int resumeFocusS = -1;
   private long resumeSavedAt;
   private long resumeProbeAt;
   private int lastFarmTargetMap = -1;
   private int lastFarmTargetKhu = -1;
   private int lastFarmTargetX;
   private int lastFarmTargetY;
   private int lastFarmTargetM = Integer.MIN_VALUE;
   private int lastFarmTargetS = -1;
   private long lastFarmTargetAt;

   public void run(int var1, int var2, int var3) {
      super.reset();
      this.map_auto = var2;
      this.khu_auto = var3;
      this.id = var1;
      this.isPhoban = TileMap.isPhuBan(var2);
      this.clearResumeCheckpoint("new-session");
      this.resumeDeathSeen = false;
      this.lastFarmTargetMap = -1;
      this.lastFarmTargetKhu = -1;
      this.lastFarmTargetM = Integer.MIN_VALUE;
      this.lastFarmTargetS = -1;
      this.lastFarmTargetAt = 0L;
   }

   private void clearResumeCheckpoint(String var1) {
      if (this.resumePending) {
         System.out
            .println(
               "[RESUME] CLEAR reason="
                  + var1
                  + " map="
                  + this.resumeMap
                  + " khu="
                  + this.resumeKhu
                  + " xy=("
                  + this.resumeX
                  + ","
                  + this.resumeY
                  + ") age="
                  + (System.currentTimeMillis() - this.resumeSavedAt)
            );
      }

      this.resumePending = false;
      this.resumeMap = -1;
      this.resumeKhu = -1;
      this.resumeFocusM = Integer.MIN_VALUE;
      this.resumeFocusS = -1;
      this.resumeSavedAt = 0L;
      this.resumeProbeAt = 0L;
   }

   void rememberFarmTarget(Mob var1) {
      if (var1 != null && var1.hp > 0 && var1.status != 0 && var1.status != 1 && !this.dangTheoTruong()) {
         this.lastFarmTargetMap = TileMap.mapID;
         this.lastFarmTargetKhu = TileMap.zoneID;
         this.lastFarmTargetX = var1.x1;
         this.lastFarmTargetY = var1.y1;
         this.lastFarmTargetM = var1.m;
         this.lastFarmTargetS = var1.s;
         this.lastFarmTargetAt = System.currentTimeMillis();
      }
   }

   public static void onServerMapReset(int var0, int var1) {
      try {
         Auto var2 = Code.mode;
         if (var2 instanceof AutoHangDong) {
            ((AutoHangDong)var2).captureNon9xResumeBeforeMapReset(var0, var1);
         } else if (var2 instanceof AutoTansat) {
            ((AutoTansat)var2).saveResumeCheckpointBeforeMapReset(var0, var1);
         }
      } catch (Throwable var3) {
         System.out.println("[RESUME] MAP_RESET_ERROR " + var3.getClass().getName());
      }
   }

   private void saveResumeCheckpointBeforeMapReset(int var1, int var2) {
      int var3 = this.mucMap();
      int var4 = this.mucKhu();
      boolean var5 = TileMap.mapID == var3 && (var4 < 0 || TileMap.zoneID == var4) && var1 != TileMap.mapID;
      if (var5) {
         this.saveResumeCheckpoint("server-map-reset");
      }
   }

   private void saveResumeCheckpoint(String var1) {
      long var2 = System.currentTimeMillis();
      int var4 = this.mucMap();
      int var5 = this.mucKhu();
      long var6 = this.lastFarmTargetAt > 0L ? var2 - this.lastFarmTargetAt : -1L;
      boolean var8 = var6 >= 0L && var6 <= 15000L && this.lastFarmTargetMap == var4 && (var5 < 0 || this.lastFarmTargetKhu == var5);
      boolean var9 = TileMap.mapID == var4 && (var5 < 0 || TileMap.zoneID == var5);
      if (this.dangTheoTruong()) {
         this.clearResumeCheckpoint("member-follow");
      } else if (!var8 && !var9) {
         this.clearResumeCheckpoint("khong-co-bai-cu-de-quay-lai");
      } else {
         Char var10 = Char.getMyChar();
         Mob var11 = var10.mobFocus;
         this.resumeMap = var8 ? this.lastFarmTargetMap : TileMap.mapID;
         this.resumeKhu = var8 ? this.lastFarmTargetKhu : TileMap.zoneID;
         this.resumeX = var8 ? this.lastFarmTargetX : var10.cx1;
         this.resumeY = var8 ? this.lastFarmTargetY : var10.cy1;
         this.resumeFocusM = Integer.MIN_VALUE;
         this.resumeFocusS = -1;
         if (var8) {
            this.resumeFocusM = this.lastFarmTargetM;
            this.resumeFocusS = this.lastFarmTargetS;
         } else if (var11 != null && var11.hp > 0 && var11.status != 0 && var11.status != 1) {
            this.resumeX = var11.x1;
            this.resumeY = var11.y1;
            this.resumeFocusM = var11.m;
            this.resumeFocusS = var11.s;
         }

         this.resumeSavedAt = var2;
         this.resumeProbeAt = 0L;
         this.resumePending = true;
         System.out
            .println("[RESUME] SAVE trigger=" + var1 + " map=" + this.resumeMap + " khu=" + this.resumeKhu + " xy=(" + this.resumeX + "," + this.resumeY + ")");
      }
   }

   private void saveResumeCheckpointOnDeath() {
      if (!this.resumeDeathSeen) {
         this.resumeDeathSeen = true;
         this.saveResumeCheckpoint("auto-thay-chet");
      }
   }

   private Mob takeResumeCheckpointTarget(int var1) {
      if (!this.resumePending) {
         return null;
      } else if (this.dangTheoTruong()) {
         this.clearResumeCheckpoint("member-follow-truong");
         return null;
      } else {
         long var2 = System.currentTimeMillis();
         if (var2 - this.resumeSavedAt > 45000L) {
            this.clearResumeCheckpoint("qua-han");
            return null;
         } else if (TileMap.mapID == this.resumeMap && TileMap.zoneID == this.resumeKhu) {
            if (this.resumeProbeAt == 0L) {
               this.resumeProbeAt = var2;
               System.out.println("[RESUME] ARRIVED map=" + TileMap.mapID + " khu=" + TileMap.zoneID);
            }

            Mob var4 = this.getMobNearCheckpoint(this.resumeX, this.resumeY, this.id, var1, 180, 100);
            if (var4 == null) {
               System.out.println("[RESUME] MISS map=" + TileMap.mapID + " khu=" + TileMap.zoneID + " xy=(" + this.resumeX + "," + this.resumeY + ")");
               this.clearResumeCheckpoint("khong-con-quai-gan-bai");
               return null;
            } else {
               System.out
                  .println(
                     "[RESUME] HIT map="
                        + TileMap.mapID
                        + " khu="
                        + TileMap.zoneID
                        + " target=M"
                        + var4.m
                        + "/S"
                        + var4.s
                        + " at=("
                        + var4.x1
                        + ","
                        + var4.y1
                        + ")"
                  );
               this.clearResumeCheckpoint("uu-tien-quai-bai-cu");
               return var4;
            }
         } else {
            return null;
         }
      }
   }

   @Override
   protected void auto() {
      Char var1 = Char.getMyChar();
      if (check_dead(var1)) {
         this.saveResumeCheckpointOnDeath();
         if (Char.remap) {
            hoisinh(true);
         }
      } else {
         this.resumeDeathSeen = false;
         if (MenuHangDong.autohd) {
            if (AutoHangDong.gettime(11) == MenuHangDong.gio_hd && AutoHangDong.gettime(12) == MenuHangDong.phut_hd) {
               if (AutoHangDong.map() == 157) {
                  AutoHangDong.lan1 = true;
                  AutoHangDong.lan2 = false;
               }

               Code.aDong.start();
               Code.addmode(Code.aDong);
               return;
            }

            if (AutoHangDong.gettime(11) == MenuHangDong.gio_hd + 1 && AutoHangDong.gettime(12) == MenuHangDong.phut_hd && AutoHangDong.map() == 157) {
               AutoHangDong.lan1 = false;
               AutoHangDong.lan2 = true;
               Code.aDong.start();
               Code.addmode(Code.aDong);
               return;
            }

            if (MenuHangDong.autohd_lbhd) {
               if (AutoHangDong.dung_lb) {
                  Code.aDong.start();
                  Code.addmode(Code.aDong);
                  return;
               }

               if (AutoHangDong.gettime(11) == MenuHangDong.gio_hd_lbhd
                  && AutoHangDong.gettime(12) == MenuHangDong.phut_hd_lbhd
                  && Code.check_item(280)
                  && !AutoHangDong.dung_lb) {
                  Service.gI().useItem(Code.get_item(280).indexUI);
                  AutoUtil.sleep(200L);
               }
            }
         }

         ItemFilterEngine.tickTansatPhase();
         if (ItemFilterEngine.tryReturnToSell()) {
            return;
         }

         int var2 = this.mucMap();
         int var3 = this.mucKhu();
         boolean var4 = var3 >= 0 && var3 != TileMap.zoneID && !zoneCdReady();
         if (var2 == TileMap.mapID && (var3 == TileMap.zoneID || var4)) {
            if (Char.luyen_da && Code.check_solg_da() && Code.solg_hanhtrang() <= 5 && !TileMap.isLangCo(TileMap.mapID)) {
               Auto.tusat_vdmq();
               return;
            }

            if (Code.isApk && CharCanPK() != null) {
               Char.getMyChar().charFocus = CharCanPK();
               this.akn(-1);
               return;
            }

            Mob var5 = this.mobTruong();
            if (var5 != null && KichYen.checkMob(var5)) {
               var5 = null;
            }

            int var6 = this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh);
            Object var7 = null;
            if (var5 == null && this.resumePending) {
               Mob var8 = this.getSanTaTlPriorityMob(this.id, var6);
               if (var8 != null) {
                  var5 = var8;
                  this.get_mob_focus(var8);
               } else {
                  var7 = this.takeResumeCheckpointTarget(var6);
                  if (var7 != null) {
                     this.get_mob_focus((Mob)var7);
                     var5 = (Mob)var7;
                  }
               }
            }

            this.attack(this.id, var6, var5);
            this.nhatdo(-1);
            return;
         }

         this.remap(var2, var3, this.mucX(), this.mucY());
      }
   }

   @Override
   public String toString() {
      String var1 = this.danh_nhom ? "Tàn sát nhóm" : "Tàn sát";
      return this.id > 0 && this.id < Mob.b.length ? var1 + " " + Mob.b[this.id].g : var1;
   }
}
