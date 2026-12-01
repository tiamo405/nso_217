package nso.net;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.screen.SelectCharScr;
import nso.screen.SelectServerScr;

public final class AutoAccLogin {
   private static final String FILE = "/acc.txt";
   private static final String SLOT_PROP = "mer.slot";
   private static boolean loaded;
   private static boolean armed;
   private static String user = "";
   private static String pass = "";
   private static int slot = 1;
   private static int server = -1;
   private static boolean loginSent;
   private static boolean charSent;

   private AutoAccLogin() {
   }

   public static void tryLogin(SelectServerScr var0) {
      if (!loginSent) {
         ensureLoaded();
         if (armed) {
            if (var0 != null && GameCanvas.currentScreen == var0) {
               if (GameMidlet.l != null && GameMidlet.l.length != 0) {
                  if (!serverInRange(GameMidlet.l.length)) {
                     disable("server " + server + " ngoai dai 1.." + GameMidlet.l.length);
                  } else {
                     loginSent = true;

                     try {
                        SelectServerScr.loadInfoIp(server - 1);
                        SelectServerScr.h = user;
                        SelectServerScr.i = pass;
                        System.out.println("[ACC] auto login user=\"" + user + "\" server=" + server + " slot=" + slot);
                        var0.perform(1003, null);
                     } catch (Throwable var2) {
                        System.out.println("[ACC] loi khi auto login: " + var2.getClass().getName());
                     }
                  }
               }
            }
         }
      }
   }

   public static void trySelectFirstChar(SelectCharScr var0) {
      if (!charHookBlocked()) {
         if (var0 != null && GameCanvas.currentScreen == var0) {
            if (var0.n != null) {
               int var1 = pickCharSlot(var0.n);
               if (var1 < 0) {
                  charSent = true;
                  System.out.println("[ACC] account chua co nhan vat -> giu flow tao nhan vat");
               } else {
                  charSent = true;

                  try {
                     var0.h = var1;
                     System.out.println("[ACC] auto chon nhan vat slot=" + var1 + " ten=\"" + var0.n[var1] + "\"");
                     var0.perform(1000, null);
                  } catch (Throwable var3) {
                     System.out.println("[ACC] loi khi auto chon nhan vat: " + var3.getClass().getName());
                  }
               }
            }
         }
      }
   }

   static boolean charHookBlocked() {
      return charSent || !loginSent || !armed || Relogin.isDisconnect;
   }

   static int pickCharSlot(String[] var0) {
      if (var0 == null) {
         return -1;
      } else {
         for (int var1 = 0; var1 < var0.length; var1++) {
            if (var0[var1] != null) {
               return var1;
            }
         }

         return -1;
      }
   }

   static boolean serverInRange(int var0) {
      return server >= 1 && server <= var0;
   }

   static int serverIndex() {
      return server - 1;
   }

   static boolean isArmed() {
      return armed;
   }

   static int readSlot(String var0) {
      if (var0 == null) {
         return 1;
      } else {
         String var1 = var0.trim();
         if (var1.length() == 0) {
            return 1;
         } else {
            int var2;
            try {
               var2 = Integer.parseInt(var1);
            } catch (Exception var4) {
               return 1;
            }

            return var2 < 1 ? 1 : var2;
         }
      }
   }

   static String pickLine(String var0, int var1) {
      if (var0 != null && var1 >= 1) {
         int var2 = 0;
         int var3 = 0;
         int var4 = var0.length();

         for (int var5 = 0; var5 <= var4; var5++) {
            if (var5 >= var4 || var0.charAt(var5) == '\n') {
               String var6 = var0.substring(var3, var5).trim();
               var3 = var5 + 1;
               if (var6.length() != 0) {
                  if (++var2 == var1) {
                     return var6;
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   static String[] parseLine(String var0) {
      if (var0 == null) {
         return null;
      } else {
         int var1 = var0.indexOf(44);
         if (var1 < 0) {
            return null;
         } else {
            int var2 = var0.indexOf(44, var1 + 1);
            if (var2 < 0) {
               return null;
            } else if (var0.indexOf(44, var2 + 1) >= 0) {
               return null;
            } else {
               String var3 = var0.substring(0, var1).trim();
               String var4 = var0.substring(var1 + 1, var2).trim();
               String var5 = var0.substring(var2 + 1).trim();
               return var3.length() != 0 && var4.length() != 0 && var5.length() != 0 ? new String[]{var3, var4, var5} : null;
            }
         }
      }
   }

   static int parseServer(String var0) {
      if (var0 == null) {
         return -1;
      } else {
         int var1;
         try {
            var1 = Integer.parseInt(var0.trim());
         } catch (Exception var3) {
            return -1;
         }

         return var1 < 1 ? -1 : var1;
      }
   }

   static boolean loadFrom(String var0, String var1) {
      loaded = true;
      armed = false;
      user = "";
      pass = "";
      server = -1;
      slot = readSlot(var1);
      if (var0 == null) {
         disable("khong doc duoc /acc.txt");
         return false;
      } else {
         String var2 = pickLine(stripBom(var0), slot);
         if (var2 == null) {
            disable("/acc.txt khong co dong " + slot);
            return false;
         } else {
            String[] var3 = parseLine(var2);
            if (var3 == null) {
               disable("dong " + slot + " sai dinh dang (can user,pass,so_server)");
               return false;
            } else {
               int var4 = parseServer(var3[2]);
               if (var4 < 0) {
                  disable("dong " + slot + " co so server khong hop le");
                  return false;
               } else {
                  user = var3[0];
                  pass = var3[1];
                  server = var4;
                  armed = true;
                  return true;
               }
            }
         }
      }
   }

   static void resetForTest() {
      loaded = false;
      armed = false;
      user = "";
      pass = "";
      slot = 1;
      server = -1;
      loginSent = false;
      charSent = false;
   }

   static void markLoginSentForTest() {
      loginSent = true;
   }

   private static void ensureLoaded() {
      if (!loaded) {
         loadFrom(readResource(), readProperty());
      }
   }

   private static String readProperty() {
      String var0 = readMidletProperty();
      if (var0 != null && var0.trim().length() > 0) {
         return var0;
      } else {
         try {
            return System.getProperty("mer.slot");
         } catch (Throwable var2) {
            return null;
         }
      }
   }

   private static String readMidletProperty() {
      try {
         return GameMidlet.g == null ? null : GameMidlet.g.getAppProperty("mer.slot");
      } catch (Throwable var1) {
         return null;
      }
   }

   private static String readResource() {
      InputStream var0 = null;

      Object var1;
      try {
         var0 = "".getClass().getResourceAsStream("/acc.txt");
         if (var0 != null) {
            ByteArrayOutputStream var17 = new ByteArrayOutputStream();
            byte[] var18 = new byte[512];

            int var3;
            while ((var3 = var0.read(var18)) > 0) {
               var17.write(var18, 0, var3);
            }

            return new String(var17.toByteArray(), "UTF-8");
         }

         var1 = null;
      } catch (Throwable var15) {
         return null;
      } finally {
         try {
            if (var0 != null) {
               var0.close();
            }
         } catch (Throwable var14) {
         }
      }

      return (String)var1;
   }

   private static String stripBom(String var0) {
      return var0 != null && var0.length() > 0 && var0.charAt(0) == '\ufeff' ? var0.substring(1) : var0;
   }

   private static void disable(String var0) {
      armed = false;
      System.out.println("[ACC] tat auto login: " + var0 + " -> giu man dang nhap tay");
   }
}
