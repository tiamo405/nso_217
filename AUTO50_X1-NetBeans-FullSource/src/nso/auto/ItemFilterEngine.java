package nso.auto;

import nso.model.Char;
import nso.model.Item;
import nso.model.ItemOption;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.util.Log;
import nso.world.TileMap;

public final class ItemFilterEngine {
   public static final int MODE_DROP_HERE = 0;
   public static final int MODE_SELL_AT_SAFE_MAP = 1;
   public static final int MODE_OFF = 2;
   public static final int MODE_DROP_5Y_SELL_MANY = 3;
   public static final int RMS_SCHEMA = 1;
   public static final String RMS_KEY_MODE = "filterMode";
   public static final String RMS_KEY_SCHEMA = "filterModeSchema";
   public static final byte ACTION_NONE = 0;
   public static final byte ACTION_DROP = 1;
   public static final byte ACTION_SELL = 2;
   public static final byte SOURCE_FILTER = 0;
   public static final byte SOURCE_VPSK = 1;
   public static final long ACTION_TIMEOUT_MS = 10000L;
   public static final long SKIP_LOG_THROTTLE_MS = 5000L;
   public static final long SUMMARY_MS = 5000L;
   public static final int FILTER_RETURN_FREE_SLOTS = 4;
   public static final long FILTER_RETURN_HOLD_TIMEOUT_MS = 30000L;
   private static final Object LOCK = new Object();
   private static volatile int mode = 2;
   private static volatile boolean returnToSellActive;
   private static volatile boolean returnToSellNeedsImmediateRevive;
   private static long returnToSellStartedAt;
   private static long returnToSellSafeAt;
   private static long returnToSellLastReviveAt;
   private static boolean returnToSellSafeLogged;
   private static Item[] ledgerItem;
   private static short[] ledgerTemplate;
   private static byte[] ledgerAction;
   private static byte[] ledgerSource;
   private static long[] ledgerSentAt;
   private static int[] ledgerSeq;
   private static boolean[] ledgerWarned;
   private static int[] loggedDecision;
   private static int[] loggedTemplate;
   private static int loggedSkip = -1;
   private static int loggedSkipTemplate = -1;
   private static long lastSkipLogAt;
   private static int cScan;
   private static int cInfo;
   private static int cDrop;
   private static int cSell;
   private static int cKeep;
   private static int cSkip;
   private static int cError;
   private static long lastSummaryAt;
   private static int actionSeq;

   private ItemFilterEngine() {
   }

   public static int mode() {
      return mode;
   }

   public static boolean isValidMode(int var0) {
      return var0 >= 0 && var0 <= 3;
   }

   public static String modeLabel(int var0) {
      switch (var0) {
         case 0:
            return "Vứt tại chỗ";
         case 1:
            return "Bán ở trường/làng";
         case 2:
            return "Tắt lọc đồ";
         case 3:
            return "Vứt 5 yên/Bán nhiều yên";
         default:
            return "Tắt lọc đồ";
      }
   }

   public static String modeLabel() {
      return modeLabel(mode);
   }

   public static String modeLabelShort() {
      switch (mode) {
         case 0:
            return "Vứt tại chỗ";
         case 1:
            return "Bán ở trường/làng";
         case 2:
            return "Tắt";
         case 3:
            return "Lọc vip";
         default:
            return "Tắt";
      }
   }

   public static void loadConfig() {
      int var0 = RMS.loadRMSInt("filterMode");
      int var1 = RMS.loadRMSInt("filterModeSchema");
      if (var1 == 1 && isValidMode(var0)) {
         mode = var0;
      } else {
         mode = 2;
         RMS.saveRMSInt("filterMode", 2);
         RMS.saveRMSInt("filterModeSchema", 1);
      }

      if (Log.LOCDO) {
         Log.locdo("event=CONFIG_LOAD rawMode=" + var0 + " rawSchema=" + var1 + " mode=" + mode);
      }
   }

   public static void logConfigSnapshot() {
      if (Log.LOCDO) {
         Log.locdo("event=CONFIG_SNAPSHOT mode=" + mode + " label=" + modeLabel() + " schema=" + 1 + " " + contextState());
      }
   }

