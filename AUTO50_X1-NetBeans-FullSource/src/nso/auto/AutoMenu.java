package nso.auto;

import javax.microedition.lcdui.Display;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.chat.ChatManager;
import nso.model.Char;
import nso.model.Item;
import nso.model.template.MobTemplate;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.ui.Command1;
import nso.ui.Info;
import nso.ui.InfoMe;
import nso.util.MyVector;
import nso.world.Npc;
import nso.world.TileMap;

public class AutoMenu {
   private static AutoMenu getphong2;
   private static final String GUIDE_TITLE = "Hướng dẫn";
   private static final String GUIDE_NST = "-> Thuê mod phiên bản LH zalo 03 789 16676\n\n* Chức Năng :\nAUTO NVCT\n- Chat \"as10\" : Auto Lên Level 10\n- Chat \"as20\" : Auto Lên Level 20\n- Chat \"nv49\" : Auto Nhiệm Vụ 49\n- Chat \"nv53\" : Auto Nhiệm Vụ 53\n- Chat \"nv55\" : Auto Nhiệm Vụ 55\n\nMENU NST\n- Kích yên\n- Lọc đồ\n- Cài skill\n- Auto nhóm\n- Auto buff\n- Pk âm: cài đặt khu và map để pk âm tránh lên level\n- Pk người:\n  + List pk: danh sách pk\n  + List không pk: danh sách loại bỏ qua khi pk\n\nHD CÀI PK NGƯỜI:\n- Chat \"cd\" mở cài đặt setting để pk người\n- Cài xong chat \"autopk\" để áp dụng các option trong cài đặt\n- Khi sử dụng \"akn\", ae phải tích chế độ \"chỉ pk người\" trong cài đặt\n+ Chat \"akn\" sau đó di chuyển tay chỉ vào ai đánh người đó\n+ Chat \"akn1\" áp sát đánh tất cả người trong map\n+ chat \"akn2\" áp sát chỉ đánh nick (trong list PK)\n+ chat \"akn3\" vừa đánh quái vừa đánh người trong khu\n\n* LỆNH CƠ BẢN MÌNH CÓ THAY VÀI LỆNH NHANH :\n\nChat \"a\" Để Cài Tọa Độ PK Âm + thông tin up\n\nChat \"hlct5\" - Khi Hiếu Chiến Trên 5 Nó Tự Ăn\n\nChat \"p\" tắt auto tàn sát\n\nChat \"nst\" Check Nick Up (Nhớ Kết Bạn 2 bên)";
   public static MyVector listquai = new MyVector();
   public static boolean isItemDel = false;
   public static boolean isItemPick = false;
   public static int solgmoall = 0;
   public static long speedAll = 100L;

   public static AutoMenu gI() {
      if (getphong2 == null) {
         getphong2 = new AutoMenu();
      }

      return getphong2;
   }

   public static void showMenuAuto() {
      MyVector var0 = new MyVector();
      if (Code.mode != null) {
         var0.addElement(new Command1("Tắt Auto", 103));
      } else {
         var0.addElement(new Command1("Tàn sát", 106));
      }

      var0.addElement(new Command1("NPC", 114));
      var0.addElement(new Command1("Lọc Đồ: " + ItemFilterEngine.modeLabelShort(), 136));
      var0.addElement(new Command1("Item Nhặt", 119));
      var0.addElement(new Command1("Item Del", 118));
      var0.addElement(new Command1("Chặn Spam", 140));
      var0.addElement(new Command1("Ưu Tiên", 141));
      var0.addElement(new Command1(Code.kc_nhat > 0 ? "KC Nhặt: " + Code.kc_nhat : "KC Nhặt", 121));
      var0.addElement(new Command1(Code.kcts > 0 ? "KC Đánh: " + Code.kcts : "KC Đánh", 122));
      var0.addElement(new Command1("Đánh CVT: " + (Code.dcvt ? "Bật" : "Tắt"), 123));
      var0.addElement(new Command1("Hiện CVT: " + (Code.show_dcvt ? "Bật" : "Tắt"), 135));
      var0.addElement(new Command1("Đánh CK: " + (Code.dck ? "Bật" : "Tắt"), 124));
      var0.addElement(new Command1("SPNextMap: " + Code.tdnm, 126));
      var0.addElement(new Command1("Speed game: " + Code.speedGame, 12700));
      var0.addElement(new Command1("Tele quái: " + Code.tele_quai + "ms", 12800));
      var0.addElement(new Command1(TextGame.nr[7], 1100068));
      GameCanvas.af.startAt(var0);
   }

