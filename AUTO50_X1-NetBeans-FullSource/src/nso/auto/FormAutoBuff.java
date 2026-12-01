package nso.auto;

import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.TextField;
import nso.GameMidlet;
import nso.ui.MotherCanvas;

public final class FormAutoBuff extends Form implements CommandListener {
   private static FormAutoBuff instance;
   private final ChoiceGroup cbBat;
   private final ChoiceGroup cbLoai;
   private final ChoiceGroup cbTarget;
   private final TextField tfName;
   private final Command cmdSave = new Command("Lưu", 4, 1);
   private final Command cmdCancel = new Command("Thoát", 3, 2);

   private FormAutoBuff() {
      super("Auto buff");
      this.cbBat = new ChoiceGroup("Trạng thái:", 1, new String[]{"Bật auto buff", "Tắt auto buff"}, null);
      this.cbBat.setSelectedIndex(Code.autoBuffOn ? 0 : 1, true);
      this.append(this.cbBat);
      this.cbLoai = new ChoiceGroup("Tùy chọn:", 2, new String[]{"Buff", "Hồi sinh"}, null);
      this.cbLoai.setSelectedIndex(0, Code.autoBuffBuff);
      this.cbLoai.setSelectedIndex(1, Code.autoBuffHoiSinh);
      this.append(this.cbLoai);
      this.cbTarget = new ChoiceGroup("Mục tiêu:", 1, new String[]{"Trưởng nhóm", "Theo tên"}, null);
      this.cbTarget.setSelectedIndex(Code.autoBuffTargetMode == 1 ? 1 : 0, true);
      this.append(this.cbTarget);
      this.tfName = new TextField("Tên nhân vật mục tiêu (khi chọn Theo tên):", Code.autoBuffName == null ? "" : Code.autoBuffName, 32, 0);
      this.append(this.tfName);
      this.addCommand(this.cmdSave);
      this.addCommand(this.cmdCancel);
      this.setCommandListener(this);
   }

   public static void show() {
      instance = new FormAutoBuff();
      Display.getDisplay(GameMidlet.g).setCurrent(instance);
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.cmdSave) {
         boolean var3 = this.cbBat.getSelectedIndex() == 0;
         int var4 = this.cbTarget.getSelectedIndex();
         String var5 = this.tfName.getString().trim();
         boolean var6 = this.cbLoai.isSelected(0);
         boolean var7 = this.cbLoai.isSelected(1);
         if (var3 && !var6 && !var7) {
            var6 = true;
            Code.popup_chat("Chưa chọn loại — bật Buff");
         }

         if (var3 && var4 == 1 && var5.length() == 0) {
            var4 = 0;
            Code.popup_chat("Chưa nhập tên — chuyển sang Trưởng nhóm");
         }

         Code.autoBuffOn = var3;
         Code.autoBuffTargetMode = var4;
         Code.autoBuffName = var5;
         Code.autoBuffBuff = var6;
         Code.autoBuffHoiSinh = var7;
         Code.saveAutoBuffCfg();
         if (var3) {
            Code.startAutoBuffFromForm();
         } else {
            Code.stopAutoBuffFromForm();
         }
      }

      instance = null;
      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
