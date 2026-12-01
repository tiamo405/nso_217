package nso.auto;

import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Item;
import javax.microedition.lcdui.ItemStateListener;
import javax.microedition.lcdui.StringItem;
import javax.microedition.lcdui.TextField;
import nso.GameMidlet;
import nso.ui.MotherCanvas;

public final class FormAs50 extends Form implements CommandListener, ItemStateListener {
   private static FormAs50 instance;
   private final ChoiceGroup optGroup;
   private final ChoiceGroup phaiGroup;
   private final TextField[] tnFields = new TextField[4];
   private final TextField kyNangField;
   private final TextField yenGiuField;
   private final Command cmdSave = new Command("Lưu", 4, 1);
   private final Command cmdExit = new Command("Thoát", 3, 2);

   private FormAs50() {
      super("Cài đặt Auto 50");
      SettingNv.loadCfg();
      this.optGroup = new ChoiceGroup(
         "Tùy chọn",
         2,
         new String[]{
            "Nhặt trang bị + đập đồ",
            "Cộng tiềm năng",
            "Cộng kỹ năng",
            "Login lại khi cộng kỹ năng",
            "Tự sát khi hoàn thành NV",
            "Auto thức ăn theo cấp",
            "Bán đá khi không đập đồ"
         },
         null
      );
      this.optGroup.setSelectedIndex(0, SettingNv.dapDoOn);
      this.optGroup.setSelectedIndex(1, SettingNv.tiemNangOn);
      this.optGroup.setSelectedIndex(2, SettingNv.kyNangOn);
      this.optGroup.setSelectedIndex(3, SettingNv.logoutOn);
      this.optGroup.setSelectedIndex(4, SettingNv.tuSatOn);
      this.optGroup.setSelectedIndex(5, SettingNv.thucAnOn);
      this.optGroup.setSelectedIndex(6, SettingNv.banDaOn);
      this.append(this.optGroup);
      this.phaiGroup = new ChoiceGroup("Chọn phái muốn vào", 1, new String[]{"Kiếm", "Tiêu", "Kunai", "Cung", "Đao", "Quạt"}, null);
      this.phaiGroup.setSelectedIndex(SettingNv.phai >= 1 && SettingNv.phai <= 6 ? SettingNv.phai - 1 : 0, true);
      this.append(this.phaiGroup);
      this.append(new StringItem(null, "Điểm tiềm năng"));
      String[] var1 = new String[]{"Sức mạnh", "Thân pháp", "Thể lực", "Chakra"};
      int[] var2 = SettingNv.tiemNang;

      for (int var3 = 0; var3 < 4; var3++) {
         this.tnFields[var3] = new TextField(var1[var3], String.valueOf(var3 < var2.length ? var2[var3] : 0), 3, 2);
         this.append(this.tnFields[var3]);
      }

      String var4 = SettingNv.kyNangRule == null ? "" : SettingNv.kyNangRule.trim();
      this.kyNangField = new TextField(
         "Điểm kỹ năng (tự điền theo phái, sửa tay được)", var4.length() == 0 ? SettingNv.ruleTheoPhai(this.phaiGroup.getSelectedIndex() + 1) : var4, 100, 0
      );
      this.append(this.kyNangField);
      this.append(new StringItem(null, "Ví dụ: 10-10,15,25 là level 10 cộng skill mốc 10, 15, 25; 30-30,35,40 là level 30 cộng skill mốc 30, 35, 40."));
      this.yenGiuField = new TextField("Yên giữ lại", String.valueOf(SettingNv.yenGiu), 9, 2);
      this.append(this.yenGiuField);
      this.addCommand(this.cmdSave);
      this.addCommand(this.cmdExit);
      this.setCommandListener(this);
      this.setItemStateListener(this);
   }

   public static void show() {
      instance = new FormAs50();
      Display.getDisplay(GameMidlet.g).setCurrent(instance);
   }

   public void itemStateChanged(Item var1) {
      if (var1 == this.phaiGroup) {
         int var2 = this.phaiGroup.getSelectedIndex() + 1;
         int[] var3 = SettingNv.tiemNangTheoPhai(var2);

         for (int var4 = 0; var4 < 4; var4++) {
            this.tnFields[var4].setString(String.valueOf(var3[var4]));
         }

         this.kyNangField.setString(SettingNv.ruleTheoPhai(var2));
      }
   }

