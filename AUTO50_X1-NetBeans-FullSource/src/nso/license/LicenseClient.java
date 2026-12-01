package nso.license;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.URL;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Base64;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import nso.util.Log;

class LicenseClient {
   static final int OK = 0;
   static final int TRANSIENT = 1;
   static final int REJECTED = 2;
   private static final char[] HEX = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
   private static final byte[] REQ_DOMAIN = new byte[]{80, 66, 77, 79, 68, 45, 82, 69, 81, 45, 86, 49, 0};
   private static final String[] EXTRA_ROOTS = new String[]{
      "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"
   };
   private static volatile SSLSocketFactory pinnedFactory;
   private static volatile boolean pinnedTried;

   private static SSLSocketFactory sslFactory() {
      if (pinnedTried) {
         return pinnedFactory;
      } else {
         synchronized (LicenseClient.class) {
            if (pinnedTried) {
               return pinnedFactory;
            } else {
               pinnedTried = true;

               try {
                  KeyStore var1 = KeyStore.getInstance(KeyStore.getDefaultType());
                  var1.load(null, null);
                  TrustManagerFactory var2 = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                  var2.init((KeyStore)null);
                  int var3 = 0;
                  TrustManager[] var4 = var2.getTrustManagers();

                  for (int var5 = 0; var5 < var4.length; var5++) {
                     if (var4[var5] instanceof X509TrustManager) {
                        X509Certificate[] var6 = ((X509TrustManager)var4[var5]).getAcceptedIssuers();

                        for (int var7 = 0; var7 < var6.length; var7++) {
                           var1.setCertificateEntry("sys" + var3++, var6[var7]);
                        }
                     }
                  }

                  CertificateFactory var13 = CertificateFactory.getInstance("X.509");

                  for (int var14 = 0; var14 < EXTRA_ROOTS.length; var14++) {
                     byte[] var16 = Base64.getMimeDecoder().decode(EXTRA_ROOTS[var14]);
                     var1.setCertificateEntry("pin" + var14, var13.generateCertificate(new ByteArrayInputStream(var16)));
                  }

                  TrustManagerFactory var15 = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                  var15.init(var1);

                  SSLContext var17;
                  try {
                     var17 = SSLContext.getInstance("TLSv1.2");
                  } catch (Exception var10) {
                     var17 = SSLContext.getInstance("TLS");
                  }

                  var17.init(null, var15.getTrustManagers(), null);
                  pinnedFactory = var17.getSocketFactory();
                  Log.license("L13_TRUSTSTORE_OK n=" + var3);
               } catch (Exception var11) {
                  Log.license("E22_TRUSTSTORE cls=" + var11.getClass().getName());
                  pinnedFactory = null;
               }

               return pinnedFactory;
            }
         }
      }
   }

   static LicenseClient.HttpResult activate(String var0, String var1, String var2, byte[] var3, byte[] var4) {
      String var5 = buildActivateJson(var0, var1, var2, var3, var4);
      return doPost("/activate", var5);
   }

   static LicenseClient.HttpResult heartbeat(String var0, int var1, String var2, long var3, byte[] var5) {
      String var6 = buildHeartbeatJson(var0, var1, var2, var3, var5);
      return doPost("/heartbeat", var6);
   }

   static void logout(String var0, String var1) {
      StringBuilder var2 = new StringBuilder(128);
      var2.append("{\"session_token\":\"");
      escapeAppend(var2, var0);
      var2.append("\",\"artifact_id\":\"");
      escapeAppend(var2, var1);
      var2.append("\"}");
      doPost("/logout", var2.toString());
   }

   private static String kind(String var0) {
      if ("/activate".equals(var0)) {
         return "ACTIVATE";
      } else {
         return "/heartbeat".equals(var0) ? "HEARTBEAT" : "LOGOUT";
      }
   }

