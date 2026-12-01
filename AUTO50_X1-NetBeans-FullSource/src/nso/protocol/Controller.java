package nso.protocol;

import java.io.*;
import javax.microedition.lcdui.*;
import nso.*;
import nso.app.*;
import nso.auto.*;
import nso.chat.*;
import nso.effect.*;
import nso.graphics.*;
import nso.model.*;
import nso.model.template.*;
import nso.net.*;
import nso.persistence.*;
import nso.resource.*;
import nso.screen.*;
import nso.ui.*;
import nso.util.*;
import nso.world.*;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.auto.Auto;
import nso.auto.AutoBuff;
import nso.auto.AutoMenu;
import nso.auto.AutoSignal;
import nso.auto.BinhHelper;
import nso.auto.Code;
import nso.auto.ItemFilterEngine;
import nso.auto.ListBlock;
import nso.auto.ListGroup;
import nso.auto.TraceTask1011;
import nso.effect.DataSkillEff;
import nso.effect.Effect;
import nso.effect.EffectAuto;
import nso.effect.EffectData;
import nso.effect.ServerEffect;
import nso.graphics.Frame;
import nso.graphics.ImageIcon;
import nso.graphics.ImageInfo;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.model.Char;
import nso.model.CharPartInfo;
import nso.model.Clan;
import nso.model.Clan_ThanThu;
import nso.model.Friend;
import nso.model.Item;
import nso.model.ItemOption;
import nso.model.ItemTemplate;
import nso.model.ItemTemplates;
import nso.model.MainObject;
import nso.model.Member;
import nso.model.MobSoul;
import nso.model.NClass;
import nso.model.NpcTemplate;
import nso.model.Party;
import nso.model.Skill;
import nso.model.SkillOption;
import nso.model.Skills;
import nso.model.Waypoint;
import nso.model.template.EffectTemplate;
import nso.model.template.ItemOptionTemplate;
import nso.model.template.MobTemplate;
import nso.model.template.SkillOptionTemplate;
import nso.model.template.SkillTemplate;
import nso.net.Message;
import nso.net.Relogin;
import nso.net.ReloginSync;
import nso.net.SmsUtil;
import nso.persistence.RMS;
import nso.resource.GameData;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.screen.SelectCharScr;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.Info;
import nso.ui.InfoDlg;
import nso.ui.InfoMe;
import nso.util.Log;
import nso.util.MpCastLedger;
import nso.util.MyVector;
import nso.util.NinjaUtil;
import nso.world.BuNhin;
import nso.world.ItemMap;
import nso.world.Mob;
import nso.world.Npc;
import nso.world.TileMap;

public final class Controller implements Runnable {
   private static Controller a;
   private Message b;
   private static String[] c = new String[]{"Bạn chỉ có thể vào lại game sau ", " giây nữa"};
   private static String d = "Bạn chưa thể đi đến khu vực này.Hãy hoàn thành nhiệm vụ trước.";
   private static String e = "Cửa này vẫn chưa được mở.";
   private static String f = "Cửa này chỉ chứa được tối đa 2 người.";
   private static String g = "Số nhóm của khu vực này";
   private static String h = "Khu vực này đã đầy.";
   private static String i = "Thao tác quá nhanh.";
   public static boolean isVersion;
   public static MyVector listTextBlock = new MyVector();

   private static boolean containsBlockedKeyword(String var0) {
      String var1 = var0.toLowerCase();
      return var1.indexOf("bảo trì") >= 0 || var1.indexOf("phiên bản mod") >= 0 || var1.indexOf("khoá") >= 0 || var1.indexOf("khóa") >= 0;
   }

   private static boolean isAccountRejected(String var0) {
      String var1 = var0.toLowerCase();
      return var1.indexOf("mật khẩu") >= 0 && var1.indexOf("không chính xác") >= 0 || var1.indexOf("tài khoản không tồn tại") >= 0;
   }

   private static boolean isLoginCooldownText(String var0) {
      return var0.startsWith(c[0]) && var0.indexOf(c[1]) > c[0].length();
   }

   private static boolean isAccountLoginBan(String var0) {
      String var1 = var0.toLowerCase();
      return var1.indexOf("tài khoản") >= 0 && (var1.indexOf("bị khoá") >= 0 || var1.indexOf("bị khóa") >= 0) && var1.indexOf("đăng nhập lại sau") >= 0;
   }

   private static int extractDurationSec(String var0) {
      byte var1 = 1;
      int var2 = var0.indexOf("giây");
      if (var2 < 0) {
         var2 = var0.indexOf("giay");
      }

      if (var2 < 0) {
         var2 = var0.indexOf("phút");
         if (var2 < 0) {
            var2 = var0.indexOf("phut");
         }

         if (var2 >= 0) {
            var1 = 60;
         }
      }

      if (var2 < 0) {
         for (int var3 = 1; var3 < var0.length(); var3++) {
            if (var0.charAt(var3) == 's' && var0.charAt(var3 - 1) >= '0' && var0.charAt(var3 - 1) <= '9') {
               var2 = var3;
               break;
            }
         }
      }

      if (var2 <= 0) {
         return -1;
      } else {
         int var7 = var2;

         while (var7 > 0 && var0.charAt(var7 - 1) == ' ') {
            var7--;
         }

         int var4 = var7;

         while (var4 > 0 && var0.charAt(var4 - 1) >= '0' && var0.charAt(var4 - 1) <= '9') {
            var4--;
         }

         if (var4 >= var7) {
            return -1;
         } else {
            try {
               return Integer.parseInt(var0.substring(var4, var7)) * var1;
            } catch (Exception var6) {
               return -1;
            }
         }
      }
   }

   public static Controller gI() {
      if (a == null) {
         a = new Controller();
      }

      return a;
   }

   public final void onDisconnected() {
      ItemFilterEngine.resetSession("DISCONNECT");
      Log.login("[DISCONNECT] onDisconnected mode=" + (Code.mode != null ? "SET" : "NULL") + " giuKetNoi=" + Code.giuKetNoi);
      if (Code.mode != null) {
         Relogin.onDisconnect();
      } else {
         GameCanvas.startOK(TextGame.dy, 8884, null);
      }
   }