   public static void setMode(int var0) {
      if (!isValidMode(var0)) {
         var0 = 2;
      }

      int var1 = mode;
      mode = var0;
      if (!isSellingMode(var0)) {
         clearReturnToSell("MODE_CHANGE");
      }

      RMS.saveRMSInt("filterMode", var0);
      RMS.saveRMSInt("filterModeSchema", 1);
      if (Log.LOCDO) {
         Log.locdo("event=CONFIG_CHANGE old=" + var1 + " new=" + var0 + " label=" + modeLabel(var0));
      }
   }

   public static boolean atSafeMap() {
      return TileMap.isLang(TileMap.mapID) || TileMap.isTruong(TileMap.mapID);
   }

   public static void tick() {
      int var0 = mode;
      if (var0 == 0 || var0 == 1) {
         runTick(false);
      }
   }

   public static void tickTansatPhase() {
      if (mode == 3) {
         runTick(true);
      }
   }

   public static boolean tickReturnSaleBeforeAuto() {
      if (returnToSellNeedsImmediateRevive) {
         Char var0 = Char.getMyChar();
         if (var0 != null && var0.cHP <= 0) {
            reviveReturnImmediately();
            return true;
         }

         returnToSellNeedsImmediateRevive = false;
      }

      if (!returnToSellActive) {
         return false;
      } else {
         int var9 = mode;
         if (!isSellingMode(var9) || guardReason() != -1) {
            clearReturnToSell("MODE_OR_GUARD");
            return false;
         } else if (var9 == 3 && !(Code.mode instanceof AutoTansat)) {
            clearReturnToSell("NOT_TANSAT");
            return false;
         } else if (!atSafeMap()) {
            return false;
         } else {
            long var1 = System.currentTimeMillis();
            if (returnToSellSafeAt == 0L) {
               returnToSellSafeAt = var1;
               if (!returnToSellSafeLogged) {
                  returnToSellSafeLogged = true;
                  if (Log.LOCDO) {
                     Log.locdo("event=RETURN_AT_SAFE " + contextState());
                  }
               }
            }

            if (var1 - returnToSellSafeAt > 30000L) {
               clearReturnToSell("TIMEOUT");
               return false;
            } else {
               boolean var3 = var9 == 3;
               runTick(var3);
               Char var4 = Char.getMyChar();
               Item[] var5 = var4 != null ? var4.arrItemBag : null;
               if (var5 != null) {
                  synchronized (LOCK) {
                     ensureLedger(var5.length);
                     if (hasSellTarget(var5, var3, var1) || hasReturnActionInFlight(var3)) {
                        return true;
                     }
                  }
               }

               clearReturnToSell("DONE");
               return false;
            }
         }
      }
   }

