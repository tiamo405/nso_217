package nso.net;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import javax.microedition.io.Connector;
import javax.microedition.io.HttpConnection;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.auto.Code;
import nso.graphics.mGraphics;
import nso.persistence.RMS;
import nso.protocol.Controller;
import nso.resource.TextGame;
import nso.screen.LoginScr;
import nso.screen.NewScr;
import nso.ui.Command1;

public class Client implements Runnable {
   private static SocketChannel clientChannel = null;
   private static String key;
   private static String deviceId;
   private static boolean isSuccess;
   private static boolean isStart = false;
   public static Client gI = new Client();
   private static boolean isGet;
   private static String url;
   private static String port;
   private static long lastimeAlive;
   private static volatile boolean serverListFetching;
   private static volatile boolean serverListReady;
   private static volatile String serverListText;
   private static final String FALLBACK_SERVER_LIST = "NSO:180.93.114.122:14444:0:0";

   public static void access$0() {
   }

   public void start() {
      String var1;
      if ((var1 = connect(mGraphics.svurl)).equals("")) {
         String var2 = "Không thể kết nối, xin kiểm tra lại GPRS/3G/Wifi.";
         GameCanvas.startOKDlg(var2, new Command1("OK", GameCanvas.instance, 2042002, null));
      } else {
         String[] var3 = var1.split(":");
         url = var3[0];
         port = var3[1];
      }

      if (!isStart) {
         isStart = true;
         isGet = false;
         new Thread(this).start();
      }
   }

