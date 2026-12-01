package nso.license;

import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.auto.Code;
import nso.net.Relogin;
import nso.net.Session_ME;

public final class LicenseGuard {
   public static final String DEV_MARKER = "PB_DEV_LICENSE_BYPASS_V1";
   public static final int BOOT = 0;
   public static final int FINGERPRINT = 1;
   public static final int ACTIVATING = 2;
   public static final int ACTIVE = 3;
   public static final int NETWORK_GRACE = 4;
   public static final int TERMINATING = 5;
   public static final int OUTCOME_REJECTED = 0;
   public static final int OUTCOME_ACTIVE = 1;
   public static final int OUTCOME_TRANSIENT = 2;
   private static final long DEV_RUNTIME = 4919433079590636849L;
   private static final long DEV_SOCKET = 4919433083264125745L;
   private static final long DEV_AUTO = 4919433006576586545L;
   public static volatile long grantRuntime;
   public static volatile long grantRuntimePrev;
   public static volatile long grantSocket;
   public static volatile long grantSocketPrev;
   public static volatile long grantAuto;
   public static volatile long grantAutoPrev;
   public static volatile int outcomeLatch;
   public static volatile String failCode = "";
   public static volatile LicenseGuard instance;
   public volatile int state = 0;

   public static synchronized void init() {
      if (instance == null) {
         LicenseGuard var0 = new LicenseGuard();
         failCode = "";
         var0.state = 3;
         instance = var0;
         outcomeLatch = 1;
         publishDevPermits();
         GameMidlet.onLicenseActive();
      }
   }

   public static void resetForLaunch() {
      LicenseGuard var0 = instance;
      if (var0 != null) {
         var0.stop(false);
         synchronized (LicenseGuard.class) {
            if (instance == var0) {
               instance = null;
            }
         }
      }
   }

   private static void publishDevPermits() {
      grantRuntimePrev = 4919433079590636849L;
      grantRuntime = 4919433079590636849L;
      GameCanvas.runtimePermit = 4919433079590636849L;
      grantSocketPrev = 4919433083264125745L;
      grantSocket = 4919433083264125745L;
      Session_ME.socketPermit = 4919433083264125745L;
      grantAutoPrev = 4919433006576586545L;
      grantAuto = 4919433006576586545L;
      Code.autoPermit = 4919433006576586545L;
   }

   public boolean isValid() {
      return this.state != 5;
   }

   public boolean isValidForConnect() {
      return this.isValid();
   }

   public static void invalidatePermits() {
      grantRuntime = 0L;
      grantRuntimePrev = 0L;
      GameCanvas.runtimePermit = 0L;
      grantSocket = 0L;
      grantSocketPrev = 0L;
      Session_ME.socketPermit = 0L;
      grantAuto = 0L;
      grantAutoPrev = 0L;
      Code.autoPermit = 0L;
   }

   public void terminate() {
      this.stop(true);
   }

   private synchronized void stop(boolean var1) {
      if (this.state != 5) {
         outcomeLatch = 0;
         invalidatePermits();
         this.state = 5;

         try {
            Relogin.userCancelled = true;
         } catch (Throwable var7) {
         }

         try {
            Code.get_code.stop();
         } catch (Throwable var6) {
         }

         try {
            GameCanvas.m = false;
         } catch (Throwable var5) {
         }

         try {
            Session_ME.gI().close();
         } catch (Throwable var4) {
         }

         try {
            if (var1) {
               GameMidlet.g.notifyDestroyed();
            }
         } catch (Throwable var3) {
         }
      }
   }
}
