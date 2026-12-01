package nso.ui;

import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.TextBox;
import nso.resource.TextGame;

final class TFieldCommandListener implements CommandListener {
   private TField a;
   private final TextBox b;

   TFieldCommandListener(TField var1, TextBox var2) {
      this.a = var1;
      this.b = var2;
   }

   public final void commandAction(Command var1, Displayable var2) {
      if (var1.getLabel().equals(TextGame.bx)) {
         this.a.setTemplate(this.b.getString());
      }

      Display.getDisplay(TField.j).setCurrent(TField.i);
      TField.i.setFullScreenMode(true);
      this.a.ij = true;
   }
}
