package nso.auto;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import nso.model.Char;
import nso.model.Party;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.world.ItemMap;

public class AutoUtil {
   public static boolean enableLog = false;
   public static boolean isReviving = false;

   public static void initLog() {
      if (enableLog) {
         try {
            PrintStream var0 = new PrintStream(new FileOutputStream("log.txt"), true, "UTF-8");
            System.setOut(var0);
            System.setErr(var0);
         } catch (Exception var1) {
         }
      }
   }

   public static Char charInMap(String var0) {
      for (int var1 = 0; var1 < GameScr.vCharInMap.size(); var1++) {
         Char var2 = (Char)GameScr.vCharInMap.elementAt(var1);
         if (var2.cName.equals(var0)) {
            return var2;
         }
      }

      return null;
   }

   public static void focusChar(Char var0) {
      Char.getMyChar().mobFocus = null;
      Char.getMyChar().deFocusNPC();
      Char.getMyChar().itemFocus = null;
      Char.getMyChar();
      Char.fg = true;
      Char.getMyChar().charFocus = var0;
   }

   public static boolean toggleSetting(boolean var0, String var1, String var2) {
      if (var0) {
         RMS.saveRMSInt(var2, -1);
         Code.popup_chat("Tắt " + var1);
      } else {
         RMS.saveRMSInt(var2, 1);
         Code.popup_chat("Bật " + var1);
      }

      return !var0;
   }

   public static void sleep(long var0) {
      try {
         Thread.sleep(var0);
      } catch (Exception var3) {
      }
   }

   public static int str2Int(String var0) {
      try {
         return Integer.parseInt(var0);
      } catch (Exception var2) {
         return -1;
      }
   }

   public static boolean isPartyFull() {
      label24:
      for (int var0 = 0; var0 < Code.listParty.size(); var0++) {
         String var1 = (String)Code.listParty.elementAt(var0);

         for (int var2 = 0; var2 < GameScr.vParty.size(); var2++) {
            if (((Party)GameScr.vParty.elementAt(var2)).d.equals(var1)) {
               continue label24;
            }
         }

         return false;
      }

      return true;
   }

   public static boolean checkItemExist(int var0) {
      for (int var1 = 0; var1 < GameScr.vItemMap.size(); var1++) {
         ItemMap var2 = (ItemMap)GameScr.vItemMap.elementAt(var1);
         if (var2 != null && var2.template.id == var0) {
            return true;
         }
      }

      return false;
   }

   public static void saveSetting() {
      ByteArrayOutputStream var0 = new ByteArrayOutputStream();
      DataOutputStream var1 = new DataOutputStream(var0);

      try {
         var1.writeBoolean(Char.dunghp);
         var1.writeInt(Char.ds);
         var1.writeBoolean(Char.dungmp);
         var1.writeInt(Char.dt);
         var1.writeBoolean(Char.dungthucan);
         var1.writeInt(Char.du);
         var1.writeBoolean(Char.dunghotro);
         var1.writeBoolean(Char.nhat_yen);
         var1.writeBoolean(Char.nhat_hpmp);
         var1.writeInt(Char.lv_hpmp);
         var1.writeBoolean(Char.nhat_da);
         var1.writeInt(Char.lv_da);
         var1.writeBoolean(Char.luyen_da);
         var1.writeInt(Char.lv_luyenda);
         var1.writeBoolean(Char.nhat_tbi);
         var1.writeInt(Char.lv_tbi);
         var1.writeBoolean(Char.nhat_vpnv);
         var1.writeBoolean(Char.nhat_svc);
         var1.writeBoolean(Char.remap);
         var1.writeBoolean(Char.automuathucan);
         var1.writeBoolean(Char.tusathetmp);
         var1.writeBoolean(Char.reconnect);
         var1.writeBoolean(Char.chuyenmap);
         var1.writeBoolean(Char.santatl);
         var1.writeBoolean(Char.quaithuong);
         var1.writeBoolean(Char.quaitinhanh);
         var1.writeBoolean(Char.quaithulinh);
         var1.writeBoolean(Char.nepk);
         var1.writeBoolean(Char.danhtheonhom);
         int var2 = 0;

         for (int var3 = 0; var3 < Code.listItemDel.length; var3++) {
            if (Code.listItemDel[var3] >= 0) {
               var2++;
            }
         }

         var1.writeInt(var2);

         for (int var6 = 0; var6 < Code.listItemDel.length; var6++) {
            if (Code.listItemDel[var6] >= 0) {
               var1.writeShort(Code.listItemDel[var6]);
            }
         }

         var2 = 0;

         for (int var7 = 0; var7 < Code.listItemPick.length; var7++) {
            if (Code.listItemPick[var7] >= 0) {
               var2++;
            }
         }

         var1.writeInt(var2);

         for (int var8 = 0; var8 < Code.listItemPick.length; var8++) {
            if (Code.listItemPick[var8] >= 0) {
               var1.writeShort(Code.listItemPick[var8]);
            }
         }

         var1.writeBoolean(Char.autottt);
         var1.writeBoolean(Char.autottc);
         var1.writeBoolean(Char.autocl);
         var1.writeBoolean(Char.automuacl);
         var1.writeBoolean(Char.dung_pthan);
         var1.writeBoolean(Char.autoCongTiemNang);
         var1.writeBoolean(Char.autoCongKyNang);
         var1.flush();
         var0.flush();
         RMS.saveRMS("PhongSetting", var0.toByteArray());
      } catch (Exception var4) {
      }
   }

