package nso.ui;

import nso.app.GameCanvas;
import nso.chat.ChatPopup;
import nso.chat.ChatTextField;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.screen.GameScr;
import nso.world.TileMap;

public class mScreen {
   public Command1 a;
   public Command1 b;
   public Command1 c;
   public static int d = mFont.o.getHeight() + 8;
   public static int e = 70 * mGraphics.b;
   public static int f = 22;
   public static int g = -1;
   public static int count = 0;

   public void update() {
      GameCanvas.clearKeyPressed();
      GameCanvas.clearKeyHold();
      if (GameCanvas.currentScreen != null) {
         GameCanvas.currentScreen.checkTimeUseImg();
      }

      GameCanvas.currentScreen = this;
      boolean var1 = true;
      MotherCanvas.a.setFullScreenMode(true);
   }

   public void checkTimeUseImg() {
   }

   public static void checkTimeUseData() {
      if (GameCanvas.g) {
         f = 26;
      } else {
         f = 24;
      }
   }

   public void keyPress(int var1) {
   }

   public void loadSplashScr() {
   }

   public void updateKey() {
      if (GameCanvas.n[5] || getCmdPointerLast(GameCanvas.currentScreen.b)) {
         GameCanvas.n[5] = false;
         g = -1;
         GameCanvas.r = false;
         if (this.b != null) {
            this.b.performAction();
         }
      }

      if (GameCanvas.n[12] || getCmdPointerLast(GameCanvas.currentScreen.a)) {
         GameCanvas.n[12] = false;
         g = -1;
         GameCanvas.r = false;
         if (ChatTextField.update().b) {
            if (ChatTextField.update().d != null) {
               ChatTextField.update().d.performAction();
            }
         } else if (this.a != null) {
            this.a.performAction();
         }
      }

      if (GameCanvas.n[13] || getCmdPointerLast(GameCanvas.currentScreen.c)) {
         GameCanvas.n[13] = false;
         g = -1;
         GameCanvas.r = false;
         if (ChatTextField.update().b) {
            if (ChatTextField.update().e != null) {
               ChatTextField.update().e.performAction();
               return;
            }
         } else if (this.c != null) {
            this.c.performAction();
         }
      }
   }

   public static boolean getCmdPointerLast(Command1 var0) {
      if (var0 == null) {
         return false;
      } else if (var0.f != 0 && var0.g != 0) {
         return var0.isClicked();
      } else {
         if (GameCanvas.aj != null) {
            if (GameCanvas.aj.d != null && GameCanvas.isPointerHoldIn(GameCanvas.aa - e >> 1, GameCanvas.ab - f - 5, e, f + 10)) {
               g = 1;
               if (var0 == GameCanvas.aj.d && GameCanvas.q && GameCanvas.r) {
                  return true;
               }
            }

            if (GameCanvas.aj.c != null && GameCanvas.isPointerHoldIn(0, GameCanvas.ab - f - 5, e, f + 10)) {
               g = 0;
               if (var0 == GameCanvas.aj.c && GameCanvas.q && GameCanvas.r) {
                  return true;
               }
            }

            if (GameCanvas.aj.e != null && GameCanvas.isPointerHoldIn(GameCanvas.aa - e, GameCanvas.ab - f - 5, e, f + 10)) {
               g = 2;
               if ((var0 == GameCanvas.aj.e || var0 == ChatTextField.update().e) && GameCanvas.q && GameCanvas.r) {
                  return true;
               }
            }
         } else {
            if (var0 == GameCanvas.currentScreen.a && GameCanvas.isPointerHoldIn(0, GameCanvas.ab - f - 5, e, f + 10)) {
               g = 0;
               if (GameCanvas.q && GameCanvas.r) {
                  return true;
               }
            }

            if (var0 == GameCanvas.currentScreen.c && GameCanvas.isPointerHoldIn(GameCanvas.aa - e, GameCanvas.ab - f - 5, e, f + 10)) {
               g = 2;
               if (GameCanvas.q && GameCanvas.r) {
                  return true;
               }
            }

            if ((var0 == GameCanvas.currentScreen.b || ChatPopup.f != null)
               && GameCanvas.isPointerHoldIn(GameCanvas.aa - e >> 1, GameCanvas.ab - f - 5, e, f + 10)) {
               g = 1;
               if (GameCanvas.q && GameCanvas.r) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public void paint(mGraphics var1) {
      var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
      var1.setClip(0, 0, GameCanvas.aa, GameCanvas.ab + 1);
      Paint.paintfillDefaultBg(var1);
      if (ChatPopup.f != null) {
         Paint.paintCmdBar(var1, (Command1)null, ChatPopup.f.e, (Command1)null);
      } else if (ChatTextField.update().b) {
         Paint.paintCmdBar(var1, ChatTextField.update().d, ChatTextField.update().f, ChatTextField.update().e);
      } else if (GameCanvas.aj == null && !GameCanvas.af.a) {
         Paint.paintCmdBar(var1, this.a, this.b, this.c);
      }

      if (GameCanvas.currentScreen instanceof GameScr) {
         mFont.j.drawString(var1, "Map: " + TileMap.mapID, TileMap.posMiniMapX + 5, TileMap.posMiniMapY + 5, 0, mFont.k);
         mFont.j.drawString(var1, "Khu: " + TileMap.zoneID, TileMap.posMiniMapX + 5, TileMap.posMiniMapY + 15, 0, mFont.k);
         mFont.j.drawString(var1, "XY: " + Char.getMyChar().cx1 + "/" + Char.getMyChar().cy1, TileMap.posMiniMapX + 5, TileMap.posMiniMapY + 25, 0, mFont.k);
      }
   }
}