   private static String connect(String var0) {
      try {
         HttpConnection var1;
         (var1 = (HttpConnection)Connector.open(var0)).setRequestMethod("GET");
         var1.setRequestProperty("Content-Type", "text/plain");
         var1.setRequestProperty("Connection", "close");
         String var2 = "";
         if (var1.getResponseCode() == 200) {
            InputStream var3 = var1.openInputStream();
            int var4;
            if ((var4 = (int)var1.getLength()) != -1) {
               byte[] var5 = new byte[var4];
               var3.read(var5, 0, var4);
               var2 = new String(var5, "UTF-8");
            }

            var3.close();
         }

         var1.close();
         return var2;
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   public static String generateDeviceId() {
      String var0 = System.getProperty("os.name") + System.getProperty("os.arch") + System.getProperty("user.name") + System.getenv("PROCESSOR_IDENTIFIER");
      UUID var1 = UUID.nameUUIDFromBytes(var0.getBytes());
      return var1.toString();
   }

   public static String readfile(String var0) {
      try {
         Path var1 = Paths.get(var0);
         byte[] var2 = Files.readAllBytes(var1);
         return new String(var2);
      } catch (Exception var3) {
         return "";
      }
   }

   public static String getDeviceID() {
      return "FAKE-DEVICE-ID-123456789";
   }

   private static void connectToServer(String var0, int var1) throws IOException {
      InetSocketAddress var2 = new InetSocketAddress(var0, var1);
      clientChannel = SocketChannel.open(var2);
      clientChannel.socket().setKeepAlive(true);
      System.out.println("Connected to server at " + var0 + ":" + var1);
   }

   private static void sendActivationMessage() throws IOException {
      System.out.println("Bypassed sendActivationMessage()");
   }

   private static void closeGame() {
   }

   private static void readServerResponse() throws IOException {
      ByteBuffer var0 = ByteBuffer.allocate(256);
      int var1 = clientChannel.read(var0);
      System.out.println("byteRead " + var1);
      if (var1 == -1) {
         closeConnection();
         closeGame();
         GameCanvas.startOKDlg("Mất kết nối với máy chủ", new Command1("OK", GameCanvas.instance, 2042002, null));
      } else if (var1 > 0) {
         String var2 = new String(var0.array(), 0, var1, "UTF-8");
         System.out.println("Received response: " + var2);
         String[] var3 = var2.trim().split("\\|");
         String var4 = var3[0];
         String var5 = var3[1];
         if (var4.equals("0")) {
            ByteArrayOutputStream var6 = new ByteArrayOutputStream();
            DataOutputStream var7 = new DataOutputStream(var6);
            var7.writeUTF(key);
            var7.writeUTF(deviceId);
            var7.flush();
            var6.flush();
            RMS.saveRMS("data_key", var6.toByteArray());
            GameCanvas.startOKDlg(var5, new Command1("OK", GameCanvas.instance, 2024, null));
         } else {
            GameCanvas.startOKDlg(var5, new Command1("OK", GameCanvas.instance, 2042002, null));
         }
      } else {
         System.out.println("No response from server");
      }
   }

   public static void loadChatFromMultipleLinks() {
      NewScr.listText.addElement("NST");
   }

   private static void startKeepAliveTask() {
   }

   private static void sendKeepAliveMessage() throws IOException {
      System.out.println("Bypassed sendKeepAliveMessage()");
   }

   public void sendDataMessage() {
      try {
         String var1 = "GET_DATA|" + LoginScr.version + "-" + key + "|ADMIN";
         ByteBuffer var2 = ByteBuffer.wrap(var1.getBytes("UTF-8"));
         clientChannel.write(var2);
         System.out.println("Sent data message: " + var1);
         readServerResponse_DATA();
      } catch (Exception var3) {
      }
   }

   public static void fakeStart() {
      String var0 = fetchServerList();
      loadChatFromMultipleLinks();
      GameCanvas.aj = null;
      String var1 = applyFetchedServerList(var0);
      if (var1 != null) {
         GameCanvas.startWaitDlg(var1);
      }
   }

   static String applyFetchedServerList(String var0) {
      if (var0 == null) {
         return applyServerList(FALLBACK_SERVER_LIST);
      } else {
         String var1 = applyServerList(var0);
         return var1 == null ? null : "Danh sách máy chủ: " + var1;
      }
   }

   public static boolean refreshServerList() {
      if (!beginServerListRefresh()) {
         return false;
      } else {
         new Thread(new ServerListFetcher()).start();
         return true;
      }
   }

   static synchronized boolean beginServerListRefresh() {
      if (serverListFetching) {
         return false;
      } else {
         serverListFetching = true;
         serverListReady = false;
         serverListText = null;
         return true;
      }
   }

   static void deliverServerList(String var0) {
      serverListText = var0;
      serverListReady = true;
   }

   public static boolean isServerListReady() {
      return serverListReady;
   }

   public static String applyServerListResult() {
      String var0;
      synchronized (Client.class) {
         if (!serverListReady) {
            return null;
         }

         var0 = serverListText;
         serverListText = null;
         serverListReady = false;
         serverListFetching = false;
      }

      return applyFetchedServerList(var0);
   }

   // Server cố định, không tải danh sách từ tea.nsotien.com nữa
   static String fetchServerList() {
      return FALLBACK_SERVER_LIST;
   }

   static String applyServerList(String var0) {
      String[] var1;
      String[] var2;
      short[] var3;
      byte[] var4;
      int[] var5;
      try {
         String[] var6 = Code.split_string(var0, ",");
         var1 = new String[var6.length];
         var2 = new String[var6.length];
         var3 = new short[var6.length];
         var4 = new byte[var6.length];
         var5 = new int[var6.length];

         for (int var7 = 0; var7 < var6.length; var5[var7] = var7++) {
            String[] var8 = Code.split_string(var6[var7].trim(), ":");
            if (var8.length < 4) {
               throw new Exception("dòng " + (var7 + 1) + " thiếu trường");
            }

            var1[var7] = var8[0];
            var2[var7] = var8[1];
            var3[var7] = Short.parseShort(var8[2]);
            var4[var7] = Byte.parseByte(var8[3]);
         }
      } catch (Exception var10) {
         return "sai định dạng, giữ nguyên danh sách cũ (" + var10.getMessage() + ")";
      }

      GameMidlet.l = var1;
      GameMidlet.m = var2;
      GameMidlet.n = var3;
      GameMidlet.o = var4;
      GameMidlet.q = var5;

      try {
         GameMidlet.saveIP();
         RMS.clearRMS();
         GameCanvas.checkTimeUseImg();
         GameCanvas.ag.update();
         return null;
      } catch (Exception var9) {
         return "đã đổi được danh sách nhưng áp dụng lỗi (" + var9.getMessage() + ")";
      }
   }

   private static void readServerResponse_DATA() throws IOException {
      ByteBuffer var0 = ByteBuffer.allocate(2048);
      int var1 = clientChannel.read(var0);
      if (var1 > 0) {
         String var2 = new String(var0.array(), 0, var1, "UTF-8");
         String[] var3 = var2.split("\\|");
         int var4 = Integer.parseInt(var3[0]);
         String var5 = var3[1];
         if (var4 == 0) {
            GameCanvas.startOKDlg(var5, new Command1("OK", GameCanvas.instance, 2042002, null));
         } else {
            String[] var6 = var5.split("\n");
            System.out.println("size arr2 " + var6.length);
            Controller.isVersion = var6[0].trim().equals("1");
            if (Controller.isVersion) {
               String var7 = var6[1];
               String var8 = var6[2];
               String var9 = var6[3];
               System.out.println("Server: " + var7);
               System.out.println("Text1: " + var8);
               System.out.println("Text2 (arr_length): " + var9);
               int var10 = Integer.parseInt(var9);
               StringBuffer var11 = new StringBuffer();

               for (int var12 = 0; var12 < var10; var12++) {
                  var11.append(var6[4 + var12]).append("\n");
               }

               String var18 = var6[var10 + 4];
               String var13 = var6[var10 + 5];
               System.out.println("Text3: " + var18);
               System.out.println("Text4: " + var13);
               NewScr.listText.addElement(var8);
               NewScr.listText.addElement(var11.toString());
               NewScr.listText.addElement(var18);
               GameCanvas.aj = null;

               try {
                  String[] var14 = Code.split_string(var7, ",");
                  GameMidlet.l = new String[var14.length];
                  GameMidlet.m = new String[var14.length];
                  GameMidlet.n = new short[var14.length];
                  GameMidlet.o = new byte[var14.length];
                  GameMidlet.q = new int[var14.length];

                  for (int var15 = 0; var15 < var14.length; GameMidlet.q[var15] = var15++) {
                     String[] var16 = Code.split_string(var14[var15].trim(), ":");
                     GameMidlet.l[var15] = var16[0];
                     GameMidlet.m[var15] = var16[1];
                     GameMidlet.n[var15] = Short.parseShort(var16[2]);
                     GameMidlet.o[var15] = Byte.parseByte(var16[3]);
                  }

                  GameMidlet.saveIP();
                  RMS.clearRMS();
                  GameCanvas.checkTimeUseImg();
                  GameCanvas.ag.update();
               } catch (Exception var17) {
                  GameCanvas.startWaitDlg("Lỗi load danh sách server " + var17.getMessage());
               }
            } else {
               GameCanvas.startWaitDlg("Lỗi version ");
            }
         }
      }
   }

   private static void closeConnection() throws IOException {
      if (clientChannel != null && clientChannel.isOpen()) {
         clientChannel.close();
         clientChannel = null;
         System.out.println("Connection closed.");
      }
   }

   public void startActive() {
      try {
         if (clientChannel == null) {
            GameCanvas.startOKDlg("Máy chủ chưa được mở", new Command1("OK", GameCanvas.instance, 2042002, null));
            return;
         }

         GameCanvas.startOKDlg(TextGame.y);
         sendActivationMessage();
      } catch (Exception var2) {
      }
   }

   @Override
   public void run() {
      while (isStart) {
         try {
            if (clientChannel == null) {
               connectToServer(url, Integer.parseInt(port));
               startKeepAliveTask();
            } else {
               long var1 = System.currentTimeMillis();
               if (var1 - lastimeAlive > 10000L) {
                  lastimeAlive = var1;

                  try {
                     sendKeepAliveMessage();
                  } catch (IOException var5) {
                     System.out.println("Failed to send keep-alive message.");
                     closeConnection();
                     closeGame();
                     GameCanvas.startOKDlg("Mất kết nối với máy chủ", new Command1("OK", GameCanvas.instance, 2042002, null));
                     var5.printStackTrace();
                  }
               }

               try {
                  Thread.sleep(1000L);
               } catch (InterruptedException var4) {
                  var4.printStackTrace();
               }
            }

            Thread.sleep(100L);
         } catch (Exception var6) {
         }
      }
   }
}