   private void baoLoi(String var1) {
      Alert var2 = new Alert("Lỗi", var1, null, AlertType.ERROR);
      var2.setTimeout(-2);
      Display.getDisplay(GameMidlet.g).setCurrent(var2, this);
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.cmdExit) {
         instance = null;
         Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
      } else if (var1 == this.cmdSave) {
         boolean var3 = this.optGroup.isSelected(1);
         int[] var4 = new int[4];
         int var5 = 0;

         for (int var6 = 0; var6 < 4; var6++) {
            String var13 = this.tnFields[var6].getString().trim();

            try {
               var4[var6] = var13.length() == 0 ? 0 : Integer.parseInt(var13);
            } catch (Exception var10) {
               this.baoLoi("Tiềm năng ô " + (var6 + 1) + " sai số");
               return;
            }

            if (var4[var6] < 0 || var4[var6] > 100) {
               this.baoLoi("Tiềm năng mỗi ô để trong khoảng 0 đến 100");
               return;
            }

            var5 += var4[var6];
         }

         if (var3 && var5 == 0) {
            this.baoLoi("Tích cộng tiềm năng thì tổng 4 ô phải lớn hơn 0");
            return;
         } else {
            int var11;
            try {
               String var7 = this.yenGiuField.getString().trim();
               var11 = var7.length() == 0 ? 0 : Integer.parseInt(var7);
            } catch (Exception var9) {
               this.baoLoi("Yên giữ lại sai số");
               return;
            }

            String var12 = this.kyNangField.getString().trim();
            if (var12.equals(SettingNv.ruleTheoPhai(this.phaiGroup.getSelectedIndex() + 1))) {
               var12 = "";
            }

            String var8 = SettingNv.kyNangRule;
            SettingNv.kyNangRule = var12;
            if (!SettingNv.parseRule()) {
               SettingNv.kyNangRule = var8;
               SettingNv.parseRule();
               this.baoLoi("Luật kỹ năng sai cú pháp. Viết dạng Level-Skill, ví dụ 10-10,15,25;30-30,35,40");
               return;
            } else {
               SettingNv.dapDoOn = this.optGroup.isSelected(0);
               SettingNv.tiemNangOn = var3;
               SettingNv.kyNangOn = this.optGroup.isSelected(2);
               SettingNv.logoutOn = this.optGroup.isSelected(3);
               SettingNv.tuSatOn = this.optGroup.isSelected(4);
               SettingNv.thucAnOn = this.optGroup.isSelected(5);
               SettingNv.banDaOn = this.optGroup.isSelected(6);
               SettingNv.phai = this.phaiGroup.getSelectedIndex() + 1;
               SettingNv.tiemNang = var4;
               SettingNv.yenGiu = var11 < 0 ? 0 : var11;
               SettingNv.saveCfg();
               AS50Log.evt(
                  "CAI_DAT",
                  "phai="
                     + SettingNv.phai
                     + " dapDo="
                     + SettingNv.dapDoOn
                     + " tiemNang="
                     + SettingNv.tiemNangOn
                     + " kyNang="
                     + SettingNv.kyNangOn
                     + " loginLai="
                     + SettingNv.logoutOn
                     + " tuSat="
                     + SettingNv.tuSatOn
                     + " thucAn="
                     + SettingNv.thucAnOn
                     + " banDa="
                     + SettingNv.banDaOn
                     + " yenGiu="
                     + SettingNv.yenGiu
                     + " | tiemNang="
                     + SettingNv.moTa(var4)
                     + " | kyNang="
                     + (var12.length() == 0 ? "bang phai" : var12)
               );
               if (!SettingNv.kyNangOn) {
                  Code.popup_chat("Đã tắt cộng kỹ năng, task 9 có thể kẹt vì server đòi tiêu hết điểm");
               }

               Code.popup_chat("Đã lưu cài đặt Auto 50");
               instance = null;
               Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
               return;
            }
         }
      }
   }
}
