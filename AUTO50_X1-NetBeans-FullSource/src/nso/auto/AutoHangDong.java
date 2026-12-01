package nso.auto;

import java.util.Calendar;
import java.util.TimeZone;
import nso.model.Char;
import nso.net.Relogin;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.MyVector;
import nso.world.ItemMap;
import nso.world.Mob;
import nso.world.TileMap;

public class AutoHangDong extends Auto {
   private static final long NON9X_TARGET_FRESH_MS = 15000L;
   private static final long NON9X_RESUME_TTL_MS = 45000L;
   private static final int NON9X_RESUME_RADIUS_X = 180;
   private static final int NON9X_RESUME_RADIUS_Y = 100;
   private long p;
   public static boolean xongmap1;
   public static boolean xongmap2;
   public static boolean xongmap3;
   public static boolean yenmap1;
   public static boolean yenmap2;
   public static boolean yenmap3;
   public static boolean lan1;
   public static boolean lan2;
   public static boolean dung_lb;
   private int non9xTargetMap = -1;
   private int non9xTargetKhu = -1;
   private int non9xTargetX;
   private int non9xTargetY;
   private int non9xTargetS = -1;
   private boolean non9xTargetBoss;
   private long non9xTargetAt;
   private long non9xResumeSavedAt;
   private boolean non9xResumePending;
   private boolean non9xDeathSeen;
   private static final int[] HD_LEVEL_MIN = new int[]{30, 40, 50, 60, 70, 90};
   private static final int[] HD_LEVEL_MAX = new int[]{39, 49, 59, 69, 89, Integer.MAX_VALUE};
   private static final int[] HD_MAP = new int[]{91, 94, 105, 114, 125, 157};
   private static final String[] HD_NAME = new String[]{"35", "45", "55", "65", "75", "95"};

   private static int hangDongIndex() {
      int var0 = Char.getMyChar().cLevel;

      for (int var1 = 0; var1 < HD_LEVEL_MIN.length; var1++) {
         if (var0 >= HD_LEVEL_MIN[var1] && var0 <= HD_LEVEL_MAX[var1]) {
            return var1;
         }
      }

      return -1;
   }

   public static int map() {
      int var0 = hangDongIndex();
      return var0 < 0 ? -1 : HD_MAP[var0];
   }

   public static int gettime(int var0) {
      Calendar var1 = Calendar.getInstance();
      var1.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
      return var1.get(var0);
   }

   public static String name() {
      int var0 = hangDongIndex();
      return var0 < 0 ? "" : HD_NAME[var0];
   }

   public void start() {
      super.reset();
      this.map_auto = map();
      this.isPhoban = TileMap.isPhuBan(map());
      this.khu_auto = -2;
      xongmap1 = false;
      xongmap2 = false;
      xongmap3 = false;
      yenmap1 = false;
      yenmap2 = false;
      yenmap3 = false;
      if (dung_lb) {
         dung_lb = false;
      }

      this.resetNon9xResumeState();
   }

   private boolean isNon9xHang() {
      return map() != 157;
   }

   void rememberNon9xCaveTarget(Mob var1) {
      if (this.isNon9xHang()
         && !this.non9xResumePending
         && var1 != null
         && var1.hp > 0
         && var1.status != 0
         && var1.status != 1
         && TileMap.isPhuBan(TileMap.mapID)) {
         this.non9xTargetMap = TileMap.mapID;
         this.non9xTargetKhu = TileMap.zoneID;
         this.non9xTargetX = var1.x1;
         this.non9xTargetY = var1.y1;
         this.non9xTargetS = var1.s;
         this.non9xTargetBoss = var1.isBoss;
         this.non9xTargetAt = System.currentTimeMillis();
      }
   }

   private void markNon9xResumeOnDeath() {
      if (!this.non9xDeathSeen) {
         this.non9xDeathSeen = true;
         long var1 = System.currentTimeMillis();
         if (this.isNon9xHang()
            && TileMap.isPhuBan(TileMap.mapID)
            && this.non9xTargetAt > 0L
            && var1 - this.non9xTargetAt <= 15000L
            && this.non9xTargetMap == TileMap.mapID
            && this.non9xTargetKhu == TileMap.zoneID) {
            this.non9xResumePending = true;
            this.non9xResumeSavedAt = var1;
            System.out
               .println(
                  "[HD-RESUME] SAVE map="
                     + this.non9xTargetMap
                     + " khu="
                     + this.non9xTargetKhu
                     + " xy=("
                     + this.non9xTargetX
                     + ","
                     + this.non9xTargetY
                     + ") s="
                     + this.non9xTargetS
                     + " boss="
                     + this.non9xTargetBoss
               );
         }
      }
   }