   private static void showSetting() {
      MyVector var0 = new MyVector();
      var0.addElement(new Command1("PK Âm", 128));
      var0.addElement(new Command1("PK Người", 154));
      var0.addElement(new Command1("List PK", 139));
      var0.addElement(new Command1("List Không PK", 138));
      var0.addElement(new Command1("Kích Yên", 159));
      var0.addElement(new Command1("Cài Skill", 160));
      var0.addElement(new Command1("Auto nhóm", 161));
      var0.addElement(new Command1("Auto buff", 162));
      var0.addElement(new Command1("Chặn Tin Nhắn", 163));
      var0.addElement(new Command1("Nền đen: " + (Code.hideBackground ? "Bật" : "Tắt"), 164));
      var0.addElement(new Command1("Hiện Tinh Luyện: " + (Code.isShowTL ? "Bật" : "Tắt"), 156));
      var0.addElement(new Command1("Tối ưu (" + (Code.toiUu ? "Bật" : "Tắt") + ")", 1690));
      var0.addElement(new Command1("ON/OFF", 165));
      GameCanvas.af.startAt(var0);
   }

   private static void showMenuAuto50() {
      MyVector var0 = new MyVector();
      var0.addElement(new Command1("Cài đặt", 1671));
      var0.addElement(new Command1(Code.isAuto50Active() ? "Tắt auto" : "Chạy auto", 1672));
      GameCanvas.af.startAt(var0);
   }

   public static void showChanTinMenu() {
      MyVector var0 = new MyVector();
      var0.addElement(new Command1("Chặn all: " + (ChatManager.isBlockAll() ? "Bật" : "Tắt"), 120066));
      var0.addElement(new Command1("Chat KTG: " + (ChatManager.c ? "Bật" : "Tắt"), 120061));
      var0.addElement(new Command1("Chat riêng: " + (ChatManager.d ? "Bật" : "Tắt"), 120062));
      var0.addElement(new Command1("Chat thông báo: " + (ChatManager.blockNotify ? "Bật" : "Tắt"), 120065));
      var0.addElement(new Command1("Ẩn ingame: " + (ChatManager.hideIngameName ? "Bật" : "Tắt"), 120064));
      var0.addElement(new Command1("Chat công cộng: " + (ChatManager.blockPublic ? "Bật" : "Tắt"), 120063));
      GameCanvas.af.startAt(var0);
   }

   public static void showLocDoMenu() {
      MyVector var0 = new MyVector();
      int var1 = ItemFilterEngine.mode();
      var0.addElement(new Command1((var1 == 2 ? "@ " : "  ") + "Tắt lọc đồ", 1360));
      var0.addElement(new Command1((var1 == 0 ? "@ " : "  ") + "Vứt tại chỗ", 1361));
      var0.addElement(new Command1((var1 == 1 ? "@ " : "  ") + "Bán ở trường/làng", 1362));
      var0.addElement(new Command1((var1 == 3 ? "@ " : "  ") + "Vứt 5 yên/Bán nhiều yên", 1363));
      GameCanvas.af.startAt(var0);
   }

   public static void showMenuNvct() {
      MyVector var0 = new MyVector();
      var0.addElement(new Command1("AUTO 10", 1111));
      var0.addElement(new Command1("AUTO 20", 1112));
      var0.addElement(new Command1("AUTO 49", 1113));
      var0.addElement(new Command1("AUTO 53", 1114));
      var0.addElement(new Command1("AUTO 55", 1115));
      GameCanvas.af.startAt(var0);
   }

   public static void showMenuLau() {
      MyVector var0 = new MyVector();
      GameCanvas.af.startAt(var0);
   }

