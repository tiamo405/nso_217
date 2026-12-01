package nso.auto;

import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.TextField;
import nso.GameMidlet;
import nso.persistence.RMS;
import nso.ui.MotherCanvas;

public class MenuHangDong extends Form implements CommandListener {
   private TextField a;
   private TextField b;
   private TextField c;
   private TextField d;
   private Command z;
   private ChoiceGroup aa;
   public static int phut_hd;
   public static int gio_hd;
   public static int phut_hd_lbhd = 15;
   public static int gio_hd_lbhd = 2;
   public static boolean autohd = RMS.loadRMSInt("autohd") == -1 ? false : RMS.loadRMSInt("autohd") == 1;
   public static boolean autohd_lbhd = RMS.loadRMSInt("autohd_lbhd") == 1;

   public MenuHangDong() {
      super("Cài đặt hang động");
      this.append(this.aa = new ChoiceGroup("Auto", 2, new String[]{"Đan", "Hang động", "Lệnh bài hd"}, (Image[])null));
      this.append(this.a = new TextField("Giờ hang động", String.valueOf(gio_hd), 9, 2));
      this.append(this.b = new TextField("Phút hang động", String.valueOf(phut_hd), 9, 2));
      this.append(this.c = new TextField("Giờ hang động (lệnh bài)", String.valueOf(gio_hd_lbhd), 9, 2));
      this.append(this.d = new TextField("Phút hang động (lệnh bài)", String.valueOf(phut_hd_lbhd), 9, 2));
      this.append("Lưu ý: hd9x cài time lần 2 sẽ cài là 2h15p để đi 2 lần");
      this.addCommand(this.z = new Command("Save", 4, 0));
      this.addCommand(new Command("Cancel", 7, 0));
      this.setCommandListener(this);
      this.aa.setSelectedIndex(0, Code.autoDan);
      this.aa.setSelectedIndex(1, autohd);
      this.aa.setSelectedIndex(2, autohd_lbhd);
   }

   public void show() {
      Display.getDisplay(GameMidlet.g).setCurrent(this);
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.z) {
         try {
            gio_hd = Integer.parseInt(this.a.getString());
            phut_hd = Integer.parseInt(this.b.getString());
            gio_hd_lbhd = Integer.parseInt(this.c.getString());
            phut_hd_lbhd = Integer.parseInt(this.d.getString());
            Code.autoDan = this.aa.isSelected(0);
            autohd = this.aa.isSelected(1);
            autohd_lbhd = this.aa.isSelected(2);
            RMS.saveRMSInt("autodan", Code.autoDan ? 1 : -1);
            RMS.saveRMSInt("autohd", autohd ? 1 : -1);
            RMS.saveRMSInt("autohd_lbhd", autohd_lbhd ? 1 : -1);
            RMS.saveRMSString("SettingCave", gio_hd + ";" + phut_hd + ";" + gio_hd_lbhd + ";" + phut_hd_lbhd);
            Code.popup_chat("Lưu cài đặt thành công");
         } catch (NumberFormatException var4) {
         }
      }

      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
