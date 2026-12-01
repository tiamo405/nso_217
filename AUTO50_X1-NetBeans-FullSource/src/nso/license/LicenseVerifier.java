package nso.license;

import java.nio.ByteBuffer;

class LicenseVerifier {
   static final int ACTION_ACTIVE = 0;
   static final int ACTION_STOP = 1;
   static final int ACTION_RETRY = 2;
   static final int ACTION_UPDATE = 3;
   private static final byte[] MAGIC = new byte[]{80, 66, 77, 79, 68, 45, 86, 49, 0};
   private static final int MAX_TEXT_LENGTH = 256;
   private static final int REQUEST_NONCE_LENGTH = 16;
   private static final int REQUEST_HASH_LENGTH = 32;
   private static final int SESSION_TOKEN_LENGTH = 32;

   static LicenseVerifier.VerifyResult parse(byte[] var0) {
      LicenseVerifier.VerifyResult var1 = new LicenseVerifier.VerifyResult();
      if (var0 != null && var0.length >= MAGIC.length + 1 + 1 + 2 + 2 + 4 + 2 + 2 + 8 + 8 + 4) {
         try {
            ByteBuffer var2 = ByteBuffer.wrap(var0);
            byte[] var3 = new byte[MAGIC.length];
            var2.get(var3);
            if (!constantTimeEqual(var3, MAGIC)) {
               return var1;
            }

            var1.protocol = readUnsignedByte(var2);
            var1.action = readUnsignedByte(var2);
            if (var1.protocol != 1 || var1.action < 0 || var1.action > 3) {
               return var1;
            }

            var1.productUid = readUtf8(var2, 256);
            var1.artifactId = readUtf8(var2, 256);
            var1.generation = readInt(var2);
            var1.requestNonce = readBytes(var2, 16, 16);
            var1.requestHash = readBytes(var2, 32, 32);
            var1.issuedAt = readLong(var2);
            var1.expiresAt = readLong(var2);
            var1.heartbeatInterval = readInt(var2);
            if (var2.hasRemaining()) {
               var1.sessionToken = readBytes(var2, 32, 32);
            }

            if (var2.hasRemaining()) {
               return var1;
            }

            var1.valid = true;
         } catch (Exception var4) {
            var1.valid = false;
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static int readUnsignedByte(ByteBuffer var0) {
      requireRemaining(var0, 1);
      return var0.get() & 0xFF;
   }

   private static int readUnsignedShort(ByteBuffer var0) {
      requireRemaining(var0, 2);
      return var0.getShort() & 65535;
   }

   private static int readInt(ByteBuffer var0) {
      requireRemaining(var0, 4);
      return var0.getInt();
   }

   private static long readLong(ByteBuffer var0) {
      requireRemaining(var0, 8);
      return var0.getLong();
   }

   private static String readUtf8(ByteBuffer var0, int var1) throws Exception {
      int var2 = readUnsignedShort(var0);
      if (var2 > 0 && var2 <= var1) {
         byte[] var3 = readRawBytes(var0, var2);
         return new String(var3, "UTF-8");
      } else {
         throw new Exception();
      }
   }

   private static byte[] readBytes(ByteBuffer var0, int var1, int var2) throws Exception {
      int var3 = readUnsignedShort(var0);
      if (var3 == var1 && var3 <= var2) {
         return readRawBytes(var0, var3);
      } else {
         throw new Exception();
      }
   }

   private static byte[] readRawBytes(ByteBuffer var0, int var1) {
      requireRemaining(var0, var1);
      byte[] var2 = new byte[var1];
      var0.get(var2);
      return var2;
   }

   private static void requireRemaining(ByteBuffer var0, int var1) {
      if (var1 < 0 || var0.remaining() < var1) {
         throw new IllegalArgumentException();
      }
   }

   private static boolean constantTimeEqual(byte[] var0, byte[] var1) {
      if (var0 != null && var1 != null && var0.length == var1.length) {
         int var2 = 0;

         for (int var3 = 0; var3 < var0.length; var3++) {
            var2 |= var0[var3] ^ var1[var3];
         }

         return var2 == 0;
      } else {
         return false;
      }
   }

   static class VerifyResult {
      boolean valid;
      int protocol;
      int action;
      String productUid;
      String artifactId;
      int generation;
      byte[] requestNonce;
      byte[] requestHash;
      long issuedAt;
      long expiresAt;
      int heartbeatInterval;
      byte[] sessionToken;
   }
}
