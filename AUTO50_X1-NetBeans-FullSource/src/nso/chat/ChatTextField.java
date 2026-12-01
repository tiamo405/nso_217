package nso.chat;

import nso.app.GameCanvas;
import nso.graphics.mGraphics;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.MotherCanvas;
import nso.ui.TField;
import nso.ui.mScreen;

public final class ChatTextField implements IActionListener {
   private static ChatTextField g;
   public TField a;
   public boolean b = false;
   public GameScr c;
   private long h = 0L;
   public Command1 d = new Command1(TextGame.bw, this, 8000, null, 1, GameCanvas.ab - mScreen.f + 1);
   public Command1 e = new Command1(TextGame.aw, this, 8001, null, GameCanvas.aa - 53, GameCanvas.ab - mScreen.f + 1);
   public Command1 f = null;
   public String i;

   public static ChatTextField update() {
      return g == null ? (g = new ChatTextField()) : g;
   }

   protected ChatTextField() {
      this.a = new TField();
      this.a.k = "chat";
      this.a.a = 16;
      this.a.c = MotherCanvas.a.getWidth_new() - 32;
      this.a.d = mScreen.d + 2;
      this.a.e = true;
      this.a.setMaxTextLenght(40);
   }

   public final void startChat(int var1, GameScr var2, String var3) {
      this.e.a = TextGame.ah;
      this.i = var3;
      this.a.keyPress(var1);
      if (!this.a.getTemplate().equals("") && GameCanvas.aj == null) {
         this.c = var2;
         this.b = true;
      }

      this.a.g = var3;
   }

   public final void startChat(String var1) {
      this.e.a = TextGame.ah;
      this.i = var1;
      if (GameCanvas.aj == null) {
         this.b = true;
         if (GameCanvas.g) {
            this.a.update();
         }
      }

      this.a.g = var1;
   }

   public final void paint(mGraphics var1) {
      if (this.b) {
         this.a.paint(var1);
      }
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 8000:
            if (this.c != null) {
               long var3;
               if ((var3 = System.currentTimeMillis()) - this.h < 1000L) {
                  return;
               }

               this.h = var3;
               this.c.onChatFromMe(this.a.getTemplate(), this.i);
               this.a.setTemplate("");
               this.e.a = TextGame.ah;
               return;
            }
            break;
         case 8001:
            this.a.checkTimeUseImg();
            if (this.a.getTemplate().equals("")) {
               this.b = false;
               this.c.onCancelChat();
            }
      }
   }
}
