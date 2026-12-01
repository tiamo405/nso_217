package nso.auto;

public final class AutoSignal {
   private static final Object PICK_ITEM = new Object();
   private static final Object NPC_QUEST = new Object();
   private static final Object NPC_EFFECT = new Object();
   private static final Object POTENTIAL = new Object();
   private static final Object LOGIN_PROGRESS = new Object();
   public static boolean waitingPickItem = false;
   private static boolean waitingNpcQuest = false;
   private static boolean waitingNpcEffect = false;
   private static boolean waitingPotential = false;

   private static void await(Object var0, long var1) {
      synchronized (var0) {
         try {
            var0.wait(var1);
         } catch (InterruptedException var6) {
         }
      }
   }

   private static void wake(Object var0) {
      synchronized (var0) {
         var0.notifyAll();
      }
   }

   public static boolean waitPickItem() {
      waitingPickItem = true;
      long var0 = System.currentTimeMillis();
      await(PICK_ITEM, 400L);
      return System.currentTimeMillis() - var0 < 400L;
   }

   public static void signalPickItem() {
      if (waitingPickItem) {
         wake(PICK_ITEM);
         waitingPickItem = false;
      }
   }

   public static void waitNpcQuest() {
      waitingNpcQuest = true;
      await(NPC_QUEST, 2000L);
   }

   public static void signalNpcQuest() {
      if (waitingNpcQuest) {
         wake(NPC_QUEST);
         waitingNpcQuest = false;
      }
   }

   public static void waitNpcEffect() {
      waitingNpcEffect = true;
      await(NPC_EFFECT, 2000L);
   }

   public static void signalNpcEffect() {
      if (waitingNpcEffect) {
         wake(NPC_EFFECT);
         waitingNpcEffect = false;
      }
   }

   public static void waitPotential() {
      waitingPotential = true;
      await(POTENTIAL, 3000L);
   }

   public static void signalPotential() {
      if (waitingPotential) {
         wake(POTENTIAL);
         waitingPotential = false;
      }
   }

   public static void waitLoginProgress(long var0) {
      await(LOGIN_PROGRESS, var0);
   }

   public static void signalLoginProgress() {
      wake(LOGIN_PROGRESS);
   }
}