   public static void showTheme() {
      MyVector var0 = new MyVector();
      var0.addElement(new Command1("Thường", 1571));
      var0.addElement(new Command1("Đen", 1572));
      var0.addElement(new Command1("GDL", 1573));
      GameCanvas.af.startAt(var0);
   }

   public static void showMenuLatHinh() {
      MyVector var0 = new MyVector();
      var0.addElement(new Command1("Lật Hình", 1574));
      var0.addElement(new Command1("Tốc Độ Lật Hình " + Code.speedLh, 1575));
      GameCanvas.af.startAt(var0);
   }

   private static void showMenuSellItem() {
      MyVector var0 = new MyVector();
      var0.addElement(new Command1("Bán", 132));
      var0.addElement(new Command1("Bán nhiều", 133));
      var0.addElement(new Command1("Bán hết", 134));
      GameCanvas.af.startAt(var0);
   }

   public boolean gamePerform(int var1, Object var2) {
      switch (var1) {
         case 99:
            Npc var4;
            if ((var4 = GameScr.npc_i(5)) != null && (Math.abs(var4.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var4.cy1 - Char.getMyChar().cy1) > 22)) {
               Char.move(var4.cx1, var4.cy1);
            }

            GameScr.gI().doOpenUI(4);
            return true;
         case 100:
            showMenuAuto();
            return true;
         case 103:
            Code.popup_chat("Tắt auto");
            Code.mode = null;
            return true;
         case 106:
            MyVector var5;
            (var5 = new MyVector()).addElement(new Command1("Tàn sát all", 107, null));

            for (int var26 = 0; var26 < listquai.size(); var26++) {
               MobTemplate var27 = (MobTemplate)listquai.elementAt(var26);
               var5.addElement(new Command1(var27.g, 108, var27));
            }

            GameCanvas.af.startAt(var5);
            return true;
         case 107:
            Code.run_ts(-1, TileMap.mapID);
            Code.popup_chat("Tàn sát all");
            return true;
         case 108:
            MobTemplate var6 = (MobTemplate)var2;
            Code.run_ts(var6.e, TileMap.mapID);
            return true;
         case 109:
            Item var7;
            if ((var7 = GameScr.getItemFocus(3)) != null) {
               Code.tudung_remove(var7.template.id);
            }

            return true;
         case 110:
            Item var8;
            if ((var8 = GameScr.getItemFocus(3)) != null) {
               Code.tudung_add(var8.template.id);
            }

            return true;
         case 111:
            new Thread(new Open_All(GameScr.getItemFocus(3))).start();
            return true;
         case 114:
            MyVector var9 = new MyVector();
            MyVector var10 = new MyVector();

            for (int var28 = 0; var28 < GameScr.vNpc.size(); var28++) {
               Npc var25 = (Npc)GameScr.vNpc.elementAt(var28);
               if (!var10.contains(var25.npcTemplate)) {
                  var10.addElement(var25.npcTemplate);
                  var9.addElement(new Command1(var25.npcTemplate.name, 115, var25));
               }
            }

            GameCanvas.af.startAt(var9);
            return true;
         case 115:
            Npc var11;
            if ((var11 = (Npc)var2) != null) {
               if (Math.abs(var11.cx1 - Char.getMyChar().cx1) > 22) {
                  Char.move(var11.cx1, var11.cy1);
               }

               Service.gI().openMenu(var11.npcTemplate.npcTemplateId);
            }

            return true;
         case 118:
            GameScr.gI().c = GameScr.gI().ne;
            GameScr.aw = 0;
            isItemDel = true;
            GameScr.setPopupSize(175, 200);
            return true;
         case 119:
            GameScr.gI().c = GameScr.gI().ne;
            GameScr.aw = 0;
            isItemPick = true;
            GameScr.setPopupSize(175, 200);
            return true;
         case 120:
            Npc var3;
            if ((var3 = GameScr.npc_i(13)) != null && (Math.abs(var3.cx1 - Char.getMyChar().cx1) > 22 || Math.abs(var3.cy1 - Char.getMyChar().cy1) > 22)) {
               Char.move(var3.cx1, var3.cy1);
            }

            Service.gI().openUIZone();
            return true;
         case 121:
            GameCanvas.al.show("KC Nhặt", new Command1("Đặt", 1211), 1);
            GameCanvas.al.a.setTemplate(String.valueOf(Code.kc_nhat));
            return true;
         case 122:
            GameCanvas.al.show("KC Tàn sát", new Command1("Đặt", 1221), 1);
            GameCanvas.al.a.setTemplate(String.valueOf(Code.kcts));
            return true;
         case 123:
            if (Code.dcvt) {
               RMS.saveRMSInt("phongdcvt", -1);
               Code.popup_chat("Tắt đánh chuyển vị trí");
            } else {
               RMS.saveRMSInt("phongdcvt", 1);
               Code.popup_chat("Bật đánh chuyển vị trí");
            }

            Code.dcvt = !Code.dcvt;
            return true;
         case 124:
            if (Code.dck = !Code.dck) {
               GameCanvas.al.show("Khu-Mỗi khu cách nhau bằng dấu cách", new Command1("Đặt", 1241), 0);
               GameCanvas.al.a.setTemplate(Code.k());
            }

            return true;
         case 125:
            if (Code.pkam) {
               RMS.saveRMSInt("Phongpkam", -1);
               Code.popup_chat("Tắt giữ lv và pk âm");
            } else {
               RMS.saveRMSInt("Phongpkam", 1);
               Code.popup_chat("Bật giữ lv và pk âm");
            }

            Code.pkam = !Code.pkam;
            return true;
         case 126:
            GameCanvas.al.show("Tốc độ next map(milis)", new Command1("Đặt", 1261), 1);
            GameCanvas.al.a.setTemplate(String.valueOf(Code.tdnm));
            return true;
         case 127:
            showSetting();
            return true;
         case 128:
            Display.getDisplay(GameMidlet.g).setCurrent(new menu_pkam());
            return true;
         case 131:
            if (Char.getMyChar().arrItemBag[GameScr.indexSelect].quantity > 1) {
               showMenuSellItem();
            } else {
               Service.gI().saleItem(GameScr.indexSelect, 1);
            }

            return true;
         case 132:
            Service.gI().saleItem(GameScr.indexSelect, 1);
            return true;
         case 133:
            GameCanvas.al.show("Số lượng cần bán", new Command1("Đặt", 1331), 1);
            GameCanvas.al.a.setTemplate("");
            return true;
         case 134:
            Service.gI().saleItem(GameScr.indexSelect, Char.getMyChar().arrItemBag[GameScr.indexSelect].quantity);
            return true;
         case 135:
            if (Code.show_dcvt) {
               RMS.saveRMSInt("show_dcvt", -1);
            } else {
               RMS.saveRMSInt("show_dcvt", 1);
            }

            Code.show_dcvt = !Code.show_dcvt;
            return true;
         case 136:
            showLocDoMenu();
            return true;
         case 137:
            Char var12 = (Char)GameScr.vCharInMap.elementAt(GameScr.av);
            Char.move(var12.cx1, var12.cy1);
            Char.getMyChar().charFocus = var12;
            return true;
         case 138:
            ListKO.gI().show();
            return true;
         case 139:
            ListPK.gI().show();
            return true;
         case 140:
            ListBlock.gI().show();
            return true;
         case 141:
            ListGroup.gI().show();
            return true;
         case 143:
            Code.add_tinhluyen(Char.getMyChar().arrItemBag[GameScr.indexSelect]);
            return true;
         case 144:
            Code.xoa_tinhluyen(Char.getMyChar().arrItemBag[GameScr.indexSelect]);
            return true;
         case 145:
            Code.them(Code.listItemPick, Char.getMyChar().arrItemBag[GameScr.indexSelect].template.id);
            return true;
         case 146:
            Code.xoa(Code.listItemPick, Char.getMyChar().arrItemBag[GameScr.indexSelect].template.id);
            return true;
         case 147:
            Code.them(Code.listItemDel, Char.getMyChar().arrItemBag[GameScr.indexSelect].template.id);
            return true;
         case 148:
            Code.xoa(Code.listItemDel, Char.getMyChar().arrItemBag[GameScr.indexSelect].template.id);
            return true;
         case 149:
            GameCanvas.al.show("Số lượng cần ăn", new Command1("Đặt", 1491), 1);
            GameCanvas.al.a.setTemplate("");
            return true;
         case 150:
            GameCanvas.al.show("Tốc độ sử dụng vp(milis)", new Command1("Đặt", 15011), 1);
            GameCanvas.al.a.setTemplate("");
            return true;
         case 151:
            GameCanvas.al.show("Delay tele(ms)", new Command1("Đặt", 15111), 1);
            GameCanvas.al.a.setTemplate("");
            return true;
         case 152:
            GameCanvas.al.show("Delay giữa 2 lần tele", new Command1("Đặt", 15211), 1);
            GameCanvas.al.a.setTemplate("");
            return true;
         case 153:
            new MenuHangDong().show();
            return true;
         case 154:
            Display.getDisplay(GameMidlet.g).setCurrent(new Setting());
            return true;
         case 155:
            GameScr.gI()
               .showAlert(
                  "Hướng dẫn",
                  "-> Thuê mod phiên bản LH zalo 03 789 16676\n\n* Chức Năng :\nAUTO NVCT\n- Chat \"as10\" : Auto Lên Level 10\n- Chat \"as20\" : Auto Lên Level 20\n- Chat \"nv49\" : Auto Nhiệm Vụ 49\n- Chat \"nv53\" : Auto Nhiệm Vụ 53\n- Chat \"nv55\" : Auto Nhiệm Vụ 55\n\nMENU NST\n- Kích yên\n- Lọc đồ\n- Cài skill\n- Auto nhóm\n- Auto buff\n- Pk âm: cài đặt khu và map để pk âm tránh lên level\n- Pk người:\n  + List pk: danh sách pk\n  + List không pk: danh sách loại bỏ qua khi pk\n\nHD CÀI PK NGƯỜI:\n- Chat \"cd\" mở cài đặt setting để pk người\n- Cài xong chat \"autopk\" để áp dụng các option trong cài đặt\n- Khi sử dụng \"akn\", ae phải tích chế độ \"chỉ pk người\" trong cài đặt\n+ Chat \"akn\" sau đó di chuyển tay chỉ vào ai đánh người đó\n+ Chat \"akn1\" áp sát đánh tất cả người trong map\n+ chat \"akn2\" áp sát chỉ đánh nick (trong list PK)\n+ chat \"akn3\" vừa đánh quái vừa đánh người trong khu\n\n* LỆNH CƠ BẢN MÌNH CÓ THAY VÀI LỆNH NHANH :\n\nChat \"a\" Để Cài Tọa Độ PK Âm + thông tin up\n\nChat \"hlct5\" - Khi Hiếu Chiến Trên 5 Nó Tự Ăn\n\nChat \"p\" tắt auto tàn sát\n\nChat \"nst\" Check Nick Up (Nhớ Kết Bạn 2 bên)",
                  false
               );
            return true;
         case 156:
            Code.isShowTL = AutoUtil.toggleSetting(Code.isShowTL, "hiện tinh luyện đồ", "isShowTL");
            return true;
         case 157:
            showTheme();
            return true;
         case 158:
            showMenuLatHinh();
            return true;
         case 159:
            Display.getDisplay(GameMidlet.g).setCurrent(new KichYen());
            return true;
         case 160:
            Display.getDisplay(GameMidlet.g).setCurrent(ScreenSettingSkill.gI());
            return true;
         case 161:
            FormAutoNhom.show();
            return true;
         case 162:
            FormAutoBuff.show();
            return true;
         case 163:
            showChanTinMenu();
            return true;
         case 164:
            Code.hideBackground = !Code.hideBackground;
            GameCanvas.loadBG(TileMap.versionMap);
            Code.popup_chat("Nền đen: " + (Code.hideBackground ? "Bật" : "Tắt"));
            GameCanvas.readPart();
            return true;
         case 165:
            Display.getDisplay(GameMidlet.g).setCurrent(FormAutoOnOff.gI());
            return true;
         case 1111:
            if (Code.chanKhiAuto50("Auto 10")) {
               return true;
            }

            Code.addmode(new AutoNv10());
            Code.popup_chat("Auto level 10");
            return true;
         case 1112:
            if (Code.chanKhiAuto50("Auto 20")) {
               return true;
            }

            Code.addmode(new AutoNv20());
            Code.popup_chat("Auto level 20");
            return true;
         case 1113:
            Code.n49.run();
            if (Code.chanKhiAuto50("Nhiệm vụ 49")) {
               return true;
            }

            Code.addmode(Code.n49);
            Code.popup_chat("Auto nv 49");
            return true;
         case 1114:
            Code.n53.run();
            if (Code.chanKhiAuto50("Nhiệm vụ 53")) {
               return true;
            }

            Code.addmode(Code.n53);
            Code.popup_chat("Auto nv 53");
            return true;
         case 1115:
            Code.n55.run();
            if (Code.chanKhiAuto50("Nhiệm vụ 55")) {
               return true;
            }

            Code.addmode(Code.n55);
            Code.popup_chat("Auto nv 55");
            return true;
         case 1181:
            Code.xoa(Code.listItemDel, Code.listItemDel[GameScr.indexSelect]);
            return true;
         case 1182:
            Code.sapxep(Code.listItemDel);
            return true;
         case 1183:
            Code.them(Code.listItemDel, Char.getMyChar().arrItemBag[GameScr.indexSelect].template.id);
            return true;
         case 1191:
            Code.xoa(Code.listItemPick, Code.listItemPick[GameScr.indexSelect]);
            return true;
         case 1192:
            Code.sapxep(Code.listItemPick);
            return true;
         case 1193:
            Code.them(Code.listItemPick, Char.getMyChar().arrItemBag[GameScr.indexSelect].template.id);
            return true;
         case 1211:
            try {
               Code.kc_nhat = Integer.parseInt(GameCanvas.al.a.getTemplate());
            } catch (Exception var24) {
            }

            GameCanvas.readPart();
            return true;
         case 1217:
            showMenuNvct();
            return true;
         case 1221:
            try {
               Code.kcts = Integer.parseInt(GameCanvas.al.a.getTemplate());
            } catch (Exception var23) {
            }

            GameCanvas.readPart();
            return true;
         case 1241:
            Code.e(GameCanvas.al.a.getTemplate());
            GameCanvas.readPart();
            return true;
         case 1261:
            try {
               Code.tdnm = Integer.parseInt(GameCanvas.al.a.getTemplate());
            } catch (Exception var22) {
            }

            if (Code.tdnm < 0L) {
               Code.tdnm = 0L;
            }

            RMS.saveRMSString("nextmap", String.valueOf(Code.tdnm));
            GameCanvas.readPart();
            return true;
         case 1272:
            showMenuLau();
            return true;
         case 1331:
            int var13 = 0;

            try {
               var13 = Integer.parseInt(GameCanvas.al.a.getTemplate());
            } catch (Exception var21) {
            }

            Service.gI().saleItem(GameScr.indexSelect, var13);
            GameCanvas.readPart();
            return true;
         case 1360:
            ItemFilterEngine.setMode(2);
            GameCanvas.actRemoveWaitAcceptFriend("Lọc đồ: " + ItemFilterEngine.modeLabel());
            return true;
         case 1361:
            ItemFilterEngine.setMode(0);
            GameCanvas.actRemoveWaitAcceptFriend("Lọc đồ: " + ItemFilterEngine.modeLabel());
            return true;
         case 1362:
            ItemFilterEngine.setMode(1);
            GameCanvas.actRemoveWaitAcceptFriend("Lọc đồ: " + ItemFilterEngine.modeLabel());
            return true;
         case 1363:
            ItemFilterEngine.setMode(3);
            GameCanvas.actRemoveWaitAcceptFriend("Lọc đồ: " + ItemFilterEngine.modeLabel());
            return true;
         case 1491:
            try {
               solgmoall = Integer.parseInt(GameCanvas.al.a.getTemplate());
            } catch (Exception var20) {
            }

            GameCanvas.readPart();
            new Thread(new MoAll1(GameScr.getItemFocus(3))).start();
            return true;
         case 1571:
            Code.currentBG = 0;
            RMS.saveRMSString("currentBG", String.valueOf(Code.currentBG));
            GameCanvas.actRemoveWaitAcceptFriend("Vui lòng thoát hẳn giả lập và mở lại game");
            return true;
         case 1572:
            Code.currentBG = 1;
            RMS.saveRMSString("currentBG", String.valueOf(Code.currentBG));
            GameCanvas.actRemoveWaitAcceptFriend("Vui lòng thoát hẳn giả lập và mở lại game");
            return true;
         case 1573:
            Code.currentBG = 2;
            RMS.saveRMSString("currentBG", String.valueOf(Code.currentBG));
            GameCanvas.actRemoveWaitAcceptFriend("Vui lòng thoát hẳn giả lập và mở lại game");
            return true;
         case 1574:
            GameCanvas.al.show("Nhập số phiếu cần lật", new Command1("OK", 1577), 1);
            GameCanvas.al.a.setTemplate("");
            return true;
         case 1575:
            GameCanvas.al.show("Tốc Độ Lật Hình ", new Command1("OK", 1576), 1);
            GameCanvas.al.a.setTemplate("");
            return true;
         case 1576:
            Code.speedLh = Integer.parseInt(GameCanvas.al.a.getTemplate());
            Code.popup_chat("Tốc Độ Lật Hình Của Bạn Là : " + Code.speedLh);
            RMS.saveRMSString("time_lat_hinh", String.valueOf(Code.speedLh));
            GameCanvas.readPart();
            return true;
         case 1577:
            Code.countLh = Integer.parseInt(GameCanvas.al.a.getTemplate());
            GameScr.gI().doOpenUI(38);
            new Thread(new AutoLatHinh(Code.countLh)).start();
            Code.popup_chat("Auto Lật " + Code.countLh + " Phiếu");
            GameCanvas.readPart();
            return true;
         case 1670:
            showMenuAuto50();
            return true;
         case 1671:
            FormAs50.show();
            return true;
         case 1672:
            Code.toggleAuto50();
            return true;
         case 1690:
            Code.setToiUu(!Code.toiUu);
            return true;
         case 12700:
            GameCanvas.al.show("Tốc độ game", new Command1("Đặt", 12701), 1);
            GameCanvas.al.a.setTemplate(String.valueOf(Code.speedGame));
            return true;
         case 12701:
            try {
               Code.speedGame = Integer.parseInt(GameCanvas.al.a.getTemplate());
            } catch (Exception var19) {
            }

            if (Code.speedGame < 1) {
               Code.speedGame = 1;
            }

            RMS.saveRMSString("speedGame", String.valueOf(Code.speedGame));
            GameCanvas.readPart();
            return true;
         case 12800:
            GameCanvas.al.show("Tele quái (ms)", new Command1("Đặt", 12801), 1);
            GameCanvas.al.a.setTemplate(String.valueOf(Code.tele_quai));
            return true;
         case 12801:
            try {
               Code.tele_quai = Long.parseLong(GameCanvas.al.a.getTemplate());
            } catch (Exception var18) {
            }

            if (Code.tele_quai < 0L) {
               Code.tele_quai = 0L;
            }

            RMS.saveRMSString("tele_quai", String.valueOf(Code.tele_quai));
            GameCanvas.readPart();
            return true;
         case 15011:
            try {
               speedAll = Long.parseLong(GameCanvas.al.a.getTemplate());
            } catch (Exception var17) {
            }

            GameCanvas.readPart();
            return true;
         case 15111:
            try {
               Code.delay_tele = Long.parseLong(GameCanvas.al.a.getTemplate());
            } catch (Exception var16) {
            }

            RMS.saveRMSString("delay_tele", String.valueOf(Code.delay_tele));
            GameCanvas.readPart();
            return true;
         case 15140:
            Char.lv_tbi = 1;
            return true;
         case 15141:
            Char.lv_tbi = 10;
            return true;
         case 15142:
            Char.lv_tbi = 20;
            return true;
         case 15143:
            Char.lv_tbi = 30;
            return true;
         case 15144:
            Char.lv_tbi = 40;
            return true;
         case 15145:
            Char.lv_tbi = 50;
            return true;
         case 15146:
            Char.lv_tbi = 60;
            return true;
         case 15150:
            Char.lv_hpmp = 1;
            return true;
         case 15151:
            Char.lv_hpmp = 10;
            return true;
         case 15152:
            Char.lv_hpmp = 30;
            return true;
         case 15153:
            Char.lv_hpmp = 50;
            return true;
         case 15154:
            Char.lv_hpmp = 70;
            return true;
         case 15161:
            Char.lv_da = 1;
            return true;
         case 15162:
            Char.lv_da = 2;
            return true;
         case 15163:
            Char.lv_da = 3;
            return true;
         case 15164:
            Char.lv_da = 4;
            return true;
         case 15165:
            Char.lv_da = 5;
            return true;
         case 15166:
            Char.lv_da = 6;
            return true;
         case 15167:
            Char.lv_da = 7;
            return true;
         case 15174:
            Char.lv_luyenda = 5;
            return true;
         case 15175:
            Char.lv_luyenda = 6;
            return true;
         case 15176:
            Char.lv_luyenda = 7;
            return true;
         case 15177:
            Char.lv_luyenda = 8;
            return true;
         case 15178:
            Char.lv_luyenda = 9;
            return true;
         case 15179:
            Char.lv_luyenda = 10;
            return true;
         case 15211:
            try {
               Code.time_tele_1 = Long.parseLong(GameCanvas.al.a.getTemplate());
            } catch (Exception var15) {
            }

            RMS.saveRMSString("time_tele_1", String.valueOf(Code.time_tele_1));
            GameCanvas.readPart();
            return true;
         case 110020:
            Code.tusat();
            return true;
         case 120061:
            ChatManager.c = !ChatManager.c;
            GameCanvas.actRemoveWaitAcceptFriend("Chat KTG: " + (ChatManager.c ? "Bật" : "Tắt"));
            return true;
         case 120062:
            ChatManager.d = !ChatManager.d;
            GameCanvas.actRemoveWaitAcceptFriend("Chat riêng: " + (ChatManager.d ? "Bật" : "Tắt"));
            return true;
         case 120063:
            ChatManager.blockPublic = !ChatManager.blockPublic;
            GameCanvas.actRemoveWaitAcceptFriend("Chat công cộng: " + (ChatManager.blockPublic ? "Bật" : "Tắt"));
            return true;
         case 120064:
            ChatManager.hideIngameName = !ChatManager.hideIngameName;
            GameCanvas.actRemoveWaitAcceptFriend("Ẩn ingame: " + (ChatManager.hideIngameName ? "Bật" : "Tắt"));
            return true;
         case 120065:
            ChatManager.blockNotify = !ChatManager.blockNotify;
            if (ChatManager.blockNotify) {
               Info.clear();
               InfoMe.clear();
            }

            GameCanvas.actRemoveWaitAcceptFriend("Chat thông báo: " + (ChatManager.blockNotify ? "Bật" : "Tắt"));
            return true;
         case 120066:
            ChatManager.setBlockAll(!ChatManager.isBlockAll());
            if (ChatManager.blockNotify) {
               Info.clear();
               InfoMe.clear();
            }

            GameCanvas.actRemoveWaitAcceptFriend("Chặn all: " + (ChatManager.isBlockAll() ? "Bật" : "Tắt"));
            return true;
         default:
            return false;
      }
   }

   static {
      if (RMS.loadRMSString("speedAll") != null) {
         try {
            speedAll = Long.parseLong(RMS.loadRMSString("speedAll"));
         } catch (Exception var1) {
            speedAll = 100L;
         }
      }
   }
}
