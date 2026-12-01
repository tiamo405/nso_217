package nso.auto;

import nso.model.Char;
import nso.model.Party;
import nso.model.Skill;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.Log;
import nso.util.Res;
import nso.world.TileMap;

public final class AutoBuff extends Auto {
   private boolean isBuff;
   private boolean isHoiSinh;
   private int targetMode = 0;
   private String targetName = null;
   private long x = 0L;
   private static String logTargetName;
   private static String logSkipReason;
   private static long logSkipAt;

   public final void setup(int var1, int var2, boolean var3, boolean var4) {
      this.setup(var1, var2, var3, var4, 0, null);
   }

   public final void setup(int var1, int var2, boolean var3, boolean var4, int var5, String var6) {
      super.reset();
      super.map_auto = var1;
      super.khu_auto = var2;
      super.isPhoban = TileMap.isPhuBan(var1);
      this.isBuff = var3;
      this.isHoiSinh = var4;
      this.targetMode = var5 == 1 ? 1 : 0;
      this.targetName = this.targetMode == 1 && var6 != null ? var6 : null;
      this.danh_nhom = true;
   }

   public boolean notLeader() {
      if (this.danh_nhom && GameScr.vParty.size() != 0) {
         Party var1 = (Party)GameScr.vParty.firstElement();
         return var1 != null && var1.a != Char.getMyChar().idChar;
      } else {
         return false;
      }
   }

