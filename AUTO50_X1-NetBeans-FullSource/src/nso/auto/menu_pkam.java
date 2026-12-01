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

public class menu_pkam extends Form implements CommandListener {
   public static int khucpk = 20;
   public static int khudpk = 23;
   public static int map = 2;
   public static int x = 100;
   public static int y = 216;
   public static long ptpk = 80L;
   private TextField a;
   private TextField b;
   private TextField c;
   private TextField d;
   private TextField e;
   private TextField f;
   private Command z;
   private ChoiceGroup g;
   private ChoiceGroup n;
   public static boolean isShow = loadIsShow();
   public static int menuMode = loadMenuMode();

   private static boolean loadIsShow() {
      byte[] var0 = RMS.loadRMS("isShow");
      return var0 == null || var0[0] == 1;
   }

   private static int loadMenuMode() {
      int var0 = RMS.loadRMSInt("PKamMenuMode");
      return var0 >= 0 && var0 <= 3 ? var0 : 3;
   }

   public menu_pkam() {
      super("Menu pk âm kinh nghiệm");
      this.append(this.g = new ChoiceGroup("Menu pk", 1, new String[]{"Bật PK âm", "Bot chờ PK", "Bot đánh PK", "Tắt"}, (Image[])null));
      this.append(this.n = new ChoiceGroup("Hiện thông tin up", 1, new String[]{"Bật", "Tắt"}, (Image[])null));
      this.append(this.a = new TextField("Khu chờ pk ", String.valueOf(khucpk), 9, 2));
      this.append(this.b = new TextField("Khu đánh pk ", String.valueOf(khudpk), 9, 2));
      this.append(this.c = new TextField("ID map PK", String.valueOf(map), 9, 2));
      this.append(this.d = new TextField("Tọa độ X", String.valueOf(x), 9, 2));
      this.append(this.e = new TextField("Tọa độ Y", String.valueOf(y), 9, 2));
      this.append(this.f = new TextField("Bao nhiêu % thì pk", String.valueOf(ptpk), 9, 2));
      this.append("Lưu ý: ae tự thay tọa độ của riêng mình vào trước khi bật pk");
      this.addCommand(this.z = new Command("Lưu", 4, 0));
      this.addCommand(new Command("Thoát", 7, 0));
      this.setCommandListener(this);
      this.g.setSelectedIndex(menuMode, true);
      this.n.setSelectedIndex(isShow ? 0 : 1, true);
   }

   static void load_pkam() {
      byte[] var0;
      if ((var0 = RMS.loadRMS("SettingPKam")) != null) {
         ByteArrayInputStream var1 = new ByteArrayInputStream(var0);
         DataInputStream var2 = new DataInputStream(var1);

         try {
            khucpk = var2.readInt();
            khudpk = var2.readInt();
            map = var2.readInt();
            x = var2.readInt();
            y = var2.readInt();
            ptpk = var2.readLong();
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
            khucpk = Integer.parseInt(this.a.getString());
            khudpk = Integer.parseInt(this.b.getString());
            map = Integer.parseInt(this.c.getString());
            x = Integer.parseInt(this.d.getString());
            y = Integer.parseInt(this.e.getString());
            ptpk = Long.parseLong(this.f.getString());
            isShow = this.n.getSelectedIndex() == 0;
            RMS.saveRMSInt("isShow", isShow ? 1 : -1);
            var4.writeInt(khucpk);
            var4.writeInt(khudpk);
            var4.writeInt(map);
            var4.writeInt(x);
            var4.writeInt(y);
            var4.writeLong(ptpk);
            RMS.saveRMS("SettingPKam", var3.toByteArray());
            var4.flush();
            var3.flush();
            menuMode = this.g.getSelectedIndex();
            RMS.saveRMSInt("PKamMenuMode", menuMode);
            switch (menuMode) {
               case 0:
                  Code.pkam = true;
                  RMS.saveRMSInt("Phongpkam", 1);
                  Code.popup_chat("Bật giữ lv và pk âm");
                  break;
               case 1:
                  Code.toggleAutoChoPK();
                  break;
               case 2:
                  Code.toggleAutoDanhPK();
                  break;
               default:
                  Code.pkam = false;
                  RMS.saveRMSInt("Phongpkam", -1);
                  Code.stopBotPkIfRunning();
                  Code.popup_chat("Tắt giữ lv và pk âm");
            }
         } catch (Exception var6) {
         }
      }

      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
