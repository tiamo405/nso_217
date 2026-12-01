package nso.auto;

import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Item;
import javax.microedition.lcdui.ItemStateListener;
import javax.microedition.lcdui.TextField;
import nso.GameMidlet;
import nso.model.Char;
import nso.ui.MotherCanvas;

public final class FormAutoNhom extends Form implements CommandListener, ItemStateListener {
   private static FormAutoNhom instance;
   private final ChoiceGroup cbBat;
   private final ChoiceGroup cbRole;
   private TextField[] tfMembers;
   private TextField tfLeader;
   private final Command cmdSave = new Command("Lưu", 4, 1);
   private final Command cmdCancel = new Command("Thoát", 3, 2);

   private FormAutoNhom() {
      super("Auto nhóm");
      this.cbBat = new ChoiceGroup("Trạng thái:", 1, new String[]{"Bật auto nhóm", "Tắt auto nhóm"}, null);
      this.cbBat.setSelectedIndex(Code.autoPtOn ? 0 : 1, true);
      this.append(this.cbBat);
      this.cbRole = new ChoiceGroup("Vai trò:", 1, new String[]{"Mời vào nhóm", "Xin vào nhóm"}, null);
      this.cbRole.setSelectedIndex(Code.autoPtRole == 0 ? 0 : 1, true);
      this.append(this.cbRole);
      this.buildDynamic(Code.autoPtRole);
      this.addCommand(this.cmdSave);
      this.addCommand(this.cmdCancel);
      this.setCommandListener(this);
      this.setItemStateListener(this);
   }

   public static void show() {
      instance = new FormAutoNhom();
      Display.getDisplay(GameMidlet.g).setCurrent(instance);
   }

   private void buildDynamic(int var1) {
      while (this.size() > 2) {
         this.delete(this.size() - 1);
      }

      this.tfMembers = null;
      this.tfLeader = null;
      if (var1 == 0) {
         this.tfMembers = new TextField[5];

         for (int var2 = 0; var2 < 5; var2++) {
            String var3 = var2 < Code.listParty.size() ? (String)Code.listParty.elementAt(var2) : "";
            this.tfMembers[var2] = new TextField("Thành viên " + (var2 + 1) + ":", var3, 32, 0);
            this.append(this.tfMembers[var2]);
         }
      } else {
         String var4 = Code.ig_lead != null && Code.autoPtRole == 1 ? Code.ig_lead : "";
         this.tfLeader = new TextField("Tên trưởng nhóm:", var4, 32, 0);
         this.append(this.tfLeader);
      }
   }

   public void itemStateChanged(Item var1) {
      if (var1 == this.cbRole) {
         this.buildDynamic(this.cbRole.getSelectedIndex());
      }
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.cmdSave) {
         Code.autoPtOn = this.cbBat.getSelectedIndex() == 0;
         Code.autoPtRole = this.cbRole.getSelectedIndex();
         if (Code.autoPtRole == 0) {
            Char var3 = Char.getMyChar();
            if (var3 == null || var3.cName == null) {
               Code.popup_chat("Vào game trước khi lưu");
               return;
            }

            Code.ig_lead = var3.cName;
            Code.listParty.removeAllElements();
            if (this.tfMembers != null) {
               for (int var4 = 0; var4 < this.tfMembers.length; var4++) {
                  String var5 = this.tfMembers[var4].getString().trim();
                  if (var5.length() > 0) {
                     Code.listParty.addElement(var5);
                  }
               }
            }
         } else {
            if (this.tfLeader == null || this.tfLeader.getString().trim().length() == 0) {
               Code.popup_chat("Chưa nhập tên trưởng nhóm");
               return;
            }

            Code.ig_lead = this.tfLeader.getString().trim();
            Code.listParty.removeAllElements();
         }

         Code.saveAutoPt();
         Code.savenhom();
         Code.popup_chat("Đã lưu Auto nhóm");
      }

      instance = null;
      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
