package nso.persistence;

import javax.microedition.rms.RecordStore;

public final class RMS {
   public static void saveRMS(String var0, byte[] var1) {
      try {
         RecordStore var2;
         if ((var2 = RecordStore.openRecordStore("vj" + var0, true)).getNumRecords() > 0) {
            var2.setRecord(1, var1, 0, var1.length);
         } else {
            var2.addRecord(var1, 0, var1.length);
         }

         var2.closeRecordStore();
      } catch (Exception var3) {
      }
   }

   public static byte[] loadRMS(String var0) {
      try {
         RecordStore var1;
         byte[] var2 = (var1 = RecordStore.openRecordStore("vj" + var0, false)).getRecord(1);
         var1.closeRecordStore();
         return var2;
      } catch (Exception var3) {
         return null;
      }
   }

   public static void saveRMSInt(String var0, int var1) {
      try {
         saveRMS(var0, new byte[]{(byte)var1});
      } catch (Exception var3) {
      }
   }

   public static void saveRMSString(String var0, String var1) {
      try {
         saveRMS(var0, var1.getBytes("UTF-8"));
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public static String loadRMSString(String var0) {
      byte[] var1;
      if ((var1 = loadRMS(var0)) == null) {
         return null;
      } else {
         try {
            return new String(var1, "UTF-8");
         } catch (Exception var3) {
            return new String(var1);
         }
      }
   }

   public static int loadRMSInt(String var0) {
      byte[] var1;
      return (var1 = loadRMS(var0)) == null ? -1 : var1[0];
   }

   private static void ByteArrayToString(String var0) {
      try {
         RecordStore.deleteRecordStore("vj" + var0);
      } catch (Exception var2) {
      }
   }

   public static void saveRMSImage(String var0, byte[] var1) {
      try {
         RecordStore var2;
         if ((var2 = RecordStore.openRecordStore("vj" + var0, true)).getNumRecords() > 0) {
            var2.setRecord(1, var1, 0, var1.length);
         } else {
            var2.addRecord(var1, 0, var1.length);
         }

         var2.closeRecordStore();
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public static void clearRMS() {
      ByteArrayToString("nj_arrow");
      ByteArrayToString("nj_effect");
      ByteArrayToString("nj_image");
      ByteArrayToString("nj_part");
      ByteArrayToString("nj_skill");
      ByteArrayToString("data");
      ByteArrayToString("dataVersion");
      ByteArrayToString("map");
      ByteArrayToString("mapVersion");
      ByteArrayToString("skill");
      ByteArrayToString("killVersion");
      ByteArrayToString("item");
      ByteArrayToString("itemVersion");
   }
}
