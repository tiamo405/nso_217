package nso.license;

public class BuildLicense {
   private static final char[] PRODUCT_UID = new char[]{'M', 'O', 'D', '_', 'P', 'B', '_', 'A', 'U', 'T', 'O', '5', '0'};
   private static final char[] ARTIFACT_ID = new char[]{
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0'
   };
   private static final char[] BUILD_ID = new char[]{
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '-',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0',
      '0'
   };
   private static final char[] VERSION = new char[]{'1', '.', '0', '.', '0'};

   private static byte[] shardA() {
      return new byte[32];
   }

   private static byte[] shardB() {
      return new byte[32];
   }

   private static byte[] shardC() {
      return new byte[32];
   }

   static byte[] reconstructCredential() {
      byte[] var0 = shardA();
      byte[] var1 = shardB();
      byte[] var2 = shardC();
      byte[] var3 = new byte[var0.length];

      for (int var4 = 0; var4 < var3.length; var4++) {
         var3[var4] = (byte)(var0[var4] ^ var1[var4] ^ var2[var4]);
         var0[var4] = 0;
         var1[var4] = 0;
         var2[var4] = 0;
      }

      return var3;
   }

   static char[] endpointHost() {
      return new char[]{'l', 'i', 's', 't', 'p', 'b', '.', 'n', 's', 'o', 't', 'i', 'e', 'n', '.', 'c', 'o', 'm'};
   }

   static char[] endpointPath() {
      return new char[]{'/', 'a', 'p', 'i', '/', 'v', '1', '/', 'p', 'b', '/', 'm', 'o', 'd'};
   }

   static String productUid() {
      return new String(PRODUCT_UID);
   }

   static String artifactId() {
      return new String(ARTIFACT_ID);
   }

   static String version() {
      return new String(VERSION);
   }
}