   void captureNon9xResumeBeforeMapReset(int var1, int var2) {
      Char var3 = Char.getMyChar();
      if (this.isNon9xHang() && var3 != null && check_dead(var3) && var1 != TileMap.mapID) {
         this.markNon9xResumeOnDeath();
      }
   }

   private Mob findNon9xResumeTarget() {
      if (this.isNon9xHang() && this.non9xResumePending) {
         long var1 = System.currentTimeMillis();
         if (var1 - this.non9xResumeSavedAt > 45000L) {
            this.clearNon9xResume("qua-han");
            return null;
         } else if (TileMap.mapID == this.non9xTargetMap && TileMap.zoneID == this.non9xTargetKhu) {
            if (GameScr.vMob.size() == 0) {
               return null;
            } else {
               Mob var3 = null;
               int var4 = -1;

               for (int var5 = 0; var5 < GameScr.vMob.size(); var5++) {
                  Mob var6 = (Mob)GameScr.vMob.elementAt(var5);
                  if (var6 != null
                     && var6.hp > 0
                     && var6.status != 0
                     && var6.status != 1
                     && var6.isBoss == this.non9xTargetBoss
                     && var6.s == this.non9xTargetS
                     && (this.non9xTargetBoss || !KichYen.checkMob(var6))) {
                     int var7 = Math.abs(var6.x1 - this.non9xTargetX);
                     int var8 = Math.abs(var6.y1 - this.non9xTargetY);
                     if (var7 <= 180 && var8 <= 100) {
                        int var9 = var7 > var8 ? var7 : var8;
                        if (var3 == null || var9 < var4) {
                           var3 = var6;
                           var4 = var9;
                        }
                     }
                  }
               }

               if (var3 == null) {
                  System.out
                     .println(
                        "[HD-RESUME] MISS map="
                           + TileMap.mapID
                           + " khu="
                           + TileMap.zoneID
                           + " xy=("
                           + this.non9xTargetX
                           + ","
                           + this.non9xTargetY
                           + ") s="
                           + this.non9xTargetS
                     );
                  this.clearNon9xResume("quai-cu-khong-con");
                  return null;
               } else {
                  System.out
                     .println(
                        "[HD-RESUME] HIT map="
                           + TileMap.mapID
                           + " khu="
                           + TileMap.zoneID
                           + " target=M"
                           + var3.m
                           + "/S"
                           + var3.s
                           + " at=("
                           + var3.x1
                           + ","
                           + var3.y1
                           + ")"
                     );
                  return var3;
               }
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private void finishNon9xResume() {
      if (this.non9xResumePending) {
         this.non9xResumePending = false;
         this.non9xResumeSavedAt = 0L;
         System.out.println("[HD-RESUME] CLEAR reason=da-gui-don-danh");
      }
   }

   private void clearNon9xResume(String var1) {
      if (this.non9xResumePending) {
         System.out.println("[HD-RESUME] CLEAR reason=" + var1);
      }

      this.resetNon9xResumeState();
   }

   private void resetNon9xResumeState() {
      this.non9xTargetMap = -1;
      this.non9xTargetKhu = -1;
      this.non9xTargetX = 0;
      this.non9xTargetY = 0;
      this.non9xTargetS = -1;
      this.non9xTargetBoss = false;
      this.non9xTargetAt = 0L;
      this.non9xResumeSavedAt = 0L;
      this.non9xResumePending = false;
      this.non9xDeathSeen = false;
   }

   @Override
   protected void auto() {
      if (check_dead(Char.getMyChar())) {
         this.markNon9xResumeOnDeath();
         hoisinh(false);
      } else {
         this.non9xDeathSeen = false;
         if (GameScr.vParty.size() > 1) {
            Service.gI().outParty();
         }

         if (map() == 157) {
            this.hang9x();
         } else {
            if (TileMap.mapID == this.map_auto) {
               int var1 = this.mobTypeMask(Char.quaithuong, Char.quaitinhanh, Char.quaithulinh);
               Mob var2 = this.findNon9xResumeTarget();
               if (var2 != null) {
                  long var3 = this.lastMobAttackAt();
                  this.attack(-1, var1, var2);
                  if (this.lastMobAttackAt() > var3) {
                     this.finishNon9xResume();
                  }

                  return;
               }

               this.attack(-1, var1);
               return;
            }

            this.remap(this.map_auto, this.khu_auto, -1, -1);
         }
      }
   }

   private void hang9x() {
      int var1 = gettime(11);
      int var2 = gettime(12);
      if ((TileMap.mapID == 157 || TileMap.mapID == 158 || TileMap.mapID == 159)
         && Char.dx == 0
         && (xongmap1 || xongmap2 || xongmap3 || yenmap1 || yenmap2 || yenmap3)) {
         xongmap1 = false;
         xongmap2 = false;
         xongmap3 = false;
         yenmap1 = false;
         yenmap2 = false;
         yenmap3 = false;
         this.map_auto = 157;
      }

      if (!xongmap1 && !xongmap2 && !xongmap3) {
         if (TileMap.mapID == 157) {
            if (!phongdz1() && yenmap1) {
               xongmap1 = true;
               AutoUtil.sleep(250L);
               return;
            }

            if (!yenmap1 && !phongdz1()) {
               this.attack(199, -1);
               return;
            }

            if (phongdz1()) {
               yenmap1 = true;
               phongdz();
               return;
            }
         } else {
            this.remap(157, -2, -1, -1);
         }
      } else if (xongmap1 && !xongmap2 && !xongmap3) {
         if (TileMap.mapID == 158) {
            if (!phongdz1() && yenmap2) {
               xongmap2 = true;
               AutoUtil.sleep(250L);
               return;
            }

            if (!yenmap2 && !phongdz1()) {
               this.attack(200, -1);
               return;
            }

            if (phongdz1()) {
               yenmap2 = true;
               phongdz();
               return;
            }
         } else {
            this.remap(158, -2, -1, -1);
         }
      } else if (xongmap1 && xongmap2 && !xongmap3) {
         if (TileMap.mapID == 159) {
            if (yenmap3 && !phongdz1()) {
               xongmap3 = true;
               AutoUtil.sleep(250L);
               return;
            }

            if (!yenmap3 && !phongdz1()) {
               if (var1 == MenuHangDong.gio_hd || var1 == MenuHangDong.gio_hd + 1 && var2 < MenuHangDong.phut_hd) {
                  if (Char.dx < 61) {
                     this.attack(198, -1);
                     return;
                  }

                  if (System.currentTimeMillis() - this.p >= 30000L) {
                     Code.popup_chat("Xong 3 boss!!");
                     this.p = System.currentTimeMillis();
                     lan1();
                     lan2();
                  }
               } else {
                  this.attack(198, -1);
               }
            }

            if (phongdz1()) {
               yenmap3 = true;
               phongdz();
               return;
            }
         } else {
            this.remap(159, -2, -1, -1);
         }
      } else if (xongmap1 && xongmap2 && xongmap3) {
         if (TileMap.mapID != 157 && TileMap.mapID != 158 && TileMap.mapID != 159) {
            this.remap(157, -2, -1, -1);
            return;
         }

         if (System.currentTimeMillis() - this.p >= 30000L) {
            Code.popup_chat("Xong 3 boss");
            this.p = System.currentTimeMillis();
            lan1();
            lan2();
         }
      }
   }

   public static void lan1() {
      int var0 = gettime(11);
      int var1 = gettime(12);
      if (lan1 && !lan2 && var0 == MenuHangDong.gio_hd + 1 && var1 == 1) {
         MyVector var2 = new MyVector();
         var2.addElement(Char.getMyChar());
         Service.gI().sendPlayerAttack(new MyVector(), var2, 2);
         lan1 = false;
         Code.remode();
         Code.requestGroupTansatSync();
      }
   }

   public static void lan2() {
      if (lan2 && !lan1) {
         Code.remode();
         AutoUtil.sleep(1000L);
         Relogin.onDisconnect();
         lan2 = false;
      }
   }

   public static boolean phongdz1() {
      for (int var0 = 0; var0 < GameScr.vItemMap.size(); var0++) {
         if (((ItemMap)GameScr.vItemMap.elementAt(var0)).template.type == 19) {
            return true;
         }
      }

      return false;
   }

   public static void phongdz() {
      int var0 = 115;
      ItemMap var1 = null;
      Char var2 = Char.getMyChar();

      for (int var3 = 0; var3 < GameScr.vItemMap.size(); var3++) {
         ItemMap var4 = (ItemMap)GameScr.vItemMap.elementAt(var3);
         int var5 = distance(var2.cx1, var2.cy1, var4.xEnd, var4.yEnd);
         if ((var0 == -1 || var5 < var0)
            && (Code.check_nhatdo(var4.template) || var2.nClass.a == 1 && var4.template.id == 218)
            && (Code.solg_hanhtrang() > 2 || var4.template.type == 19 || var4.template.isUpToUp && Code.check_item(var4.template.id))) {
            var0 = var5;
            var1 = var4;
         }
      }

      if (var1 != null) {
         Service.gI().pickItem(var1.itemMapID);
      }
   }

   public static int distance(int var0, int var1, int var2, int var3) {
      int var4 = (var0 - var2) * (var0 - var2) + (var1 - var3) * (var1 - var3);
      if (var4 <= 0) {
         return 0;
      } else {
         int var5 = (var4 + 1) / 2;

         int var6;
         do {
            var6 = var5;
            var5 = var5 / 2 + var4 / (var5 << 1);
         } while (Math.abs(var6 - var5) > 1);

         return var5;
      }
   }

   @Override
   public String toString() {
      return "Auto hang động " + name();
   }
}
