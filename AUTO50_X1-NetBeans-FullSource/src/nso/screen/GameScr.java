package nso.screen;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.app.GameCanvas;
import nso.app.Timer;
import nso.auto.Auto;
import nso.auto.AutoMenu;
import nso.auto.AutoNv;
import nso.auto.AutoNv10;
import nso.auto.AutoNv20;
import nso.auto.AutoSignal;
import nso.auto.AutoUtil;
import nso.auto.Code;
import nso.auto.KichYen;
import nso.auto.MobCounter;
import nso.auto.UpStats;
import nso.auto.menu_pkam;
import nso.chat.ChatManager;
import nso.chat.ChatPopup;
import nso.chat.ChatTab;
import nso.chat.ChatTextField;
import nso.effect.Arrowpaint;
import nso.effect.Effect;
import nso.effect.Effect2;
import nso.effect.EffectAuto;
import nso.effect.EffectCharPaint;
import nso.effect.EffectInfoPaint;
import nso.effect.ServerEffect;
import nso.effect.SkillInfoPaint;
import nso.effect.SkillPaint;
import nso.graphics.Paint;
import nso.graphics.Part;
import nso.graphics.PartImage;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.model.CharPartInfo;
import nso.model.Clan_ThanThu;
import nso.model.DunItem;
import nso.model.Friend;
import nso.model.Item;
import nso.model.ItemOption;
import nso.model.ItemStands;
import nso.model.ItemTemplate;
import nso.model.ItemTemplates;
import nso.model.ItemTree;
import nso.model.Member;
import nso.model.MobAttack;
import nso.model.MobSoul;
import nso.model.MovePoint;
import nso.model.NClass;
import nso.model.Party;
import nso.model.Ranked;
import nso.model.Skill;
import nso.model.SkillOption;
import nso.model.TaskOrder;
import nso.model.Waypoint;
import nso.model.template.ItemOptionTemplate;
import nso.model.template.MobTemplate;
import nso.model.template.SkillOptionTemplate;
import nso.model.template.SkillTemplate;
import nso.net.Message;
import nso.net.Relogin;
import nso.net.Session_ME;
import nso.persistence.RMS;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.ui.Command1;
import nso.ui.IActionListener;
import nso.ui.Info;
import nso.ui.InfoDlg;
import nso.ui.InfoMe;
import nso.ui.Scroll;
import nso.ui.ScrollResult;
import nso.ui.TField;
import nso.ui.TimecountDown;
import nso.ui.mScreen;
import nso.util.MyVector;
import nso.util.NinjaUtil;
import nso.util.Res;
import nso.world.BuNhin;
import nso.world.EggMonters;
import nso.world.ItemMap;
import nso.world.Lanterns;
import nso.world.Mob;
import nso.world.Npc;
import nso.world.StaticObj;
import nso.world.TileMap;

public final class GameScr extends mScreen implements IActionListener {
   public static GameScr instance;
   public static int i;
   public static int j;
   public static int k;
   private static int fq;
   private static int fr;
   public static int l;
   public static int m;
   public static int n;
   public static int o;
   public static int p;
   public static int q;
   private static int ft;
   private static int fu;
   private static int fv;
   private static int fw;
   public static int r;
   public static int s;
   private static int fx;
   private static int fy;
   public static int gssx;
   public static int gssy;
   public static int gssxe;
   public static int gssye;
   public static MyVector x = new MyVector();
   private Command1 fz;
   private Command1 ga;
   private Command1 gb;
   private Command1 gc;
   private Command1 gd;
   private Command1 ge;
   private Command1 gf;
   private Command1 gg;
   public static int hpPotion;
   public static int mpPotion;
   public static SkillPaint[] aa;
   public static Arrowpaint[] ab;
   public static Part[] ac;
   public static EffectCharPaint[] ad;
   private int gh = 0;
   private boolean gi = false;
   public static MyVector vMobSoul = new MyVector();
   public static MyVector vClan = new MyVector();
   public static MyVector vParty = new MyVector();
   public static MyVector vPtMap = new MyVector();
   public static MyVector vFriend = new MyVector();
   public static MyVector vList = new MyVector();
   public static MyVector vFriendWait = new MyVector();
   public static MyVector vEnemies = new MyVector();
   public static MyVector vCharInMap = new MyVector();
   public static MyVector vItemMap = new MyVector();
   public static MyVector vMobAttack = new MyVector();
   public static MyVector vMob = new MyVector();
   public static MyVector vNpc = new MyVector();
   public static MyVector vBuNhin = new MyVector();
   private static MyVector vLanterns = new MyVector();
   public static NClass[] nClasss;
   private static int indexSize = 28;
   private static int indexTitle = 0;
   public static int indexSelect = 0;
   public static int av = -1;
   private static int gm;
   public static int aw = 0;
   public static int ax = -1;
   private Item gn;
   public static ItemOptionTemplate[] ay;
   public static SkillOptionTemplate[] az;
   private static Scroll go = new Scroll();
   public static Scroll ba = new Scroll();
   public static Item[] bb;
   public static Item[] bc;
   public static Item[] bd;
   public static Item[] be;
   public static Item[] bf;
   public static Item[] bg;
   public static Item[] bh;
   public static Item[] bi;
   public static Item[] bj;
   public static Item[] bk;
   public static Item[] bl;
   public static Item[] bm;
   public static Item[] bn;
   public static Item[] bo;
   public static Item[] bp;
   public static Item[] bq;
   public static Item[] br;
   public static Item[] bs;
   public static Item[] bt;
   public static Item[] bu;
   public static Item[] bv;
   public static Item[] bw;
   public static Item[] bx;
   public static Item[] by;
   public static Item[] bz;
   public static Item[] ca;
   public static Item[] cb;
   public static Item[] cc;
   public static Item[] cd;
   public static Item[] ce;
   public static ItemStands[] cf;
   public static short[] cg;
   public int ch;
   public static Item ci;
   public static Item cj;
   public static Item ck;
   private static boolean gp;
   private static boolean gq;
   private static boolean gr = false;
   private static boolean gs = false;
   public static boolean cl = true;
   private static boolean gt;
   public static boolean cm = false;
   private static boolean gu = false;
   public static boolean cn = false;
   public static boolean co = false;
   private static boolean gv = false;
   private static boolean gw = false;
   private static boolean gx = false;
   public static boolean cp = false;
   private static boolean gy = false;
   private static boolean gz = false;
   public static boolean cq = false;
   private static boolean ha = false;
   public static boolean cr = false;
   private static boolean hb = false;
   private static boolean hc = false;
   private static boolean hd = false;
   private static boolean he = false;
   private static boolean hf = false;
   private static boolean hg = false;
   private static boolean hh = false;
   private static boolean hi = false;
   private static boolean hj = false;
   private static boolean hk = false;
   private static boolean hl = false;
   private static boolean hm = false;
   private static boolean hn = false;
   private static boolean ho = false;
   private static boolean hp = false;
   private static boolean hq = false;
   private static boolean hr = false;
   private static boolean hs = false;
   private static boolean ht = false;
   private static boolean hu = false;
   private static boolean hv = false;
   private static boolean hw = false;
   private static boolean hx = false;
   private static boolean hy = false;
   private static boolean hz = false;
   private static boolean ia = false;
   private static boolean ib = false;
   private static boolean ic = false;
   public static boolean cs = false;
   private static boolean id = false;
   public static boolean ct = false;
   public static boolean cu = false;
   private static boolean ie = false;
   private static boolean ifa = false;
   private static boolean ig = false;
   private static boolean ih = false;
   private static boolean ii;
   private static boolean ij;
   private static boolean ik;
   private static boolean il;
   private static boolean im;
   private static boolean in;
   private static boolean io;
   private static boolean ip = false;
   private static boolean iq = false;
   private static boolean ir = false;
   public static Char currentCharViewInfo;
   public static long[] exps;
   public static int[] cx;
   public static int[] cy;
   public static int[] cz;
   public static int[] da;
   public static int[] db;
   public static int[] dc;
   public static int[] dd;
   public static int[] de;
   public static int[] df;
   public static int[] dg;
   private static int[] is = new int[]{0, 5000, 40000, 135000, 320000, 625000, 1080000, 1715000, 2560000, 3645000, 5000000};
   private int it = 6;
   public int[] iu;
   private int[] iv;
   public int dh = 0;
   public int di = 0;
   public int dj = 0;
   public int dk = 0;
   public int dl = 0;
   private int iw = 0;
   private int ix = 0;
   private int iy = 0;
   private int iz = -1;
   public int dm = -1;
   public int dn = -1;
   private boolean ja;
   public static byte[][] doa;
   public static int fiNpc25 = 1;
   public static byte[][] dp;
   private MyVector jb;
   private String jc;
   private TField jd = null;
   public static byte dq;
   public static byte dr;
   public static byte ds;
   public static byte dt;
   public static byte du;
   public static byte dv;
   public static byte dw;
   public static byte dx;
   private static Image je;
   private static Image jf;
   private static Image jg;
   private static Image jh;
   private static Image ji;
   private static Image jj;
   private static Image jk;
   private static Image jl;
   private static Image jm;
   private static Image jn;
   private static Image jo;
   private static Image jp;
   private static Image jq;
   private static Image jr;
   public static Image dy = GameCanvas.loadImage("/hd/tf.png");
   public static Image dz;
   public static Image ea;
   public static Image eb;
   private static Image js = GameCanvas.loadImage("/u/select.png");
   public static Image ec;
   public static Image ed;
   public String ee = "";
   public String ef = "";
   public int eg;
   public int eh;
   private static byte jt = 0;
   public static byte ei = 0;
   private int[] ju = new int[2];
   private int[] jv = new int[2];
   private int[] jw;
   private int[] jx;
   public long ej;
   public String[] ek = new String[]{"10000", "20000", "30000", "50000", "100000", "200000", "500000", "1000000", "5000000"};
   public int el;
   public int em;
   public String[] en;
   public static MyVector eo = new MyVector();
   public static MyVector ep = new MyVector();
   public static MyVector eq = new MyVector();
   public static Image er = GameCanvas.loadImage("/trung1.png");
   public static Image es = GameCanvas.loadImage("/eff/g132.png");
   public static Image et = GameCanvas.loadImage("/eff/g10.png");
   public static Image eu = GameCanvas.loadImage("/eff/g6.png");
   public static Image ev = GameCanvas.loadImage("/eff/g99.png");
   public static Image ew = GameCanvas.loadImage("/eff/g9.png");
   public static boolean ex = false;
   public static boolean ey = false;
   private static Skill[] jy;
   private static Skill[] jz;
   private Command1 ka;
   private Command1 kb;
   private Command1 kc;
   private Command1 kd;
   private Command1 ke;
   private Command1 kf;
   private static byte kg;
   public static int ez;
   public static int fa;
   private long kh;
   public static int fb;
   public boolean fc = false;
   private int ki = 0;
   private int kj = -1;
   private long kk;
   private int kl = 0;
   private static int km;
   private static int kn;
   private static int ko;
   private static int kp;
   private static int kq;
   private static int kr;
   private static int ks;
   private static int kt;
   private static int ku;
   private static int kv;
   private static int kw;
   private static int kx;
   private static int ky;
   private static int kz;
   private static int la;
   private static int lb;
   private static int lc;
   private static int ld;
   private static int[] le;
   private static int[] lf;
   private static int lg;
   private static int lh;
   private static int li;
   private static String[] lj;
   private static int[] lk;
   private static int[] ll;
   private static int[] lm;
   private static int[] ln;
   private static int[] lo;
   private static int[] lp;
   private static int[] lq;
   private static int[] lr;
   private static int[] ls;
   private static int[] lt;
   private static int[] lu;
   private static Image[] lv;
   private static int lx;
   private static int ly;
   private static int lz;
   private static int ma;
   private static int mb;
   private static int mc;
   private static int md;
   private static int websiteColorTick;
   private static int me;
   private static int mf;
   private static int mg;
   private static int mh;
   private static Image[] mi;
   public static int fd;
   public static int fe;
   private static int mj;
   private int ml;
   private String[] mm;
   private String[] mn;
   private int mo;
   private Command1 mp;
   private Command1 mq;
   private Command1 mr;
   private Command1 ms;
   private Command1 mt;
   private Command1 mu;
   private Command1 mv;
   private Command1 mw;
   private Command1 mx;
   private Command1 my;
   private Command1 mz;
   private Command1 na;
   private Command1 nb;
   private Command1 nc;
   private Command1 nd;
   public Command1 ne;
   private Command1 nf;
   private Command1 ng;
   private Command1 nh;
   private Command1 ni;
   private Command1 nj;
   private Command1 nk;
   private Command1 nl;
   private Command1 nm;
   private Command1 nn;
   private Command1 no;
   private Command1 np;
   private Command1 nq;
   private Command1 nr;
   private Command1 ns;
   private Command1 nt;
   private Command1 nu;
   private Command1 nv;
   private Command1 nw;
   private Command1 nx;
   private Command1 ny;
   private Command1 nz;
   private Command1 oa;
   private String ob;
   private String oc;
   private static int od;
   private static int oe;
   public static int ff;
   public static int fg;
   private static int of;
   private static int og;
   private static int oh;
   private static int oi;
   private static int oj;
   private static int ok;
   private int ol;
   private int[] om;
   private int[][] on;
   private int[] oo;
   private static String op;
   public static int fh;
   public static EffectCharPaint fi;
   private static int oq;
   private static int or;
   private static int os;
   private static int ot;
   public Command1 fj;
   private Command1 ou;
   private Command1 ov;
   private Command1 ow;
   private Command1 ox;
   private Command1 oy;
   private Command1 oz;
   private Command1 pa;
   public static String fk;
   public static String fl;
   private int pb;
   private int pc;
   private String pd;
   private long pe;
   private static long pf;
   private static int pg;
   private static int[] ph;
   private static int[] pi;
   public static int fm;
   public static int fn;
   public static int fo;
   private short pk;
   private short pl;
   private short pm;
   private String pn;
   private String po;
   private String pp;
   private String pq;
   private String pr;
   private long ps;
   private boolean pt;
   public static byte fp;
   private mFont pu;
   private byte[] pv;
   private byte pw;
   private MyVector px;
   private int py;
   private int pz;
   private int qa;
   private int qb;
   private int qc;
   private int qd;
   private int qe;
   private int qf;
   private int qg;
   private int qh;
   private int qi;
   private int qj;
   private int qk;
   private int ql;
   private int qm;
   private int qn;
   private String qo;
   private int[] qp;
   private int[] qq;
   private int qr;
   private int[][] qs;
   private static int qt;
   public static boolean tilemap_fi = true;
   public static int phong_tilemap = 1;

   private static String formatDot(long var0) {
      if (var0 < 0L) {
         return "-" + formatDot(-var0);
      } else {
         String var2 = String.valueOf(var0);
         if (var2.length() <= 3) {
            return var2;
         } else {
            StringBuffer var3 = new StringBuffer();
            int var4 = var2.length() % 3;
            if (var4 > 0) {
               var3.append(var2.substring(0, var4));
            }

            for (int var5 = var4; var5 < var2.length(); var5 += 3) {
               if (var3.length() > 0) {
                  var3.append('.');
               }

               var3.append(var2.substring(var5, var5 + 3));
            }

            return var3.toString();
         }
      }
   }

   private static String pad2(int var0) {
      return var0 < 10 ? "0" + var0 : String.valueOf(var0);
   }

   private static String formatShort(long var0) {
      if (var0 < 0L) {
         return "-" + formatShort(-var0);
      } else if (var0 >= 1000000L) {
         long var2 = var0 / 1000000L;
         long var4 = var0 % 1000000L / 1000L;
         if (var4 <= 0L) {
            return var2 + "tr";
         } else {
            String var6 = var4 < 10L ? "00" + var4 : (var4 < 100L ? "0" + var4 : String.valueOf(var4));
            return var2 + "tr" + var6 + "k";
         }
      } else {
         return var0 >= 1000L ? var0 / 1000L + "k" : String.valueOf(var0);
      }
   }

   private static String formatTime(int var0) {
      if (var0 < 60) {
         return var0 + "s";
      } else if (var0 < 3600) {
         return var0 / 60 + "p";
      } else {
         int var1 = var0 / 3600;
         if (var1 < 24) {
            int var3 = var0 % 3600 / 60;
            return var3 > 0 ? var1 + "h" + var3 + "p" : var1 + "h";
         } else {
            int var2 = var1 % 24;
            return var2 > 0 ? var1 / 24 + "d" + var2 + "h" : var1 / 24 + "d";
         }
      }
   }

   public static Skill getFightSkillShortcut(int var0) {
      return jz != null && var0 >= 0 && var0 < jz.length ? jz[var0] : null;
   }

   public static long getMaxExp(int var0) {
      long var1 = 0L;

      for (int var3 = 0; var3 <= var0; var3++) {
         var1 += exps[var3];
      }

      return var1;
   }

   public static void resetAllvector() {
      vCharInMap.removeAllElements();
      vItemMap.removeAllElements();
      vMobSoul.removeAllElements();
      Effect2.a.removeAllElements();
      Effect2.d.removeAllElements();
      Effect2.c.removeAllElements();
      vMobAttack.removeAllElements();
      vMob.removeAllElements();
      vNpc.removeAllElements();
      vBuNhin.removeAllElements();
      Char.getMyChar().ef.removeAllElements();
   }

   public static void loadSkillShortcut() {
      Service.gI().loadRMS("KSkill");
      Service.gI().loadRMS("OSkill");
      Service.gI().loadRMS("CSkill");
   }

   public static void loadSkillShortcutNhanban() {
      Service.gI().loadRMS("KSkill");
      Service.gI().loadRMS("OSkill");
      Service.gI().loadRMS("CSkill");
   }

   public final void onOSkill(byte[] var1) {
      jz = new Skill[5];
      if (var1 == null) {
         for (int var2 = 0; var2 < jz.length && var2 < Char.getMyChar().vSkillFight.size(); var2++) {
            Skill var3 = (Skill)Char.getMyChar().vSkillFight.elementAt(var2);
            jz[var2] = var3;
         }

         saveOnScreenSkillToRMS();
      } else {
         for (int var5 = 0; var5 < var1.length; var5++) {
            for (int var6 = 0; var6 < Char.getMyChar().vSkillFight.size(); var6++) {
               Skill var4;
               if ((var4 = (Skill)Char.getMyChar().vSkillFight.elementAt(var6)).template.id == var1[var5]) {
                  jz[var5] = var4;
                  break;
               }
            }
         }
      }
   }

   public final void onKSkill(byte[] var1) {
      jy = new Skill[3];
      if (var1 == null) {
         for (int var2 = 0; var2 < jy.length && var2 < Char.getMyChar().vSkillFight.size(); var2++) {
            Skill var3 = (Skill)Char.getMyChar().vSkillFight.elementAt(var2);
            jy[var2] = var3;
         }

         saveKeySkillToRMS();
      } else {
         for (int var5 = 0; var5 < var1.length; var5++) {
            for (int var6 = 0; var6 < Char.getMyChar().vSkillFight.size(); var6++) {
               Skill var4;
               if ((var4 = (Skill)Char.getMyChar().vSkillFight.elementAt(var6)).template.id == var1[var5]) {
                  jy[var5] = var4;
                  break;
               }
            }
         }
      }
   }

   public final void onCSkill(byte[] var1) {
      if (var1 != null && var1.length != 0) {
         for (int var2 = 0; var2 < Char.getMyChar().vSkillFight.size(); var2++) {
            Skill var3;
            if ((var3 = (Skill)Char.getMyChar().vSkillFight.elementAt(var2)).template.id == var1[0]) {
               Char.getMyChar().myskill = var3;
               Char.getMyChar().fk = var3;
               break;
            }
         }
      } else if (Char.getMyChar().vSkillFight.size() > 0) {
         Char.getMyChar().myskill = (Skill)Char.getMyChar().vSkillFight.elementAt(0);
      }

      if (Char.getMyChar().myskill != null) {
         Service.gI().selectSkill(Char.getMyChar().myskill.template.id);
         Char.getMyChar();
      }
   }

   private static void doSetOnScreenSkill(SkillTemplate var0) {
      Skill var1 = Char.getMyChar().getSkill(var0);
      MyVector var2 = new MyVector();

      for (int var3 = 0; var3 < 5; var3++) {
         boolean var4 = false;
         if (jz[var3] == null) {
            var4 = true;
         }

         Object[] var5;
         (var5 = new Object[2])[0] = var1;
         var5[1] = String.valueOf(var3);
         var2.addElement(new Command1(TextGame.fc + " " + (var3 + 1), 11120, var5));
         if (var4) {
            break;
         }
      }

      GameCanvas.af.startAt(var2);
   }

   private static void doSetKeySkill(SkillTemplate var0) {
      Skill var1 = Char.getMyChar().getSkill(var0);
      String[] var2 = TField.h ? TextGame.fd : TextGame.fe;
      MyVector var3 = new MyVector();

      for (int var4 = 0; var4 < 3; var4++) {
         Object[] var5;
         (var5 = new Object[2])[0] = var1;
         var5[1] = String.valueOf(var4);
         var3.addElement(new Command1(var2[var4], 11121, var5));
      }

      GameCanvas.af.startAt(var3);
   }

   private static void saveOnScreenSkillToRMS() {
      byte[] var0 = new byte[jz.length];

      for (int var1 = 0; var1 < jz.length; var1++) {
         if (jz[var1] == null) {
            var0[var1] = -1;
         } else {
            var0[var1] = jz[var1].template.id;
         }
      }

      if (Char.getMyChar().isHumanz()) {
         Service.gI().saveRms("OSkill", var0, (byte)0);
      } else {
         Service.gI().saveRms("OSkill", var0, (byte)1);
      }
   }

   private static void saveKeySkillToRMS() {
      byte[] var0 = new byte[jy.length];

      for (int var1 = 0; var1 < jy.length; var1++) {
         if (jy[var1] == null) {
            var0[var1] = -1;
         } else {
            var0[var1] = jy[var1].template.id;
         }
      }

      if (Char.getMyChar().isHumanz()) {
         Service.gI().saveRms("KSkill", var0, (byte)0);
      } else {
         Service.gI().saveRms("KSkill", var0, (byte)1);
      }
   }

   public final void addSkillShortcut(Skill var1) {
      if (var1.template.type != 0) {
         for (int var2 = 0; var2 < jz.length; var2++) {
            if (jz[var2] == null) {
               jz[var2] = var1;
               break;
            }
         }

         for (int var3 = 0; var3 < jy.length; var3++) {
            if (jy[var3] == null) {
               jy[var3] = var1;
               break;
            }
         }

         if (Char.getMyChar().myskill == null) {
            Char.getMyChar().myskill = var1;
            if (Code.mode instanceof AutoNv20) {
               Auto.my_skill = var1;
            }
         }

         saveKeySkillToRMS();
         saveOnScreenSkillToRMS();
      }
   }

   public static boolean loadIndexServer() {
      for (int var0 = Char.getMyChar().arrItemBag.length - 1; var0 >= 0; var0--) {
         if (Char.getMyChar().arrItemBag[var0] == null) {
            return false;
         }
      }

      return true;
   }

   public static void createConfirm(String[] var0, Npc var1) {
      MyVector var2 = new MyVector();

      for (int var3 = 0; var3 < var0.length; var3++) {
         var2.addElement(new Command1(var0[var3], 11057, var1));
      }

      GameCanvas.af.startAt(var2);
   }

   public void doBag() {
      currentCharViewInfo = Char.getMyChar();
      aw = 0;
      this.doMiniMenuInforMe();
   }

   private void doskill() {
      currentCharViewInfo = Char.getMyChar();
      aw = 1;
      this.doMiniMenuInforMe();
   }

   private void doTiemnangMe() {
      currentCharViewInfo = Char.getMyChar();
      aw = 2;
      this.doMiniMenuInforMe();
   }

   private void doInfo() {
      currentCharViewInfo = Char.getMyChar();
      aw = 3;
      this.doMiniMenuInforMe();
   }

   private void doTrangbi() {
      currentCharViewInfo = Char.getMyChar();
      aw = 4;
      this.doMiniMenuInforMe();
   }

   private void doThucuoi() {
      currentCharViewInfo = Char.getMyChar();
      aw = 5;
      this.doMiniMenuInforMe();
   }

   private void doBiJuu() {
      currentCharViewInfo = Char.getMyChar();
      aw = 6;
      qt = 0;
      this.doMiniMenuInforMe();
   }

   private void doBiJuu_Point() {
      currentCharViewInfo = Char.getMyChar();
      aw = 6;
      qt = 1;
      this.doMiniMenuInforMe();
   }

   private void doBiJuu_Skill() {
      currentCharViewInfo = Char.getMyChar();
      aw = 6;
      qt = 2;
      this.doMiniMenuInforMe();
   }

   public static void readPart() {
      DataInputStream var0 = null;

      try {
         short var1;
         ac = new Part[var1 = (var0 = new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("nj_part")))).readShort()];

         for (int var2 = 0; var2 < var1; var2++) {
            byte var3 = var0.readByte();
            ac[var2] = new Part(var3);

            for (int var14 = 0; var14 < ac[var2].a.length; var14++) {
               ac[var2].a[var14] = new PartImage();
               ac[var2].a[var14].a = var0.readShort();
               ac[var2].a[var14].b = var0.readByte();
               ac[var2].a[var14].c = var0.readByte();
            }
         }
      } catch (Exception var12) {
         var12.printStackTrace();
      } finally {
         try {
            var0.close();
         } catch (IOException var11) {
            var11.printStackTrace();
         }
      }
   }

   public static void readEfect() {
      DataInputStream var0 = null;

      try {
         short var1;
         ad = new EffectCharPaint[var1 = (var0 = new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("nj_effect")))).readShort()];

         for (int var2 = 0; var2 < var1; var2++) {
            ad[var2] = new EffectCharPaint();
            ad[var2].a = var0.readShort();
            ad[var2].b = new EffectInfoPaint[var0.readByte()];

            for (int var3 = 0; var3 < ad[var2].b.length; var3++) {
               ad[var2].b[var3] = new EffectInfoPaint();
               ad[var2].b[var3].c = var0.readShort();
               ad[var2].b[var3].a = var0.readByte();
               ad[var2].b[var3].b = var0.readByte();
            }
         }
      } catch (Exception var12) {
         var12.printStackTrace();
      } finally {
         try {
            var0.close();
         } catch (IOException var11) {
            var11.printStackTrace();
         }
      }
   }

   public static void readArrow() {
      DataInputStream var0 = null;

      try {
         short var1;
         ab = new Arrowpaint[var1 = (var0 = new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("nj_arrow")))).readShort()];

         for (int var2 = 0; var2 < var1; var2++) {
            ab[var2] = new Arrowpaint();
            var0.readShort();
            ab[var2].a[0] = var0.readShort();
            ab[var2].a[1] = var0.readShort();
            ab[var2].a[2] = var0.readShort();
         }
      } catch (Exception var11) {
         var11.printStackTrace();
      } finally {
         try {
            var0.close();
         } catch (IOException var10) {
            var10.printStackTrace();
         }
      }
   }

   public static void readSkill() {
      DataInputStream var0 = null;

      try {
         short var1 = (var0 = new DataInputStream(new ByteArrayInputStream(RMS.loadRMS("nj_skill")))).readShort();
         int var2 = 0;

         for (int var3 = 0; var3 < nClasss.length; var3++) {
            var2 += nClasss[var3].c.length;
         }

         aa = new SkillPaint[var2];

         for (int var16 = 0; var16 < var1; var16++) {
            short var4 = var0.readShort();
            aa[var4] = new SkillPaint();
            aa[var4].a = var0.readShort();
            var0.readByte();
            aa[var4].b = new SkillInfoPaint[var0.readByte()];

            for (int var5 = 0; var5 < aa[var4].b.length; var5++) {
               aa[var4].b[var5] = new SkillInfoPaint();
               aa[var4].b[var5].a = var0.readByte();
               aa[var4].b[var5].b = var0.readShort();
               aa[var4].b[var5].c = var0.readShort();
               aa[var4].b[var5].d = var0.readShort();
               aa[var4].b[var5].e = var0.readShort();
               aa[var4].b[var5].f = var0.readShort();
               aa[var4].b[var5].g = var0.readShort();
               aa[var4].b[var5].h = var0.readShort();
               aa[var4].b[var5].i = var0.readShort();
               aa[var4].b[var5].j = var0.readShort();
               aa[var4].b[var5].k = var0.readShort();
               aa[var4].b[var5].l = var0.readShort();
               aa[var4].b[var5].m = var0.readShort();
            }

            aa[var4].c = new SkillInfoPaint[var0.readByte()];

            for (int var17 = 0; var17 < aa[var4].c.length; var17++) {
               aa[var4].c[var17] = new SkillInfoPaint();
               aa[var4].c[var17].a = var0.readByte();
               aa[var4].c[var17].b = var0.readShort();
               aa[var4].c[var17].c = var0.readShort();
               aa[var4].c[var17].d = var0.readShort();
               aa[var4].c[var17].e = var0.readShort();
               aa[var4].c[var17].f = var0.readShort();
               aa[var4].c[var17].g = var0.readShort();
               aa[var4].c[var17].h = var0.readShort();
               aa[var4].c[var17].i = var0.readShort();
               aa[var4].c[var17].j = var0.readShort();
               aa[var4].c[var17].k = var0.readShort();
               aa[var4].c[var17].l = var0.readShort();
               aa[var4].c[var17].m = var0.readShort();
            }
         }
      } catch (Exception var14) {
         var14.printStackTrace();
      } finally {
         try {
            var0.close();
         } catch (IOException var13) {
            var13.printStackTrace();
         }
      }
   }

   public static void setLevel_Exp(long var0, boolean var2) {
      long var3 = var0;
      boolean var5 = false;

      int var6;
      for (var6 = 0; var6 < exps.length && var3 >= exps[var6]; var6++) {
         var3 -= exps[var6];
      }

      long[] var7 = new long[]{var6, var3};
      Char.getMyChar().cLevel = (int)var7[0];
      Char.getMyChar().ae = var7[1];
   }

   public static GameScr gI() {
      if (instance == null) {
         instance = new GameScr();
      }

      return instance;
   }

   public static void clearGameScr() {
      instance = null;
      cd = null;
      cc = null;
      cb = null;
      ca = null;
      bz = null;
      cj = null;
      ci = null;
   }

   public final void loadLevelImage() {
      if (lv == null) {
         lv = new Image[3];

         for (int var1 = 0; var1 < 3; var1++) {
            lv[var1] = GameCanvas.loadImage("/e/sp" + var1 + ".png");
         }
      }

      lq = new int[2];
      lr = new int[2];
      ls = new int[2];
      lt = new int[2];
      lu = new int[2];
      ls[0] = ls[1] = -1;
      this.loadCmdBar();
      Res.init();
   }

   public GameScr() {
      int[] var10000 = new int[]{0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1};
      this.ml = 0;
      this.mm = null;
      this.mn = null;
      this.mo = 0;
      this.ol = 0;
      this.om = new int[]{0, 0, 0, 0, 600841, 600841, 667658, 667658, 3346944, 3346688, 4199680, 5052928, 3276851, 3932211, 4587571, 5046280, 6684682, 3359744};
      this.on = new int[][]{
         {18687, 16869, 15052, 13235, 11161, 9344},
         {45824, 39168, 32768, 26112, 19712, 13056},
         {16744192, 15037184, 13395456, 11753728, 10046464, 8404992},
         {13500671, 12058853, 10682572, 9371827, 7995545, 6684800},
         {16711705, 15007767, 13369364, 11730962, 10027023, 8388621}
      };
      this.oo = new int[]{2, 1, 1, 1, 1, 1};
      this.fj = new Command1(TextGame.ne[0], 11038);
      this.pb = 30;
      this.pc = 0;
      this.pd = "";
      this.pu = mFont.d;
      this.pv = new byte[]{-1, -1, -1, -1, -1, -1};
      this.pw = 0;
      this.px = new MyVector();
      this.qo = "";
      this.qs = new int[][]{
         new int[2], {200, 10}, {500, 20}, {1000, 50}, {2000, 100}, {5000, 200}, {10000, 500}, {20000, 1000}, {50000, 2000}, {100000, 5000}, {100000, 10000}
      };
      if (GameCanvas.aa == 128 || GameCanvas.ab <= 208) {
         indexSize = 20;
      }

      this.ke = new Command1(TextGame.gz, 5043);
      this.kf = new Command1(TextGame.gz, 5053);
      this.kd = new Command1(TextGame.dc, 11002);
      this.kc = new Command1(TextGame.gz, 11003);
      this.oa = new Command1(GameCanvas.g ? TextGame.ax : "", 11004);
      this.nz = new Command1(TextGame.bs, 11005);
      this.kb = new Command1(TextGame.gz, 11006);
      this.ny = new Command1(GameCanvas.g ? TextGame.ax : "", 11007);
      this.nx = new Command1(TextGame.bs, 11008);
      this.nw = new Command1(GameCanvas.g ? TextGame.ax : "", 11009);
      this.nv = new Command1(TextGame.bs, 11010);
      this.nu = new Command1(GameCanvas.g ? TextGame.ax : "", 11011);
      this.nt = new Command1(TextGame.bs, 11012);
      this.ns = new Command1(GameCanvas.g ? TextGame.ax : "", 11013);
      this.nr = new Command1(TextGame.bs, 11014);
      this.nq = new Command1(GameCanvas.g ? TextGame.ax : "", 11015);
      this.np = new Command1(TextGame.bs, 11016);
      this.nm = new Command1(GameCanvas.g ? TextGame.ax : "", 11017);
      this.no = new Command1(GameCanvas.g ? TextGame.ax : "", 13001);
      this.nl = new Command1(TextGame.bs, 11018);
      this.nn = new Command1(TextGame.bs, 13002);
      this.ni = new Command1(GameCanvas.g ? TextGame.ax : "", 11019);
      this.nh = new Command1(TextGame.bs, 11020);
      this.nf = new Command1(TextGame.bs, 14022);
      this.ng = new Command1(GameCanvas.g ? TextGame.ax : "", 14023);
      this.nk = new Command1(GameCanvas.g ? TextGame.ax : "", 14018);
      this.nj = new Command1(TextGame.bs, 14019);
      this.ne = new Command1(TextGame.ah, 11021);
      this.pa = new Command1(TextGame.doa, 11022);
      this.oz = new Command1(GameCanvas.g ? TextGame.ax : "", 11023);
      this.ox = new Command1(TextGame.be, 11024);
      this.oy = new Command1(TextGame.bf, 110244);
      this.ow = new Command1(TextGame.ah, 11025);
      this.ou = new Command1(TextGame.bc, 11026);
      this.ov = new Command1(TextGame.bd, 110221);
      this.nd = new Command1(TextGame.doa, 11027);
      this.nc = new Command1(TextGame.doa, 11028);
      this.nb = new Command1(TextGame.doa, 11029);
      this.na = new Command1(GameCanvas.g ? TextGame.ax : "", 11030);
      new Command1(TextGame.ee, 11021);
      this.ka = new Command1(TextGame.aa, 11000);
      this.ge = new Command1("Focus", 11001);
      this.mq = new Command1(TextGame.gr, 11032);
      this.mr = new Command1(TextGame.dc, 11033);
      this.mv = new Command1(TextGame.bj, 11034);
      this.mw = new Command1(TextGame.bj, 14014);
      this.mx = new Command1(TextGame.bj, 11035);
      this.my = new Command1(TextGame.bm, 11036);
      this.mz = new Command1(TextGame.bj, 11037);
      this.ms = new Command1(TextGame.bj, 339);
      this.mt = new Command1(TextGame.bj, 340);
      this.mu = new Command1(TextGame.bj, 343);
      this.mp = new Command1(TextGame.bj, 402);
      new Command1("240", 110381);
      new Command1("360", 1103911);
      new Command1("Toàn Map", 110401);
      this.gg = new Command1(TextGame.sj, 2003);
      this.gg.f = GameCanvas.aa / 2 - mScreen.e / 2;
      this.gg.g = GameCanvas.ab - 25;
      if (GameCanvas.g && GameCanvas.h) {
         this.ka.f = i - 135;
         this.ka.g = 6;
         this.ka.e = jj;
         this.ge.f = i;
         this.ge.g = j;
         if (GameCanvas.i) {
            this.ka.f = i / 2 - 38;
            this.ka.g = j - 34;
         }
      }

      this.ge.e = GameCanvas.loadImage("/u/fc.png");
      super.a = this.ka;
      super.c = this.ge;
      if ((km = GameCanvas.ab / 5) > 100) {
         km = 100;
      }
   }

   private void doCloseItemInfo() {
      cq = false;
      gq = false;
      if (isPaintUI()) {
         this.updateCommandForUI();
         super.c = this.ne;
      } else {
         this.setLCR();
      }
   }

   private void doUpPotential() {
      if (indexTitle > 0 && indexTitle <= 4 || GameCanvas.g) {
         GameCanvas.al.show(TextGame.jw, this.kb, 1);
      }
   }

   private void doUpSkill() {
      if (indexTitle > 0 && indexTitle <= 4) {
         GameCanvas.al.show(TextGame.jw, this.kc, 1);
      }
   }

   private void doAddFriend() {
      if (cp) {
         GameCanvas.al.show(TextGame.eb, this.kd, 0);
      }
   }

   private void doMiniMenuInforMe() {
      cr = true;
      setPopupSize(175, 200);
      this.setLCR();
      if (aw == 3 && currentCharViewInfo.idChar == Char.getMyChar().idChar) {
         Service.gI().viewInfo(currentCharViewInfo.cName, 0);
      }

      if (aw == 5) {
         this.jw = new int[5];
         this.jx = new int[5];
         od = fe + 5;
         oe = fd + 35;
         this.jw[0] = od + 5;
         this.jx[0] = oe + 35;
         this.jw[1] = od + 5;
         this.jx[1] = oe + 70;
         this.jw[2] = od + 131;
         this.jx[2] = oe + 35;
         this.jw[3] = od + 131;
         this.jx[3] = oe + 70;
         this.jw[4] = this.jw[0] + indexSize + 7;
         this.jx[4] = this.jx[0] - 5;
      }

      if (aw == 6) {
         this.jw = new int[5];
         this.jx = new int[5];
         od = fe + 5;
         oe = fd + 35;
         this.jw[0] = od + 5;
         this.jx[0] = oe + 35;
         this.jw[1] = od + 5;
         this.jx[1] = oe + 70;
         this.jw[2] = od + 131;
         this.jx[2] = oe + 35;
         this.jw[3] = od + 131;
         this.jx[3] = oe + 70;
         this.jw[4] = this.jw[0] + indexSize + 7;
         this.jx[4] = this.jx[0] - 5;
      }

      super.c = new Command1(TextGame.ee, 11060);
   }

   private void doMenuInforMe() {
      ba.clear();
      go.clear();
      gq = false;
      this.fz = new Command1(TextGame.fg[0], 1100011);
      this.ga = new Command1(TextGame.fg[1], 1100012);
      this.gb = new Command1(TextGame.fg[2], 1100013);
      this.gd = new Command1(TextGame.fg[3], 1100014);
      this.gc = new Command1(TextGame.fg[4], 1100015);
      this.gf = new Command1(TextGame.fg[6], 1100017);
      MyVector var1;
      (var1 = new MyVector()).addElement(this.fz);
      var1.addElement(this.ga);
      var1.addElement(this.gb);
      var1.addElement(this.gd);
      var1.addElement(this.gc);
      var1.addElement(new Command1(TextGame.fg[5], 1100016));
      var1.addElement(this.gf);
      GameCanvas.af.startAt(var1);
   }

   private static void doMenuSynthesis() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.ns[0], 110002));
      var0.addElement(new Command1(TextGame.ns[1], 1100032));
      var0.addElement(new Command1(TextGame.ns[2], 1100033));
      var0.addElement(new Command1(TextGame.s, 1100034));
      var0.addElement(new Command1(TextGame.av, LoginScr.doAskForGPRS(), 1004, null));
      GameCanvas.af.startAt(var0);
   }

   private static void actMenu() {
      if (kg <= 0) {
         Command1 var0 = new Command1(TextGame.in[1], 110001);
         Command1 var1 = new Command1(TextGame.in[3], 110003);
         Command1 var2 = new Command1(TextGame.in[4], 110004);
         new Command1(TextGame.in[0], 110005);
         Command1 var3 = new Command1(TextGame.in[6], 110006);
         new Command1(TextGame.in[7], 110007);
         new Command1(TextGame.in[8], 110008);
         new Command1(TextGame.in[9], 110009);
         new Command1(TextGame.in[10], 110010);
         new Command1(TextGame.in[11], 110011);
         new Command1(TextGame.in[12], 110012);
         new Command1(TextGame.in[13], 110013);
         new Command1(TextGame.in[14], 110014);
         new Command1(TextGame.in[15], 110015);
         new Command1(TextGame.in[16], 110016);
         new Command1(TextGame.in[17], 110017);
         Command1 var4 = new Command1(TextGame.in[18], 110018);
         Command1 var5 = new Command1("Xác thực tài khoản", 1100181);
         new Command1(TextGame.xoataikhoan, 2025);
         MyVector var7 = new MyVector();
         if (Char.getMyChar().cLevel >= 3 && SelectServerScr.isVirtualAcc()) {
            var7.addElement(var5);
         }

         var7.addElement(var0);
         var7.addElement(new Command1("Menu up", 100));
         var7.addElement(new Command1("Menu NST", 127));
         var7.addElement(new Command1("Menu Auto50", 1670));
         var7.addElement(new Command1("Hướng dẫn", 155));
         var7.addElement(var1);
         var7.addElement(var3);
         var7.addElement(var4);
         var7.addElement(new Command1("Khu vực", 120));
         var7.addElement(new Command1("Thủ khố", 99));
         var7.addElement(new Command1("Tự sát", 110020));
         var7.addElement(var2);
         GameCanvas.af.startAt(var7);
      }
   }

   private void doShowTaskUI() {
      this.resetButton();
      gv = true;
      aw = this.gh;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
      super.a = new Command1(TextGame.in[2], 110002);
      super.b = new Command1(TextGame.fa, 110019);
   }

   public static String getContentFromUrl(String var0) {
      StringBuilder var1 = new StringBuilder();

      try {
         URL var2 = new URL(var0);
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.openStream(), "UTF-8"));

         String var4;
         while ((var4 = var3.readLine()) != null) {
            var1.append(var4).append("\n");
         }

         var3.close();
      } catch (Exception var5) {
         var1.append("Không thể tải nội dung từ web.");
      }

      return var1.toString();
   }

   private void doShowFindTeamUI() {
      this.resetButton();
      gx = true;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
      Service.gI().openFindParty();
      this.refreshFindTeam();
   }

   private void doShowCharInMap() {
      this.resetButton();
      if (this.dm > 0) {
         av = Char.getIndexChar(this.dm);
      } else {
         av = 0;
         this.dm = -1;
      }

      ic = true;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
   }

   private void doShowTeamUI() {
      this.resetButton();
      gw = true;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
      this.refreshTeam();
   }

   public final void doShowRankedListUI() {
      this.resetButton();
      gu = true;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
      super.a = super.b = null;
      av = 0;
   }

   public final void doShowListUI() {
      this.resetButton();
      gy = true;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
      super.a = super.b = null;
      av = 0;
   }

   private void doShowFriendUI() {
      this.resetButton();
      cp = true;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
      super.a = new Command1(TextGame.de, 11044);
      super.b = null;
      av = 0;
      Service.gI().requestFriend();
   }

   private void doShowEnemiesUI() {
      this.resetButton();
      gz = true;
      this.ja = true;
      setPopupSize(175, 200);
      super.c = this.ne;
      super.a = new Command1(TextGame.de, 14017);
      super.b = null;
      av = 0;
      Service.gI().requestEnemies();
   }

   public final void refreshFindTeam() {
      if (gx) {
         super.a = super.b = null;
         super.a = new Command1(TextGame.aa, 11045);
         Party var1;
         if (vPtMap.size() > 0 && av >= 0 && av < vPtMap.size() && (var1 = (Party)vPtMap.elementAt(av)) != null && !Char.getMyChar().cName.equals(var1.d)) {
            super.b = new Command1(TextGame.doa, 11046);
         }
      }
   }

   public final void refreshTeam() {
      if (gw) {
         super.a = super.b = null;
         av = 0;
         if (vParty.size() == 0) {
            super.b = null;
            super.a = new Command1(TextGame.aa, 11047);
            return;
         }

         Party var1;
         if ((var1 = (Party)vParty.firstElement()).a == Char.getMyChar().idChar) {
            super.a = new Command1(TextGame.ni, 11070, var1);
            return;
         }

         super.a = new Command1(TextGame.nh, 11071);
      }
   }

   private static void switchToMe() {
      if (TileMap.bgID != 1) {
         MapScr.gI().update();
      }
   }

   public final void openUIZone(Message var1) {
      InfoDlg.hide();

      try {
         byte var2;
         if ((var2 = var1.reader().readByte()) > 0) {
            this.iu = new int[var2];
            this.iv = new int[this.iu.length];

            for (byte var4 = 0; var4 < this.iu.length; var4++) {
               this.iu[var4] = var1.reader().readByte();
               this.iv[var4] = var1.reader().readByte();
            }

            id = true;
            indexSelect = TileMap.zoneID;
            setPopupSize(175, 200);
            super.a = new Command1(TextGame.doa, 11067);
            super.b = new Command1("", 11067);
            super.c = this.ne;
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public final void openUITrade() {
      try {
         this.resetButton();
         this.ef = "";
         this.dh = 0;
         this.dh = this.di = this.dj = this.dk = 0;
         cs = true;
         cc = new Item[12];
         cd = new Item[12];
         aw = 0;
         setPopupSize(175, 200);
         super.c = this.ne;
      } catch (Exception var2) {
      }
   }

   public static final void loadCamera(boolean var0) {
      i = GameCanvas.aa;
      if (!GameCanvas.g || GameCanvas.g && !GameCanvas.h) {
         n = 36;
         if (GameCanvas.g) {
            n += 3;
         }
      } else {
         n = 8;
      }

      j = GameCanvas.ab - n - 20;
      if (var0) {
         j = GameCanvas.ab;
      }

      if (GameCanvas.g && GameCanvas.h) {
         j = GameCanvas.ab;
      }

      if (GameCanvas.ab == 160) {
         j = 150;
      }

      ly = i;
      if (GameCanvas.aa > 176) {
         ly -= 50;
      }

      lx = GameCanvas.ab - Paint.f - n;
      k = i >> 1;
      m = j >> 1;
      l = 2 * j / 3;
      o = i / 6;
      fq = i / TileMap.size + 2;
      fr = j / TileMap.size + 2;
      if (i % 24 != 0) {
         fq++;
      }

      fx = (TileMap.tmw - 1) * TileMap.size - i;
      fy = (TileMap.tmh - 1) * TileMap.size - j;
      if (GameCanvas.g && GameCanvas.h) {
         fy += 60;
      }

      p = r = Char.getMyChar().cx1 - k + o * Char.getMyChar().cdir;
      q = s = Char.getMyChar().cy1 - l;
      if (p < 24) {
         p = 24;
      }

      if (p > fx) {
         p = fx;
      }

      if (q < 0) {
         q = 0;
      }

      if (q > fy) {
         q = fy;
      }

      if ((gssx = p / TileMap.size - 1) < 0) {
         gssx = 0;
      }

      gssy = q / TileMap.size;
      gssxe = gssx + fq;
      gssye = gssy + fr;
      if (gssy < 0) {
         gssy = 0;
      }

      if (gssye > TileMap.tmh - 1) {
         gssye = TileMap.tmh - 1;
      }

      if ((TileMap.ac = gssxe - gssx << 2) > TileMap.tmw) {
         TileMap.ac = TileMap.tmw;
      }

      if ((TileMap.ad = gssye - gssy << 2) > TileMap.tmh) {
         TileMap.ad = TileMap.tmh;
      }

      if ((TileMap.y = (Char.getMyChar().cx1 - 2 * i) / TileMap.size) < 0) {
         TileMap.y = 0;
      }

      if ((TileMap.aa = (Char.getMyChar().cy1 - 2 * j) / TileMap.size) < 0) {
         TileMap.aa = 0;
      }

      ChatTextField.update().c = instance;
      ChatTextField.update().a.b = GameCanvas.ab - 35 - ChatTextField.update().a.d;
      if (GameCanvas.g && (!GameCanvas.g || GameCanvas.h)) {
         TileMap.setPosMiniMap(GameCanvas.aa - 60, 0, 60, 42);
      } else {
         TileMap.setPosMiniMap(GameCanvas.aa - 51, lx - 4, 50, 40);
      }

      if (GameCanvas.g) {
         kn = j - 88;
         kq = i - 100;
         kr = 2;
         if (GameCanvas.i) {
            kq = i / 2 - 2;
            kr = kn + 50;
         }

         ko = 1;
         kp = kn + 50;
         ks = 42;
         kt = kn + 50;
         ku = i - 50;
         kv = kn + 35;
         kw = 22;
         kx = kn + 19;
         ky = i - 74;
         kz = kn + 13;
         la = i - 85;
         lb = kn + 50;
         lc = i - 37;
         ld = kn - 1;
         if (GameCanvas.aa >= 450) {
            kx -= 15;
            kw += 28;
            ks += 45;
            ko += 10;
            ld -= 12;
            kz -= 7;
            ku -= 18;
            lc -= 10;
            ky -= 17;
            la -= 24;
         } else if (GameCanvas.aa >= 360) {
            kx -= 5;
            kw += 6;
            ks += 12;
            ld -= 2;
            kz -= 2;
            ky -= 2;
            la -= 2;
         }
      }

      le = new int[jz.length];
      lf = new int[jz.length];
      if (GameCanvas.g) {
         if (GameCanvas.i) {
            lg = 2;
            lh = 55;
            li = 5;

            for (int var1 = 0; var1 < le.length; var1++) {
               le[var1] = var1 * (25 + li);
               lf[var1] = lh;
            }
         } else {
            if (GameCanvas.aa <= 320) {
               lg = k - jz.length * 25 / 2 - 15;
            } else {
               lg = k - jz.length * 25 / 2;
            }

            lh = kn + 58;
            li = 5;

            for (int var2 = 0; var2 < le.length; var2++) {
               le[var2] = var2 * (25 + li);
               lf[var2] = lh;
            }
         }
      } else {
         lg = 0;

         for (int var3 = 0; var3 < lf.length; var3++) {
            le[var3] = 2;
            lf[var3] = 2 + var3 * 25;
         }
      }
   }

   private static boolean checkSkillValid() {
      if (Char.getMyChar().myskill != null && Char.getMyChar().cMP < Char.getMyChar().myskill.manaUse) {
         InfoMe.addInfo(TextGame.je);
         return false;
      } else if (Char.getMyChar().myskill != null && (Char.getMyChar().myskill.template.maxPoint <= 0 || Char.getMyChar().myskill.point != 0)) {
         if (Char.getMyChar().arrItemBody[1] == null) {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.ms);
            return false;
         } else {
            return true;
         }
      } else {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.mr);
         return false;
      }
   }

   public final void resetButton() {
      if (Char.getMyChar().arrItemBag != null) {
         if ((hz || ii) && bz != null) {
            for (int var2 = 0; var2 < bz.length; var2++) {
               if (bz[var2] != null) {
                  int var1 = bz[var2].indexUI;
                  Char.getMyChar().arrItemBag[var1] = bz[var2];
                  bz[var2] = null;
               }
            }
         }

         if (hw) {
            if (ci != null) {
               Char.getMyChar().arrItemBag[ci.indexUI] = ci;
               ci = null;
            }

            if (ca != null) {
               for (int var11 = 0; var11 < ca.length; var11++) {
                  if (ca[var11] != null) {
                     int var3 = ca[var11].indexUI;
                     Char.getMyChar().arrItemBag[var3] = ca[var11];
                     ca[var11] = null;
                  }
               }
            }
         }

         if (im) {
            if (ci != null) {
               Char.getMyChar().arrItemBag[ci.indexUI] = ci;
               ci = null;
            }

            if (cj != null) {
               Char.getMyChar().arrItemBag[cj.indexUI] = cj;
               cj = null;
            }

            if (ca != null) {
               for (int var12 = 0; var12 < ca.length; var12++) {
                  if (ca[var12] != null) {
                     int var4 = ca[var12].indexUI;
                     Char.getMyChar().arrItemBag[var4] = ca[var12];
                     ca[var12] = null;
                  }
               }
            }
         }

         if (iq && ca != null) {
            for (int var13 = 0; var13 < ca.length; var13++) {
               if (ca[var13] != null) {
                  int var5 = ca[var13].indexUI;
                  Char.getMyChar().arrItemBag[var5] = ca[var13];
                  ca[var13] = null;
               }
            }
         }

         if (cn && ck != null) {
            Char.getMyChar().arrItemBag[ck.indexUI] = ck;
            ck = null;
         }

         if (hx && ce != null) {
            for (int var14 = 0; var14 < ce.length; var14++) {
               if (ce[var14] != null) {
                  int var6 = ce[var14].indexUI;
                  Char.getMyChar().arrItemBag[var6] = ce[var14];
                  ce[var14] = null;
               }
            }
         }

         if (ib || ik || ij || il || ir) {
            if (cj != null) {
               Char.getMyChar().arrItemBag[cj.indexUI] = cj;
               cj = null;
            }

            if (cb != null) {
               for (int var15 = 0; var15 < cb.length; var15++) {
                  if (cb[var15] != null) {
                     if (ij || ik || il || ir) {
                        int var7 = cb[var15].indexUI;
                        Char.getMyChar().arrItemBag[var7] = cb[var15];
                     }

                     cb[var15] = null;
                  }
               }
            }
         }

         if (iq && cb != null) {
            for (int var16 = 0; var16 < cb.length; var16++) {
               if (cb[var16] != null) {
                  int var8 = cb[var16].indexUI;
                  Char.getMyChar().arrItemBag[var8] = cb[var16];
                  cb[var16] = null;
               }
            }
         }

         if (cs) {
            InfoDlg.hide();
            if (this.dj > 0) {
               Char var10000 = Char.getMyChar();
               var10000.xu = var10000.xu + this.dj;
            }

            if (cc != null) {
               for (int var17 = 0; var17 < cc.length; var17++) {
                  if (cc[var17] != null) {
                     int var9 = cc[var17].indexUI;
                     Char.getMyChar().arrItemBag[var9] = cc[var17];
                     cc[var17] = null;
                  }
               }
            }

            if (cd != null) {
               for (int var18 = 0; var18 < cd.length; var18++) {
                  cd[var18] = null;
               }
            }
         }

         if ((in || io) && cj != null) {
            Char.getMyChar().arrItemBag[cj.indexUI] = cj;
            cj = null;
         }
      }

      if (ct || AutoMenu.isItemDel || AutoMenu.isItemPick) {
         AutoUtil.saveSetting();
      }

      if (cs) {
         Service.gI().cancelTrade();
      }

      GameCanvas.af.a = false;
      ChatTextField var10;
      (var10 = ChatTextField.update()).a.setTemplate("");
      var10.b = false;
      ChatTextField.update().f = null;
      if (!GameCanvas.g) {
         ha = false;
      }

      AutoMenu.isItemDel = false;
      AutoMenu.isItemPick = false;
      cm = false;
      hy = false;
      this.ja = false;
      id = false;
      ct = false;
      cr = false;
      cq = false;
      gv = false;
      gw = false;
      cu = false;
      ie = false;
      ig = false;
      ifa = false;
      ic = false;
      gx = false;
      cp = false;
      ih = false;
      gy = false;
      gu = false;
      gz = false;
      co = false;
      ip = false;
      this.dh = 0;
      hb = false;
      hc = false;
      hd = false;
      he = false;
      hf = false;
      hg = false;
      hh = false;
      hi = false;
      hj = false;
      hk = false;
      hl = false;
      hm = false;
      hn = false;
      ho = false;
      hp = false;
      hq = false;
      hr = false;
      hs = false;
      ht = false;
      hu = false;
      hv = false;
      hw = false;
      cn = false;
      hx = false;
      ik = false;
      ij = false;
      ib = false;
      cs = false;
      ii = false;
      hz = false;
      ia = false;
      im = false;
      il = false;
      ir = false;
      iq = false;
      in = false;
      io = false;
      aw = 0;
      indexSelect = 0;
      this.iz = -1;
      av = -1;
      gm = 0;
      indexTitle = 0;
      this.dh = this.di = 0;
      super.a = this.ka;
      super.c = this.ge;
      this.jw = this.jx = null;
      super.b = null;
      if (Char.getMyChar().cHP <= 0 || Char.getMyChar().statusMe == 14 || Char.getMyChar().statusMe == 5) {
         if (GameCanvas.i) {
            this.fj.a = "";
         }

         super.b = this.fj;
      }

      ba.clear();
   }

   @Override
   public final void keyPress(int var1) {
      if (this.jd != null && this.jd.e) {
         this.jd.keyPress(var1);
      }

      super.keyPress(var1);
   }

   @Override
   public final void updateKey() {
      if (!GameCanvas.af.a) {
         if (!InfoDlg.c) {
            if (GameCanvas.g && !ChatTextField.update().b && !GameCanvas.af.a) {
               GameScr var6 = this;
               int var2 = -1;
               if (GameCanvas.q) {
                  for (int var3 = 0; var3 < var6.ju.length; var3++) {
                     if (GameCanvas.isPointerHoldIn(var6.ju[var3], var6.jv[var3], 100, 12) && GameCanvas.r) {
                        var2 = var3;
                        break;
                     }
                  }
               }

               if (var2 != -1 && !isPaintPopup() && !isPaintUI() && !isOpenUI()) {
                  if (var2 != 0) {
                     if (ChatManager.f) {
                        ChatManager.gI().switchToTab(1);
                     } else if (ChatManager.e) {
                        ChatManager.gI().switchToTab(3);
                     }

                     this.openUIChatTab();
                     this.ju[1] = this.jv[1] = -1;
                  } else if (ChatManager.gI().g.size() > 0) {
                     ChatManager var7 = ChatManager.gI();
                     int var17 = 3;

                     int var5;
                     label1541:
                     while (true) {
                        if (var17 >= var7.a.size()) {
                           var5 = -1;
                           break;
                        }

                        ChatTab var8 = (ChatTab)var7.a.elementAt(var17);

                        for (int var4 = 0; var4 < var7.g.size(); var4++) {
                           if (var8.b.equals(var7.g.elementAt(var4).toString())) {
                              var5 = var17;
                              break label1541;
                           }
                        }

                        var17++;
                     }

                     ChatManager.gI().switchToTab(var5);
                     this.openUIChatTab();
                     this.ju[0] = this.jv[0] = -1;
                  }
               }

               boolean var1 = false;
               mScreen.g = -1;
               if (GameCanvas.isPointerHoldIn(TileMap.posMiniMapX, TileMap.posMiniMapY, TileMap.wMiniMap, TileMap.hMiniMap) && GameCanvas.q && GameCanvas.r) {
                  switchToMe();
                  var1 = true;
               }

               if (GameCanvas.g && (!GameCanvas.af.a || !GameCanvas.i) && GameCanvas.aj == null && ChatPopup.f == null && !GameCanvas.af.a && !isPaintPopup()) {
                  if (GameCanvas.isPointerHoldIn(kq, kr, 34, 34)) {
                     mScreen.g = 15;
                     if (GameCanvas.q && GameCanvas.r) {
                        ChatTextField.update().startChat(TextGame.oi[0]);
                        var1 = true;
                        GameCanvas.r = false;
                        GameCanvas.q = false;
                     }
                  }

                  if (!this.isNotPaintTouchControl()) {
                     if (!Char.getMyChar().d) {
                        if (GameCanvas.isPointerHoldIn(kw, kx, 34, 34)) {
                           mScreen.g = 3;
                           GameCanvas.o[2] = true;
                           this.resetAuto();
                           var1 = true;
                        } else if (GameCanvas.p) {
                           GameCanvas.o[2] = false;
                        }

                        if (GameCanvas.isPointerHoldIn(kw - 30, kx, 30, 34)) {
                           GameCanvas.o[1] = true;
                           this.resetAuto();
                           var1 = true;
                        } else if (GameCanvas.p) {
                           GameCanvas.o[1] = false;
                        }

                        if (GameCanvas.isPointerHoldIn(kw + 34, kx, 30, 34)) {
                           GameCanvas.o[3] = true;
                           this.resetAuto();
                           var1 = true;
                        } else if (GameCanvas.p) {
                           GameCanvas.o[3] = false;
                        }

                        if (GameCanvas.isPointerHoldIn(ko, kp, 34, 34)) {
                           mScreen.g = 4;
                           GameCanvas.o[4] = true;
                           this.resetAuto();
                           var1 = true;
                        } else if (GameCanvas.p) {
                           GameCanvas.o[4] = false;
                        }

                        if (GameCanvas.isPointerHoldIn(ks - 5, kt, 40, 34)) {
                           mScreen.g = 6;
                           GameCanvas.o[6] = true;
                           this.resetAuto();
                           var1 = true;
                        } else if (GameCanvas.p) {
                           GameCanvas.o[6] = false;
                        }

                        if (GameCanvas.isPointerHoldIn(ku, kv, 54, 54)) {
                           GameCanvas.o[5] = true;
                           mScreen.g = 5;
                           if (GameCanvas.r) {
                              GameCanvas.n[5] = true;
                              var1 = true;
                           }
                        }
                     } else {
                        if (GameCanvas.isPointer(ko, kp, 34, 34) && GameCanvas.r) {
                           this.doClickCaptcha((byte)0);
                           GameCanvas.clearKeyHold();
                        }

                        if (GameCanvas.isPointer(kw, kx, 34, 34) && GameCanvas.r) {
                           this.doClickCaptcha((byte)1);
                           GameCanvas.clearKeyHold();
                        }

                        if (GameCanvas.isPointer(ks - 5, kt, 40, 34) && GameCanvas.r) {
                           this.doClickCaptcha((byte)2);
                           GameCanvas.clearKeyHold();
                        }
                     }

                     if (Char.getMyChar().ctaskId > 1) {
                        if (GameCanvas.isPointerHoldIn(la, lb, 34, 34)) {
                           mScreen.g = 11;
                           if (GameCanvas.q && GameCanvas.r) {
                              GameCanvas.n[11] = true;
                              var1 = true;
                           }
                        }

                        if (GameCanvas.isPointerHoldIn(ky, kz, 34, 34)) {
                           mScreen.g = 10;
                           if (GameCanvas.q && GameCanvas.r) {
                              GameCanvas.n[10] = true;
                              var1 = true;
                           }
                        }

                        if (GameCanvas.isPointerHoldIn(lc, ld, 34, 34)) {
                           mScreen.g = 13;
                           if (GameCanvas.q && GameCanvas.r) {
                              GameCanvas.r = false;
                              GameCanvas.q = false;
                              Char.getMyChar().findNextFocusByKey();
                              var1 = true;
                           }
                        }
                     }

                     if (Char.getMyChar().vSkill.size() >= 2
                        && (
                           GameCanvas.isPointerHoldIn(lg + le[0], lf[0], jz.length * 30, 30)
                              || !GameCanvas.h && GameCanvas.isPointerHoldIn(lg + le[0], lf[0], 30, jz.length * 25)
                        )
                        && GameCanvas.q
                        && GameCanvas.r) {
                        if (!GameCanvas.h) {
                           var2 = (GameCanvas.v - (lh + lf[0])) / 25;
                        } else {
                           var2 = (GameCanvas.u - (lg + le[0])) / 30;
                        }

                        this.kj = var2;
                        if (indexSelect < 0) {
                           indexSelect = 0;
                        }

                        if (this.kj > jz.length - 1) {
                           this.kj = jz.length - 1;
                        }

                        var1 = true;
                        Skill var31 = jz[this.kj];
                        this.doUseSkill(var31, false, true);
                        this.gi = true;
                     }

                     if (GameCanvas.r) {
                        GameCanvas.o[1] = false;
                        GameCanvas.o[2] = false;
                        GameCanvas.o[3] = false;
                        GameCanvas.o[4] = false;
                        GameCanvas.o[6] = false;
                     }

                     if (!var1 && !isPaintPopup() && !isPaintUI() && !isOpenUI() && GameCanvas.q) {
                        var2 = 0;

                        label1489:
                        while (true) {
                           if (var2 >= vMob.size()) {
                              for (int var13 = 0; var13 < vNpc.size(); var13++) {
                                 Npc var33;
                                 if ((var33 = (Npc)vNpc.elementAt(var13)).isPaint()
                                    && GameCanvas.addServerEffect(var33.cx1 - var33.bf / 2, var33.cy1 - var33.bg, var33.bf, var33.bg)
                                    && GameCanvas.r) {
                                    Char.getMyChar().mobFocus = null;
                                    Char.getMyChar().deFocusNPC();
                                    Char.getMyChar().npcFocus = var33;
                                    Char.getMyChar().charFocus = null;
                                    Char.getMyChar().itemFocus = null;
                                    Char.fg = true;
                                    break label1489;
                                 }
                              }

                              for (int var14 = 0; var14 < vCharInMap.size(); var14++) {
                                 Char var34;
                                 if ((var34 = (Char)vCharInMap.elementAt(var14)).isPaint()
                                    && !var34.isNhanbanz()
                                    && GameCanvas.addServerEffect(var34.cx1 - var34.bf / 2, var34.cy1 - var34.bg, var34.bf, var34.bg)
                                    && GameCanvas.r) {
                                    Char.getMyChar().mobFocus = null;
                                    Char.getMyChar().deFocusNPC();
                                    Char.getMyChar().charFocus = var34;
                                    Char.getMyChar().itemFocus = null;
                                    Char.fg = true;
                                    break label1489;
                                 }
                              }

                              var2 = 0;

                              while (true) {
                                 if (var2 >= vItemMap.size()) {
                                    break label1489;
                                 }

                                 ItemMap var35;
                                 if (GameCanvas.addServerEffect((var35 = (ItemMap)vItemMap.elementAt(var2)).x - 12, var35.y - 24, 24, 24) && GameCanvas.r) {
                                    Char.getMyChar().mobFocus = null;
                                    Char.getMyChar().deFocusNPC();
                                    Char.getMyChar().charFocus = null;
                                    Char.getMyChar().itemFocus = var35;
                                    Char.fg = true;
                                    break label1489;
                                 }

                                 var2++;
                              }
                           }

                           Mob var32;
                           if ((var32 = (Mob)vMob.elementAt(var2)).isPaint()
                              && GameCanvas.addServerEffect(var32.x1 - var32.k / 2, var32.y1 - var32.l, var32.k, var32.l)
                              && GameCanvas.r) {
                              Char.getMyChar().mobFocus = var32;
                              Char.getMyChar().deFocusNPC();
                              Char.getMyChar().charFocus = null;
                              Char.getMyChar().itemFocus = null;
                              Char.fg = true;
                              break;
                           }

                           var2++;
                        }
                     }
                  }
               }
            }

            label1453:
            if (TileMap.mapID != 130 && !isMobSameParty()) {
               long var23 = System.currentTimeMillis();
               if (GameCanvas.n[2] || GameCanvas.n[4] || GameCanvas.n[6] || GameCanvas.n[1] || GameCanvas.n[3]) {
                  fb = 0;
                  if (this.fc) {
                     Char.getMyChar().ei = false;
                     this.fc = false;
                  }
               }

               if (GameCanvas.n[5] && !isPaintPopup()) {
                  if (fb == 0) {
                     if (var23 - this.kh < 800L
                        && (Char.getMyChar().myskill == null || Char.getMyChar().cMP >= Char.getMyChar().myskill.manaUse)
                        && Char.getMyChar().myskill != null
                        && (Char.getMyChar().myskill.template.maxPoint <= 0 || Char.getMyChar().myskill.point != 0)
                        && Char.getMyChar().arrItemBody[1] != null
                        && Char.getMyChar().mobFocus != null) {
                        fb = 10;
                        GameCanvas.n[5] = false;
                     }
                  } else {
                     if (!this.fc && Char.getMyChar().statusMe != 14) {
                        this.fc = !this.fc;
                        Char.getMyChar().ei = !Char.getMyChar().ei;
                        this.kh = var23;
                        break label1453;
                     }

                     fb = 0;
                     if (this.fc) {
                        Char.getMyChar().ei = false;
                        this.fc = false;
                     }

                     GameCanvas.n[4] = GameCanvas.n[6] = false;
                  }

                  this.kh = var23;
               }

               if (GameCanvas.w % 10 == 0 && fb > 0 && (Char.getMyChar().mobFocus != null || Char.getMyChar().itemFocus != null)) {
                  this.doFire(true);
               }

               if (fb > 1) {
                  fb--;
               }
            }

            if (GameCanvas.g) {
               if (GameCanvas.p && !GameCanvas.r && GameCanvas.isPointerHoldIn(lc, ld, 34, 34) && !ic && GameCanvas.q && GameCanvas.resetCMLim()) {
                  this.doShowCharInMap();
               }
            } else if (GameCanvas.o[13] && !ic && GameCanvas.resetCMLim()) {
               this.doShowCharInMap();
            }

            if (ChatPopup.f != null) {
               Command1 var24 = ChatPopup.f.e;
               if ((GameCanvas.n[5] || mScreen.getCmdPointerLast(var24)) && var24 != null) {
                  GameCanvas.r = false;
                  GameCanvas.n[5] = false;
                  mScreen.g = -1;
                  if (var24 != null) {
                     var24.performAction();
                  }
               }
            } else if (!ChatTextField.update().b) {
               if (mScreen.g != -1 && GameCanvas.isPointerHoldIn(ko, kp, 34, 34)) {
                  GameCanvas.r = false;
               }

               if (mScreen.g != -1 && GameCanvas.isPointerHoldIn(ks, kt, 34, 34)) {
                  GameCanvas.r = false;
               }

               if (mScreen.g != -1 && GameCanvas.isPointerHoldIn(kw, kx, 34, 34)) {
                  GameCanvas.r = false;
               }

               if ((GameCanvas.n[12] || mScreen.getCmdPointerLast(GameCanvas.currentScreen.a)) && super.a != null) {
                  GameCanvas.r = false;
                  GameCanvas.q = false;
                  GameCanvas.n[12] = false;
                  mScreen.g = -1;
                  if (super.a != null) {
                     super.a.performAction();
                  }
               }

               if ((GameCanvas.n[13] || mScreen.getCmdPointerLast(GameCanvas.currentScreen.c)) && super.c != null) {
                  GameCanvas.r = false;
                  GameCanvas.q = false;
                  GameCanvas.n[13] = false;
                  mScreen.g = -1;
                  if (super.c != null) {
                     super.c.performAction();
                  }
               }

               if ((GameCanvas.n[5] || mScreen.getCmdPointerLast(GameCanvas.currentScreen.b)) && super.b != null) {
                  GameCanvas.r = false;
                  GameCanvas.n[5] = false;
                  mScreen.g = -1;
                  if (super.b != null) {
                     super.b.performAction();
                  }
               }
            } else {
               if (ChatTextField.update().d != null
                  && (GameCanvas.n[12] || mScreen.getCmdPointerLast(ChatTextField.update().d))
                  && ChatTextField.update().d != null) {
                  ChatTextField.update().d.performAction();
               }

               if (ChatTextField.update().e != null
                  && (GameCanvas.n[13] || mScreen.getCmdPointerLast(ChatTextField.update().e))
                  && ChatTextField.update().e != null) {
                  ChatTextField.update().e.performAction();
               }

               if (ChatTextField.update().f != null
                  && (GameCanvas.n[5] || mScreen.getCmdPointerLast(ChatTextField.update().f))
                  && ChatTextField.update().f != null) {
                  ChatTextField.update().f.performAction();
               }
            }

            if (id && GameCanvas.aj == null) {
               boolean var10 = false;
               if (GameCanvas.n[4]) {
                  if (--indexSelect < 0) {
                     indexSelect = this.iu.length - 1;
                  }

                  var10 = true;
               } else if (GameCanvas.n[6]) {
                  if (++indexSelect >= this.iu.length) {
                     indexSelect = 0;
                  }

                  var10 = true;
               } else if (GameCanvas.n[8]) {
                  if (indexSelect + this.it <= this.iu.length - 1) {
                     indexSelect = indexSelect + this.it;
                  }

                  var10 = true;
               } else if (GameCanvas.n[2]) {
                  if (indexSelect - this.it >= 0) {
                     indexSelect = indexSelect - this.it;
                  }

                  var10 = true;
               }

               if (var10) {
                  ba.moveTo(indexSelect / oj * ba.h);
                  GameCanvas.clearKeyHold();
                  GameCanvas.clearKeyPressed();
               }

               ScrollResult var25;
               if (GameCanvas.g && ((var25 = ba.updateKeyScrollUpDown()).a || var25.c)) {
                  indexSelect = var25.b;
               }
            }

            if (gu || gw || gx || cp || gz || ic || gy || ih) {
               if (ih) {
                  ScrollResult var36;
                  if (ih && ((var36 = ba.updateKeyScrollUpDown()).a || var36.c)) {
                     if ((indexSelect = var36.b) >= cf.length) {
                        indexSelect = -1;
                     }

                     if (indexSelect >= 0) {
                        indexTitle = 1;
                     }

                     this.updateCommandForUI();
                  }
               } else {
                  label1666: {
                     if (gw) {
                        if (vParty.size() == 0) {
                           break label1666;
                        }

                        if (GameCanvas.n[8]) {
                           if (++av >= vParty.size()) {
                              av = vParty.size() - 1;
                           }

                           ba.moveTo(av * ba.h);
                        } else if (GameCanvas.n[2]) {
                           if (--av < 0) {
                              av = 0;
                           }

                           ba.moveTo(av * ba.h);
                        }

                        this.setPartyCommand();
                     } else if (gx) {
                        if (GameCanvas.n[8]) {
                           if (++av >= vPtMap.size()) {
                              av = vPtMap.size() - 1;
                           }

                           ba.moveTo(av * ba.h);
                        } else if (GameCanvas.n[2]) {
                           if (--av < 0) {
                              av = 0;
                           }

                           ba.moveTo(av * ba.h);
                        }

                        this.refreshFindTeam();
                     } else if (cp) {
                        if (GameCanvas.n[8]) {
                           if (++av >= gm) {
                              av = 0;
                           }

                           ba.moveTo(av * ba.h);
                        } else if (GameCanvas.n[2]) {
                           if (--av < 0) {
                              av = gm - 1;
                           }

                           ba.moveTo(av * ba.h);
                        }

                        this.setFriendCommand();
                     } else if (gz) {
                        if (GameCanvas.n[8]) {
                           if (++av >= gm) {
                              av = 0;
                           }

                           ba.moveTo(av * ba.h);
                        } else if (GameCanvas.n[2]) {
                           if (--av < 0) {
                              av = gm - 1;
                           }

                           ba.moveTo(av * ba.h);
                        }

                        this.setEnemiesCommand();
                     } else if (ic) {
                        if (GameCanvas.n[8]) {
                           if (++av >= vCharInMap.size()) {
                              av = vCharInMap.size() - 1;
                           }

                           ba.moveTo(av * ba.h);
                        } else if (GameCanvas.n[2]) {
                           if (--av < 0) {
                              av = 0;
                           }

                           ba.moveTo(av * ba.h);
                        }

                        if (this.dm > 0 && !GameCanvas.g) {
                           ba.moveTo(av * ba.h);
                        }

                        this.setCharFocusCommand();
                     } else if (gy) {
                        if (GameCanvas.n[8]) {
                           if (++av >= vList.size()) {
                              av = vList.size() - 1;
                           }

                           ba.moveTo(av * ba.h);
                        } else if (GameCanvas.n[2]) {
                           if (--av < 0) {
                              av = 0;
                           }

                           ba.moveTo(av * ba.h);
                        }

                        this.setDunListCommand();
                     } else if (gu) {
                        if (GameCanvas.n[8]) {
                           if (++av >= vList.size()) {
                              av = vList.size() - 1;
                           }

                           ba.moveTo(av * ba.h);
                        } else if (GameCanvas.n[2]) {
                           if (--av < 0) {
                              av = 0;
                           }

                           ba.moveTo(av * ba.h);
                        }

                        this.setRankedListCommand();
                     }

                     if (GameCanvas.g && GameCanvas.aj == null && !GameCanvas.af.a) {
                        MyVector var37 = null;
                        if (gw) {
                           var37 = vParty;
                        } else if (cp) {
                           var37 = vFriend;
                        } else if (gz) {
                           var37 = vEnemies;
                        } else if (gx) {
                           var37 = vPtMap;
                        } else if (ic) {
                           var37 = vCharInMap;
                        } else if (gy) {
                           var37 = vList;
                        } else if (gu) {
                           var37 = vList;
                        }

                        ScrollResult var26;
                        if ((var26 = ba.updateKeyScrollUpDown()).a || var26.c) {
                           if ((av = var26.b) >= var37.size()) {
                              av = -1;
                           }

                           if (gw) {
                              this.setPartyCommand();
                           } else if (cp) {
                              this.setFriendCommand();
                           } else if (gz) {
                              this.setEnemiesCommand();
                           } else if (ic) {
                              this.setCharFocusCommand();
                           } else if (gy) {
                              this.setDunListCommand();
                           } else if (gu) {
                              this.setRankedListCommand();
                           }
                        }
                     }

                     GameCanvas.clearKeyHold();
                     GameCanvas.clearKeyPressed();
                  }
               }
            }

            this.updateKeyBuyItemUI();
            this.updateKeyClanInfoTouch();
            if (ie) {
               if (indexTitle == 0) {
                  if (GameCanvas.n[8]) {
                     if (Char.be == null) {
                        indexTitle = 0;
                     } else {
                        indexTitle = 1;
                     }

                     indexSelect = 0;
                     av = -1;
                     if (aw == 0) {
                        indexSelect = Char.be.e;
                     }

                     ba.clear();
                     go.clear();
                  }

                  if (GameCanvas.n[4]) {
                     indexSelect = 0;
                     av = -1;
                     aw--;
                     ba.clear();
                     go.clear();
                     if (aw < 0) {
                        aw = TextGame.mh.length - 1;
                     }

                     if (aw >= TextGame.mh.length) {
                        aw = 0;
                     }

                     if (aw == 1 && ifa) {
                        Service.gI().requestClanMember();
                        ifa = false;
                     } else if (aw == 2) {
                        Service.gI().requestClanItem();
                     } else if (aw == 3) {
                        Service.gI().requestClanLog();
                     } else if (aw == 4) {
                        Service.gI().requestClanItem();
                     }

                     setPopupSize(175, 200);
                  }

                  if (GameCanvas.n[6]) {
                     indexSelect = 0;
                     av = -1;
                     aw++;
                     ba.clear();
                     go.clear();
                     if (aw < 0) {
                        aw = TextGame.mh.length - 1;
                     }

                     if (aw >= TextGame.mh.length) {
                        aw = 0;
                     }

                     if (aw == 1 && ifa) {
                        Service.gI().requestClanMember();
                        ifa = false;
                     } else if (aw == 2) {
                        Service.gI().requestClanItem();
                     } else if (aw == 3) {
                        Service.gI().requestClanLog();
                     } else if (aw == 4) {
                        Service.gI().requestClanItem();
                     }

                     setPopupSize(175, 200);
                  }

                  this.setClanComand();
               } else if (cq) {
                  if (GameCanvas.n[2]) {
                     if (--av < 0) {
                        av = gm - 1;
                     }

                     go.moveTo(av * go.h);
                  } else if (GameCanvas.n[8]) {
                     if (++av >= gm) {
                        av = 0;
                     }

                     go.moveTo(av * go.h);
                  }
               } else {
                  if (av < 0) {
                     av = 0;
                  }

                  if (aw == 2) {
                     if (Char.be != null && Char.be.p != null) {
                        if (GameCanvas.n[4]) {
                           if (--indexSelect < 0) {
                              indexSelect = Char.be.p.length - 1;
                           }
                        } else if (GameCanvas.n[6]) {
                           if (++indexSelect >= Char.be.p.length) {
                              indexSelect = 0;
                           }
                        } else if (GameCanvas.n[8]) {
                           if (indexSelect + oj <= Char.be.p.length - 1) {
                              indexSelect = indexSelect + oj;
                           }
                        } else if (GameCanvas.n[2]) {
                           if (indexSelect >= 0 && indexSelect < oj) {
                              indexTitle = 0;
                              indexSelect = 0;
                           } else if (indexSelect - oj >= 0) {
                              indexSelect = indexSelect - oj;
                           }
                        }

                        ba.moveTo(indexSelect / oj * ba.h);
                     }
                  } else if (aw == 0 && indexTitle == 1) {
                     if (GameCanvas.n[8]) {
                        indexTitle++;
                     } else if (GameCanvas.n[2]) {
                        indexTitle--;
                     }
                  } else if (aw == 4) {
                     if (GameCanvas.n[2]) {
                        if (av == 0) {
                           indexTitle--;
                           av = -1;
                        } else {
                           av--;
                        }

                        ba.moveTo(av * ba.h);
                     } else if (GameCanvas.n[8]) {
                        if (++av >= gm) {
                           av = 0;
                        }

                        ba.moveTo(av * ba.h);
                     } else if (GameCanvas.n[4]) {
                        this.pw--;
                        if (this.pw < 0) {
                           this.pw = 0;
                        }
                     } else if (GameCanvas.n[6]) {
                        this.pw++;
                        if (this.pw > this.px.size() - 1) {
                           this.pw = (byte)(this.px.size() - 1);
                        }
                     }
                  } else if (GameCanvas.n[2]) {
                     if (av == 0) {
                        indexTitle--;
                        av = -1;
                     } else {
                        av--;
                     }

                     ba.moveTo(av * ba.h);
                     if (aw == 1 && ifa) {
                        Service.gI().requestClanMember();
                        ifa = false;
                     }
                  } else if (GameCanvas.n[8]) {
                     if (++av >= gm) {
                        av = 0;
                     }

                     ba.moveTo(av * ba.h);
                  }

                  this.setClanComand();
               }

               label1242:
               if (GameCanvas.g && GameCanvas.aj == null && !GameCanvas.af.a) {
                  if (GameCanvas.r) {
                     if (GameCanvas.isPointerHoldIn(fe, fd, ff, this.pb) && (!cq || GameCanvas.aa >= 320) && GameCanvas.q) {
                        if (GameCanvas.isPointerHoldIn(k - 90, fd + 5, 60, 40)) {
                           indexSelect = 0;
                           aw--;
                           av = 0;
                        }

                        if (GameCanvas.isPointerHoldIn(k + 20, fd + 5, 60, 40)) {
                           indexSelect = 0;
                           aw++;
                           av = 0;
                        }

                        cq = false;
                        ba.clear();
                        go.clear();
                        if (aw < 0) {
                           aw = TextGame.mh.length - 1;
                        }

                        if (aw > TextGame.mh.length - 1) {
                           aw = 0;
                        }

                        indexTitle = 1;
                        if (aw == 1 && ifa) {
                           Service.gI().requestClanMember();
                           ifa = false;
                        } else if (aw == 2 && Char.be != null && Char.be.p == null) {
                           Service.gI().requestClanItem();
                        }

                        if (aw == 3) {
                           Service.gI().requestClanLog();
                        }

                        if (aw == 4) {
                           Service.gI().requestClanItem();
                        }

                        setPopupSize(175, 200);
                        this.setClanComand();
                     }

                     if (aw == 4) {
                        int var16 = this.qg - this.qi / 2;
                        int var18 = this.qh - this.qi / 2;
                        int var20 = (this.qi + 5) * this.px.size();
                        int var19 = this.qi;
                        int var38;
                        if (GameCanvas.isPointerHoldIn(var16, var18, var20, var19)
                           && (var38 = (GameCanvas.s - var16) / (this.qi + 5)) >= 0
                           && var38 < this.px.size()) {
                           this.pw = (byte)var38;
                        }
                     }
                  }

                  if (cq) {
                     ScrollResult var27;
                     if ((var27 = go.updateKeyScrollUpDown()).a || var27.c) {
                        av = var27.b;
                        indexTitle = 1;
                     }

                     if (GameCanvas.i) {
                        break label1242;
                     }
                  }

                  if (aw == 2) {
                     ScrollResult var30;
                     if ((var30 = ba.updateKeyScrollUpDown()).a || var30.c) {
                        indexSelect = var30.b;
                        indexTitle = 1;
                        this.actionPerform(1509, null);
                     }
                  } else if (aw == 0 && GameCanvas.isPointerHoldIn(fe + 18, fd + 32, 5 * indexSize, indexSize) && GameCanvas.r && GameCanvas.q) {
                     if (Char.be != null) {
                        indexSelect = Char.be.e;
                        indexTitle = 1;
                     }
                  } else if (aw != 0 && aw != 3) {
                     ScrollResult var29;
                     if (aw == 1 && vClan.size() != 0 && ((var29 = ba.updateKeyScrollUpDown()).a || var29.c)) {
                        av = var29.b;
                        this.updateCommandForUI();
                     }
                  } else {
                     ScrollResult var28;
                     if (!cq && ((var28 = ba.updateKeyScrollUpDown()).a || var28.c)) {
                        av = var28.b;
                        indexTitle = aw == 0 ? 2 : 1;
                        if (var28.c) {
                           ba.moveTo(av * ba.h);
                        }
                     }
                  }
               }

               GameCanvas.clearKeyHold();
               GameCanvas.clearKeyPressed();
            }

            if (gv) {
               if (indexTitle == 0) {
                  if (indexTitle == 0 && GameCanvas.n[8]) {
                     indexTitle = 1;
                     av = -1;
                     ba.clear();
                     go.clear();
                  }
               } else {
                  if (av < 0) {
                     av = 0;
                  }

                  if (GameCanvas.n[2]) {
                     if (av == 0) {
                        indexTitle--;
                        av = -1;
                     } else {
                        av--;
                     }

                     ba.moveTo(av * ba.h);
                  } else if (GameCanvas.n[8]) {
                     if (++av >= gm) {
                        av = 0;
                     }

                     ba.moveTo(av * ba.h);
                  }
               }

               ScrollResult var40;
               if (GameCanvas.g && ((var40 = ba.updateKeyScrollUpDown()).a || var40.c)) {
                  av = var40.b;
                  indexTitle = 1;
               }
            }

            this.updateKeyAlert();
            this.updateKeyMessage();
            if (Char.getMyChar().el != null) {
               for (int var39 = 0; var39 < GameCanvas.n.length; var39++) {
                  if (GameCanvas.n[var39]) {
                     Char.getMyChar().el = null;
                     break;
                  }
               }
            }

            if (ChatTextField.update().b && GameCanvas.au != 0) {
               ChatTextField var41 = ChatTextField.update();
               int var9 = GameCanvas.au;
               if (var41.b) {
                  var41.a.keyPress(var9);
               }

               if (var41.a.getTemplate().equals("")) {
                  var41.e.a = TextGame.ah;
               } else {
                  var41.e.a = TextGame.aw;
               }

               GameCanvas.au = 0;
            }

            if (this.ja) {
               GameCanvas.clearKeyHold();
               GameCanvas.clearKeyPressed();
            } else if (!GameCanvas.af.a && !isOpenUI() && !Char.eh) {
               if (GameCanvas.n[10]) {
                  GameCanvas.n[10] = false;
                  doUseHP();
                  GameCanvas.clearKeyPressed();
               }

               if (GameCanvas.n[11]) {
                  GameCanvas.n[11] = false;
                  resetKeyNotRelease();
                  GameCanvas.clearKeyPressed();
               }

               if (GameCanvas.au != 0 && TField.h) {
                  if (GameCanvas.au == 32) {
                     doUseHP();
                     GameCanvas.au = 0;
                     GameCanvas.clearKeyPressed();
                  } else if (GameCanvas.au == 64) {
                     resetKeyNotRelease();
                     GameCanvas.au = 0;
                     GameCanvas.clearKeyPressed();
                  } else if (GameCanvas.au == 48) {
                     resetKeyNotRelease();
                     GameCanvas.au = 0;
                     GameCanvas.clearKeyPressed();
                  } else if (GameCanvas.au == 63) {
                     resetKeyNotRelease();
                     GameCanvas.au = 0;
                     GameCanvas.clearKeyPressed();
                  }
               }

               if (Char.getMyChar().ex == null) {
                  if (!Char.getMyChar().d) {
                     if (Char.getMyChar().statusMe == 1) {
                        if (GameCanvas.n[5]) {
                           GameCanvas.n[5] = false;
                           this.doFire(false);
                        } else if (GameCanvas.o[2]) {
                           if (!Char.getMyChar().ei && !Char.getMyChar().ek) {
                              setCharJump(0);
                           }
                        } else if (GameCanvas.o[1]) {
                           Char.getMyChar().cdir = -1;
                           if (!Char.getMyChar().ei && !Char.getMyChar().ek) {
                              setCharJump(-4);
                           }
                        } else if (GameCanvas.o[3]) {
                           Char.getMyChar().cdir = 1;
                           if (!Char.getMyChar().ei && !Char.getMyChar().ek) {
                              setCharJump(4);
                           }
                        } else if (GameCanvas.o[4]) {
                           if (Char.getMyChar().cdir == 1) {
                              Char.getMyChar().cdir = -1;
                           } else if (!Char.getMyChar().ei && !Char.getMyChar().ek) {
                              Char.getMyChar().statusMe = 2;
                              Char.getMyChar().k = -Char.getMyChar().getSpeed();
                           }
                        } else if (GameCanvas.o[6]) {
                           if (Char.getMyChar().cdir == -1) {
                              Char.getMyChar().cdir = 1;
                           } else if (!Char.getMyChar().ei && !Char.getMyChar().ek) {
                              Char.getMyChar().statusMe = 2;
                              Char.getMyChar().k = Char.getMyChar().getSpeed();
                           }
                        }
                     } else if (Char.getMyChar().statusMe == 2) {
                        if (GameCanvas.n[5]) {
                           GameCanvas.n[5] = false;
                           this.doFire(false);
                        } else if (GameCanvas.o[2]) {
                           Char.getMyChar().l = Char.getMyChar().bj ? -10 : -8;
                           Char.getMyChar().statusMe = 3;
                           Char.getMyChar().m = 0;
                        } else if (GameCanvas.o[1]) {
                           Char.getMyChar().cdir = -1;
                           Char.getMyChar().l = Char.getMyChar().bj ? -10 : -8;
                           Char.getMyChar().k = -4;
                           Char.getMyChar().statusMe = 3;
                           Char.getMyChar().m = 0;
                        } else if (GameCanvas.o[3]) {
                           Char.getMyChar().cdir = 1;
                           Char.getMyChar().l = Char.getMyChar().bj ? -10 : -8;
                           Char.getMyChar().k = 4;
                           Char.getMyChar().statusMe = 3;
                           Char.getMyChar().m = 0;
                        } else if (GameCanvas.o[4]) {
                           if (Char.getMyChar().cdir == 1) {
                              Char.getMyChar().cdir = -1;
                           } else {
                              Char var42 = Char.getMyChar();
                              int var21 = -Char.getMyChar().getSpeed();
                              Char.getMyChar();
                              var42.k = var21;
                           }
                        } else if (GameCanvas.o[6]) {
                           if (Char.getMyChar().cdir == -1) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char var43 = Char.getMyChar();
                              int var22 = Char.getMyChar().getSpeed();
                              Char.getMyChar();
                              var43.k = var22;
                           }
                        }
                     } else if (Char.getMyChar().statusMe == 3) {
                        if (GameCanvas.n[5]) {
                           GameCanvas.n[5] = false;
                           this.doFire(false);
                        }

                        if (!GameCanvas.o[4] && !GameCanvas.o[1]) {
                           if (GameCanvas.o[6] || GameCanvas.o[3]) {
                              if (Char.getMyChar().cdir == -1) {
                                 Char.getMyChar().cdir = 1;
                              } else {
                                 Char.getMyChar().k = Char.getMyChar().getSpeed();
                              }
                           }
                        } else if (Char.getMyChar().cdir == 1) {
                           Char.getMyChar().cdir = -1;
                        } else {
                           Char.getMyChar().k = -Char.getMyChar().getSpeed();
                        }

                        if ((GameCanvas.o[2] || GameCanvas.o[1] || GameCanvas.o[3])
                           && Char.getMyChar().bj
                           && Char.getMyChar().m == 0
                           && Char.getMyChar().l > -4) {
                           Char.getMyChar().m++;
                           Char.getMyChar().l = -7;
                        }
                     } else if (Char.getMyChar().statusMe == 4) {
                        if (GameCanvas.n[5]) {
                           GameCanvas.n[5] = false;
                           this.doFire(false);
                        }

                        if (GameCanvas.n[2]) {
                           GameCanvas.clearKeyPressed();
                        }

                        if (GameCanvas.o[4]) {
                           if (Char.getMyChar().cdir == 1) {
                              Char.getMyChar().cdir = -1;
                           } else {
                              Char.getMyChar().k = -Char.getMyChar().getSpeed();
                           }
                        } else if (GameCanvas.o[6]) {
                           if (Char.getMyChar().cdir == -1) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char.getMyChar().k = Char.getMyChar().getSpeed();
                           }
                        }
                     } else if (Char.getMyChar().statusMe == 10) {
                        if (GameCanvas.n[5]) {
                           GameCanvas.n[5] = false;
                           this.doFire(false);
                        }

                        if (GameCanvas.o[2]) {
                           Char.getMyChar().l = -10;
                           Char.getMyChar().statusMe = 3;
                           Char.getMyChar().m = 0;
                        } else if (GameCanvas.o[4]) {
                           if (Char.getMyChar().cdir == 1) {
                              Char.getMyChar().cdir = -1;
                           } else {
                              Char.getMyChar().k = -5;
                           }
                        } else if (GameCanvas.o[6]) {
                           if (Char.getMyChar().cdir == -1) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char.getMyChar().k = 5;
                           }
                        }
                     } else if (Char.getMyChar().statusMe == 7) {
                        if (GameCanvas.n[5]) {
                           GameCanvas.n[5] = false;
                        }

                        if (GameCanvas.o[4]) {
                           if (Char.getMyChar().cdir == 1) {
                              Char.getMyChar().cdir = -1;
                           } else {
                              Char.getMyChar().k = -Char.getMyChar().getSpeed() + 2;
                           }
                        } else if (GameCanvas.o[6]) {
                           if (Char.getMyChar().cdir == -1) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char.getMyChar().k = Char.getMyChar().getSpeed() - 2;
                           }
                        }
                     } else if (Char.getMyChar().statusMe == 11) {
                        if (GameCanvas.n[5]) {
                           GameCanvas.n[5] = false;
                           this.doFire(false);
                        }

                        if (GameCanvas.o[2]) {
                           Char.getMyChar().l = -10;
                           Char.getMyChar().statusMe = 3;
                           Char.getMyChar().m = 0;
                        }
                     }

                     if (GameCanvas.n[8] && GameCanvas.au != 56) {
                        GameCanvas.n[8] = false;
                        this.doChangeSkill();
                     }
                  } else {
                     this.updateKeyCaptcha();
                  }

                  if (GameCanvas.au != 0) {
                     if (TField.h) {
                        ChatTextField.update().startChat(GameCanvas.au, this, TextGame.oi[0]);
                     } else if (!GameCanvas.c) {
                        ChatTextField.update().startChat(GameCanvas.au, this, TextGame.oi[0]);
                     } else if (GameCanvas.au == 55) {
                        this.gi = true;
                        if (jy[0] != null) {
                           this.doUseSkill(jy[0], true, true);
                        }
                     } else if (GameCanvas.au == 56) {
                        this.gi = true;
                        if (jy[1] != null) {
                           this.doUseSkill(jy[1], true, true);
                        }
                     } else if (GameCanvas.au == 57) {
                        this.gi = true;
                        if (jy[2] != null) {
                           this.doUseSkill(jy[2], true, true);
                        }
                     } else if (GameCanvas.au == 48) {
                        ChatTextField.update().startChat(TextGame.oi[0]);
                     } else if ((GameCanvas.au >= 65 && GameCanvas.au <= 90 || GameCanvas.au >= 97 && GameCanvas.au <= 122)
                        && !ChatTextField.update().b
                        && !isPaintUI()
                        && GameCanvas.aj == null) {
                        ChatTextField.update().startChat(GameCanvas.au, this, TextGame.oi[0]);
                     }

                     GameCanvas.au = 0;
                  }
               }
            }
         }

         if ((GameCanvas.au >= 65 && GameCanvas.au <= 90 || GameCanvas.au >= 97 && GameCanvas.au <= 122)
            && !ChatTextField.update().b
            && !isPaintUI()
            && GameCanvas.aj == null) {
            ChatTextField.update().startChat(GameCanvas.au, this, TextGame.oi[0]);
            GameCanvas.au = 0;
         }

         GameCanvas.clearKeyPressed();
      }
   }

   private void resetAuto() {
      fb = 0;
      this.fc = Char.getMyChar().ei = false;
   }

   public static void resetKeyNotRelease() {
      if (!Char.getMyChar().doUsePotion(17)) {
         for (int var0 = 0; var0 < Char.getMyChar().arrItemBag.length; var0++) {
            if (Char.getMyChar().arrItemBag[var0] != null && Char.getMyChar().arrItemBag[var0].template.type == 17) {
               InfoMe.addInfo(TextGame.my);
               return;
            }
         }

         if (fb != 1) {
            InfoMe.addInfo(TextGame.mz);
         }
      }
   }

   public static void doUseHP() {
      int var0 = (int)(System.currentTimeMillis() / 1000L);

      for (int var1 = 0; var1 < Char.getMyChar().by.size(); var1++) {
         Effect var2;
         if ((var2 = (Effect)Char.getMyChar().by.elementAt(var1)).e.a == 21 && var2.c - (var0 - var2.b) >= 2) {
            return;
         }
      }

      if (!Char.getMyChar().doUsePotion(16)) {
         for (int var3 = 0; var3 < Char.getMyChar().arrItemBag.length; var3++) {
            if (Char.getMyChar().arrItemBag[var3] != null && Char.getMyChar().arrItemBag[var3].template.type == 16) {
               InfoMe.addInfo(TextGame.my);
               return;
            }
         }

         if (fb != 1) {
            InfoMe.addInfo(TextGame.na);
         }
      }
   }

   private static boolean isMobSameParty() {
      return Char.getMyChar().mobFocus == null
         ? false
         : Char.getMyChar().mobFocus.getTemplate().e == 142 && Char.getMyChar().cTypePk == 4
            || Char.getMyChar().mobFocus.getTemplate().e == 143 && Char.getMyChar().cTypePk == 5
            || Char.getMyChar().mobFocus.getTemplate().e == 143 && Char.getMyChar().cTypePk == 6;
   }

   private void doFire(boolean var1) {
      if (Char.getMyChar().statusMe != 14) {
         boolean var2;
         if (!InfoDlg.c && !Char.getMyChar().ej && !Char.eh && !Char.getMyChar().ek) {
            if (Char.getMyChar().mobFocus == null
               || (Char.getMyChar().mobFocus.s != 97 || Char.getMyChar().cTypePk != 4)
                  && (Char.getMyChar().mobFocus.s != 98 || Char.getMyChar().cTypePk != 4)
                  && (Char.getMyChar().mobFocus.s != 96 || Char.getMyChar().cTypePk != 5)
                  && (Char.getMyChar().mobFocus.s != 99 || Char.getMyChar().cTypePk != 5)
                  && (Char.getMyChar().mobFocus.s != 200 || Char.getMyChar().cTypePk != 4)
                  && (Char.getMyChar().mobFocus.s != 199 || Char.getMyChar().cTypePk != 5)
                  && (Char.getMyChar().mobFocus.s != 198 || Char.getMyChar().cTypePk != 6)) {
               if (Char.getMyChar().myskill != null && Char.getMyChar().myskill.template.type == 2 && Char.getMyChar().npcFocus == null) {
                  var2 = checkSkillValid();
               } else {
                  label367:
                  if (Char.getMyChar().ex == null
                     && (Char.getMyChar().charFocus == null || !Char.getMyChar().charFocus.isNhanbanz())
                     && (
                        Char.getMyChar().mobFocus != null
                           || Char.getMyChar().npcFocus != null
                           || Char.getMyChar().charFocus != null
                           || Char.getMyChar().itemFocus != null
                     )) {
                     if (Char.getMyChar().mobFocus != null) {
                        if (Char.getMyChar().myskill == null) {
                           var2 = false;
                           break label367;
                        }

                        if (Char.getMyChar().arrItemBody[1] == null) {
                           InfoMe.addInfo(TextGame.oc);
                           var2 = false;
                           break label367;
                        }

                        if (Char.getMyChar().mobFocus.status == 1 || Char.getMyChar().mobFocus.status == 0 || Char.getMyChar().myskill.template.type == 4) {
                           var2 = false;
                           break label367;
                        }

                        if (!checkSkillValid()) {
                           var2 = false;
                           break label367;
                        }

                        if (Char.getMyChar().cx1 < Char.getMyChar().mobFocus.x1) {
                           Char.getMyChar().cdir = 1;
                        } else {
                           Char.getMyChar().cdir = -1;
                        }

                        int var8 = Math.abs(Char.getMyChar().cx1 - Char.getMyChar().mobFocus.x1);
                        int var13 = Math.abs(Char.getMyChar().cy1 - Char.getMyChar().mobFocus.y1);
                        Char.getMyChar().k = 0;
                        if (Char.getMyChar().isUseLongRangeWeapon()) {
                           if (var8 > Char.getMyChar().myskill.ngang() || var13 > Char.getMyChar().myskill.cao()) {
                              Char.getMyChar().el = new MovePoint(Char.getMyChar().mobFocus.x1, Char.getMyChar().cy1);
                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                              var2 = false;
                              break label367;
                           }

                           GameCanvas.clearKeyHold();
                           GameCanvas.clearKeyPressed();
                        } else if ((
                              Char.getMyChar().myskill.template.id == 24
                                 || Char.getMyChar().myskill.template.id == 40
                                 || Char.getMyChar().myskill.template.id == 42
                           )
                           && var8 <= Char.getMyChar().myskill.ngang()
                           && var13 <= Char.getMyChar().myskill.cao()) {
                           GameCanvas.clearKeyHold();
                           GameCanvas.clearKeyPressed();
                           Char.getMyChar().k = 0;
                        } else {
                           if (var8 > Char.getMyChar().myskill.ngang()
                              || var13 > Char.getMyChar().myskill.cao()
                              || Char.getMyChar().cy1 < Char.getMyChar().mobFocus.y1 - 10) {
                              Char.getMyChar().el = new MovePoint(Char.getMyChar().mobFocus.x1 + Char.getMyChar().mobFocus.dir * 12, Char.getMyChar().cy1);
                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                              var2 = false;
                              break label367;
                           }

                           GameCanvas.clearKeyHold();
                           GameCanvas.clearKeyPressed();
                           Char.getMyChar().k = 0;
                        }
                     } else {
                        if (Char.getMyChar().npcFocus != null) {
                           if (Char.getMyChar().cx1 < Char.getMyChar().npcFocus.cx1) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char.getMyChar().cdir = -1;
                           }

                           if (Char.getMyChar().cx1 < Char.getMyChar().npcFocus.cx1) {
                              Char.getMyChar().npcFocus.cdir = -1;
                           } else {
                              Char.getMyChar().npcFocus.cdir = 1;
                           }

                           int var7 = Math.abs(Char.getMyChar().cx1 - Char.getMyChar().npcFocus.cx1);
                           int var12 = Math.abs(Char.getMyChar().cy1 - Char.getMyChar().npcFocus.cy1);
                           if (var7 < 60 && var12 < 40) {
                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                              if (Char.getMyChar().npcFocus.npcTemplate.npcTemplateId == 13) {
                                 InfoDlg.showWait();
                                 Service.gI().openUIZone();
                              } else {
                                 Service.gI().openMenu(Char.getMyChar().npcFocus.npcTemplate.npcTemplateId);
                                 InfoDlg.showWait();
                              }
                           } else {
                              Char.getMyChar().el = new MovePoint(Char.getMyChar().npcFocus.cx1, Char.getMyChar().cy1);
                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                           }

                           var2 = false;
                           break label367;
                        }

                        if (Char.getMyChar().charFocus != null) {
                           if (Char.getMyChar().cx1 < Char.getMyChar().charFocus.cx1) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char.getMyChar().cdir = -1;
                           }

                           int var6 = Math.abs(Char.getMyChar().cx1 - Char.getMyChar().charFocus.cx1);
                           int var11 = Math.abs(Char.getMyChar().cy1 - Char.getMyChar().charFocus.cy1);
                           if (!Char.getMyChar().isMeCanAttackOtherPlayer(Char.getMyChar().charFocus)) {
                              if (var6 < 60 && var11 < 40 && Char.getMyChar().charFocus.idChar >= 0) {
                                 GameCanvas.clearKeyHold();
                                 if (Char.getMyChar().charFocus.statusMe != 14 && Char.getMyChar().charFocus.statusMe != 5 && TileMap.bgID == 1) {
                                    var2 = false;
                                    break label367;
                                 }

                                 if (!this.gi) {
                                    MyVector var5;
                                    (var5 = new MyVector()).addElement(new Command1(TextGame.nb[6], 110397));
                                    var5.addElement(new Command1(TextGame.nb[4], 110391));
                                    if ((Char.getMyChar().ctypeClan == 4 || Char.getMyChar().ctypeClan == 3 || Char.getMyChar().ctypeClan == 2)
                                       && Char.getMyChar().charFocus.cClanName.equals("")) {
                                       var5.addElement(new Command1(TextGame.nb[8], 110398));
                                    }

                                    if ((
                                          Char.getMyChar().charFocus.ctypeClan == 4
                                             || Char.getMyChar().charFocus.ctypeClan == 3
                                             || Char.getMyChar().charFocus.ctypeClan == 2
                                       )
                                       && Char.getMyChar().cClanName.equals("")) {
                                       var5.addElement(new Command1(TextGame.nb[9], 110399));
                                    }

                                    var5.addElement(new Command1(TextGame.nb[7], 12004, Char.getMyChar().charFocus.cName));
                                    if (Char.getMyChar().nClass.a == 6) {
                                       var5.addElement(new Command1(TextGame.nb[11] + ": " + (!Char.dq ? TextGame.aq : TextGame.ar), 1103991));
                                    }

                                    if (Char.getMyChar().charFocus.statusMe != 14 && Char.getMyChar().charFocus.statusMe != 5) {
                                       var5.addElement(new Command1(TextGame.nb[0], 110392));
                                       var5.addElement(new Command1(TextGame.nb[1], 110393));
                                       var5.addElement(new Command1(TextGame.nb[2], 110394));
                                    } else if (Char.getMyChar().myskill.template.type == 4) {
                                       var5.addElement(new Command1(TextGame.nb[5], 110395));
                                    }

                                    var5.addElement(new Command1(TextGame.nb[3], 110396));
                                    GameCanvas.af.startAt(var5);
                                    GameCanvas.af.e = 5;
                                 }

                                 this.gi = false;
                              } else {
                                 Char.getMyChar().el = new MovePoint(Char.getMyChar().charFocus.cx1, Char.getMyChar().cy1);
                                 GameCanvas.clearKeyHold();
                                 GameCanvas.clearKeyPressed();
                              }

                              var2 = false;
                              break label367;
                           }

                           if (Char.getMyChar().myskill == null) {
                              var2 = false;
                              break label367;
                           }

                           if (Char.getMyChar().arrItemBody[1] == null) {
                              InfoMe.addInfo(TextGame.oc);
                              var2 = false;
                              break label367;
                           }

                           if (!checkSkillValid()) {
                              var2 = false;
                              break label367;
                           }

                           if (Char.getMyChar().cx1 < Char.getMyChar().charFocus.cx1) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char.getMyChar().cdir = -1;
                           }

                           Char.getMyChar().k = 0;
                           if (Char.getMyChar().isUseLongRangeWeapon()) {
                              if (var6 > Char.getMyChar().myskill.ngang() || var11 > Char.getMyChar().myskill.cao()) {
                                 Char.getMyChar().el = new MovePoint(Char.getMyChar().charFocus.cx1, Char.getMyChar().cy1);
                                 GameCanvas.clearKeyHold();
                                 GameCanvas.clearKeyPressed();
                                 var2 = false;
                                 break label367;
                              }

                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                           } else if ((
                                 Char.getMyChar().myskill.template.id == 24
                                    || Char.getMyChar().myskill.template.id == 40
                                    || Char.getMyChar().myskill.template.id == 42
                              )
                              && var6 <= Char.getMyChar().myskill.ngang()
                              && var11 <= Char.getMyChar().myskill.cao()) {
                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                              Char.getMyChar().k = 0;
                           } else {
                              if (var6 > Char.getMyChar().myskill.ngang()
                                 || var11 > Char.getMyChar().myskill.cao()
                                 || Char.getMyChar().cy1 < Char.getMyChar().charFocus.cy1) {
                                 Char.getMyChar().el = new MovePoint(
                                    Char.getMyChar().charFocus.cx1 + Char.getMyChar().charFocus.cdir * 12, Char.getMyChar().cy1
                                 );
                                 GameCanvas.clearKeyHold();
                                 GameCanvas.clearKeyPressed();
                                 var2 = false;
                                 break label367;
                              }

                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                              Char.getMyChar().k = 0;
                           }
                        } else if (Char.getMyChar().itemFocus != null) {
                           if (Char.getMyChar().statusMe != 1) {
                              var2 = false;
                              break label367;
                           }

                           if (Char.getMyChar().cx1 < Char.getMyChar().itemFocus.x) {
                              Char.getMyChar().cdir = 1;
                           } else {
                              Char.getMyChar().cdir = -1;
                           }

                           int var3 = Math.abs(Char.getMyChar().cx1 - Char.getMyChar().itemFocus.x);
                           int var4 = Math.abs(Char.getMyChar().cy1 - Char.getMyChar().itemFocus.y);
                           if ((var3 > 35 || var4 >= 35) && (fb == 0 || var3 > 48 || var4 > 48)) {
                              Char.getMyChar().el = new MovePoint(Char.getMyChar().itemFocus.x, Char.getMyChar().cy1);
                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                           } else {
                              GameCanvas.clearKeyHold();
                              GameCanvas.clearKeyPressed();
                              Service.gI().pickItem(Char.getMyChar().itemFocus.itemMapID);
                           }

                           var2 = false;
                           break label367;
                        }
                     }

                     var2 = true;
                  } else {
                     var2 = false;
                  }
               }
            } else {
               var2 = false;
            }
         } else {
            var2 = false;
         }

         if (var2) {
            if (isMobSameParty()) {
               MyVector var10;
               (var10 = new MyVector()).addElement(new Command1(TextGame.ru, 151301));
               GameCanvas.af.startAt(var10);
               return;
            }

            if (Char.getMyChar().mobFocus != null && Char.getMyChar().mobFocus.getTemplate().e == 144 && TileMap.mapID == 130) {
               MyVector var9;
               (var9 = new MyVector()).addElement(new Command1(TextGame.ry, 151301));
               GameCanvas.af.startAt(var9);
               return;
            }

            Char.getMyChar().setSkillPaint(aa[Char.getMyChar().myskill.template.id], 0);
            Char.getMyChar().fl = var1;
            if (Char.getMyChar().bo) {
               Char.getMyChar().bo = false;
               Char.getMyChar().dz = System.currentTimeMillis();
               if (Char.getMyChar().em >= 500) {
                  ServerEffect.addServerEffect(60, Char.getMyChar(), 1);
               }
            }

            if (Char.getMyChar().isHaveMoto() && !Char.getMyChar().bp) {
               Char.getMyChar().bn = false;
               Char.getMyChar().bp = true;
               ServerEffect.addServerEffect(60, Char.getMyChar(), 1);
            }

            if (Char.getMyChar().isHaveNewMount() && !Char.getMyChar().bp) {
               Char.getMyChar().bq = false;
               Char.getMyChar().bp = true;
               ServerEffect.addServerEffect(60, Char.getMyChar(), 1);
            }
         }
      }

      if (!var1) {
         Char.getMyChar().fk = Char.getMyChar().myskill;
      }
   }

   private void doChangeSkill() {
      this.ki = 0;

      for (int var1 = 0; var1 < jz.length; var1++) {
         if (jz[var1] != null) {
            this.ki++;
         }
      }

      if (this.ki <= 1) {
         InfoMe.isEmpty();
      } else {
         if (!ha || this.kj == -1) {
            ha = true;

            for (int var2 = 0; var2 < jz.length; var2++) {
               if (jz[var2] == Char.getMyChar().myskill) {
                  this.kj = var2;
                  break;
               }
            }
         }

         this.kj++;
         if (this.kj >= jz.length) {
            this.kj = 0;
         }

         if (jz[this.kj] == null) {
            this.kj = 0;
         }

         super.b = new Command1("", 11059);
      }
   }

   public final void doUseSkill(Skill var1, boolean var2, boolean var3) {
      this.kj = -1;
      if (var1 != null) {
         if (var1.template.type == 4 && Char.getMyChar().charFocus != null) {
            if (Char.getMyChar().charFocus.isNhanbanz()) {
               return;
            }

            if (Char.getMyChar().charFocus.statusMe == 14 || Char.getMyChar().charFocus.statusMe == 5) {
               Service.gI().buffLive(Char.getMyChar().charFocus.idChar);
               if ((TileMap.tileTypeAtPixel(Char.getMyChar().cx1, Char.getMyChar().cy1) & 2) == 2) {
                  Char.getMyChar().setSkillPaint(aa[49], 0);
               } else {
                  Char.getMyChar().setSkillPaint(aa[49], 1);
               }
            }
         } else {
            Service.gI().selectSkill(var1.template.id);
         }
      }

      if (var1.template.type != 2) {
         this.resetButton();
      }

      if (var1 != null) {
         Char.getMyChar().myskill = var1;
         if (var1.template.type == 1 && Code.mode != null) {
            Auto.my_skill = var1;
         }

         if (Char.getMyChar().npcFocus == null && var1.template.type != 4) {
            this.doFire(var2);
         }
      }
   }

   public static void sortList(int var0) {
      MyVector var1 = var0 == 0 ? vFriend : vEnemies;

      for (int var2 = 0; var2 < var1.size() - 1; var2++) {
         Friend var3 = (Friend)var1.elementAt(var2);

         for (int var4 = var2 + 1; var4 < var1.size(); var4++) {
            Friend var5;
            if ((var5 = (Friend)var1.elementAt(var4)).b > var3.b) {
               Friend var7 = var3;
               var3 = var5;
               var1.setElementAt(var5, var2);
               var1.setElementAt(var7, var4);
            } else if (var5.b == var3.b && var3.a.compareTo(var5.a) > 0) {
               Friend var8 = var3;
               var3 = var5;
               var1.setElementAt(var5, var2);
               var1.setElementAt(var8, var4);
            }
         }
      }
   }

   public static void sortClan() {
      for (int var0 = 0; var0 < vClan.size() - 1; var0++) {
         Member var1 = (Member)vClan.elementAt(var0);

         for (int var2 = var0 + 1; var2 < vClan.size(); var2++) {
            Member var3 = (Member)vClan.elementAt(var2);
            if (gr && !gs) {
               if (var3.e && !var1.e) {
                  Member var24 = var1;
                  var1 = var3;
                  vClan.setElementAt(var3, var0);
                  vClan.setElementAt(var24, var2);
               } else if (var3.e && var1.e) {
                  if (var3.c > var1.c) {
                     Member var19 = var1;
                     var1 = var3;
                     vClan.setElementAt(var3, var0);
                     vClan.setElementAt(var19, var2);
                  } else if (var3.c == var1.c) {
                     if (var3.f > var1.f) {
                        Member var20 = var1;
                        var1 = var3;
                        vClan.setElementAt(var3, var0);
                        vClan.setElementAt(var20, var2);
                     } else if (var1.f == var3.f) {
                        if (var3.g > var1.g) {
                           Member var21 = var1;
                           var1 = var3;
                           vClan.setElementAt(var3, var0);
                           vClan.setElementAt(var21, var2);
                        } else if (var1.g == var3.g) {
                           if (var3.b > var1.b) {
                              Member var22 = var1;
                              var1 = var3;
                              vClan.setElementAt(var3, var0);
                              vClan.setElementAt(var22, var2);
                           } else if (var1.b == var3.b && var1.d.compareTo(var3.d) > 0) {
                              Member var23 = var1;
                              var1 = var3;
                              vClan.setElementAt(var3, var0);
                              vClan.setElementAt(var23, var2);
                           }
                        }
                     }
                  }
               }
            } else if (gs) {
               if (gr) {
                  if (var3.e && !var1.e) {
                     Member var9 = var1;
                     var1 = var3;
                     vClan.setElementAt(var3, var0);
                     vClan.setElementAt(var9, var2);
                  } else if (var3.e && var1.e) {
                     if (var3.g > var1.g) {
                        Member var5 = var1;
                        var1 = var3;
                        vClan.setElementAt(var3, var0);
                        vClan.setElementAt(var5, var2);
                     } else if (var1.g == var3.g) {
                        if (var3.f > var1.f) {
                           Member var6 = var1;
                           var1 = var3;
                           vClan.setElementAt(var3, var0);
                           vClan.setElementAt(var6, var2);
                        } else if (var1.f == var3.f) {
                           if (var3.c > var1.c) {
                              Member var7 = var1;
                              var1 = var3;
                              vClan.setElementAt(var3, var0);
                              vClan.setElementAt(var7, var2);
                           } else if (var3.c == var1.c && var1.b == var3.b && var1.d.compareTo(var3.d) > 0) {
                              Member var8 = var1;
                              var1 = var3;
                              vClan.setElementAt(var3, var0);
                              vClan.setElementAt(var8, var2);
                           }
                        }
                     }
                  }
               } else if (var3.g > var1.g) {
                  Member var10 = var1;
                  var1 = var3;
                  vClan.setElementAt(var3, var0);
                  vClan.setElementAt(var10, var2);
               } else if (var1.g == var3.g) {
                  if (var3.f > var1.f) {
                     Member var11 = var1;
                     var1 = var3;
                     vClan.setElementAt(var3, var0);
                     vClan.setElementAt(var11, var2);
                  } else if (var1.f == var3.f) {
                     if (var3.c > var1.c) {
                        Member var12 = var1;
                        var1 = var3;
                        vClan.setElementAt(var3, var0);
                        vClan.setElementAt(var12, var2);
                     } else if (var3.c == var1.c && var1.b == var3.b && var1.d.compareTo(var3.d) > 0) {
                        Member var13 = var1;
                        var1 = var3;
                        vClan.setElementAt(var3, var0);
                        vClan.setElementAt(var13, var2);
                     }
                  }
               }
            } else if (var3.c > var1.c) {
               Member var14 = var1;
               var1 = var3;
               vClan.setElementAt(var3, var0);
               vClan.setElementAt(var14, var2);
            } else if (var3.c == var1.c) {
               if (var3.f > var1.f) {
                  Member var15 = var1;
                  var1 = var3;
                  vClan.setElementAt(var3, var0);
                  vClan.setElementAt(var15, var2);
               } else if (var1.f == var3.f) {
                  if (var3.g > var1.g) {
                     Member var16 = var1;
                     var1 = var3;
                     vClan.setElementAt(var3, var0);
                     vClan.setElementAt(var16, var2);
                  } else if (var1.g == var3.g) {
                     if (var3.b > var1.b) {
                        Member var17 = var1;
                        var1 = var3;
                        vClan.setElementAt(var3, var0);
                        vClan.setElementAt(var17, var2);
                     } else if (var1.b == var3.b && var1.d.compareTo(var3.d) > 0) {
                        Member var18 = var1;
                        var1 = var3;
                        vClan.setElementAt(var3, var0);
                        vClan.setElementAt(var18, var2);
                     }
                  }
               }
            }
         }
      }
   }

   public static void sortSkill() {
      for (int var0 = 0; var0 < Char.getMyChar().vSkillFight.size() - 1; var0++) {
         Skill var1 = (Skill)Char.getMyChar().vSkillFight.elementAt(var0);

         for (int var2 = var0 + 1; var2 < Char.getMyChar().vSkillFight.size(); var2++) {
            Skill var3;
            if ((var3 = (Skill)Char.getMyChar().vSkillFight.elementAt(var2)).template.id < var1.template.id) {
               Skill var5 = var1;
               var1 = var3;
               Char.getMyChar().vSkillFight.setElementAt(var3, var0);
               Char.getMyChar().vSkillFight.setElementAt(var5, var2);
            }
         }
      }
   }

   private static void setCharJump(int var0) {
      Char.getMyChar().l = Char.getMyChar().bj ? -10 : -8;
      Char.getMyChar().k = var0;
      Char.getMyChar().statusMe = 3;
      Char.getMyChar().m = 0;
   }

   @Override
   public final void loadSplashScr() {
      for (int var1 = 0; var1 < x.size(); var1++) {
         TimecountDown var2;
         if ((var2 = (TimecountDown)x.elementAt(var1)) != null) {
            var2.update();
            if (var2.c) {
               x.removeElement(var2);
            }
         }
      }

      if (aw == 4 && GameCanvas.g && mScreen.getCmdPointerLast(this.gg) && this.gg != null && super.b == null) {
         GameCanvas.r = false;
         GameCanvas.n[5] = false;
         mScreen.g = -1;
         this.gg.performAction();
      }

      if (GameCanvas.w % 200 == 0) {
         Char.SetRemove();
      }

      if (ez != 0 && !GameCanvas.a) {
         if (Code.mode == null) {
            p = p + NinjaUtil.random(-7, 7);
            if (++fa > 20) {
               ez = 0;
               fa = 0;
            }
         } else {
            ez = 0;
            fa = 0;
         }
      } else if (p != r || q != s) {
         if (Code.mode == null) {
            if (!ex) {
               fv = r - p << 2;
               fw = s - q << 2;
            } else {
               fv = r - p << 1;
               fw = s - q << 2;
            }

            ft = ft + fv;
            p = p + (ft >> 4);
            ft &= 15;
            fu = fu + fw;
            q = q + (fu >> 4);
            fu &= 15;
         } else {
            p = r;
            q = s;
         }

         if (p < 24) {
            p = 24;
         }

         if (p > fx) {
            p = fx;
         }

         if (q < 0) {
            q = 0;
         }

         if (q > fy) {
            q = fy;
         }
      }

      if ((gssx = p / TileMap.size - 1) < 0) {
         gssx = 0;
      }

      gssy = q / TileMap.size;
      gssxe = gssx + fq;
      gssye = gssy + fr;
      if (gssy < 0) {
         gssy = 0;
      }

      if (gssye > TileMap.tmh - 1) {
         gssye = TileMap.tmh - 1;
      }

      if ((TileMap.y = (Char.getMyChar().cx1 - 2 * i) / TileMap.size) < 0) {
         TileMap.y = 0;
      }

      if (TileMap.y + TileMap.ac > TileMap.tmw) {
         TileMap.y = TileMap.tmw - TileMap.ac;
      }

      if ((TileMap.aa = (Char.getMyChar().cy1 - 2 * j) / TileMap.size) < 0) {
         TileMap.aa = 0;
      }

      if (TileMap.aa + TileMap.ad > TileMap.tmh) {
         TileMap.aa = TileMap.tmh - TileMap.ad;
      }

      ba.updatecm();
      go.updatecm();
      ChatTextField var11;
      if ((var11 = ChatTextField.update()).b) {
         var11.a.checkTimeUseData();
         if (var11.a.ij) {
            var11.a.ij = false;
            var11.c.onChatFromMe(var11.a.getTemplate(), var11.i);
            var11.a.setTemplate("");
            var11.e.a = "Đóng";
         }
      }

      if (kg >= 0) {
         kg--;
      }

      TileMap.updateCmMiniMap();
      TileMap.loadMusicBackground();
      GameCanvas.gI();
      GameCanvas.getTemplate();
      if (GameCanvas.d) {
         MyVector var4 = new MyVector();
         long var5 = System.currentTimeMillis();

         for (int var3 = 0; var3 < vCharInMap.size(); var3++) {
            Char var7;
            (var7 = (Char)vCharInMap.elementAt(var3)).update();
            if (var7.isPaint()) {
               if (var7.fj && var5 - var7.e > 10000L && var5 - this.kk > 10000L) {
                  var7.fj = false;
                  var7.e = var5;
                  var4.addElement(var7);
               }
            } else {
               var7.e = var5;
               var7.fj = true;
            }
         }

         if (var4.size() > 0) {
            Service.gI().requestPlayerInfo(var4);
            this.kk = var5;
         }
      } else {
         for (int var12 = 0; var12 < vCharInMap.size(); var12++) {
            ((Char)vCharInMap.elementAt(var12)).update();
         }
      }

      Char.getMyChar().update();
      if (Char.getMyChar().cHP <= 0 && TileMap.phong_af && !AutoUtil.isReviving) {
         TileMap.wakeMapLoad();
      }

      if (Char.getMyChar().statusMe == 1 && GameCanvas.w % 100 == 0) {
         System.gc();
      }

      for (int var13 = 0; var13 < vMob.size(); var13++) {
         ((Mob)vMob.elementAt(var13)).update();
      }

      for (int var14 = 0; var14 < vNpc.size(); var14++) {
         ((Npc)vNpc.elementAt(var14)).update();
      }

      GameCanvas.gI().updateWaterSplash();

      for (int var8 = 0; var8 < 5; var8++) {
         if (lo[var8] != -1) {
            lo[var8] = lo[var8] + Res.abs(ln[var8]);
            if (lo[var8] > 30) {
               lo[var8] = -1;
            }

            lk[var8] = lk[var8] + lm[var8];
            ll[var8] = ll[var8] + ln[var8];
         }
      }

      for (int var9 = 0; var9 < vLanterns.size(); var9++) {
         Lanterns var23;
         Lanterns var27 = var23 = (Lanterns)vLanterns.elementAt(var9);
         var27.b = var27.b - var23.c;
         if (var23.d - var23.b > 150) {
            var23.e = true;
         }

         if (((Lanterns)vLanterns.elementAt(var9)).e) {
            vLanterns.removeElementAt(var9);
         }
      }

      for (int var10 = 0; var10 < 2; var10++) {
         if (ls[var10] != -1) {
            ls[var10]++;
            lq[var10] = lq[var10] + (lu[var10] << 2);
            lr[var10]--;
            if (ls[var10] >= 6) {
               ls[var10] = -1;
            } else {
               lt[var10] = (ls[var10] >> 1) % 3;
            }
         }
      }

      if (aw != -1) {
         if (of != og) {
            oi = og - of << 2;
            oh = oh + oi;
            of = of + (oh >> 4);
            oh &= 15;
         }

         if (Math.abs(og - of) < 15 && of < 0) {
            og = 0;
         }

         if (Math.abs(og - of) < 15 && of > 0) {
            og = 0;
         }
      }

      GameCanvas.updateBG();

      for (int var15 = 0; var15 < vMobAttack.size(); var15++) {
         ((MobAttack)vMobAttack.elementAt(var15)).update();
      }

      for (int var16 = 0; var16 < vItemMap.size(); var16++) {
         ItemMap var24;
         if ((var24 = (ItemMap)vItemMap.elementAt(var16)).status == 2 && var24.x == var24.xEnd && var24.y == var24.yEnd) {
            vItemMap.removeElement(var24);
            if (Char.getMyChar().itemFocus != null && Char.getMyChar().itemFocus.equals(var24)) {
               Char.getMyChar().itemFocus = null;
            }
         } else if (var24.status <= 0) {
            var24.status = (byte)(var24.status - 4);
            if (var24.status < -12) {
               var24.y -= 12;
               var24.status = 1;
            }
         } else {
            if (var24.vx == 0) {
               var24.x = var24.xEnd;
            }

            if (var24.vy == 0) {
               var24.y = var24.yEnd;
            }

            if (var24.x != var24.xEnd) {
               var24.x = var24.x + var24.vx;
               if (var24.vx > 0 && var24.x > var24.xEnd || var24.vx < 0 && var24.x < var24.xEnd) {
                  var24.x = var24.xEnd;
               }
            }

            if (var24.y != var24.yEnd) {
               var24.y = var24.y + var24.vy;
               if (var24.vy > 0 && var24.y > var24.yEnd || var24.vy < 0 && var24.y < var24.yEnd) {
                  var24.y = var24.yEnd;
               }
            }
         }

         if (var24.k && System.currentTimeMillis() - var24.l >= 12000L) {
            var24.k = false;
         }
      }

      for (int var17 = 0; var17 < vMobSoul.size(); var17++) {
         ((MobSoul)vMobSoul.elementAt(var17)).update();
      }

      if ((TileMap.tmw * TileMap.sizeMiniMap >= TileMap.wMiniMap || TileMap.tmh * TileMap.sizeMiniMap >= TileMap.hMiniMap)
         && System.currentTimeMillis() / 100L > 20L) {
         TileMap.updateMiniMap();
      }

      for (int var18 = Effect2.b.size() - 1; var18 >= 0; var18--) {
         Effect2.a.removeElement(Effect2.b.elementAt(var18));
         Effect2.b.removeElementAt(var18);
      }

      for (int var19 = 0; var19 < Effect2.a.size(); var19++) {
         ((Effect2)Effect2.a.elementAt(var19)).update();
      }

      for (int var20 = 0; var20 < Effect2.c.size(); var20++) {
         ((Effect2)Effect2.c.elementAt(var20)).update();
      }

      for (int var21 = 0; var21 < Effect2.d.size(); var21++) {
         ((Effect2)Effect2.d.elementAt(var21)).update();
      }

      for (int var22 = 0; var22 < Mob.vEggMonter.size(); var22++) {
         EggMonters var25;
         if ((var25 = (EggMonters)Mob.vEggMonter.elementAt(var22)) != null) {
            if (var25.isPaint()) {
               if (var25.d == 0) {
                  var25.e++;
                  var25.b = var25.b + var25.e;
                  var25.c++;
                  if (var25.c > 3) {
                     var25.c = 0;
                  }

                  if ((TileMap.tileTypeAtPixel(var25.a, var25.b) & 2) == 2) {
                     var25.d = 1;
                     var25.e = 0;
                  }
               } else if (var25.d == 1) {
                  var25.c++;
                  if (var25.c > 6) {
                     var25.c = 6;
                     EggMonters.f.status = 5;
                  }
               }
            }

            if (var25.c == 6) {
               if (EggMonters.f != null) {
                  EggMonters.f.status = 5;
               }

               Mob.vEggMonter.removeElementAt(var22);
            }
         }
      }

      SmallImage.checkTimeUseImg();
      if (this.dm >= 0 && vCharInMap.size() > 0) {
         int var26;
         if ((var26 = Char.getIndexChar(this.dm)) >= 0 && var26 < vCharInMap.size()) {
            Char var28;
            if ((var28 = (Char)vCharInMap.elementAt(var26)) != null && Char.isInScreen(var28) && !var28.isNhanbanz()) {
               Char.getMyChar().mobFocus = null;
               Char.getMyChar().deFocusNPC();
               Char.getMyChar().itemFocus = null;
               Char.getMyChar();
               Char.fg = true;
               Char.getMyChar().charFocus = var28;
            }
         } else {
            this.dm = -1;
            Char.getMyChar().charFocus = null;
         }
      } else {
         this.dm = -1;
      }

      Info.update();
      InfoMe.update();
      if (currentCharViewInfo != null && currentCharViewInfo.idChar != Char.getMyChar().idChar) {
         currentCharViewInfo.update();
      }

      this.kl++;
      if (this.kl > 3) {
         this.kl = 0;
      }

      if (gu) {
         indexSize = 40;
      } else {
         indexSize = 28;
      }

      EffectAuto.checkTimeUseImg();
      EffectAuto.checkTimeUseData();
      if (GameCanvas.isKiemduyet_info && GameCanvas.regScr != null) {
         GameCanvas.regScr.update();
      }
   }

   private static void paintTime(mGraphics var0) {
      for (int var1 = 0; var1 < x.size(); var1++) {
         TimecountDown var2;
         if ((var2 = (TimecountDown)x.elementAt(var1)) != null) {
            var2.paint(var0, GameCanvas.aa, km + var1 * 18 + 15);
         }
      }
   }

   private static void paintWebsite(mGraphics var0) {
      resetTranslate(var0);
      mFont var1;
      switch (websiteColorTick / 10) {
         case 0:
            var1 = mFont.l;
            break;
         case 1:
            var1 = mFont.m;
            break;
         case 2:
            var1 = mFont.h;
            break;
         case 3:
            var1 = mFont.j;
            break;
         case 4:
            var1 = mFont.i;
            break;
         default:
            var1 = mFont.n;
      }

      int var2 = GameCanvas.g ? mf : me;
      int var3 = mc + var2 + 15;
      int var4 = md + 13;
      var1.drawString(var0, "nsotien.com", var3, var4, 0, mFont.k);
      if (++websiteColorTick >= 60) {
         websiteColorTick = 0;
      }
   }

   @Override
   public final void paint(mGraphics var1) {
      if (Char.eg) {
         var1.setColor(0);
         var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
         mFont.d.drawString(var1, TextGame.ed, GameCanvas.ac, GameCanvas.ad + 20, 2);
         GameCanvas.paintShukiren(GameCanvas.ac, GameCanvas.ad, var1, false);
      } else {
         if (Code.shouldRenderBackground()) {
            GameCanvas.paint(var1);
         } else {
            var1.setColor(0);
            var1.fillRect(0, 0, GameCanvas.aa, GameCanvas.ab);
         }

         var1.translate(-p, -q);
         if (Code.shouldRenderItemTree()) {
            for (int var2 = 0; var2 < ep.size(); var2++) {
               ((ItemTree)ep.elementAt(var2)).paint(var1);
            }
         }

         if (Code.shouldRenderTilemap()) {
            TileMap.paintTilemapLOW(var1);
         }

         if (Code.shouldRenderItemTree()) {
            for (int var19 = 0; var19 < eq.size(); var19++) {
               ((ItemTree)eq.elementAt(var19)).paint(var1);
            }
         }

         if (Code.shouldRenderMobs()) {
            for (int var20 = 0; var20 < vMob.size(); var20++) {
               ((Mob)vMob.elementAt(var20)).paint(var1);
            }
         }

         for (int var21 = 0; var21 < Mob.vEggMonter.size(); var21++) {
            EggMonters var3;
            if ((var3 = (EggMonters)Mob.vEggMonter.elementAt(var21)).isPaint()) {
               var1.drawRegion(er, 0, var3.c << 5, 32, 32, 0, var3.a, var3.b, 33);
            }
         }

         for (int var22 = 0; var22 < vBuNhin.size(); var22++) {
            BuNhin var4;
            BuNhin var35;
            if ((var4 = var35 = (BuNhin)vBuNhin.elementAt(var22)).a >= p && var4.a <= p + i && var4.b >= q && var4.b <= q + j + 30) {
               mFont.j.drawString(var1, var35.c, var35.a, var35.b - 32, 2, mFont.k);
               SmallImage.drawSmallImage(var1, 1180, var35.a, var35.b, 0, 33);
               if (var35.d) {
                  SmallImage.drawSmallImage(var1, 288, var35.a, var35.b, 0, 33);
                  var35.d = false;
               }
            }
         }

         for (int var23 = 0; var23 < vNpc.size(); var23++) {
            ((Npc)vNpc.elementAt(var23)).paint(var1);
         }

         mGraphics var36 = var1;
         GameScr var40 = this;

         for (int var6 = 0; var6 < TileMap.t.size(); var6++) {
            Waypoint var8;
            if ((var8 = (Waypoint)TileMap.t.elementAt(var6)).b != 0 && var8.d < TileMap.pxh - 24) {
               if (var8.c <= TileMap.pxw / 2) {
                  if (!GameCanvas.g) {
                     SmallImage.drawSmallImage(var36, 1213, var8.c + 12 + var40.kl, var8.d - 12, 2, StaticObj.g);
                  } else {
                     SmallImage.drawSmallImage(var36, 1213, var8.c + 12 + var40.kl, var8.d - 32, 2, StaticObj.g);
                  }
               } else if (var8.a >= TileMap.pxw / 2) {
                  if (!GameCanvas.g) {
                     SmallImage.drawSmallImage(var36, 1213, var8.a - 12 - var40.kl, var8.d - 12, 0, StaticObj.g);
                  } else {
                     SmallImage.drawSmallImage(var36, 1213, var8.a - 12 - var40.kl, var8.d - 32, 0, StaticObj.g);
                  }
               }
            } else if (var8.d <= TileMap.pxh / 2) {
               int var7 = var8.a + (var8.c - var8.a) / 2;
               int var5 = var8.b + (var8.d - var8.b) / 2 + var40.kl;
               if (GameCanvas.g) {
                  var5 = var8.d + (var8.d - var8.b) + var40.kl + 10;
               }

               SmallImage.drawSmallImage(var36, 1213, var7, var5, 6, StaticObj.g);
            } else if (var8.b >= TileMap.pxh / 2) {
               SmallImage.drawSmallImage(var36, 1213, var8.a + (var8.c - var8.a) / 2, var8.b - 12 - var40.kl, 4, StaticObj.g);
            }
         }

         var1.setClip(0, -200, GameCanvas.aa - var1.getTranslateX(), 200 + GameCanvas.ab - var1.getTranslateY());
         GameCanvas.gI().paintDust(var1);
         if (Code.shouldRenderOtherChars()) {
            for (int var24 = 0; var24 < vCharInMap.size(); var24++) {
               Char var88 = null;

               try {
                  var88 = (Char)vCharInMap.elementAt(var24);
               } catch (Exception var17) {
               }

               if (var88 != null) {
                  if (TileMap.mapID == 111 && var24 > 19) {
                     var88.paintCharName_HP_MP_Overhead(var1);
                  } else {
                     var88.paint(var1);
                  }
               }
            }

            for (int var25 = 0; var25 < vParty.size(); var25++) {
               Party var89;
               if ((var89 = (Party)vParty.elementAt(var25)).f != null && var89.f != Char.getMyChar()) {
                  var89.f.paintNameInSameParty(var1);
               }
            }
         }

         mGraphics var90 = var1;

         for (int var9 = 0; var9 < 5; var9++) {
            if (lo[var9] != -1 && GameCanvas.isPaint(lk[var9], ll[var9])) {
               if (lp[var9] == 0) {
                  mFont.q.drawString(var90, lj[var9], lk[var9], ll[var9], 2);
               } else if (lp[var9] == 1) {
                  mFont.p.drawString(var90, lj[var9], lk[var9], ll[var9], 2);
               } else if (lp[var9] == 2) {
                  mFont.r.drawString(var90, lj[var9], lk[var9], ll[var9], 2);
               } else if (lp[var9] == 3) {
                  mFont.d.drawString(var90, lj[var9], lk[var9], ll[var9], 2, mFont.b);
               } else if (lp[var9] == 8) {
                  mFont.e.drawString(var90, lj[var9], lk[var9], ll[var9], 2, mFont.b);
               } else if (lp[var9] == 4) {
                  SmallImage.drawSmallImage(var90, 1062, lk[var9], ll[var9], 0, 3);
               } else if (lp[var9] == 5) {
                  mFont.t.drawString(var90, lj[var9], lk[var9], ll[var9], 2);
               } else if (lp[var9] == 6) {
                  mFont.j.drawString(var90, lj[var9], lk[var9], ll[var9], 2, mFont.l);
               } else if (lp[var9] == 7) {
                  SmallImage.drawSmallImage(var90, 655, lk[var9], ll[var9], 0, 3);
               }
            }
         }

         var90 = var1;

         for (int var93 = 0; var93 < vLanterns.size(); var93++) {
            Lanterns var10 = (Lanterns)vLanterns.elementAt(var93);
            if (GameCanvas.w % 10 < 8) {
               SmallImage.drawSmallImage(var90, 1292, var10.a, var10.b, 0, 3);
            } else {
               SmallImage.drawSmallImage(var90, 1291, var10.a, var10.b, 0, 3);
            }
         }

         var90 = var1;

         for (int var94 = 0; var94 < 2; var94++) {
            if (ls[var94] != -1) {
               if (lu[var94] == 1) {
                  var90.drawImage(lv[lt[var94]], lq[var94], lr[var94], 3);
               } else {
                  var90.drawRegion(
                     lv[lt[var94]], 0, 0, mGraphics.getImageWidth(lv[lt[var94]]), mGraphics.getImageHeight(lv[lt[var94]]), 2, lq[var94], lr[var94], 3
                  );
               }
            }
         }

         Char.getMyChar().paint(var1);
         var36 = var1;
         var40 = this;
         if (Char.getMyChar().d) {
            for (int var46 = 0; var46 < var40.pv.length; var46++) {
               if (var40.pv[var46] != -1) {
                  byte var97 = 0;
                  if (var40.pv[var46] == 0) {
                     var97 = 2;
                  } else if (var40.pv[var46] == 1) {
                     var97 = 6;
                  } else if (var40.pv[var46] == 2) {
                     var97 = 0;
                  }

                  SmallImage.drawSmallImage(var36, 989, Char.getMyChar().cx1 + var46 * 10 - (var40.pv.length - 1) * 10 / 2, Char.getMyChar().cy1 - 40, var97, 3);
               }
            }
         }

         for (int var26 = 0; var26 < vItemMap.size(); var26++) {
            ItemMap var11;
            if ((var11 = (ItemMap)vItemMap.elementAt(var26)).imgCaptcha != null && var11.imgCaptcha.a != null) {
               byte var99 = 0;
               if (var11.status <= 0) {
                  var99 = var11.status;
               }

               var1.drawImage(var11.imgCaptcha.a, var11.x, var11.y + var99, 33);
            } else {
               byte var98 = 0;
               if (var11.status <= 0) {
                  var98 = var11.status;
               }

               SmallImage.drawSmallImage(var1, var11.template.iconID, var11.x, var11.y + var98, 0, 33);
               if (Char.getMyChar().itemFocus != null && Char.getMyChar().itemFocus.equals(var11) && var11.status != 2) {
                  SmallImage.drawSmallImage(var1, 988, var11.x, var11.y - 20, 0, 3);
               }
            }
         }

         for (int var27 = 0; var27 < vMobSoul.size(); var27++) {
            ((MobSoul)vMobSoul.elementAt(var27)).paint(var1);
         }

         if (Code.shouldRenderTilemap()) {
            TileMap.paintOutTilemap(var1);
         }

         if (Code.x_dcvt[TileMap.mapID].size() > 0 && Code.show_dcvt) {
            Image var101 = GameCanvas.loadImage("/dvt.png");

            for (int var12 = 0; var12 < Code.x_dcvt[TileMap.mapID].size(); var12++) {
               var1.drawImage(
                  var101, (Integer)Code.x_dcvt[TileMap.mapID].elementAt(var12) - var101.getWidth() / 2, (Integer)Code.y_dcvt[TileMap.mapID].elementAt(var12), 0
               );
            }
         }

         if (Code.kcts > 0) {
            var1.setColor(16711680);
            var1.drawCircle(Code.x_kts - Code.kcts, Code.y_kts - Code.kcts, Code.kcts << 1, Code.kcts << 1, 0, 360);
         }

         for (int var28 = 0; var28 < Effect2.a.size(); var28++) {
            Effect2 var102 = (Effect2)Effect2.a.elementAt(var28);
            if (Code.shouldRenderEffect() || var102 instanceof ChatPopup) {
               var102.paint(var1);
            }
         }

         for (int var29 = 0; var29 < eo.size(); var29++) {
            ((ItemTree)eo.elementAt(var29)).paint(var1);
         }

         if (!GameCanvas.a && Code.shouldRenderEffect()) {
            for (int var30 = 0; var30 < Effect2.d.size(); var30++) {
               ((Effect2)Effect2.d.elementAt(var30)).paint(var1);
            }
         }

         for (int var31 = 0; var31 < vMobAttack.size(); var31++) {
            vMobAttack.elementAt(var31);
         }

         var36 = var1;

         try {
            byte var100;
            if ((var100 = getTaskNpcId()) != -1) {
               Npc var13 = null;

               for (int var105 = 0; var105 < vNpc.size(); var105++) {
                  Npc var14;
                  if ((var14 = (Npc)vNpc.elementAt(var105)).npcTemplate.npcTemplateId == var100) {
                     if (var13 == null) {
                        var13 = var14;
                     } else if (Res.abs(var14.cx1 - Char.getMyChar().cx1) < Res.abs(var13.cx1 - Char.getMyChar().cx1)) {
                        var13 = var14;
                     }
                  }
               }

               if (var13 != null
                  && var13.statusMe != 15
                  && (var13.cx1 <= p || var13.cx1 >= p + i || var13.cy1 <= q || var13.cy1 >= q + j)
                  && GameCanvas.w % 10 >= 5) {
                  int var106 = var13.cx1 - Char.getMyChar().cx1;
                  int var43 = var13.cy1 - Char.getMyChar().cy1;
                  int var112 = 0;
                  int var32 = 0;
                  byte var103 = 0;
                  if (var106 > 0 && var43 >= 0) {
                     if (Res.abs(var106) >= Res.abs(var43)) {
                        var112 = i - 10;
                        var32 = j / 2 + 30;
                        if (GameCanvas.g) {
                           var32 = j / 2 + 10;
                        }

                        var103 = 0;
                     } else {
                        var112 = i / 2;
                        var32 = j - 10;
                        var103 = 5;
                     }
                  } else if (var106 >= 0 && var43 < 0) {
                     if (Res.abs(var106) >= Res.abs(var43)) {
                        var112 = i - 10;
                        var32 = j / 2 + 30;
                        if (GameCanvas.g) {
                           var32 = j / 2 + 10;
                        }

                        var103 = 0;
                     } else {
                        var112 = i / 2;
                        var32 = 10;
                        var103 = 6;
                     }
                  }

                  if (var106 < 0 && var43 >= 0) {
                     if (Res.abs(var106) >= Res.abs(var43)) {
                        var112 = 10;
                        var32 = j / 2 + 30;
                        if (GameCanvas.g) {
                           var32 = j / 2 + 10;
                        }

                        var103 = 3;
                     } else {
                        var112 = i / 2;
                        var32 = j - 10;
                        var103 = 5;
                     }
                  } else if (var106 <= 0 && var43 < 0) {
                     if (Res.abs(var106) >= Res.abs(var43)) {
                        var112 = 10;
                        var32 = j / 2 + 30;
                        if (GameCanvas.g) {
                           var32 = j / 2 + 10;
                        }

                        var103 = 3;
                     } else {
                        var112 = i / 2;
                        var32 = 10;
                        var103 = 6;
                     }
                  }

                  resetTranslate(var36);
                  SmallImage.drawSmallImage(var36, 992, var112, var32, var103, StaticObj.g);
               }
            }
         } catch (Exception var18) {
         }

         var36 = var1;
         if (GameCanvas.g) {
            resetTranslate(var1);
            this.loadInforBar();
            int var47 = doRongThanh(Char.getMyChar().cHP, Char.getMyChar().cMaxHP, me);
            int var42 = doRongThanh(Char.getMyChar().cMP, Char.getMyChar().cMaxMP, mf);
            int var107 = (int)(Char.getMyChar().ae * mg / exps[Char.getMyChar().cLevel]);
            var1.setColor(-10585344);
            var1.fillRect(0, md - 10, mg, 3);
            var1.setColor(-10427136);
            var1.fillRect(0, md - 10, var107, 3);
            var1.setColor(-9756672);
            var1.fillRect(0, md - 10, mg, 1);
            var1.fillRect(0, md - 7, mg, 1);

            for (int var44 = 0; var44 < 10; var44++) {
               var36.fillRect(var44 * mg / 10 - 1, md - 10, 1, 3);
            }

            var36.setColor(-1769452);
            var36.drawImage(jf, mc - 1, md, 0);
            var36.fillRect(mc, md, var47, 9);
            var36.setColor(-16755227);
            var36.drawImage(jf, mc - 28, md + 13, 0);
            var36.fillRect(mc, md + 16, var42, 7);
            var36.drawImage(je, 0, md - 7, 0);
            mFont.s.drawString(var36, "" + Char.getMyChar().cHP, mc + me / 2 - 30, md + 1, 0);
            mFont.s.drawString(var36, "" + Char.getMyChar().cMP, mc + me / 2 - 30, md + 15, 0);
            mFont.o.drawString(var36, "" + Char.getMyChar().cLevel, mc - 27, md + 1, 2);
            long var108 = 0L;
            if (Char.getMyChar().cExpDown > 0L) {
               var108 = Char.getMyChar().cExpDown * 10000L / exps[Char.getMyChar().cLevel];
            } else {
               var108 = Char.getMyChar().ae * 10000L / exps[Char.getMyChar().cLevel];
            }

            int var33 = (int)(var108 % 100L);
            mFont.i
               .drawString(
                  var36,
                  (Char.getMyChar().cExpDown > 0L ? "-" + var108 / 100L : "" + var108 / 100L) + "." + (var33 < 10 ? "0" + var33 : "" + var33) + "%",
                  mc - 27,
                  md + 13,
                  2
               );
         }

         if (!Char.getMyChar().d) {
            this.paintDebugInfo(var1);
            resetTranslate(var1);
            this.paintFoodEffect(var1);
            resetTranslate(var1);
            TileMap.paintMiniMap(var1);
            var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
            if (!GameCanvas.g || GameCanvas.g && !GameCanvas.h) {
               var1.setClip(0, lx - 4, GameCanvas.aa, 100);
               var1.setColor(3612190);
               var1.fillRect(mc - 44, md, 19, 19);
               var1.setColor(265220);
               var1.fillRect(lz, lx + 35, mb, 1);
               var1.fillRect(lz, lx + 33, mb, 1);
               var1.fillRect(lz, lx + 30, mb, 1);
               var1.fillRect(lz, lx + 28, mb, 1);
               var1.fillRect(lz, lx + 26, mb, 1);
               var1.fillRect(lz, lx + 12, mb, 1);
               var1.fillRect(lz, lx + 24, mb, 1);
               var1.fillRect(lz, lx + 18, mb, 1);
               var1.fillRect(lz, lx + 16, mb, 1);
               var1.fillRect(lz, lx + 2, mb, 1);
               var1.fillRect(lz, lx + 4, mb, 1);
               var1.fillRect(lz, lx + 6, mb, 1);
               var1.fillRect(lz, lx + 14, mb, 1);
               var1.setColor(12562018);
               var1.fillRect(lz, lx + 5, mb, 1);
               var1.fillRect(lz, lx + 17, mb, 1);
               var1.fillRect(lz, lx + 34, mb, 1);
               var1.fillRect(lz, lx + 29, mb, 1);
               var1.setColor(14667167);
               var1.fillRect(lz, lx + 3, mb, 1);
               var1.fillRect(lz, lx + 15, mb, 1);
               var1.fillRect(lz, lx + 27, mb, 1);
               var1.setColor(3355443);
               var1.fillRect(lz, lx + 7, mb, 5);
               var1.fillRect(lz, lx + 19, mb, 5);
               var1.fillRect(lz, lx + 31, mb, 2);
               var1.setColor(12281361);
               var1.fillRect(lz, lx + 25, mb, 1);
               var1.fillRect(lz, lx + 13, mb, 1);
               var1.drawImage(mi[0], 0, lx + 2, 0);
               var1.drawImage(mi[1], 0 + ly, lx - 4, 24);
               int var95 = doRongThanh(Char.getMyChar().cHP, Char.getMyChar().cMaxHP, me);
               var1.setColor(7798784);
               var1.fillRect(mc, md, var95, 2);
               var1.setColor(13369344);
               var1.fillRect(mc, md + 1, var95, 4);
               var95 = doRongThanh(Char.getMyChar().cMP, Char.getMyChar().cMaxMP, me);
               var1.setColor(4488);
               var1.fillRect(mc, md + 12, var95, 2);
               var1.setColor(4573);
               var1.fillRect(mc, md + 14, var95, mh - 2);
               int var48 = (int)(Char.getMyChar().ae * mg / exps[Char.getMyChar().cLevel]);
               var1.setColor(94373);
               var1.fillRect(46, lx + 31, var48, 1);
               var1.setColor(65535);
               var1.fillRect(46, lx + 32, var48, 1);
               mFont.p.drawString(var1, "" + Char.getMyChar().cLevel, 28, lx + 9, 2);
               long var110 = 0L;
               if (Char.getMyChar().cExpDown > 0L) {
                  var110 = Char.getMyChar().cExpDown * 10000L / exps[Char.getMyChar().cLevel];
               } else {
                  var110 = Char.getMyChar().ae * 10000L / exps[Char.getMyChar().cLevel];
               }

               int var45 = (int)(var110 % 100L);
               mFont.i
                  .drawString(
                     var1,
                     (Char.getMyChar().cExpDown > 0L ? "-" + var110 / 100L : "" + var110 / 100L) + "." + (var45 < 10 ? "0" + var45 : "" + var45) + "%",
                     24,
                     lx + 23,
                     2
                  );
               mFont.r.drawString(var1, "" + mpPotion, ly - 11, lx + 6, 2);
               mFont.r.drawString(var1, "" + hpPotion, ly - 11, lx + 18, 2);
               mFont.s.drawString(var1, "" + Char.getMyChar().cHP, mc + me / 2, lx + 6, 2);
               mFont.s.drawString(var1, "" + Char.getMyChar().cMP, mc + me / 2, lx + 18, 2);
               if (Char.getMyChar().vSkillFight.size() > 0 && Char.getMyChar().myskill != null) {
                  int var104 = lz - 28;
                  int var15 = md + 7;
                  Char.getMyChar().myskill.paint(var104, var15, var1);
               }

               var1.setColor(9463099);
               var1.fillRect(0, lx + 35, GameCanvas.aa, 1);
            } else {
               Paint.paintfillDefaultBg(var1);
            }

            paintWebsite(var1);
            if (GameCanvas.g) {
               ha = true;
            }

            resetTranslate(var1);
            this.paintSelectedSkill(var1);
            resetTranslate(var1);
            var1.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
            if (Code.shouldRenderEffect()) {
               for (int var34 = 0; var34 < Effect2.c.size(); var34++) {
                  ((Effect2)Effect2.c.elementAt(var34)).paint(var1);
               }
            }

            resetTranslate(var1);
            if (cr) {
               if (aw == 0) {
                  this.paintBag(var1, TextGame.fg);
               }

               this.paintKyNang(var1);
               this.paintTiemNang(var1);
               label579:
               if (aw == 3) {
                  resetTranslate(var1);
                  Paint.paintFrame(fe, fd, ff, fg, var1);
                  if (indexTitle == 1) {
                     var1.setColor(Paint.c);
                     var1.fillRect(fe + 7, fd + 32, ff - 14, fg - 40);
                     var1.setColor(16777215);
                  } else {
                     var1.setColor(10249521);
                  }

                  var1.drawRect(fe + 7, fd + 32, ff - 14, fg - 40);
                  paintTitle(var1, TextGame.fg[aw], true);
                  od = fe + 17;
                  oe = fd + 34;
                  ba.setStyle(gm, 12, fe, fd + 35, ff, fg - 44, true, 1);
                  ba.setClip(var1);
                  if (jt == 0) {
                     gm = 19;
                     int var49 = oe;
                     if (currentCharViewInfo == null) {
                        break label579;
                     }

                     mFont.e.drawString(var1, TextGame.ip[0] + currentCharViewInfo.cName, od, var49, 0);
                     mFont var113 = mFont.i;
                     String var16 = TextGame.ip[1] + currentCharViewInfo.cPk;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[2] + currentCharViewInfo.cLevel;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.h;
                     var16 = TextGame.ip[3] + currentCharViewInfo.nClass.b;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.h;
                     var16 = TextGame.ip[4] + TextGame.kk[currentCharViewInfo.getSys()];
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[5] + currentCharViewInfo.cHP + "/" + currentCharViewInfo.cMaxHP;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[6] + currentCharViewInfo.cMP + "/" + currentCharViewInfo.cMaxMP;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[7] + currentCharViewInfo.getSpeed();
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[8] + (currentCharViewInfo.cdame - currentCharViewInfo.cdame / 10) + "-" + currentCharViewInfo.cdame;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[9] + currentCharViewInfo.cResFire;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[10] + currentCharViewInfo.cResIce;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[11] + currentCharViewInfo.cResWind;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[12] + currentCharViewInfo.cdameDown;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[13] + currentCharViewInfo.cExactly;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[14] + currentCharViewInfo.cMiss;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[15] + currentCharViewInfo.cFatal;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[16] + currentCharViewInfo.cReactDame;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[17] + currentCharViewInfo.sysUp;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                     var113 = mFont.i;
                     var16 = TextGame.ip[18] + currentCharViewInfo.sysDown;
                     var49 += 12;
                     var113.drawString(var1, var16, od, var49, 0);
                  } else if (jt == 1) {
                     gm = 20;
                     int var68 = oe;
                     if (currentCharViewInfo == null) {
                        break label579;
                     }

                     mFont.e
                        .drawString(
                           var1, TextGame.is[15] + (currentCharViewInfo.cClanName.equals("") ? TextGame.hp : currentCharViewInfo.cClanName), od, var68, 0
                        );
                     mFont var131 = mFont.i;
                     String var167 = TextGame.is[0] + currentCharViewInfo.pointUydanh;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.h;
                     var167 = TextGame.is[11] + currentCharViewInfo.countFinishDay + "/20";
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.h;
                     var167 = TextGame.is[12] + currentCharViewInfo.countLoopBoos + TextGame.iq;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.h;
                     var167 = TextGame.is[16] + currentCharViewInfo.countPB + TextGame.iq;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[13] + currentCharViewInfo.limitTiemnangso;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[14] + currentCharViewInfo.limitKynangso;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[18] + currentCharViewInfo.ax + TextGame.iq;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[19] + currentCharViewInfo.ay + TextGame.iq;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[17] + currentCharViewInfo.as;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[1] + currentCharViewInfo.pointVukhi;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[2] + currentCharViewInfo.pointLien;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[3] + currentCharViewInfo.pointNhan;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[4] + currentCharViewInfo.pointNgocboi;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[5] + currentCharViewInfo.pointPhu;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[6] + currentCharViewInfo.pointNon;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[7] + currentCharViewInfo.pointAo;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[8] + currentCharViewInfo.pointGangtay;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[9] + currentCharViewInfo.pointQuan;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                     var131 = mFont.i;
                     var167 = TextGame.is[10] + currentCharViewInfo.pointGiay;
                     var68 += 12;
                     var131.drawString(var1, var167, od, var68, 0);
                  }

                  if (indexTitle == 1 && av >= 0) {
                     SmallImage.drawSmallImage(var1, 942, od - 8, oe + 2 + av * 12, 0, StaticObj.b);
                  }
               }

               this.paintTrangbi(var1);
               this.paintThongtin(var1);
               this.paintBijuu(var1);
            } else if (isPaintUI()) {
               if (hb) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.gb, bu);
                  } else if (aw == 1) {
                     this.paintItemList(var1, TextGame.gb, bx);
                  } else if (aw == 2) {
                     this.paintItemList(var1, TextGame.gb, by);
                  } else if (aw == 3) {
                     this.paintItemList(var1, TextGame.gb, bw);
                  } else if (aw == 52) {
                     this.paintShopOnline(var1, by);
                  }
               }

               if (hd) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bb);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fi);
                  }
               }

               if (he) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bc);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fi);
                  }
               }

               if (hf) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bd);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fj);
                  }
               }

               if (hg) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, be);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fj);
                  }
               }

               if (hh) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bf);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fk);
                  }
               }

               if (hi) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bg);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fk);
                  }
               }

               if (hj) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bh);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fl);
                  }
               }

               if (hk) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fl, bi);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fl);
                  }
               }

               if (hl) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bj);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fm);
                  }
               }

               if (hm) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fh, bk);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fm);
                  }
               }

               if (hn) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fn, bl);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fn);
                  }
               }

               if (ho) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fo, bm);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fo);
                  }
               }

               if (hp) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fp, bn);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fp);
                  }
               }

               if (hq) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fq, bo);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fq);
                  }
               }

               if (hr) {
                  if (aw == 0) {
                     this.paintItemList(var1, TextGame.fr, bp);
                  } else if (aw == 1) {
                     this.paintBag(var1, TextGame.fr);
                  }
               }

               if (hc) {
                  this.paintItemList(var1, TextGame.gc, bv);
               }

               this.paintUILuckySprin(var1);
               this.paintNonNam(var1);
               this.paintNonNu(var1);
               this.paintAoNam(var1);
               this.paintAoNu(var1);
               this.paintCuonghoa(var1);
               this.paintGianHang(var1);
               this.PaintAuctionBuy(var1);
               this.paintChuyenHoa(var1);
               this.paintGangTayNam(var1);
               this.paintGangTayNu(var1);
               this.paintQuanNam(var1);
               this.paintQuanNu(var1);
               this.paintGiayNam(var1);
               this.paintGiayNu(var1);
               this.paintTrade(var1);
               this.paintLuyenNgocProgress(var1);
               this.paintCheDo(var1);
               this.paintKhamNgocCombine(var1);
               this.paintGiaoDo(var1);
               this.paintLuyenNgoc(var1);
               this.paintKhamNgoc(var1);
               this.drawItemDel(var1);
               this.drawItemPick(var1);
            } else if (id) {
               this.paintZone(var1);
            }

            this.paintUIAuto(var1);
            this.paintTask(var1);
            this.paintCharInMap(var1);
            this.paintTeam(var1);
            this.paintFindTeam(var1);
            this.paintFriend(var1);
            this.paintList(var1);
            this.paintThuCuoi(var1);
            this.paintItemInfo(var1);
            this.paintListRanked(var1);
            resetTranslate(var1);
            if (GameCanvas.g && GameCanvas.aa >= 320) {
               if (super.a != null && super.a != this.ka) {
                  super.a.f = GameCanvas.aa / 2 - 160;
                  super.a.g = GameCanvas.ab - 26;
               }

               if (super.b != null) {
                  super.b.f = GameCanvas.aa / 2 - 35;
                  super.b.g = GameCanvas.ab - 26;
               }

               if (super.c != null && super.c != this.ge) {
                  super.c.f = GameCanvas.aa / 2 + 88;
                  super.c.g = GameCanvas.ab - 26;
               }
            }
         }

         super.paint(var1);
         if (GameCanvas.g && GameCanvas.h) {
            this.paintTouchControl(var1);
            ha = true;
         }

         paintTime(var1);
         resetTranslate(var1);
         this.paintAlert(var1);
         resetTranslate(var1);
         this.paintLucky_Draw(var1);
         resetTranslate(var1);
         Info.paint(var1);
         resetTranslate(var1);
         ChatTextField.update().paint(var1);
         resetTranslate(var1);
         InfoMe.paint(var1);
      }
   }

   private void paintUIAuto(mGraphics var1) {
      if (ct) {
         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         if (indexTitle == 1) {
            var1.setColor(Paint.c);
            var1.fillRect(fe + 7, fd + 32, ff - 14, fg - 55);
            var1.setColor(16777215);
         } else {
            var1.setColor(10249521);
         }

         var1.drawRect(fe + 7, fd + 32, ff - 14, fg - 55);
         paintTitle(var1, TextGame.nr[7], false);
         od = fe + 17;
         oe = fd + 45;
         gm = 27;
         ba.setStyle(gm, 30, fe, fd + 39, ff, fg - 63, true, 1);
         ba.setClip(var1);
         int var2 = oe;
         paintCheckBox(var1, TextGame.qz[0], Char.dunghp, Char.ds + "%", od, var2);
         var2 += 30;
         paintCheckBox(var1, TextGame.qz[1], Char.dungmp, Char.dt + "%", od, var2);
         var2 += 30;
         paintCheckBox(var1, TextGame.qz[2], Char.dungthucan, String.valueOf(Char.du), od, var2);
         var2 += 30;
         paintCheckBox(var1, TextGame.qz[3], Char.dunghotro, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Nhặt yên", Char.nhat_yen, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Nhặt HP, MP", Char.nhat_hpmp, "LV: " + Char.lv_hpmp, od, var2);
         var2 += 30;
         paintCheckBox(var1, "Nhặt đá", Char.nhat_da, "LV: " + Char.lv_da, od, var2);
         var2 += 30;
         paintCheckBox(var1, "Luyện đá", Char.luyen_da, "LV: " + Char.lv_luyenda, od, var2);
         var2 += 30;
         paintCheckBox(var1, "Nhặt Trang bị", Char.nhat_tbi, "LV: " + Char.lv_tbi, od, var2);
         var2 += 30;
         paintCheckBox(var1, "Nhặt VP nhiệm vụ", Char.nhat_vpnv, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Nhặt SVC", Char.nhat_svc, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Remap", Char.remap, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Auto mua thức ăn", Char.automuathucan, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Tự sát hết MP", Char.tusathetmp, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Auto Reconnect", Char.reconnect, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Chuyển map hết boss", Char.chuyenmap, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Săn TATL", Char.santatl, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Đánh quái thường", Char.quaithuong, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Đánh tinh anh", Char.quaitinhanh, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Đánh thủ lĩnh", Char.quaithulinh, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Né PK", Char.nepk, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Đánh theo nhóm", Char.danhtheonhom, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Luyện TTTT", Char.autottt, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Luyện TTTC", Char.autottc, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Auto cổ lệnh", Char.autocl, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Auto mua cổ lệnh", Char.automuacl, "", od, var2);
         var2 += 30;
         paintCheckBox(var1, "Dùng phân thân", Char.dung_pthan, "", od, var2);
         if (indexTitle == 1 && av >= 0 && !GameCanvas.g) {
            SmallImage.drawSmallImage(var1, 942, od - 8, oe + 2 + av * 30, 0, StaticObj.b);
         }

         resetTranslate(var1);
         mFont.n.drawString(var1, GameCanvas.g ? TextGame.rb : TextGame.ra, fe + ff / 2, fd + fg - 17, 2);
      }
   }

   private static void paintCheckBox(mGraphics var0, String var1, boolean var2, String var3, int var4, int var5) {
      var0.setColor(16777215);
      var0.fillRect(var4, var5, 12, 12);
      if (var2) {
         var0.setColor(9650442);
         var0.drawLine(var4 + 2, var5 + 2, var4 + 2 + 7, var5 + 2 + 7);
         var0.drawLine(var4 + 2, var5 + 2 + 7, var4 + 2 + 7, var5 + 2);
      }

      mFont var6;
      (var6 = var2 ? mFont.i : mFont.k).drawString(var0, var1, var4 + 18, var5, 0);
      if (!var3.equals("")) {
         var0.setColor(Paint.b);
         var0.fillRect(var4 + 115, var5 - 3, 30, 20);
         var0.setColor(var2 ? 16777215 : 0);
         var0.drawRect(var4 + 115, var5 - 3, 30, 20);
         var6.drawString(var0, var3, var4 + 133, var5 + 2, 2);
      }
   }

   private void paintList(mGraphics var1) {
      if (gy) {
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.de, false);
         od = fe + 5;
         oe = fd + 40;
         if (vList.size() == 0) {
            mFont.i.drawString(var1, TextGame.no, fe + ff / 2, fd + 40, 2);
            return;
         }

         var1.setColor(-16770791);
         var1.fillRect(od - 2, oe - 2, ff - 6, indexSize * 5 + 8);
         resetTranslate(var1);
         ba.setStyle(vList.size(), indexSize, od, oe, ff - 3, indexSize * 5 + 4, true, 1);
         ba.setClip(var1, od, oe, ff - 3, indexSize * 5 + 6);
         gm = vList.size();

         for (int var2 = 0; var2 < vList.size(); var2++) {
            DunItem var3 = null;

            try {
               var3 = (DunItem)vList.elementAt(var2);
            } catch (Exception var5) {
            }

            if (var3 != null) {
               if (av == var2) {
                  var1.setColor(Paint.b);
                  var1.fillRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(16777215);
                  var1.drawRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
               } else {
                  var1.setColor(Paint.a);
                  var1.fillRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(13932896);
                  var1.drawRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
               }

               mFont.j.drawString(var1, var3.b, od + (ff - 10) / 2 - ff / 4, oe + var2 * indexSize + indexSize / 2 - 6, 2);
               mFont.a.drawString(var1, " vs ", od + (ff - 10) / 2, oe + var2 * indexSize + indexSize / 2 - 6, 2);
               mFont.j.drawString(var1, var3.c, od + (ff - 10) / 2 + ff / 4, oe + var2 * indexSize + indexSize / 2 - 6, 2);
            }
         }

         paintNumCount(var1);
      }
   }

   private void paintCharInMap(mGraphics var1) {
      if (ic) {
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.de, false);
         od = fe + 5;
         oe = fd + 40;
         if (vCharInMap.size() == 0) {
            mFont.i.drawString(var1, TextGame.lg, fe + ff / 2, fd + 40, 2);
            return;
         }

         var1.setColor(-16770791);
         var1.fillRect(od - 2, oe - 2, ff - 6, indexSize * 5 + 8);
         resetTranslate(var1);
         ba.setStyle(vCharInMap.size(), indexSize, od, oe, ff - 3, indexSize * 5 + 4, true, 1);
         ba.setClip(var1, od, oe, ff - 3, indexSize * 5 + 6);
         gm = vCharInMap.size();

         for (int var2 = 0; var2 < vCharInMap.size(); var2++) {
            Char var3 = null;

            try {
               if ((var3 = (Char)vCharInMap.elementAt(var2)).isNhanbanz()) {
                  continue;
               }
            } catch (Exception var5) {
            }

            if (var3 != null) {
               if (av == var2) {
                  var1.setColor(Paint.b);
                  var1.fillRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(16777215);
                  var1.drawRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
               } else {
                  var1.setColor(Paint.a);
                  var1.fillRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(13932896);
                  var1.drawRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
               }

               SmallImage.drawSmallImage(var1, 647, od + 12, oe + var2 * indexSize + indexSize / 2, 0, 3);
               if (this.dm > 0 && this.dm == var3.idChar) {
                  mFont.j.drawString(var1, var3.cName + " - " + TextGame.dv + ": " + var3.cLevel, od + 22, oe + var2 * indexSize + indexSize / 2 - 6, 0);
               } else if (var3.statusMe == 14) {
                  mFont.k.drawString(var1, var3.cName + " - " + TextGame.dv + ": " + var3.cLevel, od + 22, oe + var2 * indexSize + indexSize / 2 - 6, 0);
               } else {
                  mFont.n.drawString(var1, var3.cName + " - " + TextGame.dv + ": " + var3.cLevel, od + 22, oe + var2 * indexSize + indexSize / 2 - 6, 0);
               }
            }
         }

         paintNumCount(var1);
      }
   }

   private void paintFoodEffect(mGraphics var1) {
      try {
         int var2 = (int)(System.currentTimeMillis() / 1000L);
         int var3 = 5;
         if (GameCanvas.g && GameCanvas.h) {
            var3 = 45 + Info.a;
         }

         if (GameCanvas.i && Char.getMyChar().vSkillFight.size() > 4) {
            var3 += 25;
         }

         resetTranslate(var1);
         if (!GameCanvas.j) {
            for (int var5 = 0; var5 < Char.getMyChar().by.size(); var5++) {
               Effect var6 = (Effect)Char.getMyChar().by.elementAt(var5);
               SmallImage.drawSmallImage(var1, var6.e.c, GameCanvas.aa - 13 - (var5 * 13 << 1), var3 + 14, 0, 33);
               int var4;
               if ((var4 = var6.c - (var2 - var6.b)) >= 0) {
                  mFont.i.drawString(var1, NinjaUtil.getTime(var4), GameCanvas.aa - 13 - (var5 * 13 << 1), var3 + 15, 2, mFont.k);
               }
            }

            int var13 = this.eg - (var2 - this.eh);
            if (Char.getMyChar().by.size() > 0) {
               var3 += 27;
            }

            if (var13 > 0) {
               mFont.i.drawString(var1, TextGame.df + ": " + NinjaUtil.getTime(var13), GameCanvas.aa - 2, var3, 1, mFont.k);
               var3 += 12;
            }

            if (TileMap.bgID == 1) {
               mFont.i.drawString(var1, TextGame.dg + ": " + Char.getMyChar().de, GameCanvas.aa - 2, var3, 1, mFont.k);
               var3 += 12;
               mFont.i.drawString(var1, TextGame.dh + ": " + Char.getMyChar().df, GameCanvas.aa - 2, var3, 1, mFont.k);
               var3 += 12;
            } else if (TileMap.bgID == 2 || TileMap.mapID == 114 || TileMap.mapID == 115 || TileMap.mapID == 116) {
               mFont.i.drawString(var1, TextGame.di + ": " + Char.dx, GameCanvas.aa - 2, var3, 1, mFont.k);
               var3 += 12;
            } else if (TileMap.bgID == 3) {
               mFont.i.drawString(var1, TextGame.di + ": " + Char.dy, GameCanvas.aa - 2, var3, 1, mFont.k);
               var3 += 12;
               mFont.i.drawString(var1, TextGame.ir[Char.getCT()], GameCanvas.aa - 2, var3, 1, mFont.k);
               var3 += 12;
            }
         }

         if (vParty.size() > 0 && GameCanvas.aa > 128 && !isPaintUI()) {
            var3 -= 18;

            for (int var14 = 0; var14 < vParty.size(); var14++) {
               Party var15;
               if ((var15 = (Party)vParty.elementAt(var14)).f != null) {
                  mFont var16 = mFont.i;
                  String var7 = var15.d + "(" + var15.f.cLevel + ")";
                  int var8 = GameCanvas.aa - 14;
                  var3 += 18;
                  var16.drawString(var1, var7, var8, var3, 1, mFont.k);
                  var15.f.paintHp(var1, GameCanvas.aa - 41, var3 + 12);
                  SmallImage.drawSmallImage(var1, var15.c, GameCanvas.aa - 7, var3 + 9, 0, 3);
               } else {
                  var3 += 16;
                  mFont.n.drawString(var1, var15.d, GameCanvas.aa - 14, var3 + 5, 1, mFont.k);
                  SmallImage.drawSmallImage(var1, var15.c, GameCanvas.aa - 7, var3 + 11, 0, 3);
               }
            }

            return;
         }
      } catch (Exception var9) {
      }
   }

   public static void resetTranslate(mGraphics var0) {
      var0.translate(-var0.getTranslateX(), -var0.getTranslateY());
      var0.setClip(0, -200, GameCanvas.aa, 200 + GameCanvas.ab);
   }

   private void paintDebugInfo(mGraphics var1) {
      try {
         if (!GameCanvas.af.a && !InfoDlg.a && !isPaintPopup()) {
            int var2 = -7;
            byte var3 = 3;
            if ((!GameCanvas.g || GameCanvas.g && !GameCanvas.h) && ha) {
               var3 += 30;
            }

            if (GameCanvas.g) {
               var2 = 38 + Info.a;
               if (GameCanvas.i) {
                  var2 += 35;
               }
            }

            var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
            if (GameCanvas.j) {
               int var8 = (int)(System.currentTimeMillis() / 1000L);

               for (int var7 = 0; var7 < Char.getMyChar().by.size(); var7++) {
                  Effect var9 = (Effect)Char.getMyChar().by.elementAt(var7);
                  SmallImage.drawSmallImage(var1, var9.e.c, var3 + 13 + (var7 * 13 << 1), var2 + 27, 0, 33);
                  int var4;
                  if ((var4 = var9.c - (var8 - var9.b)) >= 0) {
                     mFont.i.drawString(var1, NinjaUtil.getTime(var4), var3 + 13 + (var7 * 13 << 1), var2 + 28, 2, mFont.k);
                  }
               }

               int var25 = this.eg - (var8 - this.eh);
               if (Char.getMyChar().by.size() > 0) {
                  var2 += 27;
               }

               if (var25 > 0) {
                  mFont var5 = mFont.i;
                  String var6 = TextGame.df + ": " + NinjaUtil.getTime(var25);
                  var2 += 12;
                  var5.drawString(var1, var6, var3, var2, 0, mFont.k);
               }
            }

            if (Char.getMyChar().cLevel <= 20) {
               if (Char.getMyChar().pPoint > 0) {
                  String var39 = "+" + Char.getMyChar().pPoint + " " + TextGame.da;
                  var2 += 12;
                  mFont.j.drawString(var1, var39, var3, var2, 0, mFont.k);
               }

               if (Char.getMyChar().sPoint > 0) {
                  String var40 = "+" + Char.getMyChar().sPoint + " " + TextGame.db;
                  var2 += 12;
                  mFont.j.drawString(var1, var40, var3, var2, 0, mFont.k);
               }
            }

            var2 += 12;
            mFont.j.drawString(var1, Auto.zoneCdText(), var3, var2, 0, mFont.k);
            if (menu_pkam.isShow && Code.mode != null) {
               if (!Code.isAuto50Active()) {
                  var2 += 12;
                  mFont.j.drawString(var1, Code.mode.toString(), var3, var2, 0, mFont.k);
               }

               long var45 = UpStats.yenGained();
               int var48 = UpStats.farmSec();
               long var12 = UpStats.yenPerHour();
               String var50 = "Yên: " + formatShort(var12) + "/1h - Tổng: " + formatShort(var45) + "/" + formatTime(var48);
               mFont.h.drawString(var1, var50, mc, md + 25, 0, mFont.k);
               if (Code.isAuto50Active()) {
                  var2 = AutoNv.paintTask(var1, var3, var2);
                  String var51 = Code.lyDoDungAuto50();
                  if (var51 != null) {
                     var2 += 12;
                     mFont.l.drawString(var1, var51, var3, var2, 0, mFont.k);
                  }
               } else if (Code.mode instanceof AutoNv10 || Code.mode instanceof AutoNv20) {
                  int var19 = var2 + 12;
                  mFont.j.drawString(var1, "TaskID: " + Char.getMyChar().ctaskId, var3, var19, 0, mFont.k);
                  var2 = var19 + 12;
                  mFont.j.drawString(var1, "TaskIndex: " + (Char.getMyChar().ca == null ? -1 : Char.getMyChar().ca.a), var3, var2, 0, mFont.k);
               }
            } else if (menu_pkam.isShow && Code.giuKetNoi) {
               var2 += 12;
               if (Code.giuKetNoiMode == 1) {
                  long var44 = System.currentTimeMillis() - Code.lastGknKeepAlive;
                  long var11 = 600000L - var44;
                  if (var11 < 0L) {
                     var11 = 0L;
                  }

                  int var13 = (int)(var11 / 1000L);
                  int var14 = var13 / 60;
                  int var15 = var13 % 60;
                  String var16 = var14 > 0 ? var14 + "p" + var15 + "s" : var15 + "s";
                  mFont.j.drawString(var1, "Auto kết nối " + var16, var3, var2, 0, mFont.k);
               } else {
                  mFont.j.drawString(var1, "Auto kết nối (tại chỗ)", var3, var2, 0, mFont.k);
               }
            }

            boolean var46 = Code.isAuto50Active();
            if (!var46) {
               var2 += 12;
               mFont.j.drawString(var1, "Auto PK âm: " + (Code.pkam ? menu_pkam.ptpk + "%" : "Tắt"), var3, var2, 0, mFont.k);
            }

            if (!var46) {
               var2 += 12;
               mFont.j.drawString(var1, "Kích yên: " + (KichYen.active ? "Bật" : "Tắt"), var3, var2, 0, mFont.k);
            }

            if (Code.dcvt) {
               var2 += 12;
               mFont.j.drawString(var1, "Vị trí: " + (Code.index_dcvt + 1) + "/" + Code.x_dcvt[TileMap.mapID].size(), var3, var2, 0, mFont.k);
            }

            if (Code.onoffOnEnabled) {
               var2 += 12;
               mFont.j.drawString(var1, "AUTO ON: " + Code.onoffToStr(Code.onoffOnTimes), var3, var2, 0, mFont.k);
            }

            if (Code.onoffOffEnabled) {
               var2 += 12;
               mFont.j.drawString(var1, "AUTO OFF: " + Code.onoffToStr(Code.onoffOffTimes), var3, var2, 0, mFont.k);
            }

            if (!var46) {
               var2 = MobCounter.draw(var1, var3, var2);
            }

            if (ChatManager.gI().g.size() > 0) {
               this.ju[0] = var3;
               this.jv[0] = var2 + 12;
               String var41 = "+" + ChatManager.gI().g.size() + " " + TextGame.cv;
               if (GameCanvas.w % 10 > 4) {
                  var2 += 12;
                  mFont.l.drawString(var1, var41, var3, var2, 0, mFont.k);
               } else {
                  var2 += 12;
                  mFont.j.drawString(var1, var41, var3, var2, 0, mFont.k);
               }
            }

            if (ChatManager.e || ChatManager.f) {
               String var42 = "";
               this.ju[1] = var3;
               this.jv[1] = var2 + 12;
               if (ChatManager.e && ChatManager.f) {
                  var42 = TextGame.cw[0];
               } else if (ChatManager.e) {
                  var42 = TextGame.cw[1];
               } else if (ChatManager.f) {
                  var42 = TextGame.cw[2];
               }

               if (GameCanvas.w % 10 > 7) {
                  var2 += 12;
                  mFont.l.drawString(var1, var42, var3, var2, 0, mFont.k);
               } else {
                  var2 += 12;
                  mFont.j.drawString(var1, var42, var3, var2, 0, mFont.k);
               }
            }

            if (TileMap.bgID == 3) {
               if (Char.getMyChar().charFocus != null) {
                  if (Char.getMyChar().charFocus.cTypePk == 4) {
                     var2 += 12;
                     mFont.i.drawString(var1, TextGame.hz, var3, var2, 0, mFont.k);
                  } else if (Char.getMyChar().charFocus.cTypePk == 5) {
                     var2 += 12;
                     mFont.i.drawString(var1, TextGame.ia, var3, var2, 0, mFont.k);
                  } else if (Char.getMyChar().charFocus.cTypePk == 6) {
                     var2 += 12;
                     mFont.i.drawString(var1, TextGame.ib, var3, var2, 0, mFont.k);
                  }
               } else if (Char.getMyChar().mobFocus != null) {
                  if (Char.getMyChar().mobFocus.s == 96) {
                     var2 += 12;
                     mFont.i.drawString(var1, TextGame.ia, var3, var2, 0, mFont.k);
                  } else if (Char.getMyChar().mobFocus.s == 97) {
                     var2 += 12;
                     mFont.i.drawString(var1, TextGame.hz, var3, var2, 0, mFont.k);
                  } else if (Char.getMyChar().mobFocus.s == 93) {
                     var2 += 12;
                     mFont.i.drawString(var1, TextGame.ib, var3, var2, 0, mFont.k);
                  } else {
                     var2 += 12;
                     mFont.i.drawString(var1, TextGame.ic, var3, var2, 0, mFont.k);
                  }
               }
            } else if (Char.getMyChar().isHumanz()) {
               if (Char.getMyChar().ca == null) {
                  byte var10;
                  if ((var10 = getTaskMapId()) >= 0) {
                     mFont var27 = mFont.i;
                     String var33 = TextGame.hy + " " + TileMap.u[var10];
                     var2 += 12;
                     var27.drawString(var1, var33, var3, var2, 0, mFont.k);
                  }
               } else {
                  String var43 = Char.getMyChar().ca.e[Char.getMyChar().ca.a];

                  for (int var26 = 0; var43 == null; var43 = Char.getMyChar().ca.e[Char.getMyChar().ca.a - var26]) {
                     var26++;
                  }

                  if (Char.getMyChar().ca.b[Char.getMyChar().ca.a] != -1) {
                     var43 = var43 + " " + Char.getMyChar().ca.f + "/" + Char.getMyChar().ca.b[Char.getMyChar().ca.a];
                  }

                  if (GameCanvas.x > 0 && GameCanvas.w % 10 > 4) {
                     var2 += 12;
                     mFont.j.drawString(var1, var43, var3, var2, 0, mFont.k);
                  } else {
                     var2 += 12;
                     mFont.i.drawString(var1, var43, var3, var2, 0, mFont.k);
                  }
               }
            }

            if (Char.getMyChar().mobFocus != null) {
               MobTemplate var47 = Char.getMyChar().mobFocus.getTemplate();
               String var49 = var47.g + " id:" + Char.getMyChar().mobFocus.s + " lv" + Char.getMyChar().mobFocus.level;
               if (Char.getMyChar().mobFocus.s != 0 && Char.getMyChar().mobFocus.s != 142 && Char.getMyChar().mobFocus.s != 143) {
                  var49 = var49 + ": " + Char.getMyChar().mobFocus.hp + "/" + Char.getMyChar().mobFocus.maxHp;
               }

               var1.setColor(Char.getMyChar().mobFocus.getHPColor());
               var2 += 12;
               var1.fillRect(var3, var2 + 3, 5, 5);
               var1.setColor(0);
               var1.drawRect(var3, var2 + 3, 5, 5);
               mFont.i.drawString(var1, var49, var3 + 12, var2, 0, mFont.k);
            } else if (Char.getMyChar().npcFocus != null) {
               var2 += 12;
               mFont.j.drawString(var1, Char.getMyChar().npcFocus.npcTemplate.name, var3, var2, 0, mFont.k);
            } else if (Char.getMyChar().charFocus != null) {
               var1.setColor(Char.getMyChar().charFocus.getClassColor());
               var2 += 12;
               var1.fillRect(var3, var2 + 3, 5, 5);
               var1.setColor(0);
               var1.drawRect(var3, var2 + 3, 5, 5);
               mFont.i
                  .drawString(
                     var1,
                     Char.getMyChar().charFocus.cName
                        + " lv"
                        + Char.getMyChar().charFocus.cLevel
                        + ": "
                        + Char.getMyChar().charFocus.cHP
                        + "/"
                        + Char.getMyChar().charFocus.cMaxHP,
                     var3 + 12,
                     var2,
                     0,
                     mFont.k
                  );
            }

            if (GameCanvas.j) {
               if (TileMap.bgID == 1) {
                  mFont var31 = mFont.i;
                  String var37 = TextGame.dg + ": " + Char.getMyChar().de;
                  var2 += 12;
                  var31.drawString(var1, var37, var3, var2, 0, mFont.k);
                  var31 = mFont.i;
                  var37 = TextGame.dh + ": " + Char.getMyChar().df;
                  var2 += 12;
                  var31.drawString(var1, var37, var3, var2, 0, mFont.k);
               } else if (TileMap.bgID == 2 || TileMap.mapID == 114 || TileMap.mapID == 115 || TileMap.mapID == 116) {
                  mFont var30 = mFont.i;
                  String var36 = TextGame.di + ": " + Char.dx;
                  var2 += 12;
                  var30.drawString(var1, var36, var3, var2, 0, mFont.k);
               } else if (TileMap.bgID == 3) {
                  mFont var28 = mFont.i;
                  String var34 = TextGame.di + ": " + Char.dy;
                  var2 += 12;
                  var28.drawString(var1, var34, var3, var2, 0, mFont.k);
                  var28 = mFont.i;
                  var34 = TextGame.ir[Char.getCT()];
                  var2 += 12;
                  var28.drawString(var1, var34, var3, var2, 0, mFont.k);
               }
            }

            var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
         }
      } catch (Exception var17) {
      }
   }

   private void paintTouchControl(mGraphics var1) {
      if (GameCanvas.g && (!GameCanvas.af.a || !GameCanvas.i) && GameCanvas.aj == null && ChatPopup.f == null && !GameCanvas.af.a && !isPaintPopup()) {
         resetTranslate(var1);
         if (!ChatTextField.update().b) {
            var1.drawImage(ji, kq + 17, kr + 17, 3);
         }

         if (!this.isNotPaintTouchControl()) {
            var1.drawImage(jl, ko, kp, 0);
            var1.drawRegion(jg, 0, 0, mGraphics.getImageWidth(jg), mGraphics.getImageHeight(jg), 3, ko + 15, kp + 16, 3);
            if (mScreen.g == 4) {
               var1.drawImage(jm, ko, kp, 0);
               var1.drawRegion(jh, 0, 0, mGraphics.getImageWidth(jg), mGraphics.getImageHeight(jg), 3, ko + 15, kp + 16, 3);
            }

            var1.drawImage(jl, ks, kt, 0);
            var1.drawRegion(jg, 0, 0, mGraphics.getImageWidth(jg), mGraphics.getImageHeight(jg), 0, ks + 17, kt + 16, 3);
            if (mScreen.g == 6) {
               var1.drawImage(jm, ks, kt, 0);
               var1.drawRegion(jh, 0, 0, mGraphics.getImageWidth(jg), mGraphics.getImageHeight(jg), 0, ks + 17, kt + 16, 3);
            }

            var1.drawImage(jl, kw, kx, 0);
            var1.drawRegion(jg, 0, 0, mGraphics.getImageWidth(jg), mGraphics.getImageHeight(jg), 7, kw + 17, kx + 14, 3);
            if (mScreen.g == 3) {
               var1.drawImage(jm, kw, kx, 0);
               var1.drawRegion(jh, 0, 0, mGraphics.getImageWidth(jg), mGraphics.getImageHeight(jg), 7, kw + 17, kx + 14, 3);
            }

            if (Char.getMyChar().ctaskId > 1) {
               var1.drawImage(jl, ky, kz, 0);
               if (mScreen.g == 10) {
                  var1.drawImage(jm, ky, kz, 0);
               }

               var1.drawImage(jn, ky + 16, kz + 15, 3);
               mFont.s.drawString(var1, "" + mpPotion, ky + 22, kz + 20, 1);
               var1.drawImage(jl, la, lb, 0);
               if (mScreen.g == 11) {
                  var1.drawImage(jm, la, lb, 0);
               }

               var1.drawImage(jo, la + 16, lb + 15, 3);
               mFont.s.drawString(var1, "" + hpPotion, la + 22, lb + 20, 1);
               var1.drawImage(jl, lc, ld, 0);
               if (mScreen.g == 13) {
                  var1.drawImage(jm, lc, ld, 0);
               }

               var1.drawImage(jk, lc + 16, ld + 16, 3);
            }

            var1.drawImage(jp, ku, kv, 0);
            if (mScreen.g == 5) {
               var1.drawImage(jq, ku, kv, 0);
            }
         }
      }
   }

   private void paintSelectedSkill(mGraphics var1) {
      if (GameCanvas.aj == null
         && ChatPopup.f == null
         && !GameCanvas.af.a
         && !isPaintPopup()
         && super.b != this.fj
         && (!GameCanvas.g || Char.getMyChar().vSkill.size() >= 2)
         && ha) {
         for (int var2 = 0; var2 < jz.length; var2++) {
            if (GameCanvas.i) {
               if (Info.a > 0) {
                  lf[var2] = 55 + Info.a;
               } else {
                  lf[var2] = 55;
               }
            }

            if (GameCanvas.g && GameCanvas.h) {
               var1.drawImage(jr, lg + le[var2] - 1, lf[var2] - 1, 0);
            } else {
               var1.setColor(16764040);
               var1.drawRect(lg + le[var2] - 1, lf[var2] - 1, 25, 25);
            }

            Skill var3 = jz[var2];
            if (var2 == this.kj && !isPaintUI() && GameCanvas.w % 10 > 5) {
               var1.setColor(16777215);
               var1.fillRect(lg + le[var2] + 1, lf[var2] + 1, 22, 22);
            } else if (!GameCanvas.g) {
               var1.setColor(0);
               var1.fillRect(lg + le[var2], lf[var2], 24, 24);
            }

            if (var3 != null) {
               if (var3 == Char.getMyChar().myskill) {
                  var1.setColor(16711680);
                  var1.drawRect(lg + le[var2] - 1, lf[var2] - 1, 25, 25);
               }

               var3.paint(lg + le[var2] + 12, lf[var2] + 12, var1);
            }
         }
      }
   }

   public static final void startFlyText(String var0, int var1, int var2, int var3, int var4, int var5) {
      var3 = -1;

      for (int var7 = 0; var7 < 5; var7++) {
         if (lo[var7] == -1) {
            var3 = var7;
            break;
         }
      }

      if (var3 != -1) {
         lp[var3] = var5;
         lj[var3] = var0;
         lk[var3] = var1;
         ll[var3] = var2;
         lm[var3] = 0;
         ln[var3] = -2;
         lo[var3] = 0;
      }
   }

   public static final void startLanterns(int var0, int var1) {
      vLanterns.addElement(new Lanterns(var0, var1));
   }

   public static final boolean startSplash(int var0, int var1, int var2) {
      int var3 = ls[0] == -1 ? 0 : 1;
      if (ls[var3] != -1) {
         return false;
      } else {
         ls[var3] = 0;
         lu[var3] = var2;
         lq[var3] = var0;
         lr[var3] = var1;
         return true;
      }
   }

   private void loadCmdBar() {
      if (mi == null) {
         mi = new Image[2];

         for (int var1 = 0; var1 < 2; var1++) {
            mi[var1] = GameCanvas.loadImage("/u/c" + var1 + ".png");
         }
      }

      lz = mGraphics.getImageWidth(mi[0]);
      ma = mGraphics.getImageWidth(mi[1]);
      mb = i - lz - ma + 1;
      mc = 63;
      md = lx + 7;
      me = i - 84 - 30 + 15;
      mg = i - 44 - 4;
      mh = 5;
      if (GameCanvas.aa > 176) {
         mb -= 50;
         me -= 50;
         mg -= 50;
         mc += 15;
         me -= 15;
      }

      this.loadInforBar();
   }

   private void loadInforBar() {
      if (GameCanvas.g) {
         me = 82;
         mf = 57;
         mc = 52;
         md = GameCanvas.av ? 25 : 10 + Info.a;
         mg = i - 61;
         if (GameCanvas.i) {
            kq = i / 2 - 2;
            kr = kn + 50;
         } else {
            this.ka.g = 6 + Info.a;
            kq = i - 100;
            kr = 2 + Info.a;
         }

         TileMap.setPosMiniMap(GameCanvas.aa - 60, GameCanvas.av ? 16 : Info.a, 60, 42);
      }
   }

   private void paintTrangbi(mGraphics var1) {
      if (aw == 4) {
         var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
         Paint.paintFrame(fe, fd, ff, fg, var1);
         var1.setColor(Paint.a);
         paintTitle(var1, TextGame.fg[aw], true);
         if (currentCharViewInfo.arrItemBody == null) {
            GameCanvas.paintShukiren(fe + 90, fd + 75, var1, false);
            mFont.e.drawString(var1, TextGame.y, fe + ff / 2, fd + 90, 2);
         } else {
            var1.setColor(13606712);
            var1.drawRect(fe + 33, fd + (GameCanvas.j ? 87 : 34), ff - 67, GameCanvas.j ? 76 : 128);
            int var2 = indexSize - 2;
            int var3 = 0;

            for (int var4 = 0; var4 < 16; var4++) {
               if (var4 == 0 || var4 == 2 || var4 == 4 || var4 == 6 || var4 == 8) {
                  var1.setColor(0);
                  var1.fillRect(fe + 4 + 1, fd + 35 + var4 / 2 * var2 + 1, var2 - 1, var2 - 1);
                  if (mj == 0) {
                     if (TextGame.kj[var4].length > 1) {
                        mFont.k.drawString(var1, TextGame.kj[var4][0], fe + 7 + 11, fd + 36 + var4 / 2 * var2 + 2, 2);
                        mFont.k.drawString(var1, TextGame.kj[var4][1], fe + 7 + 11, fd + 36 + var4 / 2 * var2 + 2 + 9, 2);
                     } else {
                        mFont.k.drawString(var1, TextGame.kj[var4][0], fe + 7 + 11, fd + 36 + var4 / 2 * var2 + 2 + 5, 2);
                     }
                  }
               } else if (var4 == 1 || var4 == 3 || var4 == 5 || var4 == 7 || var4 == 9) {
                  var1.setColor(0);
                  var1.fillRect(fe + ff - var2 - 4, fd + 35 + var4 / 2 * var2 + 1, var2 - 1, var2 - 1);
                  if (mj == 0) {
                     if (TextGame.kj[var4].length > 1) {
                        mFont.k.drawString(var1, TextGame.kj[var4][0], fe + ff - var2 / 2 - 4, fd + 36 + var4 / 2 * var2 + 2, 2);
                        mFont.k.drawString(var1, TextGame.kj[var4][1], fe + ff - var2 / 2 - 4, fd + 36 + var4 / 2 * var2 + 2 + 9, 2);
                     } else {
                        mFont.k.drawString(var1, TextGame.kj[var4][0], fe + ff - var2 / 2 - 4, fd + 36 + var4 / 2 * var2 + 2 + 5, 2);
                     }
                  }
               } else if (var4 == 9 || var4 == 10 || var4 == 11 || var4 == 12 || var4 == 13 || var4 == 14 || var4 == 15) {
                  int var5 = fe + 4 + 1 + var3 * (var2 + 2);
                  int var6 = fd + 35 + var2 * 5 + 1;
                  var1.setColor(0);
                  var1.fillRect(var5, fd + 35 + var2 * 5 + 1, var2 - 1, var2 - 1);
                  if (mj == 0) {
                     if (TextGame.kj[var4].length > 1) {
                        mFont.k.drawString(var1, TextGame.kj[var4][0], var5 + var2 / 2, var6 + 2, 2);
                        mFont.k.drawString(var1, TextGame.kj[var4][1], var5 + var2 / 2, var6 + 2 + 9, 2);
                     } else {
                        mFont.k.drawString(var1, TextGame.kj[var4][0], var5 + var2 / 2, var6 + 2 + 5, 2);
                     }
                  }

                  var3++;
               }
            }

            if (mj == 0) {
               for (int var18 = 0; var18 < 16; var18++) {
                  Item var8;
                  if ((var8 = currentCharViewInfo.arrItemBody[var18]) != null) {
                     if (var8.eff == null) {
                        var8.eff = ad[56];
                     }

                     int var9 = var8.lvTL();
                     if (var8.indexUI == 0 || var8.indexUI == 2 || var8.indexUI == 4 || var8.indexUI == 6 || var8.indexUI == 8 || var8.indexUI == 10) {
                        int var25 = fe + 4;
                        int var29 = fd + 34 + var8.indexUI / 2 * var2;
                        this.paintItem(var1, var8, var25 - 1, var29, 0, 1);
                        if (Code.isShowTL) {
                           if (var8.indexUI != 10) {
                              mFont.e.drawString(var1, "+" + var8.upgrade + ",TL" + var9, var25 + 15, var29 + 10, 0);
                           } else {
                              mFont.e.drawString(var1, "+" + var8.upgrade, var25 + 3, var29 + 25, 0);
                           }
                        }
                     } else if (var8.indexUI != 1 && var8.indexUI != 3 && var8.indexUI != 5 && var8.indexUI != 7 && var8.indexUI != 9) {
                        if (var8.indexUI == 11 || var8.indexUI == 12 || var8.indexUI == 13 || var8.indexUI == 14 || var8.indexUI == 15) {
                           if (var8.indexUI == 10) {
                              var3 = 1;
                           } else if (var8.indexUI == 11) {
                              var3 = 2;
                           } else if (var8.indexUI == 12) {
                              var3 = 3;
                           } else if (var8.indexUI == 13) {
                              var3 = 4;
                           } else if (var8.indexUI == 14) {
                              var3 = 5;
                           } else if (var8.indexUI == 15) {
                              var3 = 6;
                           }

                           int var24 = fe + 2 + 1 + var3 * (var2 + 2) - var2;
                           int var28 = fd + 35 + var2 * 5;
                           this.paintItem(var1, var8, var24 - 2, var28 - 1, 0, 1);
                           if (Code.isShowTL) {
                              if (var8.indexUI == 12) {
                                 mFont.e.drawString(var1, "TL" + var9, var24 + 1, var28 + 25, 0);
                              } else {
                                 mFont.e.drawString(var1, "+" + var8.upgrade, var24 + 3, var28 + 25, 0);
                              }
                           }
                        }
                     } else {
                        int var23 = fe + ff - var2 - 5;
                        int var7 = fd + 35 + var8.indexUI / 2 * var2;
                        this.paintItem(var1, var8, var23 - 1, var7 - 1, 0, 1);
                        if (Code.isShowTL) {
                           mFont.e.drawString(var1, "+" + var8.upgrade + ",TL" + var9, var23 - 35, var7 + 10, 0);
                        }
                     }

                     if (GameCanvas.w % 4 == 0) {
                        var8.indexEff++;
                        if (var8.indexEff >= var8.eff.b.length) {
                           var8.indexEff = 0;
                        }
                     }
                  }
               }
            }

            if (mj > 0) {
               for (int var19 = 0; var19 < 16; var19++) {
                  Item var33;
                  if ((var33 = currentCharViewInfo.arrItemBody[var19 + mj]) != null) {
                     int var26 = var33.indexUI - 16;
                     if (var33.eff == null) {
                        var33.eff = ad[56];
                     }

                     if (var26 == 0 || var26 == 2 || var26 == 4 || var26 == 6 || var26 == 8 || var26 == 10) {
                        int var32 = fe + 4;
                        int var36 = fd + 34 + var26 / 2 * var2;
                        this.paintItem(var1, var33, var32 - 1, var36, 0, 1);
                     } else if (var26 != 1 && var26 != 3 && var26 != 5 && var26 != 7 && var26 != 9) {
                        if (var26 == 11 || var26 == 12 || var26 == 13 || var26 == 14 || var26 == 15) {
                           if (var26 == 10) {
                              var3 = 1;
                           } else if (var26 == 11) {
                              var3 = 2;
                           } else if (var26 == 12) {
                              var3 = 3;
                           } else if (var26 == 13) {
                              var3 = 4;
                           } else if (var26 == 14) {
                              var3 = 5;
                           } else if (var26 == 15) {
                              var3 = 6;
                           }

                           int var31 = fe + 2 + 1 + var3 * (var2 + 2) - var2;
                           int var35 = fd + 35 + var2 * 5;
                           this.paintItem(var1, var33, var31 - 2, var35 - 1, 0, 1);
                        }
                     } else {
                        int var30 = fe + ff - var2 - 5;
                        int var34 = fd + 35 + var26 / 2 * var2;
                        this.paintItem(var1, var33, var30 - 1, var34 - 1, 0, 1);
                     }

                     if (GameCanvas.w % 4 == 0) {
                        var33.indexEff++;
                        if (var33.indexEff >= var33.eff.b.length) {
                           var33.indexEff = 0;
                        }
                     }
                  }
               }
            }

            for (int var20 = 0; var20 < 16; var20++) {
               if (indexTitle == 1 && var20 == indexSelect) {
                  if (var20 == 0 || var20 == 2 || var20 == 4 || var20 == 6 || var20 == 8) {
                     var1.setColor(16777215);
                     var1.drawRect(fe + 4, fd + 35 + var20 / 2 * var2, var2, var2);
                     paintSelectHighlight(fe + 5 - 2, fd + 35 + var20 / 2 * var2 - 1, var1);
                  } else if (var20 == 1 || var20 == 3 || var20 == 5 || var20 == 7 || var20 == 9) {
                     var1.setColor(16777215);
                     var1.drawRect(fe + ff - var2 - 4 - 1, fd + 35 + var20 / 2 * var2, var2, var2);
                     paintSelectHighlight(fe + ff - var2 - 4 - 2, fd + 35 + var20 / 2 * var2 - 1, var1);
                  } else if (var20 == 9 || var20 == 10 || var20 == 11 || var20 == 12 || var20 == 13 || var20 == 14 || var20 == 15) {
                     if (var20 == 9) {
                        var3 = 0;
                     } else if (var20 == 10) {
                        var3 = 1;
                     } else if (var20 == 11) {
                        var3 = 2;
                     } else if (var20 == 12) {
                        var3 = 3;
                     } else if (var20 == 13) {
                        var3 = 4;
                     } else if (var20 == 14) {
                        var3 = 5;
                     } else if (var20 == 15) {
                        var3 = 6;
                     }

                     int var22 = fe + 2 + 1 + var3 * (var2 + 2) - var2;
                     int var27 = fd + 35 + var2 * 5;
                     var1.setColor(16777215);
                     var1.drawRect(var22 - 1, var27, var2, var2);
                     paintSelectHighlight(var22 - 2, var27 - 1, var1);
                  }
               }
            }

            int var21 = GameCanvas.j ? -25 : 16;
            Part var10 = ac[currentCharViewInfo.head];
            Part var11 = ac[currentCharViewInfo.leg];
            Part var12 = ac[currentCharViewInfo.body];
            Part var13 = ac[currentCharViewInfo.weapon];
            if (currentCharViewInfo.arrItemBody != null && currentCharViewInfo.arrItemBody[11] != null) {
               var10 = ac[currentCharViewInfo.arrItemBody[11].template.part];
            }

            if (var10.a != null && var10.a.length >= 8) {
               for (int var16 = 0; var16 < var10.a.length; var16++) {
                  if (var10.a[var16] == null || !SmallImage.isExitsImage(var10.a[var16].a)) {
                     Char.getMyChar();
                     var10 = Char.getDefaultHead(Char.getMyChar().cgender);
                     break;
                  }
               }
            } else {
               Char.getMyChar();
               var10 = Char.getDefaultHead(Char.getMyChar().cgender);
            }

            var2 = currentCharViewInfo.m % 15 < 5 ? 0 : 1;
            int[] var14 = currentCharViewInfo.getClassCoat();
            if (currentCharViewInfo.ID_WEA_PONE > -1) {
               currentCharViewInfo.paintWeaponUIBot(var1, k, m - 24, var2);
            }

            if (currentCharViewInfo.ID_PP > -1) {
               currentCharViewInfo.paintPPUIBot(var1, k, m - 24, var2);
            }

            if (var14 != null && currentCharViewInfo.ID_PP == -1) {
               if (Char.getMyChar().dg == 0) {
                  SmallImage.drawSmallImage(
                     var1,
                     var14[Char.getMyChar().dg],
                     k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][1] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].b - 2,
                     m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][2] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].c + 16,
                     0,
                     0
                  );
               } else if (Char.getMyChar().dg == 1) {
                  SmallImage.drawSmallImage(
                     var1,
                     var14[Char.getMyChar().dg],
                     k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][1] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].b - 9,
                     m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][2] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].c + 16,
                     0,
                     0
                  );
               } else if (Char.getMyChar().dg == 2) {
                  SmallImage.drawSmallImage(
                     var1,
                     var14[Char.getMyChar().dg],
                     k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][1] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].b - 12,
                     m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][2] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].c + 16,
                     0,
                     0
                  );
               } else {
                  SmallImage.drawSmallImage(
                     var1,
                     var14[Char.getMyChar().dg],
                     k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][1] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].b - 9,
                     m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][2] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].c + 16,
                     0,
                     0
                  );
               }
            }

            currentCharViewInfo.paintClanEffect(
               var1,
               k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][1] + var12.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][0]].b + 18,
               m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][2] + var11.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][0]].c + 5
            );
            if (currentCharViewInfo.ID_WEA_PONE == -1) {
               SmallImage.drawSmallImage(
                  var1,
                  var13.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][3][0]].a,
                  k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][3][1] + var13.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][3][0]].b,
                  m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][3][2] + var13.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][3][0]].c,
                  0,
                  0
               );
            }

            if (currentCharViewInfo.ID_LEG > -1) {
               currentCharViewInfo.paintLegUI(var1, k, m - 24, var2);
            } else {
               SmallImage.drawSmallImage(
                  var1,
                  var11.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][0]].a,
                  k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][1] + var11.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][0]].b,
                  m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][2] + var11.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][0]].c,
                  0,
                  0
               );
            }

            if (currentCharViewInfo.ID_Body > -1) {
               currentCharViewInfo.paintBodyUI(var1, k, m - 24, var2);
            } else {
               SmallImage.drawSmallImage(
                  var1,
                  var12.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][0]].a,
                  k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][1] + var12.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][0]].b,
                  m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][2] + var12.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][0]].c,
                  0,
                  0
               );
            }

            if (currentCharViewInfo.ID_HAIR > -1) {
               currentCharViewInfo.paintHeadUI(var1, k, m - 24, var2);
            } else {
               SmallImage.drawSmallImage(
                  var1,
                  var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].a,
                  k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][1] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].b,
                  m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][2] + var10.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][0][0]].c,
                  0,
                  0
               );
            }

            if (currentCharViewInfo.ID_MAT_NA > -1) {
               currentCharViewInfo.paintMatNaUI(var1, k, m - 24, var2);
            }

            currentCharViewInfo.paintClanEffect(
               var1,
               k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][1] + var12.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][0]].b + 5,
               m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][2] + var11.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][0]].c + 5
            );
            currentCharViewInfo.paintClanEffect2(
               var1,
               k + Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][1] + var12.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][2][0]].b + 22,
               m + var21 - Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][2] + var11.a[Char.ea[currentCharViewInfo.m % 15 < 5 ? 0 : 1][1][0]].c + 5
            );
            if (currentCharViewInfo.ID_PP > -1) {
               currentCharViewInfo.paintPPUITop(var1, k, m - 24, var2);
            }

            if (currentCharViewInfo.ID_WEA_PONE > -1) {
               currentCharViewInfo.paintWeaponUITop(var1, k, m - 24, var2);
            }

            if (this.gg != null && GameCanvas.g && super.b == null) {
               Command1 var15 = this.gg;
               if (!this.gg.j) {
                  var1.drawImage(ea, var15.f, var15.g, 0);
               } else {
                  var1.drawImage(eb, var15.f, var15.g, 0);
               }

               mFont.d.drawString(var1, var15.a, var15.f + 36, var15.g + 6, 2);
            }
         }
      }
   }

   private void paintThongtin(mGraphics var1) {
      if (aw == 5) {
         var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
         Paint.paintFrame(fe, fd, ff, fg, var1);
         var1.setColor(Paint.a);
         paintTitle(var1, TextGame.fg[aw], true);
         resetTranslate(var1);
         var1.setColor(0);
         var1.fillRect(fe + 2, fd + 31, 171, fg - 34);
         var1.setColor(13606712);
         var1.drawRect(fe + 3, fd + 32, 168, fg - 37);
         var1.setColor(Paint.a);
         var1.fillRect(fe + 4, fd + 34, 166, fg - 39);
         if (currentCharViewInfo.arrItemMounts[4] != null) {
            mFont.e.drawString(var1, currentCharViewInfo.arrItemMounts[4].template.name, fe + 90, oe + 2, 2);
            int var2 = currentCharViewInfo.arrItemMounts[4].sys + 1;

            for (int var3 = 0; var3 < var2; var3++) {
               SmallImage.drawSmallImage(var1, 628, fe + 90 + var3 * 12 - var2 * 6, oe + 20, 0, 3);
            }
         } else {
            mFont.e.drawString(var1, TextGame.rh, fe + 90, oe + 2, 2);
         }

         for (int var12 = 0; var12 < currentCharViewInfo.arrItemMounts.length - 1; var12++) {
            if (currentCharViewInfo.arrItemMounts[var12] != null) {
               this.paintItem(var1, currentCharViewInfo.arrItemMounts[var12], this.jw[var12], this.jx[var12]);
               if (Code.isShowTL) {
                  mFont.e
                     .drawString(
                        var1, "TL" + currentCharViewInfo.arrItemMounts[var12].lvTL(), this.jw[var12] + 7, this.jx[var12] + (var12 % 2 == 0 ? -10 : 30), 0
                     );
               }
            } else {
               var1.setColor(6425);
               var1.fillRect(this.jw[var12] - 1, this.jx[var12] - 1, indexSize + 3, indexSize + 3);
               if (var12 == 0) {
                  if (currentCharViewInfo.isHaveMoto()) {
                     mFont.k.drawString(var1, TextGame.kj[22][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[22][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  } else {
                     mFont.k.drawString(var1, TextGame.kj[19][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[19][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  }
               } else if (var12 == 1) {
                  if (currentCharViewInfo.isHaveMoto()) {
                     mFont.k.drawString(var1, TextGame.kj[20][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[20][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  } else {
                     mFont.k.drawString(var1, TextGame.kj[16][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[16][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  }
               } else if (var12 == 2) {
                  if (currentCharViewInfo.isHaveMoto()) {
                     mFont.k.drawString(var1, TextGame.kj[21][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[21][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  } else {
                     mFont.k.drawString(var1, TextGame.kj[17][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[17][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  }
               } else if (var12 == 3) {
                  if (currentCharViewInfo.isHaveMoto()) {
                     mFont.k.drawString(var1, TextGame.kj[23][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[23][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  } else {
                     mFont.k.drawString(var1, TextGame.kj[18][0], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 - 10, 2);
                     mFont.k.drawString(var1, TextGame.kj[18][1], this.jw[var12] + indexSize / 2, this.jx[var12] + indexSize / 2 + 2, 2);
                  }
               }
            }

            if (indexSelect == var12 && indexTitle == 1 && indexSelect < 4) {
               var1.setColor(16777215);
            } else {
               var1.setColor(12281361);
            }

            var1.drawRect(this.jw[var12], this.jx[var12], indexSize, indexSize);
         }

         int var13 = this.jw[0] + indexSize + 7;
         int var17 = this.jx[0] - 5;
         var1.setColor(6425);
         var1.fillRect(var13, var17, 84, 75);
         if (indexSelect == 4) {
            var1.setColor(16777215);
         } else {
            var1.setColor(12281361);
         }

         var1.drawRect(var13, var17, 84, 75);
         int var4 = 0;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         int var8 = 0;
         if (currentCharViewInfo.ID_HORSE > -1) {
            currentCharViewInfo.paintHorseUI(var1, var13 + 35, var17 + 55);
         }

         if (currentCharViewInfo.arrItemMounts[4] != null) {
            if (currentCharViewInfo.isHaveNewMount()) {
               int[][] var10 = (int[][])CharPartInfo.h.conskey(String.valueOf(currentCharViewInfo.arrItemMounts[4].template.id));
               if (GameCanvas.w % 20 > 15) {
                  SmallImage.drawSmallImage(var1, var10[0][0], var13 + 45 - 10, var17 + 35, 0, 3);
               } else {
                  SmallImage.drawSmallImage(var1, var10[0][1], var13 + 45 - 10, var17 + 35, 0, 3);
               }
            } else if (currentCharViewInfo.isHaveMoto()) {
               if (currentCharViewInfo.arrItemMounts[4].template.id == 485) {
                  if (currentCharViewInfo.arrItemMounts[4].sys < 2) {
                     SmallImage.drawSmallImage(var1, 1800, var13 + 45, var17 + 35, 0, 3);
                  } else {
                     SmallImage.drawSmallImage(var1, 2063, var13 + 45, var17 + 35, 0, 3);
                  }
               } else if (currentCharViewInfo.arrItemMounts[4].template.id == 524) {
                  if (currentCharViewInfo.arrItemMounts[4].sys < 2) {
                     SmallImage.drawSmallImage(var1, 2067, var13 + 45, var17 + 35, 0, 3);
                  } else {
                     SmallImage.drawSmallImage(var1, 2071, var13 + 45, var17 + 35, 0, 3);
                  }
               }
            } else if (currentCharViewInfo.isHaveWolf()) {
               if (currentCharViewInfo.arrItemMounts[4].template.id == 443) {
                  if (currentCharViewInfo.arrItemMounts[4].sys < 2) {
                     if (GameCanvas.w % 20 > 15) {
                        SmallImage.drawSmallImage(var1, 1801, var13 + 45, var17 + 35, 0, 3);
                     } else {
                        SmallImage.drawSmallImage(var1, 1802, var13 + 45, var17 + 35, 0, 3);
                     }
                  } else if (GameCanvas.w % 20 > 15) {
                     SmallImage.drawSmallImage(var1, 2080, var13 + 45, var17 + 35, 0, 3);
                  } else {
                     SmallImage.drawSmallImage(var1, 2081, var13 + 45, var17 + 35, 0, 3);
                  }
               } else if (currentCharViewInfo.arrItemMounts[4].template.id == 523) {
                  if (GameCanvas.w % 20 > 15) {
                     SmallImage.drawSmallImage(var1, 2062, var13 + 45, var17 + 35, 0, 3);
                  } else {
                     SmallImage.drawSmallImage(var1, 2061, var13 + 45, var17 + 35, 0, 3);
                  }
               }
            }

            if (currentCharViewInfo.arrItemMounts[4].options != null) {
               for (int var9 = 0; var9 < currentCharViewInfo.arrItemMounts[4].options.size(); var9++) {
                  ItemOption var19;
                  if ((var19 = (ItemOption)currentCharViewInfo.arrItemMounts[4].options.elementAt(var9)).c.a == 65) {
                     var4 = var19.a;
                  } else if (var19.c.a == 66) {
                     var5 = var19.a;
                  }
               }
            }

            var6 = var4 * 85 / 1000;
            var7 = var5 * 85 / 1000;
            var8 = currentCharViewInfo.arrItemMounts[4].upgrade + 1;
         }

         int var18 = od + 5;
         var13 = oe + 112;
         mFont.e.drawString(var1, TextGame.du + ": ", var18, var13, 0);
         mFont.e.drawString(var1, String.valueOf(var8), var18 + 70, var13, 0);
         if (currentCharViewInfo.isHaveMoto()) {
            mFont var11 = mFont.e;
            String var20 = TextGame.rw + ": ";
            var13 += 15;
            var11.drawString(var1, var20, var18, var13, 0);
         } else {
            mFont var24 = mFont.e;
            String var21 = TextGame.ha + ": ";
            var13 += 15;
            var24.drawString(var1, var21, var18, var13, 0);
         }

         var1.setColor(6425);
         var1.fillRect(var18 + 70, var13, 85, 14);
         var1.setColor(371981);
         var1.fillRect(var18 + 70, var13, var6, 14);
         var1.setColor(5131338);
         var1.drawRect(var18 + 70, var13, 85, 14);
         mFont.i.drawString(var1, var4 + "/" + 1000, var18 + 113, var13 + 2, 2);
         if (currentCharViewInfo.isHaveMoto()) {
            mFont var25 = mFont.e;
            String var22 = TextGame.rx + ": ";
            var13 += 17;
            var25.drawString(var1, var22, var18, var13, 0);
         } else {
            mFont var26 = mFont.e;
            String var23 = TextGame.rg + ": ";
            var13 += 17;
            var26.drawString(var1, var23, var18, var13, 0);
         }

         var1.setColor(6425);
         var1.fillRect(var18 + 70, var13, 85, 14);
         var1.setColor(16711680);
         var1.fillRect(var18 + 70, var13, var7, 14);
         var1.setColor(5131338);
         var1.drawRect(var18 + 70, var13, 85, 14);
         mFont.i.drawString(var1, var5 + "/" + 1000, var18 + 113, var13 + 2, 2);
      }
   }

   private void paintThuCuoi(mGraphics var1) {
      if (ie) {
         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.mh[aw], true);
         if (aw == 0) {
            if (Char.be != null && Char.be.a != null && !Char.be.a.equals("")) {
               int[] var2 = new int[]{1692, 1693, 1694, 1695, 1696};

               for (int var3 = 0; var3 < var2.length; var3++) {
                  var1.setColor(6425);
                  var1.fillRect(fe + var3 * indexSize + 18, fd + 32, indexSize - 2, indexSize - 2);
                  if (indexTitle == 1 && var3 == indexSelect) {
                     var1.setColor(16777215);
                  } else {
                     var1.setColor(12281361);
                  }

                  var1.drawRect(fe + var3 * indexSize + 18, fd + 32, indexSize - 2, indexSize - 2);
                  if (var3 > Char.be.e - 1) {
                     SmallImage.drawSmallImage(var1, 1697, fe + var3 * indexSize + 18 + indexSize / 2, fd + 32 + indexSize / 2, 0, 3);
                  } else {
                     SmallImage.drawSmallImage(var1, var2[var3], fe + var3 * indexSize + 18 + indexSize / 2, fd + 32 + indexSize / 2, 0, 3);
                  }
               }

               if (indexTitle == 2) {
                  var1.setColor(Paint.c);
                  var1.fillRect(fe + 7, fd + 60, ff - 14, fg - 68);
                  var1.setColor(16777215);
               } else {
                  var1.setColor(10249521);
               }

               var1.drawRect(fe + 7, fd + 60, ff - 14, fg - 68);
               od = fe + 17;
               oe = fd + 62;
               gm = 12;
               ba.setStyle(gm, 12, fe, fd + 62, ff, fg - 72, true, 1);
               ba.setClip(var1);
               mFont.d.drawString(var1, TextGame.mi[0] + Char.be.a, od, oe, 0);
               mFont.h.drawString(var1, TextGame.mi[1] + Char.be.j, od, oe += 12, 0);
               mFont.i.drawString(var1, TextGame.mi[2] + Char.be.n + "/" + (Char.be.d * 5 + 45), od, oe += 12, 0);
               mFont.i.drawString(var1, TextGame.mi[3] + Char.be.d, od, oe += 12, 0);
               mFont.i.drawString(var1, TextGame.mi[4] + Char.be.b + "/" + Char.be.c, od, oe += 12, 0);
               mFont.i.drawString(var1, TextGame.mi[5] + NinjaUtil.numberToString(String.valueOf(Char.be.g)) + " " + TextGame.ka, od, oe += 12, 0);
               mFont.i.drawString(var1, TextGame.mi[8] + NinjaUtil.numberToString(String.valueOf(Char.be.h)) + " " + TextGame.ka, od, oe += 12, 0);
               mFont.i.drawString(var1, TextGame.mi[9] + NinjaUtil.numberToString(String.valueOf(Char.be.i)) + " " + TextGame.ka, od, oe += 12, 0);
               if (mFont.i.setColor(TextGame.mi[10] + Char.be.f + " " + TextGame.mg) > os - 10) {
                  this.paintMultiLine(var1, mFont.i, TextGame.mi[10] + Char.be.f + " " + TextGame.mg, od, oe += 12, 0, ff - 20);
               } else {
                  mFont.i.drawString(var1, TextGame.mi[10] + Char.be.f + " " + TextGame.mg, od, oe += 12, 0);
               }

               if (mFont.i.setColor(TextGame.mi[12] + Char.be.o + " " + TextGame.mg) > os - 10) {
                  this.paintMultiLine(var1, mFont.i, TextGame.mi[12] + Char.be.o + " " + TextGame.mg, od, oe += 12, 0, ff - 20);
               } else {
                  mFont.i.drawString(var1, TextGame.mi[12] + Char.be.o + " " + TextGame.mg, od, oe += 12, 0);
               }

               mFont.i.drawString(var1, TextGame.mi[6] + Char.be.k, od, oe += 12, 0);
               if (this.mm == null) {
                  this.mm = splitMultiLine(mFont.j, Char.be.m);
               }

               this.paintMultiLine(var1, mFont.j, this.mm, od, oe += 12, 0);
               if (indexTitle == 2 && av >= 0) {
                  SmallImage.drawSmallImage(var1, 942, od - 8, fd + 62 + 2 + av * 12, 0, StaticObj.b);
               }

               ba.setStyle(gm, 12, fe, fd + 62, ff, fg - 72, true, 1);
            } else {
               gm = 1;
               mFont.i.drawString(var1, TextGame.no, fe + ff / 2, fd + 40, 2);
            }
         } else if (aw == 1) {
            od = fe + 5;
            oe = fd + 32;
            if (vClan.size() == 0) {
               mFont.i.drawString(var1, TextGame.no, fe + ff / 2, fd + 40, 2);
            } else {
               var1.setColor(6425);
               var1.fillRect(od - 2, oe - 2, ff - 6, indexSize * 5 + 8);
               resetTranslate(var1);
               ba.setClip(var1, od, oe, ff - 3, indexSize * 5 + 6);
               this.ml = 0;

               for (int var4 = 0; var4 < vClan.size(); var4++) {
                  Member var7 = (Member)vClan.elementAt(var4);
                  if (!gr || var7.e) {
                     if (var4 * (indexSize + indexSize / 2) >= ba.b - (indexSize + indexSize / 2)
                        && var4 * (indexSize + indexSize / 2) < ba.b + indexSize * 5 + 8) {
                        if (av == this.ml) {
                           var1.setColor(Paint.b);
                           var1.fillRect(od + 2, oe + av * (indexSize + indexSize / 2) + 2, ff - 15, indexSize + indexSize / 2 - 4);
                           var1.setColor(16777215);
                           var1.drawRect(od + 2, oe + av * (indexSize + indexSize / 2) + 2, ff - 15, indexSize + indexSize / 2 - 4);
                        } else {
                           var1.setColor(Paint.a);
                           var1.fillRect(od + 2, oe + this.ml * (indexSize + indexSize / 2) + 2, ff - 15, indexSize + indexSize / 2 - 4);
                           var1.setColor(13932896);
                           var1.drawRect(od + 2, oe + this.ml * (indexSize + indexSize / 2) + 2, ff - 15, indexSize + indexSize / 2 - 4);
                        }

                        SmallImage.drawSmallImage(var1, var7.a, od + 12, oe + this.ml * (indexSize + indexSize / 2) + 13, 0, 3);
                        if (var7.c == 4) {
                           SmallImage.drawSmallImage(var1, 1216, od + 12, oe + this.ml * (indexSize + indexSize / 2) + 30, 0, 3);
                           if (var7.e) {
                              mFont.j.drawString(var1, TextGame.nu[0] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0, mFont.k);
                              mFont.i
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.n.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.h.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           } else {
                              mFont.k.drawString(var1, TextGame.nu[0] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.k.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           }
                        } else if (var7.c == 3) {
                           SmallImage.drawSmallImage(var1, 1215, od + 12, oe + this.ml * (indexSize + indexSize / 2) + 30, 0, 3);
                           if (var7.e) {
                              mFont.j.drawString(var1, TextGame.nu[1] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0, mFont.k);
                              mFont.i
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.n.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.h.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           } else {
                              mFont.k.drawString(var1, TextGame.nu[1] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.k.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           }
                        } else if (var7.c == 2) {
                           SmallImage.drawSmallImage(var1, 1217, od + 12, oe + this.ml * (indexSize + indexSize / 2) + 30, 0, 3);
                           if (var7.e) {
                              mFont.j.drawString(var1, TextGame.nu[2] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0, mFont.k);
                              mFont.i
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.n.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.h.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           } else {
                              mFont.k.drawString(var1, TextGame.nu[2] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.k.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           }
                        } else if (var7.c == 1) {
                           SmallImage.drawSmallImage(var1, 1214, od + 12, oe + this.ml * (indexSize + indexSize / 2) + 30, 0, 3);
                           if (var7.e) {
                              mFont.j.drawString(var1, TextGame.nu[3] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0, mFont.k);
                              mFont.i
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.n.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.h.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           } else {
                              mFont.k.drawString(var1, TextGame.nu[3] + " ", od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k
                                 .drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 45, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                              mFont.k.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                              mFont.k.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                           }
                        } else if (var7.e) {
                           mFont.i.drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                           mFont.n.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                           mFont.h.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                        } else {
                           mFont.k.drawString(var1, var7.d + " - " + TextGame.dv + ": " + var7.b, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 5, 0);
                           mFont.k.drawString(var1, TextGame.mi[7] + var7.f, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 16, 0);
                           mFont.k.drawString(var1, TextGame.mi[11] + var7.g, od + 22, oe + this.ml * (indexSize + indexSize / 2) + 26, 0);
                        }
                     }

                     this.ml++;
                  }
               }

               ba.setStyle(this.ml, indexSize + indexSize / 2, od, oe, ff - 3, indexSize * 5 + 4, true, 1);
               gm = this.ml;
               paintNumCount(var1);
            }
         } else if (aw != 2) {
            if (aw == 3) {
               if (Char.be != null && Char.be.a != null && !Char.be.a.equals("") && !Char.be.l.equals("")) {
                  gm = 1;
                  od = fe + 17;
                  oe = fd + 34;
                  os = ff - 30;
                  ba.setClip(var1);
                  if (this.mn == null) {
                     this.mn = splitMultiLine(mFont.i, Char.be.l);
                  }

                  this.paintMultiLine(var1, mFont.i, this.mn, od, oe, 0);
                  if (indexTitle == 1 && av >= 0) {
                     SmallImage.drawSmallImage(var1, 942, od - 8, fd + 34 + 2 + av * 12, 0, StaticObj.b);
                  }

                  ba.setStyle(gm, 12, fe, fd + 35, ff, fg - 44, true, 1);
               } else {
                  gm = 1;
                  mFont.i.drawString(var1, TextGame.no, fe + ff / 2, fd + 40, 2);
               }
            } else if (aw == 4) {
               this.paintThanThu_Clan(var1);
            }
         } else {
            od = fe + 3;
            oe = fd + 32;
            var1.setColor(6425);
            var1.fillRect(od - 1, oe - 1, oj * indexSize + 3, 5 * indexSize + 3);
            Object var5 = null;
            if (Char.be != null && Char.be.p != null) {
               var5 = Char.be.p;
            } else {
               var5 = new Item[30];
            }

            this.paintBagItem(var1, (Item[])var5);
         }
      }
   }

   private static void paintNumCount(mGraphics var0) {
      resetTranslate(var0);
      int var1 = av;
      if (ih) {
         var1 = indexSelect;
      }

      if (var1 >= 0 && gm > 0) {
         var1 = var1 + 1 < gm ? var1 + 1 : gm;
         mFont.j.drawString(var0, var1 + "/" + gm, fe + ff / 2, fd + fg - 12, 2, mFont.k);
      }
   }

   private void updateKeyClanInfoTouch() {
      if (cr && aw != -1 && GameCanvas.aj == null) {
         if (indexTitle == 0) {
            super.a = super.b = null;
            if (aw == 0) {
               super.a = new Command1(TextGame.bd, 110221);
            }

            if (GameCanvas.n[8]) {
               indexTitle = 1;
               indexSelect = 0;
               av = 0;
               ba.clear();
               go.clear();
            }

            if (GameCanvas.n[4]) {
               indexSelect = 0;
               av = -1;
               aw--;
               ba.clear();
               go.clear();
               if (currentCharViewInfo.idChar != Char.getMyChar().idChar) {
                  if (aw < 3) {
                     aw = 5;
                  }
               } else if (aw < 0) {
                  aw = TextGame.fg.length - 1;
               }

               this.doMiniMenuInforMe();
            }

            if (GameCanvas.n[6]) {
               indexSelect = 0;
               av = -1;
               aw++;
               ba.clear();
               go.clear();
               if (currentCharViewInfo.idChar != Char.getMyChar().idChar) {
                  if (aw > 5) {
                     aw = 3;
                  }
               } else if (aw > TextGame.fg.length - 1) {
                  aw = 0;
               }

               this.doMiniMenuInforMe();
            }

            this.setLCR();
         } else if (cq && aw != 0 && aw != 4) {
            if (GameCanvas.n[2]) {
               if (--av < 0) {
                  av = gm - 1;
               }

               go.moveTo(av * go.h);
            } else if (GameCanvas.n[8]) {
               if (++av >= gm) {
                  av = 0;
               }

               go.moveTo(av * go.h);
            }
         } else if (aw == 0) {
            if (GameCanvas.n[4]) {
               if (--indexSelect < 0) {
                  indexSelect = Char.getMyChar().arrItemBag.length - 1;
               }

               super.a = super.b = null;
               this.setLCR();
               ba.moveTo(indexSelect / oj * ba.h);
               this.bagInfoFollowCursor();
            } else if (GameCanvas.n[6]) {
               if (++indexSelect >= Char.getMyChar().arrItemBag.length) {
                  indexSelect = 0;
               }

               super.a = super.b = null;
               this.setLCR();
               ba.moveTo(indexSelect / oj * ba.h);
               this.bagInfoFollowCursor();
            } else if (GameCanvas.n[8]) {
               if (indexSelect + oj <= Char.getMyChar().arrItemBag.length - 1) {
                  indexSelect = indexSelect + oj;
               }

               super.a = super.b = null;
               this.setLCR();
               ba.moveTo(indexSelect / oj * ba.h);
               this.bagInfoFollowCursor();
            } else if (GameCanvas.n[2]) {
               if (indexSelect >= 0 && indexSelect < oj) {
                  indexTitle = 0;
                  indexSelect = 0;
               } else if (indexSelect - oj >= 0) {
                  indexSelect = indexSelect - oj;
               }

               super.a = super.b = null;
               this.setLCR();
               ba.moveTo(indexSelect / oj * ba.h);
               this.bagInfoFollowCursor();
            }
         } else if (aw == 1) {
            if (!GameCanvas.n[2]) {
               if (GameCanvas.n[8]) {
                  if (indexTitle == 0) {
                     indexTitle++;
                  } else if (indexTitle == 1) {
                     if (++av >= gm) {
                        av = 0;
                     }

                     go.moveTo(av * go.h);
                  }

                  super.a = super.b = null;
                  this.setLCR();
               } else if (GameCanvas.n[4]) {
                  av = -1;
                  if (indexTitle == 1 && --indexSelect < 0) {
                     indexSelect = Char.getMyChar().nClass.c.length - 1;
                  }

                  super.a = super.b = null;
                  this.setLCR();
                  ba.moveTo(indexSelect * ba.h);
                  go.clear();
                  av = 0;
               } else if (GameCanvas.n[6]) {
                  av = -1;
                  if (indexTitle == 1 && ++indexSelect >= Char.getMyChar().nClass.c.length) {
                     indexSelect = 0;
                  }

                  super.a = super.b = null;
                  this.setLCR();
                  ba.moveTo(indexSelect * ba.h);
                  go.clear();
                  av = 0;
               }
            } else {
               if (indexTitle == 1 && av == -1) {
                  indexTitle--;
               } else if (indexTitle == 1 && av >= 0) {
                  av--;
               }

               go.moveTo(av * go.h);
            }
         } else if (aw == 2) {
            if (GameCanvas.n[2]) {
               indexTitle--;
            } else if (GameCanvas.n[8]) {
               if (++indexTitle >= 5) {
                  indexTitle = 1;
               }

               super.a = super.b = null;
               this.setLCR();
            }
         } else if (aw == 3) {
            if (av < 0) {
               av = 0;
            }

            if (GameCanvas.n[2]) {
               if (av == 0) {
                  indexTitle--;
                  av = -1;
               } else {
                  av--;
               }

               ba.moveTo(av * ba.h);
            } else if (GameCanvas.n[8]) {
               if (++av >= gm) {
                  av = 0;
               }

               ba.moveTo(av * ba.h);
            }
         } else if (aw == 4) {
            int var1 = indexSelect;
            if (indexSelect != 11 && indexSelect != 12 && indexSelect != 13 && indexSelect != 14) {
               if (indexSelect == 9) {
                  if (GameCanvas.n[2]) {
                     indexSelect -= 2;
                  } else if (GameCanvas.n[8]) {
                     indexSelect = 15;
                  } else if (GameCanvas.n[4]) {
                     indexSelect--;
                  } else if (GameCanvas.n[6]) {
                     indexSelect++;
                  }
               } else if (indexSelect == 10) {
                  if (GameCanvas.n[2]) {
                     indexSelect -= 2;
                  } else if (GameCanvas.n[4]) {
                     indexSelect--;
                  } else if (GameCanvas.n[6] || GameCanvas.n[8]) {
                     indexSelect++;
                  }
               } else if (indexSelect == 15) {
                  if (GameCanvas.n[2]) {
                     indexSelect = 9;
                  } else if (GameCanvas.n[4]) {
                     indexSelect--;
                  } else if (GameCanvas.n[8] || GameCanvas.n[6]) {
                     indexSelect = 0;
                  }
               } else if (GameCanvas.n[2]) {
                  if (indexSelect <= 1) {
                     indexSelect = 0;
                     indexTitle = 0;
                  } else {
                     indexSelect -= 2;
                  }
               } else if (GameCanvas.n[8]) {
                  if ((indexSelect += 2) > 15) {
                     indexSelect = 0;
                  }
               } else if (GameCanvas.n[4]) {
                  if (--indexSelect < 0) {
                     indexSelect = 15;
                  }
               } else if (GameCanvas.n[6] && ++indexSelect > 11) {
                  indexSelect = 0;
               }
            } else if (GameCanvas.n[2] || GameCanvas.n[4]) {
               indexSelect--;
            } else if (GameCanvas.n[6] || GameCanvas.n[8]) {
               indexSelect++;
            }

            if (var1 != indexSelect) {
               super.a = super.b = null;
               this.setLCR();
            }
         } else if (aw == 5) {
            if (GameCanvas.n[2]) {
               if (indexSelect == 4) {
                  indexSelect = 0;
                  indexTitle--;
               } else if (--indexSelect < 0) {
                  indexSelect = 0;
                  indexTitle--;
               }

               this.setLCR();
            } else if (!GameCanvas.n[4]) {
               if (GameCanvas.n[6]) {
                  if (indexSelect < 2) {
                     indexSelect = 4;
                  } else {
                     indexSelect = 2;
                  }

                  this.setLCR();
               } else if (GameCanvas.n[8]) {
                  if (++indexSelect >= 4) {
                     indexSelect = 0;
                  }

                  this.setLCR();
               }
            } else {
               if (indexSelect >= 2 && indexSelect != 4) {
                  indexSelect = 4;
               } else {
                  indexSelect = 0;
               }

               this.setLCR();
            }
         } else if (aw == 6) {
            if (qt == 0) {
               if (GameCanvas.n[2]) {
                  if (indexSelect == 4) {
                     indexSelect = 0;
                     indexTitle--;
                  } else if (--indexSelect < 0) {
                     indexSelect = 0;
                     indexTitle--;
                  }

                  this.setLCR();
               } else if (!GameCanvas.n[4]) {
                  if (GameCanvas.n[6]) {
                     if (indexSelect < 2) {
                        indexSelect = 4;
                     } else {
                        indexSelect = 2;
                     }

                     this.setLCR();
                  } else if (GameCanvas.n[8]) {
                     if (++indexSelect >= 4) {
                        indexSelect = 0;
                     }

                     this.setLCR();
                  }
               } else {
                  if (indexSelect >= 2 && indexSelect != 4) {
                     indexSelect = 4;
                  } else {
                     indexSelect = 0;
                  }

                  this.setLCR();
               }
            } else if (qt == 1) {
               if (GameCanvas.n[2]) {
                  indexTitle--;
               } else if (GameCanvas.n[8]) {
                  if (++indexTitle >= 5) {
                     indexTitle = 1;
                  }

                  super.a = super.b = null;
                  this.setLCR();
               }
            } else if (!GameCanvas.n[2]) {
               if (GameCanvas.n[8]) {
                  if (indexTitle == 0) {
                     indexTitle++;
                  } else if (indexTitle == 1) {
                     if (++av >= gm) {
                        av = 0;
                     }

                     go.moveTo(av * go.h);
                  }

                  super.a = super.b = null;
                  this.setLCR();
               } else if (GameCanvas.n[4]) {
                  av = -1;
                  if (indexTitle == 1 && --indexSelect < 0) {
                     indexSelect = Char.getMyChar().nClass.c.length - 1;
                  }

                  super.a = super.b = null;
                  this.setLCR();
                  ba.moveTo(indexSelect * ba.h);
                  go.clear();
                  av = 0;
               } else if (GameCanvas.n[6]) {
                  av = -1;
                  if (indexTitle == 1 && ++indexSelect >= Char.getMyChar().nClass.c.length) {
                     indexSelect = 0;
                  }

                  super.a = super.b = null;
                  this.setLCR();
                  ba.moveTo(indexSelect * ba.h);
                  go.clear();
                  av = 0;
               }
            } else {
               if (indexTitle == 1 && av == -1) {
                  indexTitle--;
               } else if (indexTitle == 1 && av >= 0) {
                  av--;
               }

               go.moveTo(av * go.h);
            }
         }

         if (GameCanvas.g) {
            GameScr var2 = this;
            label589:
            if (!GameCanvas.af.a && GameCanvas.aj == null) {
               if (GameCanvas.r && GameCanvas.isPointerHoldIn(fe, fd, ff, this.pb) && (!cq || GameCanvas.aa >= 320) && GameCanvas.q) {
                  if (GameCanvas.isPointerHoldIn(k - 90, fd + 5, 60, 40)) {
                     indexSelect = 0;
                     aw--;
                  }

                  if (GameCanvas.isPointerHoldIn(k + 20, fd + 5, 60, 40)) {
                     indexSelect = 0;
                     aw++;
                  }

                  cq = false;
                  ba.clear();
                  go.clear();
                  if (currentCharViewInfo.idChar != Char.getMyChar().idChar) {
                     if (aw < 3) {
                        aw = TextGame.fg.length - 1;
                     }

                     if (aw > TextGame.fg.length - 1) {
                        aw = 3;
                     }
                  } else {
                     if (aw < 0) {
                        aw = TextGame.fg.length - 1;
                     }

                     if (aw > TextGame.fg.length - 1) {
                        aw = 0;
                     }
                  }

                  indexTitle = 1;
                  indexSelect = -1;
                  this.doMiniMenuInforMe();
               }

               if (cq) {
                  ScrollResult var3;
                  if ((var3 = go.updateKeyScrollUpDown()).a || var3.c) {
                     av = var3.b;
                     indexTitle = 1;
                  }

                  if (GameCanvas.i) {
                     break label589;
                  }
               }

               if (aw == 0) {
                  ScrollResult var18;
                  if ((var18 = ba.updateKeyScrollUpDown()).a || var18.c) {
                     if (indexSelect != var18.b) {
                        indexSelect = var18.b;
                        super.a = super.b = null;
                        if (GameCanvas.i) {
                           this.setLCR();
                        } else if (getItemFocus(3) != null) {
                           this.actBagSelectItem();
                        } else {
                           cq = false;
                           super.a = this.ov;
                        }
                     }

                     indexTitle = 1;
                  }
               } else if (aw == 1) {
                  ScrollResult var16;
                  if (!(var16 = ba.updateKeyScrollUpDown()).a && !var16.c) {
                     if (((var16 = go.updateKeyScrollUpDown()).a || var16.c) && av != var16.b) {
                        av = var16.b;
                     }
                  } else {
                     if (indexSelect != var16.b) {
                        if ((indexSelect = var16.b) >= Char.getMyChar().nClass.c.length) {
                           indexSelect = -1;
                        }

                        super.a = super.b = null;
                        this.setLCR();
                        go.clear();
                        av = 0;
                     }

                     indexTitle = 1;
                  }
               } else if (aw == 2) {
                  if (GameCanvas.r && GameCanvas.isPointerHoldIn(fe + 5, fd + 52, ff - 10, 130) && GameCanvas.q) {
                     int var11 = (GameCanvas.t - (fd + 52)) / 32;
                     if (++var11 == this.mo) {
                        MyVector var4;
                        (var4 = new MyVector()).addElement(new Command1(TextGame.cy, 11064));
                        var4.addElement(new Command1(TextGame.cz, 11065));
                        GameCanvas.af.startAt(var4);
                     }

                     indexTitle = var11;
                     this.mo = var11;
                     this.setLCR();
                  }
               } else if (aw == 3) {
                  ScrollResult var15;
                  if ((var15 = ba.updateKeyScrollUpDown()).a || var15.c) {
                     av = var15.b;
                     indexTitle = 1;
                  }
               } else if (aw == 4) {
                  if (GameCanvas.r) {
                     indexTitle = 1;
                     if (GameCanvas.isPointerHoldIn(fe + 4, fd + 35, indexSize, 130)) {
                        indexSelect = (GameCanvas.t - (fd + 35)) / indexSize << 1;
                        super.a = super.b = null;
                        this.setLCR();
                     }

                     if (GameCanvas.isPointerHoldIn(fe + ff - 30, fd + 35, indexSize, 130)) {
                        indexSelect = ((GameCanvas.v - (fd + 35)) / indexSize << 1) + 1;
                        super.a = super.b = null;
                        this.setLCR();
                     }

                     if (GameCanvas.isPointerHoldIn(fe + 4, fd + 165, ff - 8, indexSize)) {
                        int var9 = (GameCanvas.u - (fe + 4)) / indexSize;
                        var9 += 10;
                        indexSelect = var9;
                        super.a = super.b = null;
                        this.setLCR();
                     }
                  }
               } else if (aw == 5) {
                  if (GameCanvas.r) {
                     for (int var8 = 0; var8 < var2.jw.length; var8++) {
                        if (var8 == 4) {
                           if (GameCanvas.isPointerHoldIn(var2.jw[var8], var2.jx[var8], 84, 75) && GameCanvas.q) {
                              indexTitle = 1;
                              indexSelect = 4;
                              var2.setLCR();
                              if (!GameCanvas.i && var2.b != null) {
                                 var2.actionPerform(var2.b.d, var2.b.k);
                                 var2.setLCR();
                              } else if (currentCharViewInfo.arrItemMounts[indexSelect] == null) {
                                 cq = false;
                              }
                           }
                        } else if (GameCanvas.isPointerHoldIn(var2.jw[var8], var2.jx[var8], indexSize, indexSize) && GameCanvas.q) {
                           indexTitle = 1;
                           indexSelect = var8;
                           var2.setLCR();
                           if (!GameCanvas.i && var2.b != null) {
                              var2.actionPerform(var2.b.d, var2.b.k);
                              var2.setLCR();
                           } else if (currentCharViewInfo.arrItemMounts[indexSelect] == null) {
                              cq = false;
                           }
                        }
                     }
                  }
               } else if (aw == 6) {
                  if (qt == 0) {
                     if (GameCanvas.r) {
                        for (int var7 = 0; var7 < var2.jw.length; var7++) {
                           if (var7 == 4) {
                              if (GameCanvas.isPointerHoldIn(var2.jw[var7], var2.jx[var7], 84, 75) && GameCanvas.q) {
                                 indexTitle = 1;
                                 indexSelect = 4;
                                 var2.setLCR();
                                 if (!GameCanvas.i && var2.b != null) {
                                    var2.actionPerform(var2.b.d, var2.b.k);
                                 }
                              }
                           } else if (GameCanvas.isPointerHoldIn(var2.jw[var7], var2.jx[var7], indexSize, indexSize) && GameCanvas.q) {
                              indexTitle = 1;
                              indexSelect = var7;
                              var2.setLCR();
                              if (!GameCanvas.i) {
                                 if (currentCharViewInfo.cf[indexSelect] != null) {
                                    var2.actionPerform(var2.b.d, var2.b.k);
                                 } else {
                                    cq = false;
                                 }
                              }
                           }
                        }
                     }
                  } else if (qt == 1) {
                     if (GameCanvas.r && GameCanvas.isPointerHoldIn(fe + 5, fd + 52, ff - 10, 130) && GameCanvas.q) {
                        int var5 = (GameCanvas.t - (fd + 52)) / 32;
                        if (++var5 == this.mo) {
                           actBijuuMenuPoint();
                        }

                        indexTitle = var5;
                        this.mo = var5;
                        this.setLCR();
                     }
                  } else {
                     ScrollResult var13;
                     if (!(var13 = ba.updateKeyScrollUpDown()).a && !var13.c) {
                        if (((var13 = go.updateKeyScrollUpDown()).a || var13.c) && av != var13.b) {
                           av = var13.b;
                        }
                     } else {
                        if (indexSelect != var13.b) {
                           if ((indexSelect = var13.b) >= Char.getMyChar().nClass.c.length) {
                              indexSelect = -1;
                           }

                           super.a = super.b = null;
                           this.setLCR();
                           go.clear();
                           av = 0;
                        }

                        indexTitle = 1;
                     }
                  }
               }
            }
         }

         GameCanvas.clearKeyHold();
         GameCanvas.clearKeyPressed();
      }
   }

   private static Member getSelectedClanMember() {
      return (Member)vClan.elementAt(av);
   }

   private void setClanComand() {
      if (!cq) {
         super.a = super.b = null;
         if (aw == 0) {
            if (Char.getMyChar().ctypeClan == 4) {
               super.a = new Command1(TextGame.nt[0], 14004);
            }

            if (Char.getMyChar().ctypeClan == 3) {
               super.a = new Command1(TextGame.nt[1], 14004);
            }

            if (Char.getMyChar().ctypeClan == 2) {
               super.a = new Command1(TextGame.nt[2], 14004);
            }

            if (!Char.getMyChar().cClanName.equals("")) {
               if (indexTitle == 1) {
                  super.b = new Command1(TextGame.ax, 140101);
                  return;
               }

               super.b = new Command1(TextGame.nv[3], 14010);
               return;
            }
         } else if (aw == 1) {
            Member var1;
            if (vClan.size() > 0 && av >= 0 && av < vClan.size() && (var1 = getSelectedClanMember()) != null) {
               if (Char.getMyChar().ctypeClan == 4) {
                  super.a = new Command1(TextGame.nt[0], 14005);
               }

               if (Char.getMyChar().ctypeClan == 3) {
                  super.a = new Command1(TextGame.nt[1], 14005);
               }

               if (Char.getMyChar().ctypeClan != 4 && Char.getMyChar().ctypeClan != 3) {
                  super.a = new Command1(TextGame.nt[4], 14005);
               }

               if (!var1.d.equals(Char.getMyChar().cName) && (!gr || this.ml != 0)) {
                  super.b = new Command1(TextGame.doa, 14006, var1.d);
                  return;
               }
            }
         } else if (aw == 2 && indexTitle == 1) {
            if (Char.be == null || Char.be.p == null) {
               return;
            }

            super.a = new Command1(TextGame.doa, 1508);
            if (!GameCanvas.j) {
               super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 1509);
            }
         }
      }
   }

   private void updateKeyAlert() {
      if (co && GameCanvas.aj == null) {
         boolean var1 = false;
         if (GameCanvas.n[8]) {
            if (++av >= this.jb.size()) {
               av = 0;
            }

            var1 = true;
         } else if (GameCanvas.n[2]) {
            if (--av < 0) {
               av = this.jb.size() - 1;
            }

            var1 = true;
         }

         if (var1) {
            ba.moveTo(av * ba.h);
            GameCanvas.clearKeyHold();
            GameCanvas.clearKeyPressed();
         }

         ScrollResult var2;
         if (GameCanvas.g && ((var2 = ba.updateKeyScrollUpDown()).a || var2.c)) {
            av = var2.b;
            var1 = true;
         }

         ChatTab var3;
         if (cu && !GameCanvas.g && (var3 = ChatManager.gI().getCurrentChatTab()).a == 2 && av == 0) {
            ChatTextField.update().f = new Command1(TextGame.ai, 120051, var3);
         }

         if (var1 && av >= 0 && av < this.jb.size()) {
            String var4 = (String)this.jb.elementAt(av);
            var1 = false;
            this.oc = null;
            this.ob = null;
            super.b = null;
            ChatTextField.update().f = null;
            int var5;
            if ((var5 = var4.indexOf("http://")) >= 0) {
               this.ob = var4.substring(var5);
               super.b = new Command1(TextGame.as, 12000);
               if (!GameCanvas.g) {
                  ChatTextField.update().f = new Command1(TextGame.as, (IActionListener)null, 12000, null);
                  return;
               }
            } else if (var4.indexOf("@") >= 0) {
               String var9;
               var5 = (var9 = var4.substring(2).trim()).indexOf("@");
               String var6 = var9.substring(var5);
               int var7;
               if ((var7 = var6.indexOf(" ")) <= 0) {
                  var7 = var5 + var6.length();
               } else {
                  var7 += var5;
               }

               this.oc = var9.substring(var5 + 1, var7);
               if (!this.oc.equals("")
                  && !this.oc.equals(Char.getMyChar().cName)
                  && !this.oc.equals(TextGame.qo.substring(0, 5))
                  && !this.oc.equals(TextGame.qo)) {
                  super.b = new Command1(TextGame.doa, 12009, this.oc);
                  if (!GameCanvas.g) {
                     ChatTextField.update().f = new Command1(TextGame.doa, (IActionListener)null, 12009, this.oc);
                     return;
                  }
               } else {
                  this.oc = null;
                  super.b = null;
               }
            }
         }
      }
   }

   private void updateKeyMessage() {
      if (cu) {
         boolean var1 = false;
         if (GameCanvas.n[4]) {
            var1 = true;
            ChatManager.gI().switchToPreviousTab();
         } else if (GameCanvas.n[6]) {
            var1 = true;
            ChatManager.gI().switchToNextTab();
         }

         if (var1) {
            this.openUIChatTab();
         }

         if (GameCanvas.g && GameCanvas.isPointerHoldIn(fe, fd, ff, this.pb) && (!cq || GameCanvas.aa >= 320) && GameCanvas.q && GameCanvas.r) {
            if (GameCanvas.isPointerHoldIn(k - 90, fd + 5, 60, 40)) {
               ChatManager.gI().switchToPreviousTab();
               this.openUIChatTab();
            }

            if (GameCanvas.isPointerHoldIn(k + 20, fd + 5, 60, 40)) {
               ChatManager.gI().switchToNextTab();
               this.openUIChatTab();
            }
         }
      }
   }

   private void setCharFocusCommand() {
      if (av >= 0 && vCharInMap.size() > 0) {
         if (Char.getIndexChar(this.dm) == av) {
            super.a = new Command1(TextGame.dp, 14002);
         } else {
            super.a = new Command1(TextGame.doa, 14003);
            super.b = new Command1("Dịch chuyển", 1400343);
            super.c = this.ne;
         }
      } else {
         super.a = super.b = null;
      }
   }

   private void setRankedListCommand() {
      if (vList.size() > 0 && av >= 0 && gm > 0) {
         super.b = new Command1(TextGame.v, 14024);
         super.a = new Command1(TextGame.w, 14025);
      } else {
         super.b = null;
         super.a = null;
      }
   }

   private void setDunListCommand() {
      if (vList.size() > 0 && av >= 0 && gm > 0) {
         super.b = new Command1(TextGame.doa, 14021);
      } else {
         super.b = null;
      }
   }

   private void setEnemiesCommand() {
      if (vEnemies.size() > 0 && av >= 0 && gm > 0) {
         super.b = new Command1(TextGame.doa, 11078);
      } else {
         super.b = null;
      }
   }

   private void setFriendCommand() {
      if (vFriend.size() > 0 && av >= 0 && gm > 0 && av < vFriend.size()) {
         vFriend.elementAt(av);
         super.b = new Command1(TextGame.doa, 11079);
      } else {
         super.b = null;
      }
   }

   private void setPartyCommand() {
      super.b = null;
      if (av != -1) {
         if (((Party)vParty.elementAt(0)).a == Char.getMyChar().idChar) {
            Party var1;
            if ((var1 = (Party)vParty.elementAt(av)).a != Char.getMyChar().idChar) {
               super.b = new Command1(TextGame.doa, 11080, var1.d);
               return;
            }
         } else {
            Party var2;
            if ((var2 = (Party)vParty.elementAt(av)).a != Char.getMyChar().idChar) {
               super.b = new Command1(TextGame.doa, 12009, var2.d);
            }
         }
      }
   }

   private static boolean isPaintPopup() {
      return gu
         || ig
         || cq
         || cr
         || hb
         || hc
         || ih
         || hr
         || hd
         || he
         || hf
         || hg
         || hh
         || hi
         || hj
         || hk
         || hl
         || hm
         || hn
         || ho
         || hp
         || hq
         || hs
         || ht
         || hu
         || hv
         || hw
         || cn
         || hx
         || ib
         || ij
         || ik
         || hz
         || ii
         || ia
         || cs
         || co
         || id
         || ct
         || gw
         || ie
         || gx
         || gv
         || cp
         || gy
         || gz
         || ic
         || cu
         || ip
         || il
         || ir
         || im
         || iq
         || in
         || io
         || AutoMenu.isItemDel
         || AutoMenu.isItemPick;
   }

   private boolean isNotPaintTouchControl() {
      if (!GameCanvas.g || Char.eg || id || ct) {
         return true;
      } else if (ChatTextField.update().b) {
         return true;
      } else {
         return super.b == this.fj && GameCanvas.j ? true : GameCanvas.aj != null || ChatPopup.f != null || GameCanvas.af.a || isPaintPopup();
      }
   }

   public static boolean isPaintUI() {
      return ct
         || hb
         || ig
         || hc
         || hr
         || hd
         || he
         || hf
         || hg
         || hh
         || hi
         || hj
         || hk
         || hl
         || hm
         || hn
         || ho
         || hp
         || hq
         || hs
         || ht
         || hu
         || hv
         || hw
         || ih
         || cn
         || hx
         || ib
         || ij
         || ik
         || hz
         || ii
         || ia
         || cs
         || il
         || ir
         || im
         || iq
         || in
         || io
         || AutoMenu.isItemDel
         || AutoMenu.isItemPick;
   }

   private static boolean isOpenUI() {
      return ct
         || cq
         || ig
         || cr
         || hb
         || hc
         || hr
         || hd
         || he
         || hf
         || hg
         || hh
         || hi
         || hj
         || hk
         || hl
         || hm
         || hn
         || ho
         || hp
         || hq
         || hs
         || ht
         || hu
         || hv
         || hw
         || ih
         || cn
         || hx
         || ib
         || ij
         || ik
         || hz
         || ii
         || ia
         || cs
         || il
         || ir
         || im
         || iq
         || in
         || io
         || AutoMenu.isItemDel
         || AutoMenu.isItemPick;
   }

   private static boolean isSmallUI() {
      return gu
         || cr && aw == 6 && qt != 0
         || cr && aw > 0 && aw < 5
         || ct
         || id
         || ie && (aw == 0 || aw == 1 || aw == 3 || aw == 4)
         || ic
         || gw
         || gx
         || cp
         || gy
         || gz
         || gv
         || cu
         || co
         || ip;
   }

   private static void actionBuy(Item var0) {
      Command1 var1 = new Command1(TextGame.dc, 11055, var0);
      GameCanvas.al.show(TextGame.jy, var1, 1);
   }

   private static void actionSale(Item var0) {
      if (var0.quantity > 1) {
         Command1 var1 = new Command1(TextGame.dc, 110562, var0);
         GameCanvas.al.show(TextGame.jy, var1, 1);
      } else {
         GameCanvas.startYesNoDlg(TextGame.ki, new Command1(TextGame.bh, 11061, var0), new Command1(TextGame.bu, 1));
      }
   }

   private static void actionCoinOut() {
      Command1 var0 = new Command1(TextGame.dc, 11042);
      GameCanvas.al.show(TextGame.jx, var0, 1);
   }

   private static void actionCoinTrade() {
      Command1 var0 = new Command1(TextGame.dc, 110361);
      GameCanvas.al.show(TextGame.jx, var0, 1);
   }

   private static void actionCoinIn() {
      Command1 var0 = new Command1(TextGame.dc, 11043);
      GameCanvas.al.show(TextGame.jx, var0, 1);
   }

   public final void updateKeyBuyItemUI() {
      if (GameCanvas.aj == null && isPaintUI()) {
         if (indexTitle == 0) {
            GameScr var1 = this;
            super.a = super.b = null;
            if (!ig) {
               if (ia) {
                  if (fk.equals("")) {
                     if (aw == 0) {
                        super.a = new Command1(TextGame.aa, 11115);
                     } else if (aw == 1) {
                        super.a = new Command1(TextGame.aa, 11116);
                     }
                  } else {
                     super.a = null;
                  }
               } else if (aw == 1 && cs && this.dh == 0) {
                  super.a = this.my;
               } else if (aw == 1 && !hb && !hc && !hz && !ii && !hw && !hx && !ib && !ij && !ik && !cs && !ih && !cn && !il && !ir && !im && !iq && !in && !io
                  )
                {
                  super.a = new Command1(TextGame.bd, 110221);
               }

               if (ii && aw == 0) {
                  int var6 = 0;
                  int var2 = 0;
                  int var3 = 0;
                  short var4 = 0;

                  for (int var5 = 0; var5 < bz.length; var5++) {
                     Item var23;
                     if ((var23 = bz[var5]) != null) {
                        if (var23.template.id == 455) {
                           var6++;
                        } else if (var23.template.id == 456) {
                           var2++;
                        } else if (var23.template.type == 26) {
                           var3++;
                           var4 = var23.template.id;
                        }
                     }
                  }

                  if (var6 >= 9 || var2 >= 9 || var4 >= 10 && var6 >= 3 && var3 == 1 || var4 >= 11 && var2 >= 3 && var3 == 1) {
                     super.a = new Command1(TextGame.ev, 1600);
                  }
               } else if (ij) {
                  try {
                     if (aw == 0) {
                        if (indexTitle == 1) {
                           if (cj != null) {
                              var1.a = new Command1(TextGame.doa, 11103);
                           } else {
                              cq = false;
                           }

                           if (GameCanvas.j) {
                              var1.updateItemInfo(3, cj);
                           } else {
                              var1.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, cj);
                           }
                        } else if (indexTitle == 2) {
                           Item var21;
                           if ((var21 = cb[indexSelect]) != null) {
                              if (GameCanvas.j) {
                                 var1.updateItemInfo(3, var21);
                              } else {
                                 var1.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, var21);
                              }

                              var1.a = new Command1(TextGame.bj, 1605);
                           } else {
                              cq = false;
                           }

                           if (cj != null) {
                              var1.a = new Command1(TextGame.doa, 1604);
                           }
                        }
                     } else if (aw == 1) {
                        if (Char.getMyChar().arrItemBag[indexSelect] == null) {
                           var1.a = null;
                           cq = false;
                        } else {
                           var1.a = new Command1(TextGame.doa, 11106);
                        }
                     }
                  } catch (Exception var9) {
                  }
               } else if (ik) {
                  if (aw == 0) {
                     if (indexTitle != 1) {
                        if (indexTitle == 2) {
                           Item var22;
                           if ((var22 = cb[indexSelect]) != null) {
                              if (GameCanvas.j) {
                                 this.updateItemInfo(3, var22);
                              } else {
                                 super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, var22);
                              }
                           } else {
                              cq = false;
                           }

                           if (cj != null && cj.upgrade > 13) {
                              super.a = new Command1(TextGame.doa, 1604);
                           }
                        }
                     } else {
                        if (cj != null && cj.upgrade > 13) {
                           super.a = new Command1(TextGame.doa, 11103);
                        } else if (cj != null) {
                           super.a = this.mx;
                        } else {
                           cq = false;
                        }

                        if (GameCanvas.j) {
                           this.updateItemInfo(3, cj);
                        } else {
                           super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, cj);
                        }
                     }
                  } else if (aw == 1) {
                     if (Char.getMyChar().arrItemBag[indexSelect] == null) {
                        super.a = null;
                        cq = false;
                     } else {
                        super.a = new Command1(TextGame.doa, 1606);
                     }
                  }
               }

               if (hz && aw == 0) {
                  int var16 = 0;

                  for (int var11 = 0; var11 < bz.length; var11++) {
                     if (bz[var11] != null) {
                        if (++var16 >= 2) {
                           super.a = new Command1(TextGame.ev, 11062);
                           break;
                        }
                     }
                  }
               }

               if (hw && aw == 0 && ci != null) {
                  for (int var17 = 0; var17 < ca.length; var17++) {
                     if (ca[var17] != null) {
                        super.b = new Command1("", 110981);
                        super.a = new Command1(TextGame.ev, 110981);
                        break;
                     }
                  }
               }

               if (im && aw == 0 && ci != null && cj != null) {
                  for (int var18 = 0; var18 < ca.length; var18++) {
                     if (ca[var18] != null) {
                        super.b = new Command1("", 341);
                        super.a = new Command1(TextGame.ev, 341);
                        break;
                     }
                  }
               }

               if (cn && aw == 0 && ck != null && this.jd != null && !this.jd.getTemplate().equals("") && Char.getMyChar().xu >= 5000) {
                  super.a = new Command1(TextGame.bo, 15002);
               }

               if (hx && aw == 0 && indexTitle == 0) {
                  for (int var19 = 0; var19 < ce.length; var19++) {
                     if (ce[var19] == null) {
                        var1.a = null;
                        break;
                     }

                     if (var19 == ce.length - 1) {
                        var1.a = new Command1(TextGame.ev, 140131);
                     }
                  }
               }

               if (ib && aw == 0 && cj != null && cj.upgrade > 0) {
                  var1.a = new Command1(TextGame.ev, 11105);
               }

               if (cs && aw == 0) {
                  if (var1.dh == 0) {
                     var1.a = var1.mq;
                  } else if (var1.dh == 1 && var1.di >= 1 && var1.dl - System.currentTimeMillis() / 1000L <= 0L) {
                     var1.a = var1.mr;
                  }
               }

               if (GameCanvas.n[8]) {
                  indexTitle = 1;
                  indexSelect = 0;
                  av = -1;
                  ba.clear();
                  go.clear();
                  var1.updateCommandForUI();
               }

               if (GameCanvas.n[4]) {
                  indexSelect = 0;
                  av = -1;
                  aw--;
                  ba.clear();
                  go.clear();
                  if (ih) {
                     if (aw < 0) {
                        aw = TextGame.qn.length - 1;
                     }

                     Service.gI().menu((byte)0, 28, 0, aw);
                     cf = null;
                     indexSelect = -1;
                  } else if (hc || ct) {
                     aw = 0;
                  } else if (aw < 0) {
                     if (hb) {
                        aw = TextGame.gb.length - 1;
                     } else {
                        aw = 1;
                     }
                  }

                  var1.a = var1.b = null;
                  if (hb) {
                     getCurrentStoreData();
                  }

                  if (hc && bv == null && aw == 0) {
                     Service.gI().requestItem(35);
                  }
               }

               if (GameCanvas.n[6]) {
                  indexSelect = 0;
                  av = -1;
                  aw++;
                  ba.clear();
                  go.clear();
                  if (ih) {
                     if (aw > TextGame.qn.length - 1) {
                        aw = 0;
                     }

                     Service.gI().menu((byte)0, 28, 0, aw);
                     cf = null;
                     indexSelect = -1;
                  } else if (hc || ct) {
                     aw = 0;
                  } else if (hb) {
                     if (aw > TextGame.gb.length - 1) {
                        aw = 0;
                     }
                  } else if (aw > 1) {
                     aw = 0;
                  }

                  var1.a = var1.b = null;
                  if (hb) {
                     getCurrentStoreData();
                  }

                  if (hc && bv == null && aw == 0) {
                     Service.gI().requestItem(35);
                  }
               }
            }
         } else if (indexTitle >= 1) {
            if (cq) {
               if (GameCanvas.n[2]) {
                  if (--av < 0) {
                     av = gm - 1;
                  }

                  go.moveTo(av * go.h);
               } else if (GameCanvas.n[8]) {
                  if (++av >= gm) {
                     av = 0;
                  }

                  go.moveTo(av * go.h);
               }
            } else {
               if (ct) {
                  if (GameCanvas.n[2]) {
                     if (--av < 0) {
                        av = gm;
                     }

                     ba.moveTo(av * ba.h);
                  } else if (GameCanvas.n[4]) {
                     if (av == 0) {
                        if ((Char.ds -= 10) < 10) {
                           Char.ds = 10;
                        }
                     } else if (av == 1) {
                        if ((Char.dt -= 10) < 10) {
                           Char.dt = 10;
                        }
                     } else if (av == 2 && (Char.du -= 10) <= 0) {
                        Char.du = 1;
                     } else if (av == 5 && (Char.lv_hpmp -= 20) <= 0) {
                        Char.lv_hpmp = 1;
                     } else if (av == 6 && --Char.lv_da <= 0) {
                        Char.lv_da = 1;
                     } else if (av == 7 && --Char.lv_luyenda <= 4) {
                        Char.lv_luyenda = 4;
                     } else if (av == 8 && (Char.lv_tbi -= 10) <= 0) {
                        Char.lv_tbi = 1;
                     }
                  } else if (GameCanvas.n[6]) {
                     if (av == 0) {
                        if ((Char.ds += 10) > 90) {
                           Char.ds = 90;
                        }
                     } else if (av == 1) {
                        if ((Char.dt += 10) > 90) {
                           Char.dt = 90;
                        }
                     } else if (av == 2) {
                        if (Char.du == 1) {
                           Char.du = 10;
                        } else if ((Char.du += 10) > 70) {
                           Char.du = 70;
                        }
                     } else if (av == 5) {
                        if (Char.lv_hpmp == 1) {
                           Char.lv_hpmp = 10;
                        } else if ((Char.du += 20) > 70) {
                           Char.lv_hpmp = 70;
                        }
                     } else if (av == 6) {
                        if (Char.lv_da++ > 7) {
                           Char.lv_da = 7;
                        }
                     } else if (av == 7) {
                        if (Char.lv_luyenda++ > 10) {
                           Char.lv_da = 10;
                        }
                     } else if (av == 8 && (Char.lv_tbi += 10) > 60) {
                        Char.lv_tbi = 60;
                     }
                  } else if (GameCanvas.n[8]) {
                     if (++av > gm) {
                        av = 0;
                     }

                     ba.moveTo(av * ba.h);
                  }

                  if (!GameCanvas.g) {
                     GameCanvas.clearKeyHold();
                     GameCanvas.clearKeyPressed();
                  }
               } else if (cs && aw == 0) {
                  if (indexTitle == 1) {
                     if (GameCanvas.n[4]) {
                        if (--indexSelect < 0) {
                           indexSelect = 11;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     } else if (GameCanvas.n[6]) {
                        if (indexSelect == 2) {
                           indexTitle = 2;
                           indexSelect = 0;
                        } else if (indexSelect == 5) {
                           indexTitle = 2;
                           indexSelect = 3;
                        } else if (indexSelect == 8) {
                           indexTitle = 2;
                           indexSelect = 6;
                        } else if (indexSelect == 11) {
                           indexTitle = 2;
                           indexSelect = 9;
                        } else if (indexSelect == 14) {
                           indexTitle = 2;
                           indexSelect = 12;
                        } else if (++indexSelect >= 12) {
                           indexSelect = 0;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     } else if (GameCanvas.n[8]) {
                        if (indexSelect + 3 <= 11) {
                           indexSelect += 3;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     } else if (GameCanvas.n[2]) {
                        if (indexSelect >= 0 && indexSelect < 3) {
                           indexTitle = 0;
                           indexSelect = 0;
                        } else if (indexSelect - 3 >= 0) {
                           indexSelect -= 3;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     }
                  } else if (indexTitle == 2) {
                     if (GameCanvas.n[4]) {
                        if (indexSelect == 0) {
                           indexTitle = 1;
                           indexSelect = 2;
                        } else if (indexSelect == 3) {
                           indexTitle = 1;
                           indexSelect = 5;
                        } else if (indexSelect == 6) {
                           indexTitle = 1;
                           indexSelect = 8;
                        } else if (indexSelect == 9) {
                           indexTitle = 1;
                           indexSelect = 11;
                        } else if (indexSelect == 12) {
                           indexTitle = 1;
                           indexSelect = 14;
                        } else if (--indexSelect < 0) {
                           indexSelect = 11;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     } else if (GameCanvas.n[6]) {
                        if (++indexSelect >= 12) {
                           indexSelect = 0;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     } else if (GameCanvas.n[8]) {
                        if (indexSelect + 3 <= 11) {
                           indexSelect += 3;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     } else if (GameCanvas.n[2]) {
                        if (indexSelect >= 0 && indexSelect < 3) {
                           indexTitle = 0;
                           indexSelect = 0;
                        } else if (indexSelect - 3 >= 0) {
                           indexSelect -= 3;
                        }

                        super.a = super.b = null;
                        this.updateCommandForUI();
                     }
                  }

                  if (!GameCanvas.g) {
                     GameCanvas.clearKeyHold();
                     GameCanvas.clearKeyPressed();
                  }
               } else if (ig) {
                  if (GameCanvas.n[4]) {
                     if (--indexSelect < 0) {
                        indexSelect = 8;
                     }
                  } else if (GameCanvas.n[6]) {
                     if (++indexSelect > 8) {
                        indexSelect = 0;
                     }
                  } else if (GameCanvas.n[8]) {
                     if (indexSelect + 3 < 9) {
                        indexSelect += 3;
                     }
                  } else if (GameCanvas.n[2] && indexSelect - 3 >= 0) {
                     indexSelect -= 3;
                  }

                  if (!GameCanvas.g) {
                     GameCanvas.clearKeyHold();
                     GameCanvas.clearKeyPressed();
                  }
               } else if (cn && aw == 0) {
                  if (GameCanvas.n[2]) {
                     if (--indexTitle < 0) {
                        indexTitle = 0;
                     }
                  } else if (GameCanvas.n[8] && ++indexTitle > 2) {
                     indexTitle = 2;
                  }

                  this.updateCommandForUI();
               } else if (ih) {
                  if (GameCanvas.n[4]) {
                     if (cf != null) {
                        if ((indexSelect -= 5) < 0) {
                           indexSelect = cf.length - 1;
                        }

                        ba.moveTo(indexSelect * ba.h);
                        this.updateCommandForUI();
                     }
                  } else if (GameCanvas.n[6]) {
                     if (cf != null) {
                        if ((indexSelect += 5) >= cf.length) {
                           indexSelect = 0;
                        }

                        ba.moveTo(indexSelect * ba.h);
                        this.updateCommandForUI();
                     }
                  } else if (GameCanvas.n[8]) {
                     if (cf != null) {
                        if (++indexSelect >= cf.length) {
                           indexSelect = 0;
                        }

                        ba.moveTo(indexSelect * ba.h);
                        this.updateCommandForUI();
                     }
                  } else if (GameCanvas.n[2] && cf != null) {
                     if (--indexSelect < 0) {
                        indexTitle = 0;
                     }

                     ba.moveTo(indexSelect * ba.h);
                     this.updateCommandForUI();
                  }

                  GameCanvas.clearKeyHold();
                  GameCanvas.clearKeyPressed();
               } else if ((iq || im || hw || hx) && indexTitle == 1 && aw == 0) {
                  if (GameCanvas.n[4]) {
                     if (--indexSelect < 0) {
                        indexSelect = 1;
                     }

                     super.a = super.b = null;
                     this.updateCommandForUI();
                  } else if (GameCanvas.n[6]) {
                     if (++indexSelect > 1) {
                        indexSelect = 0;
                     }

                     super.a = super.b = null;
                     this.updateCommandForUI();
                  } else if (GameCanvas.n[8]) {
                     indexTitle = 2;
                     indexSelect = 0;
                     super.a = super.b = null;
                     this.updateCommandForUI();
                  } else if (GameCanvas.n[2]) {
                     indexTitle = 0;
                     indexSelect = 0;
                     super.a = super.b = null;
                     this.updateCommandForUI();
                  }

                  if (!GameCanvas.g) {
                     GameCanvas.clearKeyHold();
                     GameCanvas.clearKeyPressed();
                  }
               } else if ((ib || ij || ik || il || ir) && indexTitle == 1 && aw == 0) {
                  if (GameCanvas.n[8]) {
                     indexTitle = 2;
                     indexSelect = 0;
                     super.a = super.b = null;
                     this.updateCommandForUI();
                  } else if (GameCanvas.n[2]) {
                     indexTitle = 0;
                     indexSelect = 0;
                     super.a = super.b = null;
                     this.updateCommandForUI();
                  }

                  GameCanvas.clearKeyHold();
                  GameCanvas.clearKeyPressed();
               } else if ((in || io) && aw == 0) {
                  if (GameCanvas.n[2]) {
                     if (--indexTitle < 0) {
                        indexTitle = 0;
                     }
                  } else if (GameCanvas.n[8] && ++indexTitle > 1) {
                     indexTitle = 1;
                  }

                  this.updateCommandForUI();
               }

               int var7 = getMaxIndexForCurrentStore();
               if (GameCanvas.n[4]) {
                  if (--indexSelect < 0) {
                     indexSelect = var7 - 1;
                  }

                  super.a = super.b = null;
                  this.updateCommandForUI();
                  ba.moveTo(indexSelect / oj * ba.h);
               } else if (GameCanvas.n[6]) {
                  if (++indexSelect >= var7) {
                     indexSelect = 0;
                  }

                  super.a = super.b = null;
                  this.updateCommandForUI();
                  ba.moveTo(indexSelect / oj * ba.h);
               } else if (GameCanvas.n[8]) {
                  if (indexSelect + oj <= var7 - 1) {
                     indexSelect = indexSelect + oj;
                  }

                  super.a = super.b = null;
                  this.updateCommandForUI();
                  ba.moveTo(indexSelect / oj * ba.h);
               } else if (GameCanvas.n[2]) {
                  if (indexSelect >= 0 && indexSelect < oj) {
                     indexTitle = 0;
                     indexSelect = 0;
                     if ((im || hw || ib || ij || ik || hx || il || ir) && aw == 0) {
                        indexTitle = 1;
                     }
                  } else if (indexSelect - oj >= 0) {
                     indexSelect = indexSelect - oj;
                  }

                  super.a = super.b = null;
                  this.updateCommandForUI();
                  ba.moveTo(indexSelect / oj * ba.h);
               }
            }
         }

         if (GameCanvas.g) {
            GameScr var10 = this;
            label1345:
            if (!GameCanvas.af.a && GameCanvas.aj == null) {
               if (GameCanvas.r && GameCanvas.isPointerHoldIn(fe, fd, ff, this.pb) && (!cq || GameCanvas.aa >= 320) && GameCanvas.q) {
                  if (GameCanvas.isPointerHoldIn(k - 80, fd + 5, 60, 40)) {
                     indexSelect = 0;
                     aw--;
                     this.updateCommandForUI();
                  }

                  if (GameCanvas.isPointerHoldIn(k + 10, fd + 5, 60, 40)) {
                     indexSelect = 0;
                     aw++;
                     this.updateCommandForUI();
                  }

                  indexTitle = 0;
                  if (!isPaintUI()) {
                     if (aw < 0) {
                        aw = TextGame.fg.length - 1;
                     }

                     if (aw > TextGame.fg.length - 1) {
                        aw = 0;
                     }
                  } else {
                     if (hb) {
                        if (aw < 0) {
                           aw = TextGame.gb.length - 1;
                        } else if (aw > TextGame.gb.length - 1) {
                           aw = 0;
                        }

                        getCurrentStoreData();
                     } else if (ih) {
                        if (aw < 0) {
                           aw = TextGame.qn.length - 1;
                        } else if (aw > TextGame.qn.length - 1) {
                           aw = 0;
                        }

                        Service.gI().menu((byte)0, 28, 0, aw);
                        indexSelect = -1;
                     } else if (hc || ct) {
                        aw = 0;
                     } else if (aw < 0) {
                        aw = 1;
                     } else if (aw > 1) {
                        aw = 0;
                     }

                     if (hc) {
                        aw = 0;
                     }
                  }

                  cq = false;
                  ba.clear();
               }

               if (cq) {
                  ScrollResult var24;
                  if ((var24 = go.updateKeyScrollUpDown()).a || var24.c) {
                     av = var24.b;
                     indexTitle = 1;
                  }

                  if (!GameCanvas.j) {
                     break label1345;
                  }
               }

               if (ct) {
                  ScrollResult var35;
                  if (((var35 = ba.updateKeyScrollUpDown()).c || var35.a) && indexSelect != var35.b) {
                     indexTitle = 1;
                     av = var35.b;
                     this.updateCommandForUI();
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 5, 16, 16, ba) && GameCanvas.q) {
                     Char.dunghp = !Char.dunghp;
                     if (ei == 1) {
                        Char.dunghp = false;
                        InfoMe.addInfo(TextGame.rf, 20, mFont.j);
                     }

                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 35, 16, 16, ba) && GameCanvas.q) {
                     Char.dungmp = !Char.dungmp;
                     if (ei == 1) {
                        Char.dungmp = false;
                        InfoMe.addInfo(TextGame.rf, 20, mFont.j);
                     }

                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 65, 16, 16, ba) && GameCanvas.q) {
                     Char.dungthucan = !Char.dungthucan;
                     if (ei == 1) {
                        Char.dungthucan = false;
                        InfoMe.addInfo(TextGame.rf, 20, mFont.j);
                     }

                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 95, 16, 16, ba) && GameCanvas.q) {
                     Char.dunghotro = !Char.dunghotro;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 125, 16, 16, ba) && GameCanvas.q) {
                     Char.nhat_yen = !Char.nhat_yen;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 155, 16, 16, ba) && GameCanvas.q) {
                     Char.nhat_hpmp = !Char.nhat_hpmp;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 185, 16, 16, ba) && GameCanvas.q) {
                     Char.nhat_da = !Char.nhat_da;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 215, 16, 16, ba) && GameCanvas.q) {
                     Char.luyen_da = !Char.luyen_da;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 245, 16, 16, ba) && GameCanvas.q) {
                     Char.nhat_tbi = !Char.nhat_tbi;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 275, 16, 16, ba) && GameCanvas.q) {
                     Char.nhat_vpnv = !Char.nhat_vpnv;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 305, 16, 16, ba) && GameCanvas.q) {
                     Char.nhat_svc = !Char.nhat_svc;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 335, 16, 16, ba) && GameCanvas.q) {
                     Char.remap = !Char.remap;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 365, 16, 16, ba) && GameCanvas.q) {
                     Char.automuathucan = !Char.automuathucan;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 395, 16, 16, ba) && GameCanvas.q) {
                     Char.tusathetmp = !Char.tusathetmp;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 425, 16, 16, ba) && GameCanvas.q) {
                     Char.reconnect = !Char.reconnect;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 455, 16, 16, ba) && GameCanvas.q) {
                     Char.chuyenmap = !Char.chuyenmap;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 485, 16, 16, ba) && GameCanvas.q) {
                     Char.santatl = !Char.santatl;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 515, 16, 16, ba) && GameCanvas.q) {
                     Char.quaithuong = !Char.quaithuong;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 545, 16, 16, ba) && GameCanvas.q) {
                     Char.quaitinhanh = !Char.quaitinhanh;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 575, 16, 16, ba) && GameCanvas.q) {
                     Char.quaithulinh = !Char.quaithulinh;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 605, 16, 16, ba) && GameCanvas.q) {
                     Char.nepk = !Char.nepk;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 635, 16, 16, ba) && GameCanvas.q) {
                     Char.danhtheonhom = !Char.danhtheonhom;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 665, 16, 16, ba) && GameCanvas.q) {
                     Char.autottt = !Char.autottt;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 695, 16, 16, ba) && GameCanvas.q) {
                     Char.autottc = !Char.autottc;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 725, 16, 16, ba) && GameCanvas.q) {
                     Char.autocl = !Char.autocl;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 755, 16, 16, ba) && GameCanvas.q) {
                     Char.automuacl = !Char.automuacl;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 16, ba.d + 785, 16, 16, ba) && GameCanvas.q) {
                     Char.dung_pthan = !Char.dung_pthan;
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 131, ba.d + 2, 30, 20, ba) && GameCanvas.q && Char.dunghp) {
                     GameCanvas.al.show(TextGame.rd, new Command1(TextGame.bx, 1511), 1);
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 131, ba.d + 32, 30, 20, ba) && GameCanvas.q && Char.dungmp) {
                     GameCanvas.al.show(TextGame.rd, new Command1(TextGame.bx, 1512), 1);
                     GameCanvas.p = false;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 131, ba.d + 62, 30, 20, ba) && GameCanvas.q && Char.dungthucan) {
                     MyVector var8;
                     (var8 = new MyVector()).addElement(new Command1(TextGame.re[0], 15130));
                     var8.addElement(new Command1(TextGame.re[1], 15131));
                     var8.addElement(new Command1(TextGame.re[2], 15132));
                     var8.addElement(new Command1(TextGame.re[3], 15133));
                     var8.addElement(new Command1(TextGame.re[4], 15134));
                     var8.addElement(new Command1(TextGame.re[5], 15135));
                     var8.addElement(new Command1(TextGame.re[6], 15136));
                     var8.addElement(new Command1(TextGame.re[7], 15137));
                     var8.addElement(new Command1(TextGame.re[8], 15138));
                     GameCanvas.af.startAt(var8);
                     GameCanvas.af.c = true;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 131, ba.d + 152, 30, 20, ba) && GameCanvas.q && Char.nhat_hpmp) {
                     MyVector var36;
                     (var36 = new MyVector()).addElement(new Command1("Cấp 1", 15150));
                     var36.addElement(new Command1("Cấp 10", 15151));
                     var36.addElement(new Command1("Cấp 30", 15152));
                     var36.addElement(new Command1("Cấp 50", 15153));
                     var36.addElement(new Command1("Cấp 70", 15154));
                     GameCanvas.af.startAt(var36);
                     GameCanvas.af.c = true;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 131, ba.d + 182, 30, 20, ba) && GameCanvas.q && Char.nhat_da) {
                     MyVector var37;
                     (var37 = new MyVector()).addElement(new Command1("Cấp 1", 15161));
                     var37.addElement(new Command1("Cấp 2", 15162));
                     var37.addElement(new Command1("Cấp 3", 15163));
                     var37.addElement(new Command1("Cấp 4", 15164));
                     var37.addElement(new Command1("Cấp 5", 15165));
                     var37.addElement(new Command1("Cấp 6", 15166));
                     var37.addElement(new Command1("Cấp 7", 15167));
                     GameCanvas.af.startAt(var37);
                     GameCanvas.af.c = true;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 131, ba.d + 212, 30, 20, ba) && GameCanvas.q && Char.luyen_da) {
                     MyVector var38;
                     (var38 = new MyVector()).addElement(new Command1("Cấp 5", 15174));
                     var38.addElement(new Command1("Cấp 6", 15175));
                     var38.addElement(new Command1("Cấp 7", 15176));
                     var38.addElement(new Command1("Cấp 8", 15177));
                     var38.addElement(new Command1("Cấp 9", 15178));
                     var38.addElement(new Command1("Cấp 10", 15179));
                     GameCanvas.af.startAt(var38);
                     GameCanvas.af.c = true;
                  }

                  if (GameCanvas.isPointerInRoll(ba.c + 131, ba.d + 242, 30, 20, ba) && GameCanvas.q && Char.nhat_tbi) {
                     MyVector var39;
                     (var39 = new MyVector()).addElement(new Command1("Cấp 1", 15140));
                     var39.addElement(new Command1("Cấp 10", 15141));
                     var39.addElement(new Command1("Cấp 20", 15142));
                     var39.addElement(new Command1("Cấp 30", 15143));
                     var39.addElement(new Command1("Cấp 40", 15144));
                     var39.addElement(new Command1("Cấp 50", 15145));
                     var39.addElement(new Command1("Cấp 60", 15146));
                     GameCanvas.af.startAt(var39);
                     GameCanvas.af.c = true;
                  }
               } else if (hc
                  || hb
                  || ia
                  || hu
                  || hv
                  || hs
                  || ht
                  || hd
                  || he
                  || hf
                  || hg
                  || hh
                  || hi
                  || hj
                  || hk
                  || hl
                  || hm
                  || hr
                  || hn
                  || ho
                  || hp
                  || hq
                  || AutoMenu.isItemDel
                  || AutoMenu.isItemPick) {
                  ScrollResult var34;
                  if (((var34 = ba.updateKeyScrollUpDown()).c || var34.a) && indexSelect != var34.b) {
                     indexTitle = 1;
                     indexSelect = var34.b;
                     super.a = super.b = null;
                     cq = false;
                     this.updateCommandForUI();
                  }
               } else if (cs) {
                  if (aw == 0) {
                     this.indexPointer(fe + 4, fd + this.pb + 15, 3, 4, 1);
                     this.indexPointer(fe + ff - 3 - 3 * indexSize, fd + this.pb + 15, 3, 4, 2);
                  } else {
                     ScrollResult var33;
                     if (aw == 1 && ((var33 = ba.updateKeyScrollUpDown()).c || var33.a) && indexSelect != var33.b) {
                        indexTitle = 1;
                        indexSelect = var33.b;
                        this.updateCommandForUI();
                     }
                  }
               } else if (!hz && !ii) {
                  if (!ib && !ij && !ik && !il) {
                     if (!hw && !hx && !im) {
                        if (iq) {
                           if (aw == 0) {
                              ScrollResult var32;
                              if (((var32 = ba.updateKeyScrollUpDown()).c || var32.a) && indexSelect != var32.b) {
                                 indexTitle = 1;
                                 indexSelect = var32.b;
                                 super.a = super.b = null;
                                 cq = false;
                                 this.updateCommandForUI();
                              }
                           } else {
                              ScrollResult var31;
                              if (aw == 1 && ((var31 = ba.updateKeyScrollUpDown()).c || var31.a) && indexSelect != var31.b) {
                                 indexTitle = 1;
                                 indexSelect = var31.b;
                                 this.updateCommandForUI();
                              }
                           }
                        } else if (cn) {
                           if (aw == 0) {
                              if (GameCanvas.isPointerHoldIn(fe + 75, fd + 69, indexSize, indexSize)) {
                                 if (GameCanvas.q && GameCanvas.r) {
                                    indexTitle = 1;
                                    this.updateCommandForUI();
                                 }
                              } else if (GameCanvas.isPointerHoldIn(this.jd.a, this.jd.b, this.jd.c, this.jd.d) && GameCanvas.q && GameCanvas.r) {
                                 indexTitle = 2;
                                 this.jd.update();
                                 this.updateCommandForUI();
                              }
                           } else {
                              ScrollResult var30;
                              if (aw == 1 && ((var30 = ba.updateKeyScrollUpDown()).c || var30.a) && indexSelect != var30.b) {
                                 indexTitle = 1;
                                 indexSelect = var30.b;
                                 this.updateCommandForUI();
                              }
                           }
                        } else if (ig) {
                           if (GameCanvas.isPointerHoldIn(od, oe, 120, 120) && GameCanvas.r && GameCanvas.q) {
                              indexSelect = (GameCanvas.u - od) / 40 + (GameCanvas.v - oe) / 40 * 3;
                              indexTitle = 1;
                              this.updateCommandForUI();
                              this.doviewCardsInfo();
                           }
                        } else if (!in && !io) {
                           if (ir) {
                              ScrollResult var29;
                              if (aw == 1 && ((var29 = ba.updateKeyScrollUpDown()).c || var29.a) && indexSelect != var29.b) {
                                 indexTitle = 1;
                                 indexSelect = var29.b;
                                 this.updateCommandForUI();
                              }

                              if (aw == 0) {
                                 for (int var20 = 0; var20 < var10.qp.length; var20++) {
                                    if (GameCanvas.isPointerHoldIn(var10.qp[var20], var10.qq[var20], indexSize, indexSize) && GameCanvas.q && GameCanvas.r) {
                                       var10.qr = var20;
                                    }
                                 }
                              }
                           }
                        } else if (aw == 0) {
                           if (GameCanvas.isPointerHoldIn(fe + 75, fd + 69, indexSize, indexSize) && GameCanvas.q && GameCanvas.r) {
                              indexTitle = 1;
                              this.updateCommandForUI();
                           }
                        } else {
                           ScrollResult var28;
                           if (aw == 1 && ((var28 = ba.updateKeyScrollUpDown()).c || var28.a) && indexSelect != var28.b) {
                              indexTitle = 1;
                              indexSelect = var28.b;
                              this.updateCommandForUI();
                           }
                        }
                     } else if (aw == 0) {
                        int var12 = fe + 45;
                        int var13 = fd + 32;
                        int var14 = fe + 100;
                        if (GameCanvas.r) {
                           if (GameCanvas.isPointerHoldIn(var12, var13, 29, 29)) {
                              indexTitle = 1;
                              indexSelect = 0;
                              this.updateCommandForUI();
                           }

                           if (GameCanvas.isPointerHoldIn(var14, var13, 29, 29)) {
                              indexTitle = 1;
                              indexSelect = 1;
                              this.updateCommandForUI();
                              if (hz && aw == 0) {
                                 for (int var15 = 0; var15 < bz.length; var15++) {
                                    if (bz[var15] != null) {
                                       super.b = new Command1(TextGame.dc, 11062);
                                       break;
                                    }
                                 }
                              }
                           }

                           if (GameCanvas.isPointerHoldIn(fe, fd + 2 * this.pb + 5, ff, fg - this.pb * 3)) {
                              this.indexPointer(fe, fd + 2 * this.pb + 5, 6, 3, 2);
                           }
                        }
                     } else {
                        ScrollResult var27;
                        if (aw == 1 && ((var27 = ba.updateKeyScrollUpDown()).c || var27.a) && indexSelect != var27.b) {
                           indexTitle = 1;
                           indexSelect = var27.b;
                           this.updateCommandForUI();
                        }
                     }
                  } else if (aw == 0) {
                     if (GameCanvas.isPointerHoldIn(fe + 74, oe - indexSize - 3, indexSize, indexSize)) {
                        indexTitle = 1;
                        indexSelect = 0;
                        this.updateCommandForUI();
                     }

                     this.indexPointer(fe + 4, fd + 2 * this.pb + 5, 6, 4, 2);
                  } else {
                     ScrollResult var26;
                     if (aw == 1 && ((var26 = ba.updateKeyScrollUpDown()).c || var26.a) && indexSelect != var26.b) {
                        indexTitle = 1;
                        indexSelect = var26.b;
                        this.updateCommandForUI();
                     }
                  }
               } else if (aw == 0) {
                  this.indexPointer(fe + 4, fd + this.pb + 3, 6, 4, 1);
               } else {
                  ScrollResult var25;
                  if (aw == 1 && ((var25 = ba.updateKeyScrollUpDown()).c || var25.a) && indexSelect != var25.b) {
                     indexTitle = 1;
                     indexSelect = var25.b;
                     this.updateCommandForUI();
                  }
               }
            }
         }

         GameCanvas.clearKeyHold();
         GameCanvas.clearKeyPressed();
      }
   }

   private static int getMaxIndexForCurrentStore() {
      int var0 = 0;

      try {
         if (hc) {
            if (bv.length % oj == 0) {
               var0 = bv.length;
            } else {
               var0 = (bv.length / oj + 1) * oj;
            }
         } else if (hb) {
            if (aw == 0) {
               if (bu.length % oj == 0) {
                  var0 = bu.length;
               } else {
                  var0 = (bu.length / oj + 1) * oj;
               }
            } else if (aw == 1) {
               if (bx.length % oj == 0) {
                  var0 = bx.length;
               } else {
                  var0 = (bx.length / oj + 1) * oj;
               }
            } else if (aw == 2) {
               if (by.length % oj == 0) {
                  var0 = by.length;
               } else {
                  var0 = (by.length / oj + 1) * oj;
               }
            } else if (aw == 52) {
               if (by.length % oj == 0) {
                  var0 = by.length;
               } else {
                  var0 = (by.length / oj + 1) * oj;
               }
            }
         } else if (hd) {
            if (bb.length % oj == 0) {
               var0 = bb.length;
            } else {
               var0 = (bb.length / oj + 1) * oj;
            }
         } else if (he) {
            if (bc.length % oj == 0) {
               var0 = bc.length;
            } else {
               var0 = (bc.length / oj + 1) * oj;
            }
         } else if (hf) {
            if (bd.length % oj == 0) {
               var0 = bd.length;
            } else {
               var0 = (bd.length / oj + 1) * oj;
            }
         } else if (hg) {
            if (be.length % oj == 0) {
               var0 = be.length;
            } else {
               var0 = (be.length / oj + 1) * oj;
            }
         } else if (hh) {
            if (bf.length % oj == 0) {
               var0 = bf.length;
            } else {
               var0 = (bf.length / oj + 1) * oj;
            }
         } else if (hi) {
            if (bg.length % oj == 0) {
               var0 = bg.length;
            } else {
               var0 = (bg.length / oj + 1) * oj;
            }
         } else if (hj) {
            if (bh.length % oj == 0) {
               var0 = bh.length;
            } else {
               var0 = (bh.length / oj + 1) * oj;
            }
         } else if (hk) {
            if (bi.length % oj == 0) {
               var0 = bi.length;
            } else {
               var0 = (bi.length / oj + 1) * oj;
            }
         } else if (hl) {
            if (bj.length % oj == 0) {
               var0 = bj.length;
            } else {
               var0 = (bj.length / oj + 1) * oj;
            }
         } else if (hm) {
            if (bk.length % oj == 0) {
               var0 = bk.length;
            } else {
               var0 = (bk.length / oj + 1) * oj;
            }
         } else if (hn) {
            if (bl.length % oj == 0) {
               var0 = bl.length;
            } else {
               var0 = (bl.length / oj + 1) * oj;
            }
         } else if (ho) {
            if (bm.length % oj == 0) {
               var0 = bm.length;
            } else {
               var0 = (bm.length / oj + 1) * oj;
            }
         } else if (hp) {
            if (bn.length % oj == 0) {
               var0 = bn.length;
            } else {
               var0 = (bn.length / oj + 1) * oj;
            }
         } else if (hq) {
            if (bo.length % oj == 0) {
               var0 = bo.length;
            } else {
               var0 = (bo.length / oj + 1) * oj;
            }
         } else if (hr) {
            if (bp.length % oj == 0) {
               var0 = bp.length;
            } else {
               var0 = (bp.length / oj + 1) * oj;
            }
         } else if (hs) {
            if (bq.length % oj == 0) {
               var0 = bq.length;
            } else {
               var0 = (bq.length / oj + 1) * oj;
            }
         } else if (ht) {
            if (br.length % oj == 0) {
               var0 = br.length;
            } else {
               var0 = (br.length / oj + 1) * oj;
            }
         } else if (hu) {
            if (bs.length % oj == 0) {
               var0 = bs.length;
            } else {
               var0 = (bs.length / oj + 1) * oj;
            }
         } else if (hv) {
            if (bt.length % oj == 0) {
               var0 = bt.length;
            } else {
               var0 = (bt.length / oj + 1) * oj;
            }
         }

         if (ia) {
            var0 = Char.getMyChar().arrItemBox.length;
         }

         if (aw == 1 && !hb) {
            var0 = Char.getMyChar().arrItemBag.length;
         }
      } catch (Exception var2) {
         var2.printStackTrace();
      }

      if ((hz || ii || ib || ij || ik || il || ir) && aw == 0) {
         var0 = 24;
      } else if ((im || hw || hx) && aw == 0) {
         var0 = 18;
      } else if (var0 < 30) {
         var0 = 30;
      }

      return var0;
   }

   private static void getCurrentStoreData() {
      if (aw == 0) {
         Service.gI().requestItem(14);
      } else if (aw == 1) {
         Service.gI().requestItem(15);
      } else if (aw == 2) {
         Service.gI().requestItem(32);
      } else if (aw == 3) {
         Service.gI().requestItem(34);
      } else if (aw == 52) {
         Service.gI().requestItem(32);
      }
   }

   private void doUPPOINT() {
      if (Char.getMyChar().arrItemBag[indexSelect].quantity > 1) {
         super.a = new Command1(TextGame.bo, 11072);
      } else {
         super.a = new Command1(TextGame.bo, 11073);
      }
   }

   public final void updateCommandForUI() {
      super.a = super.b = null;
      if (indexSelect >= 0) {
         if (ct) {
            if (indexTitle == 1 && !GameCanvas.g) {
               super.a = new Command1(TextGame.doa, 1510);
            }
         } else if (ig) {
            if (indexTitle == 1) {
               super.a = new Command1(TextGame.doa, 1506);
               super.b = new Command1("", 1507);
            }
         } else if (hc) {
            if (aw == 0 && getItemFocus(35) != null) {
               super.a = this.nf;
               if (!GameCanvas.j) {
                  super.b = this.ng;
                  return;
               }

               this.actView((byte)35);
            }
         } else if (hb) {
            if (aw == 52) {
               if (getItemFocus(32) != null) {
                  super.a = this.nn;
                  if (!GameCanvas.j) {
                     super.b = this.no;
                     return;
                  }

                  this.actView((byte)32);
                  return;
               }
            } else if (aw == 0) {
               if (getItemFocus(14) != null) {
                  super.a = this.nh;
                  if (!GameCanvas.j) {
                     super.b = this.ni;
                     return;
                  }

                  this.actView((byte)14);
                  return;
               }
            } else if (aw == 1) {
               if (getItemFocus(15) != null) {
                  super.a = this.nl;
                  if (!GameCanvas.j) {
                     super.b = this.nm;
                     return;
                  }

                  this.actView((byte)15);
                  return;
               }
            } else if (aw == 2) {
               if (getItemFocus(32) != null) {
                  super.a = this.nn;
                  if (!GameCanvas.j) {
                     super.b = this.no;
                     return;
                  }

                  this.actView((byte)32);
                  return;
               }
            } else if (aw == 3 && getItemFocus(34) != null) {
               super.a = this.nj;
               if (!GameCanvas.j) {
                  super.b = this.nk;
                  return;
               }

               this.actView((byte)34);
            }
         } else {
            if (hd) {
               if (aw == 0) {
                  if (getItemFocus(20) != null) {
                     super.a = this.np;
                     if (!GameCanvas.j) {
                        super.b = this.nq;
                     } else {
                        this.actView((byte)20);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (he) {
               if (aw == 0) {
                  if (getItemFocus(21) != null) {
                     super.a = this.nr;
                     if (!GameCanvas.j) {
                        super.b = this.ns;
                     } else {
                        this.actView((byte)21);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hf) {
               if (aw == 0) {
                  if (getItemFocus(22) != null) {
                     super.a = this.nt;
                     if (!GameCanvas.j) {
                        super.b = this.nu;
                     } else {
                        this.actView((byte)22);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hg) {
               if (aw == 0) {
                  if (getItemFocus(23) != null) {
                     super.a = this.nv;
                     if (!GameCanvas.j) {
                        super.b = this.nw;
                     } else {
                        this.actView((byte)23);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hh) {
               if (aw == 0) {
                  if (getItemFocus(24) != null) {
                     super.a = this.nx;
                     if (!GameCanvas.j) {
                        super.b = this.ny;
                     } else {
                        this.actView((byte)24);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hi) {
               if (aw == 0) {
                  if (getItemFocus(25) != null) {
                     super.a = this.nz;
                     if (!GameCanvas.j) {
                        super.b = this.oa;
                     } else {
                        this.actView((byte)25);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hj) {
               if (aw == 0) {
                  Item var29;
                  if ((var29 = getItemFocus(26)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var29);
                     if (!GameCanvas.j) {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11088, var29);
                     } else {
                        this.updateItemInfo(26, var29);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hk) {
               if (aw == 0) {
                  Item var28;
                  if ((var28 = getItemFocus(27)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var28);
                     if (!GameCanvas.j) {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11089);
                     } else {
                        this.updateItemInfo(27, var28);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hl) {
               if (aw == 0) {
                  Item var27;
                  if ((var27 = getItemFocus(28)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var27);
                     if (!GameCanvas.j) {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11090);
                     } else {
                        this.updateItemInfo(28, var27);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hm) {
               if (aw == 0) {
                  Item var26;
                  if ((var26 = getItemFocus(29)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var26);
                     if (!GameCanvas.j) {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11091);
                     } else {
                        this.updateItemInfo(29, var26);
                     }
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hn) {
               if (aw == 0) {
                  Item var25;
                  if ((var25 = getItemFocus(16)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var25);
                     if (GameCanvas.j) {
                        this.updateItemInfo(16, var25);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 110923);
                     }
                  } else {
                     cq = false;
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (ho) {
               if (aw == 0) {
                  Item var24;
                  if ((var24 = getItemFocus(17)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var24);
                     if (GameCanvas.j) {
                        this.updateItemInfo(17, var24);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 110924);
                     }
                  } else {
                     cq = false;
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hp) {
               if (aw == 0) {
                  Item var23;
                  if ((var23 = getItemFocus(18)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var23);
                     if (GameCanvas.j) {
                        this.updateItemInfo(18, var23);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 110925);
                     }
                  } else {
                     cq = false;
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hq) {
               if (aw == 0) {
                  Item var22;
                  if ((var22 = getItemFocus(19)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var22);
                     if (GameCanvas.j) {
                        this.updateItemInfo(19, var22);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 110926);
                     }
                  } else {
                     cq = false;
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hr) {
               if (aw == 0) {
                  Item var21;
                  if ((var21 = getItemFocus(2)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var21);
                     if (GameCanvas.j) {
                        this.updateItemInfo(2, var21);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11093);
                     }
                  } else {
                     cq = false;
                  }
               } else if (aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
                  this.doUPPOINT();
               }
            } else if (hs) {
               if (aw == 0) {
                  Item var20;
                  if ((var20 = getItemFocus(6)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var20);
                     if (GameCanvas.j) {
                        this.updateItemInfo(6, var20);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11094);
                     }
                  }
               } else if (aw == 1) {
                  if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                     this.doUPPOINT();
                  } else {
                     super.a = this.ov;
                  }
               }
            } else if (ht) {
               if (aw == 0) {
                  Item var19;
                  if ((var19 = getItemFocus(7)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var19);
                     if (GameCanvas.j) {
                        this.updateItemInfo(7, var19);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11095);
                     }
                  }
               } else if (aw == 1) {
                  if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                     this.doUPPOINT();
                  } else {
                     super.a = this.ov;
                  }
               }
            } else if (hu) {
               if (aw == 0) {
                  Item var18;
                  if ((var18 = getItemFocus(8)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var18);
                     if (GameCanvas.j) {
                        this.updateItemInfo(8, var18);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11096);
                     }
                  }
               } else if (aw == 1) {
                  if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                     this.doUPPOINT();
                  } else {
                     super.a = this.ov;
                  }
               }
            } else if (hv) {
               if (aw == 0) {
                  Item var17;
                  if ((var17 = getItemFocus(9)) != null) {
                     super.a = new Command1(TextGame.bs, 11092, var17);
                     if (GameCanvas.j) {
                        this.updateItemInfo(9, var17);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11097);
                     }
                  }
               } else if (aw == 1) {
                  if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                     this.doUPPOINT();
                  } else {
                     super.a = this.ov;
                  }
               }
            } else if (hw) {
               if (aw == 0) {
                  if (indexTitle == 1) {
                     if (ci != null) {
                        if (indexSelect == 0) {
                           super.a = new Command1(TextGame.doa, 11098);
                           if (GameCanvas.j) {
                              gq = false;
                              this.updateItemInfo(3, ci);
                           } else {
                              super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11099);
                           }
                        } else if (indexSelect == 1 && !ci.isUpMax()) {
                           if (GameCanvas.j) {
                              gq = true;
                              this.updateItemInfo(3, ci);
                           } else {
                              super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 110991);
                           }
                        }
                     } else {
                        cq = false;
                     }
                  } else if (indexTitle == 2) {
                     Item var16 = getItemFocus(10);
                     gq = false;
                     if (var16 != null) {
                        super.a = new Command1(TextGame.doa, 11100);
                        if (GameCanvas.j) {
                           this.updateItemInfo(3, var16);
                        } else {
                           super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11101);
                        }
                     } else {
                        super.a = null;
                        cq = false;
                        if (ci != null) {
                           for (int var34 = 0; var34 < ca.length; var34++) {
                              if (ca[var34] != null) {
                                 super.a = new Command1(TextGame.ev, 110981);
                                 break;
                              }
                           }
                        }
                     }
                  }
               } else if (aw == 1) {
                  if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                     super.a = new Command1(TextGame.doa, 11102);
                  } else {
                     super.a = null;
                  }
               }
            } else if (hx) {
               if (aw != 0) {
                  if (aw == 1) {
                     if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                        super.a = new Command1(TextGame.doa, 14012);
                     } else {
                        super.a = null;
                     }
                  }
               } else if (indexTitle == 1) {
                  if (indexSelect == 0) {
                     if (ce[0] != null) {
                        super.a = new Command1(TextGame.doa, 14013);
                        if (GameCanvas.j) {
                           this.updateItemInfo(3, ce[indexSelect]);
                        } else {
                           super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 14016);
                        }
                     }
                  } else if (indexSelect == 1) {
                     if (ce[1] != null) {
                        super.a = new Command1(TextGame.doa, 14013);
                        if (GameCanvas.j) {
                           this.updateItemInfo(3, ce[indexSelect]);
                        } else {
                           super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 14016);
                        }
                     }
                  } else {
                     cq = false;
                  }
               } else if (indexTitle == 2) {
                  Item var15 = null;
                  int var33;
                  if ((var33 = indexSelect + 2) <= ce.length - 1) {
                     var15 = ce[var33];
                  }

                  if (var15 != null) {
                     super.a = new Command1(TextGame.bj, 140151);
                     if (GameCanvas.j) {
                        this.updateItemInfo(3, var15);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 140161);
                     }
                  } else {
                     super.a = new Command1(TextGame.ev, 140131);

                     for (int var35 = 0; var35 < ce.length; var35++) {
                        if (ce[var35] == null) {
                           super.a = null;
                           break;
                        }
                     }

                     cq = false;
                  }
               }
            } else if (cn) {
               if (aw == 0) {
                  if (indexTitle == 2) {
                     this.jd.e = true;
                     super.c = this.jd.l;
                  } else {
                     this.jd.e = false;
                     super.c = this.ne;
                  }

                  int var37 = 0;

                  try {
                     var37 = Integer.parseInt(this.jd.getTemplate());
                  } catch (Exception var11) {
                  }

                  if (ck != null && var37 > 0 && Char.getMyChar().xu >= 5000) {
                     super.a = new Command1(TextGame.bo, 15002);
                  }

                  if (indexTitle == 1 && ck != null) {
                     super.a = new Command1(TextGame.doa, 1500);
                     if (GameCanvas.j) {
                        this.updateItemInfo(3, ck);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 1501);
                     }
                  }
               } else if (aw == 1) {
                  super.c = this.ne;
                  if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                     super.a = new Command1(TextGame.doa, 1503);
                  } else {
                     super.a = null;
                     cq = false;
                  }
               }
            } else {
               if (ih) {
                  if (indexTitle == 1 && cf != null && indexSelect >= 0 && indexSelect < cf.length && cf[indexSelect] != null) {
                     super.a = new Command1(TextGame.doa, 1504);
                     if (GameCanvas.j) {
                        this.actionPerform(1505, null);
                        return;
                     }

                     super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 1505);
                  }

                  return;
               }

               if (ib) {
                  if (aw == 0) {
                     if (indexTitle != 1) {
                        if (indexTitle == 2) {
                           Item var14;
                           if ((var14 = cb[indexSelect]) != null) {
                              if (GameCanvas.j) {
                                 this.updateItemInfo(3, var14);
                              } else {
                                 super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, var14);
                              }
                           } else {
                              cq = false;
                           }

                           if (cj != null && cj.upgrade > 0) {
                              super.a = new Command1(TextGame.ev, 11105);
                           }
                        }
                     } else {
                        if (cj != null && cj.upgrade > 0) {
                           super.a = new Command1(TextGame.doa, 11103);
                        } else if (cj != null) {
                           super.a = this.mx;
                        } else {
                           cq = false;
                        }

                        if (GameCanvas.j) {
                           this.updateItemInfo(3, cj);
                        } else {
                           super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, cj);
                        }
                     }
                  } else if (aw == 1) {
                     if (Char.getMyChar().arrItemBag[indexSelect] == null) {
                        super.a = null;
                        cq = false;
                     } else {
                        super.a = new Command1(TextGame.doa, 11106);
                     }
                  }
               } else if (ij) {
                  try {
                     if (aw == 0) {
                        if (indexTitle == 1) {
                           if (cj != null) {
                              super.a = new Command1(TextGame.doa, 11103);
                           } else {
                              cq = false;
                           }

                           if (GameCanvas.j) {
                              this.updateItemInfo(3, cj);
                           } else {
                              super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, cj);
                           }
                        } else if (indexTitle == 2) {
                           Item var13;
                           if ((var13 = cb[indexSelect]) != null) {
                              if (GameCanvas.j) {
                                 this.updateItemInfo(3, var13);
                              } else {
                                 super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, var13);
                              }

                              super.a = new Command1(TextGame.bj, 1605);
                           } else {
                              cq = false;
                           }

                           if (cj != null) {
                              super.a = new Command1(TextGame.doa, 1604);
                           }
                        }
                     } else if (aw == 1) {
                        if (Char.getMyChar().arrItemBag[indexSelect] == null) {
                           super.a = null;
                           cq = false;
                        } else {
                           super.a = new Command1(TextGame.doa, 11106);
                        }
                     }
                  } catch (Exception var10) {
                  }
               } else if (ik) {
                  if (aw == 0) {
                     if (indexTitle != 1) {
                        if (indexTitle == 2) {
                           Item var12;
                           if ((var12 = cb[indexSelect]) != null) {
                              if (GameCanvas.j) {
                                 this.updateItemInfo(3, var12);
                              } else {
                                 super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, var12);
                              }
                           } else {
                              cq = false;
                           }

                           if (cj != null && cj.upgrade > 11) {
                              super.a = new Command1(TextGame.doa, 1604);
                           }
                        }
                     } else {
                        if (cj != null && cj.upgrade > 11) {
                           super.a = new Command1(TextGame.doa, 11103);
                        } else if (cj != null) {
                           super.a = this.mx;
                        } else {
                           cq = false;
                        }

                        if (GameCanvas.j) {
                           this.updateItemInfo(3, cj);
                        } else {
                           super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, cj);
                        }
                     }
                  } else if (aw == 1) {
                     if (Char.getMyChar().arrItemBag[indexSelect] == null) {
                        super.a = null;
                        cq = false;
                     } else {
                        super.a = new Command1(TextGame.doa, 1606);
                     }
                  }
               } else if (hz) {
                  if (aw != 0) {
                     if (aw == 1) {
                        if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                           super.a = new Command1(TextGame.doa, 11109);
                        } else {
                           cq = false;
                           super.a = null;
                        }
                     }
                  } else {
                     int var36 = 0;

                     for (int var32 = 0; var32 < bz.length; var32++) {
                        if (bz[var32] != null) {
                           if (++var36 >= 2) {
                              break;
                           }
                        }
                     }

                     Item var42;
                     if ((var42 = getItemFocus(11)) != null) {
                        if (var36 >= 2) {
                           super.a = new Command1(TextGame.doa, 11107);
                        } else {
                           super.a = new Command1(TextGame.bj, 111071);
                        }

                        if (GameCanvas.j) {
                           this.updateItemInfo(3, var42);
                        } else {
                           super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11108);
                        }
                     } else {
                        cq = false;
                        if (var36 >= 2) {
                           super.a = new Command1(TextGame.ev, 11062);
                        }
                     }
                  }
               } else if (!ii) {
                  if (cs) {
                     if (aw == 0) {
                        if (indexTitle == 1) {
                           if (cc[indexSelect] != null) {
                              if (this.dh == 0) {
                                 super.a = this.nd;
                              } else if (this.dh == 1 && this.di >= 1 && this.dl - System.currentTimeMillis() / 1000L <= 0L) {
                                 super.a = this.mr;
                              }

                              if (GameCanvas.j) {
                                 Item var40 = cc[indexSelect];
                                 this.updateItemInfo(3, var40);
                              } else {
                                 super.b = this.na;
                              }
                           } else {
                              cq = false;
                              if (this.dh == 0) {
                                 super.a = this.mq;
                              } else if (this.dh == 1 && this.di >= 1 && this.dl - System.currentTimeMillis() / 1000L <= 0L) {
                                 super.a = this.mr;
                              }
                           }
                        }

                        if (indexTitle == 2) {
                           if (cd[indexSelect] != null) {
                              if (GameCanvas.j) {
                                 Item var41 = cd[indexSelect];
                                 this.updateItemInfo(30, var41);
                              } else {
                                 super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11110);
                              }
                           } else {
                              cq = false;
                           }
                        }
                     } else if (aw == 1 && this.dh == 0) {
                        if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                           super.a = this.nc;
                        } else {
                           super.a = this.my;
                        }
                     }
                  } else if (ia) {
                     if (aw == 0) {
                        Item var1;
                        if ((var1 = getItemFocus(4)) != null) {
                           String var44 = TextGame.bi;
                           if (!fk.equals("")) {
                              var44 = fl;
                           }

                           super.a = new Command1(var44, 111101);
                           if (GameCanvas.j) {
                              this.updateItemInfo(4, var1);
                           } else {
                              super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11111);
                           }
                        } else if (fk.equals("")) {
                           super.a = new Command1(TextGame.bd, 11112);
                        }
                     } else if (aw == 1) {
                        if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                           super.a = new Command1(TextGame.bn, 11113);
                        } else {
                           super.a = this.ov;
                        }
                     }
                  } else if (AutoMenu.isItemPick) {
                     if (aw == 0) {
                        if (indexSelect >= 0 && indexSelect <= Code.listItemPick.length && Code.listItemPick[indexSelect] > 0) {
                           this.a = new Command1("Xoá", 1191);
                        } else {
                           this.a = new Command1("Sắp xếp", 1192);
                        }
                     } else if (aw == 1) {
                        if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                           this.a = new Command1("Thêm", 1193);
                        } else {
                           this.a = this.ov;
                        }
                     }
                  } else if (AutoMenu.isItemDel) {
                     if (aw == 0) {
                        if (indexSelect >= 0 && indexSelect <= Code.listItemDel.length && Code.listItemDel[indexSelect] > 0) {
                           this.a = new Command1("Xoá", 1181);
                        } else {
                           this.a = new Command1("Sắp xếp", 1182);
                        }
                     } else if (aw == 1) {
                        if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                           this.a = new Command1("Thêm", 1183);
                        } else {
                           this.a = this.ov;
                        }
                     }
                  } else if (!ir) {
                     if (il) {
                        GameScr var43 = this;

                        try {
                           if (aw == 0) {
                              if (indexTitle == 1) {
                                 if (cj != null) {
                                    var43.a = new Command1(TextGame.doa, 11103);
                                 } else {
                                    cq = false;
                                 }

                                 if (GameCanvas.j) {
                                    var43.updateItemInfo(3, cj);
                                 } else {
                                    var43.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, cj);
                                 }
                              } else if (indexTitle == 2) {
                                 Item var39;
                                 if ((var39 = cb[indexSelect]) != null) {
                                    if (GameCanvas.j) {
                                       var43.updateItemInfo(3, var39);
                                    } else {
                                       var43.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, var39);
                                    }

                                    var43.a = new Command1(TextGame.bj, 1605);
                                 } else {
                                    cq = false;
                                 }

                                 if (cj != null) {
                                    var43.a = new Command1(TextGame.doa, 1604);
                                 }
                              }
                           } else if (aw == 1) {
                              if (Char.getMyChar().arrItemBag[indexSelect] == null) {
                                 var43.a = null;
                                 cq = false;
                              } else {
                                 var43.a = new Command1(TextGame.doa, 222);
                              }
                           }
                        } catch (Exception var9) {
                        }
                     } else if (im) {
                        if (aw == 0) {
                           if (indexTitle == 1) {
                              if (cj != null && indexSelect == 0) {
                                 super.a = new Command1(TextGame.doa, 338);
                                 if (GameCanvas.j) {
                                    gq = false;
                                    this.updateItemInfo(3, cj);
                                 } else {
                                    super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 335);
                                 }
                              }

                              if (ci != null && indexSelect == 1) {
                                 super.a = new Command1(TextGame.doa, 344);
                                 if (GameCanvas.j) {
                                    gq = false;
                                    this.updateItemInfo(3, ci);
                                 } else {
                                    super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 336);
                                 }
                              }

                              if (cj == null && ci == null) {
                                 cq = false;
                              }
                           } else if (indexTitle == 2) {
                              Item var38 = getItemFocus(47);
                              gq = false;
                              if (var38 != null) {
                                 super.a = new Command1(TextGame.doa, 345);
                                 if (GameCanvas.j) {
                                    this.updateItemInfo(3, var38);
                                 } else {
                                    super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11101);
                                 }
                              } else {
                                 super.a = null;
                                 cq = false;
                                 if (ci != null && cj != null) {
                                    for (int var31 = 0; var31 < ca.length; var31++) {
                                       if (ca[var31] != null) {
                                          super.a = new Command1(TextGame.ev, 341);
                                          break;
                                       }
                                    }
                                 }
                              }
                           }
                        } else if (aw == 1) {
                           if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                              super.a = new Command1(TextGame.doa, 337);
                           } else {
                              super.a = null;
                           }
                        }
                     } else if (iq) {
                        if (aw == 0) {
                           Item var5 = getItemFocus(48);
                           gq = false;
                           if (var5 != null) {
                              super.a = new Command1(TextGame.doa, 401);
                              if (GameCanvas.j) {
                                 this.updateItemInfo(3, var5);
                              } else {
                                 super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11101);
                              }
                           } else {
                              for (int var30 = 0; var30 < cb.length; var30++) {
                                 if (cb[var30] != null) {
                                    super.a = new Command1(TextGame.gl[0], 403);
                                    break;
                                 }
                              }
                           }
                        } else if (aw == 1) {
                           if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                              super.a = new Command1(TextGame.doa, 400);
                           } else {
                              super.a = null;
                           }
                        }
                     } else if (in || io) {
                        if (aw == 0) {
                           if (cj != null) {
                              super.a = new Command1(TextGame.doa, 11103);
                           } else {
                              cq = false;
                           }

                           if (GameCanvas.j) {
                              this.updateItemInfo(3, cj);
                           } else {
                              super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11104, cj);
                           }
                        } else if (aw == 1) {
                           if (Char.getMyChar().arrItemBag[indexSelect] == null) {
                              super.a = null;
                              cq = false;
                           } else {
                              super.a = new Command1(TextGame.doa, 405);
                           }
                        }
                     }
                  }
               } else if (aw != 0) {
                  if (aw == 1) {
                     if (Char.getMyChar().arrItemBag[indexSelect] != null) {
                        super.a = new Command1(TextGame.doa, 1603);
                     } else {
                        cq = false;
                        super.a = null;
                     }
                  }
               } else {
                  int var4 = 0;
                  int var2 = 0;
                  int var3 = 0;
                  short var6 = 0;

                  for (int var7 = 0; var7 < bz.length; var7++) {
                     Item var8;
                     if ((var8 = bz[var7]) != null) {
                        if (var8.template.id == 455) {
                           var4++;
                        } else if (var8.template.id == 456) {
                           var2++;
                        } else if (var8.template.type == 26) {
                           var6 = var8.template.id;
                           var3++;
                        }
                     }

                     if (var4 >= 9 || var2 >= 9 || var6 == 10 && var4 >= 3 || var6 == 11 && var2 >= 3) {
                        break;
                     }
                  }

                  Item var45;
                  if ((var45 = getItemFocus(43)) == null) {
                     cq = false;
                     if (var4 >= 9 || var2 >= 9 || var6 >= 10 && (var4 >= 3 || var2 >= 3)) {
                        super.a = new Command1(TextGame.ev, 1600);
                     }
                  } else {
                     if (var4 != 9 && var2 != 9 && (var6 != 10 || var4 != 3 || var3 != 1) && (var6 != 11 || var2 != 3 || var3 != 1)) {
                        super.a = new Command1(TextGame.bj, 111071);
                     } else {
                        super.a = new Command1(TextGame.doa, 1601);
                     }

                     if (GameCanvas.j) {
                        this.updateItemInfo(43, var45);
                     } else {
                        super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 1602);
                     }
                  }
               }
            }

            if (isPaintUI() && aw == 1 && Char.getMyChar().arrItemBag[indexSelect] != null) {
               if (GameCanvas.j) {
                  this.updateItemInfo(3, Char.getMyChar().arrItemBag[indexSelect]);
                  return;
               }

               super.b = new Command1(GameCanvas.g ? TextGame.ax : "", 11114);
            }
         }
      }
   }

   public static void setPopupSize(int var0, int var1) {
      if (GameCanvas.aa == 128 || GameCanvas.ab <= 208) {
         var0 = 126;
         var1 = 160;
      }

      ff = var0;
      fg = var1;
      fe = k - var0 / 2;
      fd = m - var1 / 2;
      if (GameCanvas.ab <= 250) {
         fd -= 10;
      }

      if (GameCanvas.j && !isSmallUI() && GameCanvas.currentScreen instanceof GameScr) {
         ff = 310;
         fe = i / 2 - ff / 2;
      }

      if (fd < -10) {
         fd = -10;
      }

      if (GameCanvas.ab > 208 && fd < 0) {
         fd = 0;
      }

      if (GameCanvas.ab == 208 && fd < 10) {
         fd = 10;
      }
   }

   private void paintSkillInfo(mGraphics var1, Skill var2) {
      if (Char.getMyChar().cLevel >= var2.level) {
         mFont.i.drawString(var1, TextGame.hu + " " + var2.level, od + 5, this.ol += 12, 0);
      } else {
         mFont.l.drawString(var1, TextGame.hu + " " + var2.level, od + 5, this.ol += 12, 0);
      }

      if (var2.template.type != 0) {
         gm += 4;
         mFont.i.drawString(var1, TextGame.la + ": " + var2.maxFight, od + 5, this.ol += 12, 0);
         mFont.i.drawString(var1, TextGame.lc + ": " + var2.manaUse, od + 5, this.ol += 12, 0);
         mFont.i.drawString(var1, TextGame.lb + ": " + var2.ngang(), od + 5, this.ol += 12, 0);
         mFont var3 = mFont.i;
         StringBuffer var4 = new StringBuffer(String.valueOf(TextGame.ld)).append(": ");
         String var5;
         if (var2.coolDown % 1000 == 0) {
            var5 = String.valueOf(var2.coolDown / 1000);
         } else {
            int var6 = var2.coolDown % 1000;
            var5 = var2.coolDown / 1000 + "." + (var6 % 100 == 0 ? var6 / 100 : var6 / 10);
         }

         var3.drawString(var1, var4.append(var5).append(" ").append(TextGame.ky).toString(), od + 5, this.ol += 12, 0);
      }

      gm++;
   }

   private void paintSkillOption(mGraphics var1, Skill var2) {
      SkillOption[] var3 = var2.k;

      for (int var4 = 0; var4 < var3.length; var4++) {
         SkillOption var5 = var3[var4];
         if (mFont.i.setColor(var5.getOptionString()) > 145) {
            MyVector var6 = mFont.i.splitFontVector(var5.getOptionString(), 145);

            for (int var7 = 0; var7 < var6.size(); var7++) {
               mFont.i.drawString(var1, var6.elementAt(var7).toString(), od + 5, this.ol += 12, 0);
               gm++;
            }
         } else {
            mFont.i.drawString(var1, var5.getOptionString(), od + 5, this.ol += 12, 0);
            gm++;
         }
      }
   }

   private void drawItemDel(mGraphics var1) {
      if (AutoMenu.isItemDel) {
         if (aw == 0) {
            resetTranslate(var1);
            this.paintItemFrame(var1, new String[]{"Item Del", "Hành Trang"}, false);
            this.showitem(var1, Code.listItemDel);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, new String[]{"Item Del", "Hành Trang"});
         }
      }
   }

   private void drawItemPick(mGraphics var1) {
      if (AutoMenu.isItemPick) {
         if (aw == 0) {
            resetTranslate(var1);
            this.paintItemFrame(var1, new String[]{"Item Nhặt", "Hành Trang"}, false);
            this.showitem(var1, Code.listItemPick);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, new String[]{"Item Nhặt", "Hành Trang"});
         }
      }
   }

   private void paintKyNang(mGraphics var1) {
      if (aw == 1) {
         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.fg[aw], true);
         mFont.e.drawString(var1, TextGame.jd, fe + 10, fd + 32, 0);
         mFont.e.drawString(var1, "" + Char.getMyChar().sPoint, fe + ff - 10, fd + 32, 1);
         var1.setColor(0);
         var1.fillRect(fe + 4, fd + 44, ff - 7, indexSize + 3);
         var1.setColor(12281361);
         var1.drawRect(fe + 5, fd + 45, ff - 10, indexSize);
         if (indexTitle >= 1) {
            var1.setColor(Paint.d);
            var1.drawRect(fe + 5, fd + 48 + indexSize, ff - 10, fg - 64 - indexSize);
         }

         int var2 = Char.getMyChar().nClass.c.length;
         od = fe + 5;
         oe = fd + 45;
         ba.setStyle(var2, indexSize + 2, od + 1, oe, ff - 12, indexSize + 2, false, 1);
         ba.setClip(var1);

         for (int var3 = 0; var3 < var2; var3++) {
            int var4 = od + var3 * (indexSize + 2) + indexSize / 2;
            int var10003 = oe + indexSize / 2;
            SmallImage.drawSmallImage(var1, Char.getMyChar().nClass.c[var3].e, var4, var10003, 0, 3);
            if (indexTitle == 1 && var3 == indexSelect) {
               var1.setColor(16777215);
               var1.drawRect(od + var3 * (indexSize + 2) + 2, oe + 2, indexSize - 4, indexSize - 4);
               paintSelectHighlight(od + var3 * (indexSize + 2), oe, var1);
            }
         }

         od += 8;
         oe += 6;
         if (indexTitle == 1 && indexSelect >= 0) {
            resetTranslate(var1);
            SkillTemplate var10 = Char.getMyChar().nClass.c[indexSelect];
            gm = 4 + var10.f.length;
            Skill var11 = Char.getMyChar().getSkill(var10);
            int var5 = fe;
            int var6 = oe + indexSize + 2;
            int var7 = ff - 6;
            int var8 = fg - 70 - indexSize;
            go.setClip(var1, var5, var6, var7, var8);
            this.ol = oe + 18;
            if (var11 == null) {
               var11 = var10.g.length > 1 ? var10.g[1] : var10.g[0];
               mFont.a.drawString(var1, var10.b, od + 5, this.ol += 12, 0);
               mFont.i.drawString(var1, "ID: " + var10.id + ", TYPE: " + var10.type, od + 5, this.ol += 12, 0);

               for (int var14 = 0; var14 < var10.f.length; var14++) {
                  mFont.i.drawString(var1, var10.f[var14], od + 5, this.ol += 12, 0);
               }

               mFont.i.drawString(var1, TextGame.io[var10.type], od + 5, this.ol += 12, 0);
               mFont.i.drawString(var1, TextGame.hs + ": " + var10.maxPoint, od + 5, this.ol += 12, 0);
               mFont.l.drawString(var1, TextGame.replaceParam(TextGame.hq, String.valueOf(var11.point)), od + 5, this.ol += 12, 0);
               this.paintSkillInfo(var1, var11);
               this.paintSkillOption(var1, var11);
            } else {
               mFont.e.drawString(var1, var10.b, od + 5, this.ol += 12, 0);
               mFont.i.drawString(var1, "ID: " + var10.id + ", TYPE: " + var10.type, od + 5, this.ol += 12, 0);

               for (int var9 = 0; var9 < var10.f.length; var9++) {
                  mFont.i.drawString(var1, var10.f[var9], od + 5, this.ol += 12, 0);
               }

               mFont.i.drawString(var1, TextGame.io[var10.type], od + 5, this.ol += 12, 0);
               mFont.i.drawString(var1, TextGame.hs + ": " + var10.maxPoint, od + 5, this.ol += 12, 0);
               if (var11.point == var10.maxPoint) {
                  mFont.m.drawString(var1, TextGame.ht, od + 5, this.ol += 12, 0);
                  this.paintSkillInfo(var1, var11);
                  this.paintSkillOption(var1, var11);
               } else {
                  mFont.m.drawString(var1, TextGame.replaceParam(TextGame.hr, String.valueOf(var11.point)), od + 5, this.ol += 12, 0);
                  this.paintSkillInfo(var1, var11);
                  this.paintSkillOption(var1, var11);

                  int var13;
                  for (var13 = 0; var13 < var10.g.length; var13++) {
                     if (var10.g[var13].equals(var11)) {
                        var13++;
                        break;
                     }
                  }

                  mFont.l.drawString(var1, TextGame.replaceParam(TextGame.hq, String.valueOf(var10.g[var13].point)), od + 5, this.ol += 12, 0);
                  this.paintSkillInfo(var1, var10.g[var13]);
                  gm++;
                  this.paintSkillOption(var1, var10.g[var13]);
               }
            }

            go.setStyle(gm, 12, var5, var6, var7, var8, true, 1);
            if (av >= 0) {
               SmallImage.drawSmallImage(var1, 942, od + 2, oe + 32 + av * 12, 0, StaticObj.c);
            }
         }
      }
   }

   private void paintBag(mGraphics var1, String[] var2) {
      try {
         resetTranslate(var1);
         this.paintItemFrame(var1, var2, true);
         this.paintBagItem(var1, Char.getMyChar().arrItemBag);
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   private void paintBagItem(mGraphics var1, Item[] var2) {
      ok = var2.length / oj;
      ba.setStyle(ok, indexSize, od, oe, oj * indexSize, 5 * indexSize, true, 6);
      ba.setClip(var1, od, oe, ba.e + 2, ba.f + 2);

      for (int var3 = 0; var3 < ok; var3++) {
         for (int var4 = 0; var4 < oj; var4++) {
            SmallImage.drawSmallImage(var1, 154, od + var4 * indexSize + indexSize / 2, oe + var3 * indexSize + indexSize / 2, 0, 3);
            var1.setColor(12281361);
            var1.drawRect(od + var4 * indexSize, oe + var3 * indexSize, indexSize, indexSize);
         }
      }

      for (int var8 = 0; var8 < var2.length; var8++) {
         Item var5;
         if ((var5 = var2[var8]) != null) {
            int var6 = var5.indexUI / oj;
            int var7 = var5.indexUI - var6 * oj;
            this.paintItem(var1, var5, od + var7 * indexSize, oe + var6 * indexSize);
            if (var5.quantity > 1) {
               mFont.p.drawString(var1, "" + var5.quantity, od + var7 * indexSize + indexSize, oe + var6 * indexSize + indexSize - mFont.p.getHeight(), 1);
            }
         }
      }

      if (indexTitle > 0 && indexSelect >= 0) {
         int var9 = indexSelect / oj;
         int var10 = indexSelect - var9 * oj;
         var1.setColor(16777215);
         var1.drawRect(od + var10 * indexSize, oe + var9 * indexSize, indexSize, indexSize);
         paintSelectHighlight(od + var10 * indexSize, oe + var9 * indexSize, var1);
      }
   }

   private void showitem(mGraphics var1, short[] var2) {
      ok = var2.length / oj;
      ba.setStyle(ok, indexSize, od, oe, oj * indexSize, 5 * indexSize, true, 6);
      ba.setClip(var1, od, oe, ba.e + 2, ba.f + 2);

      for (int var3 = 0; var3 < ok; var3++) {
         for (int var4 = 0; var4 < oj; var4++) {
            SmallImage.drawSmallImage(var1, 154, od + var4 * indexSize + indexSize / 2, oe + var3 * indexSize + indexSize / 2, 0, 3);
            var1.setColor(12281361);
            var1.drawRect(od + var4 * indexSize, oe + var3 * indexSize, indexSize, indexSize);
         }
      }

      for (int var9 = 0; var9 < var2.length; var9++) {
         short var5;
         if ((var5 = var2[var9]) > 0) {
            int var6 = var9 / oj;
            int var7 = var9 - var6 * oj;
            ItemTemplate var8 = ItemTemplates.getPart(var5);
            if (var8 != null) {
               SmallImage.drawSmallImage(var1, var8.iconID, od + var7 * indexSize + indexSize / 2, oe + var6 * indexSize + indexSize / 2, 0, 3);
            }
         }
      }

      if (indexTitle > 0 && indexSelect >= 0) {
         int var10 = indexSelect / oj;
         int var11 = indexSelect - var10 * oj;
         var1.setColor(16777215);
         var1.drawRect(od + var11 * indexSize, oe + var10 * indexSize, indexSize, indexSize);
         paintSelectHighlight(od + var11 * indexSize, oe + var10 * indexSize, var1);
      }
   }

   private static void paintSelectHighlight(int var0, int var1, mGraphics var2) {
      var2.drawImage(js, var0 - 5, var1 - 5, 0);
   }

   private static int paintUpgradeEffect(int var0) {
      int var1 = indexSize - 2;
      if ((var0 = var0 % (var1 * 4)) >= 0 && var0 < var1) {
         return 0;
      } else if (var1 <= var0 && var0 < var1 << 1) {
         return var0 % var1;
      } else {
         return var1 << 1 <= var0 && var0 < var1 * 3 ? var1 : var1 - var0 % var1;
      }
   }

   private static int upgradeEffectY(int var0) {
      int var1 = indexSize - 2;
      if ((var0 = var0 % (var1 * 4)) >= 0 && var0 < var1) {
         return var0 % var1;
      } else if (var1 <= var0 && var0 < var1 << 1) {
         return var1;
      } else {
         return var1 << 1 <= var0 && var0 < var1 * 3 ? var1 - var0 % var1 : 0;
      }
   }

   private void paintShopOnline(mGraphics var1, Item[] var2) {
      try {
         resetTranslate(var1);
         String var3 = op;
         Paint.paintFrame(fe, fd, ff, fg, var1);
         mFont.i.drawString(var1, TextGame.ka + ": " + NinjaUtil.numberToString(String.valueOf(Char.getMyChar().xu)), fe + 6, fd + fg - 26, 0);
         mFont.i.drawString(var1, TextGame.kb + ": " + NinjaUtil.numberToString(String.valueOf(Char.getMyChar().yen)), fe + ff - 6, fd + fg - 26, 1);
         if (cs) {
            if (GameCanvas.w % 10 > 4) {
               mFont.j.drawString(var1, TextGame.ey, fe + ff / 2, fd + fg - 14, 2);
            }
         } else if (hz) {
            if (GameCanvas.w % 10 > 4) {
               mFont.j.drawString(var1, TextGame.ew, fe + ff / 2, fd + fg - 14, 2);
            }
         } else if (ib) {
            if (GameCanvas.w % 10 > 4) {
               mFont.j.drawString(var1, TextGame.ex, fe + ff / 2, fd + fg - 14, 2);
            }
         } else {
            mFont.j.drawString(var1, TextGame.kc + ": " + NinjaUtil.numberToString(String.valueOf(Char.getMyChar().luong)), fe + ff / 2, fd + fg - 14, 2);
         }

         paintTitle(var1, var3, false);
         od = fe + 3;
         oe = fd + 32;
         var1.setColor(6425);
         var1.fillRect(od - 1, oe - 1, oj * indexSize + 3, 5 * indexSize + 3);
         if (var2 == null) {
            GameCanvas.paintShukiren(fe + 90, fd + 75, var1, false);
            mFont.e.drawString(var1, TextGame.y, fe + 90, fd + 90, 2);
            return;
         }

         if (var2.length <= 30) {
            ok = 5;
         } else if (var2.length % oj == 0) {
            ok = var2.length / oj;
         } else {
            ok = var2.length / oj + 1;
         }

         ba.setStyle(ok, indexSize, od, oe, oj * indexSize, 5 * indexSize, true, 6);
         ba.setClip(var1, od, oe, ba.e + 2, ba.f + 2);

         for (int var5 = 0; var5 < ok; var5++) {
            for (int var4 = 0; var4 < oj; var4++) {
               SmallImage.drawSmallImage(var1, 154, od + var4 * indexSize + indexSize / 2, oe + var5 * indexSize + indexSize / 2, 0, 3);
               var1.setColor(12281361);
               var1.drawRect(od + var4 * indexSize, oe + var5 * indexSize, indexSize, indexSize);
            }
         }

         for (int var11 = 0; var11 < var2.length; var11++) {
            Item var6;
            if ((var6 = var2[var11]) != null) {
               int var7 = var6.indexUI / oj;
               int var8 = var6.indexUI - var7 * oj;
               if (!var6.isLock) {
                  var1.setColor(12083);
                  var1.fillRect(od + var8 * indexSize + 1, oe + var7 * indexSize + 1, indexSize - 1, indexSize - 1);
                  SmallImage.drawSmallImage(var1, 154, od + var8 * indexSize + indexSize / 2, oe + var7 * indexSize + indexSize / 2, 0, 3);
               }

               SmallImage.drawSmallImage(var1, var6.template.iconID, od + var8 * indexSize + indexSize / 2, oe + var7 * indexSize + indexSize / 2, 0, 3);
            }
         }

         if (indexTitle > 0 && indexSelect >= 0) {
            int var12 = indexSelect / oj;
            int var10 = indexSelect - var12 * oj;
            var1.setColor(16777215);
            var1.drawRect(od + var10 * indexSize, oe + var12 * indexSize, indexSize, indexSize);
            paintSelectHighlight(od + var10 * indexSize, oe + var12 * indexSize, var1);
            return;
         }
      } catch (Exception var9) {
      }
   }

   private void paintItemList(mGraphics var1, String[] var2, Item[] var3) {
      try {
         resetTranslate(var1);
         this.paintItemFrame(var1, var2, true);
         if (var3 == null) {
            GameCanvas.paintShukiren(fe + 90, fd + 75, var1, false);
            mFont.e.drawString(var1, TextGame.y, fe + 90, fd + 90, 2);
            return;
         }

         if (var3.length <= 30) {
            ok = 5;
         } else if (var3.length % oj == 0) {
            ok = var3.length / oj;
         } else {
            ok = var3.length / oj + 1;
         }

         ba.setStyle(ok, indexSize, od, oe, oj * indexSize, 5 * indexSize, true, 6);
         ba.setClip(var1, od, oe, ba.e + 2, ba.f + 2);

         for (int var4 = 0; var4 < ok; var4++) {
            for (int var5 = 0; var5 < oj; var5++) {
               SmallImage.drawSmallImage(var1, 154, od + var5 * indexSize + indexSize / 2, oe + var4 * indexSize + indexSize / 2, 0, 3);
               var1.setColor(12281361);
               var1.drawRect(od + var5 * indexSize, oe + var4 * indexSize, indexSize, indexSize);
            }
         }

         for (int var10 = 0; var10 < var3.length; var10++) {
            Item var6;
            if ((var6 = var3[var10]) != null) {
               int var7 = var6.indexUI / oj;
               int var8 = var6.indexUI - var7 * oj;
               if (!var6.isLock) {
                  var1.setColor(12083);
                  var1.fillRect(od + var8 * indexSize + 1, oe + var7 * indexSize + 1, indexSize - 1, indexSize - 1);
                  SmallImage.drawSmallImage(var1, 154, od + var8 * indexSize + indexSize / 2, oe + var7 * indexSize + indexSize / 2, 0, 3);
               }

               if (GameCanvas.w % 6 == 0) {
                  var6.indexFrame = (var6.indexFrame + 1) % 3;
               }

               if (var6.isNewitem()) {
                  var1.drawImage(GameCanvas.ay, od + var8 * indexSize + indexSize / 2, oe + var7 * indexSize + indexSize / 2, 3);
               }

               SmallImage.drawSmallImageNew(
                  var1, var6.template.iconID, od + var8 * indexSize + indexSize / 2, oe + var7 * indexSize + indexSize / 2, 0, 3, var6.indexFrame
               );
            }
         }

         if (indexTitle > 0 && indexSelect >= 0) {
            int var11 = indexSelect / oj;
            int var12 = indexSelect - var11 * oj;
            var1.setColor(16777215);
            var1.drawRect(od + var12 * indexSize, oe + var11 * indexSize, indexSize, indexSize);
            paintSelectHighlight(od + var12 * indexSize, oe + var11 * indexSize, var1);
            return;
         }
      } catch (Exception var9) {
      }
   }

   private void paintItemFrame(mGraphics var1, String[] var2, boolean var3) {
      Paint.paintFrame(fe, fd, ff, fg, var1);
      if (var3) {
         mFont.i.drawString(var1, TextGame.ka + ": " + NinjaUtil.numberToString(String.valueOf(Char.getMyChar().xu)), fe + 6, fd + fg - 26, 0);
         mFont.i.drawString(var1, TextGame.kb + ": " + NinjaUtil.numberToString(String.valueOf(Char.getMyChar().yen)), fe + ff - 6, fd + fg - 26, 1);
         if (cs) {
            if (GameCanvas.w % 10 > 4) {
               mFont.j.drawString(var1, TextGame.ey, fe + ff / 2, fd + fg - 14, 2);
            }
         } else if (hz) {
            if (GameCanvas.w % 10 > 4) {
               mFont.j.drawString(var1, TextGame.ew, fe + ff / 2, fd + fg - 14, 2);
            }
         } else if (ib) {
            if (GameCanvas.w % 10 > 4) {
               mFont.j.drawString(var1, TextGame.ex, fe + ff / 2, fd + fg - 14, 2);
            }
         } else {
            mFont.j.drawString(var1, TextGame.kc + ": " + NinjaUtil.numberToString(String.valueOf(Char.getMyChar().luong)), fe + ff / 2, fd + fg - 14, 2);
         }
      }

      paintTitle(var1, var2[aw], var2.length > 1);
      od = fe + 3;
      oe = fd + 32;
      var1.setColor(6425);
      var1.fillRect(od - 1, oe - 1, oj * indexSize + 3, 5 * indexSize + 3);
   }

   private void paintItem(mGraphics var1, Item var2, int var3, int var4) {
      this.paintItem(var1, var2, var3, var4, 0, 0);
   }

   private void paintItem(mGraphics var1, Item var2, int var3, int var4, int var5, int var6) {
      if (!var2.isTypeNgocKham()) {
         if ((var5 = var5 + var2.upgrade) > 0) {
            if (var5 >= 4) {
               var1.setColor(this.om[var5 > 16 ? 16 : var5]);
               var1.fillRect(var3 + 1 + var6, var4 + 1 + var6, indexSize - 1 - var6 * 2, indexSize - 1 - var6 * 2);
               SmallImage.drawSmallImage(var1, 154, var3 + indexSize / 2, var4 + indexSize / 2, 0, 3);
            } else {
               paintItemBackground(var1, var2, var3, var4, var6);
            }

            if (var5 >= 1) {
               int var7 = var3 + indexSize / 2;
               int var8 = var4 + indexSize / 2;
               mGraphics var9 = var1;
               var6 = var8;
               int var18 = var7;
               GameScr var11 = this;
               int var12 = indexSize - 2;
               int var13 = var5 < 4 ? 0 : (var5 < 8 ? 1 : (var5 < 12 ? 2 : (var5 <= 14 ? 3 : 4)));

               for (int var14 = 0; var14 < var11.oo.length; var14++) {
                  int var15 = var18 - var12 / 2 + upgradeEffectY(GameCanvas.w - (var14 << 2));
                  int var16 = var6 - var12 / 2 + paintUpgradeEffect(GameCanvas.w - (var14 << 2));
                  var9.setColor(var11.on[var13][var14]);
                  var9.fillRect(var15 - var11.oo[var14] / 2, var16 - var11.oo[var14] / 2, var11.oo[var14], var11.oo[var14]);
               }

               if (var5 == 4 || var5 == 8) {
                  for (int var20 = 0; var20 < var11.oo.length; var20++) {
                     int var24 = var18 - var12 / 2 + upgradeEffectY(GameCanvas.w - (var12 << 1) - (var20 << 2));
                     int var28 = var6 - var12 / 2 + paintUpgradeEffect(GameCanvas.w - (var12 << 1) - (var20 << 2));
                     var9.setColor(var11.on[var13 - 1][var20]);
                     var9.fillRect(var24 - var11.oo[var20] / 2, var28 - var11.oo[var20] / 2, var11.oo[var20], var11.oo[var20]);
                  }
               }

               if (var5 != 1 && var5 != 4 && var5 != 8) {
                  for (int var21 = 0; var21 < var11.oo.length; var21++) {
                     int var25 = var18 - var12 / 2 + upgradeEffectY(GameCanvas.w - (var12 << 1) - (var21 << 2));
                     int var29 = var6 - var12 / 2 + paintUpgradeEffect(GameCanvas.w - (var12 << 1) - (var21 << 2));
                     var9.setColor(var11.on[var13][var21]);
                     var9.fillRect(var25 - var11.oo[var21] / 2, var29 - var11.oo[var21] / 2, var11.oo[var21], var11.oo[var21]);
                  }
               }

               if (var5 != 1 && var5 != 4 && var5 != 8 && var5 != 12 && var5 != 2 && var5 != 5 && var5 != 9) {
                  for (int var22 = 0; var22 < var11.oo.length; var22++) {
                     int var26 = var18 - var12 / 2 + upgradeEffectY(GameCanvas.w - var12 - (var22 << 2));
                     int var30 = var6 - var12 / 2 + paintUpgradeEffect(GameCanvas.w - var12 - (var22 << 2));
                     var9.setColor(var11.on[var13][var22]);
                     var9.fillRect(var26 - var11.oo[var22] / 2, var30 - var11.oo[var22] / 2, var11.oo[var22], var11.oo[var22]);
                  }
               }

               if (var5 != 1
                  && var5 != 4
                  && var5 != 8
                  && var5 != 12
                  && var5 != 2
                  && var5 != 5
                  && var5 != 9
                  && var5 != 13
                  && var5 != 3
                  && var5 != 6
                  && var5 != 10
                  && var5 != 15) {
                  for (int var23 = 0; var23 < var11.oo.length; var23++) {
                     int var27 = var18 - var12 / 2 + upgradeEffectY(GameCanvas.w - var12 * 3 - (var23 << 2));
                     int var31 = var6 - var12 / 2 + paintUpgradeEffect(GameCanvas.w - var12 * 3 - (var23 << 2));
                     var9.setColor(var11.on[var13][var23]);
                     var9.fillRect(var27 - var11.oo[var23] / 2, var31 - var11.oo[var23] / 2, var11.oo[var23], var11.oo[var23]);
                  }
               }
            }
         } else {
            paintItemBackground(var1, var2, var3, var4, var6);
         }
      }

      if (GameCanvas.w % 6 == 0) {
         var2.indexFrame = (var2.indexFrame + 1) % 3;
      }

      if (var2.isNewitem()) {
         var1.drawImage(GameCanvas.ay, var3 + indexSize / 2, var4 + indexSize / 2, 3);
      }

      SmallImage.drawSmallImageNew(var1, var2.template.iconID, var3 + indexSize / 2, var4 + indexSize / 2, 0, 3, var2.indexFrame);
   }

   private static void paintItemBackground(mGraphics var0, Item var1, int var2, int var3, int var4) {
      if (!var1.isLock) {
         var0.setColor(12083);
      } else {
         var0.setColor(6425);
      }

      var0.fillRect(var2 + 1 + var4, var3 + 1 + var4, indexSize - 2 - var4 * 2, indexSize - 2 - var4 * 2);
      SmallImage.drawSmallImage(var0, 154, var2 + indexSize / 2, var3 + indexSize / 2, 0, 3);
   }

   private void paintSplit(mGraphics var1, String[] var2) {
      try {
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, var2[aw], var2.length > 1);
         od = fe + 3;
         oe = fd + 34 + indexSize;
         int var3 = fe + 74;
         int var4 = oe - indexSize - 3;
         ok = 4;
         if (cj != null) {
            this.paintItem(var1, cj, var3, var4);
         } else {
            var1.setColor(6425);
            var1.fillRect(var3 - 1, var4 - 1, indexSize + 3, indexSize + 3);
            SmallImage.drawSmallImage(var1, 154, var3 + indexSize / 2, var4 + indexSize / 2, 0, 3);
         }

         var1.setColor(12281361);
         var1.drawRect(var3, var4, indexSize, indexSize);
         var1.setColor(6425);
         var1.fillRect(od - 1, oe - 1, indexSize * oj + 3, indexSize * ok + 3);

         for (int var6 = 0; var6 < ok; var6++) {
            for (int var5 = 0; var5 < oj; var5++) {
               SmallImage.drawSmallImage(var1, 154, od + var5 * indexSize + indexSize / 2, oe + var6 * indexSize + indexSize / 2, 0, 3);
               var1.setColor(12281361);
               var1.drawRect(od + var5 * indexSize, oe + var6 * indexSize, indexSize, indexSize);
            }
         }

         for (int var14 = 0; var14 < cb.length; var14++) {
            Item var7;
            if ((var7 = cb[var14]) != null) {
               int var8 = var14 / oj;
               int var9 = var14 - var8 * oj;
               if (!var7.isLock) {
                  var1.setColor(12083);
                  var1.fillRect(od + var9 * indexSize + 1, oe + var8 * indexSize + 1, indexSize - 1, indexSize - 1);
               }

               SmallImage.drawSmallImage(var1, var7.template.iconID, od + var9 * indexSize + indexSize / 2, oe + var8 * indexSize + indexSize / 2, 0, 3);
            }
         }

         if (indexTitle == 1) {
            var1.setColor(16777215);
            var1.drawRect(var3, var4, indexSize, indexSize);
         } else if (indexTitle == 2) {
            int var15 = indexSelect / oj;
            int var12 = indexSelect - var15 * oj;
            var1.setColor(16777215);
            var1.drawRect(od + var12 * indexSize, oe + var15 * indexSize, indexSize, indexSize);
         }

         if (fi != null) {
            SmallImage.drawSmallImage(var1, fi.b[fh].c, var3 + indexSize / 2 + fi.b[fh].a, var4 + indexSize / 2 + fi.b[fh].b, 0, 3);
            if (GameCanvas.w % 2 == 0 && ++fh >= fi.b.length) {
               fh = 0;
               fi = null;
            }
         }

         if (ij && cj != null) {
            Object var16 = null;

            for (int var13 = 0; var13 < cj.options.size() && ((ItemOption)(var16 = (ItemOption)cj.options.elementAt(var13))).c.a != 85; var13++) {
               var16 = null;
            }

            if (var16 != null) {
               int[] var17 = new int[]{60, 45, 34, 26, 20, 15, 11, 8, 6};
               int[] var18 = new int[]{150000, 247500, 408375, 673819, 1111801, 2056832, 4010822, 7420021, 12243035};
               byte[] var10 = new byte[]{3, 5, 9, 4, 7, 10, 5, 7, 9};
               mFont.j.drawString(var1, TextGame.rv + ": " + NinjaUtil.numberToString(String.valueOf(((ItemOption)var16).a + 1)), od + 1, oe + 114, 0);
               mFont.j.drawString(var1, TextGame.gx + var17[((ItemOption)var16).a] + "%)", od + 70, oe + 114, 0);
               mFont.j
                  .drawString(
                     var1,
                     TextGame.ab
                        + ": "
                        + NinjaUtil.numberToString(String.valueOf(var18[((ItemOption)var16).a]))
                        + " "
                        + TextGame.kb
                        + ", "
                        + var10[((ItemOption)var16).a]
                        + " "
                        + (((ItemOption)var16).a < 3 ? TextGame.rz[1] : (((ItemOption)var16).a < 6 ? TextGame.rz[2] : TextGame.rz[3])),
                     od + 1,
                     oe + 126,
                     0
                  );
               return;
            }

            mFont.l.drawString(var1, TextGame.rr, od + 1, oe + 120, 0);
            return;
         }
      } catch (Exception var11) {
         var11.printStackTrace();
      }
   }

   private void paintUpPearl(mGraphics var1, String[] var2) {
      try {
         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, var2[aw], var2.length > 1);
         od = fe + 3;
         oe = fd + 32;
         var1.setColor(6425);
         ok = 4;
         if (!hz) {
            mFont.i.drawString(var1, TextGame.ri[0], od + 3, oe + ok * indexSize + 9, 0);
            mFont.i.drawString(var1, TextGame.ri[1], od + 3, oe + ok * indexSize + 21, 0);
            mFont.i.drawString(var1, TextGame.ri[2], od + 3, oe + ok * indexSize + 33, 0);
         } else {
            int var4 = 0;
            int var5 = 0;
            int var3 = 0;
            boolean var7 = false;

            for (int var6 = 0; var6 < bz.length; var6++) {
               if (bz[var6] != null) {
                  if (bz[var6].isLock) {
                     var7 = true;
                  }

                  var4 += cx[bz[var6].template.id];
                  var5++;
               }
            }

            if (var4 > 0) {
               var3 = cx.length - 1;

               while (var3 >= 0 && var4 <= cx[var3]) {
                  var3--;
               }
            }

            if (var3 >= cx.length - 1) {
               var3 = cx.length - 2;
            }

            if (gp) {
               if (var5 > 1) {
                  mFont.j.drawString(var1, TextGame.gs + " " + (var3 + 2) + " " + (var7 ? TextGame.am : ""), od + 3, oe + ok * indexSize + 9, 0);
                  if (db[var3 + 1] > Char.getMyChar().xu) {
                     mFont.l
                        .drawString(
                           var1,
                           TextGame.replaceParam(TextGame.gv, NinjaUtil.numberToString(String.valueOf(db[var3 + 1]))),
                           od + 3,
                           oe + ok * indexSize + 21,
                           0
                        );
                  } else {
                     mFont.j
                        .drawString(
                           var1,
                           TextGame.replaceParam(TextGame.gv, NinjaUtil.numberToString(String.valueOf(db[var3 + 1]))),
                           od + 3,
                           oe + ok * indexSize + 21,
                           0
                        );
                  }

                  mFont.j.drawString(var1, TextGame.gw + ": " + var4 * 100 / cx[var3 + 1] + "%", od + 3, oe + ok * indexSize + 33, 0);
               } else {
                  for (int var16 = 1; var16 <= 2; var16++) {
                     mFont.i.drawString(var1, TextGame.go[var16], od + 3, oe + ok * indexSize + 5 + (var16 - 1) * 12, 0);
                  }
               }
            } else if (var5 > 1) {
               mFont.j.drawString(var1, TextGame.gs + " " + (var3 + 2) + " " + TextGame.am, od + 3, oe + ok * indexSize + 9, 0);
               if (db[var3 + 1] > Char.getMyChar().xu + Char.getMyChar().yen) {
                  mFont.l
                     .drawString(
                        var1, TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(db[var3 + 1]))), od + 3, oe + ok * indexSize + 21, 0
                     );
               } else {
                  mFont.j
                     .drawString(
                        var1, TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(db[var3 + 1]))), od + 3, oe + ok * indexSize + 21, 0
                     );
               }

               mFont.j.drawString(var1, TextGame.gw + ": " + var4 * 100 / cx[var3 + 1] + "%", od + 3, oe + ok * indexSize + 33, 0);
            } else {
               for (int var15 = 0; var15 < 3; var15++) {
                  mFont.i.drawString(var1, TextGame.go[var15], od + 3, oe + ok * indexSize + 5 + var15 * 12, 0);
               }
            }
         }

         var1.setColor(0);
         var1.fillRect(od, oe, oj * indexSize + 1, ok * indexSize + 1);

         for (int var10 = 0; var10 < ok; var10++) {
            for (int var13 = 0; var13 < oj; var13++) {
               SmallImage.drawSmallImage(var1, 154, od + var13 * indexSize + indexSize / 2, oe + var10 * indexSize + indexSize / 2, 0, 3);
               var1.setColor(12281361);
               var1.drawRect(od + var13 * indexSize, oe + var10 * indexSize, indexSize, indexSize);
            }
         }

         for (int var11 = 0; var11 < bz.length; var11++) {
            Item var18;
            if ((var18 = bz[var11]) != null) {
               int var9 = var11 / oj;
               int var17 = var11 - var9 * oj;
               if (!var18.isLock) {
                  var1.setColor(4543829);
                  var1.fillRect(od + var17 * indexSize + 1, oe + var9 * indexSize + 1, indexSize - 1, indexSize - 1);
               }

               SmallImage.drawSmallImage(var1, var18.template.iconID, od + var17 * indexSize + indexSize / 2, oe + var9 * indexSize + indexSize / 2, 0, 3);
            }
         }

         if (indexTitle > 0) {
            int var12 = indexSelect / oj;
            int var14 = indexSelect - var12 * oj;
            var1.setColor(16777215);
            var1.drawRect(od + var14 * indexSize, oe + var12 * indexSize, indexSize, indexSize);
         }

         if (fi != null) {
            SmallImage.drawSmallImage(var1, fi.b[fh].c, od + indexSize / 2 + fi.b[fh].a + 1, oe + indexSize / 2 + 9 + fi.b[fh].b, 0, 3);
            if (GameCanvas.w % 2 == 0 && ++fh >= fi.b.length) {
               fh = 0;
               fi = null;
               return;
            }
         }
      } catch (Exception var8) {
         var8.printStackTrace();
      }
   }

   private void paintUILuckySprin(mGraphics var1) {
      if (ig) {
         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         int var2 = ff;
         if (GameCanvas.j) {
            var2 = ff / 2 + 20;
         }

         var1.setColor(0);
         var1.fillRect(fe + 7, fd + 31, var2 - 14, fg - 58);
         var1.setColor(-3170504);
         var1.drawRect(fe + 8, fd + 32, var2 - 16, fg - 60);
         var1.setColor(Paint.a);
         var1.fillRect(fe + 9, fd + 33, var2 - 18, fg - 62);
         paintTitle(var1, TextGame.qq, false);
         od = fe + 33;
         oe = fd + 40;

         for (int var7 = 0; var7 < 3; var7++) {
            for (int var3 = 0; var3 < 3; var3++) {
               var1.setColor(Paint.c);
               var1.fillRect(od + var3 * 40, oe + 10 + var7 * 40, 29, 29);
               var1.setColor(-6527695);
               var1.drawRect(od + var3 * 40, oe + 10 + var7 * 40, 29, 29);
               var1.setColor(-6737152);
               var1.fillRect(od + var3 * 40 + 2, oe + 12 + var7 * 40, 26, 26);
               var1.setColor(Paint.c);
               var1.fillRect(od + var3 * 40 + 4, oe + 14 + var7 * 40, 22, 22);
               SmallImage.drawSmallImage(var1, 1414, od + var3 * 40 + 20 - 5, oe + var7 * 40 + 20 + 4, 0, StaticObj.g);
            }
         }

         for (int var8 = 0; var8 < 9; var8++) {
            mGraphics var4;
            int var5;
            int var6;
            int var9;
            label75: {
               var9 = var8 / 3;
               var6 = var8 - var9 * 3;
               if (cg != null) {
                  var1.setColor(-16770791);
                  var1.fillRect(od + var6 * 40 + 4, oe + 14 + var9 * 40, 22, 22);
                  var1.setColor(var8 == indexSelect ? -1 : -6527695);
                  var1.drawRect(od + var6 * 40 + 4, oe + 14 + var9 * 40, 21, 21);
                  SmallImage.drawSmallImage(var1, 154, od + var6 * 40 + 17 - 3, oe + 7 + var9 * 40 + 17, 0, 3);
                  if (System.currentTimeMillis() - this.ej < 1000L) {
                     if (var8 == ax) {
                        SmallImage.drawSmallImage(var1, ItemTemplates.getIcon(cg[ax]), od + var6 * 40 + 17 - 3, oe + 7 + var9 * 40 + 17, 0, 3);
                     } else {
                        SmallImage.drawSmallImage(var1, 1414, od + var6 * 40 + 17 - 2, oe + 7 + var9 * 40 + 17, 0, StaticObj.g);
                     }
                  } else if (cg[var8] >= 0 && cg[var8] < ItemTemplates.a.a.size()) {
                     SmallImage.drawSmallImage(var1, ItemTemplates.getIcon(cg[var8]), od + var6 * 40 + 17 - 3, oe + 7 + var9 * 40 + 17, 0, 3);
                  } else {
                     SmallImage.drawSmallImage(var1, ItemTemplates.getIcon((short)242), od + var6 * 40 + 17 - 3, oe + 7 + var9 * 40 + 17, 0, 3);
                  }

                  if (ax == var8 && this.el > 0) {
                     this.en[var8] = String.valueOf(this.el);
                  }

                  if (indexTitle != 1) {
                     continue;
                  }

                  if (ax == var8 && GameCanvas.w % 10 > 4) {
                     var4 = var1;
                     var5 = -3368653;
                     break label75;
                  }

                  if (var8 == indexSelect) {
                     var4 = var1;
                     var5 = -1;
                     break label75;
                  }

                  var4 = var1;
               } else {
                  if (indexTitle != 1) {
                     continue;
                  }

                  var4 = var1;
                  if (var8 == indexSelect) {
                     var5 = -1;
                     break label75;
                  }
               }

               var5 = Paint.b;
            }

            var4.setColor(var5);
            var1.drawRect(od + var6 * 40, oe + 10 + var9 * 40, 29, 29);
         }

         mFont.j.drawString(var1, TextGame.qr + this.ch, fe + ff / 2, fd + fg - 20, 2);
      }
   }

   private void paintNonNam(mGraphics var1) {
      if (hs) {
         if (aw == 0) {
            this.paintItemList(var1, TextGame.fs, bq);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.fs);
         }
      }
   }

   private void paintNonNu(mGraphics var1) {
      if (ht) {
         if (aw == 0) {
            this.paintItemList(var1, TextGame.ft, br);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.ft);
         }
      }
   }

   private void paintAoNam(mGraphics var1) {
      if (hu) {
         if (aw == 0) {
            this.paintItemList(var1, TextGame.fu, bs);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.fu);
         }
      }
   }

   private void paintAoNu(mGraphics var1) {
      if (hv) {
         if (aw == 0) {
            this.paintItemList(var1, TextGame.fv, bt);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.fv);
         }
      }
   }

   private void paintCuonghoa(mGraphics var1) {
      if (hw) {
         if (aw == 0) {
            String[] var2 = TextGame.fw;
            GameScr var3 = this;

            try {
               ok = 3;
               Paint.paintFrame(fe, fd, ff, fg, var1);
               paintTitle(var1, var2[aw], var2.length > 1);
               od = fe + 3;
               oe = fd + 34 + indexSize;
               int var4 = fe + 45;
               int var5 = fe + 100;
               int var6 = oe - indexSize - 3;
               if (ci != null) {
                  var3.paintItem(var1, ci, var4, var6);
                  var1.setColor(12281361);
                  var1.drawRect(var4, var6, indexSize, indexSize);
                  mFont.j.drawString(var1, "(+" + ci.upgrade + ")", var4 - 5, var6 + indexSize / 2 - 5, 1);
               } else {
                  var1.setColor(6425);
                  var1.fillRect(var4 - 1, var6 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var6 + indexSize / 2, 0, 3);
                  var1.setColor(12281361);
                  var1.drawRect(var4, var6, indexSize, indexSize);
               }

               SmallImage.drawSmallImage(var1, 942, var4 + 43, oe - 15, 0, StaticObj.g);
               if (ci != null && !ci.isUpMax()) {
                  var3.paintItem(var1, ci, var5, var6, 1, 0);
                  var1.setColor(12281361);
                  var1.drawRect(var5, var6, indexSize, indexSize);
                  mFont.j.drawString(var1, "(+" + (ci.upgrade + 1) + ")", var5 + indexSize + 10, var6 + indexSize / 2 - 5, 0);
               } else {
                  var1.setColor(6425);
                  var1.fillRect(var5 - 1, var6 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var5 + indexSize / 2, var6 + indexSize / 2, 0, 3);
                  var1.setColor(12281361);
                  var1.drawRect(var5, var6, indexSize, indexSize);
               }

               if (indexTitle == 1) {
                  if (indexSelect == 0) {
                     var1.setColor(16777215);
                     var1.drawRect(var4, var6, indexSize, indexSize);
                  }

                  if (indexSelect == 1) {
                     var1.setColor(16777215);
                     var1.drawRect(var5, var6, indexSize, indexSize);
                  }
               }

               if (ci == null) {
                  for (int var8 = 0; var8 < 3; var8++) {
                     mFont.i.drawString(var1, TextGame.gp[var8], od, oe + ok * indexSize + 5 + var8 * 12, 0);
                  }
               } else if (ci.isUpMax()) {
                  if (!GameCanvas.j) {
                     mFont.j.drawString(var1, TextGame.gp[3], fe + ff / 2, oe + ok * indexSize + 5, 2);
                  } else {
                     mFont.j.drawString(var1, TextGame.gp[3], fe + 7, oe + ok * indexSize + 5, 0);
                  }
               } else {
                  int var19 = 0;

                  for (int var12 = 0; var12 < ca.length; var12++) {
                     if (ca[var12] != null && ca[var12].template.type == 26) {
                        var19 += cx[ca[var12].template.id];
                     }
                  }

                  int var7 = 0;
                  if (ci.isTypeClothe()) {
                     if ((var5 = var19 * 100 / cy[ci.upgrade]) > df[ci.upgrade]) {
                        var5 = df[ci.upgrade];
                     }

                     if (hy) {
                        var5 = (int)(var5 * 1.5);
                        var7 = dg[ci.upgrade];
                     }

                     if (dc[ci.upgrade] > Char.getMyChar().xu + Char.getMyChar().yen) {
                        mFont.l
                           .drawString(
                              var1,
                              TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(dc[ci.upgrade]))),
                              od,
                              oe + ok * indexSize + 5,
                              0
                           );
                     } else {
                        mFont.j
                           .drawString(
                              var1,
                              TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(dc[ci.upgrade]))),
                              od,
                              oe + ok * indexSize + 5,
                              0
                           );
                     }

                     if (var7 > Char.getMyChar().luong) {
                        mFont.l.drawString(var1, TextGame.replaceParam(TextGame.gu, String.valueOf(var7)), od, oe + ok * indexSize + 17, 0);
                     } else {
                        mFont.j.drawString(var1, TextGame.replaceParam(TextGame.gu, String.valueOf(var7)), od, oe + ok * indexSize + 17, 0);
                     }

                     mFont.j.drawString(var1, TextGame.gw + ": " + var5 + "%", od, oe + ok * indexSize + 29, 0);
                  } else if (ci.isTypeAdorn()) {
                     if ((var5 = var19 * 100 / cz[ci.upgrade]) > df[ci.upgrade]) {
                        var5 = df[ci.upgrade];
                     }

                     if (hy) {
                        var5 = (int)(var5 * 1.5);
                        var7 = dg[ci.upgrade];
                     }

                     if (dd[ci.upgrade] > Char.getMyChar().xu + Char.getMyChar().yen) {
                        mFont.l
                           .drawString(
                              var1,
                              TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(dd[ci.upgrade]))),
                              od,
                              oe + ok * indexSize + 5,
                              0
                           );
                     } else {
                        mFont.j
                           .drawString(
                              var1,
                              TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(dd[ci.upgrade]))),
                              od,
                              oe + ok * indexSize + 5,
                              0
                           );
                     }

                     if (var7 > Char.getMyChar().luong) {
                        mFont.l.drawString(var1, TextGame.replaceParam(TextGame.gu, String.valueOf(var7)), od, oe + ok * indexSize + 17, 0);
                     } else {
                        mFont.j.drawString(var1, TextGame.replaceParam(TextGame.gu, String.valueOf(var7)), od, oe + ok * indexSize + 17, 0);
                     }

                     mFont.j.drawString(var1, TextGame.gw + ": " + var5 + "%", od, oe + ok * indexSize + 29, 0);
                  } else if (ci.isTypeStack()) {
                     if ((var5 = var19 * 100 / da[ci.upgrade]) > df[ci.upgrade]) {
                        var5 = df[ci.upgrade];
                     }

                     if (hy) {
                        var5 = (int)(var5 * 1.5);
                        var7 = dg[ci.upgrade];
                     }

                     if (de[ci.upgrade] > Char.getMyChar().xu + Char.getMyChar().yen) {
                        mFont.l
                           .drawString(
                              var1,
                              TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(de[ci.upgrade]))),
                              od,
                              oe + ok * indexSize + 5,
                              0
                           );
                     } else {
                        mFont.j
                           .drawString(
                              var1,
                              TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(de[ci.upgrade]))),
                              od,
                              oe + ok * indexSize + 5,
                              0
                           );
                     }

                     if (var7 > Char.getMyChar().luong) {
                        mFont.l.drawString(var1, TextGame.replaceParam(TextGame.gu, String.valueOf(var7)), od, oe + ok * indexSize + 17, 0);
                     } else {
                        mFont.j.drawString(var1, TextGame.replaceParam(TextGame.gu, String.valueOf(var7)), od, oe + ok * indexSize + 17, 0);
                     }

                     mFont.j.drawString(var1, TextGame.gw + ": " + var5 + "%", od, oe + ok * indexSize + 29, 0);
                  }
               }

               var1.setColor(0);
               var1.fillRect(od - 1, oe - 1, oj * indexSize + 3, ok * indexSize + 3);

               for (int var20 = 0; var20 < ok; var20++) {
                  for (int var16 = 0; var16 < oj; var16++) {
                     SmallImage.drawSmallImage(var1, 154, od + var16 * indexSize + indexSize / 2, oe + var20 * indexSize + indexSize / 2, 0, 3);
                     var1.setColor(12281361);
                     var1.drawRect(od + var16 * indexSize, oe + var20 * indexSize, indexSize, indexSize);
                  }
               }

               if (indexTitle == 2) {
                  int var21 = indexSelect / oj;
                  var5 = indexSelect - var21 * oj;
                  var1.setColor(16777215);
                  var1.drawRect(od + var5 * indexSize, oe + var21 * indexSize, indexSize, indexSize);
               }

               for (int var22 = 0; var22 < ca.length; var22++) {
                  Item var9;
                  if ((var9 = ca[var22]) != null) {
                     int var18 = var22 / oj;
                     int var10 = var22 - var18 * oj;
                     if (!var9.isLock) {
                        var1.setColor(12083);
                        var1.fillRect(od + var10 * indexSize + 1, oe + var18 * indexSize + 1, indexSize - 1, indexSize - 1);
                     }

                     SmallImage.drawSmallImage(var1, var9.template.iconID, od + var10 * indexSize + indexSize / 2, oe + var18 * indexSize + indexSize / 2, 0, 3);
                  }
               }

               if (fi != null) {
                  SmallImage.drawSmallImage(var1, fi.b[fh].c, var4 + indexSize / 2 + fi.b[fh].a + 1, var6 + indexSize / 2 + 9 + fi.b[fh].b, 0, 3);
                  if (GameCanvas.w % 2 == 0 && ++fh >= fi.b.length) {
                     fh = 0;
                     fi = null;
                  }
               }
            } catch (Exception var11) {
               var11.printStackTrace();
            }
         } else {
            if (aw == 1) {
               this.paintBag(var1, TextGame.fw);
            }
         }
      }
   }

   private void paintGianHang(mGraphics var1) {
      if (cn) {
         if (aw == 0) {
            String[] var2 = TextGame.fx;
            GameScr var3 = this;

            try {
               ok = 5;
               Paint.paintFrame(fe, fd, ff, fg, var1);
               var3.paintItemFrame(var1, var2, false);
               var1.setColor(6693376);
               var1.fillRect(fe + 3, fd + 32, 168, 140);
               var1.setColor(13408563);
               var1.drawRect(fe + 3, fd + 32, 168, 140);
               int var4 = fe + 74;
               int var5 = fd + 40 + indexSize;
               mFont.i.drawString(var1, TextGame.mu, var4 + indexSize / 2, var5 - indexSize / 2 - 4, 2);
               if (ck != null) {
                  var1.setColor(6425);
                  var1.fillRect(var4 - 1, var5 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var5 + indexSize / 2, 0, 3);
                  var3.paintItem(var1, ck, var4, var5);
                  if (ck.quantity > 1) {
                     mFont.p.drawString(var1, String.valueOf(ck.quantity), var4 + indexSize, var5 + indexSize / 2 + 6, 1);
                  }

                  var1.setColor(indexTitle == 1 ? 16777215 : 12281361);
                  var1.drawRect(var4, var5, indexSize, indexSize);
               } else {
                  var1.setColor(6425);
                  var1.fillRect(var4 - 1, var5 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var5 + indexSize / 2, 0, 3);
                  var1.setColor(12281361);
                  var1.drawRect(var4, var5, indexSize, indexSize);
               }

               mFont.i.drawString(var1, TextGame.mv, var4 + indexSize / 2, var5 + 3 * indexSize / 2 + 2, 2);
               if (Char.getMyChar().xu < 5000) {
                  mFont.l.drawString(var1, TextGame.qf, var4 + indexSize / 2, fd + fg - 25, 2);
                  mFont.l.drawString(var1, TextGame.qg, var4 + indexSize / 2, fd + fg - 13, 2);
               } else {
                  mFont.i.drawString(var1, TextGame.qf, var4 + indexSize / 2, fd + fg - 25, 2);
                  mFont.i.drawString(var1, TextGame.qg, var4 + indexSize / 2, fd + fg - 13, 2);
               }

               var3.jd.a = fe + 40;
               var3.jd.b = fd + 130;
               var3.jd.paint(var1);
            } catch (Exception var6) {
               var6.printStackTrace();
            }
         } else {
            if (aw == 1) {
               this.paintBag(var1, TextGame.fx);
            }
         }
      }
   }

   private void paintChuyenHoa(mGraphics var1) {
      if (hx) {
         if (aw == 0) {
            String[] var2 = TextGame.fy;
            GameScr var3 = this;

            try {
               ok = 3;
               Paint.paintFrame(fe, fd, ff, fg, var1);
               paintTitle(var1, var2[aw], var2.length > 1);
               od = fe + 3;
               oe = fd + 34 + indexSize;
               int var4 = fe + 45;
               int var5 = fe + 100;
               int var6 = oe - indexSize - 3;
               if (ce[0] != null) {
                  var3.paintItem(var1, ce[0], var4, var6);
                  var1.setColor(12281361);
                  var1.drawRect(var4, var6, indexSize, indexSize);
                  mFont.j.drawString(var1, "(+" + ce[0].upgrade + ")", var4 - 5, var6 + indexSize / 2 - 5, 1);
               } else {
                  var1.setColor(6425);
                  var1.fillRect(var4 - 1, var6 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var6 + indexSize / 2, 0, 3);
                  var1.setColor(12281361);
                  var1.drawRect(var4, var6, indexSize, indexSize);
               }

               SmallImage.drawSmallImage(var1, 942, var4 + 43, oe - 15, 0, StaticObj.g);
               if (ce[1] != null) {
                  Item var7 = ce[1].cloneItem();
                  if (ce[0] != null && ce[0].template.type == var7.template.type && ce[1].template.level >= ce[0].template.level) {
                     var7.upgrade = ce[0].upgrade;
                  }

                  var3.paintItem(var1, var7, var5, var6);
                  var1.setColor(12281361);
                  var1.drawRect(var5, var6, indexSize, indexSize);
                  mFont.j.drawString(var1, "(+" + var7.upgrade + ")", var5 + indexSize + 10, var6 + indexSize / 2 - 5, 0);
               } else {
                  var1.setColor(6425);
                  var1.fillRect(var5 - 1, var6 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var5 + indexSize / 2, var6 + indexSize / 2, 0, 3);
                  var1.setColor(12281361);
                  var1.drawRect(var5, var6, indexSize, indexSize);
               }

               if (indexTitle == 1) {
                  if (indexSelect == 0) {
                     var1.setColor(16777215);
                     var1.drawRect(var4, var6, indexSize, indexSize);
                  }

                  if (indexSelect == 1) {
                     var1.setColor(16777215);
                     var1.drawRect(var5, var6, indexSize, indexSize);
                  }
               }

               var1.setColor(0);
               var1.fillRect(od - 1, oe - 1, oj * indexSize + 3, ok * indexSize + 3);

               for (int var9 = 0; var9 < ok; var9++) {
                  for (int var8 = 0; var8 < oj; var8++) {
                     SmallImage.drawSmallImage(var1, 154, od + var8 * indexSize + indexSize / 2, oe + var9 * indexSize + indexSize / 2, 0, 3);
                     var1.setColor(12281361);
                     var1.drawRect(od + var8 * indexSize, oe + var9 * indexSize, indexSize, indexSize);
                  }
               }

               Item var13;
               if ((var13 = ce[2]) != null) {
                  int var14 = 0 / oj;
                  var4 = 0 - var14 * oj;
                  if (!var13.isLock) {
                     var1.setColor(12083);
                     var1.fillRect(od + var4 * indexSize + 1, oe + var14 * indexSize + 1, indexSize - 1, indexSize - 1);
                  }

                  SmallImage.drawSmallImage(var1, var13.template.iconID, od + var4 * indexSize + indexSize / 2, oe + var14 * indexSize + indexSize / 2, 0, 3);
               }

               mFont.i.drawString(var1, "- " + TextGame.eq[0], od, oe + ok * indexSize + 10, 0);
               mFont.i.drawString(var1, "  " + TextGame.eq[1], od, oe + ok * indexSize + 22, 0);
               mFont.i.drawString(var1, "- " + TextGame.eq[2], od, oe + ok * indexSize + 34, 0);
               if (indexTitle == 2) {
                  int var15 = indexSelect / oj;
                  var4 = indexSelect - var15 * oj;
                  var1.setColor(16777215);
                  var1.drawRect(od + var4 * indexSize, oe + var15 * indexSize, indexSize, indexSize);
               }
            } catch (Exception var10) {
               var10.printStackTrace();
            }
         } else {
            if (aw == 1) {
               this.paintBag(var1, TextGame.fw);
            }
         }
      }
   }

   private void paintGangTayNam(mGraphics var1) {
      if (ib) {
         if (aw == 0) {
            this.paintSplit(var1, TextGame.gd);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gd);
         }
      }
   }

   private void paintGangTayNu(mGraphics var1) {
      if (ik) {
         if (aw == 0) {
            this.paintSplit(var1, TextGame.gg);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gg);
         }
      }
   }

   private void paintQuanNam(mGraphics var1) {
      if (ij) {
         if (aw == 0) {
            this.paintSplit(var1, TextGame.gh);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gh);
         }
      }
   }

   private void paintTrade(mGraphics var1) {
      if (cs) {
         if (aw == 0) {
            String[] var2 = TextGame.ge;
            GameScr var3 = this;

            try {
               Paint.paintFrame(fe, fd, ff, fg, var1);
               paintTitle(var1, var2[aw], var2.length > 1);
               od = fe + 3;
               oe = fd + 45;
               ok = 4;
               int var4 = od + 1;
               int var5 = oe - 12;
               mFont.j.drawString(var1, Char.getMyChar().cName, var4, var5, 0);
               int var6 = od;

               for (int var7 = 0; var7 < 3; var7++) {
                  if (var7 == var3.dh) {
                     mFont.h.drawString(var1, String.valueOf(var7 + 1), var6 + 2 + var7 * 20, oe + ok * (indexSize + 3) + 8, 0);
                  } else {
                     mFont.k.drawString(var1, String.valueOf(var7 + 1), var6 + 2 + var7 * 20, oe + ok * (indexSize + 3) + 8, 0);
                  }

                  if (var7 < 2) {
                     SmallImage.drawSmallImage(var1, 942, var6 + 14 + var7 * 20, oe + ok * (indexSize + 3) + 13, 0, StaticObj.g);
                  }
               }

               mFont.i.drawString(var1, NinjaUtil.numberToString(String.valueOf(var3.dj)) + " " + TextGame.ka, od, oe + ok * indexSize + 4, 0);
               if (var3.dh == 0) {
                  var1.setColor(0);
               }

               if (var3.dh == 1) {
                  var1.setColor(210986);
               }

               if (var3.dh == 2) {
                  var1.setColor(805690);
               }

               var1.fillRect(od - 1, oe - 1, indexSize * 3 + 3, (indexSize << 2) + 3);

               for (int var17 = 0; var17 < ok; var17++) {
                  for (int var12 = 0; var12 < 3; var12++) {
                     SmallImage.drawSmallImage(var1, 154, od + var12 * indexSize + indexSize / 2, oe + var17 * indexSize + indexSize / 2, 0, 3);
                     var1.setColor(12281361);
                     var1.drawRect(od + var12 * indexSize, oe + var17 * indexSize, indexSize, indexSize);
                  }
               }

               if (indexTitle == 1) {
                  int var18 = indexSelect / 3;
                  var6 = indexSelect - var18 * 3;
                  var1.setColor(16777215);
                  var1.drawRect(od + var6 * indexSize, oe + var18 * indexSize, indexSize, indexSize);
               }

               if (cc != null) {
                  for (int var19 = 0; var19 < cc.length; var19++) {
                     Item var10;
                     if ((var10 = cc[var19]) != null) {
                        int var8 = var19 / 3;
                        int var9 = var19 - var8 * 3;
                        if (!var10.isLock) {
                           var1.setColor(12083);
                           var1.fillRect(od + var9 * indexSize + 1, oe + var8 * indexSize + 1, indexSize - 1, indexSize - 1);
                        }

                        if (GameCanvas.w % 6 == 0) {
                           var10.indexFrame = (var10.indexFrame + 1) % 3;
                        }

                        if (var10.isNewitem()) {
                           var1.drawImage(GameCanvas.ay, od + var9 * indexSize + indexSize / 2, oe + var8 * indexSize + indexSize / 2, 3);
                        }

                        SmallImage.drawSmallImageNew(
                           var1, var10.template.iconID, od + var9 * indexSize + indexSize / 2, oe + var8 * indexSize + indexSize / 2, 0, 3, var10.indexFrame
                        );
                        if (var10.quantity > 1) {
                           mFont.p
                              .drawString(
                                 var1,
                                 String.valueOf(var10.quantity),
                                 od + var9 * indexSize + indexSize,
                                 oe + var8 * indexSize + indexSize - mFont.p.getHeight(),
                                 1
                              );
                        }

                        if (var10.quantity > 1) {
                           mFont.p
                              .drawString(
                                 var1,
                                 String.valueOf(var10.quantity),
                                 od + var9 * indexSize + indexSize,
                                 oe + var8 * indexSize + indexSize - mFont.p.getHeight(),
                                 1
                              );
                        }
                     }
                  }
               }

               od = fe + ff - 2 - indexSize * 3;
               ok = 4;
               mFont.j.drawString(var1, var3.ee, fe + ff - 2, oe - 12, 1);
               var6 = fe + ff - 3 - 60;

               for (int var20 = 0; var20 < 3; var20++) {
                  if (var20 == var3.di) {
                     mFont.h.drawString(var1, String.valueOf(var20 + 1), var6 + 2 + var20 * 20, oe + ok * (indexSize + 3) + 8, 0);
                  } else {
                     mFont.k.drawString(var1, String.valueOf(var20 + 1), var6 + 2 + var20 * 20, oe + ok * (indexSize + 3) + 8, 0);
                  }

                  if (var20 < 2) {
                     SmallImage.drawSmallImage(var1, 942, var6 + 14 + var20 * 20, oe + ok * (indexSize + 3) + 13, 0, StaticObj.g);
                  }
               }

               mFont.i.drawString(var1, NinjaUtil.numberToString(String.valueOf(var3.dk)) + " " + TextGame.ka, fe + ff - 2, oe + ok * indexSize + 4, 1);
               if (var3.di == 0) {
                  var1.setColor(0);
               }

               if (var3.di == 1) {
                  var1.setColor(210986);
               }

               if (var3.di == 2) {
                  var1.setColor(805690);
               }

               var1.fillRect(od - 1, oe - 1, indexSize * 3 + 3, (indexSize << 2) + 3);

               for (int var21 = 0; var21 < ok; var21++) {
                  for (int var15 = 0; var15 < 3; var15++) {
                     SmallImage.drawSmallImage(var1, 154, od + var15 * indexSize + indexSize / 2, oe + var21 * indexSize + indexSize / 2, 0, 3);
                     var1.setColor(12281361);
                     var1.drawRect(od + var15 * indexSize, oe + var21 * indexSize, indexSize, indexSize);
                  }
               }

               if (indexTitle == 2) {
                  int var22 = indexSelect / 3;
                  var6 = indexSelect - var22 * 3;
                  var1.setColor(16777215);
                  var1.drawRect(od + var6 * indexSize, oe + var22 * indexSize, indexSize, indexSize);
               }

               if (cd != null) {
                  for (int var23 = 0; var23 < cd.length; var23++) {
                     Item var27;
                     if ((var27 = cd[var23]) != null) {
                        int var25 = var23 / 3;
                        int var26 = var23 - var25 * 3;
                        if (!var27.isLock) {
                           var1.setColor(12083);
                           var1.fillRect(od + var26 * indexSize + 1, oe + var25 * indexSize + 1, indexSize - 1, indexSize - 1);
                        }

                        if (GameCanvas.w % 6 == 0) {
                           var27.indexFrame = (var27.indexFrame + 1) % 3;
                        }

                        if (var27.isNewitem()) {
                           var1.drawImage(GameCanvas.ay, od + var26 * indexSize + indexSize / 2, oe + var25 * indexSize + indexSize / 2, 3);
                        }

                        SmallImage.drawSmallImageNew(
                           var1, var27.template.iconID, od + var26 * indexSize + indexSize / 2, oe + var25 * indexSize + indexSize / 2, 0, 3, var27.indexFrame
                        );
                        if (var27.quantity > 1) {
                           mFont.p
                              .drawString(
                                 var1,
                                 String.valueOf(var27.quantity),
                                 od + var26 * indexSize + indexSize,
                                 oe + var25 * indexSize + indexSize - mFont.p.getHeight(),
                                 1
                              );
                        }

                        if (var27.quantity > 1) {
                           mFont.p
                              .drawString(
                                 var1,
                                 String.valueOf(var27.quantity),
                                 od + var26 * indexSize + indexSize,
                                 oe + var25 * indexSize + indexSize - mFont.p.getHeight(),
                                 1
                              );
                        }
                     }
                  }
               }

               int var24 = (int)(System.currentTimeMillis() / 1000L);
               if (var3.dl - var24 > 0 && var3.dh == 1 && var3.di == 1) {
                  mFont.i.drawString(var1, TextGame.z + " " + (var3.dl - var24) + " " + TextGame.ky, fe + ff / 2, fd + fg - 13, 2);
               } else if (var3.dh == 0) {
                  mFont.i.drawString(var1, TextGame.ez, fe + ff / 2, fd + fg - 13, 2);
               }
            } catch (Exception var11) {
               var11.printStackTrace();
            }
         } else {
            if (aw == 1) {
               this.paintBag(var1, TextGame.ge);
            }
         }
      }
   }

   private void paintQuanNu(mGraphics var1) {
      if (hz) {
         if (aw == 0) {
            this.paintUpPearl(var1, TextGame.fz);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.fz);
         }
      }
   }

   private void paintGiayNam(mGraphics var1) {
      if (ii) {
         if (aw == 0) {
            this.paintUpPearl(var1, TextGame.gf);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gf);
         }
      }
   }

   private void paintGiayNu(mGraphics var1) {
      if (ia) {
         if (aw == 0) {
            String[] var2 = TextGame.ga;
            GameScr var3 = this;

            try {
               resetTranslate(var1);
               var3.paintItemFrame(var1, var2, false);
               if (Char.getMyChar().arrItemBox == null) {
                  GameCanvas.paintShukiren(fe + 90, fd + 75, var1, false);
                  mFont.e.drawString(var1, TextGame.y, fe + 90, fd + 90, 2);
               } else {
                  mFont.i.drawString(var1, TextGame.eu + ": " + NinjaUtil.numberToString(String.valueOf(Char.getMyChar().bs)), fe + ff / 2, fd + fg - 18, 2);
                  var3.paintBagItem(var1, Char.getMyChar().arrItemBox);
               }
            } catch (Exception var5) {
               var5.printStackTrace();
            }
         } else {
            if (aw == 1) {
               this.paintBag(var1, TextGame.ga);
            }
         }
      }
   }

   private void paintTiemNang(mGraphics var1) {
      if (aw == 2) {
         var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.fg[aw], true);
         mFont.o.drawString(var1, TextGame.jc, fe + 10, fd + 33, 0);
         mFont.o.drawString(var1, "" + Char.getMyChar().pPoint, fe + ff - 10, fd + 33, 1);
         int var2 = (fg - 80) / 5;

         for (int var3 = 0; var3 < Char.getMyChar().potential.length; var3++) {
            var1.setColor(Paint.d);
            if (indexTitle > 0 && indexTitle - 1 == var3) {
               var1.setColor(Paint.c);
               var1.fillRect(fe + 5, fd + 52 + var3 * (var2 + 4), ff - 10, var2);
               var1.setColor(Paint.e);
            }

            var1.drawRect(fe + 5, fd + 52 + var3 * (var2 + 4), ff - 10, var2);
            mFont.e.drawString(var1, "" + Char.getMyChar().potential[var3], fe + ff - 10, fd + 52 + (var2 - 10) / 2 + var3 * (var2 + 4), 1);
            mFont.e.drawString(var1, TextGame.iv[var3], fe + 10, fd + 52 + (var2 - 10) / 2 + var3 * (var2 + 4), 0);
         }

         if (indexTitle > 0) {
            switch (Char.getMyChar().nClass.a) {
               case 0:
                  mFont.n.drawString(var1, TextGame.oe[0], fe + 10, fd + 52 + (var2 - 10) / 2 + 4 * (var2 + 4), 0);
                  return;
               case 1:
               case 3:
               case 5:
                  mFont.n.drawString(var1, TextGame.of[indexTitle - 1], fe + 10, fd + 52 + (var2 - 10) / 2 + 4 * (var2 + 4), 0);
                  return;
               case 2:
               case 4:
               case 6:
                  mFont.n.drawString(var1, TextGame.og[indexTitle - 1], fe + 10, fd + 52 + (var2 - 10) / 2 + 4 * (var2 + 4), 0);
            }
         }
      }
   }

   public static Item getItemFocus(int var0) {
      try {
         if (indexSelect < 0) {
            return null;
         }

         switch (var0) {
            case 2:
               if (bp.length > indexSelect) {
                  return bp[indexSelect];
               }

               return null;
            case 3:
               return Char.getMyChar().arrItemBag[indexSelect];
            case 4:
               return Char.getMyChar().arrItemBox[indexSelect];
            case 5:
               return currentCharViewInfo.arrItemBody[indexSelect + mj];
            case 6:
               if (bq.length > indexSelect) {
                  return bq[indexSelect];
               }

               return null;
            case 7:
               if (br.length > indexSelect) {
                  return br[indexSelect];
               }

               return null;
            case 8:
               if (bs.length > indexSelect) {
                  return bs[indexSelect];
               }

               return null;
            case 9:
               if (bt.length > indexSelect) {
                  return bt[indexSelect];
               }

               return null;
            case 10:
               return ca[indexSelect];
            case 11:
               return bz[indexSelect];
            case 12:
            case 13:
            case 30:
            case 31:
            case 33:
            case 36:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 49:
            case 50:
            case 51:
            default:
               break;
            case 14:
               if (bu.length > indexSelect) {
                  return bu[indexSelect];
               }

               return null;
            case 15:
               if (bx.length > indexSelect) {
                  return bx[indexSelect];
               }

               return null;
            case 16:
               if (bl.length > indexSelect) {
                  return bl[indexSelect];
               }

               return null;
            case 17:
               if (bm.length > indexSelect) {
                  return bm[indexSelect];
               }

               return null;
            case 18:
               if (bn.length > indexSelect) {
                  return bn[indexSelect];
               }

               return null;
            case 19:
               if (bo.length > indexSelect) {
                  return bo[indexSelect];
               }

               return null;
            case 20:
               if (bb.length > indexSelect) {
                  return bb[indexSelect];
               }

               return null;
            case 21:
               if (bc.length > indexSelect) {
                  return bc[indexSelect];
               }

               return null;
            case 22:
               if (bd.length > indexSelect) {
                  return bd[indexSelect];
               }

               return null;
            case 23:
               if (be.length > indexSelect) {
                  return be[indexSelect];
               }

               return null;
            case 24:
               if (bf.length > indexSelect) {
                  return bf[indexSelect];
               }

               return null;
            case 25:
               if (bg.length > indexSelect) {
                  return bg[indexSelect];
               }

               return null;
            case 26:
               if (bh.length > indexSelect) {
                  return bh[indexSelect];
               }

               return null;
            case 27:
               if (bi.length > indexSelect) {
                  return bi[indexSelect];
               }

               return null;
            case 28:
               if (bj.length > indexSelect) {
                  return bj[indexSelect];
               }

               return null;
            case 29:
               if (bk.length > indexSelect) {
                  return bk[indexSelect];
               }

               return null;
            case 32:
               if (by.length > indexSelect) {
                  return by[indexSelect];
               }

               return null;
            case 34:
               if (bw.length > indexSelect) {
                  return bw[indexSelect];
               }

               return null;
            case 35:
               if (bv.length > indexSelect) {
                  return bv[indexSelect];
               }

               return null;
            case 43:
               return bz[indexSelect];
            case 44:
               return cb[indexSelect];
            case 45:
               return cb[indexSelect];
            case 46:
               return cb[indexSelect];
            case 47:
               return ca[indexSelect];
            case 48:
               return cb[indexSelect];
            case 52:
               if (by.length > indexSelect) {
                  return by[indexSelect];
               }

               return null;
         }
      } catch (Exception var2) {
      }

      return null;
   }

   public static void loadImg() {
      TileMap.loadTileImage();
   }

   private static void paintTitle(mGraphics var0, String var1, boolean var2) {
      if (!fk.equals("")) {
         var1 = fk;
      }

      int var3 = i / 2;
      var0.setColor(Paint.c);
      var0.fillRoundRect(var3 - mFont.o.setColor(var1) / 2 - 12, fd + 4, mFont.o.setColor(var1) + 22, 24, 6, 6);
      if ((indexTitle == 0 || GameCanvas.g) && var2) {
         SmallImage.drawSmallImage(var0, 989, var3 - mFont.o.setColor(var1) / 2 - 15 - 7 - (GameCanvas.w % 8 <= 3 ? 2 : 0), fd + 16, 2, StaticObj.g);
         SmallImage.drawSmallImage(var0, 989, var3 + mFont.o.setColor(var1) / 2 + 15 + 5 + (GameCanvas.w % 8 <= 3 ? 2 : 0), fd + 16, 0, StaticObj.g);
      }

      if (indexTitle == 0) {
         var0.setColor(Paint.e);
      } else {
         var0.setColor(Paint.d);
      }

      var0.drawRoundRect(var3 - mFont.o.setColor(var1) / 2 - 12, fd + 4, mFont.o.setColor(var1) + 22, 24, 6, 6);
      mFont.o.drawString(var0, var1, var3, fd + 9, 2);
   }

   private void paintZone(mGraphics var1) {
      if (id) {
         resetTranslate(var1);
         this.paintItemFrame(var1, new String[]{TextGame.mc}, false);
         mFont.j.drawString(var1, TileMap.mapName, fe + ff / 2, fd + fg - 25, 2);
         if (indexSelect >= 0 && indexSelect < this.iu.length) {
            mFont.i
               .drawString(var1, TextGame.md + ": " + this.iu[indexSelect] + ", " + TextGame.me + ": " + this.iv[indexSelect], fe + ff / 2, fd + fg - 13, 2);
         }

         int var2 = indexSelect / this.it;
         int var3 = indexSelect % this.it;
         ok = this.iu.length / this.it;
         if (this.iu.length % this.it > 0) {
            ok++;
         }

         if (ok < 5) {
            ok = 5;
         }

         ba.setStyle(ok, indexSize, od, oe, oj * indexSize + 2, 5 * indexSize + 2, true, 6);
         ba.setClip(var1);
         int var4 = 0;

         for (int var5 = 0; var5 < ok; var5++) {
            for (int var6 = 0; var6 < this.it; var6++) {
               var1.setColor(12281361);
               var1.drawRect(od + var6 * indexSize, oe + var5 * indexSize, indexSize, indexSize);
               if (var4 < this.iu.length) {
                  SmallImage.drawSmallImage(var1, 154, od + var6 * indexSize + indexSize / 2, oe + var5 * indexSize + indexSize / 2, 0, 3);
                  if (this.iu[var4] >= 20) {
                     mFont.a.drawString(var1, "" + var4, od + var6 * indexSize + indexSize / 2, oe + var5 * indexSize + indexSize / 2 - 4, 2);
                  } else if (this.iu[var4] >= 15) {
                     mFont.d.drawString(var1, "" + var4, od + var6 * indexSize + indexSize / 2, oe + var5 * indexSize + indexSize / 2 - 4, 2);
                  } else {
                     mFont.e.drawString(var1, "" + var4, od + var6 * indexSize + indexSize / 2, oe + var5 * indexSize + indexSize / 2 - 4, 2);
                  }

                  var4++;
               }
            }
         }

         if (indexSelect >= 0) {
            var1.setColor(16777215);
            var1.drawRect(od + var3 * indexSize, oe + var2 * indexSize, indexSize, indexSize);
         }
      }
   }

   private static void upPearl() {
      int var0 = 0;
      int var1 = 0;
      boolean var2 = false;
      boolean var3 = false;

      for (int var4 = 0; var4 < bz.length; var4++) {
         if (bz[var4] != null) {
            var0++;
            var1 += cx[bz[var4].template.id];
            if (bz[var4].template.id == 11) {
               GameCanvas.ak.setInfo(TextGame.li, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
               GameCanvas.aj = GameCanvas.ak;
               return;
            }
         }

         if (bz[var4] != null && bz[var4].isLock) {
            var2 = true;
         }

         if (bz[var4] != null && !bz[var4].isLock) {
            var3 = true;
         }
      }

      if (var0 <= 1) {
         GameCanvas.ak.setInfo(TextGame.le, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      } else {
         int var5 = cx.length - 1;

         while (var5 >= 0 && var1 <= cx[var5]) {
            var5--;
         }

         if (var5 >= cx.length - 1) {
            var5 = cx.length - 2;
         }

         if (gp) {
            if (db[var5 + 1] > Char.getMyChar().xu) {
               GameCanvas.ak.setInfo(TextGame.lk, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
               GameCanvas.aj = GameCanvas.ak;
            } else if (var2) {
               GameCanvas.startYesNoDlg(TextGame.lj, 88813, bz, 8882, null);
            } else {
               Service.gI().crystalCollect(bz);
            }
         } else if (db[var5 + 1] > Char.getMyChar().xu + Char.getMyChar().yen) {
            GameCanvas.ak.setInfo(TextGame.lk, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
            GameCanvas.aj = GameCanvas.ak;
         } else if (var3) {
            GameCanvas.startYesNoDlg(TextGame.lj, 88814, bz, 8882, null);
         } else {
            Service.gI().crystalCollectLock(bz);
         }
      }
   }

   private static void doLuyenThach() {
      int var0 = 0;
      int var1 = 0;
      int var2 = 0;
      short var3 = 0;

      for (int var4 = 0; var4 < bz.length; var4++) {
         Item var5;
         if ((var5 = bz[var4]) != null) {
            if (var5.template.id == 455) {
               var0++;
            } else if (var5.template.id == 456) {
               var1++;
            } else if (var5.template.type == 26) {
               var2++;
               var3 = var5.template.id;
            }
         }
      }

      if (var2 > 1) {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.rl);
      } else if (var0 <= 9 && var1 <= 9 && (var3 < 10 || var0 <= 3 && var1 <= 3)) {
         if (var0 + var1 < 3) {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.rp);
         } else if ((var3 != 10 || var1 != 3) && (var3 != 11 || var0 != 3)) {
            Service.gI().luyenthach(bz);
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.rm);
         }
      } else {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.rq);
      }
   }

   public static byte getTaskMapId() {
      if (Char.getMyChar().ctaskId >= doa.length) {
         return -3;
      } else {
         byte var0;
         if (Char.getMyChar().ca == null) {
            var0 = dp[Char.getMyChar().ctaskId][0];
         } else {
            var0 = dp[Char.getMyChar().ctaskId][Char.getMyChar().ca.a + 1];
         }

         if (var0 == -1) {
            if (Char.getMyChar().nClass.a == 0 && Char.getMyChar().ctaskId == 9) {
               var0 = -2;
            } else if (Char.getMyChar().nClass.a == 0 || Char.getMyChar().nClass.a == 1 || Char.getMyChar().nClass.a == 2) {
               var0 = 1;
            } else if (Char.getMyChar().nClass.a == 3 || Char.getMyChar().nClass.a == 4) {
               var0 = 72;
            } else if (Char.getMyChar().nClass.a == 5 || Char.getMyChar().nClass.a == 6) {
               var0 = 27;
            }
         }

         return var0;
      }
   }

   public static byte getTaskNpcId() {
      try {
         if (Char.getMyChar().ctaskId >= doa.length) {
            return -3;
         } else {
            byte var0;
            if (Char.getMyChar().ca == null) {
               var0 = doa[Char.getMyChar().ctaskId][0];
            } else {
               var0 = doa[Char.getMyChar().ctaskId][Char.getMyChar().ca.a + 1];
            }

            if (var0 == -1) {
               if (Char.getMyChar().nClass.a == 0 && Char.getMyChar().ctaskId == 9) {
                  var0 = -2;
               } else if (Char.getMyChar().nClass.a == 0 || Char.getMyChar().nClass.a == 1 || Char.getMyChar().nClass.a == 2) {
                  var0 = 9;
               } else if (Char.getMyChar().nClass.a == 3 || Char.getMyChar().nClass.a == 4) {
                  var0 = 10;
               } else if (Char.getMyChar().nClass.a == 5 || Char.getMyChar().nClass.a == 6) {
                  var0 = 11;
               }
            }

            return var0;
         }
      } catch (Exception var1) {
         return -1;
      }
   }

   private void upGrade() {
      int var1 = 0;

      for (int var2 = 0; var2 < ca.length; var2++) {
         if (ca[var2] != null && ca[var2].template.type == 26) {
            var1 += cx[ca[var2].template.id];
         }
      }

      boolean var5 = false;
      boolean var3 = false;
      int var4 = 0;
      if (ci.isTypeClothe()) {
         if (dc[ci.upgrade] > Char.getMyChar().xu + Char.getMyChar().yen) {
            var5 = true;
         }

         var4 = var1 * 100 / cy[ci.upgrade];
      } else if (ci.isTypeAdorn()) {
         if (dd[ci.upgrade] > Char.getMyChar().xu + Char.getMyChar().yen) {
            var5 = true;
         }

         var4 = var1 * 100 / cz[ci.upgrade];
      } else if (ci.isTypeStack()) {
         if (de[ci.upgrade] > Char.getMyChar().xu + Char.getMyChar().yen) {
            var5 = true;
         }

         var4 = var1 * 100 / da[ci.upgrade];
      }

      if (hy && dg[ci.upgrade] > Char.getMyChar().luong) {
         var3 = true;
      }

      if (var5) {
         InfoMe.addInfo(TextGame.lm, 15, mFont.l);
      } else if (var3) {
         InfoMe.addInfo(TextGame.ll, 15, mFont.l);
      } else if (var4 > 250) {
         GameCanvas.startYesNoDlg(TextGame.ln, 88815, null, 8882, null);
      } else {
         doUpgrade();
      }
   }

   public static void doUpgrade() {
      if (!ci.isLock) {
         GameCanvas.startYesNoDlg(TextGame.lo, new Command1(TextGame.bh, 11063), new Command1(TextGame.bu, 1));
      } else {
         Service.gI().upgradeItem(ci, ca, hy);
      }
   }

   private static void split() {
      if (!ir) {
         if (il) {
            Service.gI().ngockham((byte)1, (Item)null, cj, cb);
            return;
         }

         if (ij) {
            Service.gI().tinhluyen(cj, cb);
            System.out.println(String.valueOf(vCharInMap.size()));
            return;
         }

         if (ik) {
            Service.gI().dichchuyen(cj, cb);
            return;
         }

         if (cj.upgrade == 0) {
            GameCanvas.ak.setInfo(TextGame.lp, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
            GameCanvas.aj = GameCanvas.ak;
            return;
         }

         int var0 = -1;
         int var1 = 0;

         for (int var2 = 0; var2 < Char.getMyChar().arrItemBag.length; var2++) {
            if (Char.getMyChar().arrItemBag[var2] == null) {
               var0++;
            }
         }

         for (int var3 = 0; var3 < cb.length; var3++) {
            if (cb[var3] != null) {
               var1++;
            }
         }

         if (var1 > var0) {
            GameCanvas.ak.setInfo(TextGame.lq, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
            GameCanvas.aj = GameCanvas.ak;
            return;
         }

         GameCanvas.startYesNoDlg(TextGame.lr, new Command1(TextGame.bh, 11087, cj), new Command1(TextGame.bu, 1));
      }
   }

   private void updateItemInfo(int var1, Item var2, Command1 var3, Command1 var4) {
      this.updateItemInfo(3, var2);
      if (var3 != null) {
         super.a = new Command1(var3.a, 11040);
      }
   }

   private void updateItemInfo(int var1, Item var2) {
      if (var2 != null) {
         this.gn = var2;
         os = 120;
         ot = 120;
         if (GameCanvas.g && !GameCanvas.i) {
            ot += 18;
         }

         cq = true;
         go.clear();
         av = 0;
         if (var2.expires == 0L) {
            if (ij || ik || il || ir || im || io || in) {
               Service.gI().requestItemInfo(var2.typeUI, var2.indexUI);
            }

            if (ih) {
               Service.gI().requestItemAuction(var2.itemId);
            } else if (currentCharViewInfo.idChar == Char.getMyChar().idChar) {
               Service.gI().requestItemInfo(var1, var2.indexUI);
            } else {
               Service.gI().requestItemPlayer(currentCharViewInfo.idChar, var2.indexUI);
            }
         }

         if (var1 == 5) {
            Char.getMyChar().updateKickOption();
         }

         if (!GameCanvas.j || !isPaintUI() && !cr) {
            super.b = this.ow;
            super.c = null;
            super.a = null;
         }

         GameCanvas.clearKeyHold();
         GameCanvas.clearKeyPressed();
      }
   }

   public final void showAlert(String var1, String var2, boolean var3) {
      InfoDlg.hide();
      co = true;
      this.ja = true;
      av = 0;
      setPopupSize(175, 200);
      if (var3) {
         fg -= 60;
      }

      super.c = new Command1(TextGame.ah, 3);
      super.a = super.b = null;
      this.jc = var1;
      this.jb = mFont.g.splitFontVector(var2, ff - 30);
   }

   public final void doCloseAlert() {
      co = false;
      this.jc = null;
      this.jb = null;
      super.b = null;
      this.resetButton();
   }

   public final void scrollDownAlert() {
      gm = this.jb.size();
      ba.setStyle(gm, 12, fe, oe + 12, ff, fg - 42 - (this.jc != null ? 10 : 0), true, 1);
      av = this.jb.size() - 1;
      ba.moveTo(av * ba.h);
   }

   private void paintAlert(mGraphics var1) {
      if (this.jb != null && co) {
         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         if (this.jc != null) {
            paintTitle(var1, this.jc, cu);
         }

         od = fe + 15;
         oe = fd + 15;
         if (this.jc != null) {
            oe += 10;
         }

         gm = this.jb.size();
         ba.setStyle(gm, 12, fe, oe + 12, ff, fg - 42 - (this.jc != null ? 10 : 0), true, 1);
         ba.setClip(var1);
         this.ol = oe;
         mFont var2 = mFont.i;

         String var3;
         for (int var4 = 0; var4 < this.jb.size() && (var3 = (String)this.jb.elementAt(var4)) != null && this.jb != null && var2 != null; var4++) {
            if (var3.startsWith("c")) {
               if (var3.startsWith("c0")) {
                  var3 = var3.substring(2);
                  var2 = mFont.i;
               } else if (var3.startsWith("c1")) {
                  var3 = var3.substring(2);
                  var2 = mFont.d;
               } else if (var3.startsWith("c2")) {
                  var3 = var3.substring(2);
                  var2 = mFont.e;
               } else if (var3.startsWith("c3")) {
                  var3 = var3.substring(2);
                  var2 = mFont.j;
               } else if (var3.startsWith("c4")) {
                  var3 = var3.substring(2);
                  var2 = mFont.a;
               } else if (var3.startsWith("c5")) {
                  var3 = var3.substring(2);
                  var2 = mFont.l;
               } else if (var3.startsWith("c6")) {
                  var3 = var3.substring(2);
                  var2 = mFont.k;
               } else if (var3.startsWith("c7")) {
                  var3 = var3.substring(2);
                  var2 = mFont.b;
               } else if (var3.startsWith("c8")) {
                  var3 = var3.substring(2);
                  var2 = mFont.m;
               } else if (var3.startsWith("c9")) {
                  var3 = var3.substring(2);
                  var2 = mFont.n;
               }
            }

            var2.drawString(var1, var3, od + 5, this.ol += 12, 0);
         }

         if (av >= 0) {
            SmallImage.drawSmallImage(var1, 942, od - 5, oe + 12 + 1 + av * 12, 0, StaticObj.b);
         }
      }
   }

   private void paintFindTeam(mGraphics var1) {
      if (gx) {
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.ie, false);
         od = fe + 5;
         oe = fd + 40;
         if (vPtMap.size() == 0) {
            mFont.i.drawString(var1, TextGame.np, fe + ff / 2, fd + 40, 2);
         } else {
            var1.setColor(6425);
            var1.fillRect(od - 2, oe - 2, ff - 6, indexSize * 5 + 8);
            resetTranslate(var1);
            ba.setStyle(vPtMap.size(), indexSize, od, oe, ff - 3, indexSize * 5 + 4, true, 1);
            ba.setClip(var1, od, oe, ff - 3, indexSize * 5 + 6);
            gm = vPtMap.size();

            for (int var2 = 0; var2 < vPtMap.size(); var2++) {
               Party var3 = (Party)vPtMap.elementAt(var2);
               if (av == var2) {
                  var1.setColor(Paint.b);
                  var1.fillRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(16777215);
                  var1.drawRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
               } else {
                  var1.setColor(Paint.a);
                  var1.fillRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(13932896);
                  var1.drawRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
               }

               SmallImage.drawSmallImage(var1, 647, od + 12, oe + var2 * indexSize + indexSize / 2, 0, 3);
               mFont.i
                  .drawString(var1, var3.d + " - " + TextGame.dv + ": " + var3.b + " (" + var3.g + ")", od + 22, oe + var2 * indexSize + indexSize / 2 - 6, 0);
            }
         }

         paintNumCount(var1);
      }
   }

   private void paintTeam(mGraphics var1) {
      if (gw) {
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.id, false);
         od = fe + 5;
         oe = fd + 40;
         if (vParty.size() == 0) {
            mFont.i.drawString(var1, TextGame.nn, fe + ff / 2, fd + 40, 2);
         } else {
            var1.setColor(6425);
            var1.fillRect(od - 2, oe - 2, ff - 6, indexSize * 5 + 8);
            resetTranslate(var1);
            ba.setStyle(vParty.size(), indexSize, od, oe, ff - 3, indexSize * 5 + 4, true, 1);
            ba.setClip(var1, od, oe, ff - 3, indexSize * 5 + 6);
            gm = vParty.size();

            for (int var2 = 0; var2 < vParty.size(); var2++) {
               Party var3 = (Party)vParty.elementAt(var2);
               if (av == var2) {
                  var1.setColor(Paint.b);
                  var1.fillRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(16777215);
                  var1.drawRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
               } else {
                  var1.setColor(Paint.a);
                  var1.fillRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(13932896);
                  var1.drawRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
               }

               SmallImage.drawSmallImage(var1, var3.c, od + 12, oe + var2 * indexSize + indexSize / 2, 0, 3);
               if (var3.f == null) {
                  mFont.n.drawString(var1, var3.d, od + 22, oe + var2 * indexSize + indexSize / 2 - 6, 0);
               } else if (var2 == 0) {
                  mFont.j.drawString(var1, var3.d + " - " + TextGame.dv + ": " + var3.f.cLevel, od + 22, oe + var2 * indexSize + indexSize / 2 - 6, 0);
               } else {
                  mFont.i.drawString(var1, var3.d + " - " + TextGame.dv + ": " + var3.f.cLevel, od + 22, oe + var2 * indexSize + indexSize / 2 - 6, 0);
               }
            }
         }

         paintNumCount(var1);
      }
   }

   private void PaintAuctionBuy(mGraphics var1) {
      if (ih) {
         int var2 = ff;
         if (GameCanvas.j) {
            var2 = ff / 2 + 20;
         }

         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.qn[aw], GameCanvas.g ? true : indexTitle == 0);
         var1.setColor(6425);
         var1.fillRect(od - 2, oe - 2, var2 - 6, indexSize * 5 + 4);
         if (cf == null) {
            GameCanvas.paintShukiren(fe + 90, fd + 75, var1, false);
            mFont.e.drawString(var1, TextGame.y, fe + 90, fd + 90, 2);
            return;
         }

         ItemStands[] var3 = cf;
         od = fe + 5;
         oe = fd + 33;
         if (var3.length > 0) {
            gm = var3.length;
            resetTranslate(var1);
            ba.setStyle(gm, indexSize, od, oe, var2 - 3, indexSize * 5, true, 1);
            ba.setClip(var1, od, oe, var2 - 3, indexSize * 5 + 2);

            for (int var4 = 0; var4 < var3.length; var4++) {
               ItemStands var5;
               if ((var5 = var3[var4]) != null && var5.a != null && var5.a.template != null) {
                  int var6 = (int)(System.currentTimeMillis() / 1000L);
                  if (var4 * indexSize >= ba.b - indexSize && var4 * indexSize < ba.b + indexSize * 5 + 4) {
                     if (indexSelect == var4) {
                        var1.setColor(Paint.b);
                        var1.fillRect(od + 2, oe + indexSelect * indexSize + 2, var2 - 15, indexSize - 4);
                        var1.setColor(16777215);
                        var1.drawRect(od + 2, oe + indexSelect * indexSize + 2, var2 - 15, indexSize - 4);
                     } else {
                        var1.setColor(Paint.a);
                        var1.fillRect(od + 2, oe + var4 * indexSize + 2, var2 - 15, indexSize - 4);
                        var1.setColor(13932896);
                        var1.drawRect(od + 2, oe + var4 * indexSize + 2, var2 - 15, indexSize - 4);
                     }

                     var1.setColor(0);
                     var1.fillRect(od + 4, oe + var4 * indexSize + 4, indexSize - 1, indexSize - 8);
                     var1.setColor(indexSelect == var4 ? 16777215 : 12281361);
                     var1.drawRect(od + 4, oe + var4 * indexSize + 4, indexSize - 1, indexSize - 8);
                     if (GameCanvas.w % 6 == 0) {
                        var5.a.indexFrame = (var5.a.indexFrame + 1) % 3;
                     }

                     var1.setColor(11403519);
                     if (var5.a.isNewitem()) {
                        var1.drawRect(od + 5, oe + var4 * indexSize + 5, indexSize - 3, indexSize - 10);
                     }

                     SmallImage.drawSmallImageNew(
                        var1, var5.a.template.iconID, od + indexSize / 2, oe + var4 * indexSize + indexSize / 2, 0, 3, var5.a.indexFrame
                     );
                     if (var5.a.quantity > 1) {
                        mFont.p.drawString(var1, String.valueOf(var5.a.quantity), od + indexSize, oe + var4 * indexSize + indexSize / 2 + 2, 1);
                     }

                     var6 = var5.c - (var6 - var5.d);
                     mFont.i
                        .drawString(var1, TextGame.qj + ": " + var5.e, od + indexSize + 7, oe + var4 * indexSize + indexSize / 2 - mFont.p.getHeight() - 2, 0);
                     mFont.i
                        .drawString(
                           var1,
                           TextGame.br + ": " + NinjaUtil.numberToString(String.valueOf(var5.b)) + " " + TextGame.ka,
                           od + indexSize + 7,
                           oe + var4 * indexSize + indexSize / 2 - mFont.p.getHeight() + 9,
                           0
                        );
                     if (var6 < 60) {
                        mFont.m.drawString(var1, TextGame.ql, od + var2 - 30, oe + var4 * indexSize + indexSize / 2 - mFont.p.getHeight() - 2, 2);
                        mFont.m.drawString(var1, TextGame.qm, od + var2 - 30, oe + var4 * indexSize + indexSize / 2 - mFont.p.getHeight() + 9, 2);
                     } else {
                        mFont.n.drawString(var1, TextGame.qk, od + var2 - 30, oe + var4 * indexSize + indexSize / 2 - mFont.p.getHeight() - 2, 2);
                        mFont.n.drawString(var1, NinjaUtil.getTime(var6), od + var2 - 30, oe + var4 * indexSize + indexSize / 2 - mFont.p.getHeight() + 9, 2);
                     }
                  }
               }
            }
         } else {
            gm = var3.length;
            mFont.i.drawString(var1, TextGame.no, fe + var2 / 2, fd + 40, 2);
         }

         paintNumCount(var1);
      }
   }

   private void paintFriend(mGraphics var1) {
      if (cp || gz) {
         String var2 = cp ? TextGame.ig[0] : TextGame.ig[1];
         MyVector var3 = cp ? vFriend : vEnemies;
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, var2, false);
         if (var3.size() <= 0) {
            mFont.i.drawString(var1, cp ? TextGame.ih : TextGame.iw, fe + ff / 2, fd + 40, 2);
         } else {
            od = fe + 5;
            oe = fd + 40;
            var1.setColor(6425);
            var1.fillRect(od - 2, oe - 2, ff - 6, indexSize * 5 + 8);
            resetTranslate(var1);
            ba.setStyle(var3.size(), indexSize, od, oe, ff - 3, indexSize * 5 + 4, true, 1);
            ba.setClip(var1, od, oe, ff - 3, indexSize * 5 + 6);
            gm = var3.size();
            int var4 = 0;

            for (int var5 = 0; var5 < var3.size(); var5++) {
               Friend var6 = (Friend)var3.elementAt(var5);
               if (!gr || var6.b == 3) {
                  mFont var7 = mFont.k;
                  if (var6.b == 1 || var6.b == 2) {
                     var7 = mFont.n;
                  } else if (var6.b == 3) {
                     var7 = mFont.i;
                  } else if (var6.b == 4) {
                     var7 = mFont.l;
                  }

                  if (var5 * indexSize >= ba.b - indexSize && var5 * indexSize < ba.b + indexSize * 5 + 8) {
                     if (av == var5) {
                        var1.setColor(Paint.b);
                        var1.fillRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
                        var1.setColor(16777215);
                        var1.drawRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
                     } else {
                        var1.setColor(Paint.a);
                        var1.fillRect(od + 2, oe + var5 * indexSize + 2, ff - 15, indexSize - 4);
                        var1.setColor(13932896);
                        var1.drawRect(od + 2, oe + var5 * indexSize + 2, ff - 15, indexSize - 4);
                     }

                     if (var6.b == 4) {
                        if (GameCanvas.w % 10 > 7) {
                           var7.drawString(var1, var6.a, od + 8, oe + var5 * indexSize + indexSize / 2 - 6, 0);
                        } else {
                           mFont.j.drawString(var1, var6.a, od + 8, oe + var5 * indexSize + indexSize / 2 - 6, 0);
                        }

                        mFont.m.drawString(var1, TextGame.ii, od + ff - 15, oe + var5 * indexSize + indexSize / 2 - 6, 1);
                     } else {
                        var7.drawString(var1, var6.a, od + 8, oe + var5 * indexSize + indexSize / 2 - 6, 0);
                     }
                  }

                  var4++;
               }
            }

            gm = var4;
            ba.setStyle(var4, indexSize, od, oe, ff - 3, indexSize * 5 + 4, true, 1);
         }

         paintNumCount(var1);
      }
   }

   private void paintTask(mGraphics var1) {
      if (gv) {
         gm = 0;
         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.hw[aw], false);
         od = fe + 10;
         oe = fd + 32;
         if (aw == 0) {
            boolean var16 = false;
            ba.setStyle(gm, 12, fe, fd + 32, ff, fg - 40, true, 1);
            ba.setClip(var1);
            if (Char.getMyChar().ca != null) {
               for (int var17 = 0; var17 < Char.getMyChar().ca.c.length; var17++) {
                  mFont.e.drawString(var1, Char.getMyChar().ca.c[var17], od, this.ol = oe, 0);
                  gm++;
               }

               int var18 = 0;
               Object var10 = null;

               for (int var19 = 0; var19 < Char.getMyChar().ca.e.length; var19++) {
                  if (Char.getMyChar().ca.e[var19] != null) {
                     var18 = var19;
                     var10 = "- " + Char.getMyChar().ca.e[var19];
                     if (Char.getMyChar().ca.b[var19] != -1) {
                        if (Char.getMyChar().ca.a == var19) {
                           var10 = var10 + " " + Char.getMyChar().ca.f + "/" + Char.getMyChar().ca.b[var19];
                           if (Char.getMyChar().ca.f == Char.getMyChar().ca.b[var19]) {
                              mFont.i.drawString(var1, (String)var10, od + 5, this.ol += 12, 0);
                           } else {
                              mFont var22 = mFont.k;
                              if (!var16) {
                                 var16 = true;
                                 var22 = mFont.j;
                              }

                              var22.drawString(var1, (String)var10, od + 5, this.ol += 12, 0);
                           }
                        } else if (Char.getMyChar().ca.a > var19) {
                           var10 = var10 + " " + Char.getMyChar().ca.b[var19] + "/" + Char.getMyChar().ca.b[var19];
                           mFont.i.drawString(var1, (String)var10, od + 5, this.ol += 12, 0);
                        } else {
                           var10 = var10 + " 0/" + Char.getMyChar().ca.b[var19];
                           mFont var23 = mFont.k;
                           if (!var16) {
                              var16 = true;
                              var23 = mFont.j;
                           }

                           var23.drawString(var1, (String)var10, od + 5, this.ol += 12, 0);
                        }
                     } else if (Char.getMyChar().ca.a > var19) {
                        mFont.i.drawString(var1, (String)var10, od + 5, this.ol += 12, 0);
                     } else {
                        mFont var24 = mFont.k;
                        if (!var16) {
                           var16 = true;
                           var24 = mFont.j;
                        }

                        var24.drawString(var1, (String)var10, od + 5, this.ol += 12, 0);
                     }

                     gm++;
                  } else if (Char.getMyChar().ca.a <= var19) {
                     var10 = "- " + Char.getMyChar().ca.e[var18];
                     mFont var25 = mFont.k;
                     if (!var16) {
                        var16 = true;
                        var25 = mFont.j;
                     }

                     var25.drawString(var1, (String)var10, od + 5, this.ol, 0);
                  }
               }

               this.ol += 5;

               for (int var20 = 0; var20 < Char.getMyChar().ca.d.length; var20++) {
                  mFont.i.drawString(var1, Char.getMyChar().ca.d[var20], od, this.ol += 12, 0);
                  gm++;
               }
            } else {
               byte var5 = getTaskMapId();
               byte var6 = getTaskNpcId();
               Object var7 = null;
               if (var5 == -3 || var6 == -3) {
                  var7 = TextGame.nd[3];
               } else if (Char.getMyChar().ca == null && Char.getMyChar().ctaskId == 9 && Char.getMyChar().nClass.a == 0) {
                  var7 = TextGame.nf;
               } else {
                  if (var6 < 0 || var5 < 0) {
                     return;
                  }

                  var7 = TextGame.nd[0] + Npc.arrNpcTemplate[var6].name + TextGame.nd[1] + TileMap.u[var5] + TextGame.nd[2];
               }

               String[] var8 = mFont.i.splitStrInLine((String)var7, 150);

               for (int var9 = 0; var9 < var8.length; var9++) {
                  if (var9 == 0) {
                     mFont.i.drawString(var1, var8[var9], od + 5, this.ol = oe, 0);
                  } else {
                     mFont.i.drawString(var1, var8[var9], od + 5, this.ol += 12, 0);
                  }

                  gm++;
               }
            }

            if (indexTitle == 1 && av >= 0 && gm > 0) {
               SmallImage.drawSmallImage(var1, 942, od - 8, oe + 2 + av * 12, 0, StaticObj.b);
            }

            ba.setStyle(gm, 12, fe, fd + 32, ff, fg - 44, true, 1);
            return;
         }

         if (aw == 1) {
            this.ol = oe - 12;
            ba.setStyle(Char.getMyChar().dw.size(), 12, fe, fd + 32, ff, fg - 44, true, 1);
            ba.setClip(var1);
            gm = 0;

            for (int var2 = 0; var2 < Char.getMyChar().dw.size(); var2++) {
               TaskOrder var4 = (TaskOrder)Char.getMyChar().dw.elementAt(var2);
               mFont.e.drawString(var1, var4.d, od + 5, this.ol += 12, 0);
               String var3 = "";
               if (var4.a == 0 || var4.a == 3) {
                  var3 = TextGame.hc + " " + Mob.b[var4.f].g;
               } else if (var4.a == 1) {
                  var3 = TextGame.hd + " " + Mob.b[var4.f].g;
               } else if (var4.a == 2) {
                  var3 = TextGame.qp;
               } else if (var4.a == 4) {
                  var3 = TextGame.he + " " + Mob.b[var4.f].g;
               } else if (var4.a == 5) {
                  var3 = TextGame.hf + " " + Mob.b[var4.f].g;
               } else if (var4.a == 6) {
                  var3 = TextGame.hg;
               }

               if (var4.a == 6) {
                  if (var4.b == var4.c) {
                     mFont.i.drawString(var1, var3, od + 5, this.ol += 12, 0);
                  } else {
                     mFont.j.drawString(var1, var3, od + 5, this.ol += 12, 0);
                  }
               } else if (var4.b == var4.c) {
                  mFont.i.drawString(var1, var3 + " " + var4.b + "/" + var4.c, od + 5, this.ol += 12, 0);
               } else {
                  mFont.j.drawString(var1, var3 + " " + var4.b + "/" + var4.c, od + 5, this.ol += 12, 0);
               }

               gm += 3;
               os = ff - 25;
               this.paintMultiLine(var1, mFont.i, var4.e, od + 5, this.ol += 12, 0);
               this.ol += 12;
            }

            if (this.em > 0) {
               mFont.i.drawString(var1, TextGame.e, od + 5, this.ol += 12, 0);
               switch (this.em) {
                  case 1:
                     mFont.i.drawString(var1, TextGame.f, od + 5, this.ol += 12, 0);
                     break;
                  case 2:
                     mFont.i.drawString(var1, TextGame.g, od + 5, this.ol += 12, 0);
                     break;
                  case 3:
                     mFont.i.drawString(var1, TextGame.h, od + 5, this.ol += 12, 0);
                     break;
                  case 4:
                     mFont.i.drawString(var1, TextGame.i, od + 5, this.ol += 12, 0);
                     break;
                  case 5:
                     mFont.i.drawString(var1, TextGame.j, od + 5, this.ol += 12, 0);
                     break;
                  case 6:
                     mFont.i.drawString(var1, TextGame.k, od + 5, this.ol += 12, 0);
                     break;
                  case 7:
                     mFont.i.drawString(var1, TextGame.l, od + 5, this.ol += 12, 0);
                     break;
                  case 8:
                     mFont.i.drawString(var1, TextGame.m, od + 5, this.ol += 12, 0);
               }
            }

            if (indexTitle == 1 && av >= 0 && gm > 0) {
               SmallImage.drawSmallImage(var1, 942, od - 8, oe + 2 + av * 12, 0, StaticObj.b);
            }

            gm++;
            ba.setStyle(gm, 12, fe, fd + 32, ff, fg - 44, true, 1);
         }
      }
   }

   private static String[] splitMultiLine(mFont var0, String var1) {
      return var0.splitStrInLine(var1, ff - 20);
   }

   private void paintMultiLine(mGraphics var1, mFont var2, String[] var3, int var4, int var5, int var6) {
      var6 = var5;

      for (int var7 = 0; var7 < var3.length; var7++) {
         String var8;
         if ((var8 = var3[var7]).startsWith("c")) {
            if (var8.startsWith("c0")) {
               var8 = var8.substring(2);
               var2 = mFont.i;
            } else if (var8.startsWith("c1")) {
               var8 = var8.substring(2);
               var2 = mFont.j;
            } else if (var8.startsWith("c2")) {
               var8 = var8.substring(2);
               var2 = mFont.n;
            }
         }

         if (var7 == 0) {
            var2.drawString(var1, var8, var4, var5, 0);
         } else {
            if (var7 * ba.h + var6 >= ba.b - 12 && var7 * ba.h < ba.b + fg - 44) {
               var5 += 12;
               var2.drawString(var1, var8, var4, var5, 0);
            } else {
               var5 += 12;
            }

            this.ol += 12;
            gm++;
         }
      }
   }

   private void paintMultiLine(mGraphics var1, mFont var2, String var3, int var4, int var5, int var6) {
      try {
         int var7 = GameCanvas.g && GameCanvas.aa >= 320 ? 20 : 10;
         int var8 = var5;
         String[] var9 = var2.splitStrInLine(var3, os - var7);

         for (int var12 = 0; var12 < var9.length; var12++) {
            if (var12 == 0) {
               var2.drawString(var1, var9[var12], var4, var5, var6);
            } else {
               if (var12 * ba.h + var8 >= ba.b - 12 && var12 * ba.h < ba.b + fg - 44) {
                  String var10 = var9[var12];
                  var5 += 12;
                  var2.drawString(var1, var10, var4, var5, var6);
                  this.ol += 12;
               } else {
                  var5 += 12;
               }

               gm++;
            }
         }
      } catch (Exception var11) {
         System.out.println("loi  " + var11.toString());
      }
   }

   private void paintMultiLine(mGraphics var1, mFont var2, String var3, int var4, int var5, int var6, int var7) {
      var6 = var5;
      String[] var8 = var2.splitStrInLine(var3, var7);

      for (int var11 = 0; var11 < var8.length; var11++) {
         if (var11 == 0) {
            var2.drawString(var1, var8[var11], var4, var5, 0);
         } else {
            if (var11 * ba.h + var6 >= ba.b - 12 && var11 * ba.h < ba.b + fg - 44) {
               String var9 = var8[var11];
               var5 += 12;
               var2.drawString(var1, var9, var4, var5, 0);
               this.ol += 12;
            } else {
               var5 += 12;
            }

            gm++;
         }
      }
   }

   private void paintItemInfo(mGraphics var1) {
      if (GameCanvas.j && !isSmallUI() && (isOpenUI() || isPaintPopup() || isPaintUI())) {
         setInfoFrameForLargeScreen();
         paintInforFrame(var1);
         resetTranslate(var1);
         this.paintMultiLine(var1, mFont.i, TextGame.dq, oq + os / 2, or + ot / 2 - 20, 2);
      }

      if (cq && this.gn != null && this.gn.template != null) {
         Item var2 = this.gn;
         if (gq && !this.gn.isUpMax() && aw == 0) {
            var2 = this.gn.viewNext(this.gn.upgrade + 1);
         }

         if (hx
            && aw == 0
            && indexTitle == 1
            && var2.isTypeBody()
            && var2.upgrade == 0
            && ce[0] != null
            && ce[0].template.type == ce[1].template.type
            && ce[1].template.level >= ce[0].template.level) {
            var2 = this.gn.viewNext(ce[0].upgrade);
         }

         resetTranslate(var1);
         if (var2.expires != 0L && var2.options != null && var2.options.size() > 0) {
            for (int var4 = 0; var4 < var2.options.size(); var4++) {
               int var3;
               if ((var3 = ((ItemOption)var2.options.elementAt(var4)).getOptionString().length() * 5) > os && !GameCanvas.j) {
                  os = var3;
               }
            }
         }

         int var13;
         if ((var13 = mFont.e.setColor(var2.template.name) + 10) > os && !GameCanvas.j) {
            os = var13;
         }

         if (os > GameCanvas.aa - 4) {
            os = GameCanvas.aa - 4;
         }

         if (ot > GameCanvas.ab - 4) {
            os = GameCanvas.ab - 4;
         }

         oq = i / 2 - os / 2;
         or = j / 2 - ot / 2;
         setInfoFrameForLargeScreen();
         if (oq < 2) {
            oq = 2;
         }

         if (or < 2) {
            or = 2;
         }

         paintInforFrame(var1);
         if (!ie || aw != 0) {
            go.setClip(var1, oq, or + 2, os, ot - 2);
            gm = 3;
            this.ol = or + 3;
            mFont var5 = mFont.e;
            if (var2.isTypeNgocKham()) {
               if (var2.sys >= 1 && var2.sys < 4) {
                  var5 = mFont.b;
               } else if (var2.sys >= 4 && var2.sys < 8) {
                  var5 = mFont.f;
               } else if (var2.sys >= 8 && var2.sys < 12) {
                  var5 = mFont.d;
               } else if (var2.sys >= 12 && var2.sys < 15) {
                  var5 = mFont.c;
               } else if (var2.sys >= 15) {
                  var5 = mFont.a;
               }
            } else if (var2.upgrade >= 1 && var2.upgrade < 4) {
               var5 = mFont.b;
            } else if (var2.upgrade >= 4 && var2.upgrade < 8) {
               var5 = mFont.f;
            } else if (var2.upgrade >= 8 && var2.upgrade < 12) {
               var5 = mFont.d;
            } else if (var2.upgrade >= 12 && var2.upgrade < 15) {
               var5 = mFont.c;
            } else if (var2.upgrade >= 15) {
               var5 = mFont.a;
            }

            if (var2.img != null) {
               var1.drawRegion(var2.img, 0, 0, mGraphics.getImageWidth(var2.img), mGraphics.getImageHeight(var2.img), 0, oq + os / 2, this.ol + ot - 10, 33);
            }

            if (var2.isTypeNgocKham()) {
               this.paintMultiLine(var1, var5, var2.template.name + " + " + (var2.sys + 1), oq + 8, this.ol, 0);
            } else {
               this.paintMultiLine(var1, var5, var2.template.name + (var2.upgrade > 0 ? " +" + var2.upgrade : ""), oq + 8, this.ol, 0);
            }

            this.ol += 12;
            this.paintMultiLine(var1, mFont.e, "indexUI: " + var2.indexUI + " - ID: [" + var2.template.id + "]", oq + 8, this.ol, 0);
            if (!var2.isTypeBody()) {
               if (var2.isTypeNgocKham()) {
                  this.ol += 12;
                  int var26 = var2.sys + 1;

                  for (int var25 = 0; var25 < var26; var25++) {
                     SmallImage.drawSmallImage(var1, 633, oq + 12 + var25 * 10, this.ol + 5, 0, StaticObj.g);
                  }
               }
            } else {
               this.ol += 12;
               gm++;
               if (gt && GameCanvas.w % 5 == 0) {
                  gt = !gt;
               } else if (!gt && GameCanvas.w % 5 == 0) {
                  gt = !gt;
               }

               int var6 = var2.upgrade / 2 + 1;
               if (var2.upgrade == 0) {
                  for (int var24 = 0; var24 < var6; var24++) {
                     SmallImage.drawSmallImage(var1, 633, oq + 12 + var24 * 10, this.ol + 5, 0, StaticObj.g);
                  }
               } else if (var2.upgrade >= 1 && var2.upgrade < 4) {
                  for (int var23 = 0; var23 < var6; var23++) {
                     SmallImage.drawSmallImage(var1, 625, oq + 12 + var23 * 10, this.ol + 5, 0, StaticObj.g);
                  }

                  if (var2.upgrade == 3) {
                     SmallImage.drawSmallImage(var1, 635, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                  }
               } else if (var2.upgrade >= 4 && var2.upgrade < 8) {
                  for (int var22 = 0; var22 < var6; var22++) {
                     SmallImage.drawSmallImage(var1, 626, oq + 12 + var22 * 10, this.ol + 5, 0, StaticObj.g);
                  }

                  if (var2.upgrade % 2 != 0) {
                     SmallImage.drawSmallImage(var1, 636, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                  }
               } else if (var2.upgrade >= 8 && var2.upgrade < 12) {
                  for (int var21 = 0; var21 < var6; var21++) {
                     if (gt) {
                        SmallImage.drawSmallImage(var1, 627, oq + 12 + var21 * 10, this.ol + 5, 0, StaticObj.g);
                     } else {
                        SmallImage.drawSmallImage(var1, 628, oq + 12 + var21 * 10, this.ol + 5, 0, StaticObj.g);
                     }
                  }

                  if (var2.upgrade % 2 != 0) {
                     if (gt) {
                        SmallImage.drawSmallImage(var1, 637, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                     } else {
                        SmallImage.drawSmallImage(var1, 638, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                     }
                  }
               } else if (var2.upgrade >= 12 && var2.upgrade < 15) {
                  for (int var20 = 0; var20 < var6; var20++) {
                     if (gt) {
                        SmallImage.drawSmallImage(var1, 629, oq + 12 + var20 * 10, this.ol + 5, 0, StaticObj.g);
                     } else {
                        SmallImage.drawSmallImage(var1, 630, oq + 12 + var20 * 10, this.ol + 5, 0, StaticObj.g);
                     }
                  }

                  if (var2.upgrade % 2 != 0) {
                     if (gt) {
                        SmallImage.drawSmallImage(var1, 639, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                     } else {
                        SmallImage.drawSmallImage(var1, 640, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                     }
                  }
               } else {
                  for (int var19 = 0; var19 < var6; var19++) {
                     if (gt) {
                        SmallImage.drawSmallImage(var1, 631, oq + 12 + var19 * 10, this.ol + 5, 0, StaticObj.g);
                     } else {
                        SmallImage.drawSmallImage(var1, 632, oq + 12 + var19 * 10, this.ol + 5, 0, StaticObj.g);
                     }
                  }

                  if (var2.upgrade % 2 != 0) {
                     if (gt) {
                        SmallImage.drawSmallImage(var1, 641, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                     } else {
                        SmallImage.drawSmallImage(var1, 642, oq + 12 + var6 * 10, this.ol + 5, 0, StaticObj.g);
                     }
                  }
               }
            }

            mFont.i.drawString(var1, var2.isLock ? TextGame.hb : TextGame.hh, oq + 8, this.ol += 12, 0);
            String var7;
            if ((var2.isTypeBody() || var2.isTypeNgocKham())
               && (
                     var7 = var2.template.type == 12
                        ? TextGame.en
                        : (var2.template.level >= 10 && var2.template.type < 10 ? (var2.upgrade == 0 ? TextGame.el : null) : TextGame.em)
                  )
                  != null) {
               this.paintMultiLine(var1, mFont.i, var7, oq + 8, this.ol += 12, 0);
               gm++;
            }

            if (var2.template.gender == 0 || var2.template.gender == 1) {
               if (var2.template.gender == Char.getMyChar().cgender) {
                  mFont.i.drawString(var1, TextGame.mb[var2.template.gender], oq + 8, this.ol += 12, 0);
                  gm++;
               } else {
                  mFont.l.drawString(var1, TextGame.mb[var2.template.gender], oq + 8, this.ol += 12, 0);
                  gm++;
               }
            }

            if (Char.getMyChar().cLevel != -1) {
               if (Char.getMyChar().cLevel >= var2.template.level) {
                  this.paintMultiLine(var1, mFont.i, TextGame.hu + " " + var2.template.level, oq + 8, this.ol += 12, 0);
               } else {
                  this.paintMultiLine(var1, mFont.l, TextGame.hu + " " + var2.template.level, oq + 8, this.ol += 12, 0);
               }
            }

            if ((var2.template.id < 40 || var2.template.id > 48)
               && var2.template.id != 311
               && var2.template.id != 375
               && var2.template.id != 397
               && var2.template.id != 552
               && var2.template.id != 558) {
               if ((var2.template.id < 49 || var2.template.id > 57)
                  && var2.template.id != 312
                  && var2.template.id != 376
                  && var2.template.id != 398
                  && var2.template.id != 553
                  && var2.template.id != 559) {
                  if ((var2.template.id < 58 || var2.template.id > 66)
                     && var2.template.id != 313
                     && var2.template.id != 377
                     && var2.template.id != 399
                     && var2.template.id != 554
                     && var2.template.id != 560) {
                     if ((var2.template.id < 67 || var2.template.id > 75)
                        && var2.template.id != 314
                        && var2.template.id != 378
                        && var2.template.id != 400
                        && var2.template.id != 555
                        && var2.template.id != 561) {
                        if ((var2.template.id < 76 || var2.template.id > 84)
                           && var2.template.id != 315
                           && var2.template.id != 379
                           && var2.template.id != 401
                           && var2.template.id != 556
                           && var2.template.id != 562) {
                           if (var2.template.id >= 85 && var2.template.id <= 93
                              || var2.template.id == 316
                              || var2.template.id == 380
                              || var2.template.id == 402
                              || var2.template.id == 557
                              || var2.template.id == 563) {
                              boolean var31 = false;
                              if (Char.getMyChar().nClass.a == 6) {
                                 mFont.i.drawString(var1, TextGame.hv + " " + nClasss[6].b, oq + 8, this.ol += 12, 0);
                              } else {
                                 mFont.l.drawString(var1, TextGame.hv + " " + nClasss[6].b, oq + 8, this.ol += 12, 0);
                              }

                              gm++;
                           }
                        } else {
                           boolean var30 = false;
                           if (Char.getMyChar().nClass.a == 5) {
                              mFont.i.drawString(var1, TextGame.hv + " " + nClasss[5].b, oq + 8, this.ol += 12, 0);
                           } else {
                              mFont.l.drawString(var1, TextGame.hv + " " + nClasss[5].b, oq + 8, this.ol += 12, 0);
                           }

                           gm++;
                        }
                     } else {
                        boolean var29 = false;
                        if (Char.getMyChar().nClass.a == 4) {
                           mFont.i.drawString(var1, TextGame.hv + " " + nClasss[4].b, oq + 8, this.ol += 12, 0);
                        } else {
                           mFont.l.drawString(var1, TextGame.hv + " " + nClasss[4].b, oq + 8, this.ol += 12, 0);
                        }

                        gm++;
                     }
                  } else {
                     boolean var28 = false;
                     if (Char.getMyChar().nClass.a == 3) {
                        mFont.i.drawString(var1, TextGame.hv + " " + nClasss[3].b, oq + 8, this.ol += 12, 0);
                     } else {
                        mFont.l.drawString(var1, TextGame.hv + " " + nClasss[3].b, oq + 8, this.ol += 12, 0);
                     }

                     gm++;
                  }
               } else {
                  boolean var27 = false;
                  if (Char.getMyChar().nClass.a == 2) {
                     mFont.i.drawString(var1, TextGame.hv + " " + nClasss[2].b, oq + 8, this.ol += 12, 0);
                  } else {
                     mFont.l.drawString(var1, TextGame.hv + " " + nClasss[2].b, oq + 8, this.ol += 12, 0);
                  }

                  gm++;
               }
            } else {
               boolean var8 = false;
               if (Char.getMyChar().nClass.a == 1) {
                  mFont.i.drawString(var1, TextGame.hv + " " + nClasss[1].b, oq + 8, this.ol += 12, 0);
               } else {
                  mFont.l.drawString(var1, TextGame.hv + " " + nClasss[1].b, oq + 8, this.ol += 12, 0);
               }

               gm++;
            }

            if (!var2.isTypeNgocKham()) {
               if (var2.template.id == 420) {
                  if (Char.getMyChar().nClass.a != 1 && Char.getMyChar().nClass.a != 2) {
                     mFont.l.drawString(var1, TextGame.kl[1], oq + 8, this.ol += 12, 0);
                  } else {
                     mFont.i.drawString(var1, TextGame.kl[1], oq + 8, this.ol += 12, 0);
                  }

                  gm++;
               } else if (var2.template.id == 421) {
                  if (Char.getMyChar().nClass.a != 3 && Char.getMyChar().nClass.a != 4) {
                     mFont.l.drawString(var1, TextGame.kl[2], oq + 8, this.ol += 12, 0);
                  } else {
                     mFont.i.drawString(var1, TextGame.kl[2], oq + 8, this.ol += 12, 0);
                  }

                  gm++;
               } else if (var2.template.id == 422) {
                  if (Char.getMyChar().nClass.a != 5 && Char.getMyChar().nClass.a != 6) {
                     mFont.l.drawString(var1, TextGame.kl[3], oq + 8, this.ol += 12, 0);
                  } else {
                     mFont.i.drawString(var1, TextGame.kl[3], oq + 8, this.ol += 12, 0);
                  }

                  gm++;
               }
            }

            if (var2.expires > 0L) {
               if (!var2.isTypeUIShop()
                  && !var2.isTypeUIShopLock()
                  && !var2.isTypeUIStore()
                  && !var2.isTypeUIBook()
                  && !var2.isTypeUIFashion()
                  && !var2.isTypeUIClanShop()
                  && var2.typeUI != 39) {
                  if ((var13 = mFont.g.setColor(TextGame.hi + ": " + var2.getUpgradeString()) + 10) > os && !GameCanvas.j) {
                     os = var13;
                  }

                  this.paintMultiLine(var1, mFont.j, TextGame.hi + ": " + var2.getUpgradeString(), oq + 8, this.ol += 12, 0);
               } else {
                  if ((var13 = mFont.g.setColor(TextGame.hi + ": " + var2.getExpiresShopString()) + 10) > os && !GameCanvas.j) {
                     os = var13;
                  }

                  this.paintMultiLine(var1, mFont.j, TextGame.hi + ": " + var2.getExpiresShopString(), oq + 8, this.ol += 12, 0);
               }

               gm++;
            }

            if (!var2.template.description.equals("")) {
               this.paintMultiLine(var1, mFont.i, var2.template.description, oq + 8, this.ol += 12, 0);
               gm++;
            }

            if (var2.isTypeUIMe() || var2.typeUI == 37) {
               mFont.j
                  .drawString(var1, TextGame.replaceParam(TextGame.hj, NinjaUtil.numberToString(String.valueOf(var2.saleCoinLock))), oq + 8, this.ol += 12, 0);
               gm++;
            } else if (var2.isTypeUIShop()
               || var2.isTypeUIShopLock()
               || var2.isTypeUIStore()
               || var2.isTypeUIBook()
               || var2.isTypeUIFashion()
               || var2.isTypeUIClanShop()) {
               if (var2.buyCoin > 0) {
                  if (var2.isTypeUIClanShop()) {
                     if ((var13 = mFont.g.setColor(TextGame.replaceParam(TextGame.hl, NinjaUtil.numberToString(String.valueOf(var2.buyCoin)))) + 10) > os
                        && !GameCanvas.j) {
                        os = var13;
                     }

                     mFont.j
                        .drawString(var1, TextGame.replaceParam(TextGame.hl, NinjaUtil.numberToString(String.valueOf(var2.buyCoin))), oq + 8, this.ol += 12, 0);
                  } else {
                     mFont.j
                        .drawString(var1, TextGame.replaceParam(TextGame.hk, NinjaUtil.numberToString(String.valueOf(var2.buyCoin))), oq + 8, this.ol += 12, 0);
                  }

                  gm++;
               } else if (var2.buyCoinLock > 0) {
                  mFont.j
                     .drawString(var1, TextGame.replaceParam(TextGame.hm, NinjaUtil.numberToString(String.valueOf(var2.buyCoinLock))), oq + 8, this.ol += 12, 0);
                  gm++;
               } else if (var2.buyGold > 0) {
                  mFont.j
                     .drawString(var1, TextGame.replaceParam(TextGame.hn, NinjaUtil.numberToString(String.valueOf(var2.buyGold))), oq + 8, this.ol += 12, 0);
                  gm++;
               }
            }

            if (var2.template.type == 33) {
               mFont.j.drawString(var1, TextGame.du + ": " + (var2.upgrade + 1), oq + 8, this.ol += 12, 0);
               gm++;
            }

            if (var2.isTypeBody() && var2.sys != 0) {
               mFont.h.drawString(var1, TextGame.kl[var2.sys], oq + 8, this.ol += 12, 0);
               gm++;
            }

            if (var2.expires != 0L && var2.options != null && var2.options.size() > 0) {
               boolean var32 = false;
               boolean var9 = false;

               for (int var10 = 0; var10 < var2.options.size(); var10++) {
                  ItemOption var11 = (ItemOption)var2.options.elementAt(var10);
                  if (!var32 && var11.c.c == 2) {
                     var32 = true;
                     String var12 = TextGame.mo[0] + ": ";
                     if (var2.template.type == 1) {
                        var12 = var12 + TextGame.mn[var2.template.type] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 0) {
                        var12 = var12 + TextGame.mn[6] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[5] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 6) {
                        var12 = var12 + TextGame.mn[0] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[5] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 5) {
                        var12 = var12 + TextGame.mn[0] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[6] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 2) {
                        var12 = var12 + TextGame.mn[8] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[7] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 8) {
                        var12 = var12 + TextGame.mn[2] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[7] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 7) {
                        var12 = var12 + TextGame.mn[2] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[8] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 4) {
                        var12 = var12 + TextGame.mn[3] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[9] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 3) {
                        var12 = var12 + TextGame.mn[4] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[9] + "(" + TextGame.mp[this.gn.sys] + ")";
                     } else if (var2.template.type == 9) {
                        var12 = var12 + TextGame.mn[4] + "(" + TextGame.mp[this.gn.sys] + "), " + TextGame.mn[3] + "(" + TextGame.mp[this.gn.sys] + ")";
                     }

                     if ((var13 = mFont.i.setColor(var12) + 15) > os && !GameCanvas.j) {
                        os = var13;
                     }

                     this.paintMultiLine(var1, mFont.i, var12, oq + 8, this.ol += 12, 0);
                     gm++;
                  }

                  if (!var9 && var11.c.c > 2 && var11.c.c < 8) {
                     var9 = true;
                     mFont.i.drawString(var1, TextGame.mo[1], oq + 8, this.ol += 12, 0);
                     gm++;
                  }

                  if (var11.c.a == 65) {
                     this.paintMultiLine(
                        var1,
                        mFont.m,
                        var2.template.id == 485 ? NinjaUtil.replace(var11.getOptionString(), TextGame.ha, TextGame.rw) : var11.getOptionString(),
                        oq + 8,
                        this.ol += 12,
                        0
                     );
                  } else if (var11.c.a == 66) {
                     this.paintMultiLine(
                        var1,
                        mFont.h,
                        var2.template.id == 485 ? NinjaUtil.replace(var11.getOptionString(), TextGame.rg, TextGame.rx) : var11.getOptionString(),
                        oq + 8,
                        this.ol += 12,
                        0
                     );
                  } else if (var11.c.c == 0) {
                     this.paintMultiLine(
                        var1, mFont.h, var2.isTypeUIShopView() ? var11.getOptionShopString() : var11.getOptionString(), oq + 8, this.ol += 12, 0
                     );
                  } else if (var11.c.c == 1) {
                     this.paintMultiLine(
                        var1, mFont.n, var2.isTypeUIShopView() ? var11.getOptionShopString() : var11.getOptionString(), oq + 8, this.ol += 12, 0
                     );
                  } else if (var11.c.c == 8) {
                     if (var11.c.a == 85) {
                        this.paintMultiLine(
                           var1,
                           mFont.j,
                           var2.isTypeUIShopView() ? var11.getOptionShopString() : NinjaUtil.replace(var11.c.b, "#", String.valueOf(var11.a)),
                           oq + 8,
                           this.ol += 12,
                           0
                        );
                     } else {
                        mFont var33 = mFont.b;
                        var2.isTypeUIShopView();
                        this.paintMultiLine(var1, var33, var11.getOptionShopString(), oq + 8, this.ol += 12, 0);
                     }
                  } else if (var11.c.c == 2 && var2.typeUI == 5 && var11.b == 1
                     || var11.c.c == 3 && var2.upgrade >= 4
                     || var11.c.c == 4 && var2.upgrade >= 8
                     || var11.c.c == 5 && var2.upgrade >= 12
                     || var11.c.c == 6 && var2.upgrade >= 14
                     || var11.c.c == 7 && var2.upgrade >= 16) {
                     this.paintMultiLine(
                        var1, mFont.n, var2.isTypeUIShopView() ? var11.getOptionShopString() : var11.getOptionString(), oq + 8, this.ol += 12, 0
                     );
                  } else {
                     this.paintMultiLine(
                        var1, mFont.k, var2.isTypeUIShopView() ? var11.getOptionShopString() : var11.getOptionString(), oq + 8, this.ol += 12, 0
                     );
                  }

                  gm++;
               }
            }

            if (ig) {
               if (var2.template.id == 12) {
                  mFont.l.drawString(var1, NinjaUtil.numberToString(this.en[indexSelect]) + " " + TextGame.kb, oq + 8, this.ol += 12, 0);
               }

               if (var2.template.type >= 0 && var2.template.type <= 9) {
                  mFont.j.drawString(var1, TextGame.qt, oq + 8, this.ol += 12, 0);
               }

               gm++;
            }

            if (av >= 0 && (!GameCanvas.g || GameCanvas.g && GameCanvas.aa < 320)) {
               SmallImage.drawSmallImage(var1, 942, oq + 1, or + 5 + av * 12, 0, StaticObj.b);
            }

            go.setStyle(gm, 12, oq, or + 2, os, ot - 4, true, 1);
         } else if (Char.be != null) {
            this.ol = or - 9;
            gm = 2;
            go.setClip(var1, oq, or + 2, os, ot - 2);
            os = mFont.i.setColor(TextGame.qy[Char.be.e][1]) + 10;

            for (int var18 = 0; var18 < 2; var18++) {
               mFont.i.drawString(var1, TextGame.qy[Char.be.e][var18], oq + 8, this.ol += 12, 0);
            }

            if (av >= 0 && (!GameCanvas.g || GameCanvas.g && GameCanvas.aa < 320)) {
               SmallImage.drawSmallImage(var1, 942, oq + 1, or + 5 + av * 12, 0, StaticObj.b);
            }

            go.setStyle(gm, 12, oq, or + 2, os, ot - 4, true, 1);
         }
      }
   }

   private static void paintInforFrame(mGraphics var0) {
      resetTranslate(var0);
      var0.setColor(0);
      var0.fillRect(oq - 2, or - 2, os + 5, ot + 5);
      var0.setColor(13606712);
      var0.drawRect(oq - 1, or - 1, os + 2, ot + 2);
      var0.setColor(Paint.a);
      var0.fillRect(oq, or, os, ot);
   }

   private static void setInfoFrameForLargeScreen() {
      if (GameCanvas.j && (!ie || aw != 0)) {
         oq = fe + 175;
         os = ff - 179;
         or = fd + 33;
         ot = 138;
         if (cs && aw == 0) {
            oq = fe + 6 + 3 * indexSize;
            os = ff - (11 + 6 * indexSize);
         }

         if (cr) {
            if (aw == 4) {
               oq = fe + 33;
               or = fd + 87;
               os = ff - 67;
               ot = 75;
               return;
            }

            if (aw == 5) {
               ot = 161;
            }
         }
      }
   }

   public final void setLCR() {
      super.b = null;
      if (indexTitle != 0 || aw != 1 && aw != 3 && aw != 4) {
         switch (aw) {
            case 0:
               if (indexTitle != 1) {
                  break;
               }

               if (getItemFocus(3) == null) {
                  cq = false;
                  super.a = this.ov;
               } else {
                  super.a = this.pa;
                  if (GameCanvas.g && GameCanvas.aa < 320 || !GameCanvas.g) {
                     super.b = this.oz;
                  }
               }
               break;
            case 1:
               if (indexTitle != 1) {
                  break;
               }

               super.a = null;
               if (indexSelect < 0) {
                  break;
               }

               SkillTemplate var5 = Char.getMyChar().nClass.c[indexSelect];
               Skill var7;
               if ((var7 = Char.getMyChar().getSkill(var5)) == null) {
                  break;
               }

               if (var7.point < var5.maxPoint) {
                  super.a = new Command1(TextGame.cy, 14001);
               }

               if (var7.template.type != 1 && var7.template.type != 4 && var7.template.type != 2 && var7.template.type != 3) {
                  super.b = null;
                  break;
               }

               super.b = new Command1(TextGame.dr, 11081);
               break;
            case 2:
               if (indexTitle >= 1) {
                  super.a = new Command1(TextGame.cy, 11084);
                  super.b = new Command1("", 11084);
               }
               break;
            case 3:
               super.a = null;
               super.b = new Command1(TextGame.fa, 110854);
               break;
            case 4:
               if (indexTitle == 1) {
                  super.a = null;
                  Item var3;
                  if ((var3 = getItemFocus(5)) != null) {
                     if (currentCharViewInfo.idChar == Char.getMyChar().idChar) {
                        if (GameCanvas.j) {
                           this.updateItemInfo(5, var3);
                        } else {
                           super.b = new Command1(TextGame.ax, 11083);
                        }

                        super.a = new Command1(TextGame.doa, 11082);
                     } else if (GameCanvas.j) {
                        this.updateItemInfo(5, var3);
                     } else {
                        super.b = new Command1(TextGame.ax, 11083);
                     }
                  } else {
                     cq = false;
                     if (!GameCanvas.g && mj > 0) {
                        super.a = new Command1(TextGame.si, 2003);
                     }
                  }
               }
               break;
            case 5:
               super.a = null;
               if (indexTitle == 1 && indexSelect >= 0 && currentCharViewInfo.arrItemMounts[indexSelect] != null) {
                  if (Char.getMyChar().idChar == currentCharViewInfo.idChar) {
                     super.a = new Command1(TextGame.bj, 1516);
                  }

                  super.b = new Command1(GameCanvas.j ? "" : TextGame.ax, 1515);
               }
               break;
            case 6:
               if (qt == 0) {
                  super.a = null;
                  if (indexTitle == 1 && indexSelect >= 0 && currentCharViewInfo.cf[indexSelect] != null) {
                     if (Char.getMyChar().idChar == currentCharViewInfo.idChar) {
                        super.a = new Command1(TextGame.bj, 508);
                     }

                     super.b = new Command1(GameCanvas.j ? "" : TextGame.ax, 503);
                  }
               } else if (qt == 1) {
                  if (indexTitle >= 1) {
                     super.a = new Command1(TextGame.cy, 504);
                  }
               } else {
                  if (indexTitle == 1) {
                     super.a = null;
                     if (indexSelect >= 0) {
                        SkillTemplate var1 = Char.getMyChar().nClass.c[indexSelect];
                        Skill var2;
                        if ((var2 = Char.getMyChar().getSkill(var1)) != null) {
                           if (var2.point < var1.maxPoint) {
                              super.a = new Command1(TextGame.cy, 14001);
                           }

                           if (var2.template.type != 1 && var2.template.type != 4 && var2.template.type != 2 && var2.template.type != 3) {
                              super.b = null;
                           } else {
                              super.b = new Command1(TextGame.dr, 11081);
                           }
                        }
                     }
                  }

                  if (indexTitle == 1) {
                     super.a = null;
                     if (indexSelect >= 0) {
                        SkillTemplate var4 = Char.getMyChar().nClass.c[indexSelect];
                        Skill var6;
                        if ((var6 = Char.getMyChar().getSkill(var4)) != null) {
                           if (var6.point < var4.maxPoint) {
                              super.a = new Command1(TextGame.cy, 505);
                           }

                           super.b = null;
                        }
                     }
                  }
               }
         }

         if (aw != 6 && currentCharViewInfo.idChar == Char.getMyChar().idChar) {
            super.c = new Command1(TextGame.ee, 11086);
         } else {
            super.c = this.ne;
         }
      } else {
         super.a = null;
      }
   }

   public final void doOpenUI(int var1) {
      indexTitle = 0;
      super.c = this.ne;
      switch (var1) {
         case 2:
            aw = 0;
            hr = true;
            if (bp == null) {
               Service.gI().requestItem(2);
            }
         case 3:
         case 5:
         case 30:
         case 39:
         case 41:
         case 42:
         case 51:
         default:
            break;
         case 4:
            aw = 0;
            ia = true;
            if (Char.getMyChar().arrItemBox == null) {
               Service.gI().requestItem(4);
            }
            break;
         case 6:
            aw = 0;
            hs = true;
            if (bq == null) {
               Service.gI().requestItem(6);
            }
            break;
         case 7:
            aw = 0;
            ht = true;
            if (br == null) {
               Service.gI().requestItem(7);
            }
            break;
         case 8:
            aw = 0;
            hu = true;
            if (bs == null) {
               Service.gI().requestItem(8);
            }
            break;
         case 9:
            aw = 0;
            hv = true;
            if (bt == null) {
               Service.gI().requestItem(9);
            }
            break;
         case 10:
            aw = 0;
            hw = true;
            ca = new Item[18];
            break;
         case 11:
            aw = 0;
            hz = true;
            gp = true;
            bz = new Item[24];
            break;
         case 12:
            aw = 0;
            hz = true;
            gp = false;
            bz = new Item[24];
            break;
         case 13:
            aw = 0;
            ib = true;
            cb = new Item[24];
            break;
         case 14:
            hb = true;
            aw = 0;
            if (bu == null) {
               Service.gI().requestItem(14);
            }
            break;
         case 15:
            hb = true;
            aw = 1;
            if (bx == null) {
               Service.gI().requestItem(15);
            }
            break;
         case 16:
            aw = 0;
            hn = true;
            if (bl == null) {
               Service.gI().requestItem(16);
            }
            break;
         case 17:
            aw = 0;
            ho = true;
            if (bm == null) {
               Service.gI().requestItem(17);
            }
            break;
         case 18:
            aw = 0;
            hp = true;
            if (bn == null) {
               Service.gI().requestItem(18);
            }
            break;
         case 19:
            aw = 0;
            hq = true;
            if (bo == null) {
               Service.gI().requestItem(19);
            }
            break;
         case 20:
            aw = 0;
            hd = true;
            if (bb == null) {
               Service.gI().requestItem(20);
            }
            break;
         case 21:
            aw = 0;
            he = true;
            if (bc == null) {
               Service.gI().requestItem(21);
            }
            break;
         case 22:
            aw = 0;
            hf = true;
            if (bd == null) {
               Service.gI().requestItem(22);
            }
            break;
         case 23:
            aw = 0;
            hg = true;
            if (be == null) {
               Service.gI().requestItem(23);
            }
            break;
         case 24:
            aw = 0;
            hh = true;
            if (bf == null) {
               Service.gI().requestItem(24);
            }
            break;
         case 25:
            aw = 0;
            hi = true;
            if (bg == null) {
               Service.gI().requestItem(25);
            }
            break;
         case 26:
            aw = 0;
            hj = true;
            if (bh == null) {
               Service.gI().requestItem(26);
            }
            break;
         case 27:
            aw = 0;
            hk = true;
            if (bi == null) {
               Service.gI().requestItem(27);
            }
            break;
         case 28:
            aw = 0;
            hl = true;
            if (bj == null) {
               Service.gI().requestItem(28);
            }
            break;
         case 29:
            aw = 0;
            hm = true;
            if (bk == null) {
               Service.gI().requestItem(29);
            }
            break;
         case 31:
            aw = 0;
            hw = true;
            hy = true;
            ca = new Item[18];
            break;
         case 32:
            hb = true;
            aw = 2;
            if (by == null) {
               Service.gI().requestItem(32);
            }
            break;
         case 33:
            aw = 0;
            hx = true;
            ce = new Item[3];
            break;
         case 34:
            hb = true;
            aw = 3;
            if (bw == null) {
               Service.gI().requestItem(34);
            }
            break;
         case 35:
            hc = true;
            aw = 0;
            if (bv == null) {
               Service.gI().requestItem(35);
            }
            break;
         case 36:
            aw = 0;
            cn = true;
            ck = null;
            this.jd = new TField();
            this.jd.setMaxTextLenght(9);
            this.jd.setIputType(1);
            this.jd.c = 100;
            this.jd.d = mScreen.d + 2;
            break;
         case 37:
            ih = true;
            this.updateCommandForUI();
            break;
         case 38:
            cg = null;
            ig = true;
            indexTitle = 1;
            this.updateCommandForUI();
            break;
         case 40:
            ct = true;
            indexTitle = 1;
            av = 0;
            this.updateCommandForUI();
            break;
         case 43:
            aw = 0;
            ii = true;
            bz = new Item[24];
            break;
         case 44:
            aw = 0;
            ij = true;
            cb = new Item[24];
            break;
         case 45:
            aw = 0;
            ik = true;
            cb = new Item[24];
            break;
         case 46:
            aw = 0;
            il = true;
            cb = new Item[24];
            break;
         case 47:
            aw = 0;
            im = true;
            ca = new Item[18];
            break;
         case 48:
            aw = 0;
            iq = true;
            cb = new Item[18];
            break;
         case 49:
            aw = 0;
            in = true;
            cj = null;
            break;
         case 50:
            aw = 0;
            io = true;
            cj = null;
            break;
         case 52:
            hb = true;
            aw = 52;
            Service.gI().requestItem(52);
            break;
         case 53:
            aw = 0;
            ir = true;
            cb = new Item[24];
      }

      setPopupSize(175, 200);
      this.qp = new int[9];
      this.qq = new int[9];
      int var2 = fe + 3;
      int var3 = fd + 34 + indexSize;
      this.qp[0] = fe + 74;
      this.qq[0] = var3 + 4;
      this.qp[1] = var2 + 1;
      this.qq[1] = var3 - indexSize;
      this.qp[2] = var2 + ff / 2 - indexSize / 2 - 2;
      this.qq[2] = var3 - indexSize;
      this.qp[3] = this.qp[1];
      this.qp[4] = this.qp[0];
      this.qp[5] = this.qp[2];
      this.qq[3] = this.qq[1] + indexSize * 3 - 2;
      this.qq[4] = this.qq[1] + indexSize * 3 - 2;
      this.qq[5] = this.qq[1] + indexSize * 3 - 2;
      this.qp[6] = this.qp[1];
      this.qp[7] = this.qp[0];
      this.qp[8] = this.qp[2];
      this.qq[6] = this.qq[1] + (indexSize << 2) + 10;
      this.qq[7] = this.qq[1] + (indexSize << 2) + 10;
      this.qq[8] = this.qq[1] + (indexSize << 2) + 10;
   }

   static int doRongThanh(int var0, int var1, int var2) {
      if (var1 <= 0 || var0 <= 0) {
         return 0;
      } else {
         return var0 >= var1 ? var2 : var0 * var2 / var1;
      }
   }

   public static Char findCharInMap(int var0) {
      for (int var1 = 0; var1 < vCharInMap.size(); var1++) {
         Char var2;
         if ((var2 = (Char)vCharInMap.elementAt(var1)).idChar == var0) {
            return var2;
         }
      }

      return null;
   }

   public static BuNhin findBuNhinInMap(int var0) {
      return vBuNhin.size() > 0 ? (BuNhin)vBuNhin.elementAt(var0) : null;
   }

   public final void onChatFromMe(String var1, String var2) {
      if (!cu || GameCanvas.g) {
         ChatTextField.update().b = false;
      }

      kg = 5;
      if (!var1.equals("")) {
         if (var2.equals(TextGame.oi[0])) {
            if (!Code.lenhchat(var1)) {
               Service.gI().chat(var1);
            }
         } else if (var2.equals(TextGame.oj[0])) {
            if (vParty.size() == 0) {
               ChatManager.gI().getCurrentChatTab().addInfo(TextGame.mf);
            } else {
               Service.gI().chatParty(var1);
            }
         } else if (var2.equals(TextGame.ok[0])) {
            Service.gI().chatGlobal(var1);
         } else if (var2.equals(TextGame.ol[0])) {
            if (Char.getMyChar().cClanName.equals("")) {
               ChatManager.gI().getCurrentChatTab().addInfo(TextGame.mk);
            } else {
               Service.gI().chatClan(var1);
            }
         } else {
            ChatManager.gI().addChat(var2, Char.getMyChar().displayName(), var1);
            Service.gI().chatPrivate(var2, var1);
         }
      }
   }

   public final void onCancelChat() {
      if (cu) {
         this.doCloseAlert();
         cu = false;
         ChatTextField.update().f = null;
      }
   }

   private void indexPointer(int var1, int var2, int var3, int var4, int var5) {
      if (hz || ii || ij || ik || ib || cs || hw || hx || cn || il || ir || im || in || io) {
         int var6 = var3 * indexSize;
         var4 *= indexSize;
         ba.clear();
         if (GameCanvas.isPointerHoldIn(var1, var2, var6, var4)) {
            indexTitle = var5;
            if (GameCanvas.q) {
               if ((var1 = (GameCanvas.u - var1) / indexSize + (GameCanvas.v - var2) / indexSize * var3) / oj < ok) {
                  indexSelect = var1;
               }

               super.a = super.b = null;
               if (cs) {
                  if (indexSelect < 0) {
                     indexSelect = 11;
                  }

                  if (indexSelect > 11) {
                     indexSelect = 11;
                  }
               }

               this.updateCommandForUI();
            }
         }
      }
   }

   public final void actionPerform(int var1, Object var2) {
      Object var3 = null;
      var3 = null;
      MyVector var4 = null;
      if (!AutoMenu.gI().gamePerform(var1, var2)) {
         switch (var1) {
            case 1:
               GameCanvas.readPart();
               return;
            case 2:
               GameCanvas.readPart();
               super.a = super.b = null;
               this.updateCommandForUI();
               return;
            case 3:
               this.doCloseAlert();
               return;
            case 222:
               this.actSplitItemBag_luyenngoc();
               return;
            case 333:
               this.doOpenUI(47);
               return;
            case 334:
               this.actUpgrade_HanhTrang();
               return;
            case 335:
               gq = false;
               this.updateItemInfo(3, cj);
               return;
            case 336:
               gq = false;
               this.updateItemInfo(3, ci);
               return;
            case 337:
               this.act_update_khamngoc();
               return;
            case 338:
               this.setCMD_act_KhamNgoc(0);
               return;
            case 339:
               this.actKhamNgocMoveOut(0);
               return;
            case 340:
               this.actKhamNgocMoveOut(1);
               return;
            case 341:
               this.khamngoc();
               return;
            case 342:
               sendKhamNgoc();
               return;
            case 343:
               this.actKhamNgocMoveOut(2);
               return;
            case 344:
               this.setCMD_act_KhamNgoc(1);
               return;
            case 345:
               this.setCMD_act_KhamNgoc(2);
               return;
            case 400:
               this.act_update_giaodo();
               return;
            case 401:
               this.setCMD_act_GiaoDo();
               return;
            case 402:
               this.actGiaoDoMoveOut();
               return;
            case 403:
               sendGiaoDo();
               return;
            case 405:
               actSplitItemBag_gotngoc();
               return;
            case 500:
               this.actBijuuSelect();
               return;
            case 501:
               Service.gI().itemMonToBag(indexSelect);
               return;
            case 502:
               this.doBiJuu();
               return;
            case 503:
               this.updateItemInfo(51, currentCharViewInfo.cf[indexSelect]);
               return;
            case 504:
               actBijuuMenuPoint();
               return;
            case 505:
               actBijuuKyNang();
               return;
            case 508:
               Service.gI().doRemoveVithu(indexSelect);
               return;
            case 999:
               this.doOpenUI(35);
               return;
            case 1000:
               Service.gI().rewardPB();
               this.resetButton();
               return;
            case 1500:
               (var4 = new MyVector()).addElement(new Command1(TextGame.bj, 15001));
               if (Char.getMyChar().xu >= 5000) {
                  var4.addElement(new Command1(TextGame.bo, 15002));
               }

               GameCanvas.af.startAt(var4);
               return;
            case 1501:
               this.updateItemInfo(3, ck);
               return;
            case 1502:
               this.jd.update();
               return;
            case 1503:
               doBagToStand();
               return;
            case 1504:
               domenuItemStand();
               return;
            case 1505:
               this.updateItemInfo(3, cf[indexSelect].a);
               return;
            case 1506:
               if (cg != null) {
                  this.el = 0;
                  cq = false;
                  ax = -1;
                  cg = null;
                  gI().a = new Command1(TextGame.doa, 1506);
                  return;
               }

               ax = indexSelect;
               Service.gI().selectCard();
               GameCanvas.startWaitDlg();
               return;
            case 1507:
               this.doviewCardsInfo();
               return;
            case 1508:
               var4 = new MyVector();
               Item var75;
               if ((var75 = Char.be.p[indexSelect]) != null) {
                  if (var75.template.id == 281) {
                     var4.addElement(new Command1(TextGame.bc, 15081));
                  } else {
                     var4.addElement(new Command1(TextGame.ml, 15082));
                  }

                  GameCanvas.af.startAt(var4);
                  return;
               }
               break;
            case 1509:
               if (indexSelect >= 0 && Char.be != null) {
                  this.updateItemInfo(39, Char.be.p[indexSelect]);
                  return;
               }

               cq = false;
               return;
            case 1510:
               doAutoSelect();
               return;
            case 1511:
               var3 = GameCanvas.al.a.getTemplate();
               GameCanvas.readPart();

               try {
                  if (var3.equals("")) {
                     GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                     return;
                  }

                  int var68;
                  if ((var68 = Integer.parseInt((String)var3)) >= 10 && var68 <= 90) {
                     Char.ds = var68;
                     return;
                  }

                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                  return;
               } catch (Exception var23) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                  return;
               }
            case 1512:
               var3 = GameCanvas.al.a.getTemplate();
               GameCanvas.readPart();

               try {
                  if (var3.equals("")) {
                     GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                     return;
                  }

                  int var67;
                  if ((var67 = Integer.parseInt((String)var3)) >= 10 && var67 <= 90) {
                     Char.dt = var67;
                     return;
                  }

                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                  return;
               } catch (Exception var22) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                  return;
               }
            case 1515:
               this.updateItemInfo(41, currentCharViewInfo.arrItemMounts[indexSelect]);
               return;
            case 1516:
               Service.gI().itemMonToBag(indexSelect);
               return;
            case 1600:
               doLuyenThach();
               return;
            case 1601:
               actLuyenThachSelect();
               return;
            case 1602:
               Item var74 = getItemFocus(43);
               this.updateItemInfo(3, var74);
               return;
            case 1603:
               this.actgetLuyenThachItems();
               return;
            case 1604:
               var4 = new MyVector();
               if (cb[indexSelect] != null) {
                  var4.addElement(new Command1(TextGame.bj, 1605));
               }

               var4.addElement(new Command1(TextGame.ev, 11105));
               GameCanvas.af.startAt(var4);
               return;
            case 1605:
               this.actTinhLuyenMoveOut();
               return;
            case 1606:
               this.actDichChuyenTrangBiLeft();
               return;
            case 1700:
               this.luckyDraw_refresh();
               return;
            case 1701:
               luckyDraw_Tf();
               return;
            case 1702:
               this.doCloseLucky_Draw();
               return;
            case 2000:
               Service.gI().rewardCT();
               this.resetButton();
               return;
            case 2001:
               Service.gI().throwItem(indexSelect);
               return;
            case 2002:
               GameCanvas.readPart();
               return;
            case 2003:
               if (mj == 0) {
                  mj = 16;
                  this.gg.a = TextGame.si;
                  return;
               }

               mj = 0;
               this.gg.a = TextGame.sj;
               if (!GameCanvas.g) {
                  super.a = new Command1(TextGame.doa, 11082);
                  return;
               }
               break;
            case 2004:
               return;
            case 2025:
               GameCanvas.startYesNoDlg(TextGame.hoixoa, new Command1(TextGame.bh, 20251), new Command1(TextGame.bu, 20252));
               return;
            case 5021:
               this.doBiJuu_Point();
               return;
            case 5022:
               this.doBiJuu_Skill();
               return;
            case 5041:
               Service.gI().upPotential(indexTitle - 1, 1);
               this.setLCR();
               return;
            case 5042:
               this.doBijuuUpPoint();
               return;
            case 5043:
               actBijuuUpPoint();
               return;
            case 5051:
               Service.gI().upSkill(Char.getMyChar().nClass.c[indexSelect].id, 1);
               this.setLCR();
               return;
            case 5052:
               this.doBijuuUpSkill();
               return;
            case 5053:
               actBijSkillUpPoint();
               break;
            case 9999:
               this.doOpenUI(37);
               return;
            case 11000:
               actMenu();
               return;
            case 11001:
               Char.getMyChar().findNextFocusByKey();
               return;
            case 11002:
               actAddFriendAccept();
               return;
            case 11003:
               actSkillUpPoint();
               return;
            case 11004:
               this.actView((byte)25);
               return;
            case 11005:
               actGangTayNuShopBuy();
               return;
            case 11006:
               actAddPotential();
               return;
            case 11007:
               this.actView((byte)24);
               return;
            case 11008:
               actGangTayNuBuy();
               return;
            case 11009:
               this.actView((byte)23);
               return;
            case 11010:
               actGangTayNamBuy();
               return;
            case 11011:
               this.actView((byte)22);
               return;
            case 11012:
               actAoNuBuy();
               return;
            case 11013:
               this.actView((byte)21);
               return;
            case 11014:
               actAoNamBuy();
               return;
            case 11015:
               this.actView((byte)20);
               return;
            case 11016:
               actNonNuBuy();
               return;
            case 11017:
               this.actView((byte)15);
               return;
            case 11018:
               actStoreLockBuy();
               return;
            case 11019:
               this.actView((byte)14);
               return;
            case 11020:
               actStoreBuy();
               return;
            case 11021:
               fk = "";
               fl = "";
               this.resetButton();
               return;
            case 11022:
               this.actBagSelectLeft();
               return;
            case 11023:
               this.actBagSelectItem();
               return;
            case 11024:
               actBagViewItemInfo();
               return;
            case 11025:
               this.doCloseItemInfo();
               return;
            case 11026:
               actBagUseItem();
               return;
            case 11027:
               this.actTradeSelectInList();
               return;
            case 11028:
               this.actTradeSelectInBag();
               return;
            case 11029:
               this.actTradeSelectItem();
               return;
            case 11030:
               this.actTradeViewItemInfo();
               return;
            case 11032:
               this.actTradeLock();
               return;
            case 11033:
               this.actTradeAccept();
               return;
            case 11034:
               this.actUpgradeMoveOut();
               return;
            case 11035:
               this.actSplitMoveOut();
               return;
            case 11036:
               actionCoinTrade();
               return;
            case 11037:
               this.actTradeMoveOut();
               return;
            case 11038:
               actDead();
               return;
            case 11040:
               this.actleftItemInfo();
               return;
            case 11041:
               this.actrightItemInfo();
               return;
            case 11042:
               actCoinOut();
               return;
            case 11043:
               actCoinIn();
               return;
            case 11044:
               domenuFriendLeft();
               return;
            case 11045:
               domenuClanPermission();
               return;
            case 11046:
               doa();
               return;
            case 11047:
               actStoreFashionBuy();
               return;
            case 11048:
               actBoxSort();
               return;
            case 11049:
               actionCoinOut();
               return;
            case 11050:
               actionCoinIn();
               return;
            case 11051:
               actUseItem();
               return;
            case 11052:
               Item var62 = (Item)var2;
               Service.gI().useItemChangeMap(var62.indexUI, GameCanvas.af.b);
               return;
            case 11053:
               Item var61;
               doItemChangeMap(var61 = (Item)var2);
               return;
            case 11054:
               this.doOpenUIZone();
               return;
            case 11055:
               Item var60;
               doActionBuy(var60 = (Item)var2);
               return;
            case 11057:
               Npc var13 = (Npc)var2;
               Service.gI().getTask(var13.npcTemplate.npcTemplateId, GameCanvas.af.b, -1);
               return;
            case 11058:
               Item var59 = (Item)var2;
               GameCanvas.readPart();
               Service.gI().saleItem(var59.indexUI, Integer.parseInt(GameCanvas.al.a.getTemplate()));
               return;
            case 11059:
               this.actdoChooseSkill();
               return;
            case 11060:
               this.actdoMiniInfo();
               return;
            case 11061:
               Item var58;
               actSaleConfirm(var58 = (Item)var2);
               return;
            case 11062:
               upPearl();
               return;
            case 11063:
               actConfirmUpgrade();
               return;
            case 11064:
               Service.gI().upPotential(indexTitle - 1, 1);
               this.setLCR();
               return;
            case 11065:
               this.doUpPotential();
               return;
            case 11066:
               this.doCloseAlert();
               cu = false;
               cm = false;
               ChatTextField.update().f = null;
               return;
            case 11067:
               if (TileMap.zoneID != indexSelect) {
                  Service.gI().requestChangeZone(indexSelect, this.iz);
                  return;
               }

               InfoMe.addInfo(TextGame.nc);
               return;
            case 11068:
               var3 = (String)var2;
               this.actOpenWeb((String)var3);
               return;
            case 11069:
               this.actOpenWebCancel();
               return;
            case 11070:
               Party var14;
               actRefresh_TeamLeader(var14 = (Party)var2);
               return;
            case 11071:
               Service.gI().outParty();
               return;
            case 11072:
               actSaleItem();
               return;
            case 11073:
               actionSale(Char.getMyChar().arrItemBag[indexSelect]);
               return;
            case 11074:
               MyVector var15;
               short var16 = Short.parseShort(String.valueOf((var15 = (MyVector)var2).elementAt(0)));
               String var17 = String.valueOf(var15.elementAt(1));
               this.actSendSMSLeft(var16, var17);
               return;
            case 11075:
               this.actSendSMSRight();
               return;
            case 11076:
               var3 = (String)var2;
               Service.gI().addParty((String)var3);
               return;
            case 11077:
               actConfirmRemoveFriend((String)(var3 = (String)var2));
               return;
            case 11078:
               actSetEnemiesCommand();
               return;
            case 11079:
               actSetFriendCommand();
               return;
            case 11080:
               actSetPartyCommand((String)(var3 = (String)var2));
               return;
            case 11081:
               actdoGan();
               return;
            case 11082:
               actTrangBiSelect();
               return;
            case 11083:
               this.actView((byte)5);
               return;
            case 11084:
               actdoUpPoint();
               return;
            case 11085:
               actBuyQuanNam();
               return;
            case 11086:
               this.actCloseViewInfoMe();
               return;
            case 11087:
               Item var57 = (Item)var2;
               GameCanvas.readPart();
               Service.gI().splitItem(var57);
               return;
            case 11088:
               this.actView((byte)26);
               return;
            case 11089:
               this.actView((byte)27);
               return;
            case 11090:
               this.actView((byte)28);
               return;
            case 11091:
               this.actView((byte)29);
               return;
            case 11092:
               Item var56;
               actBuyLeft(var56 = (Item)var2);
               return;
            case 11093:
               this.actView((byte)2);
               return;
            case 11094:
               this.actView((byte)6);
               return;
            case 11095:
               this.actView((byte)7);
               return;
            case 11096:
               this.actView((byte)8);
               return;
            case 11097:
               this.actView((byte)9);
               return;
            case 11098:
               this.actUpgradeItemLeft();
               return;
            case 11099:
               gq = false;
               this.updateItemInfo(3, ci);
               return;
            case 11100:
               actUpgradeBag();
               return;
            case 11101:
               Item var73 = getItemFocus(10);
               this.updateItemInfo(3, var73);
               return;
            case 11102:
               this.actUpgrade_HanhTrang();
               return;
            case 11103:
               this.actSplitItem();
               return;
            case 11104:
               this.updateItemInfo(3, (Item)var2);
               return;
            case 11105:
               split();
               return;
            case 11106:
               this.actSplitItemBag();
               return;
            case 11107:
               actUpPearlSelect();
               return;
            case 11108:
               this.actView((byte)3);
               return;
            case 11109:
               this.actUpPearlItems();
               return;
            case 11110:
               Item var72 = cd[indexSelect];
               this.updateItemInfo(30, var72);
               return;
            case 11111:
               Item var71 = getItemFocus(4);
               this.updateItemInfo(4, var71);
               return;
            case 11112:
               Service.gI().boxSort();
               return;
            case 11113:
               Service.gI().itemBagToBox(Char.getMyChar().arrItemBag[indexSelect].indexUI);
               return;
            case 11114:
               this.updateItemInfo(3, Char.getMyChar().arrItemBag[indexSelect]);
               return;
            case 11115:
               actBoxMenuLeft();
               return;
            case 11116:
               actBagMenuLeft();
               return;
            case 11120:
               Object[] var65;
               Skill var69 = (Skill)(var65 = (Object[])var2)[0];
               int var66 = Integer.parseInt((String)var65[1]);
               jz[var66] = var69;
               saveOnScreenSkillToRMS();
               return;
            case 11121:
               Object[] var9;
               Skill var11 = (Skill)(var9 = (Object[])var2)[0];
               int var10 = Integer.parseInt((String)var9[1]);
               jy[var10] = var11;
               saveKeySkillToRMS();
               return;
            case 12000:
               this.actOpenAlertURL();
               return;
            case 12001:
               ChatManager.gI().switchToTab((Integer)var2);
               this.openUIChatTab();
               return;
            case 12002:
            case 12004:
               var3 = (String)var2;
               ChatTab var64;
               if ((var64 = ChatManager.gI().findTab((String)var3)) == null) {
                  ChatManager.gI().addNewTab((String)var3);
                  ChatManager.gI().switchToLastTab();
               } else {
                  ChatManager.gI().switchToTab(var64);
               }

               this.openUIChatTab();
               gx = false;
               ie = false;
               gz = false;
               cp = false;
               gw = false;
               ChatTextField.update().f = null;
               return;
            case 12003:
               this.doShowFriendUI();
               return;
            case 12005:
               this.doShowChatTextFieldInMessage();
               return;
            case 12006:
               doShowBlockMessageMenu();
               return;
            case 12007:
               this.pc = 1;
               this.pd = "";
               this.doShowErrorInput();
               return;
            case 12008:
               domenuErrorAdim();
               return;
            case 12009:
               var3 = (String)var2;
               MyVector var18;
               (var18 = new MyVector()).addElement(new Command1(TextGame.nb[7], 12002, var3));
               var18.addElement(new Command1(TextGame.nx[2], 110803, var3));
               if (gw) {
                  var18.addElement(new Command1(TextGame.nb[6], 110804));
               }

               if (cu) {
                  var18.addElement(new Command1(TextGame.ac, 14020, var3));
                  var18.addElement(new Command1(TextGame.nb[6], 1108041, var3));
               }

               GameCanvas.af.startAt(var18);
               return;
            case 13001:
               this.actView((byte)32);
               return;
            case 13002:
               actNonNamBuy();
               return;
            case 14001:
               actdoKyNang();
               return;
            case 14002:
               this.clearCharFocus();
               return;
            case 14003:
               this.doCharFocusList();
               return;
            case 14004:
               domenuClanNotice();
               return;
            case 14005:
               this.domenuClanLeader();
               return;
            case 14006:
               actSetClanCommand((String)(var3 = (String)var2));
               return;
            case 14007:
               actConvertMoveOut();
               return;
            case 14008:
               GameCanvas.startYesNoDlg(TextGame.kg, new Command1(TextGame.bh, 140081), new Command1(TextGame.bu, 1));
               return;
            case 14009:
               doMenuClanMember();
               return;
            case 14010:
               GameCanvas.al.show(TextGame.pi, new Command1(TextGame.dc, GameCanvas.instance, 88833, null), 1);
               return;
            case 14011:
               cm = false;
               return;
            case 14012:
               this.actConvertSelectItem();
               return;
            case 14013:
               this.actUpgradeLeft();
               return;
            case 14014:
               this.actItemConvertMoveOut();
               return;
            case 14015:
               this.takeBackItemSlot();
               return;
            case 14016:
               this.updateItemInfo(3, ce[indexSelect]);
               return;
            case 14017:
               Convert();
               return;
            case 14018:
               this.actView((byte)34);
               return;
            case 14019:
               actClanStoreBuy();
               return;
            case 14020:
               if (isHaveVanBienLenh()) {
                  var3 = (String)var2;
                  Service.gI().textBoxId((short)1, (String)var3);
                  return;
               }

               GameCanvas.actRemoveWaitAcceptFriend(TextGame.ov);
               return;
            case 14021:
               actSetDunListCommand();
               return;
            case 14022:
               actEliteShopBuy();
               return;
            case 14023:
               this.actView((byte)35);
               return;
            case 14024:
               this.actSetRankedListCommand((byte)1);
               return;
            case 14025:
               this.actSetRankedListCommand((byte)0);
               return;
            case 15001:
               this.doStandToBag();
               return;
            case 15002:
               try {
                  if ((var1 = Integer.parseInt(this.jd.getTemplate())) <= 0) {
                     GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                  }

                  GameCanvas.startYesNoDlg(
                     TextGame.replaceParam(TextGame.qh, NinjaUtil.numberToString(String.valueOf(var1))),
                     new Command1(TextGame.bh, 150021),
                     new Command1(TextGame.bu, 1)
                  );
                  return;
               } catch (Exception var21) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.pz);
                  return;
               }
            case 15041:
               domenuSortItemStand();
               return;
            case 15042:
               GameCanvas.startYesNoDlg(
                  TextGame.replaceParam(TextGame.qi, NinjaUtil.numberToString(String.valueOf(cf[indexSelect].b))),
                  new Command1(TextGame.bh, 150421),
                  new Command1(TextGame.bu, 1)
               );
               return;
            case 15081:
               Service.gI().useClanItem();
               return;
            case 15082:
               GameCanvas.al.show(TextGame.qx, new Command1(TextGame.bx, GameCanvas.instance, 88843, new Integer(indexSelect)), 0);
               return;
            case 15130:
               Char.du = 1;
               return;
            case 15131:
               Char.du = 10;
               return;
            case 15132:
               Char.du = 20;
               return;
            case 15133:
               Char.du = 30;
               return;
            case 15134:
               Char.du = 40;
               return;
            case 15135:
               Char.du = 50;
               return;
            case 15136:
               Char.du = 60;
               return;
            case 15137:
               Char.du = 70;
               return;
            case 15138:
               Char.du = 90;
               return;
            case 20251:
               GameCanvas.startOKDlg(TextGame.textxoa);
               return;
            case 20252:
               GameCanvas.readPart();
               return;
            case 110001:
               this.doMenuInforMe();
               return;
            case 110002:
               switchToMe();
               return;
            case 110003:
               doMenuSynthesis();
               return;
            case 110004:
               actMenu4();
               return;
            case 110005:
               this.doOpenUI(14);
               return;
            case 110006:
               actOrder();
               return;
            case 110007:
               this.doOpenUI(7);
               return;
            case 110008:
               this.doOpenUI(6);
               return;
            case 110009:
               this.doOpenUI(9);
               return;
            case 110010:
               this.doOpenUI(8);
               return;
            case 110011:
               this.doOpenUI(10);
               return;
            case 110012:
               this.doOpenUI(11);
               return;
            case 110013:
               this.doOpenUI(12);
               return;
            case 110014:
               this.doOpenUI(4);
               return;
            case 110015:
               this.doOpenUI(13);
               return;
            case 110016:
               Service.gI().openUIZone();
               return;
            case 110017:
               this.openUITrade();
               return;
            case 110018:
               doShowListChatTab();
               return;
            case 110019:
               this.actBuyItemLeft2();
               return;
            case 110051:
               actBuy((byte)25);
               return;
            case 110052:
               this.actBuys((byte)25);
               return;
            case 110081:
               actBuy((byte)24);
               return;
            case 110082:
               this.actBuys((byte)24);
               return;
            case 110101:
               actBuy((byte)23);
               return;
            case 110102:
               this.actBuys((byte)23);
               return;
            case 110121:
               actBuy((byte)22);
               return;
            case 110122:
               this.actBuys((byte)22);
               return;
            case 110141:
               actBuy((byte)21);
               return;
            case 110142:
               this.actBuys((byte)21);
               return;
            case 110161:
               actBuy((byte)20);
               return;
            case 110162:
               this.actBuys((byte)20);
               return;
            case 110181:
               actBuy((byte)15);
               return;
            case 110182:
               this.actBuys((byte)15);
               return;
            case 110201:
               actBuy((byte)14);
               return;
            case 110202:
               this.actBuys((byte)14);
               return;
            case 110221:
               actBagSortItem();
               return;
            case 110244:
               actBagThrowItem();
               return;
            case 110361:
               this.actionCoinTradeAccept();
               return;
            case 110382:
               Service.gI().returnTownFromDead();
               return;
            case 110383:
               Service.gI().wakeUpFromDead();
               return;
            case 110391:
               this.actmenuAttack(1);
               return;
            case 110392:
               this.actmenuAttack(2);
               return;
            case 110393:
               this.actmenuAttack(3);
               return;
            case 110394:
               this.actmenuAttack(4);
               return;
            case 110395:
               this.actmenuAttack(5);
               return;
            case 110396:
               this.actmenuAttack(6);
               return;
            case 110397:
               this.actmenuAttack(7);
               return;
            case 110398:
               this.actmenuAttack(8);
               return;
            case 110399:
               this.actmenuAttack(9);
               return;
            case 110441:
               this.doAddFriend();
               return;
            case 110451:
               actInputTeam();
               return;
            case 110452:
               actRefreshFindTeam();
               return;
            case 110471:
               actCreateTeam();
               return;
            case 110531:
               Item var55 = (Item)var2;
               Service.gI().useItemChangeMap(var55.indexUI, GameCanvas.af.b + 3);
               return;
            case 110561:
               GameCanvas.readPart();
               this.updateCommandForUI();
               return;
            case 110562:
               Item var54;
               doActionSaleOk(var54 = (Item)var2);
               return;
            case 110701:
               Service.gI().outParty();
               return;
            case 110702:
               Service.gI().lockParty(true);
               return;
            case 110703:
               Service.gI().lockParty(false);
               return;
            case 110721:
               Service.gI().saleItem(indexSelect, 1);
               return;
            case 110722:
               actionSale(Char.getMyChar().arrItemBag[indexSelect]);
               return;
            case 110723:
               Service.gI().saleItem(indexSelect, Char.getMyChar().arrItemBag[indexSelect].quantity);
               return;
            case 110771:
               var3 = (String)var2;
               GameCanvas.readPart();
               Service.gI().removeFriend((String)var3);
               return;
            case 110791:
               var3 = (String)var2;
               Service.gI().addParty((String)var3);
               return;
            case 110792:
               actSetDeleteFriend((String)(var3 = (String)var2));
               return;
            case 110801:
               Service.gI().moveMember(av);
               return;
            case 110802:
               Service.gI().changeTeamLeader(av);
               return;
            case 110803:
               var3 = (String)var2;
               Service.gI().addFriend((String)var3);
               return;
            case 110804:
               actBuyItemUILeft();
               return;
            case 110805:
               this.viewMemberClanInfo();
               return;
            case 110811:
               doSetKeySkill(Char.getMyChar().nClass.c[indexSelect]);
               return;
            case 110812:
               doSetOnScreenSkill(Char.getMyChar().nClass.c[indexSelect]);
               return;
            case 110821:
               Service.gI().itemBodyToBag(indexSelect + mj);
               return;
            case 110841:
               Service.gI().upPotential(indexTitle - 1, 1);
               this.setLCR();
               return;
            case 110842:
               this.doUpPotential();
               return;
            case 110851:
               Item var53 = (Item)var2;
               Service.gI().buyItem(var53.typeUI, var53.indexUI, 1);
               return;
            case 110852:
               Item var52;
               actionBuy(var52 = (Item)var2);
               return;
            case 110854:
               actTrangBiRight();
               return;
            case 110921:
               Item var51 = (Item)var2;
               Service.gI().buyItem(var51.typeUI, var51.indexUI, 1);
               return;
            case 110922:
               Item var6;
               actionBuy(var6 = (Item)var2);
               return;
            case 110923:
               this.actView((byte)16);
               return;
            case 110924:
               this.actView((byte)17);
               return;
            case 110925:
               this.actView((byte)18);
               return;
            case 110926:
               this.actView((byte)19);
               return;
            case 110981:
               this.upGrade();
               return;
            case 110991:
               gq = true;
               this.updateItemInfo(3, ci);
               return;
            case 111001:
               this.actUpgradeMaterialMoveOut();
               return;
            case 111031:
               if (ij) {
                  Service.gI().tinhluyen(cj, cb);
                  System.out.println(String.valueOf(vCharInMap.size()));
                  return;
               }

               if (ik) {
                  Service.gI().dichchuyen(cj, cb);
                  return;
               }

               if (il) {
                  Service.gI().ngockham((byte)1, (Item)null, cj, cb);
                  return;
               }

               if (in) {
                  Service.gI().ngockham((byte)2, (Item)null, cj, (Item[])null);
                  return;
               }

               if (io) {
                  Service.gI().ngockham((byte)3, (Item)null, cj, (Item[])null);
                  return;
               }

               return;
            case 111071:
               this.actUpPearlMoveOut();
               return;
            case 111101:
               Item var70 = getItemFocus(4);
               Service.gI().itemBoxToBag(var70.indexUI);
               return;
            case 120051:
               ChatTab var8 = (ChatTab)var2;
               ChatManager.gI().a.removeElement(var8);
               if (ChatManager.gI().b > ChatManager.gI().a.size() - 1) {
                  ChatManager.gI().switchToPreviousTab();
               }

               if (ChatManager.gI().getCurrentChatTab() != null) {
                  this.openUIChatTab();
                  return;
               }

               ChatTextField.update().b = false;
               this.resetButton();
               return;
            case 120061:
               ChatManager.c = !ChatManager.c;
               GameCanvas.actRemoveWaitAcceptFriend(TextGame.om + (ChatManager.c ? TextGame.aq : TextGame.ar));
               return;
            case 120062:
               ChatManager.d = !ChatManager.d;
               GameCanvas.actRemoveWaitAcceptFriend(TextGame.on + (ChatManager.d ? TextGame.aq : TextGame.ar));
               return;
            case 120071:
               this.pc = 2;
               if (GameCanvas.am.a.getTemplate().equals("")) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.jr);
                  return;
               }

               if (GameCanvas.am.b.getTemplate().equals("")) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.js);
                  return;
               }

               this.pd = "Loại thẻ: " + GameCanvas.am.a.getTemplate();
               this.pd = this.pd + ", Mệnh giá: " + GameCanvas.am.b.getTemplate();
               GameCanvas.readPart();
               this.doShowErrorInput();
               return;
            case 120072:
               if (GameCanvas.am.a.getTemplate().equals("")) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.jt);
                  return;
               }

               if (GameCanvas.am.b.getTemplate().equals("")) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.ju);
                  return;
               }

               this.pd = this.pd + ", Số seri: " + GameCanvas.am.a.getTemplate();
               this.pd = this.pd + ", Khoảng thời gian nạp: " + GameCanvas.am.b.getTemplate();
               Service.gI().adminChat(this.pd);
               GameCanvas.readPart();
               return;
            case 120081:
               GameCanvas.al.a.setMaxTextLenght(11);
               GameCanvas.al.show(TextGame.oy, new Command1("OK", (IActionListener)null, 120082, null), 1);
               return;
            case 120082:
               if ((var3 = GameCanvas.al.a.getTemplate()).equals("")) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.oz);
                  return;
               }

               Service.gI().adminChat("Số điện thoại đăng ký: " + var3);
               GameCanvas.readPart();
               return;
            case 130011:
               Npc var63 = (Npc)var2;
               Service.gI().getTask(var63.npcTemplate.npcTemplateId, 0, -1);
               var63.f = null;
               this.resetButton();
               return;
            case 130012:
               Npc var7;
               (var7 = (Npc)var2).f = null;
               this.resetButton();
               return;
            case 130021:
               actBuy((byte)32);
               return;
            case 130022:
               this.actBuys((byte)32);
               return;
            case 140011:
               Service.gI().upSkill(Char.getMyChar().nClass.c[indexSelect].id, 1);
               this.setLCR();
               return;
            case 140012:
               this.doUpSkill();
               return;
            case 140041:
               GameCanvas.al.a.setMaxTextLenght(180);
               GameCanvas.al.show(TextGame.pg, new Command1(TextGame.dc, GameCanvas.instance, 88832, null), 0);
               return;
            case 140042:
               Service.gI().clanUpLevel();
               return;
            case 140043:
               GameCanvas.al.show(TextGame.ph, new Command1(TextGame.dc, GameCanvas.instance, 88834, null), 0);
               return;
            case 140044:
               Service.gI().unlockClanItem();
               return;
            case 140071:
               av = 0;
               indexSelect = 0;
               ba.clear();
               gr = !gr;
               sortClan();
               return;
            case 140072:
               av = 0;
               indexSelect = 0;
               ba.clear();
               gs = !gs;
               sortClan();
               return;
            case 140081:
               Service.gI().outClan();
               GameCanvas.readPart();
               return;
            case 140091:
               Service.gI().changeClanType(((Member)vClan.elementAt(av)).d, 3);
               return;
            case 140092:
               Service.gI().changeClanType(((Member)vClan.elementAt(av)).d, 2);
               return;
            case 140093:
               GameCanvas.startYesNoDlg(TextGame.ke, new Command1(TextGame.bh, 1400931), new Command1(TextGame.bu, 1));
               return;
            case 140094:
               GameCanvas.startYesNoDlg(TextGame.kf, new Command1(TextGame.bh, 1400941), new Command1(TextGame.bu, 1));
               return;
            case 140095:
               Member var50 = (Member)vClan.elementAt(av);
               Service.gI().inviteClanDun(var50.d);
               return;
            case 140096:
               (var4 = new MyVector()).addElement(new Command1(TextGame.qu, 1400961));
               var4.addElement(new Command1(TextGame.qv, 1400962));
               GameCanvas.af.startAt(var4);
               return;
            case 140101:
               Item var12;
               (var12 = new Item()).template = ItemTemplates.getPart((short)0);
               var12.expires = -1L;
               this.updateItemInfo(39, var12);
               return;
            case 140131:
               GameCanvas.startYesNoDlg(TextGame.ls, new Command1(TextGame.bh, 140132), new Command1(TextGame.bu, 1));
               return;
            case 140132:
               actConvertUpgrade();
               return;
            case 140151:
               this.actItemUpgradeMoveOut();
               return;
            case 140161:
               this.updateItemInfo(3, ce[2]);
               return;
            case 140191:
               actBuy((byte)34);
               return;
            case 140192:
               this.actBuys((byte)34);
               return;
            case 140221:
               actBuy((byte)35);
               return;
            case 140222:
               this.actBuys((byte)35);
               return;
            case 150021:
               GameCanvas.readEfect();
               var1 = 0;

               try {
                  var1 = Integer.parseInt(this.jd.getTemplate());
               } catch (Exception var20) {
               }

               Service.gI().sendToSaleItem(ck, var1);
               return;
            case 150411:
               this.ix = 0;
               this.iy = 0;
               if (this.iw == 0) {
                  this.iw = 1;
               } else if (this.iw == 1) {
                  this.iw = 2;
               } else if (this.iw == 2) {
                  this.iw = 1;
               }

               this.sortItemStand();
               return;
            case 150412:
               this.ix = 0;
               this.iw = 0;
               if (this.iy == 0) {
                  this.iy = 1;
               } else if (this.iy == 1) {
                  this.iy = 2;
               } else if (this.iy == 2) {
                  this.iy = 1;
               }

               this.sortItemStand();
               return;
            case 150413:
               this.iw = 0;
               this.iy = 0;
               if (this.ix == 0) {
                  this.ix = 1;
               } else if (this.ix == 1) {
                  this.ix = 2;
               } else if (this.ix == 2) {
                  this.ix = 1;
               }

               this.sortItemStand();
               return;
            case 150421:
               GameCanvas.readPart();
               Service.gI().buyItemAuction(cf[indexSelect].a.itemId);
               return;
            case 151301:
               Service.gI().sendCatkeo(Char.getMyChar().mobFocus.getTemplate().e);
               return;
            case 909090:
               this.doOpenUI(38);
               return;
            case 1100011:
               this.doBag();
               return;
            case 1100012:
               this.doskill();
               return;
            case 1100013:
               this.doTiemnangMe();
               return;
            case 1100014:
               this.doInfo();
               return;
            case 1100015:
               this.doTrangbi();
               return;
            case 1100016:
               this.doThucuoi();
               return;
            case 1100017:
               this.doBiJuu();
               return;
            case 1100032:
               this.doShowTaskUI();
               return;
            case 1100033:
               domenuClan();
               return;
            case 1100034:
               domenuLucky_Draw();
               return;
            case 1100041:
               actMenu41();
               return;
            case 1100061:
               this.doShowFindTeamUI();
               return;
            case 1100062:
               this.doShowTeamUI();
               return;
            case 1100063:
               this.doShowFriendUI();
               return;
            case 1100064:
               this.doShowEnemiesUI();
               return;
            case 1100065:
               actsubMenuOrder();
               return;
            case 1100067:
               actConvert_HanhTrang();
               return;
            case 1100068:
               this.doOpenUI(40);
               return;
            case 1100181:
               GameCanvas.startYesNoDlg(TextGame.d, new Command1(TextGame.sg, 1100182), new Command1(TextGame.bu, GameCanvas.instance, 8882, null));
               return;
            case 1100182:
               GameCanvas.aj = null;
               GameCanvas.ah.switchToMe(true);
               return;
            case 1103991:
               this.actmenuAttack(10);
               return;
            case 1107921:
               var3 = (String)var2;
               GameCanvas.readPart();
               Service.gI().removeFriend((String)var3);
               actRemoveWaitAcceptFriend((String)var3);
               return;
            case 1107931:
               var3 = (String)var2;
               Service.gI().addFriend((String)var3);
               return;
            case 1107932:
               actRemoveWaitAcceptFriend((String)(var3 = (String)var2));
               return;
            case 1108041:
               var3 = (String)var2;
               Service.gI().viewInfo((String)var3, 0);
               gI().resetButton();
               return;
            case 1400343:
               if (av >= 0 && av < vCharInMap.size()) {
                  Char var19 = (Char)vCharInMap.elementAt(av);
                  if (var19 != null && var19 != Char.getMyChar()) {
                     Char.move(var19.cx1, TileMap.findStandY(var19.cx1, var19.cy1));
                     Char.getMyChar().charFocus = var19;
                     Code.popup_chat("Dịch chuyển tới " + var19.cName);
                  }
               }

               ic = false;
               this.resetButton();
               return;
            case 1400931:
               Service.gI().changeClanType(((Member)vClan.elementAt(av)).d, 0);
               GameCanvas.readPart();
               return;
            case 1400941:
               Service.gI().moveOutClan(((Member)vClan.elementAt(av)).d);
               GameCanvas.readPart();
               return;
            case 1400961:
               Member var5 = (Member)vClan.elementAt(av);
               Service.gI().inviteClanBattlefield(var5.d);
               return;
            case 1400962:
               Service.gI().inviteClanBattlefieldAll();
               return;
            case 11000651:
               actsubMenuOrder_PK(1);
               return;
            case 11000652:
               actsubMenuOrder_PK(2);
               return;
            case 11000653:
               actsubMenuOrder_PK(3);
               return;
            case 11000661:
               aw = 0;
               this.doShowClan();
               return;
            case 11000662:
               aw = 1;
               this.doShowClan();
               Service.gI().requestClanMember();
               return;
            case 11000663:
               aw = 2;
               this.doShowClan();
               Service.gI().requestClanItem();
               return;
            case 11000664:
               aw = 3;
               this.doShowClan();
               Service.gI().requestClanLog();
               return;
            case 11000665:
               if (cl = !cl) {
                  RMS.saveRMSInt(Char.getMyChar().cName + "vci", 1);
                  return;
               }

               RMS.saveRMSInt(Char.getMyChar().cName + "vci", 0);
               return;
            case 11000666:
               aw = 4;
               this.doShowClan();
               Service.gI().requestClanItem();
               return;
            case 11000671:
               GameCanvas.startYesNoDlg(TextGame.ow, 88836, null, 8882, null);
               return;
            case 11000672:
               GameCanvas.al.a.setMaxTextLenght(6);
               GameCanvas.al.show(TextGame.ox, new Command1(TextGame.dc, GameCanvas.instance, 88837, null), 1);
               return;
            case 11000673:
               GameCanvas.am.setTitle(TextGame.pd, TextGame.pe);
               GameCanvas.am.a.setMaxTextLenght(6);
               GameCanvas.am.b.setMaxTextLenght(6);
               GameCanvas.am
                  .show(
                     TextGame.ox, new Command1(TextGame.ah, GameCanvas.instance, 8882, null), new Command1(TextGame.dc, GameCanvas.instance, 88838, null), 1, 1
                  );
               return;
            case 11000674:
               GameCanvas.al.a.setMaxTextLenght(6);
               GameCanvas.al.show(TextGame.ox, new Command1(TextGame.dc, GameCanvas.instance, 88839, null), 1);
               return;
         }
      }
   }

   private void actDichChuyenTrangBiLeft() {
      try {
         if (Char.getMyChar().arrItemBag[indexSelect].template.id == 454) {
            if (cb == null) {
               cb = new Item[24];
            }

            for (int var1 = 0; var1 < cb.length; var1++) {
               if (var1 == 20) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.jo);
                  return;
               }

               if (cb[var1] == null) {
                  cb[var1] = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
                  super.a = super.b = null;
                  this.updateCommandForUI();
                  return;
               }
            }
         } else if (Char.getMyChar().arrItemBag[indexSelect].upgrade > 11) {
            if (cj == null) {
               cj = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
            } else {
               Item var3 = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
               Char.getMyChar().arrItemBag[cj.indexUI] = cj;
               cj = var3;
            }

            Service.gI().requestItemInfo(cj.typeUI, cj.indexUI);
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.rt);
         }
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   private void actTinhLuyenMoveOut() {
      Item var1 = getItemFocus(44);
      cb[indexSelect] = null;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private static void doAutoSelect() {
      switch (av) {
         case 0:
            Char.dunghp = !Char.dunghp;
            if (ei == 1) {
               Char.dunghp = false;
               InfoMe.addInfo(TextGame.rf, 20, mFont.j);
               return;
            }
         case 1:
            Char.dungmp = !Char.dungmp;
            if (ei == 1) {
               Char.dungmp = false;
               InfoMe.addInfo(TextGame.rf, 20, mFont.j);
               return;
            }
         case 2:
            Char.dungthucan = !Char.dungthucan;
            if (ei == 1) {
               Char.dungthucan = false;
               InfoMe.addInfo(TextGame.rf, 20, mFont.j);
               return;
            }
         case 3:
            Char.dunghotro = !Char.dunghotro;
            return;
         case 4:
            Char.nhat_yen = !Char.nhat_yen;
            return;
         case 5:
            Char.nhat_hpmp = !Char.nhat_hpmp;
            return;
         case 6:
            Char.nhat_da = !Char.nhat_da;
            return;
         case 7:
            Char.luyen_da = !Char.luyen_da;
            return;
         case 8:
            Char.nhat_tbi = !Char.nhat_tbi;
            return;
         case 9:
            Char.nhat_vpnv = !Char.nhat_vpnv;
            return;
         case 10:
            Char.nhat_svc = !Char.nhat_svc;
            return;
         case 11:
            Char.remap = !Char.remap;
            return;
         case 12:
            Char.automuathucan = !Char.automuathucan;
            return;
         case 13:
            Char.tusathetmp = !Char.tusathetmp;
            return;
         case 14:
            Char.reconnect = !Char.reconnect;
            return;
         case 15:
            Char.chuyenmap = !Char.chuyenmap;
            return;
         case 16:
            Char.santatl = !Char.santatl;
            return;
         case 17:
            Char.quaithuong = !Char.quaithuong;
            return;
         case 18:
            Char.quaitinhanh = !Char.quaitinhanh;
            return;
         case 19:
            Char.quaithulinh = !Char.quaithulinh;
            return;
         case 20:
            Char.nepk = !Char.nepk;
            return;
         case 21:
            Char.danhtheonhom = !Char.danhtheonhom;
            return;
         case 22:
            Char.autottt = !Char.autottt;
            return;
         case 23:
            Char.autottc = !Char.autottc;
            return;
         case 24:
            Char.autocl = !Char.autocl;
            return;
         case 25:
            Char.automuacl = !Char.automuacl;
            return;
         case 26:
            Char.dung_pthan = !Char.dung_pthan;
            return;
      }
   }

   private void doviewCardsInfo() {
      if (cg != null) {
         Item var1;
         (var1 = new Item()).template = ItemTemplates.getPart(cg[indexSelect]);
         this.updateItemInfo(38, var1);
      }
   }

   private void sortItemStand() {
      if (this.ix != 0 || this.iw != 0 || this.iy != 0) {
         for (int var1 = 0; var1 < cf.length - 1; var1++) {
            for (int var2 = var1 + 1; var2 < cf.length; var2++) {
               if (this.iw == 1) {
                  if (cf[var1].b < cf[var2].b) {
                     ItemStands var3 = cf[var1];
                     cf[var1] = cf[var2];
                     cf[var2] = var3;
                  }
               } else if (this.iw == 2 && cf[var1].b > cf[var2].b) {
                  ItemStands var4 = cf[var1];
                  cf[var1] = cf[var2];
                  cf[var2] = var4;
               }

               if (this.iy == 1) {
                  if (!cf[var1].a.template.name.equals(cf[var2].a.template.name) && cf[var1].a.template.name.compareTo(cf[var2].a.template.name) > 0) {
                     ItemStands var5 = cf[var1];
                     cf[var1] = cf[var2];
                     cf[var2] = var5;
                  }
               } else if (this.iy == 2
                  && !cf[var1].a.template.name.equals(cf[var2].a.template.name)
                  && cf[var1].a.template.name.compareTo(cf[var2].a.template.name) < 0) {
                  ItemStands var6 = cf[var1];
                  cf[var1] = cf[var2];
                  cf[var2] = var6;
               }

               if (this.ix == 1) {
                  if (cf[var1].a.template.level < cf[var2].a.template.level) {
                     ItemStands var7 = cf[var1];
                     cf[var1] = cf[var2];
                     cf[var2] = var7;
                  }
               } else if (this.ix == 2 && cf[var1].a.template.level > cf[var2].a.template.level) {
                  ItemStands var8 = cf[var1];
                  cf[var1] = cf[var2];
                  cf[var2] = var8;
               }
            }
         }
      }
   }

   private static void domenuSortItemStand() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.qb, 150411));
      var0.addElement(new Command1(TextGame.qd, 150412));
      var0.addElement(new Command1(TextGame.qc, 150413));
      GameCanvas.af.startAt(var0);
   }

   private static void domenuItemStand() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bd, 15041));
      var0.addElement(new Command1(TextGame.bs, 15042));
      GameCanvas.af.startAt(var0);
   }

   private void doStandToBag() {
      Char.getMyChar().arrItemBag[ck.indexUI] = ck;
      ck = null;
      super.a = super.b = null;
   }

   private static void doBagToStand() {
      Item var0;
      if ((var0 = Char.getMyChar().arrItemBag[indexSelect]) != null) {
         if (var0.isLock || var0.isExpires) {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.jg);
         } else if (ck == null) {
            ck = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
         } else {
            var0 = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
            Char.getMyChar().arrItemBag[ck.indexUI] = ck;
            ck = var0;
         }
      }
   }

   private static void actClanStoreBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 140191));
      var0.addElement(new Command1(TextGame.bt, 140192));
      GameCanvas.af.startAt(var0);
   }

   private static void domenuErrorAdim() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.az, (IActionListener)null, 120081, null));
      var0.addElement(new Command1(TextGame.ba, (IActionListener)null, 12007, null));
      GameCanvas.af.startAt(var0);
   }

   private void doShowErrorInput() {
      if (this.pc == 1) {
         GameCanvas.am.setTitle(TextGame.pn, TextGame.pm);
         GameCanvas.am
            .show(TextGame.pj, new Command1(TextGame.ah, GameCanvas.gI(), 8882, null), new Command1(TextGame.bb, (IActionListener)null, 120071, null), 0, 0);
      } else {
         GameCanvas.am.setTitle(TextGame.po, TextGame.pp);
         GameCanvas.am
            .show(TextGame.pk, new Command1(TextGame.ah, GameCanvas.gI(), 8882, null), new Command1(TextGame.bx, (IActionListener)null, 120072, null), 0, 0);
      }
   }

   public static void actRemoveWaitAcceptFriend(String var0) {
      for (int var1 = 0; var1 < vFriend.size(); var1++) {
         Friend var2;
         if ((var2 = (Friend)vFriend.elementAt(var1)).a.equals(var0) && var2.b == 4) {
            vFriend.removeElementAt(var1);
            break;
         }
      }

      for (int var3 = 0; var3 < vFriendWait.size(); var3++) {
         if (((Friend)vFriendWait.elementAt(var3)).a.equals(var0)) {
            vFriendWait.removeElementAt(var3);
            return;
         }
      }
   }

   private static void actConvertMoveOut() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.nv[0] + ": " + (gr ? TextGame.ar : TextGame.aq), 140071));
      var0.addElement(new Command1(TextGame.nw, 140072));
      GameCanvas.af.startAt(var0);
   }

   private static void Convert() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.nv[0] + ": " + (gr ? TextGame.ar : TextGame.aq), 140071));
      GameCanvas.af.startAt(var0);
   }

   private static void domenuFriendLeft() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.ob, 110441));
      var0.addElement(new Command1(TextGame.nv[0] + ": " + (gr ? TextGame.ar : TextGame.aq), 140071));
      GameCanvas.af.startAt(var0);
   }

   private static void actConvert_HanhTrang() {
      MyVector var0 = new MyVector();
      if (ei == 0) {
         var0.addElement(new Command1(TextGame.au, 11000671));
      } else if (ei == 1) {
         var0.addElement(new Command1(TextGame.an, 11000672));
      }

      if (ei == 1 || ei == 2) {
         var0.addElement(new Command1(TextGame.pc, 11000674));
         var0.addElement(new Command1(TextGame.pb, 11000673));
      }

      GameCanvas.af.startAt(var0);
   }

   private static void actStoreFashionBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.ng, 110471));
      var0.addElement(new Command1(TextGame.nr[4], 1100061));
      GameCanvas.af.startAt(var0);
   }

   private static void actConvertUpgrade() {
      GameCanvas.readPart();
      Service.gI().doConvertUpgrade(ce[0].indexUI, ce[1].indexUI, ce[2].indexUI);
   }

   private static void domenuClanNotice() {
      MyVector var0 = new MyVector();
      if (Char.getMyChar().ctypeClan == 3 || Char.getMyChar().ctypeClan == 4) {
         if (indexTitle == 1) {
            var0.addElement(new Command1(TextGame.nv[8], 140044));
         }

         var0.addElement(new Command1(TextGame.nv[2], 140041));
         var0.addElement(new Command1(TextGame.nv[5], 140042));
         if (Char.getMyChar().ctypeClan == 4) {
            var0.addElement(new Command1(TextGame.nv[4], 140043));
         }

         var0.addElement(new Command1(TextGame.nb[10] + ": " + (cl ? TextGame.ar : TextGame.aq), 11000665));
      }

      GameCanvas.af.startAt(var0);
   }

   private static void doa() {
      Party var0;
      if ((var0 = (Party)vPtMap.elementAt(av)) != null && !Char.getMyChar().cName.equals(var0.d)) {
         MyVector var1;
         (var1 = new MyVector()).addElement(new Command1(TextGame.nb[6], 1108041, var0.d));
         var1.addElement(new Command1(TextGame.bw, 12002, var0.d));
         var1.addElement(new Command1(TextGame.nx[2], 110803, var0.d));
         GameCanvas.af.startAt(var1);
      }
   }

   private static void domenuClanPermission() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.nm, 110452));
      if (vPtMap.size() > 0) {
         var0.addElement(new Command1(TextGame.nl, 110451));
      }

      GameCanvas.af.startAt(var0);
   }

   private static void doMenuClanMember() {
      Member var0 = (Member)vClan.elementAt(av);
      MyVector var1;
      (var1 = new MyVector()).addElement(new Command1(TextGame.nt[1], 140091, var0.d));
      var1.addElement(new Command1(TextGame.nt[2], 140092, var0.d));
      GameCanvas.af.startAt(var1);
   }

   private void viewMemberClanInfo() {
      Member var1;
      if (av >= 0 && av < vClan.size() && (var1 = getSelectedClanMember()) != null && !var1.d.equals("")) {
         Service.gI().viewInfo(var1.d, 0);
         ie = false;
         gI().resetButton();
      }
   }

   private void domenuClanLeader() {
      Member var1 = getSelectedClanMember();
      MyVector var2 = new MyVector();
      if (Char.getMyChar().ctypeClan == 4) {
         if (var1.c != 4) {
            if (var1.c != 3 && var1.c != 2) {
               var2.addElement(new Command1(TextGame.oo, 14009, var1.d));
            } else {
               var2.addElement(new Command1(TextGame.op, 140093, var1.d));
            }

            if (TileMap.mapID != 98 && TileMap.mapID != 104) {
               var2.addElement(new Command1(TextGame.nv[6], 140095, var1.d));
            } else {
               var2.addElement(new Command1(TextGame.nv[7], 140096, var1.d));
            }

            var2.addElement(new Command1(TextGame.oq, 140094, var1.d));
         }

         var2.addElement(new Command1(TextGame.av, 14007));
      } else if (Char.getMyChar().ctypeClan == 3) {
         if (var1.c != 4 && !var1.d.equals(Char.getMyChar().cName)) {
            var2.addElement(new Command1(TextGame.oq, 140094, var1.d));
            if (TileMap.mapID != 98 && TileMap.mapID != 104) {
               var2.addElement(new Command1(TextGame.nv[6], 140095, var1.d));
            } else {
               var2.addElement(new Command1(TextGame.nv[7], 140096, var1.d));
            }
         }

         var2.addElement(new Command1(TextGame.av, 14007));
         var2.addElement(new Command1(TextGame.nv[1], 14008, var1.d));
      } else {
         var2.addElement(new Command1(TextGame.av, 14007));
         var2.addElement(new Command1(TextGame.nv[1], 14008, var1.d));
      }

      GameCanvas.af.startAt(var2);
   }

   private static boolean isHaveVanBienLenh() {
      for (int var0 = 0; var0 < Char.getMyChar().arrItemBag.length; var0++) {
         Item var1;
         if ((var1 = Char.getMyChar().arrItemBag[var0]) != null && var1.template.id == 279 && var1.template.level <= Char.getMyChar().cLevel) {
            return true;
         }
      }

      return false;
   }

   private static void actSetClanCommand(String var0) {
      MyVector var1;
      (var1 = new MyVector()).addElement(new Command1(TextGame.nb[6], 110805));
      var1.addElement(new Command1(TextGame.bw, 12002, var0));
      var1.addElement(new Command1(TextGame.oa, 110791, var0));
      var1.addElement(new Command1(TextGame.ac, 14020, var0));
      var1.addElement(new Command1(TextGame.nx[2], 110803, var0));
      GameCanvas.af.startAt(var1);
   }

   private void doShowClan() {
      ie = true;
      ifa = true;
      gs = false;
      this.mm = this.mn = null;
      setPopupSize(175, 200);
      this.updateCommandForUI();
      super.c = this.ne;
      Service.gI().requestClanInfo();
   }

   private static void domenuClan() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.mh[0], 11000661));
      var0.addElement(new Command1(TextGame.mh[1], 11000662));
      var0.addElement(new Command1(TextGame.mh[2], 11000663));
      var0.addElement(new Command1(TextGame.mh[3], 11000664));
      var0.addElement(new Command1(TextGame.mh[4], 11000666));
      GameCanvas.af.startAt(var0);
   }

   private void clearCharFocus() {
      Char.getMyChar().charFocus = null;
      Char.fg = false;
      this.dm = -1;
      ic = false;
      this.resetButton();
   }

   private void doCharFocusList() {
      Char var1;
      if (!(var1 = (Char)vCharInMap.elementAt(av)).isNhanbanz()) {
         this.dm = var1.idChar;
         Char.getMyChar().mobFocus = null;
         Char.getMyChar().deFocusNPC();
         Char.getMyChar().itemFocus = null;
         Char.getMyChar();
         Char.fg = true;
         ic = false;
         Char.getMyChar().charFocus = var1;
      }

      this.resetButton();
   }

   private void actBuyItemLeft2() {
      if (aw == 0) {
         aw = 1;
      } else {
         aw = 0;
      }

      av = 0;
      this.gh = aw;
   }

   private static void actBuyItemUILeft() {
      Party var0;
      if ((var0 = (Party)vParty.elementAt(av)).f != null && var0.f != Char.getMyChar()) {
         Service.gI().viewInfo(var0.f.cName, 0);
         gw = false;
         gI().resetButton();
      }
   }

   private static void actBagMenuLeft() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bd, 110221));
      var0.addElement(new Command1(TextGame.bl, 11050));
      GameCanvas.af.startAt(var0);
   }

   private static void actBoxMenuLeft() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bd, 11048));
      var0.addElement(new Command1(TextGame.bk, 11049));
      GameCanvas.af.startAt(var0);
   }

   private void actgetLuyenThachItems() {
      if (Char.getMyChar().arrItemBag[indexSelect].template.type != 26
         && Char.getMyChar().arrItemBag[indexSelect].template.id != 455
         && Char.getMyChar().arrItemBag[indexSelect].template.id != 456) {
         if (Char.getMyChar().arrItemBag[indexSelect].template.id == 457) {
            GameCanvas.ak.setInfo(TextGame.rj, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         } else {
            GameCanvas.ak.setInfo(TextGame.rk, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         }
      } else {
         if (Char.getMyChar().arrItemBag[indexSelect].template.type == 26 && Char.getMyChar().arrItemBag[indexSelect].template.id < 10) {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.rn);
            return;
         }

         short var1 = 0;
         int var2 = 0;
         boolean var3 = bz[12] != null;

         for (int var4 = 0; var4 < bz.length; var4++) {
            if (bz[var4] != null && bz[var4].template.type != 26) {
               var1 = bz[var4].template.id;
               var2++;
            }
         }

         for (int var6 = 0; var6 < bz.length; var6++) {
            if (bz[var6] == null) {
               if (Char.getMyChar().arrItemBag[indexSelect].template.type == 26) {
                  if (bz[12] == null) {
                     bz[12] = Char.getMyChar().arrItemBag[indexSelect];
                     Char.getMyChar().arrItemBag[indexSelect] = null;
                  } else {
                     Item var5 = Char.getMyChar().arrItemBag[indexSelect];
                     Char.getMyChar().arrItemBag[indexSelect] = null;
                     Char.getMyChar().arrItemBag[bz[12].indexUI] = bz[12];
                     bz[12] = var5;
                  }
               } else if (var1 > 0 && Char.getMyChar().arrItemBag[indexSelect].template.id != var1) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.ro);
               } else if ((!var3 || var2 < 3) && var2 < 9) {
                  bz[var6] = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
               } else {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.rq);
               }

               super.a = super.b = null;
               this.updateCommandForUI();
               return;
            }
         }

         GameCanvas.ak.setInfo(TextGame.jo, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
      }

      GameCanvas.aj = GameCanvas.ak;
   }

   private void actUpPearlItems() {
      if (Char.getMyChar().arrItemBag[indexSelect].template.type != 26) {
         GameCanvas.ak.setInfo(TextGame.jh, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      } else {
         for (int var1 = 0; var1 < bz.length; var1++) {
            if (bz[var1] == null) {
               bz[var1] = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
               super.a = super.b = null;
               this.updateCommandForUI();
               return;
            }
         }

         GameCanvas.ak.setInfo(TextGame.jo, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      }
   }

   private void actUpPearlMoveOut() {
      Item var1 = getItemFocus(11);
      bz[indexSelect] = null;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private static void actLuyenThachSelect() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bj, 111071));

      for (int var1 = 0; var1 < bz.length; var1++) {
         if (bz[var1] != null) {
            var0.addElement(new Command1(TextGame.ev, 1600));
            break;
         }
      }

      GameCanvas.af.startAt(var0);
   }

   private static void actUpPearlSelect() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bj, 111071));

      for (int var1 = 0; var1 < bz.length; var1++) {
         if (bz[var1] != null) {
            var0.addElement(new Command1(TextGame.ev, 11062));
            break;
         }
      }

      GameCanvas.af.startAt(var0);
   }

   private void actSplitItemBag() {
      try {
         if (ij) {
            if (!Char.getMyChar().arrItemBag[indexSelect].isTypeBody()
               && !Char.getMyChar().arrItemBag[indexSelect].isTypeNgocKham()
               && Char.getMyChar().arrItemBag[indexSelect].template.id != 455
               && Char.getMyChar().arrItemBag[indexSelect].template.id != 456
               && Char.getMyChar().arrItemBag[indexSelect].template.id != 457) {
               GameCanvas.ak.setInfo(TextGame.rr, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
               GameCanvas.aj = GameCanvas.ak;
            } else if (Char.getMyChar().arrItemBag[indexSelect].template.id != 455
               && Char.getMyChar().arrItemBag[indexSelect].template.id != 456
               && Char.getMyChar().arrItemBag[indexSelect].template.id != 457) {
               Object var3 = null;

               for (int var1 = 0;
                  var1 < Char.getMyChar().arrItemBag[indexSelect].options.size()
                     && ((ItemOption)(var3 = (ItemOption)Char.getMyChar().arrItemBag[indexSelect].options.elementAt(var1))).c.a != 85;
                  var1++
               ) {
                  var3 = null;
               }

               if (var3 != null && ((ItemOption)var3).a >= 9) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.sa);
               } else {
                  if (cj == null) {
                     cj = Char.getMyChar().arrItemBag[indexSelect];
                     Char.getMyChar().arrItemBag[indexSelect] = null;
                  } else {
                     Item var4 = Char.getMyChar().arrItemBag[indexSelect];
                     Char.getMyChar().arrItemBag[indexSelect] = null;
                     Char.getMyChar().arrItemBag[cj.indexUI] = cj;
                     cj = var4;
                  }

                  Service.gI().requestItemInfo(cj.typeUI, cj.indexUI);
               }
            } else {
               if (cb == null) {
                  cb = new Item[24];
               }

               for (int var2 = 0; var2 < cb.length; var2++) {
                  if (cb[var2] == null) {
                     cb[var2] = Char.getMyChar().arrItemBag[indexSelect];
                     Char.getMyChar().arrItemBag[indexSelect] = null;
                     super.a = super.b = null;
                     this.updateCommandForUI();
                     return;
                  }

                  if (var2 == cb.length - 1) {
                     GameCanvas.actRemoveWaitAcceptFriend(TextGame.jo);
                  }
               }
            }
         } else if (Char.getMyChar().arrItemBag[indexSelect].isTypeBody() && Char.getMyChar().arrItemBag[indexSelect].upgrade > 0) {
            if (cj == null) {
               cj = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
            } else {
               Item var12 = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
               Char.getMyChar().arrItemBag[cj.indexUI] = cj;
               cj = var12;
            }

            if (cj != null) {
               int var10 = 0;
               if (cj.isTypeClothe()) {
                  for (int var6 = 0; var6 < cj.upgrade; var6++) {
                     var10 += cy[var6];
                  }
               } else if (cj.isTypeAdorn()) {
                  for (int var7 = 0; var7 < cj.upgrade; var7++) {
                     var10 += cz[var7];
                  }
               } else if (cj.isTypeStack()) {
                  for (int var8 = 0; var8 < cj.upgrade; var8++) {
                     var10 += da[var8];
                  }
               }

               var10 /= 2;
               int var9 = 0;
               cb = new Item[24];

               for (int var13 = cx.length - 1; var13 >= 0; var13--) {
                  if (var10 >= cx[var13]) {
                     cb[var9] = new Item();
                     cb[var9].typeUI = 3;
                     cb[var9].template = ItemTemplates.getPart((short)var13);
                     cb[var9].isLock = cj.isLock;
                     cb[var9].expires = -1L;
                     var10 -= cx[var13];
                     var13++;
                     var9++;
                  }
               }
            }

            super.a = super.b = null;
            this.updateCommandForUI();
         } else {
            GameCanvas.ak.setInfo(TextGame.jm, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
            GameCanvas.aj = GameCanvas.ak;
         }
      } catch (Exception var5) {
         GameCanvas.ak.setInfo(TextGame.rr, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      }
   }

   private void actSplitItem() {
      MyVector var1;
      (var1 = new MyVector()).addElement(this.mx);
      if (cj != null) {
         var1.addElement(new Command1(TextGame.ev, 111031));
      }

      GameCanvas.af.startAt(var1);
   }

   private void actUpgrade_HanhTrang() {
      if (Char.getMyChar().arrItemBag[indexSelect].isTypeBody()) {
         if (Char.getMyChar().arrItemBag[indexSelect].template.level >= 10 && Char.getMyChar().arrItemBag[indexSelect].template.type < 10) {
            if (Char.getMyChar().arrItemBag[indexSelect].upgrade >= Char.getMyChar().arrItemBag[indexSelect].getUpMax()) {
               GameCanvas.ak.setInfo(TextGame.jl, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
               GameCanvas.aj = GameCanvas.ak;
            } else {
               if (ci == null) {
                  ci = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
               } else {
                  Item var1 = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
                  Char.getMyChar().arrItemBag[ci.indexUI] = ci;
                  ci = var1;
               }

               super.a = super.b = null;
               this.updateCommandForUI();
            }
         } else {
            GameCanvas.ak.setInfo(TextGame.jk, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
            GameCanvas.aj = GameCanvas.ak;
         }
      } else if (Char.getMyChar().arrItemBag[indexSelect].template.type != 26 && Char.getMyChar().arrItemBag[indexSelect].template.type != 28) {
         GameCanvas.ak.setInfo(TextGame.ji, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      } else {
         if (Char.getMyChar().arrItemBag[indexSelect].template.type == 28) {
            for (int var4 = 0; var4 < ca.length; var4++) {
               if (ca[var4] != null && ca[var4].template.type == 28) {
                  Item var2 = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
                  int var3 = ca[var4].indexUI;
                  Char.getMyChar().arrItemBag[var3] = ca[var4];
                  ca[var4] = var2;
                  return;
               }
            }
         }

         for (int var5 = 0; var5 < ca.length; var5++) {
            if (ca[var5] == null) {
               ca[var5] = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
               super.a = super.b = null;
               this.updateCommandForUI();
               return;
            }
         }

         GameCanvas.ak.setInfo(TextGame.jo, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      }
   }

   private void putItemToSlot(int var1) {
      if (ce[var1] == null) {
         ce[var1] = Char.getMyChar().arrItemBag[indexSelect];
         Char.getMyChar().arrItemBag[indexSelect] = null;
      } else {
         Item var2 = Char.getMyChar().arrItemBag[indexSelect];
         Char.getMyChar().arrItemBag[indexSelect] = null;
         int var3 = ce[var1].indexUI;
         Char.getMyChar().arrItemBag[var3] = ce[var1];
         ce[var1] = var2;
      }

      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void actConvertSelectItem() {
      if (Char.getMyChar().arrItemBag[indexSelect].isTypeBody()) {
         if (Char.getMyChar().arrItemBag[indexSelect].upgrade > 0) {
            this.putItemToSlot(0);
         } else {
            this.putItemToSlot(1);
         }
      } else if (Char.getMyChar().arrItemBag[indexSelect].template.id != 269
         && Char.getMyChar().arrItemBag[indexSelect].template.id != 270
         && Char.getMyChar().arrItemBag[indexSelect].template.id != 271) {
         GameCanvas.ak.setInfo(TextGame.jj, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      } else {
         this.putItemToSlot(2);
      }
   }

   private void actItemUpgradeMoveOut() {
      Item var1 = null;
      var1 = ce[2];
      ce[2] = null;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void takeBackItemSlot() {
      Item var1 = null;
      var1 = ce[indexSelect];
      ce[indexSelect] = null;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void actUpgradeMaterialMoveOut() {
      Item var1 = getItemFocus(10);
      ca[indexSelect] = null;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private static void actUpgradeBag() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bj, 111001));
      if (ci != null) {
         for (int var1 = 0; var1 < ca.length; var1++) {
            if (ca[var1] != null) {
               var0.addElement(new Command1(TextGame.ev, 110981));
               break;
            }
         }
      }

      GameCanvas.af.startAt(var0);
   }

   private void actUpgradeLeft() {
      MyVector var1;
      (var1 = new MyVector()).addElement(this.mw);

      for (int var2 = 0; var2 < ce.length; var2++) {
         if (ce[var2] == null) {
            super.a = null;
            break;
         }

         if (var2 == ce.length - 1) {
            var1.addElement(new Command1(TextGame.ev, 140131));
         }
      }

      GameCanvas.af.startAt(var1);
   }

   private void actUpgradeItemLeft() {
      MyVector var1;
      (var1 = new MyVector()).addElement(this.mv);

      for (int var2 = 0; var2 < ca.length; var2++) {
         if (ca[var2] != null) {
            var1.addElement(new Command1(TextGame.ev, 110981));
            break;
         }
      }

      GameCanvas.af.startAt(var1);
   }

   private static void actBuyLeft(Item var0) {
      MyVector var1;
      (var1 = new MyVector()).addElement(new Command1(TextGame.bs, 110921, var0));
      var1.addElement(new Command1(TextGame.bt, 110922, var0));
      GameCanvas.af.startAt(var1);
   }

   private static void actTrangBiRight() {
      av = 0;
      ba.clear();
      if (jt == 0) {
         jt = 1;
      } else {
         jt = 0;
      }
   }

   private void actCloseViewInfoMe() {
      aw = 0;
      cr = false;
      super.a = this.ka;
      super.c = this.ge;
      super.b = null;
      System.gc();
      this.resetButton();
      this.doMenuInforMe();
   }

   private static void actBuyQuanNam() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110851));
      var0.addElement(new Command1(TextGame.bt, 110852));
      GameCanvas.af.startAt(var0);
   }

   private static void actdoUpPoint() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.cy, 110841));
      var0.addElement(new Command1(TextGame.cz, 110842));
      GameCanvas.af.startAt(var0);
   }

   private static void actTrangBiSelect() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.kd, 110821));
      if (!GameCanvas.g) {
         if (mj == 0) {
            var0.addElement(new Command1(TextGame.sj, 2003));
         } else {
            var0.addElement(new Command1(TextGame.si, 2003));
         }
      }

      GameCanvas.af.startAt(var0);
   }

   private static void actdoGan() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.ps[0], 110811));
      var0.addElement(new Command1(TextGame.ps[1], 110812));
      GameCanvas.af.startAt(var0);
   }

   private static void actSetPartyCommand(String var0) {
      MyVector var1;
      (var1 = new MyVector()).addElement(new Command1(TextGame.nx[0], 110801));
      var1.addElement(new Command1(TextGame.nx[1], 110802));
      var1.addElement(new Command1(TextGame.nx[2], 110803, var0));
      var1.addElement(new Command1(TextGame.nb[7], 12002, var0));
      var1.addElement(new Command1(TextGame.nb[6], 110804));
      GameCanvas.af.startAt(var1);
   }

   private static void actdoKyNang() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.cy, 140011));
      var0.addElement(new Command1(TextGame.cz, 140012));
      GameCanvas.af.startAt(var0);
   }

   private static void actSetDeleteFriend(String var0) {
      GameCanvas.startYesNoDlg(TextGame.od, new Command1(TextGame.bh, 1107921, var0), new Command1(TextGame.bu, 1));
   }

   private static void actSetFriendCommand() {
      Friend var0 = (Friend)vFriend.elementAt(av);
      MyVector var1;
      (var1 = new MyVector()).addElement(new Command1(TextGame.nb[6], 1108041, var0.a));
      var1.addElement(new Command1(TextGame.bw, 12002, var0.a));
      if (var0.b == 4) {
         var1.addElement(new Command1(TextGame.dc, 1107931, var0.a));
         var1.addElement(new Command1(TextGame.dd, 1107932, var0.a));
      } else {
         var1.addElement(new Command1(TextGame.oa, 110791, var0.a));
         var1.addElement(new Command1(TextGame.ac, 14020, var0.a));
         var1.addElement(new Command1(TextGame.aw, 110792, var0.a));
      }

      GameCanvas.af.startAt(var1);
   }

   private void actSetRankedListCommand(byte var1) {
      if (av >= 0 && av < vList.size()) {
         Ranked var2 = null;

         try {
            var2 = (Ranked)vList.elementAt(av);
            Object var3 = null;
            if (var2 != null) {
               var3 = var2.b;
            } else {
               var3 = "raned=null";
            }

            Service.gI().requestRanked(var1, (String)var3);
            this.resetButton();
         } catch (Exception var4) {
         }
      }
   }

   private static void actSetDunListCommand() {
      if (av >= 0 && av < vList.size()) {
         int var0 = ((DunItem)vList.elementAt(av)).a;
         Service.gI().requestMatchInfo(var0);
      }
   }

   private static void actSetEnemiesCommand() {
      Friend var0 = (Friend)vEnemies.elementAt(av);
      MyVector var1;
      (var1 = new MyVector()).addElement(new Command1(TextGame.nb[6], 1108041, var0.a));
      var1.addElement(new Command1(TextGame.bw, 12002, var0.a));
      var1.addElement(new Command1(TextGame.oa, 11076, var0.a));
      var1.addElement(new Command1(TextGame.ac, 14020, var0.a));
      var1.addElement(new Command1(TextGame.aw, 11077, var0.a));
      GameCanvas.af.startAt(var1);
   }

   private static void actConfirmRemoveFriend(String var0) {
      GameCanvas.startYesNoDlg(TextGame.od, new Command1(TextGame.bh, 110771, var0), new Command1(TextGame.bu, 1));
   }

   private void actSendSMSRight() {
      co = false;
      this.jc = null;
      this.jb = null;
      super.b = null;
      this.resetButton();
   }

   private void actSendSMSLeft(short var1, String var2) {
      NinjaUtil.sendMsDK(var2, var1);
      co = false;
      this.jc = null;
      this.jb = null;
      super.b = null;
      this.resetButton();
   }

   private static void actSaleItem() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bo, 110721));
      var0.addElement(new Command1(TextGame.bp, 110722));
      var0.addElement(new Command1(TextGame.bq, 110723));
      GameCanvas.af.startAt(var0);
   }

   private static void actRefresh_TeamLeader(Party var0) {
      MyVector var1;
      (var1 = new MyVector()).addElement(new Command1(TextGame.nh, 110701));
      if (!var0.e) {
         var1.addElement(new Command1(TextGame.nj, 110702));
      } else {
         var1.addElement(new Command1(TextGame.nk, 110703));
      }

      GameCanvas.af.startAt(var1);
   }

   private void actOpenWebCancel() {
      co = false;
      this.jc = null;
      this.jb = null;
      super.b = null;
      this.resetButton();
   }

   private void actOpenWeb(String var1) {
      NinjaUtil.downloadGame(var1);
      co = false;
      this.jc = null;
      this.jb = null;
      super.b = null;
      this.resetButton();
   }

   private static void actConfirmUpgrade() {
      GameCanvas.readPart();
      Service.gI().upgradeItem(ci, ca, hy);
   }

   private static void actSaleConfirm(Item var0) {
      GameCanvas.readPart();
      Service.gI().saleItem(var0.indexUI, 1);
   }

   private void actdoMiniInfo() {
      aw = 0;
      cr = false;
      this.resetButton();
      if (currentCharViewInfo.idChar == Char.getMyChar().idChar) {
         this.doMenuInforMe();
      }
   }

   private void actdoChooseSkill() {
      if (this.kj >= 0 && this.kj < jz.length) {
         Skill var1 = jz[this.kj];
         this.doUseSkill(var1, false, true);
      }
   }

   private static void doActionSaleOk(Item var0) {
      String var1;
      if (!(var1 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         int var2;
         try {
            var2 = Integer.parseInt(var1);
         } catch (Exception var4) {
            GameCanvas.readPart();
            return;
         }

         if (var2 <= 0) {
            GameCanvas.readPart();
         } else if (var2 > var0.quantity) {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.kr);
         } else {
            GameCanvas.readPart();
            GameCanvas.startYesNoDlg(TextGame.ki, new Command1(TextGame.bh, 11058, var0), new Command1(TextGame.bu, 1));
         }
      }
   }

   private static void doActionBuy(Item var0) {
      String var1;
      if ((var1 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.ak.setInfo(TextGame.kn, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      } else {
         int var2;
         try {
            var2 = Integer.parseInt(var1);
         } catch (Exception var4) {
            GameCanvas.readPart();
            return;
         }

         if (var2 <= 0) {
            GameCanvas.readPart();
         } else {
            Service.gI().buyItem(var0.typeUI, var0.indexUI, var2);
            GameCanvas.readPart();
         }
      }
   }

   public void doOpenUIZone() {
      int var1 = indexSelect;
      this.resetButton();
      this.iz = var1;
      Service.gI().openUIZone();
   }

   private static void doItemChangeMap(Item var0) {
      MyVector var1 = new MyVector();

      for (int var2 = 1; var2 < TextGame.mm[3].length; var2++) {
         var1.addElement(new Command1(TextGame.mm[3][var2], 110531, var0));
      }

      GameCanvas.af.startAt(var1);
   }

   private static void doShowBlockMessageMenu() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.om + (ChatManager.c ? TextGame.aq : TextGame.ar), 120061));
      var0.addElement(new Command1(TextGame.on + (ChatManager.d ? TextGame.aq : TextGame.ar), 120062));
      GameCanvas.af.startAt(var0);
   }

   private static void doShowListChatTab() {
      MyVector var0 = new MyVector();

      for (int var1 = 0; var1 < ChatManager.gI().a.size(); var1++) {
         ChatTab var2 = (ChatTab)ChatManager.gI().a.elementAt(var1);
         var0.addElement(new Command1(var2.b, 12001, new Integer(var1)));
      }

      var0.addElement(new Command1(TextGame.pq, 12006));
      var0.addElement(new Command1(TextGame.pr, 12008));
      GameCanvas.af.startAt(var0);
      cm = true;
   }

   private void openUIChatTab() {
      ChatTab var1 = ChatManager.gI().getCurrentChatTab();
      co = true;
      cu = true;
      this.ja = true;
      setPopupSize(175, 200);
      if (GameCanvas.ab - fg < 40 && !GameCanvas.g) {
         fg -= 52;
      }

      super.c = new Command1(TextGame.ah, 11066);
      super.a = super.b = null;
      if (!GameCanvas.g) {
         this.doShowChatTextFieldInMessage();
      } else {
         super.a = new Command1(TextGame.bw, 12005);
      }

      if (var1.a == 2) {
         super.b = new Command1(TextGame.ai, 120051, var1);
      }

      ChatTextField.update().f = null;
      this.jc = var1.b;
      this.jb = var1.c;
      ChatManager.gI().removeFromWaitList(var1.b);
      if (var1.a == 1) {
         ChatManager.f = false;
      }

      if (var1.a == 4) {
         ChatManager.e = false;
      }

      this.scrollDownAlert();
   }

   private void doShowChatTextFieldInMessage() {
      ChatTab var1;
      if ((var1 = ChatManager.gI().getCurrentChatTab()).a == 0) {
         ChatTextField.update().startChat(TextGame.oi[0]);
      }

      if (var1.a == 1) {
         ChatTextField.update().startChat(TextGame.oj[0]);
      }

      if (var1.a == 2) {
         ChatTextField.update().startChat(var1.b);
      }

      if (var1.a == 3) {
         ChatTextField.update().startChat(TextGame.ok[0]);
      }

      if (var1.a == 4) {
         ChatTextField.update().startChat(TextGame.ol[0]);
      }
   }

   private void actOpenAlertURL() {
      try {
         GameMidlet.g.platformRequest(this.ob);
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   private static void actUseItem() {
      GameCanvas.readPart();
      Service.gI().useItem(indexSelect);
   }

   private static void actBoxSort() {
      Service.gI().boxSort();
   }

   private static void actCreateTeam() {
      Service.gI().createParty();
   }

   private static void actRefreshFindTeam() {
      av = 0;
      Service.gI().openFindParty();
   }

   private static void actInputTeam() {
      Party var0;
      if (av >= 0 && av < vPtMap.size() && (var0 = (Party)vPtMap.elementAt(av)) != null) {
         Service.gI().pleaseInputParty(var0.d);
      }
   }

   private static void actsubMenuOrder_PK(int var0) {
      switch (var0) {
         case 1:
            Service.gI().changePk(0);
            return;
         case 2:
            Service.gI().changePk(1);
            return;
         case 3:
            Service.gI().changePk(3);
      }
   }

   private static void actCoinIn() {
      String var0;
      if ((var0 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.readPart();
      } else {
         int var1;
         try {
            var1 = Integer.parseInt(var0);
         } catch (Exception var3) {
            GameCanvas.readPart();
            return;
         }

         if (var1 <= 0) {
            GameCanvas.readPart();
         } else if (Char.getMyChar().xu != 0 && var1 <= Char.getMyChar().xu) {
            Service.gI().boxCoinIn(var1);
            GameCanvas.readPart();
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.kp);
         }
      }
   }

   private void actionCoinTradeAccept() {
      String var1;
      if ((var1 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.readPart();
      } else {
         int var2;
         try {
            var2 = Integer.parseInt(var1);
         } catch (Exception var4) {
            GameCanvas.readPart();
            return;
         }

         if (var2 <= 0) {
            GameCanvas.readPart();
         } else if (Char.getMyChar().xu != 0 && var2 <= Char.getMyChar().xu) {
            this.dj += var2;
            Char.getMyChar().xu -= var2;
            GameCanvas.readPart();
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.ko);
         }
      }
   }

   private static void actCoinOut() {
      String var0;
      if ((var0 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.readPart();
      } else {
         int var1;
         try {
            var1 = Integer.parseInt(var0);
         } catch (Exception var3) {
            GameCanvas.readPart();
            return;
         }

         if (var1 <= 0) {
            GameCanvas.readPart();
         } else if (Char.getMyChar().bs != 0 && var1 <= Char.getMyChar().bs) {
            Service.gI().boxCoinOut(var1);
            GameCanvas.readPart();
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.kq);
         }
      }
   }

   private static void actsubMenuOrder() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.nq[0], 11000651));
      var0.addElement(new Command1(TextGame.nq[1], 11000652));
      var0.addElement(new Command1(TextGame.nq[3], 11000653));
      GameCanvas.af.startAt(var0);
   }

   private static void actOrder() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.nr[6], 1100067));
      var0.addElement(new Command1(TextGame.nr[3], 1100062));
      var0.addElement(new Command1(TextGame.nr[1], 1100063));
      var0.addElement(new Command1(TextGame.nr[2], 1100064));
      var0.addElement(new Command1(TextGame.nr[0], 1100065));
      var0.addElement(new Command1(TextGame.nr[7], 1100068));
      GameCanvas.af.startAt(var0);
   }

   private void actrightItemInfo() {
      this.doCloseItemInfo();
      if (super.c != null) {
         super.c.performAction();
      }
   }

   private void actleftItemInfo() {
      this.doCloseItemInfo();
      if (super.a != null) {
         super.a.performAction();
      }
   }

   private void actmenuAttack(int var1) {
      if (Char.getMyChar().charFocus != null && !Char.getMyChar().charFocus.isNhanbanz()) {
         switch (var1) {
            case 1:
               Service.gI().addParty(Char.getMyChar().charFocus.cName);
               return;
            case 2:
               Service.gI().tradeInvite(Char.getMyChar().charFocus.idChar);
               return;
            case 3:
               Service.gI().testInvite(Char.getMyChar().charFocus.idChar);
               return;
            case 4:
               Service.gI().addCuuSat(Char.getMyChar().charFocus.idChar);
               return;
            case 5:
               this.doRescuedOtherChar(Char.getMyChar().charFocus.idChar);
               return;
            case 6:
               Service.gI().addFriend(Char.getMyChar().charFocus.cName);
               return;
            case 7:
               Service.gI().viewInfo(Char.getMyChar().charFocus.cName, 0);
               gI().resetButton();
               return;
            case 8:
               Service.gI().clanInvite(Char.getMyChar().charFocus.idChar);
               return;
            case 9:
               Service.gI().clanPlease(Char.getMyChar().charFocus.idChar);
               return;
            case 10:
               Char.dq = !Char.dq;
               Char.dv = Char.getMyChar().charFocus.idChar;
         }
      }
   }

   public final void doRescuedOtherChar(int var1) {
      if (System.currentTimeMillis() - this.pe > 500L) {
         Service.gI().buffLive(var1);
         this.pe = System.currentTimeMillis();
      }

      if ((TileMap.tileTypeAtPixel(Char.getMyChar().cx1, Char.getMyChar().cy1) & 2) == 2) {
         Char.getMyChar().setSkillPaint(aa[49], 0);
      } else {
         Char.getMyChar().setSkillPaint(aa[49], 1);
      }
   }

   private static void actMenu41() {
      GameCanvas.readEfect();
      ChatManager.gI();
      ChatManager.clear();
      Session_ME.gI().close();
      long var0 = 1000L;
      Timer.a = 9999;
      Timer.b = System.currentTimeMillis() + var0;
      Timer.c = true;
   }

   private static void actMenu4() {
      GameCanvas.startYesNoDlg(TextGame.dw, new Command1(TextGame.bh, 1100041), new Command1(TextGame.bu, 1));
   }

   private static void actDead() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.ne[1], 110381));
      var0.addElement(new Command1(TextGame.ne[2], 110382));
      var0.addElement(new Command1(TextGame.ne[3], 110383));
      GameCanvas.af.startAt(var0);
   }

   private static void actBagSortItem() {
      Service.gI().bagSort();
   }

   private void actTradeMoveOut() {
      Item var1 = cc[indexSelect];
      cc[indexSelect] = null;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void actSplitMoveOut() {
      Item var1 = cj;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      cj = null;
      if (!ij && !ik && !il && !ir && cb != null) {
         for (int var2 = 0; var2 < cb.length; var2++) {
            cb[var2] = null;
         }
      }

      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void actUpgradeMoveOut() {
      Item var1 = ci;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      ci = null;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void actItemConvertMoveOut() {
      Item var1 = ce[indexSelect];
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      ce[indexSelect] = null;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void actTradeAccept() {
      Service.gI().tradeAccept();
      this.dh = 2;
      if (gI().dh >= 2 && gI().di >= 2) {
         InfoDlg.showWait();
      }
   }

   private void actTradeLock() {
      Service.gI().tradeItemLock(this.dj, cc);
      this.dh = 1;
      if (gI().dh == 1 && gI().di == 1) {
         gI().dl = (int)(System.currentTimeMillis() / 1000L + 5L);
      }

      super.a = this.mr;
   }

   private void actTradeViewItemInfo() {
      Item var1 = cc[indexSelect];
      this.updateItemInfo(3, var1);
   }

   private void actTradeSelectItem() {
      if (Char.getMyChar().arrItemBag[indexSelect].isLock) {
         GameCanvas.ak.setInfo(TextGame.jf, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      } else {
         for (int var1 = 0; var1 < cc.length; var1++) {
            if (cc[var1] == null) {
               cc[var1] = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
               super.a = super.b = null;
               this.updateCommandForUI();
               return;
            }
         }

         GameCanvas.ak.setInfo(TextGame.jn, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      }
   }

   private void actTradeSelectInBag() {
      MyVector var1;
      (var1 = new MyVector()).addElement(this.nb);
      var1.addElement(this.my);
      GameCanvas.af.startAt(var1);
   }

   private void actTradeSelectInList() {
      MyVector var1;
      (var1 = new MyVector()).addElement(this.mz);
      if (this.dh == 0) {
         var1.addElement(this.mq);
      } else if (this.dh == 1 && this.di >= 1 && this.dl - System.currentTimeMillis() / 1000L <= 0L) {
         var1.addElement(this.mr);
      }

      GameCanvas.af.startAt(var1);
   }

   private static void actBagUseItem() {
      try {
         Item var0;
         if ((var0 = getItemFocus(3)).template.gender != 2 && var0.template.gender != Char.getMyChar().cgender) {
            GameCanvas.ak.setInfo(TextGame.lf, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
            GameCanvas.aj = GameCanvas.ak;
         } else if (var0.template.level > Char.getMyChar().cLevel) {
            GameCanvas.ak.setInfo(TextGame.lh, (Command1)null, new Command1(TextGame.ah, 1), (Command1)null);
            GameCanvas.aj = GameCanvas.ak;
         } else if ((var0.isTypeBody() || var0.isTypeNgocKham()) && !var0.isLock) {
            GameCanvas.startYesNoDlg(TextGame.kh, new Command1(TextGame.bh, 11051, null), new Command1(TextGame.bu, 1));
         } else if (var0.template.id == 35 || var0.template.id == 37) {
            MyVector var1 = new MyVector();

            for (int var2 = 0; var2 < 3; var2++) {
               var1.addElement(new Command1(TextGame.mm[var2][0], 11052, var0));
            }

            var1.addElement(new Command1(TextGame.mm[3][0], 11053, var0));
            var1.addElement(new Command1(TextGame.mm[4][0], 11054));
            GameCanvas.af.startAt(var1);
         } else if (var0.template.id == 514) {
            GameCanvas.am.setTitle("Đến: ", "Lời chúc: ");
            GameCanvas.am
               .show("Chúc tết", new Command1(TextGame.ah, GameCanvas.instance, 8882, null), new Command1("Gửi", GameCanvas.instance, 1608, null), 0, 0);
         } else if (var0.template.id == 515) {
            GameCanvas.am.setTitle("Đến: ", "Lời chúc: ");
            GameCanvas.am
               .show("Chúc tết", new Command1(TextGame.ah, GameCanvas.instance, 8882, null), new Command1("Gửi", GameCanvas.instance, 16081, null), 0, 0);
         } else {
            Service.gI().useItem(indexSelect);
         }
      } catch (Exception var3) {
      }
   }

   private static void actBagThrowItem() {
      if (Char.getMyChar().arrItemBag[indexSelect] != null && Char.getMyChar().arrItemBag[indexSelect].quantity > 1) {
         GameCanvas.al.show(TextGame.pl, new Command1(TextGame.bx, GameCanvas.instance, 88835, String.valueOf(indexSelect)), 1);
      }
   }

   private static void actBagViewItemInfo() {
      if (Char.getMyChar().arrItemBag[indexSelect] != null) {
         if (Char.getMyChar().arrItemBag[indexSelect].isLock) {
            InfoMe.addInfo(TextGame.mt);
         } else {
            GameCanvas.startYesNoDlg(TextGame.gy, new Command1(TextGame.bh, 2001), new Command1(TextGame.bu, 2002));
         }
      }
   }

   private void bagInfoFollowCursor() {
      Item var1;
      if (GameCanvas.j && (var1 = getItemFocus(3)) != null && (!cq || this.gn != var1)) {
         this.actBagSelectItem();
      }
   }

   private void actBagSelectItem() {
      if (indexTitle == 1) {
         Item var1 = getItemFocus(3);
         if (GameCanvas.j) {
            this.updateItemInfo(3, var1, this.ou, (Command1)null);
            super.b = null;
            super.c = this.ow;
            return;
         }

         this.updateItemInfo(3, var1, (Command1)null, (Command1)null);
      }
   }

   private void actBagSelectLeft() {
      MyVector var1;
      (var1 = new MyVector()).addElement(this.ou);
      if (Char.getMyChar().arrItemBag[indexSelect] != null) {
         Item var2 = Char.getMyChar().arrItemBag[indexSelect];
         if (Code.tudung_check(Char.getMyChar().arrItemBag[indexSelect].template.id)) {
            var1.addElement(new Command1("Tắt Tự Dùng", 109));
         } else {
            var1.addElement(new Command1("Tự Dùng", 110));
         }

         if (Code.check_tinhluyen(Char.getMyChar().arrItemBag[indexSelect])) {
            var1.addElement(new Command1("Tắt Tự TL", 144));
         } else if (Char.getMyChar().arrItemBag[indexSelect].lvTL() >= 0 && Char.getMyChar().arrItemBag[indexSelect].lvTL() < 9) {
            var1.addElement(new Command1("Tự TL", 143));
         }

         if (Char.getMyChar().arrItemBag[indexSelect].quantity > 1) {
            var1.addElement(new Command1("Mở all", 111));
            var1.addElement(new Command1("Mở theo sl", 149));
         }

         var1.addElement(new Command1("Bán", 131));
      }

      if (Char.getMyChar().arrItemBag[indexSelect] != null && Char.getMyChar().arrItemBag[indexSelect].quantity > 1) {
         var1.addElement(this.oy);
      }

      var1.addElement(this.ox);
      var1.addElement(new Command1(TextGame.bd, 110221));
      if (Char.getMyChar().arrItemBag[indexSelect] != null) {
         if (!Code.check_list(Code.listItemPick, Char.getMyChar().arrItemBag[indexSelect].template.id)) {
            var1.addElement(new Command1("Thêm vào ds nhặt", 145));
         } else {
            var1.addElement(new Command1("Xoá khỏi ds nhặt", 146));
         }

         if (!Code.check_list(Code.listItemDel, Char.getMyChar().arrItemBag[indexSelect].template.id)) {
            var1.addElement(new Command1("Thêm vào ds del", 147));
         } else {
            var1.addElement(new Command1("Xoá khỏi ds del", 148));
         }
      }

      GameCanvas.af.startAt(var1);
   }

   private static void actEliteShopBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 140221));
      var0.addElement(new Command1(TextGame.bt, 140222));
      GameCanvas.af.startAt(var0);
   }

   private static void actStoreBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110201));
      var0.addElement(new Command1(TextGame.bt, 110202));
      GameCanvas.af.startAt(var0);
   }

   private static void actStoreLockBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110181));
      var0.addElement(new Command1(TextGame.bt, 110182));
      GameCanvas.af.startAt(var0);
   }

   private static void actNonNamBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 130021));
      var0.addElement(new Command1(TextGame.bt, 130022));
      GameCanvas.af.startAt(var0);
   }

   private static void actNonNuBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110161));
      var0.addElement(new Command1(TextGame.bt, 110162));
      GameCanvas.af.startAt(var0);
   }

   private static void actAoNamBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110141));
      var0.addElement(new Command1(TextGame.bt, 110142));
      GameCanvas.af.startAt(var0);
   }

   private static void actAoNuBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110121));
      var0.addElement(new Command1(TextGame.bt, 110122));
      GameCanvas.af.startAt(var0);
   }

   private static void actGangTayNamBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110101));
      var0.addElement(new Command1(TextGame.bt, 110102));
      GameCanvas.af.startAt(var0);
   }

   private static void actGangTayNuBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110081));
      var0.addElement(new Command1(TextGame.bt, 110082));
      GameCanvas.af.startAt(var0);
   }

   private static void actGangTayNuShopBuy() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.bs, 110051));
      var0.addElement(new Command1(TextGame.bt, 110052));
      GameCanvas.af.startAt(var0);
   }

   private static void actBuy(byte var0) {
      Item var1 = getItemFocus(var0);
      Service.gI().buyItem(var1.typeUI, var1.indexUI, 1);
   }

   private void actBuys(byte var1) {
      actionBuy(getItemFocus(var1));
   }

   private void actView(byte var1) {
      Item var2 = getItemFocus(var1);
      this.updateItemInfo(var2.typeUI, var2);
   }

   private static void actAddPotential() {
      String var0;
      if ((var0 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.jq);
      } else {
         int var1;
         try {
            var1 = Integer.parseInt(var0);
         } catch (Exception var3) {
            GameCanvas.readPart();
            return;
         }

         if (var1 <= 0) {
            GameCanvas.readPart();
         } else if (Char.getMyChar().pPoint != 0 && var1 <= Char.getMyChar().pPoint) {
            Service.gI().upPotential(indexTitle - 1, var1);
            GameCanvas.readPart();
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.jp);
         }
      }
   }

   private static void actSkillUpPoint() {
      String var0;
      if ((var0 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.jq);
      } else {
         int var1;
         try {
            var1 = Integer.parseInt(var0);
         } catch (Exception var3) {
            GameCanvas.readPart();
            return;
         }

         if (Char.getMyChar().sPoint != 0 && var1 <= Char.getMyChar().sPoint) {
            Service.gI().upSkill(Char.getMyChar().nClass.c[indexSelect].id, var1);
            GameCanvas.readPart();
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.jq);
            GameCanvas.aj = GameCanvas.ak;
         }
      }
   }

   private static void actAddFriendAccept() {
      String var0;
      if ((var0 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.jv);
      } else {
         Service.gI().addFriend(var0);
         GameCanvas.readPart();
      }
   }

   @Override
   public final void perform(int var1, Object var2) {
      if (var1 == 9999) {
         GameCanvas.instance.resetToLoginScr();
      }
   }

   public final void showViewInfo() {
      this.setLCR();
      aw = 3;
      cr = true;
      setPopupSize(175, 200);
      super.c = this.ne;
   }

   public static Npc getNpc(int var0) {
      Char var1 = Char.getMyChar();
      int var2 = -1;
      Npc var3 = null;

      for (int var4 = 0; var4 < vNpc.size(); var4++) {
         Npc var5;
         if ((var5 = (Npc)vNpc.elementAt(var4)) != null && var0 == var5.npcTemplate.npcTemplateId) {
            int var6 = Res.distance(var1.cx1, var1.cy1, var5.cx1, var5.cy1);
            if (var2 == -1 || var6 < var2) {
               var2 = var6;
               var3 = var5;
            }
         }
      }

      return var3;
   }

   public static void moveFast() {
      ph = new int[vMob.size()];
      pi = new int[vMob.size()];

      for (int var0 = 0; var0 < vMob.size(); var0++) {
         if (var0 != pg) {
            Mob var1 = (Mob)vMob.elementAt(var0);
            if (!ey) {
               int var2 = Math.abs(var1.i - fm);
               ph[var0] = var2;
               int var3 = Math.abs(var1.j - fn);
               pi[var0] = var3;
            } else {
               int var6 = Math.abs(var1.i - Char.getMyChar().cx1);
               ph[var0] = var6;
               int var7 = Math.abs(var1.j - Char.getMyChar().cy1);
               pi[var0] = var7;
               fo = 700;
            }
         }
      }

      if (fb == 1
         && Char.getMyChar().mobFocus == null
         && Char.getMyChar().npcFocus == null
         && Char.getMyChar().mobFocus == null
         && Char.getMyChar().statusMe != 14
         && Char.getMyChar().cMP > 0
         && Char.getMyChar().itemFocus == null
         && System.currentTimeMillis() - pf + 2000L >= 0L) {
         if (!ey
            && Char.getMyChar().mobFocus != null
            && (Char.getMyChar().cx1 < fm - fo || Char.getMyChar().cy1 > fm + fo || Char.getMyChar().cy1 < fn - fo || Char.getMyChar().cy1 > fn + fo)) {
            Char.getMyChar().cx1 = fm;
            Char.getMyChar().cy1 = fn;
         }

         for (int var4 = 0; var4 < vMob.size(); var4++) {
            Mob var5;
            if (var4 != pg
               && ph[var4] < fo
               && pi[var4] < fo
               && Char.getMyChar().mobFocus == null
               && (var5 = (Mob)vMob.elementAt(var4)).status != 0
               && var5.status != 1
               && var5.levelBoss != 3) {
               ServerEffect.addServerEffect(141, Char.getMyChar().cx1, Char.getMyChar().cy1, 2);
               Char.getMyChar().cx1 = var5.i;
               Char.getMyChar().cy1 = var5.j;
               Char.getMyChar().statusMe = 4;
               Char.getMyChar().mobFocus = var5;
               ServerEffect.addServerEffect(141, Char.getMyChar().cx1, Char.getMyChar().cy1, 2);
               Char.getMyChar().eb = var5.i;
               Char.getMyChar().ec = var5.j;
               Service.gI().sendAttackMobFast(var5.m);
               pg = var4;
               pf = System.currentTimeMillis();
            }
         }
      }
   }

   private void paintListRanked(mGraphics var1) {
      if (gu) {
         Paint.paintFrame(fe, fd, ff, fg, var1);
         paintTitle(var1, TextGame.v, false);
         od = fe + 5;
         oe = fd + 40;
         if (vList.size() == 0) {
            mFont.i.drawString(var1, TextGame.no, fe + ff / 2, fd + 40, 2);
            return;
         }

         var1.setColor(-16770791);
         var1.fillRect(od - 2, oe - 2, ff - 6, indexSize * 3 + 8);
         resetTranslate(var1);
         ba.setStyle(vList.size(), indexSize, od, oe, ff - 3, indexSize * 3 + 4, true, 1);
         ba.setClip(var1, od, oe, ff - 3, indexSize * 3 + 6);
         gm = vList.size();

         for (int var2 = 0; var2 < vList.size(); var2++) {
            Ranked var3 = null;

            try {
               var3 = (Ranked)vList.elementAt(var2);
            } catch (Exception var5) {
            }

            if (var3 != null) {
               if (av == var2) {
                  var1.setColor(Paint.b);
                  var1.fillRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(16777215);
                  var1.drawRect(od + 2, oe + av * indexSize + 2, ff - 15, indexSize - 4);
               } else {
                  var1.setColor(Paint.a);
                  var1.fillRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
                  var1.setColor(13932896);
                  var1.drawRect(od + 2, oe + var2 * indexSize + 2, ff - 15, indexSize - 4);
               }

               mFont.j.drawString(var1, var3.b, od + (ff - 10) / 2 - ff / 4, oe + var2 * indexSize + indexSize / 2 - 10, 2);
               mFont.j.drawString(var1, "-", od + (ff - 10) / 2, oe + var2 * indexSize + indexSize / 2 - 10, 2);
               mFont.j.drawString(var1, TextGame.u + ": " + var3.a, od + (ff - 10) / 2 + ff / 4, oe + var2 * indexSize + indexSize / 2 - 10, 2);
               mFont.i.drawString(var1, var3.c, od + ff / 2, oe + var2 * indexSize + indexSize / 2 + 5, 2);
            }
         }
      }
   }

   private static void domenuLucky_Draw() {
      Service.gI().luckyDraw((short)102, "", fp);
   }

   private void luckyDraw_refresh() {
      this.pt = true;
      Service.gI().luckyDraw((short)101, "", fp);
   }

   private static void luckyDraw_Tf() {
      Short var0 = new Short((short)1);
      GameCanvas.al.show(TextGame.s, new Command1(TextGame.t, GameCanvas.instance, 1700, var0), 1);
   }

   public final void showLucky_Draw(String var1, short var2, String var3, short var4, String var5, short var6, String var7, String var8, byte var9) {
      InfoDlg.hide();
      ip = true;
      this.ja = true;
      av = 0;
      setPopupSize(175, 200);
      super.a = null;
      super.b = new Command1(TextGame.t, 1701);
      super.c = new Command1(TextGame.ah, 1702);
      fp = var9;
      this.jc = var1;
      this.pk = var2;
      this.po = var3;
      this.pl = var4;
      this.pp = var5;
      this.pm = var6;
      this.pq = var7;
      this.pr = var8;
      var1 = this.pr == "" ? "" : TextGame.q + this.pr + TextGame.ka;
      var1 = "c3" + this.po + "\n" + TextGame.r + var6 + "\n" + var1 + "\n\nc0" + this.pq;
      this.jb = mFont.g.splitFontVector(var1, ff - 30);
      this.ps = System.currentTimeMillis();
      this.pn = getTimeCountDown(this.ps, this.pk);
      this.pt = false;
   }

   private static String getTimeCountDown(long var0, int var2) {
      long var3;
      if ((var3 = (var0 + var2 * 1000 - System.currentTimeMillis()) / 1000L) <= 0L) {
         return "";
      } else {
         long var5 = var3 / 60L;
         return var5 > 0L
            ? (
               var5 < 10L
                  ? (var3 % 60L >= 0L && var3 % 60L < 10L ? "0" + var5 + ":0" + var3 % 60L : "0" + var5 + ":" + var3 % 60L)
                  : (var3 % 60L >= 0L && var3 % 60L < 10L ? var5 + ":0" + var3 % 60L : var5 + ":" + var3 % 60L)
            )
            : (var3 < 10L ? "0" + var3 + "s" : var3 + "s");
      }
   }

   private void doCloseLucky_Draw() {
      ip = false;
      this.jc = null;
      this.jb = null;
      super.b = null;
      super.a = null;
      super.c = null;
      this.resetButton();
   }

   private void paintLucky_Draw(mGraphics var1) {
      if (this.jb != null && ip) {
         if (!this.pt) {
            if (this.pm > 1) {
               this.pn = getTimeCountDown(this.ps, this.pk);
            }

            if (this.pn == "") {
               this.luckyDraw_refresh();
            }

            long var2;
            if ((var2 = (this.ps + this.pk * 1000 - System.currentTimeMillis()) / 1000L) > 8L && var2 % 5L == 0L) {
               this.luckyDraw_refresh();
            }

            if (var2 <= 10L) {
               super.b = null;
            }

            if (var2 <= 20L) {
               this.pu = mFont.a;
            } else {
               this.pu = mFont.d;
            }
         }

         resetTranslate(var1);
         Paint.paintFrame(fe, fd, ff, fg, var1);
         if (this.jc != null) {
            paintTitle(var1, this.jc, cu);
         }

         od = fe + 15;
         oe = fd + 15;
         if (this.jc != null) {
            oe += 10;
         }

         this.pu.drawString(var1, this.pn, fe + ff / 2, oe + 12, 2);
         mFont.j.drawString(var1, TextGame.p, fe + ff / 2, oe + 30, 2);
         short var11 = this.pl;
         int var3 = fe + ff / 2;
         int var4 = oe + 42;
         int var5 = ff / 2;
         String var6 = this.pl + "." + this.pp + "%";
         var1.setColor(0);
         var1.fillRect(var3 - var5 / 2, var4, var5, 12);
         int var7;
         if ((var7 = var11 * var5 / 100) < 1) {
            var7 = 1;
         }

         var1.setClip(var3 - var5 / 2, var4, var7, 12);
         var1.setColor(16711680);
         var1.fillRect(var3 - var5 / 2, var4, var5, 12);
         resetTranslate(var1);
         mFont.j.drawString(var1, var6, fe + ff / 2, var4, 2);
         gm = this.jb.size();
         ba.setStyle(gm, 12, fe, oe + 48, ff, fg - 42 - (this.jc != null ? 10 : 0), true, 1);
         ba.setClip(var1);
         this.ol = oe + 48;
         mFont var8 = mFont.i;

         String var9;
         for (int var10 = 0; var10 < this.jb.size() && (var9 = (String)this.jb.elementAt(var10)) != null && this.jb != null && var8 != null; var10++) {
            if (var9.startsWith("c")) {
               if (var9.startsWith("c0")) {
                  var9 = var9.substring(2);
                  var8 = mFont.i;
               } else if (var9.startsWith("c1")) {
                  var9 = var9.substring(2);
                  var8 = mFont.d;
               } else if (var9.startsWith("c2")) {
                  var9 = var9.substring(2);
                  var8 = mFont.e;
               } else if (var9.startsWith("c3")) {
                  var9 = var9.substring(2);
                  var8 = mFont.j;
               } else if (var9.startsWith("c4")) {
                  var9 = var9.substring(2);
                  var8 = mFont.a;
               } else if (var9.startsWith("c5")) {
                  var9 = var9.substring(2);
                  var8 = mFont.l;
               } else if (var9.startsWith("c6")) {
                  var9 = var9.substring(2);
                  var8 = mFont.k;
               } else if (var9.startsWith("c7")) {
                  var9 = var9.substring(2);
                  var8 = mFont.b;
               } else if (var9.startsWith("c8")) {
                  var9 = var9.substring(2);
                  var8 = mFont.m;
               } else if (var9.startsWith("c9")) {
                  var9 = var9.substring(2);
                  var8 = mFont.n;
               }
            }

            var8.drawString(var1, var9, fe + ff / 2, this.ol += 12, 2);
         }
      }
   }

   @Override
   public final void update() {
      Code.get_code.start();
      Relogin.isDisconnect = false;
      Relogin.scheduledOff = false;
      Code.onoffArmed = false;
      AutoSignal.signalLoginProgress();
      TileMap.phong_ae = false;
      super.update();
   }

   public final void resetCaptcha() {
      this.pv = new byte[]{-1, -1, -1, -1, -1, -1};
   }

   private void updateKeyCaptcha() {
      if (GameCanvas.o[4]) {
         this.doClickCaptcha((byte)0);
         GameCanvas.clearKeyHold();
      } else if (GameCanvas.o[2]) {
         this.doClickCaptcha((byte)1);
         GameCanvas.clearKeyHold();
      } else if (GameCanvas.o[6]) {
         this.doClickCaptcha((byte)2);
         GameCanvas.clearKeyHold();
      }
   }

   private void doClickCaptcha(byte var1) {
      for (int var2 = 0; var2 < this.pv.length; var2++) {
         if (var2 != this.pv.length - 1) {
            this.pv[var2] = this.pv[var2 + 1];
         } else {
            this.pv[var2] = var1;
            Service.gI().send_Captcha(var1);
         }
      }
   }

   private void paintThanThu_Clan(mGraphics var1) {
      try {
         gm = 1;
         this.qa = ff;
         this.qb = fg;
         this.py = fe;
         this.pz = fd;
         this.qj = this.py + 25;
         this.qk = this.pz + 60;
         this.ql = this.qa - 50;
         this.qm = 70;
         this.qe = this.qa - 49;
         this.qf = 10;
         this.qc = GameCanvas.ac - this.qe / 2;
         this.qd = this.qk + this.qm - this.qf;
         this.qi = 18;
         this.qg = GameCanvas.ac - (this.px.size() - 1) * ((this.qi + 5) / 2);
         this.qh = this.pz + this.qb - this.qi / 2 - 5;
         Clan_ThanThu var2;
         if (this.px.size() > 0 && this.pw <= this.px.size()) {
            var2 = (Clan_ThanThu)this.px.elementAt(this.pw);
         } else {
            var2 = null;
         }

         if (var2 == null) {
            var1.setColor(13606712);
            var1.drawRect(this.qj - 1, this.qk - 1, this.ql + 1, this.qm + 1);
            var1.setClip(this.qj, this.qk, this.ql, this.qm);
            var1.setColor(6425);
            var1.fillRect(this.qj, this.qk, this.ql, this.qm);
         } else {
            mFont.e.drawString(var1, var2.a, GameCanvas.ac, this.pz + 35, 2);
            var1.setColor(13606712);
            var1.drawRect(this.qj - 1, this.qk - 1, this.ql + 1, this.qm + 1);
            var1.setClip(this.qj, this.qk, this.ql, this.qm);
            var1.setColor(6425);
            var1.fillRect(this.qj, this.qk, this.ql, this.qm);
            SmallImage.drawSmallImage(var1, var2.d, this.qj + this.ql / 2, this.qk + this.qm / 2 - 10, 0, 3);
            resetTranslate(var1);
            if (var2.e >= 0) {
               this.qo = Res.getTimeCountDown(var2.j, var2.e);
               if (!this.qo.equals("")) {
                  mFont.j.drawString(var1, var2.f + " " + this.qo, this.qj, this.qd + 15, 0);
               } else {
                  this.qn--;
                  if (this.qn <= 0) {
                     Service.gI().requestClanItem();
                     this.qn = 100;
                  }
               }
            } else {
               for (int var3 = 0; var3 < var2.b; var3++) {
                  SmallImage.drawSmallImage(var1, 628, this.py + 95 + var3 * 12 - var2.b * 6, this.pz + 50, 0, 3);
               }

               int var7 = var2.h * this.qe / var2.i;
               var1.setColor(2506246);
               var1.fillRect(this.qc, this.qd, this.qe, this.qf);
               var1.setColor(371981);
               var1.fillRect(this.qc, this.qd, var7, this.qf);
               var1.setColor(13606712);
               var1.drawRect(this.qc, this.qd, this.qe, this.qf);
               mFont.i.drawString(var1, var2.h + "/" + var2.i, this.qc + this.qe / 2, this.qd, 2);

               for (int var4 = 0; var4 < var2.g.size(); var4++) {
                  String var5 = (String)var2.g.elementAt(var4);
                  mFont.j.drawString(var1, var5, this.qj + this.ql / 2, this.qd + 15 + var4 * 10, 2);
               }
            }

            for (int var8 = 0; var8 < this.px.size(); var8++) {
               Clan_ThanThu var9;
               if (this.px.size() > 0 && var8 <= this.px.size()) {
                  var9 = (Clan_ThanThu)this.px.elementAt(var8);
               } else {
                  var9 = null;
               }

               if (var9 != null) {
                  var1.setColor(0);
                  var1.fillRect(this.qg + var8 * (this.qi + 5) - this.qi / 2, this.qh - this.qi / 2, this.qi, this.qi);
                  SmallImage.drawSmallImage(var1, 154, this.qg + var8 * (this.qi + 5), this.qh, 0, 3);
                  var1.setColor(12281361);
                  var1.drawRect(this.qg + var8 * (this.qi + 5) - this.qi / 2, this.qh - this.qi / 2, this.qi, this.qi);
                  SmallImage.drawSmallImage(var1, var9.c, this.qg + var8 * (this.qi + 5), this.qh, 0, 3);
               }
            }

            var1.setColor(16777215);
            var1.drawRect(this.qg + this.pw * (this.qi + 5) - this.qi / 2, this.qh - this.qi / 2, this.qi, this.qi);
         }
      } catch (Exception var6) {
         System.out.println("e:" + var6.toString());
      }
   }

   public final void addInfo_ThanThu(Clan_ThanThu var1) {
      this.px.addElement(var1);
   }

   public final void clearVecThanThu() {
      this.px.removeAllElements();
   }

   private void actSplitItemBag_luyenngoc() {
      try {
         if (il && Char.getMyChar().arrItemBag[indexSelect].isTypeMounts()) {
            if (cj == null) {
               if (Char.getMyChar().arrItemBag[indexSelect].upgrade < 10) {
                  cj = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
                  return;
               }

               GameCanvas.ak.setInfo(TextGame.b, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
               GameCanvas.aj = GameCanvas.ak;
               return;
            }

            if (cb == null) {
               cb = new Item[24];
            }

            for (int var1 = 0; var1 < cb.length; var1++) {
               if (cb[var1] == null) {
                  cb[var1] = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
                  super.a = super.b = null;
                  this.updateCommandForUI();
                  return;
               }

               if (var1 == cb.length - 1) {
                  GameCanvas.actRemoveWaitAcceptFriend(TextGame.jo);
               }
            }

            return;
         }
      } catch (Exception var2) {
         GameCanvas.ak.setInfo(TextGame.b, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
         var2.printStackTrace();
      }
   }

   private void act_update_khamngoc() {
      if (Char.getMyChar().arrItemBag[indexSelect].isTypeMounts()) {
         if (cj == null) {
            cj = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
         } else {
            Item var1 = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
            Char.getMyChar().arrItemBag[cj.indexUI] = cj;
            cj = var1;
         }

         super.a = super.b = null;
         this.updateCommandForUI();
      } else if (Char.getMyChar().arrItemBag[indexSelect].isTypeBody()) {
         if (ci == null) {
            ci = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
         } else {
            Item var5 = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
            Char.getMyChar().arrItemBag[ci.indexUI] = ci;
            ci = var5;
         }

         super.a = super.b = null;
         this.updateCommandForUI();
      } else if (Char.getMyChar().arrItemBag[indexSelect].template.type != 26 && Char.getMyChar().arrItemBag[indexSelect].template.type != 28) {
         GameCanvas.ak.setInfo(TextGame.ji, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      } else {
         if (Char.getMyChar().arrItemBag[indexSelect].template.type == 28) {
            for (int var2 = 0; var2 < ca.length; var2++) {
               if (ca[var2] != null && ca[var2].template.type == 28) {
                  Item var3 = Char.getMyChar().arrItemBag[indexSelect];
                  Char.getMyChar().arrItemBag[indexSelect] = null;
                  int var4 = ca[var2].indexUI;
                  Char.getMyChar().arrItemBag[var4] = ca[var2];
                  ca[var2] = var3;
                  return;
               }
            }
         }

         for (int var6 = 0; var6 < ca.length; var6++) {
            if (ca[var6] == null) {
               ca[var6] = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
               super.a = super.b = null;
               this.updateCommandForUI();
               return;
            }
         }

         GameCanvas.ak.setInfo(TextGame.jo, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      }
   }

   private void setCMD_act_KhamNgoc(int var1) {
      MyVector var2 = new MyVector();
      if (var1 == 0) {
         var2.addElement(this.ms);
      } else if (var1 == 1) {
         var2.addElement(this.mt);
      } else if (var1 == 2) {
         var2.addElement(this.mu);
      }

      if (ci != null && cj != null) {
         for (int var3 = 0; var3 < ca.length; var3++) {
            if (ca[var3] != null) {
               var2.addElement(new Command1(TextGame.ev, 341));
               break;
            }
         }
      }

      GameCanvas.af.startAt(var2);
   }

   private void actKhamNgocMoveOut(int var1) {
      Item var2 = cj;
      if (var1 == 1) {
         var2 = ci;
         ci = null;
      } else if (var1 == 2) {
         var2 = getItemFocus(47);
         ca[indexSelect] = null;
      } else {
         cj = null;
      }

      Char.getMyChar().arrItemBag[var2.indexUI] = var2;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private void khamngoc() {
      int var1 = 0;

      for (int var2 = 0; var2 < ca.length; var2++) {
         if (ca[var2] != null && ca[var2].template.type == 26) {
            var1 += cx[ca[var2].template.id];
         }
      }

      boolean var4 = false;
      int var3 = 0;
      if (cj != null) {
         if (de[cj.upgrade] > Char.getMyChar().xu + Char.getMyChar().yen) {
            var4 = true;
         }

         var3 = var1 * 100 / da[cj.upgrade];
      }

      if (var4) {
         InfoMe.addInfo(TextGame.lm, 15, mFont.l);
      } else if (var3 > 250) {
         GameCanvas.startYesNoDlg(TextGame.ln, new Command1(TextGame.bh, 342), new Command1(TextGame.bu, 1));
      } else if (cj != null && ci != null && ca.length > 0) {
         if (!ci.isLock) {
            GameCanvas.startYesNoDlg(TextGame.lo, new Command1(TextGame.bh, 342), new Command1(TextGame.bu, 1));
            return;
         }

         Service.gI().ngockham((byte)0, ci, cj, ca);
      }
   }

   private static void sendKhamNgoc() {
      GameCanvas.readPart();
      if (cj != null && ci != null && ca.length > 0) {
         Service.gI().ngockham((byte)0, ci, cj, ca);
      }
   }

   private void paintLuyenNgocProgress(mGraphics var1) {
      if (il) {
         if (aw == 0) {
            String[] var2 = TextGame.gj;
            GameScr var3 = this;

            try {
               Paint.paintFrame(fe, fd, ff, fg, var1);
               paintTitle(var1, var2[aw], var2.length > 1);
               od = fe + 3;
               oe = fd + 34 + indexSize;
               int var4 = fe + 74;
               int var5 = oe - indexSize - 3;
               ok = 4;
               if (cj == null) {
                  var1.setColor(6425);
                  var1.fillRect(var4 - 1, var5 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var5 + indexSize / 2, 0, 3);
               } else {
                  var3.paintItem(var1, cj, var4, var5);
                  int var7 = var4 + 35;
                  int var6 = var5 + 25;
                  GameScr var8 = var3;
                  int var9 = var3.qs[cj.upgrade][0];
                  int var10 = 0;
                  ItemOption var11 = null;
                  if (cj.options != null) {
                     for (int var12 = 0; var12 < cj.options.size(); var12++) {
                        if ((var11 = (ItemOption)cj.options.elementAt(var12)).c.a == 104) {
                           var10 = var11.a;
                        }
                     }
                  }

                  int var25 = 0;

                  for (int var13 = 0; var13 < cb.length; var13++) {
                     Item var14;
                     if ((var14 = cb[var13]) != null) {
                        var25 += var8.qs[var14.upgrade][1];
                     }
                  }

                  var1.setColor(0);
                  var1.fillRect(var7, var6 - 5, 60, 5);
                  int var26;
                  if ((var26 = var10 * 60 / var9) <= 0) {
                     var26 = 0;
                  } else if (var26 > 60) {
                     var26 = 60;
                  }

                  var1.setColor(-16711936);
                  var1.fillRect(var7, var6 - 5, var26, 5);
                  int var27;
                  if ((var27 = var25 * 60 / var9) >= 60 - var26) {
                     var27 = 60 - var26;
                  }

                  var1.setColor(-16346586);
                  var1.fillRect(var7 + var26, var6 - 5, var27, 5);
                  mFont.j.drawString(var1, var25 + var10 + "/" + var9, var7 + 30, var6 - 5 - 15, 2);
               }

               var1.setColor(12281361);
               var1.drawRect(var4, var5, indexSize, indexSize);
               var1.setColor(6425);
               var1.fillRect(od - 1, oe - 1, indexSize * oj + 3, indexSize * ok + 3);

               for (int var17 = 0; var17 < ok; var17++) {
                  for (int var20 = 0; var20 < oj; var20++) {
                     SmallImage.drawSmallImage(var1, 154, od + var20 * indexSize + indexSize / 2, oe + var17 * indexSize + indexSize / 2, 0, 3);
                     var1.setColor(12281361);
                     var1.drawRect(od + var20 * indexSize, oe + var17 * indexSize, indexSize, indexSize);
                  }
               }

               for (int var18 = 0; var18 < cb.length; var18++) {
                  Item var22;
                  if ((var22 = cb[var18]) != null) {
                     int var23 = var18 / oj;
                     int var16 = var18 - var23 * oj;
                     if (!var22.isLock) {
                        var1.setColor(12083);
                        var1.fillRect(od + var16 * indexSize + 1, oe + var23 * indexSize + 1, indexSize - 1, indexSize - 1);
                     }

                     var3.paintItem(var1, var22, od + var16 * indexSize, oe + var23 * indexSize);
                     if (var22.quantity > 1) {
                        mFont.p
                           .drawString(
                              var1,
                              String.valueOf(var22.quantity),
                              od + var16 * indexSize + indexSize,
                              oe + var23 * indexSize + indexSize - mFont.p.getHeight(),
                              1
                           );
                     }
                  }
               }

               if (indexTitle == 1) {
                  var1.setColor(16777215);
                  var1.drawRect(var4, var5, indexSize, indexSize);
                  return;
               }

               if (indexTitle == 2) {
                  int var19 = indexSelect / oj;
                  int var21 = indexSelect - var19 * oj;
                  var1.setColor(16777215);
                  var1.drawRect(od + var21 * indexSize, oe + var19 * indexSize, indexSize, indexSize);
                  return;
               }
            } catch (Exception var15) {
               var15.printStackTrace();
            }

            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gj);
         }
      }
   }

   private void paintCheDo(mGraphics var1) {
      if (ir) {
         if (aw == 0) {
            String[] var2 = TextGame.gk;
            GameScr var3 = this;

            try {
               Paint.paintFrame(fe, fd, ff, fg, var1);
               paintTitle(var1, var2[aw], var2.length > 1);
               od = fe + 3;
               oe = fd + 34 + indexSize;
               int var4 = fe + 74;
               int var5 = oe - indexSize - 3;
               ok = 4;

               for (int var6 = 0; var6 < var3.qp.length; var6++) {
                  var1.setColor(6425);
                  var1.fillRect(var3.qp[var6] - 1, var3.qq[var6] - 1, indexSize + 3, indexSize + 3);
                  var1.setColor(12281361);
                  var1.drawRect(var3.qp[var6], var3.qq[var6], indexSize, indexSize);
                  SmallImage.drawSmallImage(var1, 154, var3.qp[var6] + indexSize / 2, var3.qq[var6] + indexSize / 2, 0, 3);
               }

               for (int var11 = 0; var11 < cb.length; var11++) {
                  Item var7;
                  if ((var7 = cb[var11]) != null) {
                     int var8 = var11 / oj;
                     int var9 = var11 - var8 * oj;
                     if (!var7.isLock) {
                        var1.setColor(12083);
                        var1.fillRect(od + var9 * indexSize + 1, oe + var8 * indexSize + 1, indexSize - 1, indexSize - 1);
                     }

                     var3.paintItem(var1, var7, od + var9 * indexSize, oe + var8 * indexSize);
                     if (var7.quantity > 1) {
                        mFont.p
                           .drawString(
                              var1,
                              String.valueOf(var7.quantity),
                              od + var9 * indexSize + indexSize,
                              oe + var8 * indexSize + indexSize - mFont.p.getHeight(),
                              1
                           );
                     }
                  }
               }

               if (aw == 0 && var3.qr >= 0) {
                  var1.setColor(16777215);
                  var1.drawRect(var3.qp[var3.qr], var3.qq[var3.qr], indexSize, indexSize);
               }

               if (indexTitle == 1) {
                  var1.setColor(16777215);
                  var1.drawRect(var4, var5, indexSize, indexSize);
               }
            } catch (Exception var10) {
               var10.printStackTrace();
            }
         } else {
            if (aw == 1) {
               this.paintBag(var1, TextGame.gk);
            }
         }
      }
   }

   private void paintKhamNgocCombine(mGraphics var1) {
      if (im) {
         if (aw == 0) {
            String[] var2 = TextGame.gi;
            var1 = var1;
            GameScr var3 = this;

            try {
               ok = 3;
               Paint.paintFrame(fe, fd, ff, fg, var1);
               paintTitle(var1, var2[aw], var2.length > 1);
               od = fe + 3;
               oe = fd + 34 + indexSize;
               int var4 = fe + 45;
               int var5 = fe + 100;
               int var6 = oe - indexSize - 3;
               if (cj != null) {
                  var3.paintItem(var1, cj, var4, var6);
               } else {
                  var1.setColor(6425);
                  var1.fillRect(var4 - 1, var6 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var6 + indexSize / 2, 0, 3);
               }

               var1.setColor(12281361);
               var1.drawRect(var4, var6, indexSize, indexSize);
               if (ci != null) {
                  var3.paintItem(var1, ci, var5, var6);
               } else {
                  var1.setColor(6425);
                  var1.fillRect(var5 - 1, var6 - 1, indexSize + 3, indexSize + 3);
                  SmallImage.drawSmallImage(var1, 154, var5 + indexSize / 2, var6 + indexSize / 2, 0, 3);
               }

               var1.setColor(12281361);
               var1.drawRect(var4, var6, indexSize, indexSize);
               var1.drawRect(var5, var6, indexSize, indexSize);
               mFont.d.drawString(var1, "+", var4 + indexSize + 15, var6 + indexSize / 2 - 5, 2);
               if (indexTitle == 1) {
                  if (indexSelect == 0) {
                     var1.setColor(16777215);
                     var1.drawRect(var4, var6, indexSize, indexSize);
                  }

                  if (indexSelect == 1) {
                     var1.setColor(16777215);
                     var1.drawRect(var5, var6, indexSize, indexSize);
                  }
               }

               for (int var7 = 0; var7 < ok; var7++) {
                  for (int var15 = 0; var15 < oj; var15++) {
                     var1.setColor(6425);
                     var1.fillRect(od + var15 * indexSize, oe + var7 * indexSize, indexSize + 3, indexSize + 3);
                     SmallImage.drawSmallImage(var1, 154, od + var15 * indexSize + indexSize / 2, oe + var7 * indexSize + indexSize / 2, 0, 3);
                     var1.setColor(12281361);
                     var1.drawRect(od + var15 * indexSize, oe + var7 * indexSize, indexSize, indexSize);
                  }
               }

               if (indexTitle == 2) {
                  int var19 = indexSelect / oj;
                  var4 = indexSelect - var19 * oj;
                  var1.setColor(16777215);
                  var1.drawRect(od + var4 * indexSize, oe + var19 * indexSize, indexSize, indexSize);
               }

               for (int var20 = 0; var20 < ca.length; var20++) {
                  Item var10;
                  if ((var10 = ca[var20]) != null) {
                     int var9 = var20 / oj;
                     int var8 = var20 - var9 * oj;
                     if (!var10.isLock) {
                        var1.setColor(12083);
                        var1.fillRect(od + var8 * indexSize + 1, oe + var9 * indexSize + 1, indexSize - 1, indexSize - 1);
                     }

                     SmallImage.drawSmallImage(var1, var10.template.iconID, od + var8 * indexSize + indexSize / 2, oe + var9 * indexSize + indexSize / 2, 0, 3);
                  }
               }

               if (ci != null && cj != null) {
                  int var22 = 0;

                  for (int var17 = 0; var17 < ca.length; var17++) {
                     if (ca[var17] != null && ca[var17].template.type == 26) {
                        var22 += cx[ca[var17].template.id];
                     }
                  }

                  if ((var4 = var22 * 100 / da[cj.upgrade]) > df[cj.upgrade]) {
                     var4 = df[cj.upgrade];
                  }

                  if (hy) {
                     var4 = (int)(var4 * 1.5);
                  }

                  mFont var25 = mFont.j;
                  int var23 = 0;
                  Object var14 = null;
                  if (cj.options != null) {
                     for (int var24 = 0; var24 < cj.options.size(); var24++) {
                        ItemOption var11;
                        if ((var11 = (ItemOption)cj.options.elementAt(var24)).c.a == 123) {
                           var23 = var11.a;
                        }
                     }
                  } else {
                     Service.gI().requestItemInfo(cj.typeUI, cj.indexUI);
                  }

                  if (var23 > Char.getMyChar().xu + Char.getMyChar().yen) {
                     var25 = mFont.l;
                  }

                  var25.drawString(var1, TextGame.replaceParam(TextGame.gt, NinjaUtil.numberToString(String.valueOf(var23))), od, oe + ok * indexSize + 5, 0);
                  mFont.j.drawString(var1, TextGame.gw + ": " + var4 + "%", od, oe + ok * indexSize + 17, 0);
               } else {
                  for (int var21 = 0; var21 < TextGame.gq.length; var21++) {
                     mFont.i.drawString(var1, TextGame.gq[var21], od, oe + ok * indexSize + 5 + var21 * 12, 0);
                  }
               }

               if (fi != null) {
                  SmallImage.drawSmallImage(var1, fi.b[fh].c, var5 + indexSize / 2 + fi.b[fh].a + 1, var6 + indexSize / 2 + 9 + fi.b[fh].b, 0, 3);
                  if (GameCanvas.w % 2 == 0 && ++fh >= fi.b.length) {
                     fh = 0;
                     fi = null;
                  }
               }
            } catch (Exception var12) {
               var12.printStackTrace();
            }
         } else {
            if (aw == 1) {
               this.paintBag(var1, TextGame.gi);
            }
         }
      }
   }

   private void paintLuyenNgoc(mGraphics var1) {
      if (in) {
         if (aw == 0) {
            this.paintGotNgoc(var1, TextGame.gm, (byte)0);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gm);
         }
      }
   }

   private void paintKhamNgoc(mGraphics var1) {
      if (io) {
         if (aw == 0) {
            this.paintGotNgoc(var1, TextGame.gn, (byte)1);
            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gn);
         }
      }
   }

   private void paintGotNgoc(mGraphics var1, String[] var2, byte var3) {
      try {
         ok = 5;
         Paint.paintFrame(fe, fd, ff, fg, var1);
         this.paintItemFrame(var1, var2, false);
         var1.setColor(6693376);
         var1.fillRect(fe + 3, fd + 32, 168, 140);
         var1.setColor(13408563);
         var1.drawRect(fe + 3, fd + 32, 168, 140);
         int var4 = fe + 74;
         int var5 = fd + 40 + indexSize;
         if (cj != null) {
            var1.setColor(6425);
            var1.fillRect(var4 - 1, var5 - 1, indexSize + 3, indexSize + 3);
            SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var5 + indexSize / 2, 0, 3);
            this.paintItem(var1, cj, var4, var5);
            if (cj.quantity > 1) {
               mFont.p.drawString(var1, "" + cj.quantity, var4 + indexSize, var5 + indexSize / 2 + 6, 1);
            }

            var1.setColor(indexTitle == 1 ? 16777215 : 12281361);
            var1.drawRect(var4, var5, indexSize, indexSize);
         } else {
            var1.setColor(6425);
            var1.fillRect(var4 - 1, var5 - 1, indexSize + 3, indexSize + 3);
            SmallImage.drawSmallImage(var1, 154, var4 + indexSize / 2, var5 + indexSize / 2, 0, 3);
            var1.setColor(12281361);
            var1.drawRect(var4, var5, indexSize, indexSize);
         }

         if (cj != null) {
            int var6 = 0;
            ItemOption var7 = null;
            if (cj.options != null) {
               for (int var8 = 0; var8 < cj.options.size(); var8++) {
                  if ((var7 = (ItemOption)cj.options.elementAt(var8)).c.a == 122) {
                     var6 = var7.a;
                  }
               }
            } else {
               Service.gI().requestItemInfo(cj.typeUI, cj.indexUI);
            }

            String var15 = TextGame.mw;
            String var9 = var6 + TextGame.kb;
            String var10 = TextGame.o;
            if (var3 == 0) {
               var15 = TextGame.mv;
               var9 = is[cj.upgrade] + TextGame.ka;
               var10 = TextGame.n;
            }

            mFont.i.drawString(var1, var15, var4 + indexSize / 2, var5 + 3 * indexSize / 2 + 2, 2);
            mFont.j.drawString(var1, var9, var4 + indexSize / 2, var5 + 3 * indexSize / 2 + 14, 2);
            String[] var11 = mFont.i.splitStrInLine(var10, 130);

            for (byte var13 = 0; var13 < var11.length; var13++) {
               mFont.i.drawString(var1, var11[var13], var4 + indexSize / 2, fd + fg - 25 + var13 * 12 - 2, 2);
            }

            return;
         }
      } catch (Exception var12) {
         var12.printStackTrace();
      }
   }

   private static void actSplitItemBag_gotngoc() {
      try {
         if (in) {
            if (Char.getMyChar().arrItemBag[indexSelect].isTypeMounts()) {
               cj = Char.getMyChar().arrItemBag[indexSelect];
               Char.getMyChar().arrItemBag[indexSelect] = null;
               return;
            }
         } else if (io && Char.getMyChar().arrItemBag[indexSelect].isTypeBody()) {
            cj = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
            return;
         }
      } catch (Exception var1) {
         GameCanvas.ak.setInfo(TextGame.c, (Command1)null, new Command1(TextGame.ah, 2), (Command1)null);
         GameCanvas.aj = GameCanvas.ak;
      }
   }

   private void paintGiaoDo(mGraphics var1) {
      if (iq) {
         if (aw == 0) {
            Item[] var2 = cb;
            String[] var3 = TextGame.gl;
            GameScr var4 = this;

            try {
               resetTranslate(var1);
               var4.paintItemFrame(var1, var3, true);
               if (var2 == null) {
                  GameCanvas.paintShukiren(fe + 90, fd + 75, var1, false);
                  mFont.e.drawString(var1, TextGame.y, fe + 90, fd + 90, 2);
                  return;
               }

               if (var2.length <= 30) {
                  ok = 5;
               } else if (var2.length % oj == 0) {
                  ok = var2.length / oj;
               } else {
                  ok = var2.length / oj + 1;
               }

               ba.setStyle(ok, indexSize, od, oe, oj * indexSize, 5 * indexSize, true, 6);
               ba.setClip(var1, od, oe, ba.e + 2, ba.f + 2);

               for (int var5 = 0; var5 < ok; var5++) {
                  for (int var6 = 0; var6 < oj; var6++) {
                     SmallImage.drawSmallImage(var1, 154, od + var6 * indexSize + indexSize / 2, oe + var5 * indexSize + indexSize / 2, 0, 3);
                     var1.setColor(12281361);
                     var1.drawRect(od + var6 * indexSize, oe + var5 * indexSize, indexSize, indexSize);
                  }
               }

               for (int var11 = 0; var11 < var2.length; var11++) {
                  Item var7;
                  if ((var7 = var2[var11]) != null) {
                     int var8 = var11 / oj;
                     int var9 = var11 - var8 * oj;
                     if (!var7.isLock) {
                        var1.setColor(12083);
                        var1.fillRect(od + var9 * indexSize + 1, oe + var8 * indexSize + 1, indexSize - 1, indexSize - 1);
                        SmallImage.drawSmallImage(var1, 154, od + var9 * indexSize + indexSize / 2, oe + var8 * indexSize + indexSize / 2, 0, 3);
                     }

                     SmallImage.drawSmallImage(var1, var7.template.iconID, od + var9 * indexSize + indexSize / 2, oe + var8 * indexSize + indexSize / 2, 0, 3);
                  }
               }

               if (indexTitle > 0 && indexSelect >= 0) {
                  int var12 = indexSelect / oj;
                  int var13 = indexSelect - var12 * oj;
                  var1.setColor(16777215);
                  var1.drawRect(od + var13 * indexSize, oe + var12 * indexSize, indexSize, indexSize);
                  paintSelectHighlight(od + var13 * indexSize, oe + var12 * indexSize, var1);
                  return;
               }
            } catch (Exception var10) {
            }

            return;
         }

         if (aw == 1) {
            this.paintBag(var1, TextGame.gl);
         }
      }
   }

   private void act_update_giaodo() {
      for (int var1 = 0; var1 < cb.length; var1++) {
         if (cb[var1] == null) {
            cb[var1] = Char.getMyChar().arrItemBag[indexSelect];
            Char.getMyChar().arrItemBag[indexSelect] = null;
            super.a = super.b = null;
            this.updateCommandForUI();
            return;
         }
      }
   }

   private void setCMD_act_GiaoDo() {
      MyVector var1 = new MyVector();

      for (int var2 = 0; var2 < cb.length; var2++) {
         if (cb[var2] != null) {
            var1.addElement(this.mp);
            break;
         }
      }

      if (cb.length > 0) {
         var1.addElement(new Command1(TextGame.gl[0], 403));
      }

      GameCanvas.af.startAt(var1);
   }

   private void actGiaoDoMoveOut() {
      Item var1 = getItemFocus(48);
      cb[indexSelect] = null;
      Char.getMyChar().arrItemBag[var1.indexUI] = var1;
      super.a = super.b = null;
      this.updateCommandForUI();
   }

   private static void sendGiaoDo() {
      Service.gI().giaodo(cb);
   }

   private void paintBijuu(mGraphics var1) {
      if (aw == 6) {
         var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
         Paint.paintFrame(fe, fd, ff, fg, var1);
         var1.setColor(Paint.a);
         paintTitle(var1, TextGame.fg[aw], true);
         resetTranslate(var1);
         var1.setColor(0);
         var1.fillRect(fe + 2, fd + 31, 171, fg - 34);
         var1.setColor(13606712);
         var1.drawRect(fe + 3, fd + 32, 168, fg - 37);
         var1.setColor(Paint.a);
         var1.fillRect(fe + 4, fd + 34, 166, fg - 39);
         if (currentCharViewInfo.cf[4] != null) {
            mFont.e.drawString(var1, currentCharViewInfo.cf[4].template.name, fe + 90, oe + 2, 2);
            int var2 = currentCharViewInfo.cf[4].sys + 1;

            for (int var3 = 0; var3 < var2; var3++) {
               SmallImage.drawSmallImage(var1, 628, fe + 90 + var3 * 12 - var2 * 6, oe + 20, 0, 3);
            }
         }

         for (int var9 = 0; var9 < currentCharViewInfo.cf.length - 1; var9++) {
            if (currentCharViewInfo.cf[var9] != null) {
               this.paintItem(var1, currentCharViewInfo.cf[var9], this.jw[var9], this.jx[var9]);
            } else {
               var1.setColor(6425);
               var1.fillRect(this.jw[var9] - 1, this.jx[var9] - 1, indexSize + 3, indexSize + 3);
               mFont.k.drawString(var1, TextGame.kj[var9 + 24][0], this.jw[var9] + indexSize / 2, this.jx[var9] + indexSize / 2 - 10, 2);
               mFont.k.drawString(var1, TextGame.kj[var9 + 24][1], this.jw[var9] + indexSize / 2, this.jx[var9] + indexSize / 2 + 2, 2);
            }

            if (indexSelect == var9 && indexTitle == 1 && indexSelect < 4) {
               var1.setColor(16777215);
            } else {
               var1.setColor(12281361);
            }

            var1.drawRect(this.jw[var9], this.jx[var9], indexSize, indexSize);
         }

         int var10 = this.jw[0] + indexSize + 7;
         int var12 = this.jx[0] - 5;
         var1.setColor(6425);
         var1.fillRect(var10, var12, 84, 75);
         if (indexSelect == 4) {
            var1.setColor(16777215);
         } else {
            var1.setColor(12281361);
         }

         var1.drawRect(var10, var12, 84, 75);
         if (currentCharViewInfo.mobVithu != null) {
            currentCharViewInfo.mobVithu.paintTopMobNew(var1, var10 + 35, var12 + 55);
            currentCharViewInfo.mobVithu.paintBoTomMobNew(var1, var10 + 35, var12 + 55);
         }

         int var4 = 0;
         var10 = 0;
         var12 = 0;
         if (currentCharViewInfo.cf[4] != null) {
            if (currentCharViewInfo.cf[4].options != null) {
               for (int var5 = 0; var5 < currentCharViewInfo.cf[4].options.size(); var5++) {
                  ItemOption var6;
                  if ((var6 = (ItemOption)currentCharViewInfo.cf[4].options.elementAt(var5)).c.a == 151) {
                     var4 = var6.a;
                  } else if (var6.c.a == 150) {
                     var10 = var6.a;
                  }
               }
            }

            var12 = currentCharViewInfo.cf[4].upgrade;
         }

         int var14 = od + 5;
         int var15 = oe + 112;
         mFont.e.drawString(var1, TextGame.du + ": ", var14, var15, 0);
         mFont.e.drawString(var1, String.valueOf(var12), var14 + 70, var15, 0);
         mFont var7 = mFont.e;
         String var8 = TextGame.iv[2] + ": ";
         var15 += 15;
         var7.drawString(var1, var8, var14, var15, 0);
         mFont.e.drawString(var1, String.valueOf(var10), var14 + 70, var15, 0);
         var7 = mFont.e;
         var8 = TextGame.ha + ": ";
         var15 += 17;
         var7.drawString(var1, var8, var14, var15, 0);
         mFont.e.drawString(var1, String.valueOf(var4), var14 + 70, var15, 0);
      }
   }

   private void actBijuuSelect() {
      MyVector var1 = new MyVector();
      if (qt == 0) {
         var1.addElement(new Command1(TextGame.jc, 5021));
         var1.addElement(new Command1(TextGame.fg[1], 5022));
         var1.addElement(this.ne);
      } else if (qt == 1) {
         var1.addElement(new Command1(TextGame.fg[aw], 502));
         var1.addElement(new Command1(TextGame.fg[1], 5022));
         var1.addElement(this.ne);
      } else if (qt == 2) {
         var1.addElement(new Command1(TextGame.fg[aw], 502));
         var1.addElement(new Command1(TextGame.jc, 5021));
         var1.addElement(this.ne);
      }

      GameCanvas.af.startAt(var1);
   }

   private static void actBijuuMenuPoint() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.cy, 5041));
      var0.addElement(new Command1(TextGame.cz, 5042));
      GameCanvas.af.startAt(var0);
   }

   private void doBijuuUpPoint() {
      if (indexTitle > 0 && indexTitle <= 4 || GameCanvas.g) {
         GameCanvas.al.show(TextGame.jw, this.ke, 1);
      }
   }

   private static void actBijuuUpPoint() {
      String var0;
      if ((var0 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.jq);
      } else {
         boolean var1 = false;

         int var2;
         try {
            var2 = Integer.parseInt(var0);
         } catch (Exception var4) {
            GameCanvas.readPart();
            return;
         }

         if (var2 <= 0) {
            GameCanvas.readPart();
         } else if (Char.getMyChar().pPoint != 0 && var2 <= Char.getMyChar().pPoint) {
            Service.gI().upPotential(indexTitle - 1, var2);
            GameCanvas.readPart();
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.jp);
         }
      }
   }

   private static void actBijuuKyNang() {
      MyVector var0;
      (var0 = new MyVector()).addElement(new Command1(TextGame.cy, 5051));
      var0.addElement(new Command1(TextGame.cz, 5052));
      GameCanvas.af.startAt(var0);
   }

   private void doBijuuUpSkill() {
      if (indexTitle > 0 && indexTitle <= 4) {
         GameCanvas.al.show(TextGame.jw, this.kf, 1);
      }
   }

   private static void actBijSkillUpPoint() {
      String var0;
      if ((var0 = GameCanvas.al.a.getTemplate()).trim().equals("")) {
         GameCanvas.actRemoveWaitAcceptFriend(TextGame.jq);
      } else {
         boolean var1 = false;

         int var2;
         try {
            var2 = Integer.parseInt(var0);
         } catch (Exception var4) {
            GameCanvas.readPart();
            return;
         }

         if (Char.getMyChar().sPoint != 0 && var2 <= Char.getMyChar().sPoint) {
            Service.gI().upSkill(Char.getMyChar().nClass.c[indexSelect].id, var2);
            GameCanvas.readPart();
         } else {
            GameCanvas.actRemoveWaitAcceptFriend(TextGame.jq);
            GameCanvas.aj = GameCanvas.ak;
         }
      }
   }

   public static void npc_h(int var0) {
      Npc var1;
      if ((var1 = npc_i(var0)) != null) {
         Char.move(var1.cx1, var1.cy1);
         Char.getMyChar().npcFocus = var1;
         Service.gI().openMenu(var1.npcTemplate.npcTemplateId);
      }
   }

   public static void npc_b(int var0, int var1, int var2) {
      if (System.currentTimeMillis() < 500L) {
         AutoUtil.sleep(500L - System.currentTimeMillis());
      }

      Npc var3;
      if ((var3 = npc_i(var0)) != null) {
         Char.move(var3.cx1, var3.cy1);
         Char.getMyChar().npcFocus = var3;
         Service.gI().menu((byte)0, var0, var1, var2);
      }
   }

   public static Npc npc_i(int var0) {
      Char var1 = Char.getMyChar();
      MyVector var2 = vNpc;
      int var3 = -1;
      Npc var4 = null;

      for (int var5 = 0; var5 < var2.size(); var5++) {
         Npc var6;
         if ((var6 = (Npc)var2.elementAt(var5)) != null && var0 == var6.npcTemplate.npcTemplateId) {
            int var7 = Res.distance(var1.cx1, var1.cy1, var6.cx1, var6.cy1);
            if (var3 == -1 || var7 < var3) {
               var3 = var7;
               var4 = var6;
            }
         }
      }

      return var4;
   }

   static {
      new MyVector();
      (GameCanvas.az = new Image[2])[0] = GameCanvas.loadImage("/m1.png");
      GameCanvas.az[1] = GameCanvas.loadImage("/m2.png");
      GameCanvas.imgPlus12 = GameCanvas.loadImage("/plus12.png");
      GameCanvas.ay = GameCanvas.loadImage("/Big4.png");
      if (GameCanvas.g) {
         jl = GameCanvas.loadImage("/hd/button.png");
         jm = GameCanvas.loadImage("/hd/button2.png");
         jn = GameCanvas.loadImage("/hd/hpp.png");
         jo = GameCanvas.loadImage("/hd/mpp.png");
         jp = GameCanvas.loadImage("/hd/right.png");
         jq = GameCanvas.loadImage("/hd/right2.png");
         jr = GameCanvas.loadImage("/hd/skill.png");
         eb = GameCanvas.loadImage("/hd/btnlf.png");
         jg = GameCanvas.loadImage("/hd/arrow.png");
         jh = GameCanvas.loadImage("/hd/arrow2.png");
         ji = GameCanvas.loadImage("/hd/chat.png");
         jk = GameCanvas.loadImage("/hd/focus.png");
         jj = GameCanvas.loadImage("/hd/menu.png");
         je = GameCanvas.loadImage("/hd/topbar.png");
         jf = GameCanvas.loadImage("/hd/transparent.png");
         dz = GameCanvas.loadImage("/hd/mapborder.png");
         ea = GameCanvas.loadImage("/hd/btnl.png");
      }

      ec = GameCanvas.loadImage("/hd/mat.png");
      ed = GameCanvas.loadImage("/hd/lua.png");
      byte[] var0 = RMS.loadRMS("dataVersion");
      byte[] var1 = RMS.loadRMS("mapVersion");
      byte[] var2 = RMS.loadRMS("skillVersion");
      byte[] var3 = RMS.loadRMS("itemVersion");
      if (var0 != null) {
         dq = var0[0];
      }

      if (var1 != null) {
         dr = var1[0];
      }

      if (var2 != null) {
         ds = var2[0];
      }

      if (var3 != null) {
         dt = var3[0];
      }

      jy = new Skill[3];
      jz = new Skill[5];
      fa = 0;
      lk = new int[5];
      ll = new int[5];
      lm = new int[5];
      ln = new int[5];
      lo = new int[5];
      lj = new String[5];
      lp = new int[8];

      for (int var4 = 0; var4 < 5; var4++) {
         lo[var4] = -1;
      }

      ff = 140;
      fg = 160;
      oj = 6;
      op = "Shop Online";
      new MyVector();
      fh = 0;
      fk = "";
      fl = "";
      fp = 0;
      qt = 0;
   }
}
