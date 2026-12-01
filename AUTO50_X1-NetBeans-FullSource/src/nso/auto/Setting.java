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
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.TextField;
import nso.GameMidlet;
import nso.persistence.RMS;
import nso.ui.MotherCanvas;

public class Setting extends Form implements CommandListener {
   private ChoiceGroup a;
   private ChoiceGroup b;
   private ChoiceGroup c;
   private ChoiceGroup e;
   private ChoiceGroup f;
   private TextField d;
   private Command z;
   public static int mode_1;
   public static int mode_2;
   public static int mode_3;
   public static int mode_4;
   public static int hieuchien = 5;
   public static boolean hlct = false;
   public static boolean hsl = false;

   public Setting() {
      super("Menu auto PK người");
      this.append(this.f = new ChoiceGroup("Tàn sát", 1, new String[]{"Đánh cả quái lẫn người", "Đánh người"}, (Image[])null));
      this.append(this.a = new ChoiceGroup("Option 1", 1, new String[]{"Cừu sát", "Đồ sát", "Khi họ bật đồ sát", "Đồ sát (luôn bật)"}, (Image[])null));
      this.append(this.b = new ChoiceGroup("Option 2", 1, new String[]{"Dịch chuyển", "Đánh khi ở trong tầm"}, (Image[])null));
      this.append(this.c = new ChoiceGroup("Option 3", 1, new String[]{"Đánh tất cả", "Đánh trong ListPK"}, (Image[])null));
      this.append(this.e = new ChoiceGroup("Option 4", 2, new String[]{"Hồi sinh lượng", "Hoàn lương chi thảo"}, (Image[])null));
      this.append(this.d = new TextField("Sẽ dùng hlct khi hiếu chiến", String.valueOf(hieuchien), 9, 2));
      this.addCommand(this.z = new Command("Lưu", 4, 0));
      this.addCommand(new Command("Thoát", 7, 0));
      this.setCommandListener(this);
      this.a.setSelectedIndex(mode_1, true);
      this.b.setSelectedIndex(mode_2, true);
      this.c.setSelectedIndex(mode_3, true);
      this.e.setSelectedIndex(0, hsl);
      this.e.setSelectedIndex(1, hlct);
      this.f.setSelectedIndex(mode_4, true);
   }

   static void load() {
      byte[] var0;
      if ((var0 = RMS.loadRMS("SettingPK")) != null) {
         ByteArrayInputStream var1 = new ByteArrayInputStream(var0);
         DataInputStream var2 = new DataInputStream(var1);

         try {
            mode_1 = var2.readInt();
            mode_2 = var2.readInt();
            mode_3 = var2.readInt();
            hieuchien = var2.readInt();
            hsl = var2.readBoolean();
            hlct = var2.readBoolean();
            mode_4 = var2.readInt();
            var2.close();
            var1.close();
         } catch (Exception var4) {
         }
      }
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.z) {
         ByteArrayOutputStream var3 = new ByteArrayOutputStream();
         DataOutputStream var4 = new DataOutputStream(var3);

         try {
            mode_1 = this.a.getSelectedIndex();
            mode_2 = this.b.getSelectedIndex();
            mode_3 = this.c.getSelectedIndex();
            hieuchien = Integer.parseInt(this.d.getString());
            hsl = this.e.isSelected(0);
            hlct = this.e.isSelected(1);
            mode_4 = this.f.getSelectedIndex();
            var4.writeInt(mode_1);
            var4.writeInt(mode_2);
            var4.writeInt(mode_3);
            var4.writeInt(hieuchien);
            var4.writeBoolean(hsl);
            var4.writeBoolean(hlct);
            var4.writeInt(mode_4);
            RMS.saveRMS("SettingPK", var3.toByteArray());
            var4.flush();
            var3.flush();
            Code.popup_chat("Lưu cài đặt thành công");
         } catch (Exception var6) {
         }
      }

      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
