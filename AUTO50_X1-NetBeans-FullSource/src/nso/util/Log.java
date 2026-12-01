package nso.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import nso.effect.Effect;
import nso.model.Char;
import nso.screen.GameScr;
import nso.world.Mob;
import nso.world.TileMap;

public final class Log {
   public static final String TAG = "base";
   public static boolean ON = flag("pb.log.on", false);
   public static boolean MAP = flag("pb.log.map", false);
   public static boolean MOB = flag("pb.log.mob", false);
   public static boolean ITEM = flag("pb.log.item", false);
   public static boolean BUFF = flag("pb.log.buff", false);
   public static boolean TASK1011 = flag("pb.log.task1011", false);
   public static boolean FASHION = flag("pb.log.fashion", false);
   public static boolean LOGIN = flag("pb.log.login", false);
   public static boolean LOCDO = flag("pb.log.locdo", false);
   public static boolean AS50 = flag("pb.log.as50", false);
   public static boolean LICENSE = flag("pb.log.license", false);
   private static final int C_MAP = 0;
   private static final int C_MOB = 1;
   private static final int C_ITEM = 2;
   private static final int C_BUFF = 3;
   private static final int C_TASK1011 = 4;
   private static final int C_FASHION = 5;
   private static final int C_LOGIN = 6;
   private static final int C_LOCDO = 7;
   private static final int C_AS50 = 8;
   private static final int C_LICENSE = 9;
   private static final String[] FILE = new String[]{"map", "mob", "item", "buff", "task1011", "fashion", "login", "locdo", "as50", "license"};
   private static final boolean[] PER_NICK = new boolean[]{true, true, true, true, true, true, true, true, true, false};
   public static String dir = resolveDir();
   private static final String DIR_MAC_DINH = "D:/VSCODE/SOURCE_PHIEN_BAN/SOURCE_PB_AUTO50";
   private static final PrintStream[] OUT = new PrintStream[FILE.length];
   private static final String[] OWNER = new String[FILE.length];
   private static final long[] LAST = new long[FILE.length];
   private static final long TZ = 25200000L;
   private static volatile Thread buffMoveThread;
   private static volatile boolean buffMoveInProgress;
   private static volatile long buffMoveWatchUntil;
   private static volatile String buffMoveLabel = "";

   static boolean flag(String var0, boolean var1) {
      try {
         String var2 = System.getProperty(var0);
         if (var2 == null) {
            return var1;
         } else {
            var2 = var2.trim();
            if (var2.equalsIgnoreCase("true") || var2.equals("1")) {
               return true;
            } else {
               return !var2.equalsIgnoreCase("false") && !var2.equals("0") ? var1 : false;
            }
         }
      } catch (Throwable var3) {
         return var1;
      }
   }

   private static String resolveDir() {
      String var0 = tryDir(System.getProperty("pb.logdir"));
      if (var0 == null) {
         var0 = tryDir("D:/VSCODE/SOURCE_PHIEN_BAN/SOURCE_PB_AUTO50");
      }

      if (var0 == null) {
         var0 = tryDir(System.getProperty("user.home"));
      }

      if (var0 == null) {
         var0 = tryDir(System.getProperty("java.io.tmpdir"));
      }

      if (var0 == null) {
         var0 = tryDir(System.getProperty("user.dir"));
      }

      return var0 == null ? "." : var0;
   }

   private static String tryDir(String var0) {
      var0 = pick(var0);
      if (var0 == null) {
         return null;
      } else {
         while (var0.length() > 1 && (var0.endsWith("/") || var0.endsWith("\\"))) {
            var0 = var0.substring(0, var0.length() - 1);
         }

         try {
            File var1 = new File(var0);
            var1.mkdirs();
            if (!var1.isDirectory()) {
               return null;
            } else {
               File var2 = new File(var1, "pb_log_probe.tmp");
               FileOutputStream var3 = new FileOutputStream(var2);
               var3.close();
               var2.delete();
               return var0;
            }
         } catch (Throwable var4) {
            return null;
         }
      }
   }

   private static String pick(String var0) {
      return var0 != null && var0.trim().length() > 0 ? var0.trim() : null;
   }

   private Log() {
   }

   public static void map(String var0) {
      write(0, var0);
   }

   public static void mob(String var0) {
      write(1, var0);
   }

   public static void item(String var0) {
      write(2, var0);
   }

   public static void buff(String var0) {
      write(3, var0);
   }

   public static void beginBuffMoveTrace(String var0) {
      if (ON && BUFF) {
         buffMoveThread = Thread.currentThread();
         buffMoveInProgress = true;
         buffMoveLabel = var0 == null ? "?" : var0;
         buffMoveWatchUntil = System.currentTimeMillis() + 8000L;
         buff("[QTRACE] BEGIN " + buffMoveLabel);
      }
   }

   public static boolean isBuffMoveTraceThread() {
      return ON && BUFF && buffMoveInProgress && Thread.currentThread() == buffMoveThread && System.currentTimeMillis() <= buffMoveWatchUntil;
   }

   public static void endBuffMoveTrace() {
      if (Thread.currentThread() == buffMoveThread) {
         buffMoveInProgress = false;
      }
   }

   public static boolean isBuffMoveWatchActive() {
      return ON && BUFF && System.currentTimeMillis() <= buffMoveWatchUntil;
   }

   public static String buffMoveLabel() {
      return buffMoveLabel;
   }

   public static void task1011(String var0) {
      if (ON && TASK1011) {
         write0(4, var0);
      }
   }

   public static void fashion(String var0) {
      if (ON && FASHION) {
         write0(5, var0);
      }
   }

   public static void login(String var0) {
      if (ON && LOGIN) {
         write0(6, var0);
      }
   }

