package nso.auto;

import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.chat.ChatManager;
import nso.ui.Info;
import nso.ui.InfoMe;
import nso.ui.MotherCanvas;

public final class FormChanTin extends Form implements CommandListener {
   private final ChoiceGroup cg;
   private final Command luu = new Command("Lưu", 4, 1);

   public FormChanTin() {
      super("Chặn tin nhắn");
      this.cg = new ChoiceGroup(
         "", 2, new String[]{"Chặn tất cả", "Chat thế giới", "Chat riêng", "Chat công cộng", "Thông báo", "Ẩn tên ingame"}, (Image[])null
      );
      this.cg.setSelectedIndex(0, ChatManager.isBlockAll());
      this.cg.setSelectedIndex(1, ChatManager.c);
      this.cg.setSelectedIndex(2, ChatManager.d);
      this.cg.setSelectedIndex(3, ChatManager.blockPublic);
      this.cg.setSelectedIndex(4, ChatManager.blockNotify);
      this.cg.setSelectedIndex(5, ChatManager.hideIngameName);
      this.append(this.cg);
      this.addCommand(this.luu);
      this.addCommand(new Command("Thoát", 7, 2));
      this.setCommandListener(this);
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.luu) {
         boolean var3 = this.cg.isSelected(0);
         if (var3) {
            ChatManager.setBlockAll(true);
         } else {
            ChatManager.c = this.cg.isSelected(1);
            ChatManager.d = this.cg.isSelected(2);
            ChatManager.blockPublic = this.cg.isSelected(3);
            ChatManager.blockNotify = this.cg.isSelected(4);
         }

         ChatManager.hideIngameName = this.cg.isSelected(5);
         if (ChatManager.blockNotify) {
            Info.clear();
            InfoMe.clear();
         }

         Code.popup_chat("Đã áp dụng chặn tin nhắn");
      }

      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
