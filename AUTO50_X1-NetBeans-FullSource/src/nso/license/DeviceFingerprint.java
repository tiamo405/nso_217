package nso.license;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.security.MessageDigest;
import java.util.Arrays;
import nso.util.Log;

class DeviceFingerprint {
   private static final char[] SCHEME_CHARS = new char[]{'n', 's', 'o', 'z', '-', 'w', 'i', 'n', '-', 'v', '1'};
   private static final char[] SCHEME_MULTI = new char[]{'n', 's', 'o', 'z', '-', 'm', 'u', 'l', 't', 'i', '-', 'v', '1'};
   private static final char[] HEX = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
   private static volatile String cachedDigest;
   private static volatile String cachedScheme;

   static String getScheme() {
      String var0 = cachedScheme;
      return var0 != null ? var0 : new String(SCHEME_CHARS);
   }

   static String getDigest() {
      String var0 = cachedDigest;
      if (var0 != null) {
         return var0;
      } else {
         Log.license("L01_FP_START");
         String var1 = readMachineGuid();
         if (var1 != null) {
            String var3 = sha256(new String(SCHEME_CHARS) + ":" + var1);
            if (var3 != null) {
               cachedScheme = new String(SCHEME_CHARS);
               cachedDigest = var3;
               Log.license("L02_FP_OK");
            }

            return var3;
         } else {
            String var2 = fallbackDigest();
            if (var2 != null) {
               cachedScheme = new String(SCHEME_MULTI);
               cachedDigest = var2;
               Log.license("L02_FP_OK multi");
            }

            return var2;
         }
      }
   }

   private static String readMachineGuid() {
      String var0 = queryReg(true);
      if (var0 == null) {
         var0 = queryReg(false);
      }

      return var0;
   }

   private static String queryReg(boolean var0) {
      BufferedReader var1 = null;

      Object var8;
      try {
         ProcessBuilder var3 = var0
            ? new ProcessBuilder("reg", "query", "HKLM\\SOFTWARE\\Microsoft\\Cryptography", "/v", "MachineGuid", "/reg:64")
            : new ProcessBuilder("reg", "query", "HKLM\\SOFTWARE\\Microsoft\\Cryptography", "/v", "MachineGuid");
         var3.redirectErrorStream(true);
         Process var22 = var3.start();
         var1 = new BufferedReader(new InputStreamReader(var22.getInputStream()));
         String var4 = null;

         String var5;
         while ((var5 = var1.readLine()) != null) {
            var5 = var5.trim();
            if (var5.startsWith("MachineGuid")) {
               int var6 = var5.indexOf("REG_SZ");
               if (var6 >= 0) {
                  var4 = var5.substring(var6 + 6).trim();
               }
            }
         }

         int var24 = var22.waitFor();
         String var7 = var0 ? "reg64" : "regmac";
         if (var24 == 0) {
            if (var4 == null) {
               Log.license("E03_FP_PARSE " + var7);
            } else {
               Log.license("L01b_FP_REG_OK " + var7);
            }

            return var4;
         }

         Log.license("E02_FP_REG_EXIT " + var7 + " code=" + var24);
         var8 = null;
      } catch (Exception var20) {
         Log.license("E01_FP_REG_START " + (var0 ? "reg64" : "regmac") + " cls=" + var20.getClass().getName());
         Object var2 = null;
         return null;
      } finally {
         if (var1 != null) {
            try {
               var1.close();
            } catch (Exception var19) {
            }
         }
      }

      return (String)var8;
   }

   private static String fallbackDigest() {
      String var0 = loadHwidFile();
      if (var0 != null) {
         Log.license("L01c_FP_FILE_OK");
         return var0;
      } else {
         String var1 = collectSeed();
         if (var1 == null) {
            Log.license("E05_FP_EMPTY");
            return null;
         } else {
            String var2 = sha256(new String(SCHEME_MULTI) + ":" + var1);
            if (var2 != null) {
               saveHwidFile(var2, currentMarker());
            }

            return var2;
         }
      }
   }

   private static String collectSeed() {
      StringBuffer var0 = new StringBuffer();
      append(var0, "aid", androidSecureId());
      append(var0, "afp", androidBuildField("FINGERPRINT"));
      append(var0, "asn", androidBuildField("SERIAL"));
      append(var0, "amd", androidBuildField("MODEL"));
      append(var0, "cn", env("COMPUTERNAME"));
      append(var0, "ud", env("USERDOMAIN"));
      append(var0, "un", env("USERNAME"));
      append(var0, "uj", prop("user.name"));
      append(var0, "pi", env("PROCESSOR_IDENTIFIER"));
      append(var0, "hn", hostName());
      append(var0, "on", prop("os.name"));
      append(var0, "oa", prop("os.arch"));
      return var0.length() == 0 ? null : var0.toString();
   }

   private static String currentMarker() {
      StringBuffer var0 = new StringBuffer();
      append(var0, "aid", androidSecureId());
      append(var0, "amd", androidBuildField("MODEL"));
      append(var0, "cn", env("COMPUTERNAME"));
      append(var0, "un", env("USERNAME"));
      append(var0, "pi", env("PROCESSOR_IDENTIFIER"));
      append(var0, "hn", hostName());
      return var0.length() == 0 ? null : var0.toString();
   }

