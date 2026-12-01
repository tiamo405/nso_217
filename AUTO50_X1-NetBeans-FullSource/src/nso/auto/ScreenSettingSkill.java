package nso.auto;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.TextField;
import nso.GameMidlet;
import nso.model.Char;
import nso.model.Skill;
import nso.persistence.RMS;
import nso.screen.GameScr;
import nso.ui.MotherCanvas;

public class ScreenSettingSkill extends Form implements CommandListener {
   public static int[] skillIds = new int[]{-1, -1, -1, -1, -1};
   public static boolean autoSkillEnabled = false;
   private static ScreenSettingSkill instance;
   private final ChoiceGroup cbBat;
   private final TextField[] fields = new TextField[5];
   private final String[] labels = new String[]{"Skill 1 (chính)", "Skill 2", "Skill 3", "Skill 4", "Skill 5"};
   private final Command done = new Command("Lưu", 4, 1);
   private final Command cancel = new Command("Hủy", 3, 2);

   public static ScreenSettingSkill gI() {
      if (instance == null) {
         instance = new ScreenSettingSkill();
      }

      instance.refreshFields();
      return instance;
   }

   private ScreenSettingSkill() {
      super("Cài đặt Skill");
      this.cbBat = new ChoiceGroup("Bật auto skill", 1, new String[]{"Bật", "Tắt"}, null);
      this.append(this.cbBat);

      for (int var1 = 0; var1 < 5; var1++) {
         this.fields[var1] = new TextField(this.labels[var1] + " (ID, -1=giữ nguyên):", String.valueOf(skillIds[var1]), 6, 0);
         this.append(this.fields[var1]);
      }

      this.addCommand(this.done);
      this.addCommand(this.cancel);
      this.setCommandListener(this);
   }

   public static void loadSettings() {
      try {
         byte[] var0 = RMS.loadRMS("settingSkill");
         if (var0 == null) {
            return;
         }

         DataInputStream var1 = new DataInputStream(new ByteArrayInputStream(var0));
         if (var0.length >= 21) {
            autoSkillEnabled = var1.readByte() == 1;
         }

         for (int var2 = 0; var2 < 5; var2++) {
            skillIds[var2] = var1.readInt();
         }

         if (instance != null) {
            instance.refreshFields();
         }
      } catch (Exception var3) {
         Code.popup_chat("Lỗi load skill setting: " + var3.getMessage());
      }
   }

   private void refreshFields() {
      this.cbBat.setSelectedIndex(autoSkillEnabled ? 0 : 1, true);

      for (int var1 = 0; var1 < 5; var1++) {
         this.fields[var1].setString(String.valueOf(skillIds[var1]));
      }
   }

   public static void applyConfiguredSkills() {
      applyConfiguredSkills(false);
   }

   public static void applyConfiguredSkills(boolean var0) {
      if (autoSkillEnabled) {
         Char var1 = Char.getMyChar();
         if (var1 != null && var1.vSkillFight != null) {
            for (int var2 = 0; var2 < skillIds.length; var2++) {
               int var3 = skillIds[var2];
               if (var3 != -1) {
                  Skill var4 = var1.findSkillById(var3);
                  if (var4 != null) {
                     Skill var5 = GameScr.getFightSkillShortcut(var2);
                     boolean var6 = var5 == null || var5.template.id != var3;
                     if (var6) {
                        Object[] var7 = new Object[]{var4, String.valueOf(var2)};
                        GameScr.gI().actionPerform(11120, var7);
                     }

                     boolean var8 = !var0
                        && (var1.myskill == null || var1.myskill.template.id != var3 || Auto.my_skill == null || Auto.my_skill.template.id != var3);
                     if (var2 == 0 && (var6 || var8)) {
                        var1.myskill = var4;
                        var1.fk = var4;
                        Auto.my_skill = var4;
                     }
                  }
               }
            }
         }
      }
   }

   private void save() {
      try {
         autoSkillEnabled = this.cbBat.getSelectedIndex() == 0;

         for (int var1 = 0; var1 < 5; var1++) {
            try {
               skillIds[var1] = Integer.parseInt(this.fields[var1].getString().trim());
            } catch (Exception var4) {
               skillIds[var1] = -1;
            }
         }

         ByteArrayOutputStream var6 = new ByteArrayOutputStream();
         DataOutputStream var2 = new DataOutputStream(var6);
         var2.writeByte(autoSkillEnabled ? 1 : 0);

         for (int var3 = 0; var3 < 5; var3++) {
            var2.writeInt(skillIds[var3]);
         }

         var2.flush();
         RMS.saveRMS("settingSkill", var6.toByteArray());
         Code.popup_chat("Lưu cài đặt skill thành công");
      } catch (Exception var5) {
         Code.popup_chat("Lỗi lưu skill");
      }
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.done) {
         this.save();
      }

      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
