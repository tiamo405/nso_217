package nso.auto;

import java.util.Vector;
import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.TextField;
import javax.microedition.rms.RecordStore;
import nso.GameMidlet;
import nso.protocol.Controller;
import nso.ui.MotherCanvas;

public final class ListBlock implements CommandListener {
   private Command a;
   private Command b;
   private Command c;
   private Command d;
   private Command e;
   private ChoiceGroup f;
   private Form g;
   private Form h;
   private TextField i;
   private Image j;
   private static Vector k = new Vector();
   public static ListBlock abc = new ListBlock();

   public static ListBlock gI() {
      if (abc == null) {
         abc = new ListBlock();
      }

      return abc;
   }

   public ListBlock() {
      loadFromRMS();
      this.a = new Command("Xong", 7, 1);
      this.b = new Command("Thêm", 1, 1);
      this.c = new Command("Xóa", 1, 2);
      this.d = new Command("OK", 4, 1);
      this.e = new Command("Hủy", 7, 1);
   }

   public final void show() {
      if (k.size() <= 0) {
         this.h = new Form("Danh sách chặn lời mời");
         this.h.append("Họ sẽ không tỉ thí, mời nhóm, hay giao dịch được với bạn");
         this.h.addCommand(this.a);
         this.h.addCommand(this.b);
         this.h.setCommandListener(this);
         Display.getDisplay(GameMidlet.g).setCurrent(this.h);
      } else {
         try {
            this.j = Image.createImage("/x1/kt.png");
         } catch (Exception var3) {
         }

         this.h = new Form("Danh sách chặn lời mời");
         this.f = new ChoiceGroup((String)null, 1);

         for (int var1 = 0; var1 < k.size(); var1++) {
            String var2 = (String)k.elementAt(var1);
            this.f.append(var2, this.j);
         }

         this.h.append(this.f);
         this.h.addCommand(this.a);
         this.h.addCommand(this.b);
         this.h.addCommand(this.c);
         this.h.setCommandListener(this);
         Display.getDisplay(GameMidlet.g).setCurrent(this.h);
      }
   }

   public final void commandAction(Command var1, Displayable var2) {
      if (var1 == this.a) {
         deleteStore("blockList");
         if (k.size() <= 0) {
            saveToRMS(1, "");
         } else {
            StringBuffer var5 = new StringBuffer();

            for (int var3 = 0; var3 < k.size(); var3++) {
               String var4 = (String)k.elementAt(var3);
               var5.append(var4 + "-");
            }

            saveToRMS(1, var5.toString());
         }

         Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
         Code.popup_chat("Đã lưu thành công!");
      }

      if (var1 == this.b) {
         this.g = new Form("Thêm ingame bạn chặn");
         this.g.append(this.i = new TextField("Tên:", (String)null, 5000, 0));
         this.g.addCommand(this.d);
         this.g.addCommand(this.e);
         this.g.setCommandListener(this);
         Display.getDisplay(GameMidlet.g).setCurrent(this.g);
      }

      if (var1 != this.c) {
         if (var1 == this.e) {
            this.show();
         }

         if (var1 == this.d) {
            String var9;
            if (!(var9 = this.i.getString()).equals("")) {
               k.addElement(var9);
            }

            this.show();
            return;
         }
      } else {
         int var7 = this.f.getSelectedIndex();
         String var8 = this.f.getString(var7);
         this.f.delete(var7);

         for (int var6 = 0; var6 < k.size(); var6++) {
            String var10 = (String)k.elementAt(var6);
            if (var8.equals(var10)) {
               k.removeElementAt(var6);
               return;
            }
         }
      }
   }

   private static void loadFromRMS() {
      String var0;
      if (!(var0 = readFromRMS(1, "null")).equals("null")) {
         String var1 = "-";
         Vector var2 = new Vector();
         String var3 = var1;
         if (!var0.endsWith(var1)) {
            var0 = var0 + var1;
         }

         int var4 = 0;

         for (int var5 = var0.indexOf(var1); var5 != -1; var5 = var0.indexOf(var3, var4)) {
            var2.addElement(var0.substring(var4, var5));
            var4 = var5 + var3.length();
         }

         String[] var6 = new String[var2.size()];
         var2.copyInto(var6);

         for (int var7 = 0; var7 < var6.length; var7++) {
            k.addElement(var6[var7]);
         }
      }
   }

   private static void deleteStore(String var0) {
      try {
         RecordStore.deleteRecordStore(var0);
      } catch (Exception var2) {
      }
   }

   private static void saveToRMS(int var0, String var1) {
      try {
         RecordStore var2;
         int var3;
         if ((var3 = (var2 = RecordStore.openRecordStore("blockList", true)).getNumRecords()) <= 0) {
            byte[] var4 = new byte[0];

            for (int var5 = 0; var5 < 1 - var3; var5++) {
               var2.addRecord(var4, 0, 0);
            }
         }

         byte[] var7 = var1.getBytes("UTF-8");
         var2.setRecord(1, var7, 0, var7.length);
      } catch (Exception var6) {
      }
   }

   private static String readFromRMS(int var0, String var1) {
      try {
         byte[] var2 = RecordStore.openRecordStore("blockList", true).getRecord(1);
         return new String(var2, "UTF-8");
      } catch (Exception var3) {
         return var1;
      }
   }

   public static boolean contains(String var0) {
      return k.contains(Controller.fix_vip(var0));
   }
}