   private static void requestItemPlayer(Message var0) {
      try {
         int var1 = var0.reader().readUnsignedByte();
         Item var2;
         (var2 = GameScr.currentCharViewInfo.arrItemBody[var1]).expires = var0.reader().readLong();
         var2.saleCoinLock = var0.reader().readInt();
         var2.sys = var0.reader().readByte();
         var2.options = new MyVector();

         try {
            while (true) {
               var2.options.addElement(new ItemOption(var0.reader().readUnsignedByte(), var0.reader().readInt()));
            }
         } catch (Exception var4) {
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   private static void viewItemAuction(Message var0) {
      try {
         Item var1 = null;
         int var2 = var0.reader().readInt();

         for (int var3 = 0; var3 < GameScr.cf.length; var3++) {
            if (GameScr.cf[var3].a.itemId == var2) {
               var1 = GameScr.cf[var3].a;
               break;
            }
         }

         var1.typeUI = 37;
         var1.expires = -1L;
         var1.saleCoinLock = var0.reader().readInt();
         if (var1.isTypeBody() || var1.isTypeMounts()) {
            var1.options = new MyVector();

            try {
               var1.upgrade = var0.reader().readByte();
               var1.sys = var0.reader().readByte();

               while (true) {
                  var1.options.addElement(new ItemOption(var0.reader().readUnsignedByte(), var0.reader().readInt()));
               }
            } catch (Exception var4) {
               return;
            }
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

    public final void onMessage(final Message b) {
        try {
            switch (b.command) {
                case -30: {
                    this.messageSubCommand(b);
                    return;
                }
                case -29: {
                    messageNotLogin(b);
                    return;
                }
                case -28: {
                    this.messageNotMap(b);
                    return;
                }
                default: {
                    return;
                }
                case -26: {
                    final String utf = b.reader().readUTF();
                    Log.login("[PACKET-26] " + utf);
                    if (Code.isAuto50Active()) {
                        Log.as50("[AS50] <<< cmd -26: " + utf);
                        SettingNv.xuLyTextServer(utf);
                    }
                    if (GameCanvas.currentScreen != GameScr.instance) {
                        GameCanvas.setLoginStatus(utf);
                        if (!Relogin.isDisconnect && GameCanvas.giaylogin <= 0) {
                            GameCanvas.actRemoveWaitAcceptFriend(utf);
                        }
                    }
                    else {
                        GameCanvas.actRemoveWaitAcceptFriend(utf);
                    }
                    if (Code.ghiNhanTuChoiKhu(utf) && Auto.choKetQuaKhu && !utf.equals((Object)Controller.h)) {
                        TileMap.wakeMapLoad();
                    }
                    if (containsBlockedKeyword(utf) && GameCanvas.currentScreen != GameScr.instance) {
                        Session_ME.gI().close();
                    }
                    if (isAccountRejected(utf)) {
                        Relogin.accountRejected = true;
                        AutoSignal.signalLoginProgress();
                    }
                    if (utf.equals((Object)Controller.i)) {
                        Code.thaotacnhanh = true;
                        if (TileMap.phong_af) {
                            TileMap.wakeMapLoad();
                        }
                        return;
                    }
                    if (utf.equals((Object)Controller.d)) {
                        TileMap.mapDeniedAt = System.currentTimeMillis();
                    }
                    if (TileMap.phong_af && (utf.equals((Object)Controller.d) || utf.equals((Object)Controller.e) || utf.equals((Object)Controller.f) || utf.equals((Object)Controller.h) || utf.startsWith(Controller.g))) {
                        if (TileMap.phong_ae) {
                            TileMap.phong_ae = false;
                        }
                        else {
                            GameCanvas.readPart();
                        }
                        TileMap.wakeMapLoad();
                        return;
                    }
                    final int durationSec = extractDurationSec(utf);
                    if (durationSec > 0) {
                        if (utf.indexOf("khu") >= 0 || utf.indexOf("Khu") >= 0) {
                            Code.ghiNhanCdKhuServer();
                            GameCanvas.delaychuyenkhu = durationSec;
                            Log.login("[PACKET-26] Zone cooldown: " + durationSec + "s");
                        }
                        else if (GameCanvas.currentScreen != GameScr.instance && isLoginCooldownText(utf)) {
                            final int n = isAccountLoginBan(utf) ? 10 : 2;
                            Session_ME.gI().close();
                            ReloginSync.stop();
                            AutoSignal.signalLoginProgress();
                            GameCanvas.giaylogin = durationSec + n;
                            GameCanvas.timesau = (GameCanvas.timetrc = System.currentTimeMillis());
                            Log.login("[PACKET-26] Login cooldown: " + durationSec + "s (+" + n + ")");
                        }
                        if (TileMap.phong_af) {
                            TileMap.wakeMapLoad();
                        }
                    }
                    return;
                }
                case -25: {
                    final String utf2 = b.reader().readUTF();
                    if (Code.isAuto50Active()) {
                        Log.as50("[AS50] <<< cmd -25: " + utf2);
                        SettingNv.xuLyTextServer(utf2);
                    }
                    if (!GetData.isContains(utf2)) {
                        Info.addInfo(utf2, 150, mFont.d);
                        ChatManager.gI().addChat(TextGame.ok[0], TextGame.qo, utf2);
                    }
                    return;
                }
                case -24: {
                    final String utf3 = b.reader().readUTF();
                    if (Code.isAuto50Active()) {
                        Log.as50("[AS50] <<< cmd -24: " + utf3);
                        SettingNv.xuLyTextServer(utf3);
                    }
                    if (Code.ghiNhanTuChoiKhu(utf3) && Auto.choKetQuaKhu) {
                        TileMap.wakeMapLoad();
                    }
                    if (utf3.indexOf("\u0111ang \u0111\u1ee9ng nh\u00ecn b\u1ea1n") > 0) {
                        Code.f(utf3.substring(0, utf3.indexOf("\u0111ang \u0111\u1ee9ng nh\u00ecn b\u1ea1n")).trim());
                    }
                    if (Code.mode != null && utf3.equals((Object)"Kh\u00f4ng \u0111\u1ee7 MP \u0111\u1ec3 s\u1eed d\u1ee5ng")) {
                        Auto.ghiNhanThieuMp(MpCastLedger.tuChoiCast());
                    }
                    if (Code.ig_lead != null && !Code.ig_lead.equals((Object)Char.getMyChar().cName) && utf3.equals((Object)"\u0110\u1ed1i ph\u01b0\u01a1ng \u0111ang \u1edf trong nh\u00f3m kh\u00e1c.")) {
                        Service.gI().outParty();
                    }
                    if (AutoSignal.waitingPickItem && utf3.equals((Object)"V\u1eadt ph\u1ea9m c\u1ee7a ng\u01b0\u1eddi kh\u00e1c")) {
                        AutoSignal.signalPickItem();
                        final ItemMap itemFocus;
                        if ((itemFocus = Char.getMyChar().itemFocus) != null) {
                            itemFocus.k = true;
                        }
                    }
                    if (MenuHangDong.autohd_lbhd && MenuHangDong.autohd && !AutoHangDong.dung_lb && utf3.equals((Object)"S\u1ed1 l\u1ea7n v\u00e0o hang \u0111\u1ed9ng c\u00f2n 1 l\u1ea7n")) {
                        AutoHangDong.dung_lb = true;
                    }
                    InfoMe.addInfo(utf3, 50, mFont.j);
                    return;
                }
                case -23: {
                    final int int1 = b.reader().readInt();
                    String utf4 = b.reader().readUTF();
                    if (utf4.equals((Object)"Tr\u00f2 ch\u01a1i d\u00e0nh cho ng\u01b0\u1eddi ch\u01a1i tr\u00ean 12 tu\u1ed5i. Ch\u01a1i qu\u00e1 180 ph\u00fat m\u1ed7i ng\u00e0y s\u1ebd h\u1ea1i s\u1ee9c kh\u1ecfe")) {
                        utf4 = (String)NewScr.listText.elementAt(2);
                    }
                    Char char1;
                    if (Char.getMyChar().idChar == int1) {
                        char1 = Char.getMyChar();
                    }
                    else {
                        char1 = GameScr.findCharInMap(int1);
                    }
                    if (char1 == null) {
                        return;
                    }
                    if (ChatManager.blockPublic) {
                        ChatManager.gI().addChat(TextGame.oi[0], char1.displayName(), utf4);
                        return;
                    }
                    ChatPopup.addChatPopupOutSide(utf4, 100, char1);
                    ChatManager.gI().addChat(TextGame.oi[0], char1.displayName(), utf4);
                    return;
                }
                case -22: {
                    final String utf5 = b.reader().readUTF();
                    final String utf6 = b.reader().readUTF();
                    ChatManager.gI().addChat(utf5, utf5, utf6);
                    if ((!GameScr.cu || !ChatManager.gI().getCurrentChatTab().b.equals((Object)utf5)) && !ChatManager.d) {
                        ChatManager.gI().addWaitList(utf5);
                    }
                    Code.chatrieng(utf5, utf6);
                    return;
                }
                case -21: {
                    final String utf7 = b.reader().readUTF();
                    final String utf8 = b.reader().readUTF();
                    if (GetData.isContains(utf8)) {
                        return;
                    }
                    ChatManager.gI().addChat(TextGame.ok[0], ChatManager.hideAuthor(utf7), utf8);
                    if (!ChatManager.c) {
                        Info.addInfo(utf7 + ": " + utf8, 80, mFont.d);
                    }
                    return;
                }
                case -20: {
                    final String utf9 = b.reader().readUTF();
                    final String utf10 = b.reader().readUTF();
                    if (!utf10.startsWith("as50 ")) {
                        ChatManager.gI().addChat(TextGame.oj[0], ChatManager.hideAuthor(utf9), utf10);
                        if (!GameScr.cu || ChatManager.gI().getCurrentChatTab().a != 1) {
                            ChatManager.gI();
                            ChatManager.f = true;
                        }
                    }
                    Code.chatnhom(utf9, utf10);
                    return;
                }
                case -19: {
                    String author = b.reader().readUTF();
                    String text = b.reader().readUTF();
                    ChatManager.gI().addChat(TextGame.ol[0], ChatManager.hideAuthor(author), text);
                    if (!GameScr.cu || ChatManager.gI().getCurrentChatTab().a != 4) {
                        ChatManager.e = true;
                    }
                    return;
                }
                case -18: {
                    MpCastLedger.reset();
                    BinhHelper.reset();
                    Auto.xoaThieuMp();
                    GameCanvas.f = true;
                    GameScr.resetAllvector();
                    TileMap.t.removeAllElements();
                    final short mapID = TileMap.mapID;
                    final short mapID2 = (short)b.reader().readUnsignedByte();
                    final byte byte1 = b.reader().readByte();
                    final byte byte2 = b.reader().readByte();
                    final byte byte3 = b.reader().readByte();
                    final String utf11 = b.reader().readUTF();
                    final byte byte4 = b.reader().readByte();
                    AutoTansat.onServerMapReset(mapID2, byte4);
                    TileMap.mapID = mapID2;
                    TileMap.tileID = byte1;
                    TileMap.versionMap = byte2;
                    TileMap.bgID = byte3;
                    TileMap.mapName = utf11;
                    TileMap.zoneID = byte4;
                    ++TileMap.mapGeneration;
                    Code.onServerMapZoneConfirmed(TileMap.mapID, TileMap.zoneID);
                    System.gc();
                    Auto.tZoneEntered = System.currentTimeMillis();
                    Auto.lastEntryRemap = (TileMap.mapID != mapID);
                    if (Log.MAP) {
                        Log.map(">>> SERVER cho vao map " + (int)TileMap.mapID + " khu " + (int)TileMap.zoneID + ((TileMap.mapID != mapID) ? (" (doi map tu " + (int)mapID + ")") : " (cung map, doi khu)"));
                    }
                    TileMap.useTileImage();
                    try {
                        TileMap.loadMapFromCache();
                    }
                    catch (final Exception ex) {
                        Service.gI().requestMaptemplate(TileMap.mapID);
                        this.b = b;
                        return;
                    }
                    this.loadInfoMap(b);
                    if (Char.getMyChar().mobMe != null) {
                        Char.getMyChar().mobMe.x1 = Char.getMyChar().cx1;
                        Char.getMyChar().mobMe.y1 = Char.getMyChar().cy1 - 40;
                    }
                    return;
                }
                case -16: {
                    Auto.xoaThieuMp();
                    Char.eh = true;
                    Char.eg = true;
                    Mob.vEggMonter.removeAllElements();
                    GameScr.gI().eh = 0;
                    GameScr.gI().eg = 0;
                    Char.getMyChar().mobFocus = null;
                    Char.getMyChar().npcFocus = null;
                    Char.getMyChar().charFocus = null;
                    Char.getMyChar().itemFocus = null;
                    Char.getMyChar().focus.removeAllElements();
                    Char.getMyChar().db = -9999;
                    Char.getMyChar().dc = -9999;
                    GameScr.resetAllvector();
                    GameCanvas.resetBg();
                    if (GameScr.vParty.size() <= 1) {
                        GameScr.vParty.removeAllElements();
                    }
                    GameScr.gI().resetButton();
                    GameScr.gI().b = null;
                    return;
                }
                case -15: {
                    final short short1 = b.reader().readShort();
                    for (int i = 0; i < GameScr.vItemMap.size(); ++i) {
                        if (((ItemMap)GameScr.vItemMap.elementAt(i)).itemMapID == short1) {
                            GameScr.vItemMap.removeElementAt(i);
                            return;
                        }
                    }
                    return;
                }
                case -14: {
                    Char.getMyChar().itemFocus = null;
                    final short short2 = b.reader().readShort();
                    int j = 0;
                    while (j < GameScr.vItemMap.size()) {
                        final ItemMap itemMap;
                        if ((itemMap = (ItemMap)GameScr.vItemMap.elementAt(j)).itemMapID == short2) {
                            itemMap.setPoint(Char.getMyChar().cx1, Char.getMyChar().cy1 - 10);
                            itemMap.k = true;
                            AutoSignal.signalPickItem();
                            if (Log.ITEM) {
                                Log.item("<<< SERVER XAC NHAN minh nhat duoc id=" + (int)itemMap.template.id + " map#" + itemMap.itemMapID);
                            }
                            if (itemMap.template.type == 19) {
                                final int unsignedShort = b.reader().readUnsignedShort();
                                final Char myChar = Char.getMyChar();
                                myChar.yen += unsignedShort;
                                UpStats.onYen(unsignedShort);
                                if (itemMap.template.id == 238) {
                                    return;
                                }
                                InfoMe.addInfo(TextGame.km + " " + unsignedShort + " " + TextGame.kb);
                            }
                            else {
                                if (itemMap.template.type != 25 || itemMap.template.id == 238) {
                                    return;
                                }
                                InfoMe.addInfo(TextGame.km + " " + itemMap.template.name, 15, mFont.j);
                            }
                        }
                        else {
                            ++j;
                        }
                    }
                    return;
                }
                case -13: {
                    final short short3 = b.reader().readShort();
                    int k = 0;
                    while (k < GameScr.vItemMap.size()) {
                        final ItemMap itemMap2;
                        if ((itemMap2 = (ItemMap)GameScr.vItemMap.elementAt(k)).itemMapID == short3) {
                            final Char charInMap;
                            if ((charInMap = GameScr.findCharInMap(b.reader().readInt())) != null) {
                                itemMap2.setPoint(charInMap.cx1, charInMap.cy1 - 10);
                                if (itemMap2.x < charInMap.cx1) {
                                    charInMap.cdir = -1;
                                }
                                else if (itemMap2.x > charInMap.cx1) {
                                    charInMap.cdir = 1;
                                    return;
                                }
                                if (itemMap2 == Char.getMyChar().itemFocus) {
                                    itemMap2.k = true;
                                    AutoSignal.signalPickItem();
                                }
                            }
                        }
                        else {
                            ++k;
                        }
                    }
                    return;
                }
                case -12: {
                    final byte byte5 = b.reader().readByte();
                    final Item item = Char.getMyChar().arrItemBag[byte5];
                    GameScr.vItemMap.addElement(new ItemMap(b.reader().readShort(), item.template.id, Char.getMyChar().cx1, Char.getMyChar().cy1, b.reader().readShort(), b.reader().readShort()));
                    Char.getMyChar().arrItemBag[byte5] = null;
                    ItemFilterEngine.onDropAck(byte5, item);
                    return;
                }
                case -11: {
                    Char.getMyChar().cPk = b.reader().readByte();
                    final short short4 = b.reader().readShort();
                    final short short5 = b.reader().readShort();
                    if (Log.isBuffMoveWatchActive()) {
                        Log.buff("[QTRACE] " + Log.buffMoveLabel() + " SERVER CMD-11 DIE at=(" + (int)short4 + "," + (int)short5 + ") localBefore=(" + Char.getMyChar().cx1 + "," + Char.getMyChar().cy1 + ")");
                    }
                    Char.getMyChar().waitToDie(short4, short5);
                    try {
                        GameScr.setLevel_Exp(Char.getMyChar().cEXP = b.reader().readLong(), true);
                    }
                    catch (final Exception ex2) {}
                    Char.getMyChar().de = 0;
                    return;
                }
                case -10: {
                    if (Char.getMyChar().fh != 0 || Char.getMyChar().fi != 0) {
                        Char.getMyChar().cx1 = Char.getMyChar().fh;
                        Char.getMyChar().cy1 = Char.getMyChar().fi;
                        final Char myChar2 = Char.getMyChar();
                        final Char myChar3 = Char.getMyChar();
                        final short n2 = 0;
                        myChar3.fi = n2;
                        myChar2.fh = n2;
                    }
                    Char.getMyChar().liveFromDead();
                    Char.eh = false;
                    return;
                }
                case -8: {
                    final int int2 = b.reader().readInt();
                    final Char myChar4 = Char.getMyChar();
                    myChar4.yen += int2;
                    UpStats.onYen(int2);
                    GameScr.gI().el = int2;
                    GameScr.startFlyText((int2 > 0) ? ("+" + int2) : ("" + int2), Char.getMyChar().cx1, Char.getMyChar().cy1 - Char.getMyChar().bg - 10, 0, -2, 1);
                    return;
                }
                case -7: {
                    final int int3 = b.reader().readInt();
                    final Char myChar5 = Char.getMyChar();
                    myChar5.xu += int3;
                    final Char myChar6 = Char.getMyChar();
                    myChar6.yen -= int3;
                    GameScr.startFlyText("+" + int3, Char.getMyChar().cx1, Char.getMyChar().cy1 - Char.getMyChar().bg - 10, 0, -2, 1);
                    return;
                }
                case -6: {
                    final Char charInMap2;
                    if ((charInMap2 = GameScr.findCharInMap(b.reader().readInt())) != null) {
                        GameScr.vItemMap.addElement(new ItemMap(b.reader().readShort(), b.reader().readShort(), charInMap2.cx1, charInMap2.cy1, b.reader().readShort(), b.reader().readShort()));
                    }
                    return;
                }
                case -5: {
                    try {
                        final Mob get_Mob;
                        (get_Mob = Mob.get_Mob(b.reader().readUnsignedByte())).sys = b.reader().readByte();
                        get_Mob.levelBoss = b.reader().readByte();
                        get_Mob.x1 = get_Mob.i;
                        get_Mob.y1 = get_Mob.j;
                        get_Mob.status = 5;
                        get_Mob.ad = false;
                        get_Mob.hp = b.reader().readInt();
                        get_Mob.maxHp = get_Mob.hp;
                        if (get_Mob.getTemplate().e == 202) {
                            ServerEffect.addServerEffect(148, get_Mob.x1, get_Mob.y1, 0);
                        }
                        else {
                            ServerEffect.addServerEffect(60, get_Mob.x1, get_Mob.y1, 1);
                        }
                        Auto.add_Mob(get_Mob);
                    }
                    catch (final Exception ex3) {}
                    return;
                }
                case -4: {
                    Mob get_Mob2 = null;
                    try {
                        get_Mob2 = Mob.get_Mob(b.reader().readUnsignedByte());
                    }
                    catch (final Exception ex4) {}
                    if (get_Mob2 == null || get_Mob2.status == 0 || get_Mob2.status == 0) {
                        return;
                    }
                    get_Mob2.startDie();
                    if (Log.MOB) {
                        Log.mob("<<< SERVER quai#" + (int)get_Mob2.m + " tpl=" + get_Mob2.s + " CHET tai (" + get_Mob2.x1 + "," + get_Mob2.y1 + ")");
                    }
                    try {
                        int int4;
                        if ((int4 = b.reader().readInt()) < 0) {
                            int4 = Res.abs(int4) + 32767;
                        }
                        if (b.reader().readBoolean()) {
                            GameScr.startFlyText("-" + int4, get_Mob2.x1, get_Mob2.y1 - get_Mob2.l, 0, -2, 3);
                        }
                        else {
                            GameScr.startFlyText("-" + int4, get_Mob2.x1, get_Mob2.y1 - get_Mob2.l, 0, -2, 5);
                        }
                        final ItemMap itemMap3 = new ItemMap(b.reader().readShort(), b.reader().readShort(), get_Mob2.x1, get_Mob2.y1, b.reader().readShort(), b.reader().readShort());
                        GameScr.vItemMap.addElement(itemMap3);
                        if (Log.ITEM) {
                            Log.item("<<< SERVER roi do id=" + (int)itemMap3.template.id + " map#" + itemMap3.itemMapID + " tai (" + itemMap3.xEnd + "," + itemMap3.yEnd + ") cach " + Res.distance(Char.getMyChar().cx1, Char.getMyChar().cy1, itemMap3.xEnd, itemMap3.yEnd) + "px");
                        }
                        if (Res.abs(itemMap3.y - Char.getMyChar().cy1) < 24 && Res.abs(itemMap3.x - Char.getMyChar().cx1) < 24) {
                            Char.getMyChar().charFocus = null;
                        }
                    }
                    catch (final Exception ex5) {}
                    return;
                }
                case -3: {
                    Mob get_Mob3 = null;
                    try {
                        get_Mob3 = Mob.get_Mob(b.reader().readUnsignedByte());
                    }
                    catch (final Exception ex6) {}
                    if (get_Mob3 == null) {
                        return;
                    }
                    final int int5 = b.reader().readInt();
                    int int6;
                    try {
                        int6 = b.reader().readInt();
                    }
                    catch (final Exception ex7) {
                        int6 = 0;
                    }
                    if (get_Mob3.aa) {
                        Char.getMyChar().doInjure(int5, int6, false, -1);
                        get_Mob3.attackOtherInRange();
                    }
                    else {
                        get_Mob3.dame = int5;
                        get_Mob3.dameMp = int6;
                        get_Mob3.setAttack(Char.getMyChar());
                    }
                    get_Mob3.setTypeAtk(b.reader().readShort(), b.reader().readByte(), b.reader().readByte());
                    return;
                }
                case -2: {
                    Mob get_Mob4 = null;
                    try {
                        get_Mob4 = Mob.get_Mob(b.reader().readUnsignedByte());
                    }
                    catch (final Exception ex8) {}
                    if (get_Mob4 == null) {
                        return;
                    }
                    final Char charInMap3;
                    if ((charInMap3 = GameScr.findCharInMap(b.reader().readInt())) == null) {
                        return;
                    }
                    final int int7 = b.reader().readInt();
                    get_Mob4.dame = charInMap3.cHP - int7;
                    charInMap3.cHpNew = int7;
                    try {
                        charInMap3.cMP = b.reader().readInt();
                    }
                    catch (final Exception ex9) {}
                    if (get_Mob4.aa) {
                        charInMap3.doInjure(get_Mob4.dame, 0, false, -1);
                        get_Mob4.attackOtherInRange();
                    }
                    else {
                        get_Mob4.setAttack(charInMap3);
                    }
                    get_Mob4.setTypeAtk(b.reader().readShort(), b.reader().readByte(), b.reader().readByte());
                    return;
                }
                case -1: {
                    Mob get_Mob5 = null;
                    try {
                        get_Mob5 = Mob.get_Mob(b.reader().readUnsignedByte());
                    }
                    catch (final Exception ex10) {}
                    if (get_Mob5 == null) {
                        return;
                    }
                    get_Mob5.hp = b.reader().readInt();
                    int int8;
                    if ((int8 = b.reader().readInt()) < 0) {
                        int8 = Res.abs(int8) + 32767;
                    }
                    final boolean boolean1 = b.reader().readBoolean();
                    try {
                        get_Mob5.levelBoss = b.reader().readByte();
                        get_Mob5.maxHp = b.reader().readInt();
                        Auto.add_Mob(get_Mob5);
                    }
                    catch (final Exception ex11) {}
                    if (boolean1) {
                        GameScr.startFlyText("-" + int8, get_Mob5.x1, get_Mob5.y1 - get_Mob5.l, 0, -2, 3);
                    }
                    else {
                        GameScr.startFlyText("-" + int8, get_Mob5.x1, get_Mob5.y1 - get_Mob5.l, 0, -2, 5);
                    }
                    return;
                }
                case 0: {
                    final Char charInMap4;
                    if ((charInMap4 = GameScr.findCharInMap(b.reader().readInt())) == null) {
                        return;
                    }
                    charInMap4.cPk = b.reader().readByte();
                    if (charInMap4.idChar == Char.dv) {
                        Char.dr = true;
                    }
                    charInMap4.waitToDie(b.reader().readShort(), b.reader().readShort());
                    if (Char.getMyChar().charFocus == charInMap4) {
                        Char.getMyChar().charFocus = null;
                    }
                    return;
                }
                case 1: {
                    final int int9 = b.reader().readInt();
                    for (int l = 0; l < GameScr.vCharInMap.size(); ++l) {
                        Char char2 = null;
                        try {
                            char2 = (Char)GameScr.vCharInMap.elementAt(l);
                        }
                        catch (final Exception ex12) {}
                        if (char2 == null) {
                            return;
                        }
                        if (char2.idChar == int9) {
                            char2.ed = b.reader().readShort();
                            char2.ee = b.reader().readShort();
                            char2.moveTo(char2.ed, char2.ee);
                            char2.e = System.currentTimeMillis();
                            return;
                        }
                    }
                    return;
                }
                case 2: {
                    final int int10 = b.reader().readInt();
                    for (int n3 = 0; n3 < GameScr.vCharInMap.size(); ++n3) {
                        final Char char3;
                        if ((char3 = (Char)GameScr.vCharInMap.elementAt(n3)) != null && char3.idChar == int10) {
                            if (!char3.dh && char3.isHuman && !char3.isNhanban) {
                                ServerEffect.addServerEffect(60, char3.cx1, char3.cy1, 1);
                            }
                            else if (!char3.dh && char3.isNhanbanz() && !char3.isHuman) {
                                ServerEffect.addServerEffect(141, char3.cx1, char3.cy1, 0);
                            }
                            GameScr.vCharInMap.removeElementAt(n3);
                            Party.clear(int10);
                            if (!char3.isHumanz() && char3.cName.equals((Object)Char.getMyChar().cName)) {
                                Char.getMyChar().pthan = null;
                            }
                            return;
                        }
                    }
                    return;
                }
                case 3: {
                    final Char pthan;
                    (pthan = new Char()).idChar = b.reader().readInt();
                    if (readCharInfo(pthan, b)) {
                        GameScr.vCharInMap.addElement(pthan);
                        if (!pthan.isHumanz() && pthan.cName.equals((Object)Char.getMyChar().cName)) {
                            Char.getMyChar().pthan = pthan;
                        }
                    }
                    if (!Code.check_nhom2(pthan.cName)) {
                        return;
                    }
                    Service.gI().addParty(pthan.cName);
                    return;
                }
                case 4: {
                    final Char charInMap5;
                    if ((charInMap5 = GameScr.findCharInMap(b.reader().readInt())) == null) {
                        return;
                    }
                    if ((TileMap.tileTypeAtPixel(charInMap5.cx1, charInMap5.cy1) & 0x2) == 0x2) {
                        charInMap5.setSkillPaint(GameScr.aa[b.reader().readByte()], 0);
                    }
                    else {
                        charInMap5.setSkillPaint(GameScr.aa[b.reader().readByte()], 1);
                    }
                    if (charInMap5.bo) {
                        charInMap5.bo = false;
                        charInMap5.dz = System.currentTimeMillis();
                        ServerEffect.addServerEffect(60, charInMap5, 1);
                    }
                    if (charInMap5.bn) {
                        charInMap5.bn = false;
                        charInMap5.bp = true;
                    }
                    charInMap5.attMobs = new Mob[b.reader().readByte()];
                    for (int n4 = 0; n4 < charInMap5.attMobs.length; ++n4) {
                        final Mob get_Mob6 = Mob.get_Mob(b.reader().readUnsignedByte());
                        charInMap5.attMobs[n4] = get_Mob6;
                        if (n4 == 0) {
                            if (charInMap5.cx1 <= get_Mob6.x1) {
                                charInMap5.cdir = 1;
                            }
                            else {
                                charInMap5.cdir = -1;
                            }
                        }
                    }
                    charInMap5.mobFocus = charInMap5.attMobs[0];
                    final Char[] array = new Char[10];
                    int n5 = 0;
                    try {
                        for (n5 = 0; n5 < array.length; ++n5) {
                            final int int11;
                            Char char4;
                            if ((int11 = b.reader().readInt()) == Char.getMyChar().idChar) {
                                char4 = Char.getMyChar();
                            }
                            else {
                                char4 = GameScr.findCharInMap(int11);
                            }
                            array[n5] = char4;
                            if (n5 == 0) {
                                if (charInMap5.cx1 <= char4.cx1) {
                                    charInMap5.cdir = 1;
                                }
                                else {
                                    charInMap5.cdir = -1;
                                }
                            }
                        }
                    }
                    catch (final Exception ex13) {}
                    if (n5 <= 0) {
                        return;
                    }
                    charInMap5.attChars = new Char[n5];
                    for (int n6 = 0; n6 < charInMap5.attChars.length; ++n6) {
                        charInMap5.attChars[n6] = array[n6];
                    }
                    charInMap5.charFocus = charInMap5.attChars[0];
                    return;
                }
                case 5: {
                    final long long1 = b.reader().readLong();
                    Char.getMyChar().cExpDown = 0L;
                    final Char myChar7 = Char.getMyChar();
                    myChar7.cEXP += long1;
                    final int cLevel = Char.getMyChar().cLevel;
                    GameScr.setLevel_Exp(Char.getMyChar().cEXP, true);
                    if (cLevel != Char.getMyChar().cLevel) {
                        ServerEffect.addServerEffect(58, Char.getMyChar(), 1);
                    }
                    GameScr.startFlyText("+" + long1, Char.getMyChar().cx1, Char.getMyChar().cy1 - Char.getMyChar().bg, 0, -2, 2);
                    if (long1 >= 1000000L) {
                        InfoMe.addInfo(TextGame.km + " " + long1 + " " + TextGame.ha, 20, mFont.j);
                    }
                    return;
                }
                case 6: {
                    final ItemMap itemMap4 = new ItemMap(b.reader().readShort(), b.reader().readShort(), b.reader().readShort(), b.reader().readShort());
                    final byte[] byteArray_Int;
                    if ((byteArray_Int = NinjaUtil.readByteArray_Int(b)) != null && byteArray_Int.length > 0) {
                        itemMap4.imgCaptcha = new MyImage();
                        itemMap4.imgCaptcha.a = createImage(byteArray_Int);
                    }
                    GameScr.vItemMap.addElement(itemMap4);
                    return;
                }
                case 7: {
                    Char.getMyChar().arrItemBag[b.reader().readByte()].quantity = b.reader().readShort();
                    return;
                }
                case 8: {
                    final byte byte6 = b.reader().readByte();
                    Char.getMyChar().arrItemBag[byte6] = new Item();
                    Char.getMyChar().arrItemBag[byte6].typeUI = 3;
                    Char.getMyChar().arrItemBag[byte6].indexUI = byte6;
                    Char.getMyChar().arrItemBag[byte6].template = ItemTemplates.getPart(b.reader().readShort());
                    Char.getMyChar().arrItemBag[byte6].isLock = b.reader().readBoolean();
                    if (Char.getMyChar().arrItemBag[byte6].isTypeBody() || Char.getMyChar().arrItemBag[byte6].isTypeMounts()) {
                        Char.getMyChar().arrItemBag[byte6].upgrade = b.reader().readByte();
                    }
                    Char.getMyChar().arrItemBag[byte6].isExpires = b.reader().readBoolean();
                    try {
                        Char.getMyChar().arrItemBag[byte6].quantity = b.reader().readUnsignedShort();
                    }
                    catch (final Exception ex14) {
                        Char.getMyChar().arrItemBag[byte6].quantity = 1;
                    }
                    if (Char.getMyChar().arrItemBag[byte6].template.type == 16) {
                        GameScr.mpPotion += Char.getMyChar().arrItemBag[byte6].quantity;
                    }
                    if (Char.getMyChar().arrItemBag[byte6].template.type == 17) {
                        GameScr.hpPotion += Char.getMyChar().arrItemBag[byte6].quantity;
                    }
                    if (Char.getMyChar().arrItemBag[byte6].template.id == 340) {
                        final GameScr gi = GameScr.gI();
                        gi.ch += Char.getMyChar().arrItemBag[byte6].quantity;
                    }
                    if (GameScr.cs) {
                        if (GameScr.gI().ef.equals((Object)"")) {
                            final GameScr gi2 = GameScr.gI();
                            gi2.ef += Char.getMyChar().arrItemBag[byte6].template.name;
                        }
                        else {
                            final GameScr gi3 = GameScr.gI();
                            gi3.ef = gi3.ef + ", " + Char.getMyChar().arrItemBag[byte6].template.name;
                        }
                        return;
                    }
                    if (Char.getMyChar().arrItemBag[byte6].template.type != 20) {
                        InfoMe.addInfo(TextGame.km + " " + Char.getMyChar().arrItemBag[byte6].template.name);
                    }
                    return;
                }
                case 9: {
                    final Item item2 = Char.getMyChar().arrItemBag[b.reader().readUnsignedByte()];
                    short short6;
                    try {
                        short6 = b.reader().readShort();
                    }
                    catch (final Exception ex15) {
                        short6 = 1;
                    }
                    final Item item3 = item2;
                    item3.quantity += short6;
                    if (item2.template.type == 16) {
                        GameScr.mpPotion += short6;
                    }
                    if (item2.template.type == 17) {
                        GameScr.hpPotion += short6;
                    }
                    if (item2.template.id == 340) {
                        final GameScr gi4 = GameScr.gI();
                        gi4.ch += short6;
                    }
                    GameCanvas.readPart();
                    if (GameScr.cs) {
                        if (GameScr.gI().ef.equals((Object)"")) {
                            final GameScr gi5 = GameScr.gI();
                            gi5.ef += item2.template.name;
                        }
                        else {
                            final GameScr gi6 = GameScr.gI();
                            gi6.ef = gi6.ef + ", " + item2.template.name;
                        }
                        return;
                    }
                    if (item2.template.type == 20) {
                        return;
                    }
                    InfoMe.addInfo(TextGame.km + " " + item2.template.name);
                    return;
                }
                case 10: {
                    final byte byte7 = b.reader().readByte();
                    if (Char.getMyChar().arrItemBag[byte7].template.type == 16) {
                        GameScr.mpPotion -= Char.getMyChar().arrItemBag[byte7].quantity;
                    }
                    if (Char.getMyChar().arrItemBag[byte7].template.type == 17) {
                        GameScr.hpPotion -= Char.getMyChar().arrItemBag[byte7].quantity;
                    }
                    Char.getMyChar().arrItemBag[byte7] = null;
                    GameScr.gI();
                    if (GameScr.isPaintUI()) {
                        final GameScr gi7 = GameScr.gI();
                        final GameScr gi8 = GameScr.gI();
                        final Command1 command1 = null;
                        gi8.b = command1;
                        gi7.a = command1;
                    }
                    else {
                        GameScr.gI().resetButton();
                    }
                    return;
                }
                case 11: {
                    final byte byte8 = b.reader().readByte();
                    if (Char.getMyChar().arrItemBag[byte8].template.type == 24) {
                        InfoDlg.hide();
                    }
                    Char.getMyChar().useItem(byte8);
                    Char.getMyChar().readParam(b);
                    Char.getMyChar().eff5BuffHp = b.reader().readShort();
                    Char.getMyChar().eff5BuffMp = b.reader().readShort();
                    GameScr.gI().setLCR();
                    return;
                }
                case 13: {
                    Char.getMyChar().xu = b.reader().readInt();
                    Char.getMyChar().yen = b.reader().readInt();
                    Char.getMyChar().luong = b.reader().readInt();
                    GameCanvas.readPart();
                    return;
                }
                case 14: {
                    final byte byte9 = b.reader().readByte();
                    final Item item4 = Char.getMyChar().arrItemBag[byte9];
                    Char.getMyChar().yen = b.reader().readInt();
                    short short7;
                    try {
                        short7 = b.reader().readShort();
                    }
                    catch (final Exception ex16) {
                        short7 = 1;
                    }
                    final Item item5 = item4;
                    item5.quantity -= short7;
                    if (item4.template.type == 16) {
                        GameScr.mpPotion -= short7;
                    }
                    if (item4.template.type == 17) {
                        GameScr.hpPotion -= short7;
                    }
                    if (item4.quantity <= 0) {
                        Char.getMyChar().arrItemBag[item4.indexUI] = null;
                    }
                    if (!ItemFilterEngine.onSellAck(byte9, item4)) {
                        final GameScr gi9 = GameScr.gI();
                        final GameScr gi10 = GameScr.gI();
                        final Command1 command2 = null;
                        gi10.b = command2;
                        gi9.a = command2;
                        GameScr.gI().updateCommandForUI();
                        GameCanvas.readPart();
                    }
                    else if (Log.LOCDO) {
                        Log.locdo("event=UI_RESET_SKIP ack=SELL slot=" + (int)byte9 + " reason=FILTER_BACKGROUND");
                    }
                    return;
                }
                case 15: {
                    Char.getMyChar().itemBodyToBag(b);
                    return;
                }
                case 16: {
                    Char.getMyChar().itemBoxToBag(b);
                    return;
                }
                case 17: {
                    Char.getMyChar().itemBagToBox(b);
                    return;
                }
                case 18: {
                    final byte byte10 = b.reader().readByte();
                    int short8 = 1;
                    try {
                        short8 = b.reader().readShort();
                    }
                    catch (final Exception ex17) {}
                    if (Char.getMyChar().arrItemBag[byte10].template.type == 24) {
                        InfoDlg.hide();
                    }
                    if (Char.getMyChar().arrItemBag[byte10].template.type == 16) {
                        --GameScr.mpPotion;
                    }
                    if (Char.getMyChar().arrItemBag[byte10].template.type == 17) {
                        --GameScr.hpPotion;
                    }
                    if (Char.getMyChar().arrItemBag[byte10].quantity > short8) {
                        final Item item6 = Char.getMyChar().arrItemBag[byte10];
                        item6.quantity -= short8;
                    }
                    else {
                        Char.getMyChar().arrItemBag[byte10] = null;
                    }
                    if (GameScr.cr) {
                        GameScr.gI().setLCR();
                    }
                    return;
                }
                case 19: {
                    Char.getMyChar();
                    Char.crystalCollect(b, true);
                    return;
                }
                case 20: {
                    Char.getMyChar();
                    Char.crystalCollect(b, false);
                    return;
                }
                case 21: {
                    final byte byte11 = b.reader().readByte();
                    Char.getMyChar().luong = b.reader().readInt();
                    Char.getMyChar().xu = b.reader().readInt();
                    Char.getMyChar().yen = b.reader().readInt();
                    if (GameScr.ci != null) {
                        GameScr.ci.upgrade = b.reader().readByte();
                        GameScr.ci.isLock = true;
                        GameScr.ci.clearExpire();
                        if (byte11 == 1) {
                            GameScr.fi = GameScr.ad[53];
                            GameScr.fh = 0;
                        }
                    }
                    if (GameScr.ca != null) {
                        for (int n7 = 0; n7 < GameScr.ca.length; ++n7) {
                            GameScr.ca[n7] = null;
                        }
                    }
                    if (byte11 == 5 || byte11 == 6) {
                        if (GameScr.cj != null) {
                            GameScr.cj = null;
                        }
                        if (GameScr.cb != null) {
                            for (int n8 = 0; n8 < GameScr.cb.length; ++n8) {
                                GameScr.cb[n8] = null;
                            }
                        }
                    }
                    final GameScr gi11 = GameScr.gI();
                    final GameScr gi12 = GameScr.gI();
                    final Command1 command3 = null;
                    gi12.b = command3;
                    gi11.a = command3;
                    GameScr.gI().updateKeyBuyItemUI();
                    GameCanvas.readPart();
                    if (byte11 == 5) {
                        InfoMe.addInfo(TextGame.kt[0] + GameScr.ci.upgrade, 20, mFont.i);
                        return;
                    }
                    if (byte11 == 6) {
                        InfoMe.addInfo(TextGame.kt[1] + GameScr.ci.upgrade, 20, mFont.l);
                        return;
                    }
                    if (byte11 == 1) {
                        InfoMe.addInfo(TextGame.ks[0] + GameScr.ci.upgrade, 20, mFont.i);
                    }
                    else {
                        InfoMe.addInfo(TextGame.ks[1] + GameScr.ci.upgrade, 20, mFont.l);
                    }
                    return;
                }
                case 22: {
                    final byte byte12 = b.reader().readByte();
                    String s = TextGame.bg;
                    for (int n9 = 0; n9 < GameScr.cb.length; ++n9) {
                        GameScr.cb[n9] = null;
                    }
                    for (byte b2 = 0; b2 < byte12; ++b2) {
                        final Item item7;
                        (item7 = new Item()).typeUI = 3;
                        item7.indexUI = b.reader().readByte();
                        item7.template = ItemTemplates.getPart(b.reader().readShort());
                        item7.expires = -1L;
                        item7.quantity = 1;
                        item7.isLock = GameScr.cj.isLock;
                        Char.getMyChar().arrItemBag[item7.indexUI] = item7;
                        s += item7.template.name;
                        if (b2 < byte12 - 1) {
                            s += ", ";
                        }
                    }
                    GameScr.cj.upgrade = 0;
                    GameScr.cj.clearExpire();
                    final GameScr gi13 = GameScr.gI();
                    final GameScr gi14 = GameScr.gI();
                    final Command1 command4 = null;
                    gi14.b = command4;
                    gi13.a = command4;
                    GameScr.gI().updateCommandForUI();
                    GameCanvas.readPart();
                    InfoMe.addInfo(s);
                    GameScr.fi = GameScr.ad[66];
                    GameScr.fh = 0;
                    return;
                }
                case 23: {
                    final String utf12 = b.reader().readUTF();
                    if (Code.check_nhom1(utf12)) {
                        if (!Code.dangNghiNhom()) {
                            Service.gI().acceptPleaseParty(utf12);
                        }
                        return;
                    }
                    if (Code.loc_nhom) {
                        if (!ListGroup.contains(utf12)) {
                            GameCanvas.aj = null;
                        }
                        else {
                            GameCanvas.startYesNoDlg(utf12 + " " + TextGame.lz, 8889, utf12, 8882, null);
                        }
                        return;
                    }
                    if (ListBlock.contains(utf12)) {
                        GameCanvas.aj = null;
                    }
                    else {
                        GameCanvas.startYesNoDlg(utf12 + " " + TextGame.lz, 8889, utf12, 8882, null);
                    }
                    return;
                }
                case 25: {
                    for (byte byte13 = b.reader().readByte(), b3 = 0; b3 < byte13; ++b3) {
                        final int int12 = b.reader().readInt();
                        final short short9 = b.reader().readShort();
                        final short short10 = b.reader().readShort();
                        final int int13 = b.reader().readInt();
                        final Char charInMap6;
                        if ((charInMap6 = GameScr.findCharInMap(int12)) != null) {
                            charInMap6.cx1 = short9;
                            charInMap6.cy1 = short10;
                            charInMap6.cHP = int13;
                            charInMap6.e = System.currentTimeMillis();
                        }
                    }
                    return;
                }
                case 26: {
                    Char.getMyChar().de = b.reader().readUnsignedShort();
                    Char.getMyChar().df = b.reader().readUnsignedShort();
                    return;
                }
                case 27: {
                    final Mob get_Mob7 = Mob.get_Mob(b.reader().readUnsignedByte());
                    final int int14;
                    Char char5;
                    if ((int14 = b.reader().readInt()) == Char.getMyChar().idChar) {
                        char5 = Char.getMyChar();
                    }
                    else {
                        char5 = GameScr.findCharInMap(int14);
                    }
                    (char5.moveFast = new short[3])[0] = 0;
                    char5.moveFast[1] = (short)get_Mob7.x1;
                    char5.moveFast[2] = (short)get_Mob7.y1;
                    char5.ek = false;
                    return;
                }
                case 30: {
                    final short n10 = b.reader().readByte();
                    try {
                        GameScr.fk = b.reader().readUTF();
                        GameScr.fl = b.reader().readUTF();
                    }
                    catch (final Exception ex18) {}
                    GameScr.gI().doOpenUI(n10);
                    return;
                }
                case 31: {
                    Char.getMyChar().bs = b.reader().readInt();
                    Char.getMyChar().arrItemBox = new Item[b.reader().readUnsignedByte()];
                    for (int indexUI = 0; indexUI < Char.getMyChar().arrItemBox.length; ++indexUI) {
                        final short short11;
                        if ((short11 = b.reader().readShort()) != -1) {
                            Char.getMyChar().arrItemBox[indexUI] = new Item();
                            Char.getMyChar().arrItemBox[indexUI].typeUI = 4;
                            Char.getMyChar().arrItemBox[indexUI].indexUI = indexUI;
                            Char.getMyChar().arrItemBox[indexUI].template = ItemTemplates.getPart(short11);
                            Char.getMyChar().arrItemBox[indexUI].isLock = b.reader().readBoolean();
                            if (Char.getMyChar().arrItemBox[indexUI].isTypeBody() || Char.getMyChar().arrItemBox[indexUI].isTypeMounts()) {
                                Char.getMyChar().arrItemBox[indexUI].upgrade = b.reader().readByte();
                            }
                            Char.getMyChar().arrItemBox[indexUI].isExpires = b.reader().readBoolean();
                            Char.getMyChar().arrItemBox[indexUI].quantity = b.reader().readShort();
                        }
                    }
                    return;
                }
                case 33: {
                    final short typeUI;
                    if ((typeUI = b.reader().readByte()) == 14) {
                        GameScr.bu = new Item[b.reader().readByte()];
                        for (int n11 = 0; n11 < GameScr.bu.length; ++n11) {
                            GameScr.bu[n11] = new Item();
                            GameScr.bu[n11].typeUI = 14;
                            GameScr.bu[n11].indexUI = b.reader().readUnsignedByte();
                            GameScr.bu[n11].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 15) {
                        GameScr.bx = new Item[b.reader().readByte()];
                        for (int n12 = 0; n12 < GameScr.bx.length; ++n12) {
                            GameScr.bx[n12] = new Item();
                            GameScr.bx[n12].typeUI = 15;
                            GameScr.bx[n12].indexUI = b.reader().readUnsignedByte();
                            GameScr.bx[n12].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 32) {
                        GameScr.by = new Item[b.reader().readByte()];
                        for (int n13 = 0; n13 < GameScr.by.length; ++n13) {
                            GameScr.by[n13] = new Item();
                            GameScr.by[n13].typeUI = 32;
                            GameScr.by[n13].indexUI = b.reader().readUnsignedByte();
                            GameScr.by[n13].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 34) {
                        GameScr.bw = new Item[b.reader().readByte()];
                        for (int n14 = 0; n14 < GameScr.bw.length; ++n14) {
                            GameScr.bw[n14] = new Item();
                            GameScr.bw[n14].typeUI = 34;
                            GameScr.bw[n14].indexUI = b.reader().readUnsignedByte();
                            GameScr.bw[n14].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 35) {
                        GameScr.bv = new Item[b.reader().readByte()];
                        for (int n15 = 0; n15 < GameScr.bv.length; ++n15) {
                            GameScr.bv[n15] = new Item();
                            GameScr.bv[n15].typeUI = 35;
                            GameScr.bv[n15].indexUI = b.reader().readUnsignedByte();
                            GameScr.bv[n15].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 20) {
                        GameScr.bb = new Item[b.reader().readByte()];
                        for (int n16 = 0; n16 < GameScr.bb.length; ++n16) {
                            GameScr.bb[n16] = new Item();
                            GameScr.bb[n16].typeUI = typeUI;
                            GameScr.bb[n16].indexUI = b.reader().readUnsignedByte();
                            GameScr.bb[n16].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 21) {
                        GameScr.bc = new Item[b.reader().readByte()];
                        for (int n17 = 0; n17 < GameScr.bc.length; ++n17) {
                            GameScr.bc[n17] = new Item();
                            GameScr.bc[n17].typeUI = typeUI;
                            GameScr.bc[n17].indexUI = b.reader().readUnsignedByte();
                            GameScr.bc[n17].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 22) {
                        GameScr.bd = new Item[b.reader().readByte()];
                        for (int n18 = 0; n18 < GameScr.bd.length; ++n18) {
                            GameScr.bd[n18] = new Item();
                            GameScr.bd[n18].typeUI = typeUI;
                            GameScr.bd[n18].indexUI = b.reader().readUnsignedByte();
                            GameScr.bd[n18].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 23) {
                        GameScr.be = new Item[b.reader().readByte()];
                        for (int n19 = 0; n19 < GameScr.be.length; ++n19) {
                            GameScr.be[n19] = new Item();
                            GameScr.be[n19].typeUI = typeUI;
                            GameScr.be[n19].indexUI = b.reader().readUnsignedByte();
                            GameScr.be[n19].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 24) {
                        GameScr.bf = new Item[b.reader().readByte()];
                        for (int n20 = 0; n20 < GameScr.bf.length; ++n20) {
                            GameScr.bf[n20] = new Item();
                            GameScr.bf[n20].typeUI = typeUI;
                            GameScr.bf[n20].indexUI = b.reader().readUnsignedByte();
                            GameScr.bf[n20].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 25) {
                        GameScr.bg = new Item[b.reader().readByte()];
                        for (int n21 = 0; n21 < GameScr.bg.length; ++n21) {
                            GameScr.bg[n21] = new Item();
                            GameScr.bg[n21].typeUI = typeUI;
                            GameScr.bg[n21].indexUI = b.reader().readUnsignedByte();
                            GameScr.bg[n21].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 26) {
                        GameScr.bh = new Item[b.reader().readByte()];
                        for (int n22 = 0; n22 < GameScr.bh.length; ++n22) {
                            GameScr.bh[n22] = new Item();
                            GameScr.bh[n22].typeUI = typeUI;
                            GameScr.bh[n22].indexUI = b.reader().readUnsignedByte();
                            GameScr.bh[n22].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 27) {
                        GameScr.bi = new Item[b.reader().readByte()];
                        for (int n23 = 0; n23 < GameScr.bi.length; ++n23) {
                            GameScr.bi[n23] = new Item();
                            GameScr.bi[n23].typeUI = typeUI;
                            GameScr.bi[n23].indexUI = b.reader().readUnsignedByte();
                            GameScr.bi[n23].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 28) {
                        GameScr.bj = new Item[b.reader().readByte()];
                        for (int n24 = 0; n24 < GameScr.bj.length; ++n24) {
                            GameScr.bj[n24] = new Item();
                            GameScr.bj[n24].typeUI = typeUI;
                            GameScr.bj[n24].indexUI = b.reader().readUnsignedByte();
                            GameScr.bj[n24].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 29) {
                        GameScr.bk = new Item[b.reader().readByte()];
                        for (int n25 = 0; n25 < GameScr.bk.length; ++n25) {
                            GameScr.bk[n25] = new Item();
                            GameScr.bk[n25].typeUI = typeUI;
                            GameScr.bk[n25].indexUI = b.reader().readUnsignedByte();
                            GameScr.bk[n25].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 16) {
                        GameScr.bl = new Item[b.reader().readByte()];
                        for (int n26 = 0; n26 < GameScr.bl.length; ++n26) {
                            GameScr.bl[n26] = new Item();
                            GameScr.bl[n26].typeUI = typeUI;
                            GameScr.bl[n26].indexUI = b.reader().readUnsignedByte();
                            GameScr.bl[n26].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 17) {
                        GameScr.bm = new Item[b.reader().readByte()];
                        for (int n27 = 0; n27 < GameScr.bm.length; ++n27) {
                            GameScr.bm[n27] = new Item();
                            GameScr.bm[n27].typeUI = typeUI;
                            GameScr.bm[n27].indexUI = b.reader().readUnsignedByte();
                            GameScr.bm[n27].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 18) {
                        GameScr.bn = new Item[b.reader().readByte()];
                        for (int n28 = 0; n28 < GameScr.bn.length; ++n28) {
                            GameScr.bn[n28] = new Item();
                            GameScr.bn[n28].typeUI = typeUI;
                            GameScr.bn[n28].indexUI = b.reader().readUnsignedByte();
                            GameScr.bn[n28].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 19) {
                        GameScr.bo = new Item[b.reader().readByte()];
                        for (int n29 = 0; n29 < GameScr.bo.length; ++n29) {
                            GameScr.bo[n29] = new Item();
                            GameScr.bo[n29].typeUI = typeUI;
                            GameScr.bo[n29].indexUI = b.reader().readUnsignedByte();
                            GameScr.bo[n29].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 2) {
                        GameScr.bp = new Item[b.reader().readByte()];
                        for (int n30 = 0; n30 < GameScr.bp.length; ++n30) {
                            GameScr.bp[n30] = new Item();
                            GameScr.bp[n30].typeUI = typeUI;
                            GameScr.bp[n30].indexUI = b.reader().readUnsignedByte();
                            GameScr.bp[n30].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 6) {
                        GameScr.bq = new Item[b.reader().readByte()];
                        for (int n31 = 0; n31 < GameScr.bq.length; ++n31) {
                            GameScr.bq[n31] = new Item();
                            GameScr.bq[n31].typeUI = typeUI;
                            GameScr.bq[n31].indexUI = b.reader().readUnsignedByte();
                            GameScr.bq[n31].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI == 7) {
                        GameScr.br = new Item[b.reader().readByte()];
                        for (int n32 = 0; n32 < GameScr.br.length; ++n32) {
                            GameScr.br[n32] = new Item();
                            GameScr.br[n32].typeUI = typeUI;
                            GameScr.br[n32].isLock = true;
                            GameScr.br[n32].indexUI = b.reader().readUnsignedByte();
                            GameScr.br[n32].template = ItemTemplates.getPart(b.reader().readShort());
                        }
                        return;
                    }
                    if (typeUI != 8) {
                        if (typeUI == 9) {
                            GameScr.bt = new Item[b.reader().readByte()];
                            for (int n33 = 0; n33 < GameScr.bt.length; ++n33) {
                                GameScr.bt[n33] = new Item();
                                GameScr.bt[n33].typeUI = typeUI;
                                GameScr.bt[n33].isLock = true;
                                GameScr.bt[n33].indexUI = b.reader().readUnsignedByte();
                                GameScr.bt[n33].template = ItemTemplates.getPart(b.reader().readShort());
                            }
                        }
                        return;
                    }
                    GameScr.bs = new Item[b.reader().readByte()];
                    for (int n34 = 0; n34 < GameScr.bs.length; ++n34) {
                        GameScr.bs[n34] = new Item();
                        GameScr.bs[n34].typeUI = typeUI;
                        GameScr.bs[n34].indexUI = b.reader().readUnsignedByte();
                        GameScr.bs[n34].template = ItemTemplates.getPart(b.reader().readShort());
                    }
                    return;
                }
                case 34: {
                    final MyVector myVector = new MyVector();
                    final String utf13;
                    if (!(utf13 = b.reader().readUTF()).equals((Object)"")) {
                        GameScr.gI().showAlert(null, utf13, true);
                    }
                    for (byte byte14 = b.reader().readByte(), b4 = 0; b4 < byte14; ++b4) {
                        myVector.addElement(new Command1(b.reader().readUTF(), GameCanvas.instance, 88819, new Short(b.reader().readShort())));
                    }
                    GameCanvas.af.startAt(myVector);
                    return;
                }
                case 36: {
                    GameScr.gI().openUIZone(b);
                    return;
                }
                case 37: {
                    GameScr.gI().ee = b.reader().readUTF();
                    GameScr.gI().openUITrade();
                    return;
                }
                case 38: {
                    final short short12 = b.reader().readShort();
                    int n35 = 0;
                    while (n35 < GameScr.vNpc.size()) {
                        final Npc npc;
                        if ((npc = (Npc)GameScr.vNpc.elementAt(n35)).npcTemplate.npcTemplateId == short12 && npc.equals((Object)Char.getMyChar().npcFocus)) {
                            final String utf14 = b.reader().readUTF();
                            ChatPopup.addChatPopupMultiLine(utf14, 1000, npc);
                            if (npc.npcTemplate.npcTemplateId == 0) {
                                if (utf14.equals((Object)"S\u1ed1 l\u1ea7n v\u00e0o trong hang h\u00f4m nay c\u1ee7a con \u0111\u00e3 h\u1ebft.") && Code.mode instanceof AutoHangDong) {
                                    GameScr.npc_b(0, 2, 0);
                                    AutoUtil.sleep(200L);
                                    Service.gI().rewardPB();
                                    Code.remode();
                                }
                                TileMap.waitMapLoad();
                                return;
                            }
                            if (npc.npcTemplate.npcTemplateId != 25) {
                                return;
                            }
                            if (Code.isAuto50Active()) {
                                Log.as50("[AS50] <<< TEXT NPC " + npc.npcTemplate.npcTemplateId + ": " + utf14);
                                AutoNv.onNpcText(npc.npcTemplate.npcTemplateId, utf14);
                                return;
                            }
                            if (Code.mode instanceof AutoNVHN) {
                                AutoNVHN.onServerMessage(utf14);
                                return;
                            }
                            if (!utf14.equals((Object)"H\u00f4m nay con \u0111\u00e3 l\u00e0m h\u1ebft nhi\u1ec7m v\u1ee5 ta giao. H\u00e3y quay l\u1ea1i v\u00e0o ng\u00e0y h\u00f4m sau.")) {
                                return;
                            }
                        }
                        else {
                            ++n35;
                        }
                    }
                    return;
                }
                case 39: {
                    final short short13 = b.reader().readShort();
                    for (int n36 = 0; n36 < GameScr.vNpc.size(); ++n36) {
                        final Npc npc2;
                        if ((npc2 = (Npc)GameScr.vNpc.elementAt(n36)).npcTemplate.npcTemplateId == short13 && npc2.equals((Object)Char.getMyChar().npcFocus)) {
                            ChatPopup.addChatPopupOutSide(b.reader().readUTF(), 1000, npc2);
                            final String[] array2 = new String[b.reader().readByte()];
                            for (int n37 = 0; n37 < array2.length; ++n37) {
                                array2[n37] = b.reader().readUTF();
                            }
                            GameScr.gI();
                            GameScr.createConfirm(array2, npc2);
                            return;
                        }
                    }
                    return;
                }
                case 40: {
                    InfoDlg.hide();
                    GameCanvas.clearKeyHold();
                    GameCanvas.clearKeyPressed();
                    final MyVector myVector2 = new MyVector();
                    try {
                        while (true) {
                            myVector2.addElement(new Command1(b.reader().readUTF(), GameCanvas.instance, 88822, null));
                        }
                    }
                    catch (final Exception ex19) {
                        if (Char.getMyChar().npcFocus == null) {
                            return;
                        }
                        if (Char.getMyChar().npcFocus.npcTemplate.npcTemplateId == 25) {
                            GameScr.fiNpc25 = myVector2.size();
                            Log.as50("[AS50] <<< cmd 40 NPC 25: " + myVector2.size() + " muc dong -> fiNpc25=" + GameScr.fiNpc25);
                            AutoSignal.signalNpcEffect();
                        }
                        for (int n38 = 0; n38 < Char.getMyChar().npcFocus.npcTemplate.menu.length; ++n38) {
                            final String[] array3 = Char.getMyChar().npcFocus.npcTemplate.menu[n38];
                            myVector2.addElement(new Command1(array3[0], GameCanvas.instance, 88820, array3));
                        }
                        GameCanvas.af.startAt(myVector2);
                        GameCanvas.af.d = true;
                        return;
                    }
                }
                case 42: {
                    requestItemInfo(b);
                    return;
                }
                case 43: {
                    final Integer n39;
                    final Char charInMap7;
                    if ((charInMap7 = GameScr.findCharInMap(n39 = new Integer(b.reader().readInt()))) == null) {
                        return;
                    }
                    if (Code.mode instanceof AutoNhando) {
                        Service.gI().acceptInviteTrade(n39);
                        return;
                    }
                    if (Code.loc_nhom) {
                        if (!ListGroup.contains(charInMap7.cName)) {
                            GameCanvas.readPart();
                            Service.gI().cancelInviteTrade();
                        }
                        else {
                            GameCanvas.startYesNoDlg(charInMap7.cName + " " + TextGame.lt, 88810, n39, 88811, null);
                        }
                        return;
                    }
                    if (ListBlock.contains(charInMap7.cName)) {
                        GameCanvas.readPart();
                        Service.gI().cancelInviteTrade();
                    }
                    else {
                        GameCanvas.startYesNoDlg(charInMap7.cName + " " + TextGame.lt, 88810, n39, 88811, null);
                    }
                    return;
                }
                case 45: {
                    GameScr.gI().di = 1;
                    GameScr.gI().dk = b.reader().readInt();
                    GameScr.cd = new Item[12];
                    for (byte byte15 = b.reader().readByte(), indexUI2 = 0; indexUI2 < byte15; ++indexUI2) {
                        GameScr.cd[indexUI2] = new Item();
                        GameScr.cd[indexUI2].typeUI = 3;
                        GameScr.cd[indexUI2].indexUI = indexUI2;
                        GameScr.cd[indexUI2].template = ItemTemplates.getPart(b.reader().readShort());
                        GameScr.cd[indexUI2].isLock = false;
                        if (GameScr.cd[indexUI2].isTypeBody() || GameScr.cd[indexUI2].isTypeMounts()) {
                            GameScr.cd[indexUI2].upgrade = b.reader().readByte();
                        }
                        GameScr.cd[indexUI2].isExpires = b.reader().readBoolean();
                        GameScr.cd[indexUI2].quantity = b.reader().readShort();
                    }
                    if (GameScr.gI().dh == 1 && GameScr.gI().di == 1) {
                        GameScr.gI().dl = (int)(System.currentTimeMillis() / 1000L + 5L);
                    }
                    return;
                }
                case 46: {
                    GameScr.gI().di = 2;
                    if (GameScr.gI().dh >= 2 && GameScr.gI().di >= 2) {
                        InfoDlg.showWait();
                    }
                    return;
                }
                case 47: {
                    GameCanvas.x = 150;
                    final short short14 = b.reader().readShort();
                    final byte byte16 = b.reader().readByte();
                    final String utf15 = b.reader().readUTF();
                    final String utf16 = b.reader().readUTF();
                    final String[] array5;
                    final short[] array4 = new short[(array5 = new String[b.reader().readByte()]).length];
                    short short15 = -1;
                    for (int n40 = 0; n40 < array5.length; ++n40) {
                        final String utf17 = b.reader().readUTF();
                        array4[n40] = -1;
                        if (!utf17.equals((Object)"")) {
                            array5[n40] = utf17;
                        }
                    }
                    try {
                        short15 = b.reader().readShort();
                        for (int n41 = 0; n41 < array5.length; ++n41) {
                            array4[n41] = b.reader().readShort();
                        }
                    }
                    catch (final Exception ex20) {}
                    Char.getMyChar().ca = new Task(short14, byte16, utf15, utf16, array5, array4, short15);
                    Char.getMyChar().callEffTask(21);
                    if (Char.getMyChar().npcFocus != null) {
                        Npc.phong_ae();
                    }
                    AutoSignal.signalNpcEffect();
                    return;
                }
                case 48: {
                    if (Char.getMyChar().ca != null) {
                        GameCanvas.x = 100;
                        final Task ca = Char.getMyChar().ca;
                        ++ca.a;
                        Char.getMyChar().ca.f = 0;
                        if (Char.getMyChar().npcFocus != null && Char.getMyChar().npcFocus.f != null && Char.getMyChar().ca.a >= 2) {
                            Char.getMyChar().npcFocus.f = null;
                        }
                        if (Char.getMyChar().ca.a >= Char.getMyChar().ca.e.length - 1) {
                            Char.getMyChar().callEffTask(61);
                        }
                        else {
                            Char.getMyChar().callEffTask(21);
                        }
                        Npc.phong_ae();
                    }
                    AutoSignal.signalNpcEffect();
                    return;
                }
                case 49: {
                    final Char myChar8 = Char.getMyChar();
                    ++myChar8.ctaskId;
                    Char.getMyChar();
                    Char.clearTask();
                    return;
                }
                case 50: {
                    GameCanvas.x = 50;
                    Char.getMyChar().ca.f = b.reader().readShort();
                    if (Char.getMyChar().npcFocus != null) {
                        Npc.phong_ae();
                    }
                    return;
                }
                case 51: {
                    Mob get_Mob8 = null;
                    try {
                        get_Mob8 = Mob.get_Mob(b.reader().readUnsignedByte());
                    }
                    catch (final Exception ex21) {}
                    if (get_Mob8 != null) {
                        get_Mob8.hp = b.reader().readInt();
                        GameScr.startFlyText("", get_Mob8.x1, get_Mob8.y1 - get_Mob8.l, 0, -2, 4);
                    }
                    return;
                }
                case 52: {
                    Char.eg = false;
                    Char.eh = false;
                    final short short16 = b.reader().readShort();
                    final short short17 = b.reader().readShort();
                    if (Log.isBuffMoveWatchActive()) {
                        Log.buff("[QTRACE] " + Log.buffMoveLabel() + " SERVER CMD52 correct=(" + (int)short16 + "," + (int)short17 + ") localBefore=(" + Char.getMyChar().cx1 + "," + Char.getMyChar().cy1 + ")");
                    }
                    Char.getMyChar().cx1 = short16;
                    Char.getMyChar().cy1 = short17;
                    Char.getMyChar().eb = Char.getMyChar().cx1;
                    Char.getMyChar().ec = Char.getMyChar().cy1;
                    return;
                }
                case 53: {
                    GameScr.gI().resetButton();
                    final String utf18;
                    if (!(utf18 = b.reader().readUTF()).equals((Object)"typemoi")) {
                        GameScr.gI().showAlert(utf18, b.reader().readUTF(), false);
                    }
                    else {
                        GameScr.gI().showLucky_Draw(b.reader().readUTF(), b.reader().readShort(), b.reader().readUTF(), b.reader().readShort(), b.reader().readUTF(), b.reader().readShort(), b.reader().readUTF(), b.reader().readUTF(), b.reader().readByte());
                    }
                    return;
                }
                case 54: {
                    GameCanvas.gI().openWeb(b.reader().readUTF(), b.reader().readUTF(), b.reader().readUTF(), b.reader().readUTF());
                    return;
                }
                case 55: {
                    GameCanvas.gI().sendSms(b.reader().readUTF(), b.reader().readUTF(), b.reader().readShort(), b.reader().readUTF(), b.reader().readUTF());
                    return;
                }
                case 57: {
                    GameCanvas.readPart();
                    GameScr.gI().resetButton();
                    return;
                }
                case 58: {
                    GameScr.cc = null;
                    GameScr.cd = null;
                    if (GameScr.gI().dk > 0) {
                        final GameScr gi15 = GameScr.gI();
                        gi15.ef = gi15.ef + ", " + GameScr.gI().dk + " " + TextGame.ka;
                        GameScr.startFlyText("+" + GameScr.gI().dk, Char.getMyChar().cx1, Char.getMyChar().cy1 - Char.getMyChar().bg - 10, 0, -2, 6);
                    }
                    final GameScr gi16 = GameScr.gI();
                    final GameScr gi17 = GameScr.gI();
                    final int n42 = 0;
                    gi17.dk = n42;
                    gi16.dj = n42;
                    GameScr.gI().resetButton();
                    Char.getMyChar().xu = b.reader().readInt();
                    InfoDlg.hide();
                    if (!GameScr.gI().ef.equals((Object)"")) {
                        InfoMe.addInfo(TextGame.km + " " + GameScr.gI().ef);
                    }
                    return;
                }
                case 59: {
                    final String utf19 = b.reader().readUTF();
                    final Friend friend = new Friend(utf19, (byte)4);
                    GameScr.vFriendWait.addElement(friend);
                    InfoMe.addInfo(utf19 + " " + TextGame.ij, 20, mFont.i);
                    if (!GameScr.cp) {
                        return;
                    }
                    boolean b5 = false;
                    for (int n43 = 0; n43 < GameScr.vFriend.size(); ++n43) {
                        if (((Friend)GameScr.vFriend.elementAt(n43)).a.equals((Object)utf19)) {
                            b5 = true;
                            break;
                        }
                    }
                    if (!b5) {
                        GameScr.vFriend.addElement(friend);
                        GameScr.gI();
                        GameScr.sortList(0);
                        GameScr.av = 0;
                        GameScr.ba.clear();
                    }
                    return;
                }
                case 60: {
                    final Char charInMap8;
                    if ((charInMap8 = GameScr.findCharInMap(b.reader().readInt())) != null) {
                        Mob.CharAtt = charInMap8;
                    }
                    if (charInMap8 == null) {
                        return;
                    }
                    if ((TileMap.tileTypeAtPixel(charInMap8.cx1, charInMap8.cy1) & 0x2) == 0x2) {
                        charInMap8.setSkillPaint(GameScr.aa[b.reader().readByte()], 0);
                    }
                    else {
                        charInMap8.setSkillPaint(GameScr.aa[b.reader().readByte()], 1);
                    }
                    if (charInMap8.bo && charInMap8.em >= 500) {
                        charInMap8.bo = false;
                        charInMap8.dz = System.currentTimeMillis();
                        ServerEffect.addServerEffect(60, charInMap8, 1);
                    }
                    if (charInMap8.bn) {
                        charInMap8.bn = false;
                        charInMap8.bp = true;
                        if (charInMap8.em > 500) {
                            ServerEffect.addServerEffect(60, charInMap8, 1);
                        }
                    }
                    final Mob[] array6 = new Mob[10];
                    int n44 = 0;
                    try {
                        for (n44 = 0; n44 < array6.length; ++n44) {
                            final Mob get_Mob9 = Mob.get_Mob(b.reader().readUnsignedByte());
                            array6[n44] = get_Mob9;
                            if (n44 == 0) {
                                if (charInMap8.cx1 <= get_Mob9.x1) {
                                    charInMap8.cdir = 1;
                                }
                                else {
                                    charInMap8.cdir = -1;
                                }
                            }
                        }
                    }
                    catch (final Exception ex22) {}
                    if (n44 <= 0) {
                        return;
                    }
                    charInMap8.attMobs = new Mob[n44];
                    for (int n45 = 0; n45 < charInMap8.attMobs.length; ++n45) {
                        charInMap8.attMobs[n45] = array6[n45];
                    }
                    charInMap8.mobFocus = charInMap8.attMobs[0];
                    return;
                }
                case 61: {
                    final Char charInMap9;
                    if ((charInMap9 = GameScr.findCharInMap(b.reader().readInt())) == null) {
                        return;
                    }
                    if ((TileMap.tileTypeAtPixel(charInMap9.cx1, charInMap9.cy1) & 0x2) == 0x2) {
                        charInMap9.setSkillPaint(GameScr.aa[b.reader().readByte()], 0);
                    }
                    else {
                        charInMap9.setSkillPaint(GameScr.aa[b.reader().readByte()], 1);
                    }
                    if (charInMap9.bo) {
                        charInMap9.bo = false;
                        charInMap9.dz = System.currentTimeMillis();
                        if (charInMap9.em >= 500) {
                            ServerEffect.addServerEffect(60, charInMap9, 1);
                        }
                    }
                    if (charInMap9.bn) {
                        charInMap9.bn = false;
                        charInMap9.bp = true;
                        ServerEffect.addServerEffect(60, charInMap9, 1);
                    }
                    final Char[] array7 = new Char[10];
                    int n46 = 0;
                    try {
                        for (n46 = 0; n46 < array7.length; ++n46) {
                            final int int15;
                            Char char6;
                            if ((int15 = b.reader().readInt()) == Char.getMyChar().idChar) {
                                char6 = Char.getMyChar();
                            }
                            else {
                                char6 = GameScr.findCharInMap(int15);
                            }
                            array7[n46] = char6;
                            if (n46 == 0) {
                                if (charInMap9.cx1 <= char6.cx1) {
                                    charInMap9.cdir = 1;
                                }
                                else {
                                    charInMap9.cdir = -1;
                                }
                            }
                        }
                    }
                    catch (final Exception ex23) {}
                    if (n46 <= 0) {
                        return;
                    }
                    charInMap9.attChars = new Char[n46];
                    for (int n47 = 0; n47 < charInMap9.attChars.length; ++n47) {
                        charInMap9.attChars[n47] = array7[n47];
                    }
                    charInMap9.charFocus = charInMap9.attChars[0];
                    return;
                }
                case 62: {
                    final int int16;
                    if ((int16 = b.reader().readInt()) == Char.getMyChar().idChar) {
                        final Char myChar9;
                        (myChar9 = Char.getMyChar()).cHP = b.reader().readInt();
                        final int int17 = b.reader().readInt();
                        int int18 = 0;
                        try {
                            myChar9.cMP = b.reader().readInt();
                            int18 = b.reader().readInt();
                        }
                        catch (final Exception ex24) {}
                        final int n48;
                        if ((n48 = int17 + int18) == 0) {
                            GameScr.startFlyText("", myChar9.cx1, myChar9.cy1 - myChar9.bg, 0, -2, 7);
                            return;
                        }
                        if (n48 < 0) {
                            GameScr.startFlyText("-" + -n48, myChar9.cx1, myChar9.cy1 - myChar9.bg, 0, -2, 8);
                        }
                        else {
                            GameScr.startFlyText("-" + n48, myChar9.cx1, myChar9.cy1 - myChar9.bg, 0, -2, 0);
                        }
                        return;
                    }
                    else {
                        final Char charInMap10;
                        if ((charInMap10 = GameScr.findCharInMap(int16)) == null) {
                            return;
                        }
                        charInMap10.cHP = b.reader().readInt();
                        final int int19 = b.reader().readInt();
                        int int20 = 0;
                        try {
                            charInMap10.cMP = b.reader().readInt();
                            int20 = b.reader().readInt();
                        }
                        catch (final Exception ex25) {}
                        final int n49;
                        if ((n49 = int19 + int20) == 0) {
                            GameScr.startFlyText("", charInMap10.cx1, charInMap10.cy1 - charInMap10.bg, 0, -2, 4);
                            return;
                        }
                        if (n49 < 0) {
                            GameScr.startFlyText("-" + -n49, charInMap10.cx1, charInMap10.cy1 - charInMap10.bg, 0, -2, 3);
                        }
                        else {
                            GameScr.startFlyText("-" + n49, charInMap10.cx1, charInMap10.cy1 - charInMap10.bg, 0, -2, 5);
                        }
                        return;
                    }
                }
                case 63: {
                    final MyVector myVector3 = new MyVector();
                    try {
                        while (true) {
                            myVector3.addElement(new Command1(b.reader().readUTF(), GameCanvas.instance, 88817, null));
                        }
                    }
                    catch (final Exception ex26) {
                        GameCanvas.af.startAt(myVector3);
                        return;
                    }
                }
                case 64: {
                    final int int21;
                    Char char7;
                    if ((int21 = b.reader().readInt()) == Char.getMyChar().idChar) {
                        char7 = Char.getMyChar();
                    }
                    else {
                        char7 = GameScr.findCharInMap(int21);
                    }
                    (char7.moveFast = new short[3])[0] = 0;
                    final short short18 = b.reader().readShort();
                    final short short19 = b.reader().readShort();
                    char7.moveFast[1] = short18;
                    char7.moveFast[2] = short19;
                    char7.ek = false;
                    try {
                        final int int22;
                        Char char8;
                        if ((int22 = b.reader().readInt()) == Char.getMyChar().idChar) {
                            char8 = Char.getMyChar();
                        }
                        else {
                            char8 = GameScr.findCharInMap(int22);
                        }
                        char8.cx1 = short18;
                        char8.cy1 = short19;
                    }
                    catch (final Exception ex27) {
                        ex27.printStackTrace();
                    }
                    return;
                }
                case 65: {
                    final Char charInMap11;
                    if ((charInMap11 = GameScr.findCharInMap(b.reader().readInt())) == null) {
                        return;
                    }
                    if (Code.loc_nhom) {
                        if (!ListGroup.contains(charInMap11.cName)) {
                            GameCanvas.aj = null;
                        }
                        else {
                            GameCanvas.startYesNoDlg(charInMap11.cName + " " + TextGame.lw, 88812, charInMap11, 8882, null);
                        }
                        return;
                    }
                    if (ListBlock.contains(charInMap11.cName)) {
                        GameCanvas.aj = null;
                    }
                    else {
                        GameCanvas.startYesNoDlg(charInMap11.cName + " " + TextGame.lw, 88812, charInMap11, 8882, null);
                    }
                    return;
                }
                case 66: {
                    final int int23 = b.reader().readInt();
                    final int int24 = b.reader().readInt();
                    if (int23 != Char.getMyChar().idChar && int24 != Char.getMyChar().idChar) {
                        GameScr.findCharInMap(int23).db = int24;
                        GameScr.findCharInMap(int24).db = int23;
                        return;
                    }
                    if (int23 == Char.getMyChar().idChar) {
                        Char.getMyChar().db = int24;
                        Char.getMyChar().npcFocus = null;
                        Char.getMyChar().mobFocus = null;
                        Char.getMyChar().itemFocus = null;
                        Char.getMyChar().charFocus = GameScr.findCharInMap(Char.getMyChar().db);
                        Char.getMyChar().charFocus.db = Char.getMyChar().idChar;
                        GameScr.gI().dn = GameScr.gI().dm;
                        GameScr.gI().dm = int24;
                        Char.fg = true;
                        return;
                    }
                    if (int24 != Char.getMyChar().idChar) {
                        return;
                    }
                    Char.getMyChar().db = int23;
                    Char.getMyChar().npcFocus = null;
                    Char.getMyChar().mobFocus = null;
                    Char.getMyChar().itemFocus = null;
                    Char.getMyChar().charFocus = GameScr.findCharInMap(Char.getMyChar().db);
                    Char.getMyChar().charFocus.db = Char.getMyChar().idChar;
                    GameScr.gI().dn = GameScr.gI().dm;
                    GameScr.gI().dm = int23;
                    Char.fg = true;
                    return;
                }
                case 67: {
                    final int int25 = b.reader().readInt();
                    final int int26 = b.reader().readInt();
                    int int27 = 0;
                    try {
                        int27 = b.reader().readInt();
                    }
                    catch (final Exception ex28) {}
                    if (int25 == Char.getMyChar().idChar) {
                        final Char charInMap12 = GameScr.findCharInMap(int26);
                        if (int27 > 0) {
                            InfoMe.addInfo(TextGame.replaceParam(TextGame.iy, charInMap12.cName));
                            Char.getMyChar().cHP = int27;
                            Char.getMyChar().dd = 29;
                            if (charInMap12 != null) {
                                charInMap12.dd = 89;
                            }
                        }
                        else {
                            if (charInMap12 != null) {
                                charInMap12.dd = 59;
                            }
                            Char.getMyChar().dd = 59;
                            InfoMe.addInfo(TextGame.replaceParam(TextGame.iz, charInMap12.cName));
                        }
                        Char.getMyChar().db = -9999;
                        Char.getMyChar().charFocus = null;
                        if (GameScr.gI().dn >= 0) {
                            GameScr.gI().dm = GameScr.gI().dn;
                            GameScr.gI().dn = -1;
                        }
                        else {
                            GameScr.gI().dm = -1;
                        }
                        if (charInMap12 == null) {
                            return;
                        }
                        charInMap12.db = -9999;
                        return;
                    }
                    else {
                        if (int26 == Char.getMyChar().idChar) {
                            final Char charInMap13 = GameScr.findCharInMap(int25);
                            if (int27 > 0) {
                                if (charInMap13 != null) {
                                    charInMap13.cHP = int27;
                                }
                                if (charInMap13 != null) {
                                    charInMap13.dd = 29;
                                }
                                Char.getMyChar().dd = 89;
                                InfoMe.addInfo(TextGame.replaceParam(TextGame.ix, charInMap13.cName));
                            }
                            else {
                                if (charInMap13 != null) {
                                    charInMap13.dd = 59;
                                }
                                Char.getMyChar().dd = 59;
                                InfoMe.addInfo(TextGame.replaceParam(TextGame.iz, charInMap13.cName));
                            }
                            if (charInMap13 != null) {
                                charInMap13.db = -9999;
                            }
                            Char.getMyChar().db = -9999;
                            Char.getMyChar().charFocus = null;
                            if (GameScr.gI().dn >= 0) {
                                GameScr.gI().dm = GameScr.gI().dn;
                                GameScr.gI().dn = -1;
                            }
                            else {
                                GameScr.gI().dm = -1;
                            }
                            return;
                        }
                        final Char charInMap14 = GameScr.findCharInMap(int25);
                        final Char charInMap15 = GameScr.findCharInMap(int26);
                        if (int27 > 0) {
                            if (charInMap14 != null) {
                                charInMap14.cHP = int27;
                            }
                            if (charInMap14 != null) {
                                charInMap14.dd = 29;
                            }
                            if (charInMap15 != null) {
                                charInMap15.dd = 89;
                            }
                        }
                        else {
                            if (charInMap14 != null) {
                                charInMap14.dd = 59;
                            }
                            if (charInMap15 != null) {
                                charInMap15.dd = 59;
                            }
                        }
                        if (charInMap14 != null) {
                            charInMap14.db = -9999;
                        }
                        if (charInMap15 == null) {
                            return;
                        }
                        charInMap15.db = -9999;
                        return;
                    }
                }
                case 68: {
                    final Char charInMap16;
                    if ((charInMap16 = GameScr.findCharInMap(b.reader().readInt())) != null) {
                        charInMap16.dc = Char.getMyChar().idChar;
                        Char.getMyChar().npcFocus = null;
                        Char.getMyChar().mobFocus = null;
                        Char.getMyChar().itemFocus = null;
                        Char.getMyChar().charFocus = charInMap16;
                        Char.fg = true;
                        InfoMe.addInfo(charInMap16.cName + TextGame.jb, 20, mFont.l);
                    }
                    return;
                }
                case 69: {
                    Char.getMyChar().dc = b.reader().readInt();
                    Char.getMyChar().npcFocus = null;
                    Char.getMyChar().mobFocus = null;
                    Char.getMyChar().itemFocus = null;
                    Char.getMyChar().charFocus = GameScr.findCharInMap(Char.getMyChar().dc);
                    Char.fg = true;
                    return;
                }
                case 70: {
                    Char char9 = Char.getMyChar();
                    try {
                        char9 = GameScr.findCharInMap(b.reader().readInt());
                    }
                    catch (final Exception ex29) {}
                    char9.dc = -9999;
                    return;
                }
                case 71: {
                    final long long2 = b.reader().readLong();
                    final Char myChar10 = Char.getMyChar();
                    myChar10.cExpDown -= long2;
                    GameScr.startFlyText("+" + long2, Char.getMyChar().cx1, Char.getMyChar().cy1 - Char.getMyChar().bg, 0, -2, 2);
                    return;
                }
                case 72: {
                    Char.getMyChar().cPk = b.reader().readByte();
                    Char.getMyChar().waitToDie(b.reader().readShort(), b.reader().readShort());
                    Char.getMyChar().cEXP = GameScr.getMaxExp(Char.getMyChar().cLevel - 1);
                    Char.getMyChar().cExpDown = b.reader().readLong();
                    GameScr.setLevel_Exp(Char.getMyChar().cEXP, true);
                    return;
                }
                case 75: {
                    final BuNhin buNhin = new BuNhin(b.reader().readUTF(), b.reader().readShort(), b.reader().readShort());
                    GameScr.vBuNhin.addElement(buNhin);
                    ServerEffect.addServerEffect(60, buNhin.a, buNhin.b, 1);
                    return;
                }
                case 76: {
                    final Mob get_Mob10;
                    if ((get_Mob10 = Mob.get_Mob(b.reader().readUnsignedByte())) == null) {
                        return;
                    }
                    final BuNhin buNhinInMap;
                    if ((buNhinInMap = GameScr.findBuNhinInMap(b.reader().readShort())) != null) {
                        final short short20 = b.reader().readShort();
                        final byte byte17 = b.reader().readByte();
                        final short n50 = b.reader().readByte();
                        get_Mob10.setAttack(buNhinInMap);
                        get_Mob10.setTypeAtk(short20, byte17, (byte)n50);
                    }
                    return;
                }
                case 77: {
                    final BuNhin buNhin2 = (BuNhin)GameScr.vBuNhin.elementAt(b.reader().readShort());
                    GameScr.vBuNhin.removeElement(buNhin2);
                    ServerEffect.addServerEffect(60, buNhin2.a, buNhin2.b, 1);
                    return;
                }
                case 78: {
                    Mob get_Mob11 = null;
                    try {
                        get_Mob11 = Mob.get_Mob(b.reader().readUnsignedByte());
                    }
                    catch (final Exception ex30) {}
                    if (get_Mob11 != null && get_Mob11.status != 0 && get_Mob11.status != 0) {
                        get_Mob11.status = 0;
                        ServerEffect.addServerEffect(60, get_Mob11.x1, get_Mob11.y1, 1);
                        final ItemMap itemMap5 = new ItemMap(b.reader().readShort(), b.reader().readShort(), get_Mob11.x1, get_Mob11.y1, b.reader().readShort(), b.reader().readShort());
                        GameScr.vItemMap.addElement(itemMap5);
                        if (Res.abs(itemMap5.y - Char.getMyChar().cy1) < 24 && Res.abs(itemMap5.x - Char.getMyChar().cx1) < 24) {
                            Char.getMyChar().charFocus = null;
                        }
                    }
                    return;
                }
                case 79: {
                    final int int28 = b.reader().readInt();
                    final String utf20 = b.reader().readUTF();
                    if (Code.laTruongVuaDuoi(utf20) && GameScr.vParty.size() == 0) {
                        Service.gI().addPartyAccept(int28);
                        return;
                    }
                    if (Code.autoPtOn && Code.autoPtRole == 1 && Code.ig_lead != null && !utf20.equals((Object)Code.ig_lead)) {
                        Service.gI().addPartyCancel(int28);
                        return;
                    }
                    if (!utf20.equals((Object)Code.ig_lead) && !Code.check_nhom1(utf20)) {
                        if (Code.loc_nhom) {
                            if (ListGroup.contains(utf20)) {
                                GameCanvas.startYesNoDlg(utf20 + " " + TextGame.ly, 8887, new Integer(int28), 8888, new Integer(int28));
                            }
                            else {
                                Service.gI().addPartyCancel(int28);
                                GameCanvas.readPart();
                            }
                        }
                        else if (ListBlock.contains(utf20)) {
                            Service.gI().addPartyCancel(int28);
                            GameCanvas.readPart();
                        }
                        else {
                            GameCanvas.startYesNoDlg(utf20 + " " + TextGame.ly, 8887, new Integer(int28), 8888, new Integer(int28));
                        }
                        break;
                    }
                    Service.gI().addPartyAccept(int28);
                    return;
                }
                case 82: {
                    GameScr.vParty.removeAllElements();
                    final boolean boolean2 = b.reader().readBoolean();
                    try {
                        for (int n51 = 0; n51 < 6; ++n51) {
                            GameScr.vParty.addElement(new Party(b.reader().readInt(), b.reader().readByte(), b.reader().readUTF(), boolean2));
                        }
                    }
                    catch (final Exception ex31) {}
                    GameScr.gI().refreshTeam();
                    final String d = ((Party)GameScr.vParty.firstElement()).d;
                    Code.daVaoNhom();
                    if (Code.followOn && Code.followLeader != null && !Code.followLeader.equals((Object)d)) {
                        Code.releaseFollowAtCurrentLocation();
                    }
                    if (Code.ig_lead == null) {
                        Code.ig_lead = d;
                    }
                    else if (!d.equals((Object)Code.ig_lead)) {
                        Service.gI().outParty();
                        return;
                    }
                    Code.onRosterChanged();
                    return;
                }
                case 83: {
                    GameScr.vParty.removeAllElements();
                    GameScr.gI().refreshTeam();
                    Code.releaseFollowAtCurrentLocation();
                    Code.onRosterChanged();
                    return;
                }
                case 84: {
                    final Friend friend2 = new Friend(b.reader().readUTF(), b.reader().readByte());
                    GameScr.gI();
                    GameScr.actRemoveWaitAcceptFriend(friend2.a);
                    if (friend2.b == 0) {
                        InfoMe.addInfo(TextGame.ik + " " + friend2.a + " " + TextGame.il);
                        GameScr.vFriend.addElement(friend2);
                    }
                    else if (friend2.b == 1) {
                        for (int n52 = 0; n52 < GameScr.vFriend.size(); ++n52) {
                            if (((Friend)GameScr.vFriend.elementAt(n52)).a.equals((Object)friend2.a)) {
                                GameScr.vFriend.removeElementAt(n52);
                                break;
                            }
                        }
                        InfoMe.addInfo(TextGame.im + " " + friend2.a + " " + TextGame.ec);
                        friend2.b = 3;
                        GameScr.vFriend.insertElementAt(friend2, 0);
                    }
                    if (GameScr.cp) {
                        GameScr.gI();
                        GameScr.sortList(0);
                        GameScr.av = 0;
                        GameScr.ba.clear();
                    }
                    return;
                }
                case 85: {
                    final Mob get_Mob12;
                    if ((get_Mob12 = Mob.get_Mob(b.reader().readUnsignedByte())) != null) {
                        get_Mob12.n = b.reader().readBoolean();
                    }
                    return;
                }
                case 86: {
                    final Mob get_Mob13;
                    if ((get_Mob13 = Mob.get_Mob(b.reader().readUnsignedByte())) != null) {
                        get_Mob13.o = b.reader().readBoolean();
                    }
                    return;
                }
                case 87: {
                    final int int29;
                    Char char10;
                    if ((int29 = b.reader().readInt()) == Char.getMyChar().idChar) {
                        char10 = Char.getMyChar();
                    }
                    else {
                        char10 = GameScr.findCharInMap(int29);
                    }
                    if (char10 == null) {
                        return;
                    }
                    final int unsignedByte = b.reader().readUnsignedByte();
                    final short short21 = b.reader().readShort();
                    final byte byte18 = b.reader().readByte();
                    final short n53 = b.reader().readByte();
                    short n54 = 0;
                    int int30 = -1;
                    try {
                        if ((n54 = b.reader().readByte()) == 1) {
                            int30 = b.reader().readInt();
                        }
                    }
                    catch (final Exception ex32) {
                        ex32.printStackTrace();
                    }
                    if (char10.mobMe != null) {
                        if (n54 == 0) {
                            char10.mobMe.attackOtherMob(Mob.get_Mob(unsignedByte));
                        }
                        else {
                            char10.mobMe.attackOtherChar(GameScr.findCharInMap(int30));
                        }
                    }
                    char10.mobMe.setTypeAtk(short21, byte18, (byte)n53);
                    return;
                }
                case 88: {
                    final int int31;
                    Char char11;
                    if ((int31 = b.reader().readInt()) == Char.getMyChar().idChar) {
                        char11 = Char.getMyChar();
                        try {
                            Auto.xoaStateChoQuat();
                        }
                        catch (final Throwable t) {}
                    }
                    else if ((char11 = GameScr.findCharInMap(int31)) == null) {
                        return;
                    }
                    char11.cHP = char11.cMaxHP;
                    char11.cMP = char11.cMaxMP;
                    char11.cx1 = b.reader().readShort();
                    char11.cy1 = b.reader().readShort();
                    char11.liveFromDead();
                    return;
                }
                case 89: {
                    final Mob get_Mob14;
                    if ((get_Mob14 = Mob.get_Mob(b.reader().readUnsignedByte())) != null) {
                        get_Mob14.p = b.reader().readBoolean();
                    }
                    return;
                }
                case 90: {
                    final Mob get_Mob15;
                    if ((get_Mob15 = Mob.get_Mob(b.reader().readUnsignedByte())) != null && !(get_Mob15.q = b.reader().readBoolean())) {
                        ServerEffect.addServerEffect(77, get_Mob15.x1, get_Mob15.y1 - 9, 1);
                    }
                    return;
                }
                case 91: {
                    final Mob get_Mob16;
                    if ((get_Mob16 = Mob.get_Mob(b.reader().readUnsignedByte())) != null) {
                        get_Mob16.r = b.reader().readBoolean();
                    }
                    return;
                }
                case 92: {
                    GameCanvas.al.show(b.reader().readUTF(), new Command1(TextGame.dc, GameCanvas.instance, 88818, new Short(b.reader().readShort())), 0);
                    return;
                }
                case 93: {
                    final int int32 = b.reader().readInt();
                    GameScr.currentCharViewInfo = new Char();
                    if (Char.getMyChar().idChar == int32) {
                        GameScr.currentCharViewInfo = Char.getMyChar();
                    }
                    else {
                        final Char charInMap17;
                        if ((charInMap17 = GameScr.findCharInMap(int32)) == null) {
                            GameScr.currentCharViewInfo = new Char();
                        }
                        else {
                            GameScr.currentCharViewInfo = charInMap17;
                        }
                        GameScr.currentCharViewInfo.idChar = int32;
                        GameScr.currentCharViewInfo.statusMe = 1;
                        GameScr.gI().showViewInfo();
                    }
                    GameScr.currentCharViewInfo.cName = fix_vip(b.reader().readUTF());
                    GameScr.currentCharViewInfo.head = b.reader().readShort();
                    GameScr.currentCharViewInfo.cgender = b.reader().readByte();
                    GameScr.currentCharViewInfo.nClass = GameScr.nClasss[b.reader().readByte()];
                    GameScr.currentCharViewInfo.cPk = b.reader().readByte();
                    GameScr.currentCharViewInfo.cHP = b.reader().readInt();
                    GameScr.currentCharViewInfo.cMaxHP = b.reader().readInt();
                    GameScr.currentCharViewInfo.cMP = b.reader().readInt();
                    GameScr.currentCharViewInfo.cMaxMP = b.reader().readInt();
                    GameScr.currentCharViewInfo.cspeed = b.reader().readByte();
                    GameScr.currentCharViewInfo.cResFire = b.reader().readShort();
                    GameScr.currentCharViewInfo.cResIce = b.reader().readShort();
                    GameScr.currentCharViewInfo.cResWind = b.reader().readShort();
                    GameScr.currentCharViewInfo.cdame = b.reader().readInt();
                    GameScr.currentCharViewInfo.cdameDown = b.reader().readInt();
                    GameScr.currentCharViewInfo.cExactly = b.reader().readShort();
                    GameScr.currentCharViewInfo.cMiss = b.reader().readShort();
                    GameScr.currentCharViewInfo.cFatal = b.reader().readShort();
                    GameScr.currentCharViewInfo.cReactDame = b.reader().readShort();
                    GameScr.currentCharViewInfo.sysUp = b.reader().readShort();
                    GameScr.currentCharViewInfo.sysDown = b.reader().readShort();
                    GameScr.currentCharViewInfo.cLevel = b.reader().readUnsignedByte();
                    GameScr.currentCharViewInfo.pointUydanh = b.reader().readShort();
                    GameScr.currentCharViewInfo.cClanName = b.reader().readUTF();
                    if (!GameScr.currentCharViewInfo.cClanName.equals((Object)"")) {
                        GameScr.currentCharViewInfo.ctypeClan = b.reader().readByte();
                    }
                    GameScr.currentCharViewInfo.pointUydanh = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointNon = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointAo = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointGangtay = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointQuan = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointGiay = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointVukhi = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointLien = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointNhan = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointNgocboi = b.reader().readShort();
                    GameScr.currentCharViewInfo.pointPhu = b.reader().readShort();
                    GameScr.currentCharViewInfo.countFinishDay = b.reader().readByte();
                    GameScr.currentCharViewInfo.countLoopBoos = b.reader().readByte();
                    GameScr.currentCharViewInfo.countPB = b.reader().readByte();
                    GameScr.currentCharViewInfo.limitTiemnangso = b.reader().readByte();
                    GameScr.currentCharViewInfo.limitKynangso = b.reader().readByte();
                    GameScr.currentCharViewInfo.arrItemBody = new Item[32];
                    try {
                        GameScr.currentCharViewInfo.setDefaultPart();
                        for (int n55 = 0; n55 < 16; ++n55) {
                            final short short22;
                            if ((short22 = b.reader().readShort()) > -1) {
                                final ItemTemplate part;
                                final short indexUI3 = (part = ItemTemplates.getPart(short22)).type;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI3] = new Item();
                                GameScr.currentCharViewInfo.arrItemBody[indexUI3].indexUI = indexUI3;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI3].typeUI = 5;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI3].template = part;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI3].isLock = true;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI3].upgrade = b.reader().readByte();
                                GameScr.currentCharViewInfo.arrItemBody[indexUI3].sys = b.reader().readByte();
                                if (indexUI3 == 1) {
                                    GameScr.currentCharViewInfo.weapon = GameScr.currentCharViewInfo.arrItemBody[indexUI3].template.part;
                                }
                                else if (indexUI3 == 2) {
                                    GameScr.currentCharViewInfo.body = GameScr.currentCharViewInfo.arrItemBody[indexUI3].template.part;
                                }
                                else if (indexUI3 == 6) {
                                    GameScr.currentCharViewInfo.leg = GameScr.currentCharViewInfo.arrItemBody[indexUI3].template.part;
                                }
                            }
                        }
                    }
                    catch (final Exception ex33) {}
                    try {
                        for (int n56 = 0; n56 < 16; ++n56) {
                            final short short23;
                            if ((short23 = b.reader().readShort()) > -1) {
                                final ItemTemplate part2;
                                final int indexUI4 = (part2 = ItemTemplates.getPart(short23)).type + 16;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI4] = new Item();
                                GameScr.currentCharViewInfo.arrItemBody[indexUI4].indexUI = indexUI4;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI4].typeUI = 5;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI4].template = part2;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI4].isLock = true;
                                GameScr.currentCharViewInfo.arrItemBody[indexUI4].upgrade = b.reader().readByte();
                                GameScr.currentCharViewInfo.arrItemBody[indexUI4].sys = b.reader().readByte();
                                if (indexUI4 == 1) {
                                    GameScr.currentCharViewInfo.weapon = GameScr.currentCharViewInfo.arrItemBody[indexUI4].template.part;
                                }
                                else if (indexUI4 == 2) {
                                    GameScr.currentCharViewInfo.body = GameScr.currentCharViewInfo.arrItemBody[indexUI4].template.part;
                                }
                                else if (indexUI4 == 6) {
                                    GameScr.currentCharViewInfo.leg = GameScr.currentCharViewInfo.arrItemBody[indexUI4].template.part;
                                }
                            }
                        }
                    }
                    catch (final Exception ex34) {}
                    return;
                }
                case 94: {
                    requestItemPlayer(b);
                    return;
                }
                case 95: {
                    final int int33 = b.reader().readInt();
                    final Char myChar11 = Char.getMyChar();
                    myChar11.xu += int33;
                    GameScr.startFlyText((int33 > 0) ? ("+" + int33) : ("" + int33), Char.getMyChar().cx1, Char.getMyChar().cy1 - Char.getMyChar().bg - 10, 0, -2, 1);
                    return;
                }
                case 96: {
                    Char.getMyChar().dw.addElement(new TaskOrder(b.reader().readByte(), b.reader().readInt(), b.reader().readInt(), b.reader().readUTF(), b.reader().readUTF(), b.reader().readUnsignedByte(), b.reader().readUnsignedByte()));
                    Char.getMyChar().callEffTask(21);
                    return;
                }
                case 97: {
                    final byte byte19 = b.reader().readByte();
                    for (int n57 = 0; n57 < Char.getMyChar().dw.size(); ++n57) {
                        final TaskOrder taskOrder;
                        if ((taskOrder = (TaskOrder)Char.getMyChar().dw.elementAt(n57)).a == byte19) {
                            taskOrder.b = b.reader().readInt();
                            if (taskOrder.b == taskOrder.c) {
                                Char.getMyChar().callEffTask(61);
                            }
                            if (taskOrder.a == 0) {
                                AutoNVHN.a = false;
                            }
                            return;
                        }
                    }
                    return;
                }
                case 98: {
                    final byte byte20 = b.reader().readByte();
                    for (int n58 = 0; n58 < Char.getMyChar().dw.size(); ++n58) {
                        if (((TaskOrder)Char.getMyChar().dw.elementAt(n58)).a == byte20) {
                            Char.getMyChar().dw.removeElementAt(n58);
                            break;
                        }
                    }
                    Char.getMyChar().callEffTask(21);
                    return;
                }
                case 99: {
                    final Char charInMap18;
                    if ((charInMap18 = GameScr.findCharInMap(b.reader().readInt())) == null) {
                        return;
                    }
                    if (Code.loc_nhom) {
                        if (!ListGroup.contains(charInMap18.cName)) {
                            GameCanvas.aj = null;
                        }
                        else {
                            GameCanvas.startYesNoDlg(charInMap18.cName + " " + TextGame.lx, 88840, charInMap18, 8882, null);
                        }
                        return;
                    }
                    if (ListBlock.contains(charInMap18.cName)) {
                        GameCanvas.aj = null;
                    }
                    else {
                        GameCanvas.startYesNoDlg(charInMap18.cName + " " + TextGame.lx, 88840, charInMap18, 8882, null);
                    }
                    return;
                }
                case 100: {
                    GameScr.vList.removeAllElements();
                    for (short n59 = b.reader().readByte(), n60 = 0; n60 < n59; ++n60) {
                        try {
                            final DunItem dunItem;
                            (dunItem = new DunItem()).a = b.reader().readByte();
                            dunItem.b = b.reader().readUTF();
                            dunItem.c = b.reader().readUTF();
                            GameScr.vList.addElement(dunItem);
                        }
                        catch (final Exception ex35) {}
                    }
                    GameScr.gI().doShowListUI();
                    return;
                }
                case 101: {
                    try {
                        GameScr.currentCharViewInfo.as = b.reader().readInt();
                        GameScr.currentCharViewInfo.ax = b.reader().readByte();
                        GameScr.currentCharViewInfo.ay = b.reader().readByte();
                    }
                    catch (final Exception ex36) {
                        ex36.printStackTrace();
                    }
                    return;
                }
                case 102: {
                    final Item ck;
                    if ((ck = Char.getMyChar().arrItemBag[b.reader().readByte()]) != null) {
                        GameScr.ck = ck;
                    }
                    Char.getMyChar().xu = b.reader().readInt();
                    if (GameScr.ck != null) {
                        if (GameScr.ck.template.type == 16) {
                            GameScr.mpPotion -= GameScr.ck.quantity;
                        }
                        if (GameScr.ck.template.type == 17) {
                            GameScr.hpPotion -= GameScr.ck.quantity;
                        }
                        Char.getMyChar().arrItemBag[GameScr.ck.indexUI] = null;
                        GameScr.ck = null;
                        GameScr.gI().resetButton();
                        InfoMe.addInfo(TextGame.qe);
                    }
                    GameCanvas.readPart();
                    return;
                }
                case 103: {
                    GameScr.aw = b.reader().readByte();
                    GameScr.cf = new ItemStands[b.reader().readInt()];
                    for (int n61 = 0; n61 < GameScr.cf.length; ++n61) {
                        GameScr.cf[n61] = new ItemStands();
                        GameScr.cf[n61].a = new Item();
                        GameScr.cf[n61].a.itemId = b.reader().readInt();
                        GameScr.cf[n61].d = (int)(System.currentTimeMillis() / 1000L);
                        GameScr.cf[n61].c = b.reader().readInt();
                        GameScr.cf[n61].a.quantity = b.reader().readUnsignedShort();
                        GameScr.cf[n61].e = b.reader().readUTF();
                        GameScr.cf[n61].b = b.reader().readInt();
                        GameScr.cf[n61].a.template = ItemTemplates.getPart(b.reader().readShort());
                    }
                    GameScr.gI().doOpenUI(37);
                    return;
                }
                case 104: {
                    viewItemAuction(b);
                    return;
                }
                case 106: {
                    final Char charInMap19;
                    if ((charInMap19 = GameScr.findCharInMap(b.reader().readInt())) != null) {
                        GameCanvas.startYesNoDlg(charInMap19.cName + " " + TextGame.qs, 88841, charInMap19, 8882, null);
                    }
                    return;
                }
                case 107: {
                    GameCanvas.startYesNoDlg(b.reader().readUTF(), 8890, new Integer((int)b.reader().readByte()), 8891, null);
                    return;
                }
                case 108: {
                    Char.getMyChar().itemMonToBag(b);
                    return;
                }
                case 109: {
                    InfoDlg.hide();
                    GameCanvas.clearKeyHold();
                    GameCanvas.clearKeyPressed();
                    final MyVector myVector4 = new MyVector();
                    try {
                        for (byte byte21 = b.reader().readByte(), b6 = 0; b6 < byte21; ++b6) {
                            final String[] array8 = new String[b.reader().readByte()];
                            for (int n62 = 0; n62 < array8.length; ++n62) {
                                array8[n62] = b.reader().readUTF();
                            }
                            myVector4.addElement(new Command1(array8[0], GameCanvas.instance, 88820, array8));
                        }
                    }
                    catch (final Exception ex37) {}
                    if (Char.getMyChar().npcFocus == null) {
                        return;
                    }
                    GameCanvas.af.startAt(myVector4);
                    return;
                }
                case 112: {
                    final Item item8;
                    (item8 = Char.getMyChar().arrItemBag[b.reader().readByte()]).upgrade = b.reader().readByte();
                    item8.expires = 0L;
                    return;
                }
                case 114: {
                    GameScr.gI().em = b.reader().readByte();
                    return;
                }
                case 116: {
                    final Char charInMap20;
                    if ((charInMap20 = GameScr.findCharInMap(b.reader().readInt())) != null) {
                        readCharInfo(charInMap20, b);
                    }
                    return;
                }
                case 117: {
                    final short n63;
                    if ((n63 = b.reader().readByte()) == -1) {
                        GameCanvas.l.onVithuInfo(b);
                    }
                    else if (!GameCanvas.a) {
                        try {
                            Mob.vEggMonter.removeAllElements();
                            TileMap.w.clear();
                            GameScr.ep.removeAllElements();
                            GameScr.eq.removeAllElements();
                            GameScr.eo.removeAllElements();
                            for (short n64 = 0; n64 < n63; ++n64) {
                                final String value = String.valueOf((int)b.reader().readShort());
                                final byte[] array9 = new byte[b.reader().readInt()];
                                b.reader().read(array9);
                                TileMap.w.putValue(value, createImage(array9));
                            }
                            for (int unsignedByte2 = b.reader().readUnsignedByte(), n65 = 0; n65 < unsignedByte2; ++n65) {
                                final ItemTree itemTree;
                                (itemTree = new ItemTree(b.reader().readUnsignedByte(), b.reader().readUnsignedByte())).a = b.reader().readUnsignedByte();
                                GameScr.ep.addElement(itemTree);
                            }
                            for (int unsignedByte3 = b.reader().readUnsignedByte(), n66 = 0; n66 < unsignedByte3; ++n66) {
                                final ItemTree itemTree2;
                                (itemTree2 = new ItemTree(b.reader().readUnsignedByte(), b.reader().readUnsignedByte())).a = b.reader().readUnsignedByte();
                                GameScr.eq.addElement(itemTree2);
                            }
                            for (int unsignedByte4 = b.reader().readUnsignedByte(), n67 = 0; n67 < unsignedByte4; ++n67) {
                                final ItemTree itemTree3;
                                (itemTree3 = new ItemTree(b.reader().readUnsignedByte(), b.reader().readUnsignedByte())).a = b.reader().readUnsignedByte();
                                GameScr.eo.addElement(itemTree3);
                            }
                        }
                        catch (final Exception ex38) {
                            ex38.printStackTrace();
                        }
                    }
                    return;
                }
                case 118: {
                    final String utf21 = b.reader().readUTF();
                    RMS.saveRMSString("acc", utf21);
                    final String utf22 = b.reader().readUTF();
                    RMS.saveRMSString("pass", utf22);
                    SelectServerScr.h = utf21;
                    SelectServerScr.i = utf22;
                    SelectServerScr.j = "";
                    SelectServerScr.k = "";
                    if (!utf21.startsWith("tmpusr")) {
                        GameScr.gI().update();
                    }
                    return;
                }
                case 119: {
                    final short n68;
                    if ((n68 = b.reader().readByte()) == -1) {
                        GameScr.loadCamera(GameScr.ex = true);
                        if ((GameScr.fo = b.reader().readInt()) > 360) {
                            GameScr.ey = true;
                        }
                        else {
                            GameScr.ey = false;
                            GameScr.fm = Char.getMyChar().cx1;
                            GameScr.fn = Char.getMyChar().cy1;
                        }
                        return;
                    }
                    if (n68 == 0) {
                        final Char charInMap21;
                        if ((charInMap21 = GameScr.findCharInMap(b.reader().readInt())) != null) {
                            ServerEffect.addServerEffect(141, charInMap21.cx1, charInMap21.cy1, 2);
                            charInMap21.ed = b.reader().readShort();
                            charInMap21.ee = b.reader().readShort();
                            ServerEffect.addServerEffect(141, charInMap21.cx1, charInMap21.cy1, 2);
                        }
                    }
                    else {
                        GameScr.ex = false;
                        GameScr.fb = 0;
                    }
                    return;
                }
                case 121: {
                    GameScr.vList.removeAllElements();
                    for (int unsignedByte5 = b.reader().readUnsignedByte(), n69 = 0; n69 < unsignedByte5; ++n69) {
                        try {
                            final Ranked ranked;
                            (ranked = new Ranked()).b = b.reader().readUTF();
                            ranked.a = b.reader().readInt();
                            ranked.c = b.reader().readUTF();
                            GameScr.vList.addElement(ranked);
                        }
                        catch (final Exception ex39) {}
                    }
                    GameScr.gI().doShowRankedListUI();
                    return;
                }
                case 122: {
                    final byte byte22;
                    if ((byte22 = b.reader().readByte()) == 0) {
                        addMob(b);
                        return;
                    }
                    if (byte22 == 1) {
                        addEffAuto(b);
                        return;
                    }
                    if (byte22 == 2) {
                        getImgEffAuto(b);
                        return;
                    }
                    if (byte22 != 3) {
                        return;
                    }
                    getDataEffAuto(b);
                    return;
                }
                case 123: {
                    final byte byte23;
                    if ((byte23 = b.reader().readByte()) == 0) {
                        GameCanvas.isKiemduyet_info = true;
                    }
                    else if (byte23 == 1) {
                        GameCanvas.isKiemduyet_info = false;
                    }
                    else if (byte23 == 2) {
                        GameCanvas.av = true;
                        RMS.saveRMSInt("isKiemduyet", 0);
                    }
                    else {
                        GameCanvas.av = false;
                        RMS.saveRMSInt("isKiemduyet", 1);
                    }
                    return;
                }
                case 124: {
                    khamngoc(b);
                    return;
                }
                case 125: {
                    final byte byte24;
                    if ((byte24 = b.reader().readByte()) == 0) {
                        addEffect(b);
                        return;
                    }
                    if (byte24 == 1) {
                        getImgEffect(b);
                        return;
                    }
                    if (byte24 != 2) {
                        return;
                    }
                    getDataEffect(b);
                    return;
                }
                case 126: {
                    final byte byte25 = b.reader().readByte();
                    GameCanvas.readPart();
                    if (byte25 != 0) {
                        return;
                    }
                    GameScr.instance.resetButton();
                }
            }
        }
        catch (final Exception ex40) {
            System.out.println("ERROR COMAND: " + (int)b.command);
            ex40.printStackTrace();
        }
        finally {
            if (b != null) {
                b.cleanup();
            }
        }
    }

   private static void createItem(DataInputStream var0) {
      try {
         GameScr.dt = var0.readByte();
         GameScr.ay = new ItemOptionTemplate[var0.readUnsignedByte()];

         for (int var1 = 0; var1 < GameScr.ay.length; var1++) {
            GameScr.ay[var1] = new ItemOptionTemplate();
            GameScr.ay[var1].a = var1;
            GameScr.ay[var1].b = var0.readUTF();
            GameScr.ay[var1].c = var0.readByte();
         }

         short var4 = var0.readShort();

         for (int var2 = 0; var2 < var4; var2++) {
            ItemTemplates.add(
               new ItemTemplate(
                  (short)var2,
                  var0.readByte(),
                  var0.readByte(),
                  var0.readUTF(),
                  var0.readUTF(),
                  var0.readByte(),
                  var0.readShort(),
                  var0.readShort(),
                  var0.readBoolean()
               )
            );
         }
      } catch (IOException var3) {
         var3.printStackTrace();
      }
   }

   private static void createSkill(DataInputStream var0) {
      try {
         GameScr.ds = var0.readByte();
         GameScr.az = new SkillOptionTemplate[var0.readByte()];

         for (int var1 = 0; var1 < GameScr.az.length; var1++) {
            GameScr.az[var1] = new SkillOptionTemplate();
            GameScr.az[var1].a = var1;
            GameScr.az[var1].b = var0.readUTF();
         }

         GameScr.nClasss = new NClass[var0.readUnsignedByte()];

         for (int var6 = 0; var6 < GameScr.nClasss.length; var6++) {
            GameScr.nClasss[var6] = new NClass();
            GameScr.nClasss[var6].a = var6;
            GameScr.nClasss[var6].b = var0.readUTF();
            GameScr.nClasss[var6].c = new SkillTemplate[var0.readByte()];

            for (int var2 = 0; var2 < GameScr.nClasss[var6].c.length; var2++) {
               GameScr.nClasss[var6].c[var2] = new SkillTemplate();
               GameScr.nClasss[var6].c[var2].id = var0.readByte();
               GameScr.nClasss[var6].c[var2].b = var0.readUTF();
               GameScr.nClasss[var6].c[var2].maxPoint = var0.readByte();
               GameScr.nClasss[var6].c[var2].type = var0.readByte();
               GameScr.nClasss[var6].c[var2].e = var0.readShort();
               short var3 = 150;
               if (GameCanvas.aa == 128 || GameCanvas.ab <= 208) {
                  var3 = 100;
               }

               GameScr.nClasss[var6].c[var2].f = mFont.i.splitStrInLine(var0.readUTF(), var3);
               GameScr.nClasss[var6].c[var2].g = new Skill[var0.readByte()];

               for (int var7 = 0; var7 < GameScr.nClasss[var6].c[var2].g.length; var7++) {
                  GameScr.nClasss[var6].c[var2].g[var7] = new Skill();
                  GameScr.nClasss[var6].c[var2].g[var7].skillId = var0.readShort();
                  GameScr.nClasss[var6].c[var2].g[var7].template = GameScr.nClasss[var6].c[var2];
                  GameScr.nClasss[var6].c[var2].g[var7].point = var0.readByte();
                  GameScr.nClasss[var6].c[var2].g[var7].level = var0.readByte();
                  GameScr.nClasss[var6].c[var2].g[var7].manaUse = var0.readShort();
                  GameScr.nClasss[var6].c[var2].g[var7].coolDown = var0.readInt();
                  GameScr.nClasss[var6].c[var2].g[var7].dx = var0.readShort();
                  GameScr.nClasss[var6].c[var2].g[var7].dy = var0.readShort();
                  GameScr.nClasss[var6].c[var2].g[var7].maxFight = var0.readByte();
                  GameScr.nClasss[var6].c[var2].g[var7].k = new SkillOption[var0.readByte()];

                  for (int var4 = 0; var4 < GameScr.nClasss[var6].c[var2].g[var7].k.length; var4++) {
                     GameScr.nClasss[var6].c[var2].g[var7].k[var4] = new SkillOption();
                     GameScr.nClasss[var6].c[var2].g[var7].k[var4].a = var0.readShort();
                     GameScr.nClasss[var6].c[var2].g[var7].k[var4].b = GameScr.az[var0.readByte()];
                  }

                  Skills.add(GameScr.nClasss[var6].c[var2].g[var7]);
               }
            }
         }
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   private static void createMap(DataInputStream var0) {
      try {
         GameScr.dr = var0.readByte();
         TileMap.u = new String[var0.readUnsignedByte()];

         for (int var1 = 0; var1 < TileMap.u.length; var1++) {
            TileMap.u[var1] = var0.readUTF();
         }

         Npc.arrNpcTemplate = new NpcTemplate[var0.readByte()];

         for (short var2 = 0; var2 < Npc.arrNpcTemplate.length; var2 = (byte)(var2 + 1)) {
            Npc.arrNpcTemplate[var2] = new NpcTemplate();
            Npc.arrNpcTemplate[var2].npcTemplateId = var2;
            Npc.arrNpcTemplate[var2].name = var0.readUTF() + "(" + Npc.arrNpcTemplate[var2].npcTemplateId + ")";
            Npc.arrNpcTemplate[var2].headId = var0.readShort();
            Npc.arrNpcTemplate[var2].bodyId = var0.readShort();
            Npc.arrNpcTemplate[var2].legId = var0.readShort();
            Npc.arrNpcTemplate[var2].menu = new String[var0.readByte()][];

            for (int var5 = 0; var5 < Npc.arrNpcTemplate[var2].menu.length; var5++) {
               Npc.arrNpcTemplate[var2].menu[var5] = new String[var0.readByte()];

               for (int var3 = 0; var3 < Npc.arrNpcTemplate[var2].menu[var5].length; var3++) {
                  Npc.arrNpcTemplate[var2].menu[var5][var3] = var0.readUTF();
               }
            }
         }

         short var7;
         Mob.b = new MobTemplate[var7 = var0.readShort()];

         for (int var6 = 0; var6 < var7; var6++) {
            Mob.b[var6] = new MobTemplate();
            Mob.b[var6].e = (short)var6;
            Mob.b[var6].c = var0.readByte();
            Mob.b[var6].g = var0.readUTF();
            Mob.b[var6].f = var0.readInt();
            Mob.b[var6].a = var0.readByte();
            Mob.b[var6].b = var0.readByte();
         }
      } catch (IOException var4) {
         var4.printStackTrace();
      }
   }

   private static void createData(DataInputStream var0) {
      try {
         GameScr.dq = var0.readByte();
         RMS.saveRMS("nj_arrow", NinjaUtil.readByteArrayFromStream(var0));
         RMS.saveRMS("nj_effect", NinjaUtil.readByteArrayFromStream(var0));
         RMS.saveRMS("nj_image", NinjaUtil.readByteArrayFromStream(var0));
         RMS.saveRMS("nj_part", NinjaUtil.readByteArrayFromStream(var0));
         RMS.saveRMS("nj_skill", NinjaUtil.readByteArrayFromStream(var0));
         GameScr.dp = new byte[(GameScr.doa = new byte[var0.readByte()][]).length][];

         for (int var1 = 0; var1 < GameScr.doa.length; var1++) {
            GameScr.doa[var1] = new byte[var0.readByte()];
            GameScr.dp[var1] = new byte[GameScr.doa[var1].length];

            for (int var2 = 0; var2 < GameScr.doa[var1].length; var2++) {
               GameScr.doa[var1][var2] = var0.readByte();
               GameScr.dp[var1][var2] = var0.readByte();
            }
         }

         GameScr.exps = new long[var0.readUnsignedByte()];

         for (int var4 = 0; var4 < GameScr.exps.length; var4++) {
            GameScr.exps[var4] = var0.readLong();
         }

         GameScr.cx = new int[var0.readByte()];

         for (int var5 = 0; var5 < GameScr.cx.length; var5++) {
            GameScr.cx[var5] = var0.readInt();
         }

         GameScr.cy = new int[var0.readByte()];

         for (int var6 = 0; var6 < GameScr.cy.length; var6++) {
            GameScr.cy[var6] = var0.readInt();
         }

         GameScr.cz = new int[var0.readByte()];

         for (int var7 = 0; var7 < GameScr.cz.length; var7++) {
            GameScr.cz[var7] = var0.readInt();
         }

         GameScr.da = new int[var0.readByte()];

         for (int var8 = 0; var8 < GameScr.da.length; var8++) {
            GameScr.da[var8] = var0.readInt();
         }

         GameScr.db = new int[var0.readByte()];

         for (int var9 = 0; var9 < GameScr.db.length; var9++) {
            GameScr.db[var9] = var0.readInt();
         }

         GameScr.dc = new int[var0.readByte()];

         for (int var10 = 0; var10 < GameScr.dc.length; var10++) {
            GameScr.dc[var10] = var0.readInt();
         }

         GameScr.dd = new int[var0.readByte()];

         for (int var11 = 0; var11 < GameScr.dd.length; var11++) {
            GameScr.dd[var11] = var0.readInt();
         }

         GameScr.de = new int[var0.readByte()];

         for (int var12 = 0; var12 < GameScr.de.length; var12++) {
            GameScr.de[var12] = var0.readInt();
         }

         GameScr.dg = new int[var0.readByte()];

         for (int var13 = 0; var13 < GameScr.dg.length; var13++) {
            GameScr.dg[var13] = var0.readInt();
         }

         GameScr.df = new int[var0.readByte()];

         for (int var14 = 0; var14 < GameScr.df.length; var14++) {
            GameScr.df[var14] = var0.readInt();
         }

         Effect.a = new EffectTemplate[var0.readByte()];

         for (int var15 = 0; var15 < Effect.a.length; var15++) {
            Effect.a[var15] = new EffectTemplate();
            Effect.a[var15].a = var0.readByte();
            Effect.a[var15].b = var0.readByte();
            var0.readUTF();
            Effect.a[var15].c = var0.readShort();
         }
      } catch (IOException var3) {
         var3.printStackTrace();
      }
   }

   public static Image createImage(byte[] var0) {
      try {
         return Image.createImage(var0, 0, var0.length);
      } catch (Exception var2) {
         return null;
      }
   }

   private void loadInfoMap(Message var1) {
      try {
         MpCastLedger.reset();
         BinhHelper.reset();
         Auto.xoaThieuMp();
         Auto.removeall_Mob();
         Auto.removeall_Pk();
         Char var2 = Char.getMyChar();
         var2.cx1 = var2.eb = var1.reader().readShort();
         var2.cy1 = var2.ec = var1.reader().readShort();
         byte var3 = var1.reader().readByte();

         for (int var4 = 0; var4 < var3; var4++) {
            TileMap.t.addElement(new Waypoint(var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort()));
         }

         Auto.removeall_Mob();
         var3 = var1.reader().readByte();

         for (byte var5 = 0; var5 < var3; var5++) {
            Mob var6 = new Mob(
               var5,
               var1.reader().readBoolean(),
               var1.reader().readBoolean(),
               var1.reader().readBoolean(),
               var1.reader().readBoolean(),
               var1.reader().readBoolean(),
               var1.reader().readShort(),
               var1.reader().readByte(),
               var1.reader().readInt(),
               var1.reader().readUnsignedByte(),
               var1.reader().readInt(),
               var1.reader().readShort(),
               var1.reader().readShort(),
               var1.reader().readByte(),
               var1.reader().readByte(),
               var1.reader().readBoolean(),
               false
            );
            if (Mob.b[var6.s].c != 0) {
               if (var5 % 3 == 0) {
                  var6.dir = -1;
               } else {
                  var6.dir = 1;
               }

               var6.x1 += 10 - var5 % 20;
            }

            Auto.add_Mob(var6);
            MobTemplate var7 = Mob.b[var6.s];
            if (!AutoMenu.listquai.contains(var7) && !var6.isBoss && (var6.s != 179 && var6.s != 175 && var6.s != 202 || var6.status != 8)) {
               AutoMenu.listquai.addElement(var7);
            }

            GameScr.vMob.addElement(var6);
         }

         var3 = var1.reader().readByte();

         for (byte var20 = 0; var20 < var3; var20++) {
            GameScr.vBuNhin.addElement(new BuNhin(var1.reader().readUTF(), var1.reader().readShort(), var1.reader().readShort()));
         }

         var3 = var1.reader().readByte();

         for (int var17 = 0; var17 < var3; var17++) {
            GameScr.vNpc.addElement(new Npc(var17, var1.reader().readByte(), var1.reader().readShort(), var1.reader().readShort(), var1.reader().readByte()));
         }

         var3 = var1.reader().readByte();

         for (int var18 = 0; var18 < var3; var18++) {
            ItemMap var23 = new ItemMap(var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort());
            boolean var8 = false;

            for (int var21 = 0; var21 < GameScr.vItemMap.size(); var21++) {
               if (((ItemMap)GameScr.vItemMap.elementAt(var21)).itemMapID == var23.itemMapID) {
                  var8 = true;
                  break;
               }
            }

            if (!var8) {
               GameScr.vItemMap.addElement(var23);
            }
         }

         GameScr.loadCamera(false);

         try {
            TileMap.mapName1 = null;
            TileMap.mapName = TileMap.mapName1 = var1.reader().readUTF();
         } catch (Exception var10) {
         }

         try {
            TileMap.v.clear();
            int var19 = var1.reader().readUnsignedByte();

            for (int var24 = 0; var24 < var19; var24++) {
               int var25 = var1.reader().readUnsignedByte();
               int var22 = var1.reader().readUnsignedByte();
               String var9 = String.valueOf((short)(var22 * TileMap.tmw + var25));
               TileMap.v.putValue(var9, "location");
            }
         } catch (Exception var11) {
            var11.printStackTrace();
         }

         TileMap.loadMap(TileMap.tileID);
         Char.getMyChar().k = 0;
         Char.getMyChar().statusMe = 4;
         GameScr.gI().loadLevelImage();
         GameCanvas.loadBG(TileMap.versionMap);
         Char.eh = false;
         Char.eg = false;
         GameCanvas.clearKeyHold();
         GameCanvas.clearKeyPressed();
         if (!TileMap.phong_ae || TileMap.phong_ad == TileMap.mapID || Relogin.isDisconnect) {
            GameScr.gI().update();
            InfoDlg.hide();
            InfoDlg.show(TileMap.mapName, TextGame.mc + " " + TileMap.zoneID, 30);
            Party.refreshAll();
            GameCanvas.readPart();
            ReloginSync.markInGame();
         }

         Log.login("[CTRL] map-data loaded mapID=" + TileMap.mapID + " → signalLoginProgress");
         AutoSignal.signalLoginProgress();
         GameCanvas.f = false;
      } catch (Exception var12) {
      }

      TileMap.wakeMapLoad();
   }

   private void messageNotMap(Message var1) {
      try {
         short var10;
         switch (var1.reader().readByte()) {
            case -127:
            case -125:
            case -124:
            case -118:
            case -110:
            case -107:
            case -105:
            case -104:
            case -103:
            case -102:
            case -101:
            case -100:
            case -94:
            case -92:
            case -91:
            case -89:
            case -87:
            case -85:
            case -82:
            case -79:
            case -78:
            case -76:
            case -75:
            case -74:
            case -73:
            case -71:
            case -69:
            case -68:
            case -65:
            case -64:
            case -63:
            case -61:
            case -60:
            default:
               return;
            case -126:
               byte var76 = var1.reader().readByte();
               SelectCharScr var14;
               (var14 = SelectCharScr.loadIP()).n = new String[3];
               var14.i = new int[3];
               var14.j = new int[3];
               var14.k = new int[3];
               var14.l = new int[3];
               var14.m = new int[3];
               var14.o = new String[3];
               var14.p = new byte[3];
               if (GameCanvas.g) {
                  var14.h = -1;
               } else {
                  var14.h = 0;
               }

               GameScr.gI();
               GameScr.readPart();
               SmallImage.init();

               for (byte var79 = 0; var79 < var76; var79++) {
                  SelectCharScr.loadIP().p[var79] = var1.reader().readByte();
                  SelectCharScr.loadIP().n[var79] = var1.reader().readUTF();
                  SelectCharScr.loadIP().o[var79] = var1.reader().readUTF();
                  SelectCharScr.loadIP().m[var79] = var1.reader().readUnsignedByte();
                  SelectCharScr.loadIP().i[var79] = var1.reader().readShort();
                  SelectCharScr.loadIP().l[var79] = var1.reader().readShort();
                  SelectCharScr.loadIP().k[var79] = var1.reader().readShort();
                  SelectCharScr.loadIP().j[var79] = var1.reader().readShort();
                  if (SelectCharScr.loadIP().l[var79] == -1) {
                     SelectCharScr.loadIP().l[var79] = 15;
                  }

                  if (SelectCharScr.loadIP().k[var79] == -1) {
                     if (SelectCharScr.loadIP().p[var79] == 0) {
                        SelectCharScr.loadIP().k[var79] = 10;
                     } else {
                        SelectCharScr.loadIP().k[var79] = 1;
                     }
                  }

                  if (SelectCharScr.loadIP().j[var79] == -1) {
                     if (SelectCharScr.loadIP().p[var79] == 0) {
                        SelectCharScr.loadIP().j[var79] = 9;
                     } else {
                        SelectCharScr.loadIP().j[var79] = 0;
                     }
                  }
               }

               SelectCharScr.loadIP().update();
               GameCanvas.readPart();
               Log.login("[CTRL] char-list received → signalLoginProgress");
               ReloginSync.markCharList();
               AutoSignal.signalLoginProgress();
               return;
            case -123:
               GameScr.du = var1.reader().readByte();
               GameScr.dv = var1.reader().readByte();
               GameScr.dw = var1.reader().readByte();
               GameScr.dx = var1.reader().readByte();
               System.out.println("****** DATA VERSION: Server " + GameScr.du + " Client " + GameScr.dq);
               System.out.println("****** MAP VERSION: Server " + GameScr.dv + " Client " + GameScr.dr);
               System.out.println("****** SKILL VERSION: Server " + GameScr.dw + " Client " + GameScr.ds);
               System.out.println("****** ITEM VERSION: Server " + GameScr.dx + " Client " + GameScr.dt);
               if (GameScr.du != GameScr.dq) {
                  Service.gI().updateData();
               } else {
                  try {
                     createData(new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("data"))));
                  } catch (Exception var48) {
                     GameScr.dq = -1;
                     Service.gI().updateData();
                  }
               }

               if (GameScr.dv != GameScr.dr) {
                  Service.gI().updateMap();
               } else {
                  try {
                     createMap(new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("map"))));
                  } catch (Exception var47) {
                     GameScr.dr = -1;
                     Service.gI().updateMap();
                  }
               }

               if (GameScr.dw != GameScr.ds) {
                  Service.gI().updateSkill();
               } else {
                  try {
                     createSkill(new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("skill"))));
                  } catch (Exception var46) {
                     GameScr.ds = -1;
                     Service.gI().updateSkill();
                  }
               }

               if (GameScr.dx != GameScr.dt) {
                  Service.gI().updateItem();
               } else {
                  try {
                     createItem(new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("item"))));
                  } catch (Exception var45) {
                     GameScr.dt = -1;
                     Service.gI().updateItem();
                  }
               }

               if (GameScr.du == GameScr.dq && GameScr.dv == GameScr.dr && GameScr.dw == GameScr.ds && GameScr.dx == GameScr.dt) {
                  GameScr.gI();
                  GameScr.readEfect();
                  GameScr.gI();
                  GameScr.readArrow();
                  GameScr.gI();
                  GameScr.readSkill();
                  Service.gI().clientOk();
               }

               CharPartInfo.doSetInfo(var1);
               return;
            case -122:
               System.out.println("GET UPDATE_DATA " + var1.reader().available() + " bytes");
               var1.reader().mark(100000);
               createData(var1.reader());
               var1.reader().reset();
               byte[] var15 = new byte[var1.reader().available()];
               var1.reader().readFully(var15);
               RMS.saveRMS("data", var15);
               byte[] var16 = new byte[]{GameScr.dq};
               RMS.saveRMS("dataVersion", var16);
               if (GameScr.du != GameScr.dq || GameScr.dv != GameScr.dr || GameScr.dw != GameScr.ds || GameScr.dx != GameScr.dt) {
                  return;
               }

               GameScr.gI();
               GameScr.readEfect();
               GameScr.gI();
               GameScr.readArrow();
               GameScr.gI();
               GameScr.readSkill();
               Service.gI().clientOk();
               return;
            case -121:
               System.out.println("GET UPDATE_MAP " + var1.reader().available() + " bytes");
               var1.reader().mark(100000);
               createMap(var1.reader());
               var1.reader().reset();
               byte[] var78 = new byte[var1.reader().available()];
               var1.reader().readFully(var78);
               RMS.saveRMS("map", var78);
               byte[] var17 = new byte[]{GameScr.dr};
               RMS.saveRMS("mapVersion", var17);
               if (GameScr.du != GameScr.dq || GameScr.dv != GameScr.dr || GameScr.dw != GameScr.ds || GameScr.dx != GameScr.dt) {
                  return;
               }

               GameScr.gI();
               GameScr.readEfect();
               GameScr.gI();
               GameScr.readArrow();
               GameScr.gI();
               GameScr.readSkill();
               Service.gI().clientOk();
               return;
            case -120:
               System.out.println("GET UPDATE_SKILL " + var1.reader().available() + " bytes");
               var1.reader().mark(100000);
               createSkill(var1.reader());
               var1.reader().reset();
               byte[] var18 = new byte[var1.reader().available()];
               var1.reader().readFully(var18);
               if (Char.getMyChar().isHumanz()) {
                  RMS.saveRMS("skill", var18);
               } else {
                  RMS.saveRMS("skillnhanban", var18);
               }

               byte[] var19 = new byte[]{GameScr.ds};
               RMS.saveRMS("skillVersion", var19);
               if (GameScr.du != GameScr.dq || GameScr.dv != GameScr.dr || GameScr.dw != GameScr.ds || GameScr.dx != GameScr.dt) {
                  return;
               }

               GameScr.gI();
               GameScr.readEfect();
               GameScr.gI();
               GameScr.readArrow();
               GameScr.gI();
               GameScr.readSkill();
               Service.gI().clientOk();
               return;
            case -119:
               System.out.println("GET UPDATE_ITEM " + var1.reader().available() + " bytes");
               var1.reader().mark(100000);
               createItem(var1.reader());
               var1.reader().reset();
               byte[] var13 = new byte[var1.reader().available()];
               var1.reader().readFully(var13);
               RMS.saveRMS("item", var13);
               byte[] var20 = new byte[]{GameScr.dt};
               RMS.saveRMS("itemVersion", var20);
               if (GameScr.du != GameScr.dq || GameScr.dv != GameScr.dr || GameScr.dw != GameScr.ds || GameScr.dx != GameScr.dt) {
                  return;
               }

               GameScr.gI();
               GameScr.readEfect();
               GameScr.gI();
               GameScr.readArrow();
               GameScr.gI();
               GameScr.readSkill();
               Service.gI().clientOk();
               return;
            case -117:
               Char.getMyChar().cPk = var1.reader().readByte();
               Info.addInfo(TextGame.ifa + " " + Char.getMyChar().cPk, 15, mFont.j);
               Char.getMyChar().callEffTask(21);
               return;
            case -116:
               Char.getMyChar().xu = var1.reader().readInt();
               Char.be.g = var1.reader().readInt();
               return;
            case -115:
               int var66 = var1.reader().readInt();
               byte[] var21 = NinjaUtil.readByteArray(var1);
               SmallImage.reciveImage(var66, var21);
               return;
            case -114:
               if (Char.be == null) {
                  Char.be = new Clan();
               }

               Char.be.writeLog(var1.reader().readUTF());
               return;
            case -113:
               if (Char.be == null) {
                  Char.be = new Clan();
               }

               Char.be.a = var1.reader().readUTF();
               Char.be.j = var1.reader().readUTF();
               var1.reader().readUTF();
               Char.be.n = var1.reader().readShort();
               Char.be.f = var1.reader().readByte();
               Char.be.d = var1.reader().readByte();
               Char.be.b = var1.reader().readInt();
               Char.be.c = var1.reader().readInt();
               Char.be.g = var1.reader().readInt();
               Char.be.h = var1.reader().readInt();
               Char.be.i = var1.reader().readInt();
               Char.be.k = var1.reader().readUTF();
               Char.be.m = var1.reader().readUTF();
               Char.be.o = var1.reader().readInt();
               Char.be.e = var1.reader().readByte();
               return;
            case -112:
               GameScr.vClan.removeAllElements();
               var10 = var1.reader().readShort();

               for (int var71 = 0; var71 < var10; var71++) {
                  GameScr.vClan
                     .addElement(
                        new Member(
                           var1.reader().readByte(),
                           var1.reader().readByte(),
                           var1.reader().readByte(),
                           var1.reader().readUTF(),
                           var1.reader().readInt(),
                           var1.reader().readBoolean()
                        )
                     );
               }

               try {
                  for (int var72 = 0; var72 < var10; var72++) {
                     ((Member)GameScr.vClan.elementAt(var72)).g = var1.reader().readInt();
                  }
               } catch (Exception var49) {
               }

               GameScr.gI();
               GameScr.sortClan();
               return;
            case -111:
               Char.be.p = new Item[30];
               byte var75 = var1.reader().readByte();

               for (int var65 = 0; var65 < var75; var65++) {
                  Char.be.p[var65] = new Item();
                  Char.be.p[var65].typeUI = 39;
                  Char.be.p[var65].indexUI = var65;
                  Char.be.p[var65].quantity = var1.reader().readShort();
                  Char.be.p[var65].template = ItemTemplates.getPart(var1.reader().readShort());
               }

               GameScr.gI().clearVecThanThu();
               byte var22 = var1.reader().readByte();

               for (int var70 = 0; var70 < var22; var70++) {
                  String var82 = var1.reader().readUTF();
                  short var85 = var1.reader().readShort();
                  short var56 = var1.reader().readShort();
                  int var57 = var1.reader().readInt();
                  String var61 = "";
                  MyVector var86 = new MyVector();
                  int var26 = -1;
                  int var27 = -1;
                  byte var28 = var1.reader().readByte();
                  if (var57 >= 0) {
                     var61 = var1.reader().readUTF();
                  } else {
                     for (int var29 = 0; var29 < var28; var29++) {
                        String var30 = var1.reader().readUTF();
                        var86.addElement(var30);
                     }

                     var26 = var1.reader().readInt();
                     var27 = var1.reader().readInt();
                  }

                  byte var87 = var1.reader().readByte();
                  GameScr.gI().addInfo_ThanThu(new Clan_ThanThu(var82, var87, var85, var56, var57, var61, var86, var26, var27));
               }

               return;
            case -109:
               try {
                  boolean var81 = false;
                  GameCanvas.f = true;
                  TileMap.maps = null;
                  TileMap.types = null;
                  System.gc();
                  TileMap.cacheMapData(TileMap.mapID, var1.reader());
                  TileMap.loadMapFromCache();
                  var1 = this.b;
                  this.loadInfoMap(var1);
               } catch (Exception var44) {
                  var44.printStackTrace();
               }

               var1.cleanup();
               this.b.cleanup();
               var1 = this.b = null;
               return;
            case -108:
               var10 = var1.reader().readShort();

               try {
                  byte var9 = var1.reader().readByte();
                  Mob.b[var10].d = (byte)var9;
               } catch (Exception var43) {
               }
               break;
            case -106:
               GameScr.ei = var1.reader().readByte();
               return;
            case -99:
               GameCanvas.am.setTitle(TextGame.ao, TextGame.ap);
               String var67 = var1.reader().readUTF();
               GameCanvas.am
                  .show(var67, new Command1(TextGame.ah, GameCanvas.instance, 8882, null), new Command1(TextGame.at, GameCanvas.instance, 88816, null), 0, 1);
               return;
            case -98:
               Char.getMyChar();
               Char.clearTask();
               return;
            case -97:
               GameCanvas.f = false;
               GameCanvas.readPart();
               Integer var23 = new Integer(var1.reader().readInt());
               GameCanvas.al.show(TextGame.dx, new Command1(TextGame.bx, GameCanvas.instance, 88829, var23), 0);
               return;
            case -96:
               Char.getMyChar().cClanName = var1.reader().readUTF();
               Char.getMyChar().ctypeClan = 4;
               Char.getMyChar().luong = var1.reader().readInt();
               Char.getMyChar().callEffTask(21);
               return;
            case -95:
               if (Char.be != null) {
                  Char.be.m = var1.reader().readUTF();
               }

               return;
            case -93:
               int var64;
               if ((var64 = var1.reader().readInt()) == Char.getMyChar().idChar) {
                  GameScr.vClan.removeAllElements();
                  Char.getMyChar().cClanName = "";
                  Char.getMyChar().ctypeClan = -1;
                  Char.be = null;
               } else {
                  GameScr.vClan.removeAllElements();
                  Char var84;
                  (var84 = GameScr.findCharInMap(var64)).cClanName = "";
                  var84.ctypeClan = -1;
               }

               return;
            case -90:
               Char.getMyChar().xu = var1.reader().readInt();
               GameScr.gI().resetButton();
               return;
            case -88:
               GameScr.gI().resetButton();
               Item var24;
               (var24 = Char.getMyChar().arrItemBag[var1.reader().readByte()]).clearExpire();
               var24.isLock = true;
               var24.upgrade = var1.reader().readByte();
               (var24 = Char.getMyChar().arrItemBag[var1.reader().readByte()]).clearExpire();
               var24.isLock = true;
               var24.upgrade = var1.reader().readByte();
               Info.addInfo(TextGame.ma, 20, mFont.d);
               return;
            case -86:
               GameCanvas.readPart();
               GameScr.gI().resetButton();
               InfoMe.addInfo(var1.reader().readUTF(), 20, mFont.j);
               Code.ig_lead = null;
               Code.releaseFollowAtCurrentLocation();
               Code.onRosterChanged();
               return;
            case -84:
               Char.dx = var1.reader().readShort();
               return;
            case -83:
               short var3 = var1.reader().readShort();
               short var12 = var1.reader().readShort();
               short var4 = var1.reader().readByte();
               short var5 = var1.reader().readShort();
               if (var3 == 0) {
                  GameScr.gI().showAlert(TextGame.dt, "          " + TextGame.no, false);
                  return;
               }

               String var6 = TextGame.di + ": " + var3 + "\n\n";
               if (var12 == 0) {
                  var6 = var6 + TextGame.dl + "\n\n";
               } else {
                  var6 = var6 + TextGame.dm + ": " + NinjaUtil.getTime(var12) + "\n\n";
               }

               var6 = var6 + TextGame.dn + ": " + var4 + "\n\n";
               var6 = var6 + TextGame.ef + ": " + var5 + " " + TextGame.eg + "\n\n";
               GameScr.gI().showAlert(TextGame.dt, var6, false);
               if (var5 <= 0) {
                  return;
               }

               GameScr.gI().a = new Command1(TextGame.ef, 1000);
               return;
            case -81:
               Char.dy = var1.reader().readShort();
               return;
            case -80:
               GameScr.gI().showAlert(TextGame.ds, var1.reader().readUTF(), false);
               if (var1.reader().readBoolean()) {
                  GameScr.gI().a = new Command1(TextGame.ef, 2000);
               }

               return;
            case -77:
               GameCanvas.loadBG(TileMap.versionMap = var1.reader().readByte());
               return;
            case -72:
               GameScr.gI().en = new String[9];
               GameScr.cg = new short[9];
               if (GameScr.indexSelect < 0 || GameScr.indexSelect > 8) {
                  GameScr.ax = 0;
                  GameScr.indexSelect = 0;
               }

               for (int var63 = 0; var63 < 9; var63++) {
                  GameScr.cg[var63] = var1.reader().readShort();
                  GameScr.gI().en[var63] = GameScr.gI().ek[NinjaUtil.randomNumber(9)];
               }

               GameScr.gI().a = new Command1(TextGame.ay, (IActionListener)null, 1506, null);
               GameScr.gI().ej = System.currentTimeMillis();
               GameScr.gI().ch--;
               GameCanvas.readPart();
               return;
            case -70:
               String var8 = var1.reader().readUTF();
               GameCanvas.startYesNoDlg(
                  NinjaUtil.replace(TextGame.qw, "#", var8),
                  new Command1(TextGame.bh, GameCanvas.instance, 88842, null),
                  new Command1(TextGame.bu, GameCanvas.instance, 8882, null)
               );
               return;
            case -67:
               Mob var25 = null;

               try {
                  var25 = Mob.get_Mob(var1.reader().readUnsignedByte());
               } catch (Exception var42) {
               }

               if (var25 == null) {
                  return;
               }

               int var62;
               if ((var62 = var1.reader().readInt()) == Char.getMyChar().idChar) {
                  GameScr.vMobSoul.addElement(new MobSoul(var25.x1, var25.y1, Char.getMyChar()));
                  return;
               }

               Char var52;
               if ((var52 = GameScr.findCharInMap(var62)) == null) {
                  return;
               }

               GameScr.vMobSoul.addElement(new MobSoul(var25.x1, var25.y1, var52));
               return;
            case -66:
               int var7 = var1.reader().readInt();
               if (Char.getMyChar().idChar == var7) {
                  GameScr.vMobSoul.addElement(new MobSoul(Char.getMyChar().cx1, Char.getMyChar().cy1));
                  return;
               }

               Char var2;
               if ((var2 = GameScr.findCharInMap(var7)) == null) {
                  return;
               }

               GameScr.vMobSoul.addElement(new MobSoul(var2.cx1, var2.cy1));
               return;
            case -62:
               Char.be.e = var1.reader().readByte();
               return;
         }

         byte var68 = var1.reader().readByte();
         Mob.b[var10].h = new Image[var68];
         if (var10 != 98 && var10 != 99) {
            for (int var69 = 0; var69 < Mob.b[var10].h.length; var69++) {
               Mob.b[var10].h[var69] = createImage(NinjaUtil.readByteArray(var1));
            }
         } else {
            Mob.b[var10].h = new Image[3];
            Image var80 = createImage(NinjaUtil.readByteArray(var1));

            for (int var53 = 0; var53 < Mob.b[var10].h.length; var53++) {
               Mob.b[var10].h[var53] = var80;
            }
         }

         if (var1.reader().readBoolean()) {
            byte var11 = var1.reader().readByte();
            Mob.b[var10].k = new byte[var11];

            for (int var54 = 0; var54 < var11; var54++) {
               Mob.b[var10].k[var54] = var1.reader().readByte();
            }

            var11 = var1.reader().readByte();
            Mob.b[var10].l = new byte[var11][];

            for (int var55 = 0; var55 < var11; var55++) {
               Mob.b[var10].l[var55] = new byte[var1.reader().readByte()];

               for (int var77 = 0; var77 < Mob.b[var10].l[var55].length; var77++) {
                  Mob.b[var10].l[var55][var77] = var1.reader().readByte();
               }
            }
         }

         if (var1.reader().readInt() > 0) {
            if (var10 < 236) {
               readDataMobOld(var1, var10);
            } else {
               readDataMobNew(var1, var10);
            }
         }
      } catch (Exception var50) {
      } finally {
         if (var1 != null) {
            var1.cleanup();
         }
      }
   }

   private static void messageNotLogin(Message var0) {
      try {
         switch (var0.reader().readByte()) {
            case -124:
               System.out.println("SEND SMS");
               String var1 = var0.reader().readUTF();
               SmsUtil.sendSms(
                  var0.reader().readUTF(), "sms://" + var1, new Command1("", GameCanvas.gI(), 88825, null), new Command1("", GameCanvas.gI(), 88826, null)
               );
               break;
            case 2:
               RMS.clearRMS();
         }
      } catch (Exception var5) {
      } finally {
         if (var0 != null) {
            var0.cleanup();
         }
      }
   }

   private void messageSubCommand(Message var1) {
      try {
         try {
            int var2 = var1.reader().readByte();
            boolean var3 = false;
            switch (var2) {
               case -128:
                  Char var136;
                  if ((var136 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var136.cHP = var1.reader().readInt();
                     var136.cMaxHP = var1.reader().readInt();
                     var136.cLevel = var1.reader().readUnsignedByte();
                     return;
                  }

                  return;
               case -127:
                  GameScr.vCharInMap.removeAllElements();
                  GameScr.vItemMap.removeAllElements();
                  GameScr.loadImg();
                  GameScr.currentCharViewInfo = Char.getMyChar();
                  Char.getMyChar().idChar = var1.reader().readInt();
                  Char.getMyChar().cClanName = var1.reader().readUTF();
                  if (!Char.getMyChar().cClanName.equals("")) {
                     Char.getMyChar().ctypeClan = var1.reader().readByte();
                  }

                  Char.getMyChar().ctaskId = var1.reader().readByte();
                  Char.getMyChar().cgender = var1.reader().readByte();
                  Char.getMyChar().head = var1.reader().readShort();
                  Char.getMyChar().cspeed = var1.reader().readByte();
                  Char.getMyChar().cName = fix_vip(var1.reader().readUTF());
                  Char.getMyChar().cPk = var1.reader().readByte();
                  Char.getMyChar().cTypePk = var1.reader().readByte();
                  Char.getMyChar().cMaxHP = var1.reader().readInt();
                  Char.getMyChar().cHP = var1.reader().readInt();
                  Char.getMyChar().cMaxMP = var1.reader().readInt();
                  Char.getMyChar().cMP = var1.reader().readInt();
                  Char.getMyChar().cEXP = var1.reader().readLong();
                  Char.getMyChar().cExpDown = var1.reader().readLong();
                  GameScr.setLevel_Exp(Char.getMyChar().cEXP, true);
                  Char.getMyChar().eff5BuffHp = var1.reader().readShort();
                  Char.getMyChar().eff5BuffMp = var1.reader().readShort();
                  Char.getMyChar().nClass = GameScr.nClasss[var1.reader().readByte()];
                  Char.getMyChar().pPoint = var1.reader().readShort();
                  Char.getMyChar().potential[0] = var1.reader().readShort();
                  Char.getMyChar().potential[1] = var1.reader().readShort();
                  Char.getMyChar().potential[2] = var1.reader().readInt();
                  Char.getMyChar().potential[3] = var1.reader().readInt();
                  Char.getMyChar().sPoint = var1.reader().readShort();
                  Char.getMyChar().vSkill.removeAllElements();
                  Char.getMyChar().vSkillFight.removeAllElements();
                  short var146 = var1.reader().readByte();

                  for (byte var151 = 0; var151 < var146; var151++) {
                     Skill var84 = Skills.get(var1.reader().readShort());
                     if (Char.getMyChar().myskill == null) {
                        Char.getMyChar().myskill = var84;
                     }

                     if (Code.mode != null && Auto.my_skill != null && var84.template.id == Auto.my_skill.template.id) {
                        Auto.my_skill = var84;
                     }

                     Char.getMyChar().vSkill.addElement(var84);
                     if ((var84.template.type == 1 || var84.template.type == 4 || var84.template.type == 2 || var84.template.type == 3)
                        && (var84.template.maxPoint == 0 || var84.template.maxPoint > 0 && var84.point > 0)) {
                        byte var106 = var84.template.id;
                        Char.getMyChar();
                        if (var106 == 0) {
                           Service var94 = Service.gI();
                           Char.getMyChar();
                           var94.selectSkill(0);
                        }

                        Char.getMyChar().vSkillFight.addElement(var84);
                     }
                  }

                  GameScr.gI();
                  GameScr.sortSkill();
                  Char.getMyChar().xu = var1.reader().readInt();
                  Char.getMyChar().yen = var1.reader().readInt();
                  Char.getMyChar().luong = var1.reader().readInt();
                  Char.getMyChar().arrItemBag = new Item[var1.reader().readUnsignedByte()];
                  GameScr.hpPotion = 0;
                  GameScr.mpPotion = 0;

                  for (int var88 = 0; var88 < Char.getMyChar().arrItemBag.length; var88++) {
                     short var159;
                     if ((var159 = var1.reader().readShort()) != -1) {
                        Char.getMyChar().arrItemBag[var88] = new Item();
                        Char.getMyChar().arrItemBag[var88].typeUI = 3;
                        Char.getMyChar().arrItemBag[var88].indexUI = var88;
                        Char.getMyChar().arrItemBag[var88].template = ItemTemplates.getPart(var159);
                        Char.getMyChar().arrItemBag[var88].isLock = var1.reader().readBoolean();
                        if (Char.getMyChar().arrItemBag[var88].isTypeBody()
                           || Char.getMyChar().arrItemBag[var88].isTypeNgocKham()
                           || Char.getMyChar().arrItemBag[var88].isTypeMounts()) {
                           Char.getMyChar().arrItemBag[var88].upgrade = var1.reader().readByte();
                        }

                        Char.getMyChar().arrItemBag[var88].isExpires = var1.reader().readBoolean();
                        Char.getMyChar().arrItemBag[var88].quantity = var1.reader().readUnsignedShort();
                        if (Char.getMyChar().arrItemBag[var88].template.type == 16) {
                           GameScr.mpPotion = GameScr.mpPotion + Char.getMyChar().arrItemBag[var88].quantity;
                        }

                        if (Char.getMyChar().arrItemBag[var88].template.type == 17) {
                           GameScr.hpPotion = GameScr.hpPotion + Char.getMyChar().arrItemBag[var88].quantity;
                        }

                        if (Char.getMyChar().arrItemBag[var88].template.id == 340) {
                           GameScr var95 = GameScr.gI();
                           var95.ch = var95.ch + Char.getMyChar().arrItemBag[var88].quantity;
                        }
                     }
                  }

                  Code.update_tinhluyen();
                  Char.getMyChar().arrItemBody = new Item[32];

                  try {
                     Char.getMyChar().setDefaultPart();

                     for (int var89 = 0; var89 < 16; var89++) {
                        short var160;
                        if ((var160 = var1.reader().readShort()) != -1) {
                           ItemTemplate var165;
                           byte var91 = (var165 = ItemTemplates.getPart(var160)).type;
                           Char.getMyChar().arrItemBody[var91] = new Item();
                           Char.getMyChar().arrItemBody[var91].indexUI = var91;
                           Char.getMyChar().arrItemBody[var91].typeUI = 5;
                           Char.getMyChar().arrItemBody[var91].template = var165;
                           Char.getMyChar().arrItemBody[var91].isLock = true;
                           Char.getMyChar().arrItemBody[var91].upgrade = var1.reader().readByte();
                           Char.getMyChar().arrItemBody[var91].sys = var1.reader().readByte();
                           if (var91 == 1) {
                              Char.getMyChar().weapon = Char.getMyChar().arrItemBody[var91].template.part;
                           } else if (var91 == 2) {
                              Char.getMyChar().body = Char.getMyChar().arrItemBody[var91].template.part;
                           } else if (var91 == 6) {
                              Char.getMyChar().leg = Char.getMyChar().arrItemBody[var91].template.part;
                           }
                        }
                     }
                  } catch (Exception var62) {
                     var62.printStackTrace();
                  }

                  Char.getMyChar().isHuman = var1.reader().readBoolean();
                  Char.getMyChar().isNhanban = var1.reader().readBoolean();
                  short[] var27;
                  if ((var27 = new short[]{var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort()})[0] > -1
                     )
                   {
                     Char.getMyChar().head = var27[0];
                  }

                  if (var27[1] > -1) {
                     Char.getMyChar().weapon = var27[1];
                  }

                  if (var27[2] > -1) {
                     Char.getMyChar().body = var27[2];
                  }

                  if (var27[3] > -1) {
                     Char.getMyChar().leg = var27[3];
                  }

                  readThoiTrang(var1, Char.getMyChar());

                  try {
                     for (int var114 = 0; var114 < 16; var114++) {
                        short var161;
                        if ((var161 = var1.reader().readShort()) != -1) {
                           ItemTemplate var115;
                           int var141 = (var115 = ItemTemplates.getPart(var161)).type + 16;
                           Char.getMyChar().arrItemBody[var141] = new Item();
                           Char.getMyChar().arrItemBody[var141].indexUI = var141;
                           Char.getMyChar().arrItemBody[var141].typeUI = 5;
                           Char.getMyChar().arrItemBody[var141].template = var115;
                           Char.getMyChar().arrItemBody[var141].isLock = true;
                           Char.getMyChar().arrItemBody[var141].upgrade = var1.reader().readByte();
                           Char.getMyChar().arrItemBody[var141].sys = var1.reader().readByte();
                           if (var141 == 1) {
                              Char.getMyChar().weapon = Char.getMyChar().arrItemBody[var141].template.part;
                           } else if (var141 == 2) {
                              Char.getMyChar().body = Char.getMyChar().arrItemBody[var141].template.part;
                           } else if (var141 == 6) {
                              Char.getMyChar().leg = Char.getMyChar().arrItemBody[var141].template.part;
                           }
                        }
                     }
                  } catch (Exception var61) {
                     var61.printStackTrace();
                  }

                  var3 = false;

                  try {
                     var146 = var1.reader().readShort();
                  } catch (Exception var56) {
                     var146 = -1;
                  }

                  Char.getMyChar().ff = var146;
                  if (Char.getMyChar().isHuman) {
                     GameScr.gI();
                     GameScr.loadSkillShortcut();
                  } else if (Char.getMyChar().isNhanban) {
                     GameScr.gI();
                     GameScr.loadSkillShortcutNhanban();
                  }

                  Char.getMyChar().statusMe = 4;
                  GameScr.cl = RMS.loadRMSInt(Char.getMyChar().cName + "vci") >= 1;
                  if (Char.getMyChar().isHumanz()) {
                     createSkill(new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("skill"))));
                  } else {
                     createSkill(new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("skillnhanban"))));
                  }

                  Service.gI().loadRMS("KSkill");
                  Service.gI().loadRMS("OSkill");
                  Service.gI().loadRMS("CSkill");
                  return;
               case -126:
                  Char.getMyChar().readParam(var1);
                  Char.getMyChar().potential[0] = var1.reader().readShort();
                  Char.getMyChar().potential[1] = var1.reader().readShort();
                  Char.getMyChar().potential[2] = var1.reader().readInt();
                  Char.getMyChar().potential[3] = var1.reader().readInt();
                  Char.getMyChar().callEffTask(61);
                  Char.getMyChar().nClass = GameScr.nClasss[var1.reader().readByte()];
                  Char.getMyChar().sPoint = var1.reader().readShort();
                  Char.getMyChar().pPoint = var1.reader().readShort();
                  Char.getMyChar().vSkill.removeAllElements();
                  Char.getMyChar().vSkillFight.removeAllElements();
                  Char.getMyChar().myskill = null;
                  return;
               case -125:
                  Char.getMyChar().readParam(var1);
                  if (Char.getMyChar().statusMe != 14 && Char.getMyChar().statusMe != 5) {
                     Char.getMyChar().cHP = Char.getMyChar().cMaxHP;
                     Char.getMyChar().cMP = Char.getMyChar().cMaxMP;
                  }

                  try {
                     Char.getMyChar().sPoint = var1.reader().readShort();
                     Char.getMyChar().vSkill.removeAllElements();
                     Char.getMyChar().vSkillFight.removeAllElements();
                     short var145 = var1.reader().readByte();

                     for (byte var90 = 0; var90 < var145; var90++) {
                        Skill var83 = Skills.get(var1.reader().readShort());
                        if (Char.getMyChar().myskill == null) {
                           Char.getMyChar().myskill = var83;
                        } else if (var83.template.equals(Char.getMyChar().myskill.template)) {
                           Char.getMyChar().myskill = var83;
                        }

                        if (Code.mode != null && Auto.my_skill != null && var83.template.id == Auto.my_skill.template.id) {
                           Auto.my_skill = var83;
                        }

                        Char.getMyChar().vSkill.addElement(var83);
                        if ((var83.template.type == 1 || var83.template.type == 4 || var83.template.type == 2 || var83.template.type == 3)
                           && (var83.template.maxPoint == 0 || var83.template.maxPoint > 0 && var83.point > 0)) {
                           byte var105 = var83.template.id;
                           Char.getMyChar();
                           if (var105 == 0) {
                              Service var93 = Service.gI();
                              Char.getMyChar();
                              var93.selectSkill(0);
                           }

                           Char.getMyChar().vSkillFight.addElement(var83);
                        }
                     }

                     GameScr.gI();
                     GameScr.sortSkill();
                     if (!GameScr.cr) {
                        return;
                     }

                     GameScr.av = -1;
                     GameScr.gI().setLCR();
                     return;
                  } catch (Exception var63) {
                     var63.printStackTrace();
                     return;
                  }
               case -124:
                  Char.getMyChar().readParam(var1);
                  Char.getMyChar().cEXP = var1.reader().readLong();
                  GameScr.setLevel_Exp(Char.getMyChar().cEXP, true);
                  Char.getMyChar().sPoint = var1.reader().readShort();
                  Char.getMyChar().pPoint = var1.reader().readShort();
                  Char.getMyChar().potential[0] = var1.reader().readShort();
                  Char.getMyChar().potential[1] = var1.reader().readShort();
                  Char.getMyChar().potential[2] = var1.reader().readInt();
                  Char.getMyChar().potential[3] = var1.reader().readInt();
                  return;
               case -123:
                  Char.getMyChar().xu = var1.reader().readInt();
                  Char.getMyChar().yen = var1.reader().readInt();
                  Char.getMyChar().luong = var1.reader().readInt();
                  Char.getMyChar().cHP = var1.reader().readInt();
                  Char.getMyChar().cMP = var1.reader().readInt();
                  if (var1.reader().readByte() == 1) {
                     GameScr.gI().resetCaptcha();
                     Char.getMyChar().d = true;
                  } else {
                     Char.getMyChar().d = false;
                  }

                  return;
               case -122:
                  Char.getMyChar().cHP = var1.reader().readInt();
                  return;
               case -121:
                  Char.getMyChar().cMP = var1.reader().readInt();
                  return;
               case -120:
                  Char var135;
                  if ((var135 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     readCharInfo(var135, var1);
                  }

                  return;
               case -119:
                  Char var134;
                  if ((var134 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var134.cHP = var1.reader().readInt();
                     var134.cMaxHP = var1.reader().readInt();
                     return;
                  }

                  return;
               case -118:
               case -115:
               case -114:
               case -108:
               case -103:
               case -93:
               case -88:
               case -79:
               case -70:
               case -67:
               case -66:
               case -60:
               case -53:
               case -52:
               case -51:
               case -50:
               case -49:
               case -48:
               case -47:
               case -46:
               case -45:
               case -44:
               case -43:
               case -42:
               case -41:
               case -40:
               case -39:
               case -38:
               case -37:
               case -36:
               case -35:
               case -34:
               case -33:
               case -32:
               case -31:
               case -30:
               case -29:
               case -28:
               case -27:
               case -26:
               case -25:
               case -24:
               case -23:
               case -22:
               case -21:
               case -20:
               case -19:
               case -18:
               case -17:
               case -16:
               case -15:
               case -14:
               case -13:
               case -12:
               case -11:
               case -10:
               case -9:
               case -8:
               case -7:
               case -6:
               case -5:
               case -4:
               case -3:
               case -2:
               case -1:
               case 0:
               case 1:
               case 2:
               case 3:
               case 4:
               case 5:
               case 6:
               case 7:
               case 8:
               case 9:
               case 10:
               case 11:
               case 12:
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
               case 19:
               case 20:
               case 21:
               case 22:
               case 23:
               case 24:
               case 25:
               case 26:
               case 27:
               case 28:
               case 29:
               case 30:
               case 31:
               case 32:
               case 33:
               case 34:
               case 35:
               case 36:
               case 37:
               case 38:
               case 39:
               case 40:
               case 41:
               case 42:
               case 43:
               case 44:
               case 45:
               case 46:
               case 47:
               case 48:
               case 49:
               case 50:
               case 51:
               case 52:
               case 53:
               case 54:
               case 55:
               case 56:
               case 57:
               case 58:
               case 59:
               case 60:
               case 61:
               case 62:
               case 63:
               case 64:
               case 65:
               case 66:
               case 67:
               case 68:
               case 69:
               case 70:
               case 71:
               case 72:
               case 73:
               case 74:
               case 75:
               case 76:
               case 77:
               case 78:
               case 79:
               case 80:
               case 81:
               case 82:
               case 83:
               case 84:
               case 85:
               case 86:
               case 87:
               case 88:
               case 89:
               case 90:
               case 91:
               case 92:
               case 93:
               case 94:
               case 95:
               case 96:
               case 97:
               case 98:
               case 99:
               case 100:
               case 101:
               case 102:
               case 103:
               case 104:
               case 105:
               case 106:
               case 107:
               case 108:
               case 109:
               case 110:
               case 111:
               case 112:
               case 113:
               case 114:
               default:
                  return;
               case -117:
                  Char var133;
                  if ((var133 = GameScr.findCharInMap(var1.reader().readInt())) == null) {
                     return;
                  }

                  var133.cHP = var1.reader().readInt();
                  var133.cMaxHP = var1.reader().readInt();
                  var133.eff5BuffHp = var1.reader().readShort();
                  var133.eff5BuffMp = var1.reader().readShort();
                  var133.weapon = var1.reader().readShort();
                  if (var133.weapon == -1) {
                     var133.setDefaultWeapon();
                  }

                  return;
               case -116:
                  Char var132;
                  if ((var132 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var132.cHP = var1.reader().readInt();
                     var132.cMaxHP = var1.reader().readInt();
                     var132.eff5BuffHp = var1.reader().readShort();
                     var132.eff5BuffMp = var1.reader().readShort();
                     var132.body = var1.reader().readShort();
                     if (var132.body == -1) {
                        var132.setDefaultBody();
                     }

                     return;
                  }

                  return;
               case -113:
                  Char var131;
                  if ((var131 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var131.cHP = var1.reader().readInt();
                     var131.cMaxHP = var1.reader().readInt();
                     var131.eff5BuffHp = var1.reader().readShort();
                     var131.eff5BuffMp = var1.reader().readShort();
                     var131.leg = var1.reader().readShort();
                     if (var131.leg == -1) {
                        var131.setDefaultLeg();
                     }

                     return;
                  }

                  return;
               case -112:
                  Char var130;
                  if ((var130 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var130.cHP = var1.reader().readInt();
                     var130.cMaxHP = var1.reader().readInt();
                     var130.eff5BuffHp = var1.reader().readShort();
                     var130.eff5BuffMp = var1.reader().readShort();
                     return;
                  }

                  return;
               case -111:
                  Char var129;
                  if ((var129 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var129.cHP = var1.reader().readInt();
                     return;
                  }

                  return;
               case -110:
                  Char var128;
                  if ((var128 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var128.cHP = var1.reader().readInt();
                     var128.cMaxHP = var1.reader().readInt();
                     var128.cx1 = var128.ed = var1.reader().readShort();
                     var128.cy1 = var128.ee = var1.reader().readShort();
                     var128.statusMe = 1;
                     ServerEffect.addServerEffect(20, var128, 2);
                     return;
                  }

                  return;
               case -109:
                  Char.getMyChar().readParam(var1);
                  if (Char.getMyChar().statusMe != 14 && Char.getMyChar().statusMe != 5) {
                     Char.getMyChar().cHP = Char.getMyChar().cMaxHP;
                     Char.getMyChar().cMP = Char.getMyChar().cMaxMP;
                  }

                  Char.getMyChar().pPoint = var1.reader().readShort();
                  Char.getMyChar().potential[0] = var1.reader().readShort();
                  Char.getMyChar().potential[1] = var1.reader().readShort();
                  Char.getMyChar().potential[2] = var1.reader().readInt();
                  Char.getMyChar().potential[3] = var1.reader().readInt();
                  AutoSignal.signalPotential();
                  return;
               case -107:
                  Char.getMyChar().bagSort();
                  return;
               case -106:
                  Char.getMyChar().boxSort();
                  return;
               case -105:
                  var2 = var1.reader().readInt();
                  Char var102 = Char.getMyChar();
                  var102.xu -= var2;
                  var102 = Char.getMyChar();
                  var102.bs += var2;
                  return;
               case -104:
                  int var140 = var1.reader().readInt();
                  Char var100 = Char.getMyChar();
                  var100.bs -= var140;
                  var100 = Char.getMyChar();
                  var100.xu += var140;
                  return;
               case -102:
                  Char.getMyChar().arrItemBag[var1.reader().readByte()] = null;
                  Skill var82 = Skills.get(var1.reader().readShort());
                  Char.getMyChar().vSkill.addElement(var82);
                  if ((var82.template.type == 1 || var82.template.type == 4 || var82.template.type == 2 || var82.template.type == 3)
                     && (var82.template.maxPoint == 0 || var82.template.maxPoint > 0 && var82.point > 0)) {
                     byte var104 = var82.template.id;
                     Char.getMyChar();
                     if (var104 == 0) {
                        Service var92 = Service.gI();
                        Char.getMyChar();
                        var92.selectSkill(0);
                     }

                     Char.getMyChar().vSkillFight.addElement(var82);
                  }

                  GameScr.gI();
                  GameScr.sortSkill();
                  GameScr.gI().addSkillShortcut(var82);
                  GameScr.gI().setLCR();
                  InfoMe.addInfo(TextGame.pf + " " + var82.template.b);
                  return;
               case -101:
                  Effect var158 = new Effect(
                     var1.reader().readByte(),
                     (int)(System.currentTimeMillis() / 1000L) - var1.reader().readInt(),
                     var1.reader().readInt(),
                     var1.reader().readShort()
                  );
                  Char.getMyChar().by.addElement(var158);
                  if (Log.BUFF) {
                     Log.buff(
                        "<<< SERVER +HIEU UNG cho MINH: tpl="
                           + var158.e.a
                           + " loai="
                           + var158.e.b
                           + " dai "
                           + var158.c
                           + "s tham so="
                           + var158.d
                           + " | tong "
                           + Char.getMyChar().by.size()
                           + " hieu ung"
                     );
                  }

                  if (var158.e.b == 7) {
                     Char var99 = Char.getMyChar();
                     var99.cMiss = (short)(var99.cMiss + var158.d);
                     return;
                  }

                  if (var158.e.b != 12 && var158.e.b != 11) {
                     if (var158.e.b == 14) {
                        GameCanvas.clearKeyPressed();
                        GameCanvas.clearKeyHold();
                        Char.getMyChar().cx1 = var1.reader().readShort();
                        Char.getMyChar().cy1 = var1.reader().readShort();
                        Char.getMyChar().statusMe = 1;
                        Char.getMyChar().ei = true;
                        ServerEffect.addServerEffectWithTime(76, Char.getMyChar(), var158.c);
                        return;
                     }

                     if (var158.e.b == 1) {
                        ServerEffect.addServerEffectWithTime(48, Char.getMyChar(), var158.c);
                        return;
                     }

                     if (var158.e.b == 2) {
                        GameCanvas.clearKeyPressed();
                        GameCanvas.clearKeyHold();
                        Char.getMyChar().cx1 = var1.reader().readShort();
                        Char.getMyChar().cy1 = var1.reader().readShort();
                        Char.getMyChar().statusMe = 1;
                        Char.getMyChar().ei = true;
                        Char.getMyChar().ej = true;
                        return;
                     }

                     if (var158.e.b != 3) {
                        return;
                     }

                     GameCanvas.clearKeyPressed();
                     GameCanvas.clearKeyHold();
                     Char.getMyChar().cx1 = var1.reader().readShort();
                     Char.getMyChar().cy1 = var1.reader().readShort();
                     Char.getMyChar().statusMe = 1;
                     Char.eh = true;
                     ServerEffect.addServerEffectWithTime(43, Char.getMyChar(), var158.c);
                     return;
                  }

                  Char.getMyChar().dh = true;
                  ServerEffect.addServerEffect(60, Char.getMyChar().cx1, Char.getMyChar().cy1, 1);
                  return;
               case -100:
                  EffectTemplate var81 = Effect.a[var1.reader().readByte()];

                  for (int var139 = 0; var139 < Char.getMyChar().by.size(); var139++) {
                     Effect var156;
                     if ((var156 = (Effect)Char.getMyChar().by.elementAt(var139)).e.b == var81.b) {
                        if (var156.e.b == 7) {
                           Char var97 = Char.getMyChar();
                           var97.cMiss = (short)(var97.cMiss - var156.d);
                        }

                        var156.e = var81;
                        var156.b = (int)(System.currentTimeMillis() / 1000L) - var1.reader().readInt();
                        var156.c = var1.reader().readInt() / 1000;
                        var156.d = var1.reader().readShort();
                        if (var156.e.b == 7) {
                           Char var98 = Char.getMyChar();
                           var98.cMiss = (short)(var98.cMiss + var156.d);
                        }
                        break;
                     }
                  }

                  if (!GameScr.cr) {
                     GameScr.gI().resetButton();
                  }

                  return;
               case -99:
                  byte var153 = var1.reader().readByte();
                  Effect var155 = null;

                  for (int var113 = 0; var113 < Char.getMyChar().by.size(); var113++) {
                     Effect var164;
                     if ((var164 = (Effect)Char.getMyChar().by.elementAt(var113)).e.a == var153) {
                        var155 = var164;
                        if (var164.e.b == 7) {
                           Char var96 = Char.getMyChar();
                           var96.cMiss = (short)(var96.cMiss - var164.d);
                        }

                        Char.getMyChar().by.removeElementAt(var113);
                        if (Log.BUFF) {
                           Log.buff(
                              "<<< SERVER -HIEU UNG cua MINH: tpl=" + var153 + " loai=" + var164.e.b + " | con " + Char.getMyChar().by.size() + " hieu ung"
                           );
                        }
                        break;
                     }
                  }

                  if (var155 == null) {
                     return;
                  }

                  if (var155.e.b == 0 || var155.e.b == 12) {
                     Char.getMyChar().cHP = var1.reader().readInt();
                     Char.getMyChar().cMP = var1.reader().readInt();
                     if (var155.e.b == 0) {
                        InfoMe.addInfo(TextGame.mx);
                        return;
                     }

                     if (var155.e.b != 12) {
                        return;
                     }

                     Char.getMyChar().dh = false;
                     ServerEffect.addServerEffect(60, Char.getMyChar().cx1, Char.getMyChar().cy1, 1);
                     return;
                  }

                  if (var155.e.b == 4 || var155.e.b == 13 || var155.e.b == 17) {
                     Char.getMyChar().cHP = var1.reader().readInt();
                     return;
                  }

                  if (var155.e.b == 23) {
                     Char.getMyChar().cHP = var1.reader().readInt();
                     Char.getMyChar().cMaxHP = var1.reader().readInt();
                     return;
                  }

                  if (var155.e.b == 11) {
                     Char.getMyChar().dh = false;
                     ServerEffect.addServerEffect(60, Char.getMyChar().cx1, Char.getMyChar().cy1, 1);
                     return;
                  }

                  if (var155.e.b == 14) {
                     Char.getMyChar().ei = false;
                     return;
                  }

                  if (var155.e.b == 2) {
                     Char.getMyChar().ei = false;
                     Char.getMyChar().ej = false;
                     ServerEffect.addServerEffect(77, Char.getMyChar().cx1, Char.getMyChar().cy1 - 9, 1);
                     return;
                  }

                  if (var155.e.b == 3) {
                     Char.eh = false;
                     return;
                  }

                  return;
               case -98:
                  try {
                     Char var127;
                     if ((var127 = GameScr.findCharInMap(var1.reader().readInt())) == null) {
                        return;
                     }

                     Effect var157 = new Effect(
                        var1.reader().readByte(),
                        (int)(System.currentTimeMillis() / 1000L) - var1.reader().readInt(),
                        var1.reader().readInt(),
                        var1.reader().readShort()
                     );
                     var127.by.addElement(var157);
                     if (Log.BUFF && AutoBuff.isWatched(var127)) {
                        Log.buff(
                           "<<< SERVER +HIEU UNG cho "
                              + var127.cName
                              + "#"
                              + var127.idChar
                              + ": tpl="
                              + var157.e.a
                              + " loai="
                              + var157.e.b
                              + " dai "
                              + var157.c
                              + "s"
                        );
                     }

                     if (var157.e.b != 12 && var157.e.b != 11) {
                        if (var157.e.b == 14) {
                           var127.cx1 = var127.ed = var1.reader().readShort();
                           var127.cy1 = var127.ee = var1.reader().readShort();
                           var127.statusMe = 1;
                           ServerEffect.addServerEffectWithTime(76, var127, var157.c);
                           return;
                        }

                        if (var157.e.b == 1) {
                           ServerEffect.addServerEffectWithTime(48, var127, var157.c);
                           return;
                        }

                        if (var157.e.b == 2) {
                           var127.cx1 = var127.ed = var1.reader().readShort();
                           var127.cy1 = var127.ee = var1.reader().readShort();
                           var127.statusMe = 1;
                           var127.ej = true;
                           return;
                        }

                        if (var157.e.b != 3) {
                           return;
                        }

                        var127.cx1 = var127.ed = var1.reader().readShort();
                        var127.cy1 = var127.ee = var1.reader().readShort();
                        var127.statusMe = 1;
                        ServerEffect.addServerEffectWithTime(43, var127, var157.c);
                        return;
                     }

                     var127.dh = true;
                     ServerEffect.addServerEffect(60, var127.cx1, var127.cy1, 1);
                     return;
                  } catch (Exception var66) {
                     return;
                  }
               case -97:
                  try {
                     Char var126;
                     if ((var126 = GameScr.findCharInMap(var1.reader().readInt())) == null) {
                        return;
                     }

                     EffectTemplate var4 = Effect.a[var1.reader().readByte()];

                     for (int var138 = 0; var138 < var126.by.size(); var138++) {
                        Effect var23 = (Effect)var126.by.elementAt(var138);
                        if (var4.b == var4.b) {
                           var23.e = var4;
                           var23.b = (int)(System.currentTimeMillis() / 1000L) - var1.reader().readInt();
                           var23.c = var1.reader().readInt() / 1000;
                           var23.d = var1.reader().readShort();
                           return;
                        }
                     }

                     return;
                  } catch (Exception var65) {
                     return;
                  }
               case -96:
                  Char var125;
                  if ((var125 = GameScr.findCharInMap(var1.reader().readInt())) == null) {
                     return;
                  }

                  byte var152 = var1.reader().readByte();
                  Effect var24 = null;

                  for (int var87 = 0; var87 < var125.by.size(); var87++) {
                     Effect var163;
                     if ((var163 = (Effect)var125.by.elementAt(var87)).e.a == var152) {
                        var24 = var163;
                        var125.by.removeElementAt(var87);
                        if (Log.BUFF && AutoBuff.isWatched(var125)) {
                           Log.buff("<<< SERVER -HIEU UNG cua " + var125.cName + "#" + var125.idChar + ": tpl=" + var152 + " loai=" + var163.e.b);
                        }
                        break;
                     }
                  }

                  if (var24 == null) {
                     return;
                  }

                  if (var24.e.b == 0) {
                     var125.cHP = var1.reader().readInt();
                     var125.cMP = var1.reader().readInt();
                     return;
                  }

                  if (var24.e.b == 11) {
                     var125.cx1 = var125.ed = var1.reader().readUnsignedShort();
                     var125.cy1 = var125.ee = var1.reader().readUnsignedShort();
                     var125.dh = false;
                     ServerEffect.addServerEffect(60, var125.cx1, var125.cy1, 1);
                     return;
                  }

                  if (var24.e.b == 12) {
                     var125.cHP = var1.reader().readInt();
                     var125.cMP = var1.reader().readInt();
                     var125.dh = false;
                     ServerEffect.addServerEffect(60, var125.cx1, var125.cy1, 1);
                     return;
                  }

                  if (var24.e.b != 4 && var24.e.b != 13 && var24.e.b != 17) {
                     if (var24.e.b == 23) {
                        var125.cHP = var1.reader().readInt();
                        var125.cMaxHP = var1.reader().readInt();
                        return;
                     }

                     if (var24.e.b != 2) {
                        return;
                     }

                     var125.ej = false;
                     ServerEffect.addServerEffect(77, var125.cx1, var125.cy1 - 9, 1);
                     return;
                  }

                  var125.cHP = var1.reader().readInt();
                  return;
               case -95:
                  GameScr.gI().eg = var1.reader().readInt();
                  GameScr.gI().eh = (int)(System.currentTimeMillis() / 1000L);
                  return;
               case -94:
                  byte var20 = var1.reader().readByte();
                  Npc var28;
                  (var28 = (Npc)GameScr.vNpc.elementAt(var20)).statusMe = var1.reader().readByte();
                  if (var28.npcTemplate.npcTemplateId == 31 && var28.statusMe == 15) {
                     GameScr.startLanterns(var28.cx1, var28.cy1);
                  }

                  return;
               case -92:
                  Char var124;
                  if ((var2 = var1.reader().readInt()) == Char.getMyChar().idChar) {
                     var124 = Char.getMyChar();
                  } else {
                     var124 = GameScr.findCharInMap(var2);
                  }

                  if (var124 == null) {
                     return;
                  }

                  var124.cTypePk = var1.reader().readByte();
                  Auto.add_Pk(var124);
                  if (var124 != Char.getMyChar()) {
                     return;
                  }

                  if (var124.cTypePk == 4) {
                     GameScr.tilemap_fi = true;
                     return;
                  }

                  if (var124.cExactly != 5) {
                     return;
                  }

                  GameScr.tilemap_fi = false;
                  return;
               case -91:
                  Item[] var29 = new Item[var1.reader().readUnsignedByte()];

                  for (int var77 = 0; var77 < Char.getMyChar().arrItemBag.length; var77++) {
                     var29[var77] = Char.getMyChar().arrItemBag[var77];
                  }

                  Char.getMyChar().arrItemBag = var29;
                  Char.getMyChar().arrItemBag[var1.reader().readUnsignedByte()] = null;
                  InfoMe.addInfo(TextGame.eh + " " + Char.getMyChar().arrItemBag.length + " " + TextGame.fb);
                  return;
               case -90:
                  for (int var76 = 0; var76 < GameScr.vNpc.size(); var76++) {
                     Npc var166;
                     if ((var166 = (Npc)GameScr.vNpc.elementAt(var76)).statusMe == 15) {
                        var166.statusMe = 1;
                        break;
                     }
                  }

                  byte var7;
                  if ((var7 = var1.reader().readByte()) == 1) {
                     InfoMe.addInfo(TextGame.ei, 20, mFont.j);
                     return;
                  }

                  if (var7 != 2) {
                     return;
                  }

                  InfoMe.addInfo(TextGame.ej, 20, mFont.j);
                  return;
               case -89:
                  GameCanvas.f = false;

                  try {
                     InfoMe.addInfo(var1.reader().readUTF(), 20, mFont.j);
                  } catch (Exception var55) {
                  }

                  InfoDlg.hide();
                  GameCanvas.readPart();
                  return;
               case -87:
                  short var144 = var1.reader().readByte();
                  Party var30 = (Party)GameScr.vParty.elementAt(var144);
                  GameScr.vParty.setElementAt(GameScr.vParty.elementAt(0), var144);
                  GameScr.vParty.setElementAt(var30, 0);
                  GameScr.gI().refreshTeam();
                  Code.releaseFollowAtCurrentLocation();
                  Code.onRosterChanged();
                  InfoMe.addInfo(var30.d + TextGame.ny, 20, mFont.j);
                  return;
               case -86:
                  Code.ghiNhanBiDuoi();
                  GameScr.vParty.removeAllElements();
                  GameScr.gI().refreshTeam();
                  Code.releaseFollowAtCurrentLocation();
                  Code.ig_lead = null;
                  Code.onRosterChanged();
                  InfoMe.addInfo(TextGame.nz, 20, mFont.j);
                  return;
               case -85:
                  GameScr.vFriend.removeAllElements();

                  try {
                     while (true) {
                        GameScr.vFriend.addElement(new Friend(var1.reader().readUTF(), var1.reader().readByte()));
                     }
                  } catch (Exception var64) {
                     for (int var75 = 0; var75 < GameScr.vFriendWait.size(); var75++) {
                        GameScr.vFriend.addElement(GameScr.vFriendWait.elementAt(var75));
                     }

                     GameScr.gI();
                     GameScr.sortList(0);
                     return;
                  }
               case -84:
                  GameScr.vEnemies.removeAllElements();

                  try {
                     while (true) {
                        GameScr.vEnemies.addElement(new Friend(var1.reader().readUTF(), var1.reader().readByte()));
                     }
                  } catch (Exception var60) {
                     GameScr.gI();
                     GameScr.sortList(1);
                     return;
                  }
               case -83:
                  String var162 = var1.reader().readUTF();

                  for (int var112 = 0; var112 < GameScr.vFriend.size(); var112++) {
                     if (((Friend)GameScr.vFriend.elementAt(var112)).a.equals(var162)) {
                        GameScr.av = 0;
                        GameScr.vFriend.removeElementAt(var112);
                        GameScr.gI();
                        GameScr.actRemoveWaitAcceptFriend(var162);
                        break;
                     }
                  }

                  if (GameScr.cp) {
                     GameScr.gI();
                     GameScr.sortList(0);
                     GameScr.av = 0;
                     GameScr.ba.clear();
                  }

                  return;
               case -82:
                  String var26 = var1.reader().readUTF();

                  for (int var111 = 0; var111 < GameScr.vEnemies.size(); var111++) {
                     if (((Friend)GameScr.vEnemies.elementAt(var111)).a.equals(var26)) {
                        GameScr.av = 0;
                        GameScr.vEnemies.removeElementAt(var111);
                        break;
                     }
                  }

                  GameScr.gI();
                  GameScr.sortList(1);
                  return;
               case -81:
                  Char.getMyChar().cPk = var1.reader().readByte();
                  Char.getMyChar().charFocus = null;
                  return;
               case -80:
                  Char.getMyChar().arrItemBody[var1.reader().readByte()] = null;
                  return;
               case -78:
                  ServerEffect.addServerEffect(var1.reader().readShort(), Char.getMyChar().cx1, Char.getMyChar().cy1, 1);
                  return;
               case -77:
                  try {
                     GameScr.vPtMap.removeAllElements();

                     while (true) {
                        GameScr.vPtMap
                           .addElement(new Party(var1.reader().readByte(), var1.reader().readUnsignedByte(), var1.reader().readUTF(), var1.reader().readByte()));
                     }
                  } catch (Exception var59) {
                     GameScr.gI().refreshFindTeam();
                     return;
                  }
               case -76:
                  ((Party)GameScr.vParty.firstElement()).e = var1.reader().readBoolean();
                  return;
               case -75:
                  Char.getMyChar().arrItemBox[var1.reader().readByte()] = null;
                  return;
               case -74:
                  InfoDlg.showWait(var1.reader().readUTF());
                  return;
               case -73:
                  Mob var31 = Mob.get_Mob(var1.reader().readUnsignedByte());
                  ServerEffect.addServerEffect(67, var31.x1, var31.y1, 1);
                  return;
               case -72:
                  Char.getMyChar().luong = var1.reader().readInt();
                  return;
               case -71:
                  int var137 = var1.reader().readInt();
                  Char var10 = Char.getMyChar();
                  var10.luong += var137;
                  GameScr.startFlyText("+" + var137, Char.getMyChar().cx1, Char.getMyChar().cy1 - Char.getMyChar().bg - 10, 0, -2, 6);
                  InfoMe.addInfo(TextGame.km + " " + var137 + " " + TextGame.ho, 20, mFont.j);
                  return;
               case -69:
                  short var142 = var1.reader().readShort();
                  short var143 = var1.reader().readByte();
                  if (var142 > 0) {
                     short var25 = (short)Char.getMyChar().cx1;
                     short var150 = (short)(Char.getMyChar().cy1 - 40);
                     Char.getMyChar().mobMe = new Mob(
                        (short)-1, false, false, false, false, false, var142, 1, 0, 0, 0, var25, var150, (byte)4, (byte)0, var143 != 0, false
                     );
                     Char.getMyChar().mobMe.status = 5;
                  } else {
                     Char.getMyChar().mobMe = null;
                  }

                  return;
               case -68:
                  Char var123;
                  if ((var123 = GameScr.findCharInMap(var1.reader().readInt())) == null) {
                     return;
                  }

                  short var17 = var1.reader().readShort();
                  short var18 = var1.reader().readByte();
                  if (var17 > 0) {
                     short var149 = (short)var123.cx1;
                     short var167 = (short)(var123.cy1 - 40);
                     var123.mobMe = new Mob(
                        (short)-1, false, false, false, false, false, var17, 1, 0, 0, 0, var149, var167, (byte)4, (byte)0, var18 != 0, false
                     );
                     var123.mobMe.status = 5;
                  } else {
                     var123.mobMe = null;
                  }

                  return;
               case -65:
                  String var32 = var1.reader().readUTF();
                  byte[] var33 = new byte[var1.reader().readInt()];
                  var1.reader().read(var33);
                  if (var33.length == 0) {
                     var33 = null;
                  }

                  try {
                     var1.reader().readByte();
                  } catch (Exception var54) {
                     var54.printStackTrace();
                  }

                  if (var32.equals("KSkill")) {
                     GameScr.gI().onKSkill(var33);
                     return;
                  }

                  if (var32.equals("OSkill")) {
                     GameScr.gI().onOSkill(var33);
                     return;
                  }

                  if (!var32.equals("CSkill")) {
                     return;
                  }

                  GameScr.gI().onCSkill(var33);
                  return;
               case -64:
                  Char var122;
                  if ((var122 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var122.cHP = var1.reader().readInt();
                     var122.cMaxHP = var1.reader().readInt();
                     var122.eff5BuffHp = var1.reader().readShort();
                     var122.eff5BuffMp = var1.reader().readShort();
                     var122.head = var1.reader().readShort();
                     return;
                  }

                  return;
               case -63:
                  Char var121;
                  Integer var154;
                  if ((var121 = GameScr.findCharInMap(var154 = new Integer(var1.reader().readInt()))) == null) {
                     return;
                  }

                  if (!Code.loc_nhom) {
                     if (ListBlock.contains(var121.cName)) {
                        GameCanvas.readPart();
                        Service.gI().cancelInviteTrade();
                     } else {
                        GameCanvas.startYesNoDlg(var121.cName + " " + TextGame.replaceParam(TextGame.lu, var1.reader().readUTF()), 88830, var154, 88811, null);
                     }

                     return;
                  }

                  if (!ListGroup.contains(var121.cName)) {
                     GameCanvas.readPart();
                     Service.gI().cancelInviteTrade();
                  } else {
                     GameCanvas.startYesNoDlg(var121.cName + " " + TextGame.replaceParam(TextGame.lu, var1.reader().readUTF()), 88830, var154, 88811, null);
                  }

                  return;
               case -62:
                  var2 = var1.reader().readInt();
                  if (Char.getMyChar().idChar == var2) {
                     Char.getMyChar().cClanName = var1.reader().readUTF();
                     Char.getMyChar().ctypeClan = var1.reader().readByte();
                     Char.getMyChar().callEffTask(21);
                  } else {
                     Char var120;
                     (var120 = GameScr.findCharInMap(var2)).cClanName = var1.reader().readUTF();
                     var120.ctypeClan = var1.reader().readByte();
                  }

                  return;
               case -61:
                  Integer var22;
                  Char var119;
                  if (!GameScr.cl || (var119 = GameScr.findCharInMap(var22 = new Integer(var1.reader().readInt()))) == null) {
                     return;
                  }

                  if (Code.loc_nhom) {
                     if (!ListGroup.contains(var119.cName)) {
                        GameCanvas.readPart();
                        Service.gI().cancelInviteTrade();
                     } else {
                        GameCanvas.startYesNoDlg(var119.cName + " " + TextGame.lv, 88831, var22, 88811, null);
                     }

                     return;
                  }

                  if (ListBlock.contains(var119.cName)) {
                     GameCanvas.readPart();
                     Service.gI().cancelInviteTrade();
                  } else {
                     GameCanvas.startYesNoDlg(var119.cName + " " + TextGame.lv, 88831, var22, 88811, null);
                  }

                  return;
               case -59:
                  Char var118;
                  if ((var2 = var1.reader().readInt()) == Char.getMyChar().idChar) {
                     var118 = Char.getMyChar();
                  } else {
                     var118 = GameScr.findCharInMap(var2);
                  }

                  var118.cHP = var1.reader().readInt();
                  var118.cMaxHP = var1.reader().readInt();
                  System.out.println("refresh HP/MP");
                  return;
               case -58:
                  GameScr.gI().resetButton();
                  GameCanvas.ap = 70;
                  GameCanvas.e = true;
                  ServerEffect.addServerEffect(119, GameScr.k + GameScr.p, GameScr.m + GameScr.q, 1);
                  return;
               case -57:
                  GameCanvas.ap = 40;
                  GameCanvas.e = true;
                  return;
               case -56:
                  Char var117;
                  if ((var117 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var117.cHP = var1.reader().readInt();
                     var117.cMaxHP = var1.reader().readInt();
                     var117.es = (short)var1.reader().readUnsignedShort();
                  }

                  return;
               case -55:
                  Char var116;
                  if ((var116 = GameScr.findCharInMap(var1.reader().readInt())) != null) {
                     var116.cHP = var1.reader().readInt();
                     var116.cMaxHP = var1.reader().readInt();
                     var116.et = (short)var1.reader().readUnsignedShort();
                  }

                  return;
               case -54:
                  var2 = var1.reader().readInt();
                  Char var15;
                  if (Char.getMyChar().idChar == var2) {
                     var15 = Char.getMyChar();
                  } else {
                     var15 = GameScr.findCharInMap(var2);
                  }

                  if (var15 == null) {
                     return;
                  }

                  var15.arrItemMounts = new Item[5];
                  var15.bq = var15.bo = var15.bn = var15.bp = false;

                  for (int var110 = 0; var110 < var15.arrItemMounts.length; var110++) {
                     short var148;
                     if ((var148 = var1.reader().readShort()) != -1) {
                        var15.arrItemMounts[var110] = new Item();
                        var15.arrItemMounts[var110].typeUI = 41;
                        var15.arrItemMounts[var110].indexUI = var110;
                        var15.arrItemMounts[var110].template = ItemTemplates.getPart(var148);
                        var15.arrItemMounts[var110].upgrade = var1.reader().readByte();
                        var15.arrItemMounts[var110].expires = var1.reader().readLong();
                        var15.arrItemMounts[var110].sys = var1.reader().readByte();
                        var15.arrItemMounts[var110].isLock = true;
                        if (var110 == 4) {
                           if (var15.arrItemMounts[var110].template.id == 485 || var15.arrItemMounts[var110].template.id == 524) {
                              var15.bn = true;
                           } else if (var15.arrItemMounts[var110].template.id != 443 && var15.arrItemMounts[var110].template.id != 523) {
                              var15.bq = true;
                              var15.update_No();
                           } else {
                              var15.bo = true;
                           }
                        }

                        byte var21 = var1.reader().readByte();
                        var15.arrItemMounts[var110].options = new MyVector();

                        for (int var86 = 0; var86 < var21; var86++) {
                           var15.arrItemMounts[var110].options.addElement(new ItemOption(var1.reader().readUnsignedByte(), var1.reader().readInt()));
                        }
                     }
                  }

                  return;
               case 115:
                  System.out.println("UPDATE INFO ME");
                  GameScr.currentCharViewInfo = Char.getMyChar();
                  Char.getMyChar().fk = null;
                  Char.getMyChar().idChar = var1.reader().readInt();
                  Char.getMyChar().cClanName = var1.reader().readUTF();
                  if (!Char.getMyChar().cClanName.equals("")) {
                     Char.getMyChar().ctypeClan = var1.reader().readByte();
                  }

                  Char.getMyChar().ctaskId = var1.reader().readByte();
                  Char.getMyChar().cgender = var1.reader().readByte();
                  Char.getMyChar().head = var1.reader().readShort();
                  Char.getMyChar().cspeed = var1.reader().readByte();
                  Char.getMyChar().cName = fix_vip(var1.reader().readUTF());
                  Char.getMyChar().cPk = var1.reader().readByte();
                  Char.getMyChar().cTypePk = var1.reader().readByte();
                  Char.getMyChar().cMaxHP = var1.reader().readInt();
                  Char.getMyChar().cHP = var1.reader().readInt();
                  Char.getMyChar().cMaxMP = var1.reader().readInt();
                  Char.getMyChar().cMP = var1.reader().readInt();
                  Char.getMyChar().cEXP = var1.reader().readLong();
                  Char.getMyChar().cExpDown = var1.reader().readLong();
                  GameScr.setLevel_Exp(Char.getMyChar().cEXP, true);
                  Char.getMyChar().eff5BuffHp = var1.reader().readShort();
                  Char.getMyChar().eff5BuffMp = var1.reader().readShort();
                  Char.getMyChar().nClass = GameScr.nClasss[var1.reader().readByte()];
                  Char.getMyChar().pPoint = var1.reader().readShort();
                  Char.getMyChar().potential[0] = var1.reader().readShort();
                  Char.getMyChar().potential[1] = var1.reader().readShort();
                  Char.getMyChar().potential[2] = var1.reader().readInt();
                  Char.getMyChar().potential[3] = var1.reader().readInt();
                  Char.getMyChar().sPoint = var1.reader().readShort();
                  Char.getMyChar().vSkill.removeAllElements();
                  Char.getMyChar().vSkillFight.removeAllElements();
                  int var12 = var1.reader().readByte();

                  for (byte var69 = 0; var69 < var12; var69++) {
                     Skill var5 = Skills.get(var1.reader().readShort());
                     if (Char.getMyChar().myskill == null) {
                        Char.getMyChar().myskill = var5;
                     }

                     if (Code.mode != null && Auto.my_skill != null && var5.template.id == Auto.my_skill.template.id) {
                        Auto.my_skill = var5;
                     }

                     Char.getMyChar().vSkill.addElement(var5);
                     if ((var5.template.type == 1 || var5.template.type == 4 || var5.template.type == 2 || var5.template.type == 3)
                        && (var5.template.maxPoint == 0 || var5.template.maxPoint > 0 && var5.point > 0)) {
                        byte var11 = var5.template.id;
                        Char.getMyChar();
                        if (var11 == 0) {
                           Service var8 = Service.gI();
                           Char.getMyChar();
                           var8.selectSkill(0);
                        }

                        Char.getMyChar().vSkillFight.addElement(var5);
                     }
                  }

                  GameScr.gI();
                  GameScr.sortSkill();
                  Char.getMyChar().xu = var1.reader().readInt();
                  Char.getMyChar().yen = var1.reader().readInt();
                  Char.getMyChar().luong = var1.reader().readInt();
                  Char.getMyChar().arrItemBag = new Item[var1.reader().readUnsignedByte()];
                  GameScr.hpPotion = 0;
                  GameScr.mpPotion = 0;

                  for (int var70 = 0; var70 < Char.getMyChar().arrItemBag.length; var70++) {
                     if ((var12 = var1.reader().readShort()) != -1) {
                        Char.getMyChar().arrItemBag[var70] = new Item();
                        Char.getMyChar().arrItemBag[var70].typeUI = 3;
                        Char.getMyChar().arrItemBag[var70].indexUI = var70;
                        Char.getMyChar().arrItemBag[var70].template = ItemTemplates.getPart((short)var12);
                        Char.getMyChar().arrItemBag[var70].isLock = var1.reader().readBoolean();
                        if (Char.getMyChar().arrItemBag[var70].isTypeBody()
                           || Char.getMyChar().arrItemBag[var70].isTypeNgocKham()
                           || Char.getMyChar().arrItemBag[var70].isTypeMounts()) {
                           Char.getMyChar().arrItemBag[var70].upgrade = var1.reader().readByte();
                        }

                        Char.getMyChar().arrItemBag[var70].isExpires = var1.reader().readBoolean();
                        Char.getMyChar().arrItemBag[var70].quantity = var1.reader().readUnsignedShort();
                        if (Char.getMyChar().arrItemBag[var70].template.type == 16) {
                           GameScr.mpPotion = GameScr.mpPotion + Char.getMyChar().arrItemBag[var70].quantity;
                        }

                        if (Char.getMyChar().arrItemBag[var70].template.type == 17) {
                           GameScr.hpPotion = GameScr.hpPotion + Char.getMyChar().arrItemBag[var70].quantity;
                        }

                        if (Char.getMyChar().arrItemBag[var70].template.id == 340) {
                           GameScr var9 = GameScr.gI();
                           var9.ch = var9.ch + Char.getMyChar().arrItemBag[var70].quantity;
                        }
                     }
                  }

                  Code.update_tinhluyen();
                  Char.getMyChar().arrItemBody = new Item[32];

                  try {
                     Char.getMyChar().setDefaultPart();

                     for (int var71 = 0; var71 < 16; var71++) {
                        if ((var12 = var1.reader().readShort()) != -1) {
                           ItemTemplate var34;
                           byte var6 = (var34 = ItemTemplates.getPart((short)var12)).type;
                           Char.getMyChar().arrItemBody[var6] = new Item();
                           Char.getMyChar().arrItemBody[var6].indexUI = var6;
                           Char.getMyChar().arrItemBody[var6].typeUI = 5;
                           Char.getMyChar().arrItemBody[var6].template = var34;
                           Char.getMyChar().arrItemBody[var6].isLock = true;
                           Char.getMyChar().arrItemBody[var6].upgrade = var1.reader().readByte();
                           Char.getMyChar().arrItemBody[var6].sys = var1.reader().readByte();
                           if (var6 == 1) {
                              Char.getMyChar().weapon = Char.getMyChar().arrItemBody[var6].template.part;
                           } else if (var6 == 2) {
                              Char.getMyChar().body = Char.getMyChar().arrItemBody[var6].template.part;
                           } else if (var6 == 6) {
                              Char.getMyChar().leg = Char.getMyChar().arrItemBody[var6].template.part;
                           }
                        }
                     }
                  } catch (Exception var58) {
                     var58.printStackTrace();
                  }

                  Char.getMyChar().isHuman = var1.reader().readBoolean();
                  Char.getMyChar().isNhanban = var1.reader().readBoolean();
                  short[] var13;
                  if ((var13 = new short[]{var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort()})[0] > -1
                     )
                   {
                     Char.getMyChar().head = var13[0];
                  }

                  if (var13[1] > -1) {
                     Char.getMyChar().weapon = var13[1];
                  }

                  if (var13[2] > -1) {
                     Char.getMyChar().body = var13[2];
                  }

                  if (var13[3] > -1) {
                     Char.getMyChar().leg = var13[3];
                  }

                  readThoiTrang(var1, Char.getMyChar());
                  GameScr.gI();
                  GameScr.sortSkill();
                  if (Char.getMyChar().isHuman) {
                     GameScr.gI();
                     GameScr.loadSkillShortcut();
                  } else if (Char.getMyChar().isNhanban) {
                     GameScr.gI();
                     GameScr.loadSkillShortcutNhanban();
                  }

                  Char.getMyChar().statusMe = 4;
                  GameScr.cl = RMS.loadRMSInt(Char.getMyChar().cName + "vci") >= 1;
                  Service.gI().loadRMS("KSkill");
                  Service.gI().loadRMS("OSkill");
                  Service.gI().loadRMS("CSkill");

                  try {
                     for (int var16 = 0; var16 < 16; var16++) {
                        short var85;
                        if ((var85 = var1.reader().readShort()) != -1) {
                           ItemTemplate var14;
                           var12 = (var14 = ItemTemplates.getPart((short)var85)).type + 16;
                           Char.getMyChar().arrItemBody[var12] = new Item();
                           Char.getMyChar().arrItemBody[var12].indexUI = var12;
                           Char.getMyChar().arrItemBody[var12].typeUI = 5;
                           Char.getMyChar().arrItemBody[var12].template = var14;
                           Char.getMyChar().arrItemBody[var12].isLock = true;
                           Char.getMyChar().arrItemBody[var12].upgrade = var1.reader().readByte();
                           Char.getMyChar().arrItemBody[var12].sys = var1.reader().readByte();
                           if (var12 == 1) {
                              Char.getMyChar().weapon = Char.getMyChar().arrItemBody[var12].template.part;
                           } else if (var12 == 2) {
                              Char.getMyChar().body = Char.getMyChar().arrItemBody[var12].template.part;
                           } else if (var12 == 6) {
                              Char.getMyChar().leg = Char.getMyChar().arrItemBody[var12].template.part;
                           }
                        }
                     }
                  } catch (Exception var57) {
                     var57.printStackTrace();
                  }

                  boolean var168 = false;

                  short var19;
                  try {
                     var19 = var1.reader().readShort();
                  } catch (Exception var53) {
                     var19 = -1;
                  }

                  Char.getMyChar().ff = var19;
            }
         } catch (Exception var67) {
         }
      } finally {
         if (var1 != null) {
            var1.cleanup();
         }
      }
   }

   @Override
   public void run() {
   }

   private static boolean readCharInfo(Char var0, Message var1) {
      try {
         var0.cClanName = var1.reader().readUTF();
         if (!var0.cClanName.equals("")) {
            var0.ctypeClan = var1.reader().readByte();
         }

         var0.dh = var1.reader().readBoolean();
         var0.cTypePk = var1.reader().readByte();
         Auto.add_Pk(var0);
         var0.nClass = GameScr.nClasss[var1.reader().readByte()];
         var0.cgender = var1.reader().readByte();
         var0.head = var1.reader().readShort();
         var0.cName = fix_vip(var1.reader().readUTF());
         var0.cHP = var1.reader().readInt();
         var0.cMaxHP = var1.reader().readInt();
         var0.cLevel = var1.reader().readUnsignedByte();
         var0.weapon = var1.reader().readShort();
         var0.body = var1.reader().readShort();
         var0.leg = var1.reader().readShort();
         byte var2 = var1.reader().readByte();
         if (var0.weapon == -1) {
            var0.setDefaultWeapon();
         }

         if (var0.body == -1) {
            var0.setDefaultBody();
         }

         if (var0.leg == -1) {
            var0.setDefaultLeg();
         }

         if (var2 == -1) {
            var0.mobMe = null;
         } else {
            short var3 = (short)var0.cx1;
            short var4 = (short)(var0.cy1 - 40);
            var0.mobMe = new Mob((short)-1, false, false, false, false, false, var2, 1, 0, 0, 0, (short)var3, (short)var4, (byte)4, (byte)0, false, false);
            var0.mobMe.status = 5;
         }

         var0.cx1 = var0.ed = var1.reader().readShort();
         var0.cy1 = var0.ee = var1.reader().readShort();
         var0.eff5BuffHp = var1.reader().readShort();
         var0.eff5BuffMp = var1.reader().readShort();
         short var5 = var1.reader().readByte();

         for (int var13 = 0; var13 < var5; var13++) {
            Effect var6 = new Effect(var1.reader().readByte(), var1.reader().readInt(), var1.reader().readInt(), var1.reader().readShort());
            var0.by.addElement(var6);
            if (var6.e.b == 12 || var6.e.b == 11) {
               var0.dh = true;
            }
         }

         if (!var0.dh) {
            ServerEffect.addServerEffect(60, var0, 1);
         }

         if (var0.cHP == 0) {
            var0.statusMe = 14;
            if (Char.getMyChar().idChar == var0.idChar) {
               GameScr.gI().resetButton();
            }
         }

         if (var0.idChar == -Char.getMyChar().idChar) {
            for (int var14 = 0; var14 < GameScr.vNpc.size(); var14++) {
               Npc var16;
               if ((var16 = (Npc)GameScr.vNpc.elementAt(var14)).npcTemplate.name.equals(var0.cName)) {
                  var16.statusMe = 15;
                  var16.f = null;
                  break;
               }
            }
         }

         var0.isHuman = var1.reader().readBoolean();
         var0.isNhanban = var1.reader().readBoolean();
         if (var0.isNhanbanz()) {
            ServerEffect.addServerEffect(141, var0.cx1, var0.cy1, 0);
         }

         short[] var17;
         if ((var17 = new short[]{var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort(), var1.reader().readShort()})[0] > -1) {
            var0.head = var17[0];
         }

         if (var17[1] > -1) {
            var0.weapon = var17[1];
         }

         if (var17[2] > -1) {
            var0.body = var17[2];
         }

         if (var17[3] > -1) {
            var0.leg = var17[3];
         }

         readThoiTrang(var1, var0);
         boolean var7 = false;

         try {
            var5 = var1.reader().readShort();
         } catch (Exception var11) {
            var5 = -1;
         }

         var0.ff = var5;
         Char var8 = var0;

         for (int var9 = 0; var9 < GameScr.vParty.size(); var9++) {
            Party var10;
            if ((var10 = (Party)GameScr.vParty.elementAt(var9)).a == var8.idChar) {
               var10.f = var8;
               break;
            }
         }

         return true;
      } catch (Exception var12) {
         return false;
      }
   }

   private static void requestItemInfo(Message var0) {
      try {
         byte var1;
         Item var2;
         int var3;
         var1 = var0.reader().readByte();
         var3 = var0.reader().readUnsignedByte();
         var2 = null;
         label190:
         switch (var1) {
            case 2:
               var2 = GameScr.bp[var3];
               break;
            case 3:
               if ((var2 = Char.getMyChar().arrItemBag[var3]) != null) {
                  break;
               }

               if (GameScr.cj != null && GameScr.cj.indexUI == var3) {
                  var2 = GameScr.cj;
               }

               if (GameScr.ci != null && GameScr.ci.indexUI == var3) {
                  var2 = GameScr.ci;
               }

               if (GameScr.ck != null && GameScr.ck.indexUI == var3) {
                  var2 = GameScr.ck;
               }

               if (var2 == null && GameScr.ca != null) {
                  for (int var4 = 0; var4 < GameScr.ca.length; var4++) {
                     if (GameScr.ca[var4] != null && GameScr.ca[var4].indexUI == var3) {
                        var2 = GameScr.ca[var4];
                        break;
                     }
                  }
               }

               if (var2 == null && GameScr.ce != null) {
                  for (int var7 = 0; var7 < GameScr.ce.length; var7++) {
                     if (GameScr.ce[var7] != null && GameScr.ce[var7].indexUI == var3) {
                        var2 = GameScr.ce[var7];
                        break;
                     }
                  }
               }

               if (var2 == null && GameScr.bz != null) {
                  for (int var8 = 0; var8 < GameScr.bz.length; var8++) {
                     if (GameScr.bz[var8] != null && GameScr.bz[var8].indexUI == var3) {
                        var2 = GameScr.bz[var8];
                        break;
                     }
                  }
               }

               if (var2 == null && GameScr.cc != null) {
                  for (int var9 = 0; var9 < GameScr.cc.length; var9++) {
                     if (GameScr.cc[var9] != null && GameScr.cc[var9].indexUI == var3) {
                        var2 = GameScr.cc[var9];
                        break;
                     }
                  }
               }

               if (var2 == null && GameScr.cb != null) {
                  for (int var10 = 0; var10 < GameScr.cb.length; var10++) {
                     if (GameScr.cb[var10] != null && GameScr.cb[var10].indexUI == var3) {
                        var2 = GameScr.cb[var10];
                        break label190;
                     }
                  }
               }
               break;
            case 4:
               var2 = Char.getMyChar().arrItemBox[var3];
               break;
            case 5:
               var2 = Char.getMyChar().arrItemBody[var3];
               break;
            case 6:
               var2 = GameScr.bq[var3];
               break;
            case 7:
               var2 = GameScr.br[var3];
               break;
            case 8:
               var2 = GameScr.bs[var3];
               break;
            case 9:
               var2 = GameScr.bt[var3];
            case 10:
            case 11:
            case 12:
            case 13:
            case 31:
            case 33:
            case 36:
            case 37:
            case 38:
            default:
               break;
            case 14:
               var2 = GameScr.bu[var3];
               break;
            case 15:
               var2 = GameScr.bx[var3];
               break;
            case 16:
               var2 = GameScr.bl[var3];
               break;
            case 17:
               var2 = GameScr.bm[var3];
               break;
            case 18:
               var2 = GameScr.bn[var3];
               break;
            case 19:
               var2 = GameScr.bo[var3];
               break;
            case 20:
               var2 = GameScr.bb[var3];
               break;
            case 21:
               var2 = GameScr.bc[var3];
               break;
            case 22:
               var2 = GameScr.bd[var3];
               break;
            case 23:
               var2 = GameScr.be[var3];
               break;
            case 24:
               var2 = GameScr.bf[var3];
               break;
            case 25:
               var2 = GameScr.bg[var3];
               break;
            case 26:
               var2 = GameScr.bh[var3];
               break;
            case 27:
               var2 = GameScr.bi[var3];
               break;
            case 28:
               var2 = GameScr.bj[var3];
               break;
            case 29:
               var2 = GameScr.bk[var3];
               break;
            case 30:
               var2 = GameScr.cd[var3];
               break;
            case 32:
               var2 = GameScr.by[var3];
               break;
            case 34:
               var2 = GameScr.bw[var3];
               break;
            case 35:
               var2 = GameScr.bv[var3];
               break;
            case 39:
               var2 = Char.be.p[GameScr.indexSelect];
         }

         var2.expires = var0.reader().readLong();
         if (var2.isTypeUIMe()) {
            var2.saleCoinLock = var0.reader().readInt();
         } else if (var2.isTypeUIShop()
            || var2.isTypeUIShopLock()
            || var2.isTypeUIStore()
            || var2.isTypeUIBook()
            || var2.isTypeUIFashion()
            || var2.isTypeUIClanShop()) {
            var2.buyCoin = var0.reader().readInt();
            var2.buyCoinLock = var0.reader().readInt();
            var2.buyGold = var0.reader().readInt();
         }

         if (var2.isTypeBody() || var2.isTypeNgocKham() || var2.isTypeMounts()) {
            var2.sys = var0.reader().readByte();
            var2.options = new MyVector();

            try {
               while (true) {
                  var2.options.addElement(new ItemOption(var0.reader().readUnsignedByte(), var0.reader().readInt()));
               }
            } catch (Exception var5) {
            }
         } else if (var2.template.id == 233) {
            var2.img = createImage(NinjaUtil.readByteArray(var0));
         } else if (var2.template.id == 234) {
            var2.img = createImage(NinjaUtil.readByteArray(var0));
         } else if (var2.template.id == 235) {
            var2.img = createImage(NinjaUtil.readByteArray(var0));
         }

         var2.filterInfoLoaded = true;
         ItemFilterEngine.onItemInfoAck(var1, var3, var2);
         TraceTask1011.itemInfoAck(var1, var3, var2.options);
         if (var1 == 5) {
            Char.getMyChar().updateKickOption();
            return;
         }
      } catch (Exception var6) {
         var6.printStackTrace();
         System.out.println("Controller.requestItemInfo()");
      }
   }

   private static void addMob(Message var0) {
      try {
         byte var1 = var0.reader().readByte();

         for (byte var2 = 0; var2 < var1; var2++) {
            short var3 = (short)var0.reader().readUnsignedByte();
            boolean var4 = var0.reader().readBoolean();
            boolean var5 = var0.reader().readBoolean();
            boolean var6 = var0.reader().readBoolean();
            boolean var7 = var0.reader().readBoolean();
            boolean var8 = var0.reader().readBoolean();
            short var9 = var0.reader().readShort();
            byte var10 = var0.reader().readByte();
            int var11 = var0.reader().readInt();
            int var12 = var0.reader().readUnsignedByte();
            int var13 = var0.reader().readInt();
            short var14 = var0.reader().readShort();
            short var15 = var0.reader().readShort();
            byte var16 = var0.reader().readByte();
            byte var17 = var0.reader().readByte();
            boolean var18 = var0.reader().readBoolean();
            Mob var19 = new Mob(var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18, true);
            if (Mob.b[var19.s].c != 0) {
               if (var2 % 3 == 0) {
                  var19.dir = -1;
               } else {
                  var19.dir = 1;
               }

               var19.x1 += 10 - var2 % 20;
            }

            Auto.add_Mob(var19);
            MobTemplate var20 = Mob.b[var19.s];
            if (!AutoMenu.listquai.contains(var20) && !var19.isBoss && (var19.s != 179 && var19.s != 175 && var19.s != 202 || var19.status != 8)) {
               AutoMenu.listquai.addElement(var20);
            }

            GameScr.vMob.addElement(var19);
         }
      } catch (Exception var21) {
         var21.printStackTrace();
         System.out.println("err addMob");
      }
   }

   private static void addEffAuto(Message var0) {
      try {
         short var1 = (short)var0.reader().readUnsignedByte();
         short var2 = var0.reader().readShort();
         short var3 = var0.reader().readShort();
         byte var4 = var0.reader().readByte();
         short var5 = var0.reader().readShort();
         EffectAuto.addEffectAuto(var1, var2, var3, var4, var5, 1);
      } catch (Exception var6) {
         var6.printStackTrace();
         System.out.println("err add effAuto");
      }
   }

   private static void getDataEffAuto(Message var0) {
      try {
         short var1 = (short)var0.reader().readUnsignedByte();
         short var2 = var0.reader().readShort();
         byte[] var3 = null;
         if (var2 > 0) {
            var3 = new byte[var2];
            var0.reader().read(var3);
         }

         EffectAuto.a(var1, var3);
      } catch (Exception var4) {
         var4.printStackTrace();
         System.out.println("err add effAuto");
      }
   }

   private static void getImgEffAuto(Message var0) {
      try {
         short var1 = (short)var0.reader().readUnsignedByte();
         byte[] var2 = NinjaUtil.readByteArray_Int(var0);
         EffectAuto.reciveImage(var1, var2);
      } catch (Exception var3) {
         var3.printStackTrace();
         System.out.println("err getImgEffAuto");
      }
   }

   private static void khamngoc(Message var0) {
      try {
         byte var1 = var0.reader().readByte();
         Char.getMyChar().luong = var0.reader().readInt();
         Char.getMyChar().xu = var0.reader().readInt();
         Char.getMyChar().yen = var0.reader().readInt();
         if (var1 == 0) {
            if (GameScr.cj != null) {
               GameScr.cj = null;
            }

            if (GameScr.cb != null) {
               for (int var5 = 0; var5 < GameScr.cb.length; var5++) {
                  GameScr.cb[var5] = null;
               }
            }
         } else if (var1 == 1) {
            if (GameScr.cj != null) {
               GameScr.cj.isLock = true;
               GameScr.cj.upgrade = var0.reader().readByte();
               GameScr.fi = GameScr.ad[53];
               GameScr.fh = 0;
            }

            if (GameScr.cb != null) {
               for (int var4 = 0; var4 < GameScr.cb.length; var4++) {
                  GameScr.cb[var4] = null;
               }
            }
         } else if ((var1 == 2 || var1 == 3) && GameScr.cb != null) {
            for (int var2 = 0; var2 < GameScr.cb.length; var2++) {
               GameScr.cb[var2] = null;
            }
         }

         GameScr.gI().a = GameScr.gI().b = null;
         GameScr.gI().updateKeyBuyItemUI();
         GameCanvas.readPart();
      } catch (Exception var3) {
         var3.printStackTrace();
         System.out.println("err getImgEffAuto");
      }
   }

   private static void addEffect(Message var0) {
      try {
         Object var1;
         if (var0.reader().readByte() == 1) {
            var1 = Mob.get_Mob(var0.reader().readUnsignedByte());
         } else {
            int var2;
            if ((var2 = var0.reader().readInt()) == Char.getMyChar().idChar) {
               var1 = Char.getMyChar();
            } else {
               var1 = GameScr.findCharInMap(var2);
            }
         }

         if (var1 == null) {
            return;
         }

         short var3 = var0.reader().readShort();
         int var4 = var0.reader().readInt();
         int var5 = var0.reader().readByte();
         boolean var6 = var0.reader().readByte() != 0;
         long var7 = var4;
         int var13 = var5 * 1000;
         short var9 = var3;
         Object var10 = var1;
         var5 = 0;

         while (true) {
            if (var5 >= ((MainObject)var10).a.size()) {
               DataSkillEff var15 = new DataSkillEff(var9, var7, var13, var6);
               ((MainObject)var10).a.addElement(var15);
               return;
            }

            DataSkillEff var11;
            if ((var11 = (DataSkillEff)((MainObject)var10).a.elementAt(var5)) != null && var11.e == var9) {
               var11.q = var7 + System.currentTimeMillis();
               var11.r = var13;
               var11.setTypeEff(var7);
               break;
            }

            var5++;
         }
      } catch (Exception var12) {
         var12.printStackTrace();
      }
   }

   static int[] decodeEffPayload(byte[] var0, int var1) {
      if (var0 == null) {
         return null;
      } else {
         int[] var2;
         return (var2 = tryDecodeEff(var0, 1, var1)) != null ? var2 : tryDecodeEff(var0, 2, var1);
      }
   }

   private static int[] tryDecodeEff(byte[] var0, int var1, int var2) {
      int var3 = var1 + var2;
      if (var0.length < var3) {
         return null;
      } else {
         int var4 = var1 == 1 ? var0[0] & 255 : (short)((var0[0] & 255) << 8 | var0[1] & 255);
         if (var4 < 0) {
            return null;
         } else {
            long var5 = 0L;

            for (int var7 = 0; var7 < var2; var7++) {
               var5 = var5 << 8 | var0[var1 + var7] & 255;
            }

            var5 = var2 == 2 ? (short)var5 : (int)var5;
            return var5 >= 0L && var5 == var0.length - var3 ? new int[]{var4, var1, (int)var5} : null;
         }
      }
   }

   private static void getImgEffect(Message var0) {
      try {
         byte[] var1 = new byte[var0.reader().available()];
         var0.reader().readFully(var1);
         int[] var2;
         if ((var2 = decodeEffPayload(var1, 4)) == null) {
            if (Log.FASHION) {
               Log.fashion("cmd125/sub1 TU CHOI payload " + var1.length + " byte: khong khop id8 lan id16");
            }

            return;
         }

         short var3 = (short)var2[0];
         byte[] var4 = new byte[var2[2]];
         System.arraycopy(var1, var2[1] + 4, var4, 0, var2[2]);
         if (Log.FASHION) {
            Log.fashion(
               "cmd125/sub1 (anh) id="
                  + var3
                  + " fmt=id"
                  + var2[1] * 8
                  + " len="
                  + var2[2]
                  + " cache="
                  + (GameData.b.conskey("" + var3) != null ? "hit" : "miss")
            );
         }

         GameData.setImgIcon(var3, var4);
         ImageIcon var5;
         if ((var5 = (ImageIcon)GameData.b.conskey("" + var3)) == null) {
            var5 = new ImageIcon();
            GameData.b.put(String.valueOf((int)var3), var5);
         }

         var5.a = createImage(var4);
         if (GameMidlet.a != 1) {
            RMS.saveRMSImage("ImgEffect " + var3, var4);
            return;
         }
      } catch (Exception var6) {
         var6.printStackTrace();
         System.out.println("err getImgEffect");
      }
   }

   private static void getDataEffect(Message var0) {
      try {
         byte[] var1 = new byte[var0.reader().available()];
         var0.reader().readFully(var1);
         int[] var2;
         if ((var2 = decodeEffPayload(var1, 2)) == null) {
            if (Log.FASHION) {
               Log.fashion("cmd125/sub2 TU CHOI payload " + var1.length + " byte: khong khop id8 lan id16");
            }

            return;
         }

         short var3 = (short)var2[0];
         EffectData var4;
         boolean var5 = (var4 = (EffectData)GameData.c.conskey("" + var3)) != null;
         if (!var5) {
            var4 = new EffectData();
            GameData.c.put("" + var3, var4);
         }

         if (var2[2] > 0) {
            byte[] var6 = new byte[var2[2]];
            System.arraycopy(var1, var2[1] + 2, var6, 0, var2[2]);
            var4.a = var6;
         }

         if (Log.FASHION) {
            Log.fashion("cmd125/sub2 (data) id=" + var3 + " fmt=id" + var2[1] * 8 + " len=" + var2[2] + " cache=" + (var5 ? "hit" : "miss"));
         }
      } catch (Exception var7) {
         var7.printStackTrace();
         System.out.println("err getDataEffect ");
      }
   }

   static boolean readThoiTrang(Message var0, Char var1) {
      short[] var2 = new short[10];

      try {
         for (int var3 = 0; var3 < 10; var3++) {
            var2[var3] = var0.reader().readShort();
         }
      } catch (Exception var4) {
         if (Log.FASHION) {
            Log.fashion("thoitrang THIEU du 10 short: giu trang thai cu cho idChar=" + var1.idChar);
         }

         return false;
      }

      var1.setThoiTrang(var2);
      return true;
   }

   private static void readDataMobOld(Message var0, int var1) {
      try {
         Mob.b[var1].i = new ImageInfo[var0.reader().readByte()];

         for (int var2 = 0; var2 < Mob.b[var1].i.length; var2++) {
            Mob.b[var1].i[var2] = new ImageInfo();
            var0.reader().readByte();
            Mob.b[var1].i[var2].a = var0.reader().readUnsignedByte();
            Mob.b[var1].i[var2].b = var0.reader().readUnsignedByte();
            Mob.b[var1].i[var2].c = var0.reader().readUnsignedByte();
            Mob.b[var1].i[var2].d = var0.reader().readUnsignedByte();
         }

         Mob.b[var1].j = new Frame[var0.reader().readShort()];

         for (int var6 = 0; var6 < Mob.b[var1].j.length; var6++) {
            Mob.b[var1].j[var6] = new Frame();
            byte var3 = var0.reader().readByte();
            Mob.b[var1].j[var6].a = new short[var3];
            Mob.b[var1].j[var6].b = new short[var3];
            Mob.b[var1].j[var6].c = new byte[var3];

            for (int var4 = 0; var4 < var3; var4++) {
               Mob.b[var1].j[var6].a[var4] = var0.reader().readShort();
               Mob.b[var1].j[var6].b[var4] = var0.reader().readShort();
               Mob.b[var1].j[var6].c[var4] = var0.reader().readByte();
            }
         }

         short var8 = var0.reader().readShort();

         for (int var7 = 0; var7 < var8; var7++) {
            var0.reader().readShort();
         }
      } catch (Exception var5) {
      }
   }

   private static void readDataMobNew(Message var0, int var1) {
      try {
         boolean var2 = false;
         Mob.b[var1].i = new ImageInfo[var0.reader().readByte()];

         for (int var3 = 0; var3 < Mob.b[var1].i.length; var3++) {
            Mob.b[var1].i[var3] = new ImageInfo();
            var0.reader().readByte();
            Mob.b[var1].i[var3].a = var0.reader().readUnsignedByte();
            Mob.b[var1].i[var3].b = var0.reader().readUnsignedByte();
            Mob.b[var1].i[var3].c = var0.reader().readUnsignedByte();
            Mob.b[var1].i[var3].d = var0.reader().readUnsignedByte();
         }

         Mob.b[var1].j = new Frame[var0.reader().readShort()];

         for (int var10 = 0; var10 < Mob.b[var1].j.length; var10++) {
            Mob.b[var1].j[var10] = new Frame();
            byte var4 = var0.reader().readByte();
            Mob.b[var1].j[var10].a = new short[var4];
            Mob.b[var1].j[var10].b = new short[var4];
            Mob.b[var1].j[var10].c = new byte[var4];
            Mob.b[var1].j[var10].d = new byte[var4];
            Mob.b[var1].j[var10].e = new byte[var4];

            for (int var5 = 0; var5 < var4; var5++) {
               Mob.b[var1].j[var10].a[var5] = var0.reader().readShort();
               Mob.b[var1].j[var10].b[var5] = var0.reader().readShort();
               Mob.b[var1].j[var10].c[var5] = var0.reader().readByte();
               Mob.b[var1].j[var10].d[var5] = var0.reader().readByte();
               Mob.b[var1].j[var10].e[var5] = var0.reader().readByte();
            }
         }

         short var6 = (short)var0.reader().readUnsignedByte();
         Mob.b[var1].n = new byte[var6];

         for (int var11 = 0; var11 < var6; var11++) {
            Mob.b[var1].n[var11] = (byte)var0.reader().readShort();
         }

         var0.reader().readByte();

         for (int var12 = 0; var12 < 4; var12++) {
            if (var12 != 2) {
               byte var7 = var0.reader().readByte();
               Mob.b[var1].m[var12] = new byte[var7];

               for (int var14 = 0; var14 < var7; var14++) {
                  Mob.b[var1].m[var12][var14] = var0.reader().readByte();
               }
            }
         }

         try {
            Mob.b[var1].o[0] = (byte)(Mob.b[var1].m[0].length - 7);
            Mob.b[var1].o[1] = (byte)(Mob.b[var1].m[1].length - 7);
            Mob.b[var1].o[2] = (byte)(Mob.b[var1].m[3].length - 7);
            Mob.b[var1].o[3] = (byte)(Mob.b[var1].m[3].length - 7);
         } catch (Exception var8) {
            new StringBuffer("loi read data mod ").append(var8.toString()).toString();
         }

         for (int var13 = 0; var13 < 3; var13++) {
            Mob.b[var1].o[var13] = var0.reader().readByte();
         }

         Mob.b[var1].o[3] = Mob.b[var1].o[2];
      } catch (Exception var9) {
         new StringBuffer("loi ham read data new mob ").append(var1).append(" ").append(var9.toString()).toString();
      }
   }

   public static String fix_vip(String var0) {
      String var1 = new String(new byte[]{91, 86, 73, 80, 93});
      String var2 = new String(new byte[]{91, 86, 95, 86, 73, 80, 93});
      String var3 = new String(new byte[]{91, 83, 95, 86, 73, 80, 93});
      if (var0.indexOf(var1) >= 0) {
         var0 = var0.substring(var0.indexOf(var1) + var1.length());
      } else if (var0.indexOf(var2) >= 0) {
         var0 = var0.substring(var0.indexOf(var2) + var2.length());
      } else if (var0.indexOf(var3) >= 0) {
         var0 = var0.substring(var0.indexOf(var3) + var3.length());
      }

      return var0;
   }
}
