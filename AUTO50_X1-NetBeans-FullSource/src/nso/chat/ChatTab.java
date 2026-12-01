package nso.chat;

import nso.graphics.mFont;
import nso.screen.GameScr;
import nso.util.MyVector;

public final class ChatTab {
   public int a;
   public String b;
   public MyVector c = new MyVector();

   public ChatTab(String var1, int var2) {
      this.b = var1;
      this.a = var2;
   }

   public final void addChat(String var1, String var2) {
      boolean var3 = false;
      if (GameScr.cu && ChatManager.gI().getCurrentChatTab() == this && GameScr.av == this.c.size() - 1) {
         var3 = true;
      }

      this.c.addElement("c3@" + var1);
      MyVector var4 = mFont.i.splitFontVector(var2, 160);

      for (int var5 = 0; var5 < var4.size(); var5++) {
         this.c.addElement("c0" + var4.elementAt(var5));
      }

      if (var3) {
         GameScr.gI().scrollDownAlert();
      }

      this.clear();
   }

   private void clear() {
      while (this.c.size() > 50) {
         this.c.removeElementAt(1);
      }
   }

   public final void addInfo(String var1) {
      boolean var2 = false;
      if (GameScr.cu && ChatManager.gI().getCurrentChatTab() == this && GameScr.av == this.c.size() - 1) {
         var2 = true;
      }

      MyVector var3 = mFont.i.splitFontVector(var1, 160);

      for (int var4 = 0; var4 < var3.size(); var4++) {
         this.c.addElement(var3.elementAt(var4));
      }

      if (var2) {
         GameScr.gI().scrollDownAlert();
      }

      this.clear();
   }
}