   private static void append(StringBuffer var0, String var1, String var2) {
      if (var2 != null) {
         var2 = var2.trim();
         if (var2.length() != 0 && !"unknown".equalsIgnoreCase(var2) && !"null".equalsIgnoreCase(var2)) {
            if (var0.length() > 0) {
               var0.append('|');
            }

            var0.append(var1).append('=').append(var2);
         }
      }
   }

   private static String prop(String var0) {
      try {
         return System.getProperty(var0);
      } catch (Throwable var2) {
         return null;
      }
   }

   private static String env(String var0) {
      try {
         return System.getenv(var0);
      } catch (Throwable var2) {
         return null;
      }
   }

   private static String hostName() {
      try {
         return InetAddress.getLocalHost().getHostName();
      } catch (Throwable var1) {
         return null;
      }
   }

   private static String androidSecureId() {
      try {
         Class var0 = Class.forName("android.app.ActivityThread");
         Object var1 = var0.getMethod("currentApplication").invoke(null);
         if (var1 == null) {
            return null;
         } else {
            Object var2 = var1.getClass().getMethod("getContentResolver").invoke(var1);
            if (var2 == null) {
               return null;
            } else {
               Class var3 = Class.forName("android.provider.Settings$Secure");
               Method var4 = var3.getMethod("getString", Class.forName("android.content.ContentResolver"), String.class);
               Object var5 = var4.invoke(null, var2, "android_id");
               return var5 != null ? var5.toString() : null;
            }
         }
      } catch (Throwable var6) {
         return null;
      }
   }

   private static String androidBuildField(String var0) {
      try {
         Class var1 = Class.forName("android.os.Build");
         Object var2 = var1.getField(var0).get(null);
         return var2 != null ? var2.toString() : null;
      } catch (Throwable var3) {
         return null;
      }
   }

   private static File hwidFile() {
      try {
         String var0 = prop("os.name");
         boolean var1 = var0 != null && var0.toLowerCase().indexOf("windows") >= 0;
         String var2;
         if (var1) {
            var2 = env("APPDATA");
            if (var2 == null || var2.length() == 0) {
               var2 = prop("user.home");
            }
         } else {
            var2 = prop("user.home");
         }

         return var2 != null && var2.length() != 0 ? new File(new File(var2, var1 ? "nst" : ".nst"), "hwid_pb") : null;
      } catch (Throwable var3) {
         return null;
      }
   }

   private static String loadHwidFile() {
      File var0 = hwidFile();
      if (var0 != null && var0.exists() && var0.isFile()) {
         FileInputStream var1 = null;

         Object var9;
         try {
            var1 = new FileInputStream(var0);
            byte[] var2 = new byte[512];
            int var26 = var1.read(var2);
            if (var26 <= 0) {
               return null;
            }

            String var4 = new String(var2, 0, var26, "UTF-8");
            int var5 = var4.indexOf(10);
            String var6 = (var5 >= 0 ? var4.substring(0, var5) : var4).trim();
            String var7 = var5 >= 0 ? var4.substring(var5 + 1).trim() : "";
            if (var6.length() != 64 || !isHex(var6)) {
               return null;
            }

            String var8 = currentMarker();
            if (var7.length() == 0 || var8 == null || var8.equals(var7)) {
               return var6;
            }

            try {
               var0.delete();
            } catch (Throwable var23) {
            }

            var9 = null;
         } catch (Throwable var24) {
            return null;
         } finally {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Exception var22) {
               }
            }
         }

         return (String)var9;
      } else {
         return null;
      }
   }

   private static void saveHwidFile(String var0, String var1) {
      File var2 = hwidFile();
      if (var2 != null && var0 != null && var0.length() != 0) {
         FileOutputStream var3 = null;

         try {
            File var4 = var2.getParentFile();
            if (var4 != null && !var4.exists()) {
               var4.mkdirs();
            }

            var3 = new FileOutputStream(var2, false);
            var3.write((var0 + "\n" + (var1 != null ? var1 : "")).getBytes("UTF-8"));
            var3.flush();
         } catch (Throwable var13) {
         } finally {
            if (var3 != null) {
               try {
                  var3.close();
               } catch (Exception var12) {
               }
            }
         }
      }
   }

   private static boolean isHex(String var0) {
      for (int var1 = 0; var1 < var0.length(); var1++) {
         char var2 = var0.charAt(var1);
         if ((var2 < '0' || var2 > '9') && (var2 < 'a' || var2 > 'f')) {
            return false;
         }
      }

      return true;
   }

   private static String sha256(String var0) {
      try {
         byte[] var1 = var0.getBytes("UTF-8");
         MessageDigest var2 = MessageDigest.getInstance("SHA-256");
         byte[] var3 = var2.digest(var1);
         Arrays.fill(var1, (byte)0);
         return toHex(var3);
      } catch (Exception var4) {
         Log.license("E04_FP_HASH cls=" + var4.getClass().getName());
         return null;
      }
   }

   private static String toHex(byte[] var0) {
      char[] var1 = new char[var0.length * 2];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2 * 2] = HEX[var0[var2] >> 4 & 15];
         var1[var2 * 2 + 1] = HEX[var0[var2] & 15];
      }

      return new String(var1);
   }
}
