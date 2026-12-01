package nso.net;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import nso.auto.Code;

public final class Message {
   public byte command;
   private ByteArrayOutputStream bos = null;
   private DataOutputStream dos = null;
   private ByteArrayInputStream dis = null;
   private DataInputStream ds = null;

   public Message(byte var1) {
      this.command = var1;
      this.bos = new ByteArrayOutputStream();
      this.dos = new DataOutputStream(this.bos);
   }

   public Message(byte var1, byte[] var2) {
      this.command = var1;
      this.dis = new ByteArrayInputStream(var2);
      this.ds = new DataInputStream(this.dis);
      Code.a(var1, var2);
   }

   public final byte[] getData() {
      return this.bos.toByteArray();
   }

   public final DataInputStream reader() {
      return this.ds;
   }

   public final DataOutputStream writer() {
      return this.dos;
   }

   public final void cleanup() {
      try {
         if (this.ds != null) {
            this.ds.close();
         }

         if (this.dos != null) {
            this.dos.close();
            return;
         }
      } catch (IOException var2) {
      }
   }
}