   private static LicenseClient.HttpResult doPost(String var0, String var1) {
      LicenseClient.HttpResult var2 = new LicenseClient.HttpResult();
      HttpsURLConnection var3 = null;
      String var4 = kind(var0);
      Log.license("L10_HTTP_START_" + var4);

      LicenseClient.HttpResult var17;
      try {
         char[] var5 = BuildLicense.endpointHost();
         char[] var32 = BuildLicense.endpointPath();
         StringBuilder var7 = new StringBuilder(64);
         var7.append("https://");
         var7.append(var5);
         var7.append(var32);
         var7.append(var0);
         Arrays.fill(var5, '\u0000');
         Arrays.fill(var32, '\u0000');
         URL var8 = new URL(var7.toString());
         if (!"https".equals(var8.getProtocol())) {
            Log.license("E10_URL " + var4);
            return var2;
         }

         byte[] var9 = var1.getBytes("UTF-8");

         try {
            MessageDigest var10 = MessageDigest.getInstance("SHA-256");
            var10.update(REQ_DOMAIN);
            var2.requestHash = var10.digest(var9);
         } catch (Exception var26) {
            Log.license("E21_REQUEST_HASH " + var4 + " cls=" + var26.getClass().getName());
            return var2;
         }

         try {
            var3 = (HttpsURLConnection)var8.openConnection();
            SSLSocketFactory var34 = sslFactory();
            if (var34 != null) {
               var3.setSSLSocketFactory(var34);
            }

            var3.setRequestMethod("POST");
            var3.setDoOutput(true);
            var3.setInstanceFollowRedirects(false);
            var3.setConnectTimeout(10000);
            var3.setReadTimeout(10000);
            var3.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            var3.setRequestProperty("Accept", "application/json");
            OutputStream var38 = var3.getOutputStream();
            var38.write(var9);
            var38.flush();
            var38.close();
            Log.license("L11_HTTP_CONNECTED " + var4);
            int var12 = var3.getResponseCode();
            if (var12 != 200) {
               var2.status = classifyHttp(var12);
               Log.license(httpCode(var12) + " " + var4 + " status=" + var12);
               return var2;
            }

            Log.license("L12_HTTP_200 " + var4);
            InputStream var13 = var3.getInputStream();
            byte[] var14 = new byte[4096];
            int var15 = 0;

            int var16;
            while (var15 < 4096 && (var16 = var13.read(var14, var15, 4096 - var15)) != -1) {
               var15 += var16;
            }

            if (var15 != var14.length || var13.read() == -1) {
               var13.close();
               if (var15 == 0) {
                  Log.license("E19_BODY_EMPTY " + var4);
                  return var2;
               }

               byte[] var40 = new byte[var15];
               System.arraycopy(var14, 0, var40, 0, var15);
               var2.body = var40;
               var2.status = 0;
               return var2;
            }

            var13.close();
            Log.license("E20_BODY_TOO_LARGE " + var4);
            var17 = var2;
         } catch (SSLException var27) {
            Log.license("E11_TLS " + var4 + " cls=" + var27.getClass().getName());
            return var2;
         } catch (InterruptedIOException var28) {
            var2.status = 1;
            Log.license(timeoutCode(var28) + " " + var4 + " cls=" + var28.getClass().getName());
            return var2;
         } catch (IOException var29) {
            var2.status = 1;
            Log.license("E14_IO " + var4 + " cls=" + var29.getClass().getName());
            return var2;
         }
      } catch (Exception var30) {
         Log.license("E14_IO " + var4 + " cls=" + var30.getClass().getName());
         return var2;
      } finally {
         if (var3 != null) {
            var3.disconnect();
         }
      }

      return var17;
   }

   private static int classifyHttp(int var0) {
      return var0 != 408 && var0 != 429 && var0 < 500 ? 2 : 1;
   }

   private static String httpCode(int var0) {
      if (var0 >= 300 && var0 < 400) {
         return "E15_HTTP_3XX";
      } else if (var0 == 429) {
         return "E17_HTTP_429";
      } else if (var0 >= 500) {
         return "E18_HTTP_5XX";
      } else {
         return var0 >= 400 ? "E16_HTTP_4XX" : "E16_HTTP_4XX";
      }
   }

   private static String timeoutCode(Exception var0) {
      String var1 = var0.getMessage();
      return var1 != null && var1.toLowerCase().indexOf("connect") >= 0 ? "E12_CONNECT_TIMEOUT" : "E13_READ_TIMEOUT";
   }

   private static String buildActivateJson(String var0, String var1, String var2, byte[] var3, byte[] var4) {
      StringBuilder var5 = new StringBuilder(512);
      var5.append("{\"protocol\":1");
      var5.append(",\"product_uid\":\"");
      escapeAppend(var5, BuildLicense.productUid());
      var5.append("\",\"artifact_id\":\"");
      escapeAppend(var5, BuildLicense.artifactId());
      var5.append("\",\"artifact_credential\":\"");
      var5.append(bytesToHex(var4));
      var5.append("\",\"client_instance_id\":\"");
      escapeAppend(var5, var2);
      var5.append("\",\"hwid_digest\":\"");
      escapeAppend(var5, var0);
      var5.append("\",\"hwid_scheme\":\"");
      escapeAppend(var5, var1);
      var5.append("\",\"app_version\":\"");
      escapeAppend(var5, BuildLicense.version());
      var5.append("\",\"request_nonce\":\"");
      var5.append(bytesToHex(var3));
      var5.append("\"}");
      return var5.toString();
   }

   private static String buildHeartbeatJson(String var0, int var1, String var2, long var3, byte[] var5) {
      StringBuilder var6 = new StringBuilder(512);
      var6.append("{\"protocol\":1");
      var6.append(",\"product_uid\":\"");
      escapeAppend(var6, BuildLicense.productUid());
      var6.append("\",\"artifact_id\":\"");
      escapeAppend(var6, BuildLicense.artifactId());
      var6.append("\",\"session_token\":\"");
      escapeAppend(var6, var0);
      var6.append("\",\"generation\":");
      var6.append(var1);
      var6.append(",\"hwid_digest\":\"");
      escapeAppend(var6, var2);
      var6.append("\",\"sequence\":");
      var6.append(var3);
      var6.append(",\"request_nonce\":\"");
      var6.append(bytesToHex(var5));
      var6.append("\"}");
      return var6.toString();
   }

   private static String bytesToHex(byte[] var0) {
      char[] var1 = new char[var0.length * 2];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2 * 2] = HEX[var0[var2] >> 4 & 15];
         var1[var2 * 2 + 1] = HEX[var0[var2] & 15];
      }

      return new String(var1);
   }

   private static void escapeAppend(StringBuilder var0, String var1) {
      for (int var2 = 0; var2 < var1.length(); var2++) {
         char var3 = var1.charAt(var2);
         if (var3 == '"') {
            var0.append("\\\"");
         } else if (var3 == '\\') {
            var0.append("\\\\");
         } else {
            var0.append(var3);
         }
      }
   }

   static final class HttpResult {
      int status = 2;
      byte[] body;
      byte[] requestHash;
   }
}