   public static boolean tryReturnToSell() {
      if (returnToSellActive) {
         Char var9 = Char.getMyChar();
         if (var9 != null && var9.cHP > 0 && !atSafeMap() && System.currentTimeMillis() - returnToSellStartedAt > 30000L) {
            clearReturnToSell("TIMEOUT_OUTSIDE_SAFE");
            return false;
         } else {
            return true;
         }
      } else {
         int var0 = mode;
         if (!isSellingMode(var0)) {
            return false;
         } else if (guardReason() != -1) {
            return false;
         } else if (var0 == 3 && !(Code.mode instanceof AutoTansat)) {
            return false;
         } else {
            Char var1 = Char.getMyChar();
            if (var1 == null) {
               return false;
            } else {
               Item[] var2 = var1.arrItemBag;
               if (var2 == null || var1.cHP <= 0) {
                  return false;
               } else if (!atSafeMap() && !TileMap.isLangCo(TileMap.mapID)) {
                  if (Code.solg_hanhtrang() > 4) {
                     return false;
                  } else {
                     long var3 = System.currentTimeMillis();
                     boolean var5 = var0 == 3;
                     synchronized (LOCK) {
                        ensureLedger(var2.length);
                        if (!hasSellTarget(var2, var5, var3)) {
                           return false;
                        }
                     }

                     returnToSellActive = true;
                     returnToSellStartedAt = var3;
                     returnToSellSafeAt = 0L;
                     returnToSellLastReviveAt = 0L;
                     returnToSellNeedsImmediateRevive = true;
                     returnToSellSafeLogged = false;
                     if (Log.LOCDO) {
                        Log.locdo("event=RETURN_START mode=" + var0 + " free=" + Code.solg_hanhtrang() + " " + contextState());
                     }

                     Auto.tusat_vdmq();
                     reviveReturnImmediately();
                     return true;
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   public static boolean isReturnToSellActive() {
      return returnToSellActive;
   }

   public static boolean sendVpskDrop(int var0, Item var1) {
      long var2 = System.currentTimeMillis();
      synchronized (LOCK) {
         Char var5 = Char.getMyChar();
         if (var5 == null || var5.arrItemBag == null) {
            return false;
         }

         ensureLedger(var5.arrItemBag.length);
      }

      return send((byte)1, (byte)1, var0, var1, 2, var2);
   }

   public static void onItemInfoAck(int var0, int var1, Item var2) {
      if (Log.LOCDO) {
         Log.locdo("event=INFO_ACK typeUI=" + var0 + " slot=" + var1 + " " + itemState(var2) + " " + optionDigest(var2));
      }
   }

   public static void onDropAck(int var0, Item var1) {
      onActionAck((byte)1, var0, var1);
   }

   public static boolean onSellAck(int var0, Item var1) {
      return onActionAck((byte)2, var0, var1);
   }

   public static void resetSession(String var0) {
      synchronized (LOCK) {
         clearReturnToSell("SESSION_" + var0);
         returnToSellNeedsImmediateRevive = false;
         returnToSellLastReviveAt = 0L;
         if (ledgerAction != null) {
            for (int var2 = 0; var2 < ledgerAction.length; var2++) {
               clearSlot(var2);
            }
         }
      }

      if (Log.LOCDO) {
         Log.locdo("event=RESET_SESSION reason=" + var0);
      }
   }

   static int guardReason() {
      if (Code.isAuto50Active()) {
         return 33;
      } else if (Code.mode instanceof AutoNv10) {
         return 23;
      } else {
         return Code.isPkMode() ? 24 : -1;
      }
   }

   private static boolean isSellingMode(int var0) {
      return var0 == 1 || var0 == 3;
   }

   private static void runTick(boolean var0) {
      try {
         int var1 = guardReason();
         if (var1 != -1) {
            logSkipThrottled(var1);
            return;
         }

         Char var2 = Char.getMyChar();
         if (var2 == null) {
            return;
         }

         Item[] var3 = var2.arrItemBag;
         if (var3 == null) {
            return;
         }

         long var4 = System.currentTimeMillis();
         boolean var6 = atSafeMap();
         synchronized (LOCK) {
            ensureLedger(var3.length);
            sweepLedger(var3, var4);
         }

         if (var0) {
            runVip(var3, var6, var4);
         } else {
            runCommon(var3, var6, var4);
         }

         summary(var4);
      } catch (Throwable var10) {
         cError++;
         if (Log.LOCDO) {
            Log.locdo("event=ERROR " + var10.getClass().getName() + ": " + var10.getMessage());
         }
      }
   }

   private static void runCommon(Item[] var0, boolean var1, long var2) {
      int var4 = mode;

      for (int var5 = 0; var5 < var0.length; var5++) {
         Item var6 = var0[var5];
         if (var6 != null && var6.template != null) {
            cScan++;
            int var7 = ItemFilterPolicy.classifyCommon(var6, var2);
            logClassify(var5, var6, var7);
            if (ItemFilterPolicy.isKeepFinalDecision(var7)) {
               var6.filterKeepFinal = true;
               cKeep++;
            } else if (var7 == 9) {
               requestInfo(var6, var2);
            } else if (!ItemFilterPolicy.isFilterDecision(var7)) {
               cSkip++;
            } else if (var4 == 1) {
               if (!var1) {
                  logSkipThrottled(21);
               } else {
                  send((byte)2, (byte)0, var5, var6, var7, var2);
               }
            } else if (!var6.isLock) {
               send((byte)1, (byte)0, var5, var6, var7, var2);
            } else {
               logActionSkip(var5, var6, 22);
            }
         }
      }
   }

   private static void runVip(Item[] var0, boolean var1, long var2) {
      if (!(Code.mode instanceof AutoTansat)) {
         logSkipThrottled(25);
      } else {
         for (int var4 = 0; var4 < var0.length; var4++) {
            Item var5 = var0[var4];
            if (var5 != null && var5.template != null) {
               cScan++;
               int var6 = ItemFilterPolicy.classifyMode3Drop(var5, var2);
               logClassify(var4, var5, var6);
               if (var6 == 9) {
                  requestInfo(var5, var2);
               } else if (var6 == 13) {
                  send((byte)1, (byte)0, var4, var5, var6, var2);
               }
            }
         }

         if (var1) {
            for (int var7 = 0; var7 < var0.length; var7++) {
               Item var8 = var0[var7];
               if (var8 != null && var8.template != null && ItemFilterPolicy.classifyMode3Sell(var8) == 29) {
                  send((byte)2, (byte)0, var7, var8, 29, var2);
               }
            }
         }
      }
   }

   private static void requestInfo(Item var0, long var1) {
      if (var0 != null && !var0.filterInfoLoaded) {
         if (var1 - var0.filterLastInfoRequestAt > 5000L) {
            var0.filterLastInfoRequestAt = var1;
            cInfo++;
            if (Log.LOCDO) {
               Log.locdo("event=INFO_REQ typeUI=" + var0.typeUI + " slot=" + var0.indexUI + " " + itemState(var0));
            }

            Service.gI().requestItemInfo(var0.typeUI, var0.indexUI);
         }
      }
   }

   private static void ensureLedger(int var0) {
      if (ledgerAction == null || ledgerAction.length != var0) {
         ledgerItem = new Item[var0];
         ledgerTemplate = new short[var0];
         ledgerAction = new byte[var0];
         ledgerSource = new byte[var0];
         ledgerSentAt = new long[var0];
         ledgerSeq = new int[var0];
         ledgerWarned = new boolean[var0];
         loggedDecision = new int[var0];
         loggedTemplate = new int[var0];

         for (int var1 = 0; var1 < var0; var1++) {
            loggedDecision[var1] = -1;
            loggedTemplate[var1] = -1;
         }
      }
   }

   private static void sweepLedger(Item[] var0, long var1) {
      if (ledgerAction != null) {
         for (int var3 = 0; var3 < ledgerAction.length; var3++) {
            if (ledgerAction[var3] != 0) {
               if (var3 < var0.length && var0[var3] == ledgerItem[var3]) {
                  if (var1 - ledgerSentAt[var3] > 10000L && !ledgerWarned[var3]) {
                     ledgerWarned[var3] = true;
                     if (Log.LOCDO) {
                        Log.locdo(
                           "event=ACK_TIMEOUT slot="
                              + var3
                              + " seq="
                              + ledgerSeq[var3]
                              + " action="
                              + ledgerAction[var3]
                              + " elapsed="
                              + (var1 - ledgerSentAt[var3])
                              + "ms"
                        );
                     }
                  }
               } else {
                  if (Log.LOCDO) {
                     Log.locdo("event=LEDGER_SLOT_CHANGED slot=" + var3 + " seq=" + ledgerSeq[var3] + " action=" + ledgerAction[var3]);
                  }

                  clearSlot(var3);
               }
            }
         }
      }
   }

   private static boolean send(byte var0, byte var1, int var2, Item var3, int var4, long var5) {
      synchronized (LOCK) {
         if (var3 != null && ledgerAction != null) {
            Item[] var8;
            try {
               var8 = Char.getMyChar().arrItemBag;
            } catch (Throwable var12) {
               return false;
            }

            if (var8 != null && var2 >= 0 && var2 < var8.length && var2 < ledgerAction.length) {
               if (var8[var2] == var3 && var3.indexUI == var2) {
                  if (ledgerAction[var2] != 0) {
                     if (Log.LOCDO) {
                        Log.locdo("event=IN_FLIGHT slot=" + var2 + " seq=" + ledgerSeq[var2] + " " + itemState(var3));
                     }

                     return false;
                  } else {
                     int var9 = ++actionSeq;
                     ledgerItem[var2] = var3;
                     ledgerTemplate[var2] = var3.template != null ? var3.template.id : 0;
                     ledgerAction[var2] = var0;
                     ledgerSource[var2] = var1;
                     ledgerSentAt[var2] = var5;
                     ledgerSeq[var2] = var9;
                     ledgerWarned[var2] = false;
                     var3.filterLastActionAt = var5;
                     if (var0 == 1) {
                        cDrop++;
                     } else {
                        cSell++;
                     }

                     if (Log.LOCDO) {
                        String var10 = var0 == 1 ? "DROP_REQ" : "SELL_REQ";
                        Log.locdo(
                           "event="
                              + var10
                              + " slot="
                              + var2
                              + " seq="
                              + var9
                              + " src="
                              + sourceName(var1)
                              + " d="
                              + ItemFilterPolicy.reasonText(var4)
                              + " "
                              + itemState(var3)
                        );
                     }

                     if (var0 == 1) {
                        Service.gI().throwItem(var2);
                     } else {
                        Service.gI().saleItemBackground(var2, 1);
                     }

                     return true;
                  }
               } else {
                  if (Log.LOCDO) {
                     Log.locdo("event=SLOT_MISMATCH slot=" + var2 + " " + itemState(var3));
                  }

                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   private static boolean onActionAck(byte var0, int var1, Item var2) {
      synchronized (LOCK) {
         if (ledgerAction == null || var1 < 0 || var1 >= ledgerAction.length) {
            return false;
         } else if (ledgerAction[var1] == 0) {
            return false;
         } else {
            boolean var4 = ledgerSource[var1] == 0;
            boolean var5 = ledgerAction[var1] == var0 && (var2 == null || ledgerItem[var1] == var2);
            if (var5) {
               if (Log.LOCDO) {
                  String var6 = var0 == 1 ? "DROP" : "SELL";
                  Log.locdo("event=ACK_OK action=" + var6 + " slot=" + var1 + " seq=" + ledgerSeq[var1] + " src=" + sourceName(ledgerSource[var1]));
               }

               clearSlot(var1);
            } else if (Log.LOCDO) {
               String var9 = var0 == 1 ? "DROP" : "SELL";
               Log.locdo(
                  "event=ACK_UNMATCHED action=" + var9 + " slot=" + var1 + " seq=" + ledgerSeq[var1] + " giu_inflight=true ledger_action=" + ledgerAction[var1]
               );
            }

            return var4;
         }
      }
   }

   private static void clearSlot(int var0) {
      if (ledgerAction != null && var0 >= 0 && var0 < ledgerAction.length) {
         ledgerItem[var0] = null;
         ledgerTemplate[var0] = 0;
         ledgerAction[var0] = 0;
         ledgerSource[var0] = 0;
         ledgerSentAt[var0] = 0L;
         ledgerSeq[var0] = 0;
         ledgerWarned[var0] = false;
      }
   }

   private static boolean hasSellTarget(Item[] var0, boolean var1, long var2) {
      ensureLedger(var0.length);
      sweepLedger(var0, var2);

      for (int var4 = 0; var4 < var0.length; var4++) {
         Item var5 = var0[var4];
         if (var5 != null && var5.template != null && (ledgerAction == null || var4 >= ledgerAction.length || ledgerAction[var4] == 0)) {
            if (var1) {
               if (var5.filterInfoLoaded && ItemFilterPolicy.classifyMode3Sell(var5) == 29) {
                  return true;
               }
            } else if (ItemFilterPolicy.isFilterDecision(ItemFilterPolicy.classifyCommon(var5, var2))) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean hasReturnActionInFlight(boolean var0) {
      if (ledgerAction == null) {
         return false;
      } else {
         for (int var1 = 0; var1 < ledgerAction.length; var1++) {
            if (ledgerAction[var1] != 0 && ledgerSource[var1] == 0) {
               if (ledgerAction[var1] == 2) {
                  return true;
               }

               if (var0 && ledgerAction[var1] == 1) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private static void clearReturnToSell(String var0) {
      if (returnToSellActive && Log.LOCDO) {
         Log.locdo("event=RETURN_CLEAR reason=" + var0 + " " + contextState());
      }

      returnToSellActive = false;
      returnToSellStartedAt = 0L;
      returnToSellSafeAt = 0L;
      returnToSellSafeLogged = false;
   }

   private static void reviveReturnImmediately() {
      Char var0 = Char.getMyChar();
      if (var0 != null && var0.cHP <= 0) {
         long var1 = System.currentTimeMillis();
         if (var1 - returnToSellLastReviveAt >= 1000L) {
            returnToSellLastReviveAt = var1;
            Auto.hoisinh(false);
         }
      }
   }

   private static void logSkipThrottled(int var0) {
      if (Log.LOCDO) {
         long var1 = System.currentTimeMillis();
         if (var0 != loggedSkip || var1 - lastSkipLogAt >= 5000L) {
            loggedSkip = var0;
            lastSkipLogAt = var1;
            Log.locdo("event=SKIP reason=" + ItemFilterPolicy.reasonText(var0) + " " + contextState());
         }
      }
   }

   private static void logClassify(int var0, Item var1, int var2) {
      if (Log.LOCDO) {
         if (loggedDecision != null && var0 >= 0 && var0 < loggedDecision.length) {
            short var3 = var1 != null && var1.template != null ? var1.template.id : -1;
            if (loggedDecision[var0] != var2 || loggedTemplate[var0] != var3) {
               loggedDecision[var0] = var2;
               loggedTemplate[var0] = var3;
               Log.locdo("event=CLASSIFY slot=" + var0 + " d=" + ItemFilterPolicy.reasonText(var2) + " " + itemState(var1));
            }
         }
      }
   }

   private static void logActionSkip(int var0, Item var1, int var2) {
      if (Log.LOCDO) {
         Log.locdo("event=ACTION_SKIP slot=" + var0 + " reason=" + ItemFilterPolicy.reasonText(var2) + " " + itemState(var1));
      }
   }

   private static void summary(long var0) {
      if (Log.LOCDO) {
         if (var0 - lastSummaryAt >= 5000L) {
            lastSummaryAt = var0;
            Log.locdo(
               "event=SUMMARY scan="
                  + cScan
                  + " info="
                  + cInfo
                  + " drop="
                  + cDrop
                  + " sell="
                  + cSell
                  + " keep="
                  + cKeep
                  + " skip="
                  + cSkip
                  + " err="
                  + cError
                  + " "
                  + contextState()
            );
            cSkip = 0;
            cKeep = 0;
            cSell = 0;
            cDrop = 0;
            cInfo = 0;
            cScan = 0;
         }
      }
   }

   private static String itemState(Item var0) {
      if (var0 == null) {
         return "item=null";
      } else {
         StringBuffer var1 = new StringBuffer();
         var1.append("id=").append(var0.template != null ? var0.template.id : -1);
         var1.append(" type=").append(var0.template != null ? var0.template.type : -1);
         var1.append(" up=").append(var0.upgrade);
         var1.append(" lock=").append(var0.isLock ? 1 : 0);
         var1.append(" price=").append(var0.saleCoinLock);
         var1.append(" info=").append(var0.filterInfoLoaded ? 1 : 0);
         var1.append(" keep=").append(var0.filterKeepFinal ? 1 : 0);
         var1.append(" ui=").append(var0.indexUI);
         return var1.toString();
      }
   }

   private static String optionDigest(Item var0) {
      if (var0 != null && var0.options != null && var0.options.size() != 0) {
         StringBuffer var1 = new StringBuffer("opts=[");

         for (int var2 = 0; var2 < var0.options.size(); var2++) {
            if (var2 > 0) {
               var1.append(',');
            }

            ItemOption var3 = (ItemOption)var0.options.elementAt(var2);
            if (var3 != null && var3.c != null) {
               var1.append(var3.c.a).append('/').append(var3.c.c);
            } else {
               var1.append('?');
            }
         }

         var1.append(']');
         return var1.toString();
      } else {
         return "opts=[]";
      }
   }

   private static String contextState() {
      try {
         StringBuffer var0 = new StringBuffer();
         var0.append("map=").append(TileMap.mapID);
         var0.append(" zone=").append(TileMap.zoneID);
         var0.append(" auto=").append(autoName());
         var0.append(" free=").append(Code.solg_hanhtrang());
         var0.append(" nhatDa=").append(Char.nhat_da ? 1 : 0);
         var0.append(" nhatTbi=").append(Char.nhat_tbi ? 1 : 0);
         var0.append(" daLoc=0..3");
         return var0.toString();
      } catch (Throwable var1) {
         return "ctx_err";
      }
   }

   private static String autoName() {
      Auto var0 = Code.mode;
      if (var0 == null) {
         return "null";
      } else {
         String var1 = var0.getClass().getName();
         int var2 = var1.lastIndexOf(46);
         return var2 >= 0 ? var1.substring(var2 + 1) : var1;
      }
   }

   private static String sourceName(byte var0) {
      return var0 == 1 ? "VPSK" : "FILTER";
   }
}
