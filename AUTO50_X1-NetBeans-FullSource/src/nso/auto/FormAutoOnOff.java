package nso.auto;

import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.TextField;
import nso.GameMidlet;
import nso.net.Relogin;
import nso.persistence.RMS;
import nso.ui.MotherCanvas;

public final class FormAutoOnOff extends Form implements CommandListener {
   private static FormAutoOnOff instance;
   private final ChoiceGroup cbBat;
   private final TextField tfOn;
   private final TextField tfOff;
   private final Command done = new Command("Lưu", 4, 1);
   private final Command cancel = new Command("Hủy", 3, 2);

   public static FormAutoOnOff gI() {
      if (instance == null) {
         instance = new FormAutoOnOff();
      }

      return instance;
   }

   private FormAutoOnOff() {
      super("Auto On-Off");
      this.cbBat = new ChoiceGroup("Auto On/Off", 2, new String[]{"Hẹn giờ ON", "Hẹn giờ OFF"}, null);
      this.cbBat.setSelectedIndex(0, Code.onoffOnEnabled);
      this.cbBat.setSelectedIndex(1, Code.onoffOffEnabled);
      this.append(this.cbBat);
      this.append(this.tfOn = new TextField("Giờ ON (cách nhau dấu ,):", listStr(Code.onoffOnTimes), 120, 0));
      this.append(this.tfOff = new TextField("Giờ OFF (cách nhau dấu ,):", listStr(Code.onoffOffTimes), 120, 0));
      this.addCommand(this.done);
      this.addCommand(this.cancel);
      this.setCommandListener(this);
   }

   private static String listStr(int[] var0) {
      return var0.length == 0 ? "" : Code.onoffToStr(var0);
   }

   public void commandAction(Command var1, Displayable var2) {
      if (var1 == this.done) {
         Code.onoffOnTimes = Code.onoffParse(this.tfOn.getString());
         Code.onoffOffTimes = Code.onoffParse(this.tfOff.getString());
         Code.onoffOnEnabled = this.cbBat.isSelected(0) && Code.onoffOnTimes.length > 0;
         Code.onoffOffEnabled = this.cbBat.isSelected(1) && Code.onoffOffTimes.length > 0;
         Code.onoffOnDays = Code.onoffSnapshot(Code.onoffOnTimes);
         Code.onoffOffDays = Code.onoffSnapshot(Code.onoffOffTimes);
         RMS.saveRMSString(
            "autoOnOff",
            "v2;"
               + (Code.onoffOnEnabled ? "1" : "0")
               + ";"
               + (Code.onoffOffEnabled ? "1" : "0")
               + ";"
               + (Code.onoffOnTimes.length == 0 ? "-" : Code.onoffToStr(Code.onoffOnTimes))
               + ";"
               + (Code.onoffOffTimes.length == 0 ? "-" : Code.onoffToStr(Code.onoffOffTimes))
         );
         if (!Code.onoffOnEnabled) {
            Code.onoffArmed = false;
         }

         if (!Code.onoffOffEnabled) {
            Relogin.scheduledOff = false;
         }

         Code.popup_chat(
            "Auto On-Off: ON "
               + (Code.onoffOnEnabled ? Code.onoffToStr(Code.onoffOnTimes) : "tắt")
               + " | OFF "
               + (Code.onoffOffEnabled ? Code.onoffToStr(Code.onoffOffTimes) : "tắt")
         );
      }

      Display.getDisplay(GameMidlet.g).setCurrent(MotherCanvas.a);
   }
}