   public static void locdo(String var0) {
      if (LOCDO) {
         write0(7, var0);
      }
   }

   public static void as50(String var0) {
      if (AS50) {
         write0(8, var0);
      }
   }

   public static void license(String var0) {
      if (LICENSE) {
         try {
            System.out.println("[LIC] " + stamp(System.currentTimeMillis()) + " | " + var0);
         } catch (Throwable var2) {
         }

         write0(9, var0);
      }
   }

   public static String where() {
      try {
         Char var0 = Char.getMyChar();
         return "m" + TileMap.mapID + " k" + TileMap.zoneID + " (" + var0.cx1 + "," + var0.cy1 + ")";
      } catch (Throwable var1) {
         return "m? k? (?,?)";
      }
   }

   public static int mobAlive() {
      int var0 = 0;

      try {
         for (int var1 = 0; var1 < GameScr.vMob.size(); var1++) {
            Mob var2 = (Mob)GameScr.vMob.elementAt(var1);
            if (var2 != null && var2.hp > 0 && var2.status != 0 && var2.status != 1) {
               var0++;
            }
         }
      } catch (Throwable var3) {
      }

      return var0;
   }

   public static String effects(Char var0) {
      try {
         if (var0 == null) {
            return "(char null)";
         } else if (var0.by.size() == 0) {
            return "(khong co hieu ung)";
         } else {
            StringBuffer var1 = new StringBuffer();
            long var2 = System.currentTimeMillis() / 1000L;

            for (int var4 = 0; var4 < var0.by.size(); var4++) {
               Effect var5 = (Effect)var0.by.elementAt(var4);
               if (var5 != null && var5.e != null) {
                  if (var1.length() > 0) {
                     var1.append("; ");
                  }

                  var1.append("tpl=").append(var5.e.a).append(" loai=").append(var5.e.b).append(" con ").append(var5.c - (var2 - var5.b)).append("s");
               }
            }

            return var1.length() == 0 ? "(khong co hieu ung)" : var1.toString();
         }
      } catch (Throwable var6) {
         return "(loi doc hieu ung)";
      }
   }

   public static void boot() {
      map("=== MO CLIENT (base) - thu muc log: " + dir + " ===");
      bootAs50();
   }

   public static void bootAs50() {
      if (AS50) {
         as50("=== MO CLIENT (base) - kenh AUTO 50 BAT - thu muc log: " + dir + " ===");
      }
   }

   public static void bootTask1011() {
      if (TASK1011) {
         task1011("=== MO CLIENT (base) - kenh P3-1 BAT - thu muc log: " + dir + " ===");
      }
   }

   public static void close() {
      for (int var0 = 0; var0 < OUT.length; var0++) {
         closeCh(var0);
      }
   }

   private static void write(int var0, String var1) {
      if (ON) {
         write0(var0, var1);
      }
   }

   private static synchronized void write0(int var0, String var1) {
      try {
         PrintStream var2 = stream(var0);
         if (var2 != null) {
            long var3 = System.currentTimeMillis();
            long var5 = LAST[var0] == 0L ? 0L : var3 - LAST[var0];
            LAST[var0] = var3;
            var2.println(stamp(var3) + " +" + pad(var5, 5) + "ms | " + var1);
         }
      } catch (Throwable var7) {
      }
   }

   private static PrintStream stream(int var0) {
      boolean var1 = PER_NICK[var0];
      String var2 = var1 ? nick() : "";
      if (var1 && OUT[var0] != null && !var2.equals(OWNER[var0])) {
         closeCh(var0);
      }

      if (OUT[var0] == null) {
         try {
            String var3 = dir + File.separator + FILE[var0] + "_" + "base" + (var1 ? "_" + var2 : "") + ".txt";
            OUT[var0] = new PrintStream(new FileOutputStream(var3, false), true, "UTF-8");
            LAST[var0] = 0L;
            OWNER[var0] = null;
            OUT[var0].println("=== " + FILE[var0] + " | " + "base" + " | mo luc " + stamp(System.currentTimeMillis()) + " ===");
         } catch (Throwable var4) {
            OUT[var0] = null;
            return null;
         }
      }

      if (var1 && !var2.equals(OWNER[var0])) {
         OWNER[var0] = var2;
         OUT[var0].println("--- NICK: " + var2 + " ---");
      }

      return OUT[var0];
   }

   private static void closeCh(int var0) {
      try {
         if (OUT[var0] != null) {
            OUT[var0].close();
         }
      } catch (Throwable var2) {
      }

      OUT[var0] = null;
      OWNER[var0] = null;
      LAST[var0] = 0L;
   }

   private static String nick() {
      try {
         String var0 = Char.getMyChar().cName;
         if (var0 != null && var0.length() > 0) {
            StringBuffer var1 = new StringBuffer();

            for (int var2 = 0; var2 < var0.length(); var2++) {
               char var3 = var0.charAt(var2);
               if (var3 >= 'a' && var3 <= 'z' || var3 >= 'A' && var3 <= 'Z' || var3 >= '0' && var3 <= '9') {
                  var1.append(var3);
               }
            }

            if (var1.length() > 0) {
               return var1.toString();
            }
         }
      } catch (Throwable var4) {
      }

      return "x";
   }

   private static String stamp(long var0) {
      long var2 = (var0 + 25200000L) % 86400000L;
      return pad(var2 / 3600000L, 2) + ":" + pad(var2 / 60000L % 60L, 2) + ":" + pad(var2 / 1000L % 60L, 2) + "." + pad(var2 % 1000L, 3);
   }

   private static String pad(long var0, int var2) {
      String var3 = Long.toString(var0);

      while (var3.length() < var2) {
         var3 = "0" + var3;
      }

      return var3;
   }
}
