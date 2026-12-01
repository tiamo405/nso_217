package nso.auto;

import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.model.Char;
import nso.ui.MotherCanvas;
import nso.world.TileMap;

public class SettingGKN extends Form implements CommandListener {
   private ChoiceGroup cgBat;
   private ChoiceGroup cgMode;
   private Command cmdLuu;

   public SettingGKN() {
      super("Auto Giữ Kết Nối");
      this.append(this.cgBat = new ChoiceGroup("Bật", 1, new String[]{"Bật", "Tắt"}, (Image[])null));
      this.append(this.cgMode = new ChoiceGroup("Chế độ", 1, new String[]{"Tại chỗ", "Sang map (riêng sv kunai)"}, (Image[])null));
      this.addCommand(this.cmdLuu = new Command("Lưu", 4, 0));
      this.addCommand(new Command("Thoát", 7, 0));
      this.setCommandListener(this);
      this.cgBat.setSelectedIndex(Code.giuKetNoi ? 0 : 1, true);
      this.cgMode.setSelectedIndex(Code.giuKetNoiMode, true);
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.cmdLuu) {
         int var3 = this.cgBat.getSelectedIndex();
         int var4 = this.cgMode.getSelectedIndex();
         if (var3 == 1) {
            if (Code.giuKetNoi) {
               Code.giuKetNoi = false;
               Code.popup_chat("Tắt auto giữ kết nối");
               Code.gknLog("[GKN] === TẮT ===");
            }
         } else {
            if (Code.mode instanceof AutoTansat) {
               Code.popup_chat("Tắt tàn sát");
               Code.mode = null;
               Code.gknLog("[GKN] Tắt tàn sát (mutual exclusion)");
            }

            Code.giuKetNoi = true;
            Code.giuKetNoiMode = var4;
            Code.lastSelectSkillKA = 0L;
            Code.lastAttackKA = 0L;
            Code.lastGknKeepAlive = System.currentTimeMillis();
            String var5 = var4 == 0 ? "tại chỗ" : "sang map";
            Code.popup_chat("Bật auto giữ kết nối (" + var5 + ")");
            Code.gknLog("[GKN] === BẬT === mode=" + var5 + " mapID=" + TileMap.mapID + " pos=(" + Char.getMyChar().cx1 + "," + Char.getMyChar().cy1 + ")");
         }
      }

      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