   public static void loadSetting() {
      if (RMS.loadRMS("PhongSetting") != null) {
         ByteArrayInputStream var0 = new ByteArrayInputStream(RMS.loadRMS("PhongSetting"));
         DataInputStream var1 = new DataInputStream(var0);

         try {
            Char.dunghp = var1.readBoolean();
            Char.ds = var1.readInt();
            Char.dungmp = var1.readBoolean();
            Char.dt = var1.readInt();
            Char.dungthucan = var1.readBoolean();
            Char.du = var1.readInt();
            Char.dunghotro = var1.readBoolean();
            Char.nhat_yen = var1.readBoolean();
            Char.nhat_hpmp = var1.readBoolean();
            Char.lv_hpmp = var1.readInt();
            Char.nhat_da = var1.readBoolean();
            Char.lv_da = var1.readInt();
            Char.luyen_da = var1.readBoolean();
            Char.lv_luyenda = var1.readInt();
            Char.nhat_tbi = var1.readBoolean();
            Char.lv_tbi = var1.readInt();
            Char.nhat_vpnv = var1.readBoolean();
            Char.nhat_svc = var1.readBoolean();
            Char.remap = var1.readBoolean();
            Char.automuathucan = var1.readBoolean();
            Char.tusathetmp = var1.readBoolean();
            Char.reconnect = var1.readBoolean();
            Char.chuyenmap = var1.readBoolean();
            Char.santatl = var1.readBoolean();
            Char.quaithuong = var1.readBoolean();
            Char.quaitinhanh = var1.readBoolean();
            Char.quaithulinh = var1.readBoolean();
            Char.nepk = var1.readBoolean();
            Char.danhtheonhom = var1.readBoolean();
            int var2 = var1.readInt();
            if (Code.listItemDel.length < var2) {
               Code.listItemDel = new short[10 * (var2 / 10 + 1)];
            }

            for (int var3 = 0; var3 < var2; var3++) {
               Code.listItemDel[var3] = var1.readShort();
            }

            var2 = var1.readInt();
            if (Code.listItemPick.length < var2) {
               Code.listItemPick = new short[10 * (var2 / 10 + 1)];
            }

            for (int var8 = 0; var8 < var2; var8++) {
               Code.listItemPick[var8] = var1.readShort();
            }

            Char.autottt = var1.readBoolean();
            Char.autottc = var1.readBoolean();
            Char.autocl = var1.readBoolean();
            Char.automuacl = var1.readBoolean();
            Char.dung_pthan = var1.readBoolean();

            try {
               Char.autoCongTiemNang = var1.readBoolean();
               Char.autoCongKyNang = var1.readBoolean();
            } catch (EOFException var5) {
               Char.autoCongTiemNang = false;
               Char.autoCongKyNang = false;
            }

            var0.close();
            var1.close();
         } catch (Exception var6) {
         }
      }
   }

   public static void muaCoLenh() {
      GameScr.npc_b(26, 0, 0);
      sleep(2000L);
      if (GameScr.bu != null) {
         for (int var0 = 0; var0 < GameScr.bu.length; var0++) {
            if (GameScr.bu[var0].template.id == 490) {
               Service.gI().buyItem(GameScr.bu[var0].typeUI, GameScr.bu[var0].indexUI, 1);
               sleep(2000L);
               GameScr.gI().resetButton();
            }
         }
      }
   }
}