   private Char resolveBuffTarget() {
      if (this.targetMode == 0) {
         if (GameScr.vParty.size() == 0) {
            return null;
         } else {
            Party var4 = (Party)GameScr.vParty.firstElement();
            return var4 != null ? var4.f : null;
         }
      } else if (this.targetName != null && this.targetName.length() != 0) {
         Char var1 = AutoUtil.charInMap(this.targetName);
         if (var1 != null) {
            return var1;
         } else {
            for (int var2 = 0; var2 < GameScr.vParty.size(); var2++) {
               Party var3 = (Party)GameScr.vParty.elementAt(var2);
               if (var3 != null && var3.f != null && var3.f.cName != null && var3.f.cName.equals(this.targetName)) {
                  return var3.f;
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   boolean biGoiDoiKhu() {
      return this.mucMap() != TileMap.mapID || !this.mucPhoban() && this.mucKhu() != TileMap.zoneID;
   }

   private boolean choTruKhiBiGoi(long var1) {
      long var3 = System.currentTimeMillis() + var1;

      while (!this.biGoiDoiKhu()) {
         long var5 = var3 - System.currentTimeMillis();
         if (var5 <= 0L) {
            return false;
         }

         AutoUtil.sleep(Math.min(50L, var5));
      }

      return true;
   }

   @Override
   public final void auto() {
      Char var1 = Char.getMyChar();
      if (var1 != null && var1.nClass != null) {
         if (Auto.check_dead(var1)) {
            Auto.hoisinh(true);
         } else if (this.biGoiDoiKhu()) {
            this.remap(this.mucMap(), this.mucKhu(), -1, -1);
         } else {
            Code.gkn();
            Char var2 = var1;
            if (this.isHoiSinh && GameScr.vParty.size() > 1 && var1.nClass.a == 6) {
               for (int var5 = 0; var5 < var2.vSkill.size(); var5++) {
                  Skill var6;
                  if ((var6 = (Skill)var2.vSkill.elementAt(var5)) != null && var6.template != null && var6.template.type == 4) {
                     if (System.currentTimeMillis() - this.x > 3000L) {
                        for (int var7 = 0; var7 < GameScr.vParty.size(); var7++) {
                           Party var8;
                           if ((var8 = (Party)GameScr.vParty.elementAt(var7)) != null && var8.a != var2.idChar && var8.f != null && var8.f.cHP <= 0) {
                              int var3 = var2.cx1;
                              int var4 = var2.cy1;
                              Char var9 = var8.f;
                              Char.move(var8.f.cx1, var9.cy1);
                              AutoUtil.sleep(500L);
                              if (Auto.check_dead(var9)) {
                                 this.x = System.currentTimeMillis();
                                 Service.gI().buffLive(var8.a);
                                 if (Log.BUFF) {
                                    Log.buff(
                                       "HOI SINH "
                                          + var8.d
                                          + "#"
                                          + var8.a
                                          + " tai ("
                                          + var9.cx1
                                          + ","
                                          + var9.cy1
                                          + ") | quat se ve ("
                                          + var3
                                          + ","
                                          + var4
                                          + ")"
                                    );
                                 }

                                 var6.lastTimeUseThisSkill = System.currentTimeMillis();
                                 var6.l = true;
                                 var2.setAutoSkillPaint(GameScr.aa[var6.template.id], 0);
                                 AutoUtil.sleep(1000L);
                              }

                              Char.move(var3, var4);
                              return;
                           }
                        }
                     }
                     break;
                  }
               }
            }

            Char var37 = this.resolveBuffTarget();
            logTargetName = var37 != null ? var37.cName : this.targetName;
            boolean var38 = this.targetMode == 1 ? var37 != null : this.notLeader() && var37 != null;
            if (this.isBuff && var38 && var2.nClass.a == 6) {
               for (int var35 = 0; var35 < var2.vSkill.size(); var35++) {
                  Skill var36;
                  if ((var36 = (Skill)var2.vSkill.elementAt(var35)) != null
                     && var36.template != null
                     && !var36.isCooldown()
                     && var36.template.type == 2
                     && (var36.template.id < 67 || var36.template.id > 72)) {
                     int var33 = var2.cx1;
                     int var34 = var2.cy1;
                     int var39 = var37.ed;
                     int var10 = var37.ee;
                     if (var39 == 0 && var10 == 0) {
                        var39 = var37.cx1;
                        var10 = var37.cy1;
                     }

                     long var11 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff(
                           "[BTRACE] BEGIN skill="
                              + var36.template.id
                              + " cd="
                              + var36.coolDown
                              + " selfHome=("
                              + var33
                              + ","
                              + var34
                              + ") targetVisual=("
                              + var37.cx1
                              + ","
                              + var37.cy1
                              + ") targetPacket=("
                              + var37.ed
                              + ","
                              + var37.ee
                              + ") moveRequest=("
                              + var39
                              + ","
                              + var10
                              + ") targetEffects="
                              + var37.by.size()
                        );
                     }

                     if (Log.BUFF) {
                        Log.buff(
                           "CAST bat dau | skill="
                              + var36.template.id
                              + " \""
                              + var36.template.b
                              + "\" cd="
                              + var36.coolDown
                              + "ms | muc tieu "
                              + var37.cName
                              + "#"
                              + var37.idChar
                              + " tai ("
                              + var37.cx1
                              + ","
                              + var37.cy1
                              + ") neo packet ("
                              + var39
                              + ","
                              + var10
                              + ") | quat tai ("
                              + var33
                              + ","
                              + var34
                              + ") cach "
                              + Res.distance(var33, var34, var37.cx1, var37.cy1)
                              + "px | "
                              + Log.where()
                        );
                     }

                     if (Log.BUFF) {
                        Log.buff("  hieu ung muc tieu TRUOC cast: " + Log.effects(var37));
                     }

                     Log.beginBuffMoveTrace(
                        "TO_LEADER_1 skill="
                           + var36.template.id
                           + " home=("
                           + var33
                           + ","
                           + var34
                           + ") target.visual=("
                           + var37.cx1
                           + ","
                           + var37.cy1
                           + ") target.server=("
                           + var37.ed
                           + ","
                           + var37.ee
                           + ") anchor=("
                           + var39
                           + ","
                           + var10
                           + ")"
                     );
                     if (Log.BUFF) {
                        Log.buff("[BTRACE] MOVE_BEGIN phase=TO1 request=(" + var39 + "," + var10 + ")");
                     }

                     Char.move(var39, var10);
                     Log.endBuffMoveTrace();
                     long var13 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff(
                           "[BTRACE] MOVE_END phase=TO1 elapsed="
                              + (var13 - var11)
                              + " self=("
                              + var2.cx1
                              + ","
                              + var2.cy1
                              + ") targetVisual=("
                              + var37.cx1
                              + ","
                              + var37.cy1
                              + ") targetPacket=("
                              + var37.ed
                              + ","
                              + var37.ee
                              + ") targetEffects="
                              + var37.by.size()
                        );
                     }

                     if (Log.BUFF) {
                        Log.buff(
                           "  bay toi mat "
                              + (var13 - var11)
                              + "ms -> quat ("
                              + var2.cx1
                              + ","
                              + var2.cy1
                              + ") cach muc tieu "
                              + Res.distance(var2.cx1, var2.cy1, var39, var10)
                              + "px den neo packet"
                        );
                     }

                     if (this.choTruKhiBiGoi(200L)) {
                        if (Log.BUFF) {
                           Log.buff("BI GOI DOI KHU -> bo cast, khong ve cho cu");
                        }

                        return;
                     }

                     long var15 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff("[BTRACE] WAIT_END phase=BETWEEN_MOVES requested=200 actual=" + (var15 - var13));
                     }

                     var39 = var37.ed;
                     var10 = var37.ee;
                     if (var39 == 0 && var10 == 0) {
                        var39 = var37.cx1;
                        var10 = var37.cy1;
                     }

                     Log.beginBuffMoveTrace(
                        "TO_LEADER_2 skill="
                           + var36.template.id
                           + " target.visual=("
                           + var37.cx1
                           + ","
                           + var37.cy1
                           + ") target.server=("
                           + var37.ed
                           + ","
                           + var37.ee
                           + ") anchor=("
                           + var39
                           + ","
                           + var10
                           + ")"
                     );
                     long var17 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff(
                           "[BTRACE] MOVE_BEGIN phase=TO2 request=("
                              + var39
                              + ","
                              + var10
                              + ") targetVisual=("
                              + var37.cx1
                              + ","
                              + var37.cy1
                              + ") targetPacket=("
                              + var37.ed
                              + ","
                              + var37.ee
                              + ")"
                        );
                     }

                     Char.move(var39, var10);
                     Log.endBuffMoveTrace();
                     long var19 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff(
                           "[BTRACE] MOVE_END phase=TO2 elapsed="
                              + (var19 - var17)
                              + " self=("
                              + var2.cx1
                              + ","
                              + var2.cy1
                              + ") targetVisual=("
                              + var37.cx1
                              + ","
                              + var37.cy1
                              + ") targetPacket=("
                              + var37.ed
                              + ","
                              + var37.ee
                              + ") targetEffects="
                              + var37.by.size()
                        );
                     }

                     if (Log.BUFF) {
                        Log.buff(
                           "  cho 200ms + bay lai mat "
                              + (System.currentTimeMillis() - var13)
                              + "ms -> quat ("
                              + var2.cx1
                              + ","
                              + var2.cy1
                              + ") neo packet ("
                              + var39
                              + ","
                              + var10
                              + ") cach "
                              + Res.distance(var2.cx1, var2.cy1, var39, var10)
                              + "px"
                        );
                     }

                     long var21 = System.currentTimeMillis();
                     Service.gI().selectSkill(var36.template.id);
                     long var23 = System.currentTimeMillis();
                     Service.gI().sendUseSkillMyBuff();
                     long var25 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff(
                           "[BTRACE] CAST_SEND select41="
                              + (var23 - var21)
                              + " use74AfterSelect="
                              + (var25 - var23)
                              + " self=("
                              + var2.cx1
                              + ","
                              + var2.cy1
                              + ")"
                        );
                     }

                     if (Log.BUFF) {
                        Log.buff(
                           ">>> GUI selectSkill(" + var36.template.id + ") + sendUseSkillMyBuff (packet 74) — doi chieu dong nay voi file buff cua nick truong"
                        );
                     }

                     var36.lastTimeUseThisSkill = System.currentTimeMillis();
                     var36.l = true;
                     var2.setAutoSkillPaint(GameScr.aa[var36.template.id], 0);
                     if (Log.BUFF) {
                        Log.buff("[BTRACE] CAST_STATE cooldownSetAfter=" + (System.currentTimeMillis() - var25) + " paintSet=true");
                     }

                     if (this.choTruKhiBiGoi(1000L)) {
                        if (Log.BUFF) {
                           Log.buff("BI GOI DOI KHU sau cast " + (System.currentTimeMillis() - var25) + "ms -> khong dung de, khong ve cho cu");
                        }

                        return;
                     }

                     long var27 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff(
                           "[BTRACE] WAIT_END phase=POST_CAST requested=1000 actual="
                              + (var27 - var25)
                              + " self=("
                              + var2.cx1
                              + ","
                              + var2.cy1
                              + ") targetVisual=("
                              + var37.cx1
                              + ","
                              + var37.cy1
                              + ") targetPacket=("
                              + var37.ed
                              + ","
                              + var37.ee
                              + ") targetEffects="
                              + var37.by.size()
                        );
                     }

                     if (Log.BUFF) {
                        Log.buff("  sau " + (System.currentTimeMillis() - var25) + "ms tu luc cast | hieu ung muc tieu SAU: " + Log.effects(var37));
                     }

                     Log.beginBuffMoveTrace("RETURN_HOME skill=" + var36.template.id + " home=(" + var33 + "," + var34 + ")");
                     long var29 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff("[BTRACE] MOVE_BEGIN phase=RETURN request=(" + var33 + "," + var34 + ")");
                     }

                     Char.move(var33, var34);
                     Log.endBuffMoveTrace();
                     long var31 = System.currentTimeMillis();
                     if (Log.BUFF) {
                        Log.buff("[BTRACE] MOVE_END phase=RETURN elapsed=" + (var31 - var29) + " self=(" + var2.cx1 + "," + var2.cy1 + ")");
                     }

                     if (Log.BUFF) {
                        Log.buff("[BTRACE] END total=" + (var31 - var11) + " skill=" + var36.template.id);
                     }

                     if (Log.BUFF) {
                        Log.buff("CAST xong | ve cho cu (" + var33 + "," + var34 + ") | tong " + (System.currentTimeMillis() - var11) + "ms");
                     }

                     logSkipReason = null;
                     return;
                  }
               }

               logSkip("het skill buff san sang (loc type=2, bo id 67-72)");
            } else {
               logSkip(
                  !this.isBuff
                     ? "cau hinh dang tat buff"
                     : (
                        var2.nClass.a != 6
                           ? "khong phai class 6 (dao si) - class=" + var2.nClass.a
                           : (
                              var37 == null
                                 ? (this.targetMode == 1 ? "khong thay nick \"" + this.targetName + "\" trong map/nhom" : "nhom rong hoac chua co truong nhom")
                                 : "minh dang la truong nhom nen khong tu buff (che do buff truong nhom)"
                           )
                     )
               );
            }
         }
      }
   }

   public static boolean isWatched(Char var0) {
      if (var0 == null) {
         return false;
      } else {
         try {
            for (int var1 = 0; var1 < GameScr.vParty.size(); var1++) {
               Party var2 = (Party)GameScr.vParty.elementAt(var1);
               if (var2 != null && var2.a == var0.idChar) {
                  return true;
               }
            }

            return logTargetName != null && logTargetName.equals(var0.cName);
         } catch (Throwable var3) {
            return false;
         }
      }
   }

   private static void logSkip(String var0) {
      if (Log.BUFF) {
         long var1 = System.currentTimeMillis();
         if (!var0.equals(logSkipReason) || var1 - logSkipAt >= 10000L) {
            logSkipReason = var0;
            logSkipAt = var1;
            Log.buff("BO LUOT: " + var0 + " | " + Log.where());
         }
      }
   }

   @Override
   public final String toString() {
      if (this.isBuff && this.isHoiSinh) {
         return "Buff HS Xa";
      } else {
         return this.isHoiSinh ? "HSinh Xa" : "Buff Xa";
      }
   }
}
