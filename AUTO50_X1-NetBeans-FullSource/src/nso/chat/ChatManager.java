package nso.chat;

import nso.app.GameCanvas;
import nso.model.Char;
import nso.resource.TextGame;
import nso.util.MyVector;

public final class ChatManager {
   public MyVector a = new MyVector();
   private static ChatManager h;
   public int b = 0;
   public static boolean c;
   public static boolean d;
   public static boolean e;
   public static boolean f;
   public static boolean blockPublic;
   public static boolean blockNotify;
   public static boolean hideIngameName;
   public MyVector g = new MyVector();

   public static String hideAuthor(String var0) {
      Char var1 = Char.getMyChar();
      return hideIngameName && var1 != null && var0 != null && var0.equals(var1.cName) ? "nsotientv" : var0;
   }

   public static boolean shouldBlockNotify(String var0) {
      return blockNotify;
   }

   public static boolean isBlockAll() {
      return c && d && blockNotify && blockPublic;
   }

   public static void setBlockAll(boolean var0) {
      c = var0;
      d = var0;
      blockNotify = var0;
      blockPublic = var0;
   }

   public final void switchToNextTab() {
      this.b++;
      if (this.b > this.a.size() - 1) {
         this.b = 0;
      }
   }

   public final void switchToPreviousTab() {
      this.b--;
      if (this.b < 0) {
         this.b = this.a.size() - 1;
      }
   }

   public final void switchToTab(int var1) {
      this.b = var1;
   }

   public final void switchToTab(ChatTab var1) {
      this.b = this.a.indexOf(var1);
   }

   public final void switchToLastTab() {
      this.b = this.a.size() - 1;
   }

   public static ChatManager gI() {
      return h == null ? (h = new ChatManager()) : h;
   }

   public ChatManager() {
      this.a.addElement(new ChatTab(TextGame.oi[0], 0));
      this.a.addElement(new ChatTab(TextGame.oj[0], 1));
      this.a.addElement(new ChatTab(TextGame.ok[0], 3));
      this.a.addElement(new ChatTab(TextGame.ol[0], 4));
      ChatTab var1;
      (var1 = this.findTab(TextGame.ok[0])).addInfo("c8" + TextGame.ok[1]);
      var1.addInfo("c8" + TextGame.ok[2]);
      var1.addInfo("c8" + TextGame.ok[3]);
      this.findTab(TextGame.oj[0]).addInfo("c8" + TextGame.oj[1]);
      this.findTab(TextGame.ol[0]).addInfo("c8" + TextGame.ol[1]);
      this.findTab(TextGame.oi[0]).addInfo("c8" + TextGame.oi[1]);
   }

   public final ChatTab findTab(String var1) {
      for (int var2 = 0; var2 < this.a.size(); var2++) {
         ChatTab var3;
         if ((var3 = (ChatTab)this.a.elementAt(var2)).b.equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   public final void addChat(String var1, String var2, String var3) {
      ChatTab var4;
      if ((var4 = this.findTab(var1)) == null) {
         var4 = this.addNewTab(var1);
      }

      var4.addChat(var2, var3);
   }

   public final ChatTab getCurrentChatTab() {
      return (ChatTab)this.a.elementAt(this.b);
   }

   public final ChatTab addNewTab(String var1) {
      ChatTab var2 = new ChatTab(var1, 2);
      if (!GameCanvas.g) {
         var2.addInfo("c2" + TextGame.oh);
      }

      this.a.addElement(var2);
      return var2;
   }

   public final void addWaitList(String var1) {
      for (int var2 = 0; var2 < this.g.size(); var2++) {
         if (((String)this.g.elementAt(var2)).equals(var1)) {
            return;
         }
      }

      this.g.addElement(var1);
   }

   public final boolean findWaitPerson(String var1) {
      for (int var2 = 0; var2 < this.g.size(); var2++) {
         if (((String)this.g.elementAt(var2)).equals(var1)) {
            return true;
         }
      }

      return false;
   }

   public final void removeFromWaitList(String var1) {
      for (int var2 = 0; var2 < this.g.size(); var2++) {
         if (((String)this.g.elementAt(var2)).equals(var1)) {
            this.g.removeElementAt(var2);
            return;
         }
      }
   }

   public static void clear() {
      h = null;
   }
}
