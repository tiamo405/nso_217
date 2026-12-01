/*
 * Decompiled with CFR 0.152.
 */
package nso.model;

import java.util.Enumeration;
import nso.app.GameCanvas;
import nso.auto.Auto;
import nso.auto.AutoUtil;
import nso.auto.Code;
import nso.chat.ChatManager;
import nso.chat.ChatPopup;
import nso.effect.Arrow;
import nso.effect.DataSkillEff;
import nso.effect.Domsang;
import nso.effect.Effect;
import nso.effect.EffectCharPaint;
import nso.effect.EffectPaint;
import nso.effect.Lightning;
import nso.effect.ServerEffect;
import nso.effect.SkillInfoPaint;
import nso.effect.SkillPaint;
import nso.graphics.Part;
import nso.graphics.SmallImage;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.CharPartInfo;
import nso.model.Clan;
import nso.model.EPosition;
import nso.model.Item;
import nso.model.ItemOption;
import nso.model.ItemTemplates;
import nso.model.MainObject;
import nso.model.MovePoint;
import nso.model.NClass;
import nso.model.Party;
import nso.model.Skill;
import nso.model.Task;
import nso.model.TaskOrder;
import nso.model.Waypoint;
import nso.model.template.SkillTemplate;
import nso.net.Message;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.ui.InfoMe;
import nso.util.Log;
import nso.util.MpCastLedger;
import nso.util.MyVector;
import nso.util.NinjaUtil;
import nso.util.Res;
import nso.util.mHashtable;
import nso.world.ItemMap;
import nso.world.Mob;
import nso.world.Npc;
import nso.world.TileMap;

public class Char
extends MainObject {
    public Char pthan;
    public boolean isHuman;
    public boolean isNhanban;
    public boolean d;
    private int fm;
    private int fn;
    public long e;
    public ChatPopup f;
    public long cEXP;
    public long cExpDown;
    private int fo;
    private int fp;
    public int cx1;
    public int cy1;
    public int k;
    public int l;
    public int m;
    private int fq;
    private int fr;
    public int statusMe;
    public int cdir;
    public int idChar;
    public int cgender;
    public int ctaskId;
    public int cspeed;
    public int cdame;
    public int cdameDown;
    public int cLevel;
    public int cMP;
    public int cMaxMP;
    public int cHP;
    public int cHpNew;
    public int cMaxHP;
    private int fs;
    public int eff5BuffHp;
    public int eff5BuffMp;
    public long ae;
    public int pPoint;
    public int sPoint;
    public int pointUydanh;
    public int pointNon;
    public int pointVukhi;
    public int pointAo;
    public int pointLien;
    public int pointGangtay;
    public int pointNhan;
    public int pointQuan;
    public int pointNgocboi;
    public int pointGiay;
    public int pointPhu;
    public int as;
    public int countFinishDay;
    public int countLoopBoos;
    public int limitTiemnangso;
    public int limitKynangso;
    public int ax;
    public int ay;
    public int countPB;
    public int[] potential;
    public String cName;
    public String cClanName;
    public byte ctypeClan;
    public static Clan be;
    public int bf;
    public int bg;
    public int bh;
    public int bi;
    public boolean bj;
    private boolean cmtoChar;
    public boolean bk;
    public int bm;
    private int fv;
    public boolean bn;
    public boolean bo;
    public boolean bp;
    private boolean fw;
    public boolean bq;
    public int xu;
    public int bs;
    public int yen;
    public int luong;
    public NClass nClass;
    public MyVector vSkill;
    public MyVector vSkillFight;
    public MyVector by;
    private MyVector fx;
    public Skill myskill;
    public Task ca;
    private boolean fy;
    public Item[] arrItemBag;
    public Item[] arrItemBox;
    public Item[] arrItemBody;
    public Item[] arrItemMounts;
    public Item[] cf;
    public short cResFire;
    public short cResIce;
    public short cResWind;
    public short cMiss;
    public short cExactly;
    public short cFatal;
    public byte cPk;
    public byte cTypePk;
    public short cReactDame;
    public short sysUp;
    public short sysDown;
    public Mob mobFocus;
    public Mob mobMe;
    public Mob mobVithu;
    public Npc npcFocus;
    public Char charFocus;
    public ItemMap itemFocus;
    public MyVector focus;
    public Mob[] attMobs;
    public Char[] attChars;
    public short[] moveFast;
    public int db;
    public int dc;
    public byte dd;
    public int de;
    public int df;
    public int dg;
    private int fz;
    private int ga;
    public boolean dh;
    public static boolean dunghp;
    public static boolean dungmp;
    public static boolean dungthucan;
    public static boolean dunghotro;
    public static boolean dm;
    public static boolean dn;
    public static boolean doa;
    public static boolean dp;
    public static boolean dq;
    public static boolean dr;
    public static int ds;
    public static int dt;
    public static int du;
    public static int dv;
    private long gb;
    public MyVector dw;
    public static int dx;
    public static int dy;
    private long gc;
    public long dz;
    public static final int[][][] ea;
    private static Char myChar;
    private int ge;
    public int eb;
    public int ec;
    public int ed;
    public int ee;
    public MyVector ef;
    public static boolean eg;
    public static boolean eh;
    public boolean ei;
    public boolean ej;
    public boolean ek;
    public MovePoint el;
    private int gf;
    private boolean gg;
    public long gh;
    public int em;
    private long gi;
    private static boolean gj;
    private int gk;
    private int gl;
    private int gm;
    private int gn;
    private long go;
    private boolean gp;
    public static byte[] en;
    private long gq;
    private long timelastSendmove;
    private static short gs;
    public short head;
    public short leg;
    public short body;
    public short weapon;
    public short es;
    public short et;
    private int gt;
    public int eu;
    private EffectCharPaint gu;
    public EffectCharPaint ev;
    private int gv;
    private int gw;
    private int gx;
    private int gy;
    private int gz;
    private int ha;
    private int hb;
    private int hc;
    private int hd;
    private int he;
    private EffectCharPaint hf;
    private EffectCharPaint hg;
    private EffectCharPaint hh;
    public Arrow ew;
    public SkillPaint ex;
    public EffectPaint[] hi;
    private int hj;
    private byte hk;
    private static mHashtable hl;
    private int hm;
    private int hn;
    private int ho;
    private int hp;
    private int hq;
    private int hr;
    private int hs;
    private int ht;
    private int[] hv;
    private int hw;
    private int hx;
    private int hy;
    private int hz;
    private int ia;
    private int ib;
    private int ic;
    private int id;
    private int ie;
    private int ifa;
    private int ig;
    private int ih;
    private int ii;
    private int ij;
    private int ik;
    private int il;
    private int im;
    private int in;
    public short ID_Body;
    public short ID_PP;
    public short ID_HAIR;
    public short ID_LEG;
    public short ID_HORSE;
    private short ID_NAME;
    private short ID_RANK;
    public short ID_MAT_NA;
    private short ID_Bien_Hinh;
    public short ID_WEA_PONE;
    public short ff;
    private byte ColorName;
    private static mFont[] is;
    private int it;
    private int iu;
    private int iv;
    private int iw;
    private byte[] ix;
    private int iy;
    private int iz;
    private short[] ja;
    private int jb;
    private int jc;
    private int jd;
    private int je;
    private byte jf;
    private byte jg;
    private int jh;
    private int ji;
    private byte jj;
    public static boolean fg;
    public static boolean autocl;
    public static boolean quaithuong;
    public static boolean quaitinhanh;
    public static boolean quaithulinh;
    public static boolean nepk;
    public static boolean chuyenmap;
    public static boolean danhtheonhom;
    public static boolean santatl;
    public static boolean tusathetmp;
    public static boolean automuathucan;
    public static boolean nhat_hpmp;
    public static boolean nhat_da;
    public static int lv_hpmp;
    public static int lv_da;
    public static boolean nhat_yen;
    public static int lv_luyenda;
    public static boolean luyen_da;
    public static int lv_tbi;
    public static boolean nhat_tbi;
    public static boolean nhat_vpnv;
    public static boolean nhat_svc;
    public static boolean remap;
    public static boolean reconnect;
    public static boolean dung_pthan;
    public static boolean autoCongTiemNang;
    public static boolean autoCongKyNang;
    public static boolean autottt;
    public static boolean autottc;
    public static boolean automuacl;
    public short fh;
    public short fi;
    public boolean fj;
    public Skill fk;
    public boolean fl;
    private int jk;
    private int jl;
    private int jm;
    private int jn;
    private int[][] jo;
    private int jp;
    private int jq;
    private int jr;

    public int getdxSkill() {
        return this.myskill != null ? this.myskill.ngang() : 0;
    }

    public int getdySkill() {
        return this.myskill != null ? this.myskill.cao() : 0;
    }

    public Char() {
        short[] sArray = new short[]{-1, -1, -1, -1};
        this.fm = 0;
        this.fn = 0;
        this.cx1 = 24;
        this.cy1 = 24;
        this.statusMe = 5;
        this.cdir = 1;
        this.potential = new int[4];
        new MyVector();
        this.cClanName = "";
        this.bf = 22;
        this.bg = 32;
        this.bh = 11;
        this.bi = 16;
        this.bj = true;
        this.bn = false;
        this.bo = false;
        this.fw = false;
        this.bq = false;
        this.vSkill = new MyVector();
        this.vSkillFight = new MyVector();
        this.by = new MyVector();
        this.fx = new MyVector();
        this.fy = true;
        this.arrItemMounts = new Item[5];
        this.cf = new Item[5];
        this.focus = new MyVector();
        this.db = -9999;
        this.dc = -9999;
        this.gb = 0L;
        this.dw = new MyVector();
        this.ef = new MyVector();
        this.gf = 0;
        this.gh = System.currentTimeMillis();
        this.em = 0;
        this.go = 0L;
        this.gp = false;
        this.es = (short)-1;
        this.et = (short)-1;
        this.gt = -1;
        this.eu = -1;
        this.hf = null;
        this.hg = null;
        this.hh = null;
        this.ew = null;
        this.hm = 0;
        this.hn = 0;
        this.ho = 0;
        this.hp = 0;
        this.hq = 0;
        this.hr = 0;
        this.hs = 0;
        this.ht = 0;
        this.hv = new int[]{1715, 1737, 1714, 1738};
        this.ID_Body = (short)-1;
        this.ID_PP = (short)-1;
        this.ID_HAIR = (short)-1;
        this.ID_LEG = (short)-1;
        this.ID_HORSE = (short)-1;
        this.ID_NAME = (short)-1;
        this.ID_RANK = (short)-1;
        this.ID_MAT_NA = (short)-1;
        this.ID_Bien_Hinh = (short)-1;
        this.ID_WEA_PONE = (short)-1;
        this.ff = (short)-1;
        this.ColorName = 0;
        this.ja = new short[]{2, 2, 3, 3, 4, 4, 5, 5, 6, 6};
        this.jh = 0;
        this.ji = 0;
        this.jj = (byte)2;
        this.jo = new int[][]{{3049, 3050}, {3051, 3051, 3052, 3052, 3053, 3053}, {3054}, {3055}, {3056}, {3049, 3049, 3049, 3050, 3050, 3050}};
        this.statusMe = 6;
    }

    public final int getSys() {
        if (this.nClass.a != 1 && this.nClass.a != 2) {
            if (this.nClass.a != 3 && this.nClass.a != 4) {
                return this.nClass.a != 5 && this.nClass.a != 6 ? 0 : 3;
            }
            return 2;
        }
        return 1;
    }

    public final int getSpeed() {
        if (Code.isFakeRun) {
            return Code.fakeRun;
        }
        return !this.bo && !this.bn ? this.cspeed : this.cspeed + 2;
    }

    public final boolean isUseLongRangeWeapon() {
        return this.nClass.a == 2 || this.nClass.a == 4 || this.nClass.a == 6;
    }

    public static Char getMyChar() {
        if (myChar == null) {
            myChar = new Char();
            new Char().bk = true;
            Char.myChar.cmtoChar = true;
            Char.myChar.timelastSendmove = System.currentTimeMillis();
        }
        return myChar;
    }

    public final String displayName() {
        Char char_ = Char.getMyChar();
        return ChatManager.hideIngameName && char_ != null && this == char_ ? "nsotientv" : this.cName;
    }

    public Skill findSkillById(int n) {
        for (int i = 0; i < this.vSkill.size(); ++i) {
            Skill skill = (Skill)this.vSkill.elementAt(i);
            if (skill.template.id != n) continue;
            return skill;
        }
        return null;
    }

    public static void resetStaticFlags() {
        dq = false;
        doa = false;
        dn = false;
        dm = false;
        dp = false;
        dr = false;
        myChar = null;
    }

    public final void readParam(Message message) {
        try {
            this.cspeed = message.reader().readByte();
            this.cMaxHP = message.reader().readInt();
            this.cMaxMP = message.reader().readInt();
        }
        catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("Char.readParam()");
        }
    }

    public static int getQuantityItem(int n) {
        Item[] itemArray = Char.getMyChar().arrItemBag;
        int n2 = 0;
        for (int i = 0; i < itemArray.length; ++i) {
            if (itemArray[i] == null || itemArray[i].template.id != n) continue;
            if (itemArray[i].template.isUpToUp) {
                n2 += itemArray[i].quantity;
                continue;
            }
            ++n2;
        }
        return n2;
    }

    public final int getIndexBag(int n) {
        for (int i = 0; i < this.arrItemBag.length; ++i) {
            if (this.arrItemBag[i] == null || this.arrItemBag[i].template.id != n) continue;
            return i;
        }
        return -1;
    }

    public static Item getItem(int n) {
        Item[] itemArray = Char.getMyChar().arrItemBag;
        for (int i = 0; i < itemArray.length; ++i) {
            Item item = itemArray[i];
            if (item == null || item.template.id != n) continue;
            return item;
        }
        return null;
    }

    public final void bagSort() {
        try {
            int n;
            Item item;
            int n2;
            MyVector myVector = new MyVector();
            for (n2 = 0; n2 < this.arrItemBag.length; ++n2) {
                item = this.arrItemBag[n2];
                if (item == null || !item.template.isUpToUp || item.isExpires) continue;
                myVector.addElement(item);
            }
            for (n2 = 0; n2 < myVector.size(); ++n2) {
                item = (Item)myVector.elementAt(n2);
                if (item == null) continue;
                for (n = n2 + 1; n < myVector.size(); ++n) {
                    Item item2 = (Item)myVector.elementAt(n);
                    if (item2 == null || !item.template.equals(item2.template) || item.isLock != item2.isLock) continue;
                    item.quantity += item2.quantity;
                    this.arrItemBag[item2.indexUI] = null;
                    myVector.setElementAt(null, n);
                }
            }
            block5: for (n2 = 0; n2 < this.arrItemBag.length; ++n2) {
                if (this.arrItemBag[n2] == null) continue;
                for (n = 0; n <= n2; ++n) {
                    if (this.arrItemBag[n] != null) continue;
                    this.arrItemBag[n] = this.arrItemBag[n2];
                    this.arrItemBag[n].indexUI = n;
                    this.arrItemBag[n2] = null;
                    continue block5;
                }
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("Char.bagSort()");
        }
    }

    public final void boxSort() {
        try {
            int n;
            Item item;
            int n2;
            MyVector myVector = new MyVector();
            for (n2 = 0; n2 < this.arrItemBox.length; ++n2) {
                item = this.arrItemBox[n2];
                if (item == null || !item.template.isUpToUp || item.isExpires) continue;
                myVector.addElement(item);
            }
            for (n2 = 0; n2 < myVector.size(); ++n2) {
                item = (Item)myVector.elementAt(n2);
                if (item == null) continue;
                for (n = n2 + 1; n < myVector.size(); ++n) {
                    Item item2 = (Item)myVector.elementAt(n);
                    if (item2 == null || !item.template.equals(item2.template) || item.isLock != item2.isLock) continue;
                    item.quantity += item2.quantity;
                    this.arrItemBox[item2.indexUI] = null;
                    myVector.setElementAt(null, n);
                }
            }
            block5: for (n2 = 0; n2 < this.arrItemBox.length; ++n2) {
                if (this.arrItemBox[n2] == null) continue;
                for (n = 0; n <= n2; ++n) {
                    if (this.arrItemBox[n] != null) continue;
                    this.arrItemBox[n] = this.arrItemBox[n2];
                    this.arrItemBox[n].indexUI = n;
                    this.arrItemBox[n2] = null;
                    continue block5;
                }
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("Char.boxSort()");
        }
    }

    public final void useItem(int n) {
        block7: {
            Item item;
            block6: {
                item = this.arrItemBag[n];
                if (!item.isTypeBody()) break block6;
                item.isLock = true;
                item.typeUI = 5;
                Item item2 = this.arrItemBody[item.template.type];
                this.arrItemBag[n] = null;
                if (item2 != null) {
                    item2.typeUI = 3;
                    this.arrItemBody[item.template.type] = null;
                    item2.indexUI = n;
                    this.arrItemBag[n] = item2;
                }
                item.indexUI = item.template.type;
                this.arrItemBody[item.indexUI] = item;
                for (int i = 0; i < this.arrItemBody.length; ++i) {
                    Item item3 = this.arrItemBody[i];
                    if (item3 == null) continue;
                    if (item3.template.type == 1) {
                        this.weapon = item3.template.part;
                        continue;
                    }
                    if (item3.template.type == 2) {
                        this.body = item3.template.part;
                        continue;
                    }
                    if (item3.template.type != 6) continue;
                    this.leg = item3.template.part;
                }
                break block7;
            }
            if (!item.isTypeNgocKham()) break block7;
            item.isLock = true;
            item.typeUI = 41;
            this.arrItemBag[n] = null;
            for (int i = 0; i < this.arrItemMounts.length; ++i) {
                int n2 = item.template.type - 29;
                if (n2 != i) continue;
                Item item4 = this.arrItemMounts[n2];
                if (item4 != null) {
                    item4.typeUI = 41;
                    this.arrItemMounts[n2] = null;
                    item4.indexUI = n;
                    this.arrItemBag[n] = item4;
                }
                item.indexUI = item.template.type;
                this.arrItemMounts[n2] = item;
                return;
            }
        }
    }

    public final Skill getSkill(SkillTemplate skillTemplate) {
        for (int i = 0; i < this.vSkill.size(); ++i) {
            Skill skill = (Skill)this.vSkill.elementAt(i);
            if (!skill.template.equals(skillTemplate)) continue;
            return skill;
        }
        return null;
    }

    private boolean isInWaypoint() {
        int n = TileMap.t.size();
        for (int n2 = 0; n2 < n; n2 = (int)((byte)(n2 + 1))) {
            Waypoint waypoint = (Waypoint)TileMap.t.elementAt(n2);
            if (this.cx1 < waypoint.a || this.cx1 > waypoint.c || this.cy1 < waypoint.b || this.cy1 > waypoint.d) continue;
            return true;
        }
        return false;
    }

    private static int getDistance(int n, int n2) {
        return Res.abs(n - n2);
    }

    private void updateFramecharByhorse() {
        if (this.ID_HORSE == -1) {
            this.jh = 0;
            this.ji = 0;
        } else {
            DataSkillEff dataSkillEff = Char.getPartEff(this.ID_HORSE, true);
            if (dataSkillEff != null && dataSkillEff.d) {
                if (this.ix == null) {
                    this.ix = dataSkillEff.g;
                }
                this.jh = dataSkillEff.p + dataSkillEff.m[this.getFrameHores()];
                this.ji = dataSkillEff.o + dataSkillEff.l[this.getFrameHores()];
                if (this.cdir == 1) {
                    this.ji = -this.ji;
                }
                this.ix = this.statusMe != 1 && this.statusMe != 6 ? (this.statusMe != 2 && this.statusMe != 10 ? (this.statusMe == 4 ? dataSkillEff.j : (this.statusMe == 3 ? dataSkillEff.i : dataSkillEff.g)) : dataSkillEff.h) : dataSkillEff.g;
                if (GameCanvas.w % 3 == 0) {
                    this.iw = (this.iw + 1) % this.ix.length;
                    this.gm = dataSkillEff.k[this.getFrameHores()];
                }
                this.bm = this.gm;
            }
        }
    }

    public void update() {
        Char char_;
        Object object;
        Skill skill;
        Domsang domsang;
        int n;
        Object object2;
        int n2;
        int n3;
        int n4;
        DataSkillEff dataSkillEff;
        if (this.ID_NAME > -1 && (dataSkillEff = Char.getPartEff(this.ID_NAME, false)) != null && dataSkillEff.c != null) {
            ++this.hx;
            if (this.hx > dataSkillEff.c.length - 1) {
                this.hx = 0;
            }
            this.hw = dataSkillEff.c[this.hx];
        }
        if (this.ID_RANK > -1 && (dataSkillEff = Char.getPartEff(this.ID_RANK, false)) != null && dataSkillEff.c != null) {
            ++this.hz;
            if (this.hz > dataSkillEff.c.length - 1) {
                this.hz = 0;
            }
            this.hy = dataSkillEff.c[this.hz];
        }
        if (this.ff > -1 && (dataSkillEff = Char.getPartEff(this.ff, false)) != null && dataSkillEff.c != null) {
            ++this.ih;
            if (this.ih > dataSkillEff.c.length - 1) {
                this.ih = 0;
            }
            this.ig = dataSkillEff.c[this.ih];
        }
        this.gk = this.cx1;
        this.gl = this.cy1;
        if (GameCanvas.w % 3 == 0 && (dataSkillEff = Char.getPartEff(this.ID_HORSE, true)) != null && dataSkillEff.d) {
            this.iz = (this.iz + 1) % dataSkillEff.g.length;
        }
        if (this.arrItemBody != null && this.arrItemBody[10] == null && this.mobMe != null) {
            this.mobMe = null;
        }
        if (this.ID_Bien_Hinh > -1) {
            this.id = (this.id + 1) % 10;
        }
        if (this.ID_MAT_NA > -1) {
            this.ib = (this.ib + 1) % 9;
        }
        if (this.ID_WEA_PONE > -1) {
            this.ifa = (this.ifa + 1) % 10;
        }
        if (this.ID_LEG > -1) {
            this.ij = (this.ij + 1) % 10;
        }
        if (this.ID_Body > -1) {
            this.il = (this.il + 1) % 10;
        }
        if (this.ID_HAIR > -1) {
            this.in = (this.in + 1) % 10;
        }
        if (this.ID_PP > -1) {
            this.iu = (this.iu + 1) % 10;
        }
        if (this.bk && this.cHP > 0) {
            n4 = Char.getDistance(this.eb, this.cx1);
            n3 = Char.getDistance(this.ec, this.cy1);
            if (!(n4 <= 0 && n3 <= 0 || System.currentTimeMillis() - this.gi < 250L && !Code.isFakeRun)) {
                gj = true;
            }
            if (gj) {
                gj = false;
                if (!eg) {
                    Service.gI().charMove(this.cx1, this.cy1);
                }
                this.gi = System.currentTimeMillis();
                this.eb = this.cx1;
                this.ec = this.cy1;
            }
        }
        if (this.ID_HORSE <= 0) {
            this.ji = 0;
            this.jh = 0;
        }
        if (this.mobVithu != null) {
            if (this.mobVithu != null) {
                this.mobVithu.ab = this;
            }
            if (this.mobVithu.getTemplate() != null && this.mobVithu.getTemplate().d == 1) {
                if (Mob.getDistance(this.mobVithu.x1, this.mobVithu.y1, this.cx1, this.cy1) > Mob.b[this.mobVithu.s].a + 100) {
                    this.mobVithu.i = this.cx1 + (3 - GameCanvas.w % 6) * 6;
                    this.mobVithu.j = this.cy1 - 60;
                    n4 = this.mobVithu.i - this.mobVithu.x1;
                    n3 = this.mobVithu.j - this.mobVithu.y1;
                    if (n4 > 50 || n4 < -50) {
                        this.mobVithu.x1 += n4 / 10;
                    }
                    if (n3 > 50 || n3 < -50) {
                        this.mobVithu.y1 += n3 / 10;
                    }
                }
                this.mobVithu.update();
            } else {
                if (this.mobVithu.status != 3) {
                    if (this.cdir == -1) {
                        this.mobVithu.i = this.cx1 + 20;
                        this.mobVithu.j = this.cy1;
                        this.mobVithu.dir = this.cdir;
                        this.mobVithu.y1 = this.cy1 - 20;
                    } else {
                        this.mobVithu.i = this.cx1 - 20;
                        this.mobVithu.j = this.cy1;
                        this.mobVithu.dir = this.cdir;
                        this.mobVithu.y1 = this.cy1 - 20;
                    }
                    n4 = this.mobVithu.i - this.mobVithu.x1;
                    n3 = this.mobVithu.j - this.mobVithu.y1;
                    this.mobVithu.x1 = n4 <= 50 && n4 >= -50 ? (this.mobVithu.x1 += n4) : (this.mobVithu.x1 += n4 / 10);
                    if (n3 > 50 || n3 < -50) {
                        this.mobVithu.y1 += n3 / 10;
                    }
                }
                this.mobVithu.update();
            }
        }
        if (this.mobMe != null) {
            if (this.mobMe != null && this.mobMe.s >= 236) {
                if (this.mobMe != null) {
                    this.mobMe.ab = this;
                }
                if (this.mobMe.s != 122 && this.mobMe.s != 70 && (this.mobMe.getTemplate() == null || this.mobMe.getTemplate().d != 1)) {
                    if (this.mobMe.status != 3) {
                        if (this.cdir == -1) {
                            this.mobMe.i = this.cx1 + 20;
                            this.mobMe.j = this.cy1;
                            this.mobMe.dir = this.cdir;
                            this.mobMe.y1 = this.cy1 - 20;
                        } else {
                            this.mobMe.i = this.cx1 - 20;
                            this.mobMe.j = this.cy1;
                            this.mobMe.dir = this.cdir;
                            this.mobMe.y1 = this.cy1 - 20;
                        }
                        n4 = this.mobMe.i - this.mobMe.x1;
                        n3 = this.mobMe.j - this.mobMe.y1;
                        this.mobMe.x1 = n4 <= 50 && n4 >= -50 ? (this.mobMe.x1 += n4) : (this.mobMe.x1 += n4 / 10);
                        if (n3 > 50 || n3 < -50) {
                            this.mobMe.y1 += n3 / 10;
                        }
                    }
                    this.mobMe.update();
                } else {
                    if (this.mobMe.status != 3) {
                        this.mobMe.i = this.cx1 + (3 - GameCanvas.w % 6) * 6;
                        this.mobMe.j = this.cy1 - 60;
                    }
                    this.mobMe.update();
                }
            } else if (this.mobMe.s == 122 || this.mobMe.s == 70 || this.mobMe.getTemplate() != null && this.mobMe.getTemplate().d == 1) {
                if (this.mobMe.status != 3) {
                    this.mobMe.i = this.cx1 + (3 - GameCanvas.w % 6) * 6;
                    this.mobMe.j = this.cy1 - 60;
                    n4 = this.mobMe.i - this.mobMe.x1;
                    n3 = this.mobMe.j - this.mobMe.y1;
                    if (n4 > 50 || n4 < -50) {
                        this.mobMe.x1 += n4 / 10;
                    }
                    if (n3 > 50 || n3 < -50) {
                        this.mobMe.y1 += n3 / 10;
                    }
                }
                this.mobMe.update();
            } else {
                if (this.mobMe.status != 3) {
                    if (this.cdir == -1) {
                        this.mobMe.i = this.cx1 + 20;
                        this.mobMe.j = this.cy1;
                        this.mobMe.dir = this.cdir;
                        this.mobMe.y1 = this.cy1 - 20;
                    } else {
                        this.mobMe.i = this.cx1 - 20;
                        this.mobMe.j = this.cy1;
                        this.mobMe.dir = this.cdir;
                        this.mobMe.y1 = this.cy1 - 20;
                    }
                    n4 = this.mobMe.i - this.mobMe.x1;
                    n3 = this.mobMe.j - this.mobMe.y1;
                    this.mobMe.x1 = n4 <= 50 && n4 >= -50 ? (this.mobMe.x1 += n4) : (this.mobMe.x1 += n4 / 10);
                    if (n3 > 50 || n3 < -50) {
                        this.mobMe.y1 += n3 / 10;
                    }
                }
                this.mobMe.update();
            }
        }
        this.gg = false;
        if (this.dd > 0 && GameCanvas.w % 2 == 0) {
            this.dd = (byte)(this.dd - 1);
            if (this.dd == 30 || this.dd == 60) {
                this.dd = 0;
            }
        }
        if (this.myskill != null && (this.myskill.template.id == 77 || this.myskill.template.id == 73)) {
            this.updateSkillPaint();
        }
        this.updateSkillPaint();
        if (this.mobMe != null) {
            this.mobMe.update();
        }
        if (this.mobVithu != null) {
            this.mobVithu.update();
        }
        if (this.ew != null) {
            this.ew.update();
        }
        if (this.arrItemMounts[4] != null && this.arrItemMounts[4].options != null) {
            for (n2 = 0; n2 < this.arrItemMounts[4].options.size(); ++n2) {
                object2 = (ItemOption)this.arrItemMounts[4].options.elementAt(n2);
                if (((ItemOption)object2).c.a != 66) continue;
                this.em = ((ItemOption)object2).a;
            }
        }
        if (this.bo && this.em < 500) {
            this.bo = false;
        }
        if (this.bo) {
            if (this.arrItemMounts[4].template.id == 443 && this.arrItemMounts[4].sys >= 2) {
                if (this.hv[1] == 1737) {
                    int n5 = this.cdir;
                    n = 1;
                    this.jl -= 5;
                }
                if (this.cdir != 1) {
                    object2 = new Domsang(this.jk - 4, this.jl, 0);
                    domsang = new Domsang(this.jk - 1, this.jl, 0);
                } else {
                    object2 = new Domsang(this.jk + 4, this.jl, 0);
                    domsang = new Domsang(this.jk + 1, this.jl, 0);
                }
                if (this.statusMe != 1 || this.statusMe != 6) {
                    this.fx.addElement(object2);
                    this.fx.addElement(domsang);
                }
            }
            for (n2 = 0; n2 < this.fx.size(); ++n2) {
                object2 = (Domsang)this.fx.elementAt(n2);
                ((Domsang)object2).update();
                if (((Domsang)object2).a < 6) continue;
                this.fx.removeElementAt(n2);
            }
        } else if (this.bn) {
            if (this.arrItemMounts[4].template.id == 524 && this.arrItemMounts[4].sys >= 2) {
                if (this.cdir != 1) {
                    object2 = new Domsang(this.jk, this.jl, 1);
                    domsang = new Domsang(this.jm, this.jn, 1);
                } else {
                    object2 = new Domsang(this.jk, this.jl, 1);
                    domsang = new Domsang(this.jm, this.jn, 1);
                }
                if ((this.statusMe == 2 || this.statusMe == 10) && GameCanvas.w % 3 == 0) {
                    this.fx.addElement(object2);
                    this.fx.addElement(domsang);
                }
            }
            for (n2 = 0; n2 < this.fx.size(); ++n2) {
                object2 = (Domsang)this.fx.elementAt(n2);
                ((Domsang)object2).update();
                if (((Domsang)object2).a < 6) continue;
                this.fx.removeElementAt(n2);
            }
        } else {
            for (n2 = 0; n2 < this.fx.size(); ++n2) {
                object2 = (Domsang)this.fx.elementAt(n2);
                ((Domsang)object2).update();
                if (((Domsang)object2).a < 6) continue;
                this.fx.removeElementAt(n2);
            }
        }
        if (this.bk && dunghp && Code.mode == null && this.cHP < this.cMaxHP * ds / 100 && System.currentTimeMillis() - this.gh > 2000L && this.statusMe != 14 && this.statusMe != 5 && this.cHP > 0) {
            if (this.by.size() == 0) {
                for (n2 = 0; n2 < this.arrItemBag.length; ++n2) {
                    Item item = this.arrItemBag[n2];
                    if (item == null || item.template.type != 16 || item.template.level != ds) continue;
                    GameScr.gI();
                    GameScr.doUseHP();
                    this.gh = System.currentTimeMillis();
                    break;
                }
            } else {
                for (n2 = 0; n2 < this.by.size() && ((Effect)Char.getMyChar().by.elementAt((int)n2)).e.b != 17; ++n2) {
                    if (n2 != this.by.size() - 1) continue;
                    GameScr.gI();
                    GameScr.doUseHP();
                    this.gh = System.currentTimeMillis();
                }
            }
        }
        if (this.bk && dungthucan && GameCanvas.w % 10 == 0 && !GameScr.ct && this.statusMe != 14 && this.statusMe != 5 && this.cHP > 0) {
            if (this.by.size() == 0) {
                for (n2 = 0; n2 < this.arrItemBag.length; ++n2) {
                    Item item = this.arrItemBag[n2];
                    if (item == null || item.template.type != 18 || item.template.level != du) continue;
                    Service.gI().useItem(n2);
                    break;
                }
            } else {
                block23: for (n2 = 0; n2 < this.by.size() && ((Effect)Char.getMyChar().by.elementAt((int)n2)).e.b != 0; ++n2) {
                    if (n2 != this.by.size() - 1) continue;
                    for (n3 = 0; n3 < this.arrItemBag.length; ++n3) {
                        Item item = this.arrItemBag[n3];
                        if (item == null || item.template.type != 18 || item.template.level != du) continue;
                        Service.gI().useItem(n3);
                        continue block23;
                    }
                }
            }
        }
        if (this.bk && dunghotro && !TileMap.phong_ae && Code.mode == null && Char.getMyChar().statusMe != 14 && Char.getMyChar().statusMe != 5 && this.cHP > 0 && System.currentTimeMillis() - this.gb > 500L) {
            for (n2 = 0; n2 < this.vSkill.size(); ++n2) {
                boolean bl = false;
                skill = (Skill)this.vSkill.elementAt(n2);
                if (skill.template.id >= 67 && skill.template.id <= 72 || skill.template.id == 15 || skill == null || skill.template.type != 2 || skill.isCooldown()) continue;
                for (n = 0; n < this.by.size(); ++n) {
                    object = (Effect)this.by.elementAt(n);
                    if (object == null || ((Effect)object).e.c != skill.template.e) continue;
                    bl = true;
                    break;
                }
                if (bl) continue;
                GameScr.gI().doUseSkill(skill, true, false);
                Service.gI().sendUseSkillMyBuff();
                this.saveLoadPreviousSkill();
                this.gb = System.currentTimeMillis();
                break;
            }
        }
        if (this.bk && dungmp && Code.mode == null && this.cMP < this.cMaxMP * dt / 100 && GameCanvas.w % 4 == 0 && this.statusMe != 14 && this.statusMe != 5 && this.cHP > 0) {
            GameScr.gI();
            GameScr.resetKeyNotRelease();
        }
        if (this.bk && dq && this.nClass.a == 6 && dv > 0 && Char.getMyChar().statusMe != 14 && Char.getMyChar().statusMe != 5 && (char_ = GameScr.findCharInMap(dv)) != null && (char_.cHP <= 0 || char_.statusMe == 14 || char_.statusMe == 5 || dr)) {
            for (n4 = 0; n4 < this.vSkill.size(); ++n4) {
                skill = (Skill)Char.getMyChar().vSkill.elementAt(n4);
                if (skill == null || skill.template.type != 4) continue;
                if (Res.abs(this.cx1 - char_.cx1) < skill.ngang() && Res.abs(this.cy1 - char_.cy1) < skill.cao()) {
                    Char.getMyChar().myskill = skill;
                    GameScr.gI().doRescuedOtherChar(dv);
                    dr = false;
                    this.saveLoadPreviousSkill();
                    break;
                }
                InfoMe.addInfo(TextGame.rc, 20, mFont.i);
                break;
            }
        }
        if (this.cHP > 0) {
            for (n2 = 0; n2 < this.by.size(); ++n2) {
                object = (Effect)this.by.elementAt(n2);
                if (((Effect)object).e.b != 0 && ((Effect)object).e.b != 12) {
                    if (((Effect)object).e.b != 4 && ((Effect)object).e.b != 17) {
                        if (((Effect)object).e.b == 13) {
                            if (!GameCanvas.y) continue;
                            this.cHP -= this.cMaxHP * 3 / 100;
                            if (this.cHP >= 1) continue;
                            this.cHP = 1;
                            continue;
                        }
                        if (((Effect)object).e.b == 7) {
                            this.gg = true;
                            continue;
                        }
                        if (((Effect)object).e.b != 1) continue;
                        this.cHP = this.cHP;
                        continue;
                    }
                    if (!GameCanvas.y) continue;
                    this.cHP += ((Effect)object).d;
                    continue;
                }
                if (!GameCanvas.y) continue;
                this.cHP += ((Effect)object).d;
                this.cMP += ((Effect)object).d;
            }
            this.gf = this.gg ? ++this.gf : 0;
            if (this.eff5BuffHp > 0 && GameCanvas.z) {
                this.cHP += this.eff5BuffHp;
            }
            if (this.eff5BuffMp > 0 && GameCanvas.z) {
                this.cMP += this.eff5BuffMp;
            }
            if (this.cHP > this.cMaxHP) {
                this.cHP = this.cMaxHP;
            }
            if (this.cMP > this.cMaxMP) {
                this.cMP = this.cMaxMP;
            }
        }
        if (this.cmtoChar) {
            GameScr.r = this.cx1 - GameScr.k + GameScr.o * this.cdir;
            GameScr.s = this.cy1 - GameScr.l;
        }
        this.fv = (this.fv + 1) % 100;
        if (this.bk) {
            if (this.charFocus != null && (this.charFocus.isNhanbanz() || !GameScr.vCharInMap.contains(this.charFocus))) {
                this.charFocus = null;
            }
            if (this.cx1 < 10) {
                this.k = 0;
                this.cx1 = 10;
            } else if (this.cx1 > TileMap.pxw - 10) {
                this.cx1 = TileMap.pxw - 10;
                this.k = 0;
            }
            if (!eg && this.isInWaypoint()) {
                gj = true;
                Service.gI().requestChangeMap();
                eh = true;
                eg = true;
                GameCanvas.clearKeyHold();
                GameCanvas.clearKeyPressed();
                return;
            }
            if (this.ek) {
                boolean bl = this.ek = System.currentTimeMillis() - this.gc < 2000L;
            }
            if (this.ei) {
                this.el = null;
            }
            if (this.el != null && (this.statusMe == 1 || this.statusMe == 2)) {
                this.statusMe = 2;
                if (this.cx1 - this.el.a > 0) {
                    this.cdir = -1;
                    if (this.cx1 - this.el.a <= 10) {
                        this.el = null;
                    }
                } else {
                    this.cdir = 1;
                    if (this.cx1 - this.el.a >= -10) {
                        this.el = null;
                    }
                }
                if (this.el != null) {
                    this.k = this.getSpeed() * this.cdir;
                    this.l = 0;
                }
            }
            if (Code.mode == null) {
                this.searchFocus();
            }
            if (this.statusMe != 1 && this.statusMe != 6) {
                this.go = System.currentTimeMillis();
                this.gp = true;
            } else if (System.currentTimeMillis() - this.go > 500L && this.gp) {
                gj = true;
                this.gp = false;
                this.go = System.currentTimeMillis();
            }
        } else {
            if (GameCanvas.w % 20 == 0 && this.idChar >= 0) {
                for (n2 = 0; n2 < GameScr.vCharInMap.size(); ++n2) {
                    object = null;
                    try {
                        object = (Char)GameScr.vCharInMap.elementAt(n2);
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                    if (object == null) continue;
                    object.equals(this);
                }
            }
            if (this.statusMe == 1 || this.statusMe == 6) {
                boolean bl = false;
                if (this.el != null) {
                    if (Char.abs(this.el.a - this.cx1) < 4 && Char.abs(this.el.b - this.cy1) < 4) {
                        this.cx1 = this.el.a;
                        this.cy1 = this.el.b;
                        this.el = null;
                        if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) == 2) {
                            this.changeStatusStand();
                            GameCanvas.gI().startDust(-1, this.cx1 - -8, this.cy1);
                            GameCanvas.gI().startDust(1, this.cx1 - 8, this.cy1);
                        } else {
                            this.statusMe = 4;
                            this.l = 0;
                        }
                        bl = true;
                    } else if (this.cy1 == this.el.b) {
                        if (this.cx1 != this.el.a) {
                            this.cx1 = (this.cx1 + this.el.a) / 2;
                            this.bm = GameCanvas.w % 5 + 2;
                        }
                    } else if (this.cy1 < this.el.b) {
                        this.bm = 12;
                        this.cx1 = (this.cx1 + this.el.a) / 2;
                        if (this.l < 0) {
                            this.l = 0;
                        }
                        this.cy1 += this.l;
                        if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) == 2) {
                            GameCanvas.gI().startDust(-1, this.cx1 - -8, this.cy1);
                            GameCanvas.gI().startDust(1, this.cx1 - 8, this.cy1);
                        }
                        ++this.l;
                        if (this.l > 16) {
                            this.cy1 = (this.cy1 + this.el.b) / 2;
                        }
                    } else {
                        this.bm = 7;
                        this.cx1 = (this.cx1 + this.el.a) / 2;
                        this.cy1 = (this.cy1 + this.el.b) / 2;
                    }
                } else {
                    bl = true;
                }
                if (bl && this.ef.size() > 0) {
                    if (this.ef.size() > 5) {
                        this.el = (MovePoint)this.ef.lastElement();
                        this.ef.removeElementAt(0);
                        this.cx1 = this.el.a;
                        this.cy1 = this.el.b;
                        this.ef.removeAllElements();
                        this.statusMe = 6;
                        this.el = null;
                        return;
                    }
                    this.el = (MovePoint)this.ef.firstElement();
                    this.ef.removeElementAt(0);
                    if (this.el.c == 2) {
                        this.statusMe = 2;
                        if (this.cx1 - this.el.a > 0) {
                            this.cdir = -1;
                        } else if (this.cx1 - this.el.a < 0) {
                            this.cdir = 1;
                        }
                        this.k = 5 * this.cdir;
                        this.l = 0;
                    } else if (this.el.c == 3) {
                        this.statusMe = 3;
                        GameCanvas.gI().startDust(-1, this.cx1 - -8, this.cy1);
                        GameCanvas.gI().startDust(1, this.cx1 - 8, this.cy1);
                        if (this.cx1 - this.el.a > 0) {
                            this.cdir = -1;
                        } else if (this.cx1 - this.el.a < 0) {
                            this.cdir = 1;
                        }
                        this.k = Char.abs(this.cx1 - this.el.a) / 9 * this.cdir;
                        this.l = -10;
                    } else if (this.el.c == 4) {
                        this.statusMe = 4;
                        if (this.cx1 - this.el.a > 0) {
                            this.cdir = -1;
                        } else if (this.cx1 - this.el.a < 0) {
                            this.cdir = 1;
                        }
                        this.k = Char.abs(this.cx1 - this.el.a) / 9 * this.cdir;
                        this.l = 0;
                    } else {
                        this.cx1 = this.el.a;
                        this.cy1 = this.el.b;
                        this.el = null;
                    }
                }
                if (this.statusMe == 6) {
                    if (this.bm >= 8 && this.bm <= 11) {
                        ++this.bm;
                        ++this.m;
                        if (this.bm > 11) {
                            this.bm = 8;
                        }
                        if (this.m > 5) {
                            this.bm = 0;
                        }
                    }
                    if (this.bm <= 1) {
                        ++this.m;
                        this.bm = this.m > 6 ? 0 : 1;
                        if (this.m > 10) {
                            this.m = 0;
                        }
                    }
                }
                this.fo = this.cx1;
                this.fp = this.cy1;
                if (System.currentTimeMillis() - this.dz > 7000L) {
                    if (!this.bo && this.isHaveWolf() && this.em >= 500) {
                        this.bo = true;
                        ServerEffect.addServerEffect(60, this, 1);
                    }
                    if (this.bn && this.isHaveMoto()) {
                        this.bn = false;
                        this.bp = true;
                    }
                }
            }
        }
        if (this.hk > 0) {
            this.bm = 21;
            this.hk = (byte)(this.hk - 1);
        } else {
            switch (this.statusMe) {
                case 1: {
                    this.fw = false;
                    this.fn = 0;
                    if (this.bo) {
                        if (this.cdir == 1) {
                            this.jk = this.cx1 + 21 + 4;
                            this.jl = this.cy1 - 15;
                        } else {
                            this.jk = this.cx1 - 24 - 4;
                            this.jl = this.cy1 - 15;
                        }
                    }
                    Char char_2 = this;
                    for (n4 = 0; n4 < char_2.fx.size(); ++n4) {
                        domsang = (Domsang)char_2.fx.elementAt(n4);
                        domsang.update();
                        if (domsang.a < 6) continue;
                        char_2.fx.removeElementAt(n4);
                    }
                    char_2.k = 0;
                    char_2.l = 0;
                    ++char_2.m;
                    char_2.fo = char_2.cx1;
                    char_2.fp = char_2.cy1;
                    if (char_2.m > 30) {
                        char_2.m = 0;
                    }
                    char_2.bm = char_2.m % 15 < 5 ? 0 : 1;
                    char_2.updateCharInBridge();
                    if (System.currentTimeMillis() - char_2.dz <= 7000L) break;
                    if (!char_2.bo && char_2.isHaveWolf() && char_2.em >= 500) {
                        char_2.bo = true;
                        ServerEffect.addServerEffect(60, char_2, 1);
                    }
                    if (!char_2.bn || !char_2.isHaveMoto()) break;
                    char_2.bn = false;
                    char_2.bp = true;
                    break;
                }
                case 2: {
                    if (this.bn) {
                        ++this.fn;
                        if (this.arrItemMounts[4].template.id == 485 && this.arrItemMounts[4].sys >= 4) {
                            this.fw = true;
                        }
                        if (this.fn > 20) {
                            this.fw = false;
                        }
                    }
                    if (this.bo) {
                        if (this.cdir == 1) {
                            if (this.hv[this.hr] == 1737) {
                                this.jk = this.cx1 + 21 + 4;
                                this.jl = this.cy1 - 19;
                            } else {
                                this.jk = this.cx1 + 21 + 4;
                                this.jl = this.cy1 - 16;
                            }
                        } else if (this.hv[this.hr] == 1737) {
                            this.jk = this.cx1 - 24 - 4;
                            this.jl = this.cy1 - 19;
                        } else {
                            this.jk = this.cx1 - 24 - 4;
                            this.jl = this.cy1 - 16;
                        }
                    } else if (this.bn) {
                        if (this.cdir == 1) {
                            this.jk = this.cx1 + 15;
                            this.jm = this.cx1 - 25;
                            this.jl = this.cy1;
                            this.jn = this.cy1;
                        } else {
                            this.jk = this.cx1 - 18;
                            this.jm = this.cx1 + 25;
                            this.jl = this.cy1;
                            this.jn = this.cy1;
                        }
                    }
                    n4 = 0;
                    if (!this.bk && this.el != null) {
                        n4 = Char.abs(this.cx1 - this.el.a);
                    }
                    ++this.m;
                    if (this.m >= 10) {
                        this.m = 0;
                    }
                    this.bm = (this.m >> 1) + 2;
                    this.cx1 = (TileMap.tileTypeAtPixel(this.cx1, this.cy1 - 1) & 0x40) == 64 ? (this.cx1 += this.k >> 1) : (this.cx1 += this.k);
                    if (this.cdir == 1) {
                        if (GameScr.fb != 1) {
                            if (TileMap.tileTypeAt(this.cx1 + this.bh, this.cy1 - this.bi, 4)) {
                                if (this.bk) {
                                    this.k = 0;
                                    this.cx1 = TileMap.tileXofPixel(this.cx1 + this.bh) - this.bh;
                                } else {
                                    this.stop();
                                }
                            }
                        } else if (TileMap.tileTypeAt(this.cx1 + this.bh, this.cy1 - this.bi, 4)) {
                            if (this.bk) {
                                this.statusMe = 3;
                                if (this.statusMe == 3) {
                                    this.l -= 10;
                                }
                            } else {
                                this.stop();
                            }
                        }
                    } else if (GameScr.fb != 1) {
                        if (TileMap.tileTypeAt(this.cx1 - this.bh - 1, this.cy1 - this.bi, 8)) {
                            if (this.bk) {
                                this.k = 0;
                                this.cx1 = TileMap.tileXofPixel(this.cx1 - this.bh - 1) + TileMap.size + this.bh;
                            } else {
                                this.stop();
                            }
                        }
                    } else if (TileMap.tileTypeAt(this.cx1 - this.bh - 1, this.cy1 - this.bi, 8)) {
                        if (this.bk) {
                            this.statusMe = 3;
                            if (this.statusMe == 3) {
                                this.l -= 10;
                            }
                        } else {
                            this.stop();
                        }
                    }
                    if (!this.bq && this.isHaveNewMount()) {
                        this.bq = true;
                        this.bp = false;
                    }
                    if (!this.bn && this.isHaveMoto()) {
                        this.bn = true;
                        this.bp = false;
                    }
                    if (!this.bo && this.isHaveWolf() && this.em >= 500) {
                        this.gz = Res.abs(this.cx1 - this.fo);
                        this.hc = Res.abs(this.cy1 - this.fp);
                        int n6 = this.gz = this.gz > this.hc ? this.gz : this.hc;
                        if (this.bk && this.gz > 150 || !this.bk && this.gz > 40) {
                            this.bo = true;
                            ServerEffect.addServerEffect(60, this, 1);
                        }
                        this.hc = 0;
                        this.gz = 0;
                    }
                    if (this.bk) {
                        if (this.k > 0) {
                            --this.k;
                        } else if (this.k < 0) {
                            ++this.k;
                        } else {
                            this.changeStatusStand();
                        }
                    }
                    if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) != 2) {
                        if (this.bk) {
                            if ((this.cx1 - this.eb != 0 || this.cy1 - this.ec != 0) && this.bk) {
                                this.bm = 7;
                                this.statusMe = 4;
                                this.k = 3 * this.cdir;
                                this.fq = 0;
                            }
                        } else {
                            this.stop();
                        }
                    }
                    if (!this.bk && this.el != null && Char.abs(this.cx1 - this.el.a) > n4) {
                        this.stop();
                    }
                    if (!this.bn && !this.bq) {
                        GameCanvas.gI().startDust(this.cdir, this.cx1 - (this.cdir << 3), this.cy1);
                    } else if (GameCanvas.w % 5 == 0) {
                        ServerEffect.addServerEffect(120, this.cx1 - (this.cdir << 5), this.cy1, 0, (byte)this.cdir);
                    }
                    this.updateCharInBridge();
                    n = this.cx1 - (this.cdir << 4);
                    n3 = this.cy1;
                    if (!this.bo || this.arrItemMounts[4].sys < 4 || this.getSys() <= 0 || GameCanvas.w % 8 != 0) break;
                    if (this.getSys() == 1) {
                        ServerEffect.addServerEffect(116, n, n3, 2);
                        break;
                    }
                    if (this.getSys() == 2) {
                        ServerEffect.addServerEffect(117, n, n3, 2);
                        break;
                    }
                    if (this.getSys() != 3) break;
                    ServerEffect.addServerEffect(118, n, n3, 2);
                    break;
                }
                case 3: {
                    this.fw = false;
                    this.fn = 0;
                    if (this.bo) {
                        if (this.cdir == 1) {
                            this.jk = this.cx1 + 21 + 4;
                            this.jl = this.cy1 - 30;
                        } else {
                            this.jk = this.cx1 - 23 - 4;
                            this.jl = this.cy1 - 30;
                        }
                    }
                    this.updateCharJump();
                    break;
                }
                case 4: {
                    this.fw = false;
                    this.fn = 0;
                    if (this.bo) {
                        if (this.cdir == 1) {
                            this.jk = this.cx1 + 21 + 4;
                            this.jl = this.cy1 - 19;
                        } else {
                            this.jk = this.cx1 - 24;
                            this.jl = this.cy1 - 20;
                        }
                    }
                    this.updateCharFall();
                    break;
                }
                case 5: {
                    this.fw = false;
                    this.fn = 0;
                    this.updateCharDeadFly();
                    break;
                }
                case 6: {
                    this.fw = false;
                    this.fn = 0;
                    if (this.bm == 21 && this.hk <= 0) {
                        this.bm = 0;
                    }
                }
                default: {
                    break;
                }
                case 9: {
                    this.fw = false;
                    this.fn = 0;
                    this.updateCharAutoJump();
                    break;
                }
                case 10: {
                    this.fw = false;
                    this.fn = 0;
                    this.updateCharWaterRun();
                    break;
                }
                case 11: {
                    this.fw = false;
                    this.fn = 0;
                    this.updateCharWaterDown();
                    break;
                }
                case 12: {
                    this.fw = false;
                    this.fn = 0;
                    this.setAttk();
                    break;
                }
                case 13: {
                    this.fw = false;
                    this.fn = 0;
                    break;
                }
                case 14: {
                    this.fw = false;
                    this.fn = 0;
                }
            }
        }
        if (this.fh != 0 || this.fi != 0) {
            this.startDie(this.fh, this.fi);
            this.fh = 0;
            this.fi = 0;
        }
        if (this.moveFast != null) {
            if (this.moveFast[0] == 0) {
                this.moveFast[0] = (short)(this.moveFast[0] + 1);
                ServerEffect.addServerEffect(60, this, 1);
            } else if (this.moveFast[0] < 10) {
                this.moveFast[0] = (short)(this.moveFast[0] + 1);
            } else {
                this.cx1 = this.moveFast[1];
                this.cy1 = this.moveFast[2];
                this.moveFast = null;
                ServerEffect.addServerEffect(60, this, 1);
                if (this.bk) {
                    if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) != 2) {
                        this.statusMe = 4;
                        Char.getMyChar().setAutoSkillPaint(GameScr.aa[38], 1);
                    } else {
                        Char.getMyChar().setAutoSkillPaint(GameScr.aa[38], 0);
                    }
                }
            }
        }
        if (!this.bk && this.ef.size() == 0 && this.ed != 0 && this.ee != 0 && this.el == null) {
            if (this.ed != this.cx1) {
                this.cx1 = this.ed;
            }
            if (this.ee != this.cy1) {
                this.cy1 = this.ee;
            }
            if (this.cHP > 0) {
                this.statusMe = 6;
            }
        }
        ++this.fm;
        if (this.fm > 5) {
            this.fm = 0;
        }
        this.fixMove();
        this.updateDataEffChar((byte)0, this.statusMe);
        if (this.ID_HORSE > 0) {
            this.bq = false;
            this.bn = false;
            this.bo = false;
        }
        this.updNewMount();
        this.updateFramecharByhorse();
    }

    private void fixMove() {
        if (!this.bk) {
            this.gn = this.bm == 12 && this.gk == this.cx1 && this.gl == this.cy1 ? ++this.gn : (this.bm == 0 && (TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) != 2 ? ++this.gn : 0);
            if (this.gn > 1) {
                for (int i = this.cy1; i < this.cy1 + 150; i += 24) {
                    if ((TileMap.tileTypeAtPixel(this.cx1, i) & 2) == 2) continue;
                    if ((i = TileMap.tileYofPixel(i) + 24) - this.cy1 > 24) {
                        this.cy1 += (i - this.cy1) / 2;
                        if (!(this.bn || this.bo || this.bq)) {
                            this.bm = 12;
                        }
                        this.ef.removeAllElements();
                        this.el = null;
                    } else {
                        this.statusMe = 1;
                        this.ef.removeAllElements();
                        this.el = null;
                        this.k = 0;
                        this.l = 0;
                        this.m = 0;
                        this.fq = 0;
                        this.fr = 0;
                        this.gn = 0;
                        this.ed = 0;
                        this.ee = 0;
                        this.cy1 = i;
                    }
                    this.fp = this.cy1;
                    return;
                }
            }
        }
    }

    private void updateSkillPaint() {
        if (this.statusMe != 14 && this.statusMe != 5) {
            SkillInfoPaint[] skillInfoPaintArray;
            if (this.ex != null && this.mobFocus != null && this.mobFocus.status == 0) {
                if (!this.bk) {
                    if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) == 2) {
                        this.changeStatusStand();
                    } else {
                        this.statusMe = 6;
                    }
                }
                this.gv = 0;
                this.ex = null;
                this.hh = null;
                this.hg = null;
                this.hf = null;
                this.gy = 0;
                this.gx = 0;
                this.gw = 0;
                this.mobFocus = null;
                this.hi = null;
                this.ew = null;
            }
            if (this.ex != null && this.ew == null && this.gv >= this.skillInfoPaint1().length) {
                if (!this.bk) {
                    if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) == 2) {
                        this.changeStatusStand();
                    } else {
                        this.statusMe = 6;
                    }
                }
                this.gv = 0;
                this.ex = null;
                this.hh = null;
                this.hg = null;
                this.hf = null;
                this.gy = 0;
                this.gx = 0;
                this.gw = 0;
                this.ew = null;
            }
            if ((skillInfoPaintArray = this.skillInfoPaint1()) != null) {
                if (this.bk && this.myskill.template.type == 2) {
                    if (this.gv == skillInfoPaintArray.length - skillInfoPaintArray.length / 3) {
                        Service.gI().sendUseSkillMyBuff();
                        this.saveLoadPreviousSkill();
                        return;
                    }
                } else if ((this.mobFocus != null || !this.bk && this.charFocus != null || this.bk && this.charFocus != null && this.isMeCanAttackOtherPlayer(this.charFocus)) && this.ew == null && this.gv == skillInfoPaintArray.length - skillInfoPaintArray.length / 3) {
                    this.setAttack();
                    if (this.bk) {
                        this.saveLoadPreviousSkill();
                    }
                }
            }
        }
    }

    public final void saveLoadPreviousSkill() {
        if (System.currentTimeMillis() - this.gq > 500L) {
            if (this.myskill.template.type != 1 && this.fk != null) {
                this.myskill = this.fk;
                Service.gI().selectSkill(this.myskill.template.id);
            }
            if (this.fl) {
                if (this.fk != null) {
                    this.myskill = this.fk;
                    Service.gI().selectSkill(this.myskill.template.id);
                }
            } else if (GameScr.fb != 1) {
                this.fk = this.myskill;
            }
            this.gq = System.currentTimeMillis();
        }
    }

    private void updateCharDeadFly() {
        ++this.m;
        this.cx1 += (this.fq - this.cx1) / 4;
        this.cy1 = this.m > 7 ? (this.cy1 += (this.fr - this.cy1) / 4) : (this.cy1 += this.m - 10);
        if (Res.abs(this.fq - this.cx1) < 4 && Res.abs(this.fr - this.cy1) < 10) {
            this.cx1 = this.fq;
            this.cy1 = this.fr;
            this.statusMe = 14;
            this.callEff(60);
            if (this.bk) {
                GameScr.gI().resetButton();
            }
        }
        this.bm = 21;
    }

    private void setAttk() {
        ++this.m;
        if (this.cdir == 1) {
            if ((TileMap.tileTypeAtPixel(this.cx1 + this.bh, this.cy1 - this.bi) & 4) == 4) {
                this.k = 0;
            }
        } else if ((TileMap.tileTypeAtPixel(this.cx1 - this.bh, this.cy1 - this.bi) & 8) == 8) {
            this.k = 0;
        }
        if (this.cy1 > this.bg && TileMap.tileTypeAt(this.cx1, this.cy1 - this.bg, 8192)) {
            if (!TileMap.tileTypeAt(this.cx1, this.cy1, 2)) {
                this.statusMe = 4;
                this.m = 0;
                this.fq = 0;
                this.l = 1;
            } else {
                this.cy1 = TileMap.tileYofPixel(this.cy1);
            }
        }
        this.cx1 += this.k;
        this.cy1 += this.l;
        if (this.cy1 < 0) {
            this.l = 0;
            this.cy1 = 0;
        }
        if (this.l == 0) {
            if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) != 2) {
                this.statusMe = 4;
                this.k = (this.getSpeed() >> 1) * this.cdir;
                this.fq = 0;
                this.m = 0;
            }
        } else if (this.l < 0) {
            ++this.l;
            if (this.l == 0) {
                this.l = 1;
            }
        } else {
            if (this.l < 20 && this.m % 5 == 0) {
                ++this.l;
            }
            if (this.l > 3) {
                this.l = 3;
            }
            if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1 + 3) & 2) == 2 && this.cy1 <= TileMap.tileXofPixel(this.cy1 + 3)) {
                this.l = 0;
                this.k = 0;
                this.cy1 = TileMap.tileXofPixel(this.cy1 + 3);
            }
            if (TileMap.tileTypeAt(this.cx1, this.cy1, 64) && this.cy1 % TileMap.size > 8) {
                this.statusMe = 10;
                this.k = this.cdir << 1;
                this.l >>= 2;
                this.cy1 = TileMap.tileYofPixel(this.cy1) + 12;
                this.statusMe = 11;
                return;
            }
            if (TileMap.tileTypeAt(this.cx1, this.cy1, 2048)) {
                this.statusMe = 11;
                return;
            }
        }
        if (this.k > 0) {
            --this.k;
        } else if (this.k < 0) {
            ++this.k;
        }
    }

    private void updateCharAutoJump() {
        this.cx1 += this.k * this.cdir;
        this.cy1 += this.ge;
        ++this.ge;
        this.bm = this.m == 0 ? 7 : 23;
        if (this.bj) {
            if (this.ge == -3) {
                this.bm = 8;
            } else if (this.ge == -2) {
                this.bm = 9;
            } else if (this.ge == -1) {
                this.bm = 10;
            } else if (this.ge == 0) {
                this.bm = 11;
            }
        }
        if (this.ge == 0) {
            this.statusMe = 6;
            ((MovePoint)this.ef.firstElement()).c = 4;
            this.m = 0;
            this.l = 1;
        }
    }

    private void stop() {
        this.statusMe = 6;
        this.k = 0;
        this.l = 0;
        this.fq = 0;
        this.m = 0;
    }

    private static int abs(int n) {
        return n > 0 ? n : -n;
    }

    private void updateCharJump() {
        block32: {
            int n;
            block34: {
                block33: {
                    if (GameScr.fb == 1) {
                        this.k = this.cdir == 1 ? 5 : -5;
                    }
                    if (this.isHaveNewMount()) {
                        this.bq = true;
                        this.bp = false;
                    }
                    if (this.isHaveMoto()) {
                        this.bn = true;
                        this.bp = false;
                    }
                    this.cx1 += this.k;
                    this.cy1 += this.l;
                    if (this.cy1 < 0) {
                        this.cy1 = 0;
                        this.l = -1;
                    }
                    ++this.l;
                    if (this.bk || this.el == null) break block32;
                    n = this.el.a - this.cx1;
                    if (n <= 0) break block33;
                    if (this.k > n) {
                        this.k = n;
                    }
                    if (this.k < 0) break block34;
                    break block32;
                }
                if (n >= 0) break block34;
                if (this.k < n) {
                    this.k = n;
                }
                if (this.k <= 0) break block32;
            }
            this.k = n;
        }
        this.bm = this.m == 0 ? 7 : 23;
        if (this.bj) {
            if (this.l == -3) {
                this.bm = 8;
            } else if (this.l == -2) {
                this.bm = 9;
            } else if (this.l == -1) {
                this.bm = 10;
            } else if (this.l == 0) {
                this.bm = 11;
            }
        }
        if (this.cdir == 1) {
            if ((TileMap.tileTypeAtPixel(this.cx1 + this.bh, this.cy1 - 1) & 4) == 4 && this.cx1 <= TileMap.tileXofPixel(this.cx1 + this.bh) + 12) {
                this.cx1 = TileMap.tileXofPixel(this.cx1 + this.bh) - this.bh;
                this.k = 0;
            }
        } else if ((TileMap.tileTypeAtPixel(this.cx1 - this.bh, this.cy1 - 1) & 8) == 8 && this.cx1 >= TileMap.tileXofPixel(this.cx1 - this.bh) + 12) {
            this.cx1 = TileMap.tileXofPixel(this.cx1 + 24 - this.bh) + this.bh;
            this.k = 0;
        }
        if (this.l == 0) {
            if (this.bk) {
                this.fs = this.cy1;
                this.statusMe = 4;
                this.m = 0;
                this.fq = this.bj ? 1 : 0;
                this.l = 1;
            } else {
                this.stop();
            }
        }
        if (this.bk && !eg && this.isInWaypoint()) {
            eg = true;
            gj = true;
            Service.gI().requestChangeMap();
            eh = true;
            GameCanvas.clearKeyHold();
            GameCanvas.clearKeyPressed();
        } else {
            if (this.fr < 0) {
                ++this.fr;
            }
            if (this.cy1 > this.bg && TileMap.tileTypeAt(this.cx1, this.cy1 - this.bg, 8192)) {
                if (this.bk) {
                    this.statusMe = 4;
                    this.m = 0;
                    this.fq = 0;
                    this.l = 1;
                } else {
                    this.stop();
                }
            }
            if (!this.bk && this.el != null && this.cy1 < this.el.b) {
                this.stop();
            }
        }
    }

    private void updateCharFall() {
        block31: {
            block32: {
                int n;
                block34: {
                    block33: {
                        block30: {
                            if (this.cy1 + 4 < TileMap.pxh) break block30;
                            this.changeStatusStand();
                            this.l = 0;
                            this.k = 0;
                            break block31;
                        }
                        if (this.cy1 % 24 == 0 && (TileMap.tileTypeAtPixel(this.cx1, this.cy1) & 2) == 2) {
                            if (this.bk) {
                                this.l = 0;
                                this.k = 0;
                                this.fq = 0;
                                this.m = 0;
                                this.changeStatusStand();
                                return;
                            }
                            this.stop();
                            this.bm = 0;
                            GameCanvas.gI().startDust(-1, this.cx1 - -8, this.cy1);
                            GameCanvas.gI().startDust(1, this.cx1 - 8, this.cy1);
                        }
                        this.bm = 12;
                        this.cx1 += this.k;
                        if (this.bk || this.el == null) break block32;
                        n = this.el.a - this.cx1;
                        if (n <= 0) break block33;
                        if (this.k > n) {
                            this.k = n;
                        }
                        if (this.k < 0) break block34;
                        break block32;
                    }
                    if (n >= 0) break block34;
                    if (this.k < n) {
                        this.k = n;
                    }
                    if (this.k <= 0) break block32;
                }
                this.k = n;
            }
            this.cy1 += this.l;
            if (this.l < 20) {
                ++this.l;
            }
            if (this.cdir == 1) {
                if ((TileMap.tileTypeAtPixel(this.cx1 + this.bh, this.cy1 - 1) & 4) == 4 && this.cx1 <= TileMap.tileXofPixel(this.cx1 + this.bh) + 12) {
                    this.cx1 = TileMap.tileXofPixel(this.cx1 + this.bh) - this.bh;
                    this.k = 0;
                }
            } else if ((TileMap.tileTypeAtPixel(this.cx1 - this.bh, this.cy1 - 1) & 8) == 8 && this.cx1 >= TileMap.tileXofPixel(this.cx1 - this.bh) + 12) {
                this.cx1 = TileMap.tileXofPixel(this.cx1 + 24 - this.bh) + this.bh;
                this.k = 0;
            }
            if (this.l > 4 && (this.fs == 0 || this.fs <= TileMap.tileYofPixel(this.cy1 + 3)) && (TileMap.tileTypeAtPixel(this.cx1, this.cy1 + 3) & 2) == 2) {
                if (this.bk) {
                    this.fs = 0;
                    this.l = 0;
                    this.k = 0;
                    this.fq = 0;
                    this.m = 0;
                    this.cy1 = TileMap.tileXofPixel(this.cy1 + 3);
                    this.changeStatusStand();
                    GameCanvas.gI().startDust(-1, this.cx1 - -8, this.cy1);
                    GameCanvas.gI().startDust(1, this.cx1 - 8, this.cy1);
                } else {
                    this.stop();
                    this.cy1 = TileMap.tileXofPixel(this.cy1 + 3);
                    this.bm = 0;
                    GameCanvas.gI().startDust(-1, this.cx1 - -8, this.cy1);
                    GameCanvas.gI().startDust(1, this.cx1 - 8, this.cy1);
                }
            } else {
                if (this.fq == 1) {
                    if (this.l == 3) {
                        this.bm = 11;
                    } else if (this.l == 2) {
                        this.bm = 8;
                    } else if (this.l == 1) {
                        this.bm = 9;
                    } else if (this.l == 0) {
                        this.bm = 10;
                    }
                } else {
                    this.bm = 12;
                }
                if (this.l > 6 && TileMap.tileTypeAt(this.cx1, this.cy1, 64) && this.cy1 % TileMap.size > 8) {
                    this.cy1 = TileMap.tileYofPixel(this.cy1) + 8;
                    this.statusMe = 10;
                    this.k = this.cdir << 1;
                    this.l >>= 2;
                    this.cy1 = TileMap.tileYofPixel(this.cy1) + 12;
                }
                if (!this.bk) {
                    if ((TileMap.tileTypeAtPixel(this.cx1, this.cy1 + 1) & 2) == 2) {
                        this.bm = 0;
                    }
                    if (this.el != null && this.cy1 > this.el.b) {
                        this.stop();
                    }
                }
            }
        }
    }

    private void updateCharWaterRun() {
        if (!TileMap.tileTypeAt(this.cx1, this.cy1, 64)) {
            this.statusMe = 4;
        }
        ++this.m;
        if (this.m >= 5) {
            this.m = 0;
        }
        this.bm = this.m + 2;
        if (this.cdir == 1) {
            if (TileMap.tileTypeAt(this.cx1 + this.bh, this.cy1 - 1, 4)) {
                this.k = 0;
                this.cx1 = TileMap.tileXofPixel(this.cx1 + this.bh) - this.bh;
            }
        } else if (TileMap.tileTypeAt(this.cx1 - this.bh - 1, this.cy1 - 1, 8)) {
            this.k = 0;
            this.cx1 = TileMap.tileXofPixel(this.cx1 - this.bh - 1) + TileMap.size + this.bh;
        }
        this.cx1 += this.k;
        if (this.k > 0) {
            --this.k;
        } else if (this.k < 0) {
            ++this.k;
        } else if (this.cx1 - this.eb != 0) {
            if (this.bk && System.currentTimeMillis() - (this.timelastSendmove + (long)gs) >= 0L) {
                gj = true;
            }
            this.statusMe = 11;
        }
        GameCanvas.gI();
        GameCanvas.startWaterSplash(this.cx1, this.cy1);
        GameCanvas.gI().startDust(this.cdir, this.cx1 - (this.cdir << 3), this.cy1);
    }

    private void updateCharWaterDown() {
        this.cy1 += this.l;
        if (this.l < 20 && GameCanvas.w % 2 == 0) {
            ++this.l;
        }
        this.bm = 7;
        if (this.cy1 >= TileMap.pxh) {
            this.cHP = 0;
            this.statusMe = 5;
        } else if (TileMap.tileTypeAt(this.cx1, this.cy1, 2)) {
            this.changeStatusStand();
            this.l = 0;
            this.k = 0;
            this.fq = 0;
            this.m = 0;
            this.cy1 = TileMap.tileXofPixel(this.cy1);
        } else if (TileMap.tileTypeAt(this.cx1, this.cy1, 2048)) {
            this.cHP = 0;
            this.statusMe = 5;
        }
    }

    public final void setDefaultPart() {
        this.weapon = (short)15;
        this.setDefaultBody();
        this.setDefaultLeg();
    }

    public final void setDefaultWeapon() {
        this.weapon = (short)15;
    }

    public static Part getDefaultHead(int n) {
        try {
            return n == 0 ? GameScr.ac[27] : GameScr.ac[2];
        }
        catch (Exception exception) {
            return null;
        }
    }

    public final void setDefaultBody() {
        this.body = this.cgender == 0 ? (short)10 : (short)1;
    }

    public final void setDefaultLeg() {
        this.leg = this.cgender == 0 ? (short)9 : (short)0;
    }

    public final void setSkillPaint(SkillPaint skillPaint, int n) {
        long l = System.currentTimeMillis();
        if (this.bk) {
            if (l - this.myskill.lastTimeUseThisSkill < (long)this.myskill.coolDown) {
                this.myskill.l = true;
                return;
            }
            this.myskill.lastTimeUseThisSkill = l;
            this.cMP -= this.myskill.manaUse;
            if (this.cMP < 0) {
                this.cMP = 0;
            }
            if (GameScr.aa == null || GameScr.aa.length <= 49 || skillPaint != GameScr.aa[49]) {
                MpCastLedger.danhDauDaTru(this.myskill.manaUse);
            }
        }
        this.setAutoSkillPaint(skillPaint, n);
    }

    public void setAutoSkillPaint(SkillPaint skillPaint, int n) {
        this.ex = skillPaint;
        this.hj = n;
        this.gv = 0;
        this.he = 0;
        this.hd = 0;
        this.hc = 0;
        this.hb = 0;
        this.ha = 0;
        this.gz = 0;
        this.gy = 0;
        this.gx = 0;
        this.gw = 0;
        this.hf = null;
        this.hg = null;
        this.hh = null;
    }

    private SkillInfoPaint[] skillInfoPaint1() {
        if (this.ex == null) {
            return null;
        }
        return this.hj == 0 ? this.ex.b : this.ex.c;
    }

    public final void setAttack() {
        block45: {
            try {
                if (this.bk) {
                    Mob mob;
                    Char char_;
                    int n;
                    if (this.myskill.template.type == 2) {
                        return;
                    }
                    if (this.myskill.template.id == 42 && !this.myskill.isCooldown()) {
                        this.ek = true;
                        this.gc = System.currentTimeMillis();
                    }
                    if (this.ex == null || this.mobFocus == null && (this.charFocus == null || !this.isMeCanAttackOtherPlayer(this.charFocus))) break block45;
                    if (Code.mode != null) {
                        Auto.kobiet(this.ex);
                        return;
                    }
                    this.isUseLongRangeWeapon();
                    int n2 = this.myskill.ngang();
                    int n3 = this.myskill.cao();
                    MyVector myVector = new MyVector();
                    MyVector myVector2 = new MyVector();
                    if (this.charFocus != null) {
                        myVector2.addElement(this.charFocus);
                        for (n = 0; n < GameScr.vCharInMap.size() && myVector.size() + myVector2.size() < this.myskill.maxFight; ++n) {
                            char_ = (Char)GameScr.vCharInMap.elementAt(n);
                            if (char_.statusMe == 14 || char_.statusMe == 5 || char_.statusMe == 15 || char_.dh || char_.equals(this.charFocus) || !this.isMeCanAttackOtherPlayer(char_) || this.charFocus.cx1 - n2 > char_.cx1 || char_.cx1 > this.charFocus.cx1 + n2 || this.charFocus.cy1 - n3 > char_.cy1 || char_.cy1 > this.charFocus.cy1 + n3 || (this.cdir != -1 || char_.cx1 > this.cx1) && (this.cdir != 1 || char_.cx1 < this.cx1)) continue;
                            myVector2.addElement(char_);
                        }
                        for (n = 0; n < GameScr.vMob.size() && myVector.size() + myVector2.size() < this.myskill.maxFight; ++n) {
                            mob = (Mob)GameScr.vMob.elementAt(n);
                            if (mob.status == 1 || mob.status == 0 || this.charFocus.cx1 - n2 > mob.x1 || mob.x1 > this.charFocus.cx1 + n2 || this.charFocus.cy1 - n3 > mob.y1 || mob.y1 > this.charFocus.cy1 + n3 || (this.cdir != -1 || mob.x1 > this.cx1) && (this.cdir != 1 || mob.x1 < this.cx1)) continue;
                            myVector.addElement(mob);
                        }
                    } else if (this.mobFocus != null && this.mobFocus.status != 1 && this.mobFocus.status != 0) {
                        myVector.addElement(this.mobFocus);
                        for (n = 0; n < GameScr.vMob.size() && myVector.size() + myVector2.size() < this.myskill.maxFight; ++n) {
                            mob = (Mob)GameScr.vMob.elementAt(n);
                            if (mob.status == 1 || mob.status == 0 || mob.equals(this.mobFocus) || this.mobFocus.x1 - 100 > mob.x1 || mob.x1 > this.mobFocus.x1 + 100 || this.mobFocus.y1 - 50 > mob.y1 || mob.y1 > this.mobFocus.y1 + 50) continue;
                            myVector.addElement(mob);
                        }
                        for (n = 0; n < GameScr.vCharInMap.size() && myVector.size() + myVector2.size() < this.myskill.maxFight; ++n) {
                            char_ = (Char)GameScr.vCharInMap.elementAt(n);
                            if (char_.statusMe == 14 || char_.statusMe == 5 || char_.statusMe == 15 || char_.dh || !(this.cTypePk >= 4 && this.cTypePk <= 6 && char_.cTypePk >= 4 && char_.cTypePk <= 6 && this.cTypePk != char_.cTypePk || char_.cTypePk == 3 || this.cTypePk == 3 || char_.cTypePk == 1 && this.cTypePk == 1 || this.db >= 0 && this.db == char_.idChar) && (this.dc < 0 || this.dc != char_.idChar) || this.mobFocus.x1 - n2 > char_.cx1 || char_.cx1 > this.mobFocus.x1 + n2 || this.mobFocus.y1 - n3 > char_.cy1 || char_.cy1 > this.mobFocus.y1 + n3 || (this.cdir != -1 || char_.cx1 > this.cx1) && (this.cdir != 1 || char_.cx1 < this.cx1)) continue;
                            myVector2.addElement(char_);
                        }
                    }
                    this.hi = new EffectPaint[myVector.size() + myVector2.size()];
                    for (n = 0; n < myVector.size(); ++n) {
                        this.hi[n] = new EffectPaint();
                        this.hi[n].d = GameScr.ad[this.ex.a - 1];
                        this.hi[n].b = (Mob)myVector.elementAt(n);
                    }
                    for (n = 0; n < myVector2.size(); ++n) {
                        this.hi[n + myVector.size()] = new EffectPaint();
                        this.hi[n + myVector.size()].d = GameScr.ad[this.ex.a - 1];
                        this.hi[n + myVector.size()].c = (Char)myVector2.elementAt(n);
                    }
                    if (this.hi.length > 1) {
                        EPosition ePosition = new EPosition();
                        if (this.hi[0].b != null) {
                            ePosition = new EPosition(this.hi[0].b.x1, this.hi[0].b.y1);
                        } else if (this.hi[0].c != null) {
                            ePosition = new EPosition(this.hi[0].c.cx1, this.hi[0].c.cy1);
                        }
                        MyVector myVector3 = new MyVector();
                        for (n2 = 1; n2 < this.hi.length; ++n2) {
                            if (this.hi[n2].b != null) {
                                myVector3.addElement(new EPosition(this.hi[n2].b.x1, this.hi[n2].b.y1));
                            } else if (this.hi[n2].c != null) {
                                myVector3.addElement(new EPosition(this.hi[n2].c.cx1, this.hi[n2].c.cy1));
                            }
                            if (n2 > 5) break;
                        }
                        Lightning.addLight(myVector3, ePosition, true, this.getClassColor());
                    }
                    int n4 = 0;
                    if (this.mobFocus != null) {
                        n4 = 1;
                    } else if (this.charFocus != null) {
                        n4 = 2;
                    }
                    if (this.bk) {
                        Service.gI().sendPlayerAttack(myVector, myVector2, n4);
                        return;
                    }
                    break block45;
                }
                if (this.ex != null && (this.mobFocus != null || this.charFocus != null)) {
                    int n;
                    if (this.attMobs != null && this.attChars != null) {
                        this.hi = new EffectPaint[this.attMobs.length + this.attChars.length];
                        for (n = 0; n < this.attMobs.length; ++n) {
                            this.hi[n] = new EffectPaint();
                            this.hi[n].d = GameScr.ad[this.ex.a - 1];
                            this.hi[n].b = this.attMobs[n];
                        }
                        for (n = 0; n < this.attChars.length; ++n) {
                            this.hi[n + this.attMobs.length] = new EffectPaint();
                            this.hi[n + this.attMobs.length].d = GameScr.ad[this.ex.a - 1];
                            this.hi[n + this.attMobs.length].c = this.attChars[n];
                        }
                        this.attMobs = null;
                        this.attChars = null;
                    } else if (this.attMobs != null) {
                        this.hi = new EffectPaint[this.attMobs.length];
                        for (n = 0; n < this.attMobs.length; ++n) {
                            this.hi[n] = new EffectPaint();
                            this.hi[n].d = GameScr.ad[this.ex.a - 1];
                            this.hi[n].b = this.attMobs[n];
                        }
                        this.attMobs = null;
                    } else if (this.attChars != null) {
                        this.hi = new EffectPaint[this.attChars.length];
                        for (n = 0; n < this.attChars.length; ++n) {
                            this.hi[n] = new EffectPaint();
                            this.hi[n].d = GameScr.ad[this.ex.a - 1];
                            this.hi[n].c = this.attChars[n];
                        }
                        this.attChars = null;
                    }
                    if (this.hi.length > 1 && this.hi[0] != null) {
                        EPosition ePosition = new EPosition();
                        if (this.hi[0].b != null) {
                            ePosition = new EPosition(this.hi[0].b.x1, this.hi[0].b.y1);
                        } else if (this.hi[0].c != null) {
                            ePosition = new EPosition(this.hi[0].c.cx1, this.hi[0].c.cy1);
                        }
                        MyVector myVector = new MyVector();
                        for (int i = 1; i < this.hi.length; ++i) {
                            if (this.hi[i].b != null) {
                                myVector.addElement(new EPosition(this.hi[i].b.x1, this.hi[i].b.y1));
                            } else if (this.hi[i].c != null) {
                                myVector.addElement(new EPosition(this.hi[i].c.cx1, this.hi[i].c.cy1));
                            }
                            if (i > 5) break;
                        }
                        Lightning.addLight(myVector, ePosition, true, this.getClassColor());
                        return;
                    }
                }
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }

    public final boolean isHaveWolf() {
        if (this.ID_HORSE > -1) {
            return false;
        }
        return this.arrItemMounts != null && this.arrItemMounts[4] != null && this.arrItemMounts[4].template != null && (this.arrItemMounts[4].template.id == 443 || this.arrItemMounts[4].template.id == 523);
    }

    public final boolean isHaveMoto() {
        if (this.ID_HORSE > -1) {
            return false;
        }
        return this.arrItemMounts != null && this.arrItemMounts[4] != null && this.arrItemMounts[4].template != null && (this.arrItemMounts[4].template.id == 485 || this.arrItemMounts[4].template.id == 524);
    }

    public final boolean isPaint() {
        if (this.cx1 < GameScr.p) {
            return false;
        }
        if (this.cx1 > GameScr.p + GameScr.i) {
            return false;
        }
        if (this.cy1 < GameScr.q) {
            return false;
        }
        return this.cy1 <= GameScr.q + GameScr.j + 30;
    }

    private static DataSkillEff getPartEff(short s, boolean bl) {
        if (s == -1 || Code.toiUu) {
            return null;
        }
        DataSkillEff dataSkillEff = (DataSkillEff)hl.conskey(String.valueOf(s));
        if (dataSkillEff == null) {
            dataSkillEff = new DataSkillEff(s, bl);
            hl.put(String.valueOf(s), dataSkillEff);
            dataSkillEff.a = (int)(System.currentTimeMillis() / 1000L);
        } else {
            dataSkillEff.a = System.currentTimeMillis();
        }
        return dataSkillEff;
    }

    public static void SetRemove() {
        Enumeration enumeration = Char.hl.a.keys();
        while (enumeration.hasMoreElements()) {
            String string = (String)enumeration.nextElement();
            DataSkillEff dataSkillEff = (DataSkillEff)hl.conskey(string);
            if ((System.currentTimeMillis() - dataSkillEff.a) / 1000L <= 200L) continue;
            Char.hl.a.remove(string);
        }
    }

    public final void clearSkillVisualOnly() {
        this.hi = null;
        this.hf = null;
        this.hg = null;
        this.hh = null;
        this.ew = null;
        this.gu = null;
        this.ev = null;
        this.gt = -1;
        this.eu = -1;
        this.he = 0;
        this.hd = 0;
        this.hc = 0;
        this.hb = 0;
        this.ha = 0;
        this.gz = 0;
        this.gy = 0;
        this.gx = 0;
        this.gw = 0;
    }

    public void paint(mGraphics mGraphics2) {
        if (!this.isPaint()) {
            if (this.ex != null) {
                this.gv = this.skillInfoPaint1().length;
                this.ex = null;
                this.hi = null;
                this.gu = null;
                this.ev = null;
                this.gt = -1;
                this.eu = -1;
            }
        } else {
            this.paintBottomDataEff(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), -this.hm);
            if (this.statusMe != 15 && (this.moveFast == null || this.moveFast[0] <= 0)) {
                Object object;
                this.paintCharName_HP_MP_Overhead(mGraphics2);
                if (Code.isDongBangSkillEffective()) {
                    this.clearSkillVisualOnly();
                    this.paintCharWithoutSkill(mGraphics2);
                    object = this.skillInfoPaint1();
                    if (object != null && this.gv < ((SkillInfoPaint[])object).length) {
                        ++this.gv;
                    }
                } else if (this.ex != null && this.gv < this.skillInfoPaint1().length) {
                    object = mGraphics2;
                    Char char_ = this;
                    try {
                        SkillInfoPaint[] skillInfoPaintArray = char_.skillInfoPaint1();
                        char_.bm = skillInfoPaintArray[char_.gv].a;
                        if (skillInfoPaintArray[char_.gv].b != 0) {
                            char_.hf = GameScr.ad[skillInfoPaintArray[char_.gv].b - 1];
                            char_.hc = 0;
                            char_.gz = 0;
                            char_.gw = 0;
                        }
                        if (skillInfoPaintArray[char_.gv].e != 0) {
                            char_.hg = GameScr.ad[skillInfoPaintArray[char_.gv].e - 1];
                            char_.hd = 0;
                            char_.ha = 0;
                            char_.gx = 0;
                        }
                        if (skillInfoPaintArray[char_.gv].h != 0) {
                            char_.hh = GameScr.ad[skillInfoPaintArray[char_.gv].h - 1];
                            char_.he = 0;
                            char_.hb = 0;
                            char_.gy = 0;
                        }
                        if (skillInfoPaintArray != null && skillInfoPaintArray[char_.gv] != null && skillInfoPaintArray[char_.gv].k != 0) {
                            char_.ew = new Arrow(char_, GameScr.ab[skillInfoPaintArray[char_.gv].k - 1]);
                            char_.ew.a = 10;
                            char_.ew.b = char_.cx1 + skillInfoPaintArray[char_.gv].l;
                            char_.ew.c = char_.cy1 + skillInfoPaintArray[char_.gv].m;
                        }
                        char_.paintCharWithoutSkill((mGraphics)object);
                        if (char_.cdir == 1) {
                            if (char_.hf != null) {
                                if (char_.gz == 0) {
                                    char_.gz = skillInfoPaintArray[char_.gv].c;
                                }
                                if (char_.hc == 0) {
                                    char_.hc = skillInfoPaintArray[char_.gv].d;
                                }
                                SmallImage.drawSmallImage((mGraphics)object, char_.hf.b[char_.gw].c, char_.cx1 + char_.gz + char_.hf.b[char_.gw].a, char_.cy1 + char_.hc + char_.hf.b[char_.gw].b, 0, 3);
                                ++char_.gw;
                                if (char_.gw >= char_.hf.b.length) {
                                    char_.hf = null;
                                    char_.hc = 0;
                                    char_.gz = 0;
                                    char_.gw = 0;
                                }
                            }
                            if (char_.hg != null) {
                                if (char_.ha == 0) {
                                    char_.ha = skillInfoPaintArray[char_.gv].f;
                                }
                                if (char_.hd == 0) {
                                    char_.hd = skillInfoPaintArray[char_.gv].g;
                                }
                                SmallImage.drawSmallImage((mGraphics)object, char_.hg.b[char_.gx].c, char_.cx1 + char_.ha + char_.hg.b[char_.gx].a, char_.cy1 + char_.hd + char_.hg.b[char_.gx].b, 0, 3);
                                ++char_.gx;
                                if (char_.gx >= char_.hg.b.length) {
                                    char_.hg = null;
                                    char_.hd = 0;
                                    char_.ha = 0;
                                    char_.gx = 0;
                                }
                            }
                            if (char_.hh != null) {
                                if (char_.hb == 0) {
                                    char_.hb = skillInfoPaintArray[char_.gv].i;
                                }
                                if (char_.he == 0) {
                                    char_.he = skillInfoPaintArray[char_.gv].j;
                                }
                                SmallImage.drawSmallImage((mGraphics)object, char_.hh.b[char_.gy].c, char_.cx1 + char_.hb + char_.hh.b[char_.gy].a, char_.cy1 + char_.he + char_.hh.b[char_.gy].b, 0, 3);
                                ++char_.gy;
                                if (char_.hh.b != null && char_.gy >= char_.hh.b.length) {
                                    char_.hh = null;
                                    char_.he = 0;
                                    char_.hb = 0;
                                    char_.gy = 0;
                                }
                            }
                        } else {
                            if (char_.hf != null) {
                                if (char_.gz == 0) {
                                    char_.gz = skillInfoPaintArray[char_.gv].c;
                                }
                                if (char_.hc == 0) {
                                    char_.hc = skillInfoPaintArray[char_.gv].d;
                                }
                                SmallImage.drawSmallImage((mGraphics)object, char_.hf.b[char_.gw].c, char_.cx1 - char_.gz - char_.hf.b[char_.gw].a, char_.cy1 + char_.hc + char_.hf.b[char_.gw].b, 2, 3);
                                ++char_.gw;
                                if (char_.gw >= char_.hf.b.length) {
                                    char_.hf = null;
                                    char_.gw = 0;
                                    char_.gz = 0;
                                    char_.hc = 0;
                                }
                            }
                            if (char_.hg != null) {
                                if (char_.ha == 0) {
                                    char_.ha = skillInfoPaintArray[char_.gv].f;
                                }
                                if (char_.hd == 0) {
                                    char_.hd = skillInfoPaintArray[char_.gv].g;
                                }
                                SmallImage.drawSmallImage((mGraphics)object, char_.hg.b[char_.gx].c, char_.cx1 - char_.ha - char_.hg.b[char_.gx].a, char_.cy1 + char_.hd + char_.hg.b[char_.gx].b, 2, 3);
                                ++char_.gx;
                                if (char_.gx >= char_.hg.b.length) {
                                    char_.hg = null;
                                    char_.gx = 0;
                                    char_.ha = 0;
                                    char_.hd = 0;
                                }
                            }
                            if (char_.hh != null) {
                                if (char_.hb == 0) {
                                    char_.hb = skillInfoPaintArray[char_.gv].i;
                                }
                                if (char_.he == 0) {
                                    char_.he = skillInfoPaintArray[char_.gv].j;
                                }
                                SmallImage.drawSmallImage((mGraphics)object, char_.hh.b[char_.gy].c, char_.cx1 - char_.hb - char_.hh.b[char_.gy].a, char_.cy1 + char_.he + char_.hh.b[char_.gy].b, 2, 3);
                                ++char_.gy;
                                if (char_.hh.b != null && char_.gy >= char_.hh.b.length) {
                                    char_.hh = null;
                                    char_.gy = 0;
                                    char_.hb = 0;
                                    char_.he = 0;
                                }
                            }
                        }
                        ++char_.gv;
                    }
                    catch (Exception exception) {
                        System.out.println("l\u1ed7i paint charskill");
                    }
                } else {
                    this.paintCharWithoutSkill(mGraphics2);
                }
                if (this.ew != null) {
                    this.ew.paint(mGraphics2);
                }
                if (this.hi != null) {
                    for (int i = 0; i < this.hi.length; ++i) {
                        if (this.hi[i] == null) continue;
                        if (this.hi[i].b != null) {
                            if (!this.hi[i].e) {
                                this.hi[i].b.setInjure();
                                this.hi[i].b.ac = this;
                                if (this.bk) {
                                    Char.getMyChar();
                                    NinjaUtil.randomNumber(11);
                                }
                                if (this.hi[i].b.s != 98 && this.hi[i].b.s != 99) {
                                    GameScr.startSplash(this.hi[i].b.x1, this.hi[i].b.y1 - (this.hi[i].b.l >> 1), this.cdir);
                                }
                                this.hi[i].e = true;
                            }
                            SmallImage.drawSmallImage(mGraphics2, this.hi[i].getImgId(), this.hi[i].b.x1, this.hi[i].b.y1, 0, 33);
                        } else if (this.hi[i].c != null) {
                            if (!this.hi[i].e) {
                                if (this.hi[i].c.idChar >= 0) {
                                    this.hi[i].c.hk = (byte)4;
                                }
                                GameScr.startSplash(this.hi[i].c.cx1, this.hi[i].c.cy1 - (this.hi[i].c.bg >> 1), this.cdir);
                                this.hi[i].e = true;
                            }
                            SmallImage.drawSmallImage(mGraphics2, this.hi[i].getImgId(), this.hi[i].c.cx1, this.hi[i].c.cy1, 0, 33);
                        }
                        ++this.hi[i].a;
                        if (this.hi[i].a < this.hi[i].d.b.length) continue;
                        this.hi[i] = null;
                    }
                }
                if (this.gt >= 0 && this.gu != null) {
                    SmallImage.drawSmallImage(mGraphics2, this.gu.b[this.gt].c, this.cx1 + this.gu.b[this.gt].a, this.cy1 + this.gu.b[this.gt].b, 0, 3);
                    if (GameCanvas.w % 2 == 0) {
                        ++this.gt;
                        if (this.gt >= this.gu.b.length) {
                            this.gt = -1;
                            this.gu = null;
                        }
                    }
                }
                if (this.eu >= 0 && this.ev != null) {
                    SmallImage.drawSmallImage(mGraphics2, this.ev.b[this.eu].c, this.cx1 + this.ev.b[this.eu].a, this.cy1 + this.ev.b[this.eu].b, 0, 3);
                    if (GameCanvas.w % 2 == 0) {
                        ++this.eu;
                        if (this.eu >= this.ev.b.length) {
                            this.eu = -1;
                            this.ev = null;
                        }
                    }
                }
                if (this.gg) {
                    if (this.gf < 2) {
                        SmallImage.drawSmallImage(mGraphics2, 1366, this.cx1, this.cy1 - this.bi, 0, 3);
                    } else if (this.gf < 4) {
                        SmallImage.drawSmallImage(mGraphics2, 1367, this.cx1, this.cy1 - this.bi, 0, 3);
                    } else if (this.gf < 8) {
                        SmallImage.drawSmallImage(mGraphics2, 1368, this.cx1, this.cy1 - this.bi, 0, 3);
                    } else if (GameCanvas.w % 2 == 0) {
                        SmallImage.drawSmallImage(mGraphics2, 1369, this.cx1, this.cy1 - this.bi, 0, 3);
                    } else {
                        SmallImage.drawSmallImage(mGraphics2, 1370, this.cx1, this.cy1 - this.bi, 0, 3);
                    }
                }
                try {
                    if (this.mobMe != null) {
                        this.mobMe.paint(mGraphics2);
                    }
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                }
                if (Code.shouldRenderMobVithu() && this.mobVithu != null) {
                    this.mobVithu.paint(mGraphics2);
                }
                if (this.statusMe != 1 && this.statusMe != 6) {
                    for (int i = 0; i < this.fx.size(); ++i) {
                        ((Domsang)this.fx.elementAt(i)).paint(mGraphics2);
                    }
                }
                this.paintTopDataEff(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), -this.hm);
            }
        }
    }

    public final void paintHp(mGraphics mGraphics2, int n, int n2) {
        int n3 = this.cHP * 26 / this.cMaxHP;
        if (this.statusMe != 5 && this.statusMe != 14 && n3 < 2) {
            n3 = 2;
        } else if (this.statusMe == 5 || this.statusMe == 14) {
            n3 = 0;
        }
        if (n3 > 26) {
            n3 = 0;
        }
        mGraphics2.setColor(0xFFFFFF);
        mGraphics2.fillRect(n, n2, 26, 4);
        mGraphics2.setColor(this.getClassColor());
        mGraphics2.fillRect(n, n2, n3, 4);
        mGraphics2.setColor(0);
        mGraphics2.drawRect(n, n2, 26, 4);
    }

    private int[] geteffOngbo() {
        int[] nArray = null;
        if (this.bn && this.arrItemMounts[4].template.id == 485 && this.arrItemMounts[4].sys >= 3) {
            nArray = new int[]{2094, 2095, 2096};
        }
        return nArray;
    }

    private int[] getEffmoto() {
        int[] nArray = null;
        if (this.bn) {
            nArray = new int[]{2082, 2082, 2083, 2083, 2084, 2084, 2089, 2089, 2082, 2082, 2083, 2083};
        }
        return nArray;
    }

    private int[] getEffwolf() {
        int[] nArray = null;
        if (this.bo) {
            nArray = new int[]{2085, 2086, 2087, 2088};
        }
        return nArray;
    }

    public final int[] getClassCoat() {
        int[] nArray = null;
        int n = -1;
        if (this.bk) {
            if (this.arrItemBody[12] != null) {
                n = this.arrItemBody[12].template.id;
            }
        } else {
            n = this.es;
        }
        if (n == -1) {
            return null;
        }
        if (n == 420) {
            nArray = !(this.bo || this.bn || this.bq) ? new int[]{1635, 1636, 1637, 1636} : new int[]{2029, 2030, 2031, 2030};
        } else if (n == 421) {
            nArray = !(this.bo || this.bn || this.bq) ? new int[]{1652, 1653, 1654, 1653} : new int[]{2035, 2036, 2037, 2036};
        } else if (n == 422) {
            nArray = !this.bo && !this.bn && !this.bq ? new int[]{1655, 1656, 1657, 1656} : new int[]{2032, 2033, 2034, 2033};
        }
        return nArray;
    }

    public final int getClassColor() {
        int n = 0x8B8B8B;
        if (this.nClass.a != 1 && this.nClass.a != 2) {
            if (this.nClass.a != 3 && this.nClass.a != 4) {
                if (this.nClass.a == 5 || this.nClass.a == 6) {
                    n = 7443811;
                }
            } else {
                n = 33023;
            }
        } else {
            n = 0xFF0000;
        }
        return n;
    }

    public final void paintNameInSameParty(mGraphics mGraphics2) {
        if (this.isPaint()) {
            if (Char.getMyChar().charFocus == null || !Char.getMyChar().charFocus.equals(this)) {
                mFont.j.drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.bg - mFont.n.getHeight() - 5, 2, mFont.k);
                return;
            }
            if (Char.getMyChar().charFocus != null && Char.getMyChar().charFocus.equals(this)) {
                mFont.j.drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.bg - mFont.n.getHeight() - 10, 2, mFont.k);
            }
        }
    }

    public final void paintCharName_HP_MP_Overhead(mGraphics mGraphics2) {
        block42: {
            boolean bl;
            block45: {
                block46: {
                    block47: {
                        block43: {
                            block44: {
                                DataSkillEff dataSkillEff;
                                this.hm = this.bg + 5;
                                this.hm += !this.bo && !this.bn && !this.bq ? 0 : 15;
                                if (this.ID_HORSE > -1 && (dataSkillEff = Char.getPartEff(this.ID_HORSE, true)) != null && dataSkillEff.d) {
                                    this.hm += dataSkillEff.p;
                                }
                                if (this.dh && !this.bk) break block42;
                                bl = false;
                                if (!this.bk) break block43;
                                GameScr.gI();
                                if (GameScr.fb == 1) break block44;
                                if (this.ColorName > 0) {
                                    bl = true;
                                    this.hm += mFont.g.getHeight();
                                    if (!this.isHuman) {
                                        mFont.h.drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                                    } else {
                                        is[this.ColorName].drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                                    }
                                    ++this.hm;
                                } else if (this.npcFocus == null && this.charFocus == null && this.mobFocus == null && this.itemFocus == null) {
                                    bl = true;
                                    this.hm += mFont.g.getHeight();
                                    if (!this.isHuman) {
                                        mFont.h.drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                                    } else {
                                        is[this.ColorName].drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                                    }
                                    ++this.hm;
                                }
                                break block45;
                            }
                            if (!GameScr.gI().fc) {
                                this.hm += mFont.g.getHeight();
                                mFont.j.drawString(mGraphics2, TextGame.aj, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                            } else {
                                this.hm += mFont.g.getHeight();
                                mFont.j.drawString(mGraphics2, TextGame.ak, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                            }
                            break block46;
                        }
                        if (Char.getMyChar().charFocus == null || !Char.getMyChar().charFocus.equals(this)) break block47;
                        bl = true;
                        this.hm += 5;
                        this.paintHp(mGraphics2, this.cx1 - 13, this.cy1 - this.hm);
                        this.hm += mFont.g.getHeight();
                        if (!this.isHuman) {
                            mFont.h.drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                        } else {
                            is[this.ColorName].drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                        }
                        ++this.hm;
                        break block45;
                    }
                    if (!this.fy) break block45;
                    bl = true;
                    this.hm += mFont.g.getHeight();
                    if (!this.isHuman) {
                        mFont.h.drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                    } else {
                        is[this.ColorName].drawString(mGraphics2, this.cName, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                    }
                }
                ++this.hm;
            }
            if (this.idChar == -Char.getMyChar().idChar) {
                this.hm += is[this.ColorName].getHeight();
                is[this.ColorName].drawString(mGraphics2, TextGame.al + " " + Char.getMyChar().displayName() + " " + TextGame.cx, this.cx1, this.cy1 - this.hm, 2, mFont.k);
                ++this.hm;
            }
            if (!this.cClanName.equals("") && bl) {
                this.hm += mFont.g.getHeight() - 1;
                int n = 0;
                if (this.ctypeClan > 0) {
                    n = 5;
                }
                mFont.i.drawString(mGraphics2, this.cClanName, this.cx1 + n, this.cy1 - this.hm, 2, mFont.m);
                if (this.ctypeClan == 3) {
                    SmallImage.drawSmallImage(mGraphics2, 1215, this.cx1 - (mFont.i.setColor(this.cClanName) / 2 + (7 - n)), this.cy1 - this.hm + 1, 0, 17);
                } else if (this.ctypeClan == 4) {
                    SmallImage.drawSmallImage(mGraphics2, 1216, this.cx1 - (mFont.i.setColor(this.cClanName) / 2 + (7 - n)), this.cy1 - this.hm + 1, 0, 17);
                } else if (this.ctypeClan == 2) {
                    SmallImage.drawSmallImage(mGraphics2, 1217, this.cx1 - (mFont.i.setColor(this.cClanName) / 2 + (7 - n)), this.cy1 - this.hm + 1, 0, 17);
                }
                ++this.hm;
            }
            if (this.dd > 0 && this.dd < 30) {
                this.hm += SmallImage.a[1117][4];
                SmallImage.drawSmallImage(mGraphics2, 1117, this.cx1, this.cy1 - this.hm, 0, 17);
                ++this.hm;
            } else if (this.dd > 30 && this.dd < 60) {
                this.hm += SmallImage.a[1117][4];
                SmallImage.drawSmallImage(mGraphics2, 1126, this.cx1, this.cy1 - this.hm, 0, 17);
                ++this.hm;
            } else if (this.dd > 60 && this.dd < 90) {
                this.hm += SmallImage.a[1117][4];
                SmallImage.drawSmallImage(mGraphics2, 1118, this.cx1, this.cy1 - this.hm, 0, 17);
                ++this.hm;
            } else if (this.idChar >= 0) {
                if (this.dc >= 0) {
                    this.hm += SmallImage.a[1122][4];
                    SmallImage.drawSmallImage(mGraphics2, 1122, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.cTypePk == 3) {
                    this.hm += SmallImage.a[1121][4];
                    SmallImage.drawSmallImage(mGraphics2, 1121, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.cTypePk == 2) {
                    this.hm += SmallImage.a[1124][4];
                    SmallImage.drawSmallImage(mGraphics2, 1124, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.cTypePk == 1) {
                    this.hm += SmallImage.a[1123][4];
                    SmallImage.drawSmallImage(mGraphics2, 1123, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.cTypePk == 4) {
                    this.hm += SmallImage.a[1240][4];
                    SmallImage.drawSmallImage(mGraphics2, 1240, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.cTypePk == 5) {
                    this.hm += SmallImage.a[1241][4];
                    SmallImage.drawSmallImage(mGraphics2, 1241, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.cTypePk == 6) {
                    this.hm += SmallImage.a[1241][4];
                    SmallImage.drawSmallImage(mGraphics2, 1123, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.cTypePk == 7) {
                    this.hm += SmallImage.a[1241][4];
                    SmallImage.drawSmallImage(mGraphics2, 3410, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                    return;
                }
                if (this.db > 0) {
                    this.hm += SmallImage.a[1116][4];
                    SmallImage.drawSmallImage(mGraphics2, 1116, this.cx1, this.cy1 - this.hm, 0, 17);
                    ++this.hm;
                }
            }
        }
    }

    private byte getFrameHores() {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_HORSE, true);
        if (dataSkillEff != null && dataSkillEff.d) {
            this.ix = this.statusMe != 1 && this.statusMe != 6 ? (this.statusMe != 2 && this.statusMe != 10 ? (this.statusMe == 4 ? dataSkillEff.j : (this.statusMe == 3 ? dataSkillEff.i : dataSkillEff.g)) : dataSkillEff.h) : dataSkillEff.g;
            return this.iw >= this.ix.length ? (byte)(this.ix[this.ix.length - 1] + this.iv * dataSkillEff.n) : (byte)(this.ix[this.iw] + this.iv * dataSkillEff.n);
        }
        return 0;
    }

    private int getFrameHorseui(int n) {
        return n + this.iy * 30;
    }

    public final void paintHorseUI(mGraphics mGraphics2, int n, int n2) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_HORSE, true);
        if (dataSkillEff != null && dataSkillEff.d) {
            if (GameCanvas.w % 10 == 0) {
                int n3 = dataSkillEff.b.size() / dataSkillEff.c.length;
                if (n3 == 0) {
                    n3 = 1;
                }
                this.iy = (byte)((this.iy + 1) % n3);
            }
            dataSkillEff.paintBottomEff_new(mGraphics2, n, n2, this.getFrameHorseui(dataSkillEff.g[this.iz]), 2);
            dataSkillEff.paintTopEff_new(mGraphics2, n, n2, this.getFrameHorseui(dataSkillEff.g[this.iz]), 2);
        }
    }

    private int getFrameBienHinh() {
        if (!(this.bn || this.bo || this.bq || this.ID_HORSE > -1)) {
            return this.bm + this.ic * 30;
        }
        return this.statusMe != 1 && this.statusMe != 6 ? this.ja[this.id] + this.ic * 30 : this.bm + this.ic * 30;
    }

    private int getFrameLeg() {
        if (!(this.bn || this.bo || this.bq || this.ID_HORSE > -1)) {
            return this.bm + this.ii * 30;
        }
        return this.statusMe != 1 && this.statusMe != 6 ? this.ja[this.ij] + this.ii * 30 : this.bm + this.ii * 30;
    }

    private int getFrameMatna() {
        if (!(this.bn || this.bo || this.bq)) {
            return this.bm + this.ia * 30;
        }
        return this.statusMe != 1 && this.statusMe != 6 ? this.ja[this.ib] + this.ia * 30 : this.bm + this.ia * 30;
    }

    private int getFrameWeapone() {
        if (!(this.bn || this.bo || this.bq)) {
            return this.bm + this.ie * 30;
        }
        return this.statusMe != 1 && this.statusMe != 6 ? this.ja[this.ifa] + this.ie * 30 : this.bm + this.ie * 30;
    }

    private int getFrameBody() {
        if (!(this.bn || this.bo || this.bq)) {
            return this.bm + this.ik * 30;
        }
        return this.statusMe != 1 && this.statusMe != 6 ? this.ja[this.il] + this.ik * 30 : this.bm + this.ik * 30;
    }

    private int getFrameHair() {
        if (!(this.bn || this.bo || this.bq)) {
            return this.bm + this.im * 30;
        }
        return this.statusMe != 1 && this.statusMe != 6 ? this.ja[this.in] + this.im * 30 : this.bm + this.im * 30;
    }

    private int getFramePP() {
        if (!(this.bn || this.bo || this.bq || this.ID_HORSE > -1)) {
            return this.bm + this.it * 30;
        }
        return this.statusMe != 1 && this.statusMe != 6 ? this.ja[this.iu] + this.it * 30 : this.bm + this.it * 30;
    }

    private int getFramePP(int n) {
        return n + this.je * 30;
    }

    private int getFrameHeadUI(int n) {
        return n + this.jd * 30;
    }

    private int getFrameBodyUI(int n) {
        return n + this.jb * 30;
    }

    private int getFrameLegUI(int n) {
        return n + this.jc * 30;
    }

    public final void paintPPUIBot(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_PP, false);
        if (dataSkillEff != null) {
            dataSkillEff.paintBottomEff_new(mGraphics2, n, n2, this.getFramePP(n3), 0);
        }
    }

    public final void paintPPUITop(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_PP, false);
        if (dataSkillEff != null) {
            if (GameCanvas.w % 10 == 0) {
                int n4 = dataSkillEff.b.size() / 30;
                if (n4 == 0) {
                    n4 = 1;
                }
                this.je = (byte)((this.je + 1) % n4);
            }
            dataSkillEff.paintTopEff_new(mGraphics2, n, n2, this.getFramePP(n3), 0);
        }
    }

    private int getFrameWeaponUI(int n) {
        return n + this.jf * 30;
    }

    private int getFrameMatNaUI(int n) {
        return n + this.jg * 30;
    }

    public final void paintMatNaUI(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_MAT_NA, false);
        if (dataSkillEff != null) {
            if (GameCanvas.w % 6 == 0) {
                int n4 = dataSkillEff.b.size() / 30;
                if (n4 == 0) {
                    n4 = 1;
                }
                this.jg = (byte)((this.jg + 1) % n4);
            }
            dataSkillEff.paintTopEff_new(mGraphics2, n, n2, this.getFrameMatNaUI(n3), 0);
            dataSkillEff.paintBottomEff_new(mGraphics2, n, n2, this.getFrameMatNaUI(n3), 0);
        }
    }

    public final void paintWeaponUITop(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_WEA_PONE, false);
        if (dataSkillEff != null) {
            if (GameCanvas.w % 6 == 0) {
                int n4 = dataSkillEff.b.size() / 30;
                if (n4 == 0) {
                    n4 = 1;
                }
                this.jf = (byte)((this.jf + 1) % n4);
            }
            dataSkillEff.paintTopEff_new(mGraphics2, n, n2, this.getFrameWeaponUI(n3), 0);
        }
    }

    public final void paintWeaponUIBot(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_WEA_PONE, false);
        if (dataSkillEff != null) {
            if (GameCanvas.w % 6 == 0) {
                int n4 = dataSkillEff.b.size() / 30;
                if (n4 == 0) {
                    n4 = 1;
                }
                this.jf = (byte)((this.jf + 1) % n4);
            }
            dataSkillEff.paintBottomEff_new(mGraphics2, n, n2, this.getFrameWeaponUI(n3), 0);
        }
    }

    public final void paintHeadUI(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_HAIR, false);
        if (dataSkillEff != null) {
            if (GameCanvas.w % 6 == 0) {
                int n4 = dataSkillEff.b.size() / 30;
                if (n4 == 0) {
                    n4 = 1;
                }
                this.jd = (byte)((this.jd + 1) % n4);
            }
            dataSkillEff.paintBottomEff_new(mGraphics2, n, n2, this.getFrameHeadUI(n3), 0);
            dataSkillEff.paintTopEff_new(mGraphics2, n, n2, this.getFrameHeadUI(n3), 0);
        }
    }

    public final void paintLegUI(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_LEG, false);
        if (dataSkillEff != null) {
            if (GameCanvas.w % 6 == 0) {
                int n4 = dataSkillEff.b.size() / 30;
                if (n4 == 0) {
                    n4 = 1;
                }
                this.jc = (byte)((this.jc + 1) % n4);
            }
            dataSkillEff.paintBottomEff_new(mGraphics2, n, n2, this.getFrameLegUI(n3), 0);
            dataSkillEff.paintTopEff_new(mGraphics2, n, n2, this.getFrameLegUI(n3), 0);
        }
    }

    public final void paintBodyUI(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_Body, false);
        if (dataSkillEff != null) {
            if (GameCanvas.w % 6 == 0) {
                int n4 = dataSkillEff.b.size() / 30;
                if (n4 == 0) {
                    n4 = 1;
                }
                this.jb = (byte)((this.jb + 1) % n4);
            }
            dataSkillEff.paintBottomEff_new(mGraphics2, n, n2, this.getFrameBodyUI(n3), 0);
            dataSkillEff.paintTopEff_new(mGraphics2, n, n2, this.getFrameBodyUI(n3), 0);
        }
    }

    private void paintMatNaBot(mGraphics mGraphics2, int n, int n2, int n3, DataSkillEff dataSkillEff) {
        n3 = 0;
        if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
            n3 = this.bm << 1;
        }
        if (dataSkillEff != null) {
            if (this.bq) {
                int n4 = -2;
                if (this.cdir == 1) {
                    n4 = 2;
                }
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n3 = this.bm;
                }
                dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs() + n4, n2 + n3 - this.getDyHorse() + this.jr - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ie * 30 : this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            if (this.bo) {
                dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs(), n2 + n3 - this.getDyHorse() - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ie * 30 : this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            if (this.bn) {
                dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs(), n2 + n3 - this.getDyHorse() - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ie * 30 : this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            if (this.ID_HORSE > -1) {
                dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs() + this.ji, n2 - this.getys() - this.getDyHorse(), this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs(), n2 - this.getys(), this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
        }
    }

    private void paintMatNaTop(mGraphics mGraphics2, int n, int n2, int n3, DataSkillEff dataSkillEff) {
        n3 = 0;
        if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
            n3 = this.bm << 1;
        }
        if (dataSkillEff != null) {
            if (this.bq) {
                int n4 = -2;
                if (this.cdir == 1) {
                    n4 = 2;
                }
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n3 = this.bm;
                }
                dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs() + n4, n2 + n3 - this.getDyHorse() + this.jr - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ie * 30 : this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            if (this.bo) {
                dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs(), n2 + n3 - this.getDyHorse() - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ie * 30 : this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            if (this.bn) {
                dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs(), n2 + n3 - this.getDyHorse() - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ie * 30 : this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            if (this.ID_HORSE > -1) {
                dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs() + this.ji, n2 - this.getys() - this.getDyHorse(), this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
                return;
            }
            dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs(), n2 - this.getys(), this.getFrameWeapone(), this.cdir == 1 ? 0 : 2);
        }
    }

    private void paintBody(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_Body, false);
        int n4 = 0;
        if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
            n4 = this.bm * n3;
        }
        if (dataSkillEff != null) {
            dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs(), n2 + n4 - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ik * 30 : this.getFrameBody(), this.cdir == 1 ? 0 : 2);
            dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs(), n2 + n4 - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ik * 30 : this.getFrameBody(), this.cdir == 1 ? 0 : 2);
        }
    }

    private int getys() {
        int n = 0;
        if (this.bn) {
            n = this.arrItemMounts[4].template.id == 485 ? 4 : 6;
        }
        if (this.bq) {
            n = 2;
            if (this.statusMe == 3) {
                n = 4;
            }
        }
        return n;
    }

    private int getxs() {
        int n = 0;
        if (this.bo) {
            n = 3;
            if (this.cdir == 1) {
                n = -3;
            }
        }
        if (this.bn) {
            if (this.arrItemMounts[4].template.id == 485) {
                n = 4;
                if (this.cdir == 1) {
                    n = -4;
                }
            } else {
                n = 7;
                if (this.cdir == 1) {
                    n = -7;
                }
            }
        }
        if (this.bq) {
            n = 1;
            if (this.cdir == 1) {
                n = -1;
            }
        }
        return n;
    }

    private void paintHair(mGraphics mGraphics2, int n, int n2, int n3) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_HAIR, false);
        int n4 = 0;
        if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
            n4 = this.bm * n3;
        }
        if (dataSkillEff != null) {
            dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs(), n2 + n4 - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.im * 30 : this.getFrameHair(), this.cdir == 1 ? 0 : 2);
            dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs(), n2 + n4 - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.im * 30 : this.getFrameHair(), this.cdir == 1 ? 0 : 2);
        }
    }

    private void paintMatna(mGraphics mGraphics2, int n, int n2, int n3) {
        if (this.ID_MAT_NA >= 0) {
            DataSkillEff dataSkillEff = Char.getPartEff(this.ID_MAT_NA, false);
            int n4 = 0;
            if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                n4 = this.bm * n3;
            }
            if (dataSkillEff != null) {
                if (this.bo && (this.arrItemMounts[4].template.id == 443 || this.arrItemMounts[4].template.id == 523)) {
                    int n5 = -2;
                    if (this.statusMe == 1 || this.statusMe == 6) {
                        n5 = 0;
                    }
                    int n6 = 0;
                    if (this.cgender == 1) {
                        n6 = 3;
                    }
                    if (this.statusMe == 1 || this.statusMe == 6) {
                        n6 = 0;
                    }
                    dataSkillEff.paintBottomEff_new(mGraphics2, n + n5, n2 + n4 - this.getys() - n6, this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ia * 30 : this.getFrameMatna(), this.cdir == 1 ? 0 : 2);
                    dataSkillEff.paintTopEff_new(mGraphics2, n + n5, n2 + n4 - this.getys() - n6, this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ia * 30 : this.getFrameMatna(), this.cdir == 1 ? 0 : 2);
                    return;
                }
                dataSkillEff.paintBottomEff_new(mGraphics2, n + this.getxs(), n2 + n4 - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ia * 30 : this.getFrameMatna(), this.cdir == 1 ? 0 : 2);
                dataSkillEff.paintTopEff_new(mGraphics2, n + this.getxs(), n2 + n4 - this.getys(), this.statusMe != 1 && this.statusMe != 6 ? 5 + this.ia * 30 : this.getFrameMatna(), this.cdir == 1 ? 0 : 2);
            }
        }
    }

    private void paintPP_Bot(mGraphics mGraphics2) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_PP, false);
        boolean bl = false;
        int n = 0;
        if (this.bn) {
            if (this.arrItemMounts[4].template.id == 485) {
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintBottomEff_new(mGraphics2, this.cx1 + this.getxs(), this.cy1 - 9 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                }
            }
            if (this.arrItemMounts[4].template.id == 524) {
                int n2 = 2;
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                if (this.cdir == 1) {
                    n2 = -2;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintBottomEff_new(mGraphics2, this.cx1 + n2 + this.getxs(), this.cy1 - 12 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                    return;
                }
            }
        } else if (this.bo) {
            if (this.arrItemMounts[4].template.id == 523) {
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                int n3 = 2;
                if (this.cdir == 1) {
                    n3 = -2;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintBottomEff_new(mGraphics2, this.cx1 + n3 + this.getxs(), this.cy1 - 15 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                    return;
                }
            } else if (this.arrItemMounts[4].template.id == 443) {
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                int n4 = 2;
                if (this.cdir == 1) {
                    n4 = -2;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintBottomEff_new(mGraphics2, this.cx1 + n4 + this.getxs(), this.cy1 - 15 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                    return;
                }
            }
        } else if (this.bq) {
            int n5 = -4;
            if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                n = this.bm;
            }
            if (this.cdir == 1) {
                n5 = 4;
            }
            if (dataSkillEff != null) {
                dataSkillEff.paintBottomEff_new(mGraphics2, this.cx1 + n5 + this.getxs(), this.cy1 - 18 + this.jr + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                return;
            }
        } else if (dataSkillEff != null) {
            dataSkillEff.paintBottomEff_new(mGraphics2, this.cx1 + this.ji + this.getxs(), this.cy1 - this.jh - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
        }
    }

    private void paintPP_Top(mGraphics mGraphics2) {
        DataSkillEff dataSkillEff = Char.getPartEff(this.ID_PP, false);
        boolean bl = false;
        int n = 0;
        if (this.bn) {
            if (this.arrItemMounts[4].template.id == 485) {
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintTopEff_new(mGraphics2, this.cx1 + this.getxs(), this.cy1 - 9 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                }
            }
            if (this.arrItemMounts[4].template.id == 524) {
                int n2 = 2;
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                if (this.cdir == 1) {
                    n2 = -2;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintTopEff_new(mGraphics2, this.cx1 + n2 + this.getxs(), this.cy1 - 12 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                    return;
                }
            }
        } else if (this.bo) {
            if (this.arrItemMounts[4].template.id == 523) {
                int n3 = 2;
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                if (this.cdir == 1) {
                    n3 = -2;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintTopEff_new(mGraphics2, this.cx1 + n3 + this.getxs(), this.cy1 - 15 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                    return;
                }
            } else if (this.arrItemMounts[4].template.id == 443) {
                if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                    n = this.bm << 1;
                }
                int n4 = 2;
                if (this.cdir == 1) {
                    n4 = -2;
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintTopEff_new(mGraphics2, this.cx1 + n4 + this.getxs(), this.cy1 - 15 + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                    return;
                }
            }
        } else if (this.bq) {
            int n5 = -4;
            if ((this.statusMe == 1 || this.statusMe == 6) && this.bm <= 1) {
                n = this.bm;
            }
            if (this.cdir == 1) {
                n5 = 4;
            }
            if (dataSkillEff != null) {
                dataSkillEff.paintTopEff_new(mGraphics2, this.cx1 + n5 + this.getxs(), this.cy1 - 18 + this.jr + n - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
                return;
            }
        } else if (dataSkillEff != null) {
            dataSkillEff.paintTopEff_new(mGraphics2, this.cx1 + this.ji + this.getxs(), this.cy1 - this.jh - this.getys(), this.getFramePP(), this.cdir == 1 ? 0 : 2);
        }
    }

    private int getDyHorse() {
        DataSkillEff dataSkillEff;
        if (this.ID_HORSE > -1 && (dataSkillEff = Char.getPartEff(this.ID_HORSE, true)) != null && dataSkillEff.d) {
            return dataSkillEff.p + dataSkillEff.m[this.getFrameHores()];
        }
        return !this.bo && !this.bn && !this.bq ? 0 : 12;
    }

    private void paintCharWithoutSkill(mGraphics mGraphics2) {
        try {
            block330: {
                DataSkillEff dataSkillEff;
                DataSkillEff dataSkillEff2;
                DataSkillEff dataSkillEff3;
                DataSkillEff dataSkillEff4;
                DataSkillEff dataSkillEff5;
                block338: {
                    int[] nArray;
                    Part part;
                    Part part2;
                    Part part3;
                    Part part4;
                    DataSkillEff dataSkillEff6;
                    DataSkillEff dataSkillEff7;
                    DataSkillEff dataSkillEff8;
                    DataSkillEff dataSkillEff9;
                    DataSkillEff dataSkillEff10;
                    block332: {
                        int[] nArray2;
                        int n;
                        int n2;
                        block351: {
                            int n3;
                            block352: {
                                block350: {
                                    block346: {
                                        block348: {
                                            int n4;
                                            block349: {
                                                block347: {
                                                    block342: {
                                                        block344: {
                                                            int n5;
                                                            block345: {
                                                                block343: {
                                                                    block333: {
                                                                        int[] nArray3;
                                                                        block340: {
                                                                            int n6;
                                                                            block341: {
                                                                                block339: {
                                                                                    block334: {
                                                                                        block336: {
                                                                                            int n7;
                                                                                            block337: {
                                                                                                block335: {
                                                                                                    DataSkillEff dataSkillEff11;
                                                                                                    block331: {
                                                                                                        block329: {
                                                                                                            dataSkillEff5 = Char.getPartEff(this.ID_WEA_PONE, false);
                                                                                                            if (dataSkillEff5 != null && GameCanvas.w % 3 == 0) {
                                                                                                                int n8 = dataSkillEff5.b.size() / 30;
                                                                                                                if (n8 == 0) {
                                                                                                                    n8 = 1;
                                                                                                                }
                                                                                                                this.ie = (byte)((this.ie + 1) % n8);
                                                                                                            }
                                                                                                            if ((dataSkillEff11 = Char.getPartEff(this.ID_Bien_Hinh, false)) != null && GameCanvas.w % 6 == 0) {
                                                                                                                int n9 = dataSkillEff11.b.size() / 30;
                                                                                                                if (n9 == 0) {
                                                                                                                    n9 = 1;
                                                                                                                }
                                                                                                                this.ic = (byte)((this.ic + 1) % n9);
                                                                                                            }
                                                                                                            if ((dataSkillEff10 = Char.getPartEff(this.ID_MAT_NA, false)) != null && GameCanvas.w % 6 == 0) {
                                                                                                                int n10 = dataSkillEff10.b.size() / 30;
                                                                                                                if (n10 == 0) {
                                                                                                                    n10 = 1;
                                                                                                                }
                                                                                                                this.ia = (byte)((this.ia + 1) % n10);
                                                                                                            }
                                                                                                            dataSkillEff4 = Char.getPartEff(this.ff, false);
                                                                                                            dataSkillEff3 = Char.getPartEff(this.ID_RANK, false);
                                                                                                            dataSkillEff2 = Char.getPartEff(this.ID_NAME, false);
                                                                                                            dataSkillEff9 = Char.getPartEff(this.ID_LEG, false);
                                                                                                            if (dataSkillEff9 != null && GameCanvas.w % 6 == 0) {
                                                                                                                int n11 = dataSkillEff9.b.size() / 30;
                                                                                                                if (n11 == 0) {
                                                                                                                    n11 = 1;
                                                                                                                }
                                                                                                                this.ii = (byte)((this.ii + 1) % n11);
                                                                                                            }
                                                                                                            if ((dataSkillEff = Char.getPartEff(this.ID_HORSE, true)) != null && dataSkillEff.d && GameCanvas.w % 10 == 0) {
                                                                                                                int n12 = dataSkillEff.b.size() / dataSkillEff.c.length;
                                                                                                                if (n12 == 0) {
                                                                                                                    n12 = 1;
                                                                                                                }
                                                                                                                this.iv = (byte)((this.iv + 1) % n12);
                                                                                                            }
                                                                                                            if ((dataSkillEff8 = Char.getPartEff(this.ID_Body, false)) != null && GameCanvas.w % 6 == 0) {
                                                                                                                int n13 = dataSkillEff8.b.size() / 30;
                                                                                                                if (n13 == 0) {
                                                                                                                    n13 = 1;
                                                                                                                }
                                                                                                                this.ik = (byte)((this.ik + 1) % n13);
                                                                                                            }
                                                                                                            if ((dataSkillEff7 = Char.getPartEff(this.ID_HAIR, false)) != null && GameCanvas.w % 6 == 0) {
                                                                                                                int n14 = dataSkillEff7.b.size() / 30;
                                                                                                                if (n14 == 0) {
                                                                                                                    n14 = 1;
                                                                                                                }
                                                                                                                this.im = (byte)((this.im + 1) % n14);
                                                                                                            }
                                                                                                            if ((dataSkillEff6 = Char.getPartEff(this.ID_PP, false)) != null && GameCanvas.w % 6 == 0) {
                                                                                                                int n15 = dataSkillEff6.b.size() / 30;
                                                                                                                if (n15 == 0) {
                                                                                                                    n15 = 1;
                                                                                                                }
                                                                                                                this.it = (byte)((this.it + 1) % n15);
                                                                                                            }
                                                                                                            Object var13_22 = null;
                                                                                                            part4 = GameScr.ac[this.head];
                                                                                                            part3 = GameScr.ac[this.leg];
                                                                                                            part2 = GameScr.ac[this.body];
                                                                                                            part = GameScr.ac[this.weapon];
                                                                                                            if (dataSkillEff5 != null) {
                                                                                                                part = null;
                                                                                                            }
                                                                                                            if (this.arrItemBody != null && this.arrItemBody[11] != null) {
                                                                                                                part4 = GameScr.ac[this.arrItemBody[11].template.part];
                                                                                                                this.head = this.arrItemBody[11].template.part;
                                                                                                            }
                                                                                                            if (part4.a != null && part4.a.length >= 8) {
                                                                                                                for (n2 = 0; n2 < part4.a.length; ++n2) {
                                                                                                                    if (part4.a[n2] != null && SmallImage.isExitsImage(part4.a[n2].a)) continue;
                                                                                                                    part4 = Char.getDefaultHead(this.cgender);
                                                                                                                    break;
                                                                                                                }
                                                                                                            } else {
                                                                                                                part4 = Char.getDefaultHead(this.cgender);
                                                                                                            }
                                                                                                            int[] nArray4 = nArray = part4.a[Char.ea[this.bm][0][0]].a <= 4 ? null : this.getClassCoat();
                                                                                                            if (((this.statusMe == 1 || this.statusMe == 6) && GameCanvas.w % 10 == 0 || (this.statusMe == 2 || this.statusMe == 10) && GameCanvas.w % 2 == 0 || (this.statusMe == 4 || this.statusMe == 3) && GameCanvas.w % 3 == 0) && nArray != null) {
                                                                                                                ++this.dg;
                                                                                                                if (this.dg > nArray.length - 1) {
                                                                                                                    this.dg = 0;
                                                                                                                }
                                                                                                            }
                                                                                                            if (this.statusMe != 14) break block329;
                                                                                                            if (this.isHaveNewMount()) {
                                                                                                                this.paintBehindNewMount(mGraphics2);
                                                                                                            } else if (this.isHaveMoto()) {
                                                                                                                if (this.arrItemMounts[4].template.id == 485) {
                                                                                                                    if (this.arrItemMounts[4].sys < 2) {
                                                                                                                        SmallImage.drawSmallImage(mGraphics2, 1800, this.fo, this.fp, 2, 33);
                                                                                                                    } else {
                                                                                                                        SmallImage.drawSmallImage(mGraphics2, 2063, this.fo, this.fp, 2, 33);
                                                                                                                    }
                                                                                                                } else if (this.arrItemMounts[4].template.id == 524) {
                                                                                                                    if (this.arrItemMounts[4].sys < 2) {
                                                                                                                        SmallImage.drawSmallImage(mGraphics2, 2064, this.fo, this.fp, 2, 33);
                                                                                                                    } else {
                                                                                                                        SmallImage.drawSmallImage(mGraphics2, 2068, this.fo, this.fp, 2, 33);
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                            SmallImage.drawSmallImage(mGraphics2, 1040, this.cx1, this.cy1, 0, 33);
                                                                                                            break block330;
                                                                                                        }
                                                                                                        if (!this.dh) break block331;
                                                                                                        if (this.bk) {
                                                                                                            if (GameCanvas.w % 50 != 48 && GameCanvas.w % 50 != 90) {
                                                                                                                SmallImage.drawSmallImage(mGraphics2, 1195, this.cx1, this.cy1 - 18, 0, 3);
                                                                                                            } else {
                                                                                                                SmallImage.drawSmallImage(mGraphics2, 1196, this.cx1, this.cy1 - 18, 0, 3);
                                                                                                            }
                                                                                                        }
                                                                                                        break block330;
                                                                                                    }
                                                                                                    if (dataSkillEff4 != null) {
                                                                                                        dataSkillEff4.paintBottomEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.ig, this.cdir == 1 ? 0 : 2);
                                                                                                    }
                                                                                                    if (dataSkillEff5 != null) {
                                                                                                        this.paintMatNaBot(mGraphics2, this.cx1, this.cy1, 2, dataSkillEff5);
                                                                                                    }
                                                                                                    if (dataSkillEff11 != null) {
                                                                                                        dataSkillEff11.paintBottomEff_new(mGraphics2, this.cx1, this.cy1, this.getFrameBienHinh(), this.cdir == 1 ? 0 : 2);
                                                                                                        dataSkillEff11.paintTopEff_new(mGraphics2, this.cx1, this.cy1, this.getFrameBienHinh(), this.cdir == 1 ? 0 : 2);
                                                                                                    }
                                                                                                    if (dataSkillEff != null) {
                                                                                                        dataSkillEff.paintBottomEff_new(mGraphics2, this.cx1, this.cy1, this.getFrameHores(), this.cdir == 1 ? 2 : 0);
                                                                                                    }
                                                                                                    if (dataSkillEff3 != null) {
                                                                                                        dataSkillEff3.paintBottomEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.hy, this.cdir == 1 ? 0 : 2);
                                                                                                    }
                                                                                                    if (dataSkillEff2 != null) {
                                                                                                        dataSkillEff2.paintBottomEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.hw, 0);
                                                                                                    }
                                                                                                    this.paintPP_Bot(mGraphics2);
                                                                                                    if (!this.bn) break block332;
                                                                                                    n2 = 0;
                                                                                                    boolean bl = false;
                                                                                                    n = 0;
                                                                                                    boolean bl2 = false;
                                                                                                    nArray3 = this.geteffOngbo();
                                                                                                    if (nArray3 != null) {
                                                                                                        ++this.fz;
                                                                                                        if (this.fz >= nArray3.length) {
                                                                                                            this.fz = 0;
                                                                                                        }
                                                                                                    }
                                                                                                    if (this.arrItemMounts[4].template.id != 485) break block333;
                                                                                                    if (this.arrItemMounts[4].sys >= 2) break block334;
                                                                                                    if (this.statusMe == 1 || this.statusMe == 6) break block335;
                                                                                                    if (this.statusMe != 2 && this.statusMe != 10) break block336;
                                                                                                    n7 = GameCanvas.w % 6 > 3 ? 1 : 0;
                                                                                                    break block337;
                                                                                                }
                                                                                                int n16 = n2 = GameCanvas.w % 20 > 12 ? 1 : 0;
                                                                                                if (dataSkillEff6 == null && dataSkillEff8 == null && dataSkillEff7 == null && dataSkillEff5 == null && dataSkillEff10 == null || this.bm > 1) break block336;
                                                                                                n7 = this.bm;
                                                                                            }
                                                                                            n2 = n7;
                                                                                        }
                                                                                        if (this.statusMe == 3) {
                                                                                            n = -5 * this.cdir;
                                                                                        }
                                                                                        if (this.cdir == 1) {
                                                                                            if (this.statusMe == 3) {
                                                                                                SmallImage.drawSmallImage(mGraphics2, 1711, this.cx1, this.cy1 + 2, 0, 33);
                                                                                            } else {
                                                                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 1709 : 1710, this.cx1, this.cy1, 0, 33);
                                                                                            }
                                                                                            if (dataSkillEff7 != null) {
                                                                                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                            } else {
                                                                                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 0, 17);
                                                                                            }
                                                                                            if (dataSkillEff8 != null) {
                                                                                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                            } else {
                                                                                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 0, 33);
                                                                                            }
                                                                                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                        } else {
                                                                                            if (this.statusMe == 3) {
                                                                                                SmallImage.drawSmallImage(mGraphics2, 1711, this.cx1, this.cy1 + 2, 2, 33);
                                                                                            } else {
                                                                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 1709 : 1710, this.cx1, this.cy1, 2, 33);
                                                                                            }
                                                                                            if (dataSkillEff7 != null) {
                                                                                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                            } else {
                                                                                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 2, 17);
                                                                                            }
                                                                                            if (dataSkillEff8 != null) {
                                                                                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                            } else {
                                                                                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 2, 33);
                                                                                            }
                                                                                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                        }
                                                                                        break block338;
                                                                                    }
                                                                                    if (this.statusMe == 1 || this.statusMe == 6) break block339;
                                                                                    if (this.statusMe != 2 && this.statusMe != 10) break block340;
                                                                                    n6 = GameCanvas.w % 6 > 3 ? 1 : 0;
                                                                                    break block341;
                                                                                }
                                                                                int n17 = n2 = GameCanvas.w % 20 > 12 ? 1 : 0;
                                                                                if (dataSkillEff6 == null && dataSkillEff8 == null && dataSkillEff7 == null && dataSkillEff5 == null && dataSkillEff10 == null || this.bm > 1) break block340;
                                                                                n6 = this.bm;
                                                                            }
                                                                            n2 = n6;
                                                                        }
                                                                        if (this.statusMe == 3) {
                                                                            n = -5 * this.cdir;
                                                                        }
                                                                        if (this.cdir == 1) {
                                                                            if (this.statusMe == 3) {
                                                                                SmallImage.drawSmallImage(mGraphics2, 2057, this.cx1, this.cy1 + 2, 0, 33);
                                                                            } else if (!this.fw) {
                                                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2056 : 2055, this.cx1, this.cy1, 0, 33);
                                                                            } else {
                                                                                SmallImage.drawSmallImage(mGraphics2, 2057, this.cx1, this.cy1, 0, 33);
                                                                            }
                                                                            if (this.statusMe == 2 && nArray3 != null) {
                                                                                SmallImage.drawSmallImage(mGraphics2, nArray3[this.fz], this.cx1 - 25, this.cy1 - 2, 0, 33);
                                                                            }
                                                                            if (!this.fw) {
                                                                                if (dataSkillEff7 != null) {
                                                                                    this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                } else {
                                                                                    SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 0, 17);
                                                                                }
                                                                                if (dataSkillEff8 != null) {
                                                                                    this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                } else {
                                                                                    SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 0, 33);
                                                                                }
                                                                                this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                            } else {
                                                                                if (dataSkillEff7 != null) {
                                                                                    this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                } else {
                                                                                    SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir - 3, this.cy1 - 1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 0, 17);
                                                                                }
                                                                                if (dataSkillEff8 != null) {
                                                                                    this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                                } else {
                                                                                    SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 - 3 + this.hp * this.cdir, this.cy1 - 1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 0, 33);
                                                                                }
                                                                                this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                            }
                                                                        } else {
                                                                            if (this.statusMe == 3) {
                                                                                SmallImage.drawSmallImage(mGraphics2, 2057, this.cx1, this.cy1 + 2, 2, 33);
                                                                            } else if (!this.fw) {
                                                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2056 : 2055, this.cx1, this.cy1, 2, 33);
                                                                            } else {
                                                                                SmallImage.drawSmallImage(mGraphics2, 2057, this.cx1, this.cy1, 2, 33);
                                                                            }
                                                                            if (this.statusMe == 2 && nArray3 != null) {
                                                                                SmallImage.drawSmallImage(mGraphics2, nArray3[this.fz], this.cx1 + 25, this.cy1 - 2, 2, 33);
                                                                            }
                                                                            if (dataSkillEff7 != null) {
                                                                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                            } else {
                                                                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 2, 17);
                                                                            }
                                                                            if (dataSkillEff8 != null) {
                                                                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                            } else {
                                                                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 2, 33);
                                                                            }
                                                                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                                        }
                                                                        break block338;
                                                                    }
                                                                    if (this.arrItemMounts[4].template.id != 524) break block338;
                                                                    if (this.arrItemMounts[4].sys >= 2) break block342;
                                                                    if (this.statusMe == 1 || this.statusMe == 6) break block343;
                                                                    if (this.statusMe != 2 && this.statusMe != 10) break block344;
                                                                    n5 = GameCanvas.w % 6 > 3 ? 1 : 0;
                                                                    break block345;
                                                                }
                                                                int n18 = n2 = GameCanvas.w % 20 > 12 ? 1 : 0;
                                                                if (dataSkillEff6 == null && dataSkillEff8 == null && dataSkillEff7 == null && dataSkillEff5 == null && dataSkillEff10 == null || this.bm > 1) break block344;
                                                                n5 = this.bm;
                                                            }
                                                            n2 = n5;
                                                        }
                                                        if (this.statusMe == 3) {
                                                            n = -5 * this.cdir;
                                                        }
                                                        if (this.cdir == 1) {
                                                            if (this.statusMe == 3) {
                                                                SmallImage.drawSmallImage(mGraphics2, 2066, this.cx1, this.cy1 + 2, 0, 33);
                                                            } else {
                                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2064 : 2065, this.cx1, this.cy1, 0, 33);
                                                            }
                                                            if (dataSkillEff7 != null) {
                                                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                            } else {
                                                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 0, 17);
                                                            }
                                                            if (dataSkillEff8 != null) {
                                                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                            } else {
                                                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 0, 33);
                                                            }
                                                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                        } else {
                                                            if (this.statusMe == 3) {
                                                                SmallImage.drawSmallImage(mGraphics2, 2066, this.cx1, this.cy1 + 2, 2, 33);
                                                            } else {
                                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2064 : 2065, this.cx1, this.cy1, 2, 33);
                                                            }
                                                            if (dataSkillEff7 != null) {
                                                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                            } else {
                                                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 2, 17);
                                                            }
                                                            if (dataSkillEff8 != null) {
                                                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                            } else {
                                                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 2, 33);
                                                            }
                                                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                                        }
                                                        break block338;
                                                    }
                                                    if (this.arrItemMounts[4].sys < 2 || this.arrItemMounts[4].sys >= 4) break block346;
                                                    int[] nArray5 = this.getEffmoto();
                                                    if (nArray5 != null) {
                                                        ++this.fz;
                                                        if (this.fz >= nArray5.length) {
                                                            this.fz = 0;
                                                        }
                                                    }
                                                    if (this.statusMe == 1 || this.statusMe == 6) break block347;
                                                    if (this.statusMe != 2 && this.statusMe != 10) break block348;
                                                    n4 = GameCanvas.w % 6 > 3 ? 1 : 0;
                                                    break block349;
                                                }
                                                int n19 = n2 = GameCanvas.w % 20 > 12 ? 1 : 0;
                                                if (dataSkillEff6 == null && dataSkillEff8 == null && dataSkillEff7 == null && dataSkillEff5 == null && dataSkillEff10 == null || this.bm > 1) break block348;
                                                n4 = this.bm;
                                            }
                                            n2 = n4;
                                        }
                                        if (this.statusMe == 3) {
                                            n = -5 * this.cdir;
                                        }
                                        if (this.cdir == 1) {
                                            if (this.statusMe == 3) {
                                                SmallImage.drawSmallImage(mGraphics2, 2070, this.cx1, this.cy1 + 2, 0, 33);
                                            } else if (this.statusMe == 4) {
                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 0, 33);
                                            } else if (this.statusMe != 2 && this.statusMe != 10) {
                                                if (this.statusMe == 1 || this.statusMe == 6) {
                                                    SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 0, 33);
                                                }
                                            } else {
                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 0, 33);
                                            }
                                            if (dataSkillEff7 != null) {
                                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                            } else {
                                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 0, 17);
                                            }
                                            if (dataSkillEff8 != null) {
                                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                            } else {
                                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 0, 33);
                                            }
                                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                        } else {
                                            if (this.statusMe == 3) {
                                                SmallImage.drawSmallImage(mGraphics2, 2070, this.cx1, this.cy1 + 2, 2, 33);
                                            }
                                            if (this.statusMe == 4) {
                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 2, 33);
                                            } else if (this.statusMe != 2 && this.statusMe != 10) {
                                                if (this.statusMe == 1 || this.statusMe == 6) {
                                                    SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 2, 33);
                                                }
                                            } else {
                                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 2, 33);
                                            }
                                            if (dataSkillEff7 != null) {
                                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                            } else {
                                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 2, 17);
                                            }
                                            if (dataSkillEff8 != null) {
                                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                            } else {
                                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 2, 33);
                                            }
                                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                                        }
                                        break block338;
                                    }
                                    nArray2 = this.getEffmoto();
                                    if (nArray2 != null) {
                                        ++this.fz;
                                        if (this.fz >= nArray2.length) {
                                            this.fz = 0;
                                        }
                                    }
                                    if (this.statusMe == 1 || this.statusMe == 6) break block350;
                                    if (this.statusMe != 2 && this.statusMe != 10) break block351;
                                    n3 = GameCanvas.w % 6 > 3 ? 1 : 0;
                                    break block352;
                                }
                                int n20 = n2 = GameCanvas.w % 20 > 12 ? 1 : 0;
                                if (dataSkillEff6 == null && dataSkillEff8 == null && dataSkillEff7 == null && dataSkillEff5 == null && dataSkillEff10 == null || this.bm > 1) break block351;
                                n3 = this.bm;
                            }
                            n2 = n3;
                        }
                        if (this.statusMe == 3) {
                            n = -5 * this.cdir;
                        }
                        if (this.cdir == 1) {
                            if (this.statusMe == 3) {
                                SmallImage.drawSmallImage(mGraphics2, 2070, this.cx1, this.cy1 + 2, 0, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 13, this.cy1 - 17, 0, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 24, this.cy1 + 2, 0, 33);
                            } else if (this.statusMe == 4) {
                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 0, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 15, this.cy1, 0, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 27, this.cy1, 0, 33);
                            } else if (this.statusMe != 2 && this.statusMe != 10) {
                                if (this.statusMe == 1 || this.statusMe == 6) {
                                    SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 0, 33);
                                    SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 15, this.cy1, 0, 33);
                                    SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 27, this.cy1, 0, 33);
                                }
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 0, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 15, this.cy1, 0, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 27, this.cy1, 0, 33);
                            }
                            if (dataSkillEff7 != null) {
                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 0, 17);
                            }
                            if (dataSkillEff8 != null) {
                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 0, 33);
                            }
                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                        } else {
                            if (this.statusMe == 3) {
                                SmallImage.drawSmallImage(mGraphics2, 2070, this.cx1, this.cy1 + 2, 2, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 12, this.cy1 - 17, 2, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 25, this.cy1 + 3, 2, 33);
                            }
                            if (this.statusMe == 4) {
                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 2, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 15, this.cy1, 2, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 27, this.cy1, 2, 33);
                            } else if (this.statusMe != 2 && this.statusMe != 10) {
                                if (this.statusMe == 1 || this.statusMe == 6) {
                                    SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 2, 33);
                                    SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 15, this.cy1, 2, 33);
                                    SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 27, this.cy1, 2, 33);
                                }
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, n2 == 0 ? 2068 : 2069, this.cx1, this.cy1, 2, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 - 15, this.cy1, 2, 33);
                                SmallImage.drawSmallImage(mGraphics2, nArray2[this.fz], this.cx1 + 27, this.cy1, 2, 33);
                            }
                            if (dataSkillEff7 != null) {
                                this.paintHair(mGraphics2, this.cx1, this.cy1 - 8, 2);
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + n + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 + n2 + this.ho, 2, 17);
                            }
                            if (dataSkillEff8 != null) {
                                this.paintBody(mGraphics2, this.cx1, this.cy1 - 8, 2);
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 8 + n2 + this.hq, 2, 33);
                            }
                            this.paintMatna(mGraphics2, this.cx1, this.cy1 - 8, 2);
                        }
                        break block338;
                    }
                    if (this.bo) {
                        int[] nArray6 = this.getEffwolf();
                        if (nArray6 != null) {
                            ++this.ga;
                            if (this.ga >= nArray6.length) {
                                this.ga = 0;
                            }
                        }
                        if (this.statusMe != 1 && this.statusMe != 6) {
                            if (this.statusMe == 2 || this.statusMe == 10) {
                                if (GameCanvas.w % 12 <= 3) {
                                    this.hr = 0;
                                } else if (GameCanvas.w % 12 <= 6) {
                                    this.hr = 1;
                                    this.hs = 2;
                                } else if (GameCanvas.w % 12 <= 9) {
                                    this.hr = 2;
                                    this.hs = 4;
                                } else {
                                    this.hr = 3;
                                    this.hs = 2;
                                }
                            }
                        } else {
                            int n = this.hr = GameCanvas.w % 20 > 12 ? 1 : 0;
                            if ((dataSkillEff6 != null || dataSkillEff8 != null || dataSkillEff7 != null || dataSkillEff5 != null || dataSkillEff10 != null) && this.bm <= 1) {
                                this.hr = this.bm;
                            }
                            this.hs = -this.hr;
                        }
                        int[] nArray7 = new int[]{2050, 2053, 2049, 2052};
                        int[] nArray8 = new int[]{2075, 2078, 2074, 2079};
                        nArray = new int[]{this.cy1 - 22, this.cy1 - 23, this.cy1 - 22, this.cy1 - 23};
                        int[] nArray9 = new int[]{this.cy1 - 22, this.cy1 - 23, this.cy1 - 22, this.cy1 - 22};
                        this.ht = this.statusMe == 3 ? -5 * this.cdir : -3 * this.cdir;
                        if (this.arrItemMounts[4].template.id == 523) {
                            if (this.cdir == 1) {
                                if (part != null) {
                                    SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 + ea[this.bm][3][1] + part.a[Char.ea[this.bm][3][0]].b, this.cy1 - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c - 10, 0, 0);
                                }
                                if (this.statusMe == 3) {
                                    SmallImage.drawSmallImage(mGraphics2, 2051, this.cx1, this.cy1, 0, 33);
                                } else if (this.statusMe == 4) {
                                    SmallImage.drawSmallImage(mGraphics2, 2052, this.cx1, this.cy1, 0, 33);
                                } else if (this.statusMe != 1 && this.statusMe != 6) {
                                    if (this.statusMe == 2 || this.statusMe == 10) {
                                        SmallImage.drawSmallImage(mGraphics2, nArray7[this.hr], this.cx1, this.cy1 - this.hs, 0, 33);
                                    }
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.hr == 0 ? 2047 : 2048, this.cx1, this.cy1, 0, 33);
                                }
                                int n = 2;
                                if (this.cdir == 1) {
                                    n = -2;
                                }
                                if (dataSkillEff7 != null) {
                                    this.paintHair(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + this.ht + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 - this.hs + this.ho, 0, 17);
                                }
                                if (dataSkillEff8 != null) {
                                    this.paintBody(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.ht + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 9 - this.hs + this.hq, 0, 33);
                                }
                                this.paintMatna(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                            } else {
                                if (part != null) {
                                    SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 - ea[this.bm][3][1] - part.a[Char.ea[this.bm][3][0]].b, this.cy1 - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c - 10, 2, 24);
                                }
                                if (this.statusMe == 3) {
                                    SmallImage.drawSmallImage(mGraphics2, 2051, this.cx1, this.cy1, 2, 33);
                                } else if (this.statusMe == 4) {
                                    SmallImage.drawSmallImage(mGraphics2, 2052, this.cx1, this.cy1, 2, 33);
                                } else if (this.statusMe != 1 && this.statusMe != 6) {
                                    if (this.statusMe == 2 || this.statusMe == 10) {
                                        SmallImage.drawSmallImage(mGraphics2, nArray7[this.hr], this.cx1, this.cy1 - this.hs, 2, 33);
                                    }
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.hr == 0 ? 2047 : 2048, this.cx1, this.cy1, 2, 33);
                                }
                                int n = 2;
                                if (this.cdir == 1) {
                                    n = -2;
                                }
                                if (dataSkillEff7 != null) {
                                    this.paintHair(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + this.ht + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 - this.hs + this.ho, 2, 17);
                                }
                                if (dataSkillEff8 != null) {
                                    this.paintBody(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.ht + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 9 - this.hs + this.hq, 2, 33);
                                }
                                this.paintMatna(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                            }
                        } else if (this.arrItemMounts[4].template.id == 443) {
                            if (this.arrItemMounts[4].sys >= 3) {
                                if (this.cdir == 1) {
                                    if (part != null) {
                                        SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 + ea[this.bm][3][1] + part.a[Char.ea[this.bm][3][0]].b, this.cy1 - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c - 10, 0, 0);
                                    }
                                    if (this.statusMe == 3) {
                                        SmallImage.drawSmallImage(mGraphics2, 2077, this.cx1, this.cy1, 0, 33);
                                        mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 + 21, this.cy1 - 30, 0);
                                    } else if (this.statusMe == 4) {
                                        SmallImage.drawSmallImage(mGraphics2, 2076, this.cx1, this.cy1, 0, 33);
                                        mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 + 21, this.cy1 - 19, 0);
                                    } else if (this.statusMe != 1 && this.statusMe != 6) {
                                        if (this.statusMe == 2 || this.statusMe == 10) {
                                            SmallImage.drawSmallImage(mGraphics2, nArray8[this.hr], this.cx1, this.cy1 - this.hs, 0, 33);
                                            mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 + 21, nArray[this.hr], 0);
                                        }
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, this.hr == 0 ? 2073 : 2072, this.cx1, this.cy1, 0, 33);
                                        mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 + 21, this.cy1 - 19, 0);
                                    }
                                    int n = 2;
                                    if (this.cdir == 1) {
                                        n = -2;
                                    }
                                    if (dataSkillEff7 != null) {
                                        this.paintHair(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + this.ht + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 - this.hs + this.ho, 0, 17);
                                    }
                                    if (dataSkillEff8 != null) {
                                        this.paintBody(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.ht + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 9 - this.hs + this.hq, 0, 33);
                                    }
                                    this.paintMatna(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                } else {
                                    if (part != null) {
                                        SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 - ea[this.bm][3][1] - part.a[Char.ea[this.bm][3][0]].b, this.cy1 - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c - 10, 2, 24);
                                    }
                                    if (this.statusMe == 3) {
                                        SmallImage.drawSmallImage(mGraphics2, 2077, this.cx1, this.cy1, 2, 33);
                                        mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 - 23, this.cy1 - 30, 0);
                                    } else if (this.statusMe == 4) {
                                        SmallImage.drawSmallImage(mGraphics2, 2076, this.cx1, this.cy1, 2, 33);
                                        mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 - 24, this.cy1 - 20, 0);
                                    } else if (this.statusMe != 1 && this.statusMe != 6) {
                                        if (this.statusMe == 2 || this.statusMe == 10) {
                                            SmallImage.drawSmallImage(mGraphics2, nArray8[this.hr], this.cx1, this.cy1 - this.hs, 2, 33);
                                            mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 - 24, nArray9[this.hr], 0);
                                        }
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, this.hr == 0 ? 2073 : 2072, this.cx1, this.cy1, 2, 33);
                                        mGraphics2.drawRegion(GameScr.ec, 0, this.fm * 3, 3, 3, 0, this.cx1 - 24, this.cy1 - 20, 0);
                                    }
                                    int n = 2;
                                    if (this.cdir == 1) {
                                        n = -2;
                                    }
                                    if (dataSkillEff7 != null) {
                                        this.paintHair(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + this.ht + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 - this.hs + this.ho, 2, 17);
                                    }
                                    if (dataSkillEff8 != null) {
                                        this.paintBody(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.ht + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 9 - this.hs + this.hq, 2, 33);
                                    }
                                    this.paintMatna(mGraphics2, this.cx1 + n, this.cy1 - 15, 2);
                                }
                            } else if (this.cdir == 1) {
                                if (part != null) {
                                    SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 + ea[this.bm][3][1] + part.a[Char.ea[this.bm][3][0]].b, this.cy1 - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c - 10, 0, 0);
                                }
                                if (this.statusMe == 3) {
                                    SmallImage.drawSmallImage(mGraphics2, 1716, this.cx1, this.cy1, 0, 33);
                                } else if (this.statusMe == 4) {
                                    SmallImage.drawSmallImage(mGraphics2, 1717, this.cx1, this.cy1, 0, 33);
                                } else if (this.statusMe != 1 && this.statusMe != 6) {
                                    if (this.statusMe == 2 || this.statusMe == 10) {
                                        SmallImage.drawSmallImage(mGraphics2, this.hv[this.hr], this.cx1, this.cy1 - this.hs, 0, 33);
                                    }
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.hr == 0 ? 1712 : 1713, this.cx1, this.cy1, 0, 33);
                                }
                                int n = 2;
                                if (this.cdir == 1) {
                                    n = -2;
                                }
                                if (dataSkillEff7 != null) {
                                    this.paintHair(mGraphics2, this.cx1 + n, this.cy1 - 14, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + this.ht + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 - this.hs + this.ho, 0, 17);
                                }
                                if (dataSkillEff8 != null) {
                                    this.paintBody(mGraphics2, this.cx1 + n, this.cy1 - 14, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.ht + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 9 - this.hs + this.hq, 0, 33);
                                }
                                this.paintMatna(mGraphics2, this.cx1 + n, this.cy1 - 14, 2);
                            } else {
                                if (part != null) {
                                    SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 - ea[this.bm][3][1] - part.a[Char.ea[this.bm][3][0]].b, this.cy1 - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c - 10, 2, 24);
                                }
                                if (this.statusMe == 3) {
                                    SmallImage.drawSmallImage(mGraphics2, 1716, this.cx1, this.cy1, 2, 33);
                                } else if (this.statusMe == 4) {
                                    SmallImage.drawSmallImage(mGraphics2, 1717, this.cx1, this.cy1, 2, 33);
                                } else if (this.statusMe != 1 && this.statusMe != 6) {
                                    if (this.statusMe == 2 || this.statusMe == 10) {
                                        SmallImage.drawSmallImage(mGraphics2, this.hv[this.hr], this.cx1, this.cy1 - this.hs, 2, 33);
                                    }
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.hr == 0 ? 1712 : 1713, this.cx1, this.cy1, 2, 33);
                                }
                                int n = 2;
                                if (this.cdir == 1) {
                                    n = -2;
                                }
                                if (dataSkillEff7 != null) {
                                    this.paintHair(mGraphics2, this.cx1 - n, this.cy1 - 14, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + this.ht + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part4.a[Char.ea[0][0][0]].c - 12 - this.hs + this.ho, 2, 17);
                                }
                                if (dataSkillEff8 != null) {
                                    this.paintBody(mGraphics2, this.cx1 + n, this.cy1 - 14, 2);
                                } else {
                                    SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.ht + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 9 - this.hs + this.hq, 2, 33);
                                }
                                this.paintMatna(mGraphics2, this.cx1 + n, this.cy1 - 14, 2);
                            }
                        }
                    } else {
                        int n = 2;
                        int n21 = 24;
                        if (this.cdir == 1) {
                            n = 0;
                            n21 = 0;
                        }
                        if (this.bq) {
                            this.paintCharPart(mGraphics2, part, part4, nArray);
                            if (dataSkillEff4 != null) {
                                dataSkillEff4.paintTopEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.ig, this.cdir == 1 ? 0 : 2);
                            }
                            this.paintPP_Top(mGraphics2);
                            if (dataSkillEff2 != null) {
                                dataSkillEff2.paintTopEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.hw, 0);
                            }
                            if (dataSkillEff3 != null) {
                                dataSkillEff3.paintTopEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.hy, this.cdir == 1 ? 0 : 2);
                            }
                            if (dataSkillEff5 != null) {
                                this.paintMatNaTop(mGraphics2, this.cx1, this.cy1, 2, dataSkillEff5);
                            }
                            return;
                        }
                        if (this.bp) {
                            if (this.isHaveNewMount()) {
                                this.paintBehindNewMount(mGraphics2);
                            } else if (!this.bn && !this.bo) {
                                if (this.arrItemMounts[4].template.id == 485) {
                                    if (this.arrItemMounts[4].sys <= 1) {
                                        SmallImage.drawSmallImage(mGraphics2, 1800, this.fo, this.fp, 2, 33);
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, 2063, this.fo, this.fp, 2, 33);
                                    }
                                } else if (this.arrItemMounts[4].template.id == 524) {
                                    if (this.arrItemMounts[4].sys <= 1) {
                                        SmallImage.drawSmallImage(mGraphics2, 2067, this.fo, this.fp, 2, 33);
                                    } else {
                                        SmallImage.drawSmallImage(mGraphics2, 2071, this.fo, this.fp, 2, 33);
                                    }
                                }
                            }
                        }
                        if (nArray != null && dataSkillEff6 == null) {
                            SmallImage.drawSmallImage(mGraphics2, nArray[this.dg], this.cx1 + this.ji - 7 * this.cdir, this.cy1 - this.jh - 18, n, 17);
                        }
                        if (part != null) {
                            SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 + this.ji + (ea[this.bm][3][1] + part.a[Char.ea[this.bm][3][0]].b) * this.cdir, this.cy1 - this.jh - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c, n, n21);
                        }
                        if (dataSkillEff == null) {
                            if (dataSkillEff9 != null) {
                                dataSkillEff9.paintBottomEff_new(mGraphics2, this.cx1, this.cy1, this.getFrameLeg(), this.cdir == 1 ? 0 : 2);
                                dataSkillEff9.paintTopEff_new(mGraphics2, this.cx1, this.cy1, this.getFrameLeg(), this.cdir == 1 ? 0 : 2);
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, part3.a[Char.ea[this.bm][1][0]].a, this.cx1 + (ea[this.bm][1][1] + part3.a[Char.ea[this.bm][1][0]].b) * this.cdir, this.cy1 - ea[this.bm][1][2] + part3.a[Char.ea[this.bm][1][0]].c, n, n21);
                            }
                        }
                        if (this.statusMe != 2) {
                            this.paintClanEffect(mGraphics2, this.cx1 + 7 * this.cdir, this.cy1 - 2 - this.getDyHorse());
                        }
                        if (this.statusMe != 1 && this.statusMe != 6) {
                            if (dataSkillEff7 != null) {
                                dataSkillEff7.paintBottomEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameHair(), this.cdir == 1 ? 0 : 2);
                                dataSkillEff7.paintTopEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameHair(), this.cdir == 1 ? 0 : 2);
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, part4.a[Char.ea[this.bm][0][0]].a, this.cx1 + this.ji + (ea[this.bm][0][1] + part4.a[Char.ea[this.bm][0][0]].b) * this.cdir, this.cy1 - this.jh - ea[this.bm][0][2] + part4.a[Char.ea[this.bm][0][0]].c, n, n21);
                            }
                        }
                        if (dataSkillEff8 != null) {
                            dataSkillEff8.paintBottomEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameBody(), this.cdir == 1 ? 0 : 2);
                            dataSkillEff8.paintTopEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameBody(), this.cdir == 1 ? 0 : 2);
                        } else {
                            SmallImage.drawSmallImage(mGraphics2, part2.a[Char.ea[this.bm][2][0]].a, this.cx1 + this.ji + (ea[this.bm][2][1] + part2.a[Char.ea[this.bm][2][0]].b) * this.cdir, this.cy1 - ea[this.bm][2][2] + part2.a[Char.ea[this.bm][2][0]].c - this.jh, n, n21);
                        }
                        if (this.statusMe == 1 || this.statusMe == 6) {
                            if (dataSkillEff7 != null) {
                                dataSkillEff7.paintBottomEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameHair(), this.cdir == 1 ? 0 : 2);
                                dataSkillEff7.paintTopEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameHair(), this.cdir == 1 ? 0 : 2);
                            } else {
                                SmallImage.drawSmallImage(mGraphics2, part4.a[Char.ea[this.bm][0][0]].a, this.cx1 + this.ji + (ea[this.bm][0][1] + part4.a[Char.ea[this.bm][0][0]].b) * this.cdir, this.cy1 - this.jh - ea[this.bm][0][2] + part4.a[Char.ea[this.bm][0][0]].c, n, n21);
                            }
                        }
                        if (dataSkillEff10 != null) {
                            dataSkillEff10.paintBottomEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameMatna(), this.cdir == 1 ? 0 : 2);
                            dataSkillEff10.paintTopEff_new(mGraphics2, this.cx1 + this.ji, this.cy1 - this.jh, this.getFrameMatna(), this.cdir == 1 ? 0 : 2);
                        }
                        if (this.statusMe == 2) {
                            this.paintClanEffectRun(mGraphics2, this.cx1 - 14 * this.cdir, this.cy1 - 2 - this.getDyHorse());
                            this.paintClanEffect2(mGraphics2, this.cx1 + 7 * this.cdir, this.cy1 - 2 - this.getDyHorse());
                        } else {
                            this.paintClanEffect(mGraphics2, this.cx1 - 7 * this.cdir, this.cy1 - 2 - this.getDyHorse());
                            this.paintClanEffect2(mGraphics2, this.cx1 + 11 * this.cdir, this.cy1 - 2 - this.getDyHorse());
                        }
                    }
                }
                if (dataSkillEff != null) {
                    dataSkillEff.paintTopEff_new(mGraphics2, this.cx1, this.cy1, this.getFrameHores(), this.cdir == 1 ? 2 : 0);
                }
                if (dataSkillEff4 != null) {
                    dataSkillEff4.paintTopEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.ig, this.cdir == 1 ? 0 : 2);
                }
                this.paintPP_Top(mGraphics2);
                if (dataSkillEff2 != null) {
                    dataSkillEff2.paintTopEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.hw, 0);
                }
                if (dataSkillEff3 != null) {
                    dataSkillEff3.paintTopEff_new(mGraphics2, this.cx1, this.cy1 - this.getDyHorse(), this.hy, this.cdir == 1 ? 0 : 2);
                }
                if (dataSkillEff5 != null) {
                    this.paintMatNaTop(mGraphics2, this.cx1, this.cy1, 2, dataSkillEff5);
                }
            }
            if (this.ej) {
                SmallImage.drawSmallImage(mGraphics2, 290, this.cx1, this.cy1, 0, 33);
                return;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private int getLegId() {
        CharPartInfo charPartInfo = (CharPartInfo)CharPartInfo.a.conskey(String.valueOf(this.leg));
        if (charPartInfo != null) {
            return charPartInfo.k;
        }
        switch (this.leg) {
            case 0: {
                return 26;
            }
            case 4: {
                return 58;
            }
            case 6: {
                return 86;
            }
            case 8: {
                return 114;
            }
            case 9: {
                return 123;
            }
            case 17: {
                return 353;
            }
            case 19: {
                return 379;
            }
            case 21: {
                return 405;
            }
            case 30: {
                return 484;
            }
            case 33: {
                return 518;
            }
            case 35: {
                return 544;
            }
            case 37: {
                return 571;
            }
            case 39: {
                return 810;
            }
            case 43: {
                return 982;
            }
            case 95: {
                return 1156;
            }
            case 142: {
                return 1360;
            }
            case 155: {
                return 1494;
            }
            case 157: {
                return 1519;
            }
        }
        return 26;
    }

    private int getBodyPaintId() {
        CharPartInfo charPartInfo;
        this.hp = 0;
        this.hq = 0;
        CharPartInfo charPartInfo2 = null;
        Part part = GameScr.ac[this.body];
        if (this.statusMe == 3) {
            CharPartInfo charPartInfo3;
            charPartInfo2 = (CharPartInfo)CharPartInfo.d.conskey(String.valueOf(this.body));
            if (charPartInfo2 != null && (charPartInfo3 = (CharPartInfo)charPartInfo2.g.conskey(String.valueOf(this.arrItemMounts[4].template.id))) != null) {
                this.hp = charPartInfo3.i;
                this.hq = charPartInfo3.j;
                return part != null ? (int)part.a[this.jj].a : charPartInfo2.k;
            }
            switch (this.body) {
                case 1: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -6;
                    }
                    return 13;
                }
                case 3: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -6;
                    }
                    return 45;
                }
                case 5: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -7;
                    }
                    return 73;
                }
                case 7: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -7;
                    }
                    return 101;
                }
                case 10: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -7;
                    }
                    return 137;
                }
                case 18: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -7;
                    }
                    return 365;
                }
                case 20: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -7;
                    }
                    return 391;
                }
                case 22: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -7;
                    }
                    return 417;
                }
                case 29: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 1;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 1;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -11;
                        this.hq = -6;
                    }
                    return 472;
                }
                case 32: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 1;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 1;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -11;
                        this.hq = -6;
                    }
                    return 506;
                }
                case 34: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 531;
                }
                case 36: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 559;
                }
                case 38: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 798;
                }
                case 42: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 3;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 970;
                }
                case 94: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -12;
                        this.hq = -7;
                    }
                    return 1142;
                }
                case 141: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 3;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 3;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -7;
                    }
                    return 1348;
                }
                case 154: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -8;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -15;
                        this.hq = -3;
                    }
                    return 1487;
                }
                case 156: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 1;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 1;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -4;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -10;
                        this.hq = -7;
                    }
                    return 1507;
                }
                case 157: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 1812;
                }
                case 173: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 1838;
                }
                case 180: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 1959;
                }
                case 183: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 4;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -7;
                    }
                    return 1987;
                }
                case 186: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -3;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -3;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -6;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -14;
                        this.hq = -5;
                    }
                    return 2117;
                }
                case 189: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -3;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -3;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -6;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -14;
                        this.hq = -5;
                    }
                    return 2144;
                }
                case 197: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -5;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -10;
                        this.hq = -6;
                    }
                    return 2342;
                }
                case 199: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -5;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -10;
                        this.hq = -6;
                    }
                    return 2373;
                }
                case 206: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -1;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -5;
                        this.hq = -4;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -10;
                        this.hq = -6;
                    }
                    return 2459;
                }
            }
            if (this.arrItemMounts[4].template.id == 443) {
                this.hp = 3;
                this.hq = -3;
            } else if (this.arrItemMounts[4].template.id == 523) {
                this.hp = 3;
                this.hq = -3;
            } else if (this.arrItemMounts[4].template.id == 485) {
                this.hp = 0;
                this.hq = -4;
            } else if (this.arrItemMounts[4].template.id == 524) {
                this.hp = -7;
                this.hq = -6;
            }
            return 13;
        }
        if (!this.fw) {
            CharPartInfo charPartInfo4;
            charPartInfo2 = (CharPartInfo)CharPartInfo.e.conskey(String.valueOf(this.body));
            if (charPartInfo2 != null && (charPartInfo4 = (CharPartInfo)charPartInfo2.g.conskey(String.valueOf(this.arrItemMounts[4].template.id))) != null) {
                this.hp = charPartInfo4.i;
                this.hq = charPartInfo4.j;
                return part != null ? (int)part.a[this.jj].a : charPartInfo2.k;
            }
            switch (this.body) {
                case 1: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 2;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 2;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -2;
                    }
                    return 9;
                }
                case 3: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -3;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -3;
                    }
                    return 41;
                }
                case 5: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 70;
                }
                case 7: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 97;
                }
                case 10: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 133;
                }
                case 18: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 369;
                }
                case 20: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 395;
                }
                case 22: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 421;
                }
                case 29: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 468;
                }
                case 32: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 502;
                }
                case 34: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -2;
                    }
                    return 540;
                }
                case 36: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -2;
                    }
                    return 555;
                }
                case 38: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -2;
                    }
                    return 794;
                }
                case 42: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -2;
                    }
                    return 966;
                }
                case 94: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -2;
                    }
                    return 1139;
                }
                case 141: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -2;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -2;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -7;
                        this.hq = -1;
                    }
                    return 1343;
                }
                case 154: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = 1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -3;
                        this.hq = -1;
                    }
                    return 1479;
                }
                case 156: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 3;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 3;
                        this.hq = -2;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = 0;
                        this.hq = 2;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -3;
                        this.hq = 0;
                    }
                    return 1502;
                }
                case 157: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 1808;
                }
                case 173: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 1834;
                }
                case 180: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 1955;
                }
                case 183: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -1;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -6;
                        this.hq = -2;
                    }
                    return 1983;
                }
                case 186: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -2;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -2;
                    }
                    return 2135;
                }
                case 189: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = 0;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -2;
                        this.hq = -1;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -8;
                        this.hq = -2;
                    }
                    return 2135;
                }
                case 197: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -4;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -1;
                    }
                    return 2337;
                }
                case 199: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -4;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -5;
                        this.hq = -1;
                    }
                    return 2363;
                }
                case 206: {
                    if (this.arrItemMounts[4].template.id == 443) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 523) {
                        this.hp = -3;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 485) {
                        this.hp = -4;
                        this.hq = 0;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hp = -9;
                        this.hq = -1;
                    }
                    return 2456;
                }
            }
            if (this.arrItemMounts[4].template.id == 443) {
                this.hp = 2;
                this.hq = -1;
            } else if (this.arrItemMounts[4].template.id == 523) {
                this.hp = 2;
                this.hq = -1;
            } else if (this.arrItemMounts[4].template.id == 485) {
                this.hp = 0;
                this.hq = 0;
            } else if (this.arrItemMounts[4].template.id == 524) {
                this.hp = -5;
                this.hq = -2;
            }
            return 9;
        }
        charPartInfo2 = (CharPartInfo)CharPartInfo.f.conskey(String.valueOf(this.body));
        if (charPartInfo2 != null && (charPartInfo = (CharPartInfo)charPartInfo2.g.conskey(String.valueOf(this.arrItemMounts[4].template.id))) != null) {
            this.hp = charPartInfo.i;
            this.hq = charPartInfo.j;
            return part != null ? (int)part.a[this.jj].a : charPartInfo2.k;
        }
        switch (this.body) {
            case 1: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 3;
                    this.hq = -3;
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 3;
                    this.hq = -3;
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -6;
                }
                return 13;
            }
            case 3: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -6;
                }
                return 45;
            }
            case 5: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -9;
                    this.hq = -7;
                }
                return 73;
            }
            case 7: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -9;
                    this.hq = -7;
                }
                return 101;
            }
            case 10: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -9;
                    this.hq = -7;
                }
                return 137;
            }
            case 18: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -9;
                    this.hq = -7;
                }
                return 365;
            }
            case 20: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -9;
                    this.hq = -7;
                }
                return 391;
            }
            case 22: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -9;
                    this.hq = -7;
                }
                return 417;
            }
            case 29: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 1;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 1;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -11;
                    this.hq = -6;
                }
                return 472;
            }
            case 32: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 1;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 1;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -11;
                    this.hq = -6;
                }
                return 506;
            }
            case 34: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 531;
            }
            case 36: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 559;
            }
            case 38: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 798;
            }
            case 42: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 3;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 970;
            }
            case 94: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 0;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 0;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -12;
                    this.hq = -7;
                }
                return 1142;
            }
            case 141: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 3;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 3;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -9;
                    this.hq = -7;
                }
                return 1348;
            }
            case 154: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = -3;
                    this.hq = 0;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = -3;
                    this.hq = 0;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -8;
                    this.hq = 0;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -15;
                    this.hq = -3;
                }
                return 1487;
            }
            case 156: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 1;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 1;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -4;
                    this.hq = -3;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -10;
                    this.hq = -7;
                }
                return 1507;
            }
            case 157: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 1812;
            }
            case 173: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 1838;
            }
            case 180: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 1959;
            }
            case 183: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = 4;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -8;
                    this.hq = -7;
                }
                return 1987;
            }
            case 186: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = -3;
                    this.hq = -2;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = -3;
                    this.hq = -2;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -6;
                    this.hq = -2;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -14;
                    this.hq = -5;
                }
                return 2117;
            }
            case 189: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = -3;
                    this.hq = -2;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = -3;
                    this.hq = -2;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -6;
                    this.hq = -2;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -14;
                    this.hq = -5;
                }
                return 2144;
            }
            case 197: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -5;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -10;
                    this.hq = -6;
                }
                return 2342;
            }
            case 199: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -5;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -10;
                    this.hq = -6;
                }
                return 2373;
            }
            case 206: {
                if (this.arrItemMounts[4].template.id == 443) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 523) {
                    this.hp = -1;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 485) {
                    this.hp = -5;
                    this.hq = -4;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hp = -10;
                    this.hq = -6;
                }
                return 2459;
            }
        }
        if (this.arrItemMounts[4].template.id == 443) {
            this.hp = 3;
            this.hq = -3;
        } else if (this.arrItemMounts[4].template.id == 523) {
            this.hp = 3;
            this.hq = -3;
        } else if (this.arrItemMounts[4].template.id == 485) {
            this.hp = 0;
            this.hq = -4;
        } else if (this.arrItemMounts[4].template.id == 524) {
            this.hp = -7;
            this.hq = -6;
        }
        return 13;
    }

    private int getHeadId() {
        CharPartInfo charPartInfo;
        this.ho = 0;
        this.hn = 0;
        Part part = GameScr.ac[this.head];
        CharPartInfo charPartInfo2 = null;
        if (this.statusMe == 3) {
            CharPartInfo charPartInfo3;
            charPartInfo2 = (CharPartInfo)CharPartInfo.a.conskey(String.valueOf(this.head));
            if (charPartInfo2 != null && (charPartInfo3 = (CharPartInfo)charPartInfo2.g.conskey(String.valueOf(this.arrItemMounts[4].template.id))) != null) {
                this.hn = charPartInfo3.i;
                this.ho = charPartInfo3.j;
                return part != null ? (int)part.a[this.jj].a : charPartInfo2.k;
            }
            switch (this.head) {
                case 2: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 33;
                }
                case 11: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 147;
                }
                case 23: {
                    this.hn = 1;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 427;
                }
                case 24: {
                    this.hn = 1;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 430;
                }
                case 25: {
                    this.hn = 3;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 433;
                }
                case 26: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 436;
                }
                case 27: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 439;
                }
                case 28: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 442;
                }
                case 112: {
                    this.hn = 1;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 148;
                }
                case 113: {
                    this.hn = -1;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 443;
                }
                case 124: {
                    this.hn = 1;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1235;
                }
                case 125: {
                    this.hn = -1;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1237;
                }
                case 126: {
                    this.hn = -1;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1255;
                }
                case 127: {
                    this.hn = -1;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1257;
                }
                case 137: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1309;
                }
                case 138: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1311;
                }
                case 139: {
                    this.hn = 2;
                    this.ho = -5;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1315;
                }
                case 140: {
                    this.hn = 3;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1313;
                }
                case 146: {
                    this.hn = 1;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1416;
                }
                case 147: {
                    this.hn = -2;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1418;
                }
                case 148: {
                    this.hn = 0;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1422;
                }
                case 149: {
                    this.hn = -2;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1424;
                }
                case 150: {
                    this.hn = 0;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1441;
                }
                case 151: {
                    this.hn = -2;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1439;
                }
                case 152: {
                    this.hn = 1;
                    this.ho = -4;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1447;
                }
                case 153: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1445;
                }
                case 158: {
                    this.hn = -2;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1585;
                }
                case 159: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1589;
                }
                case 160: {
                    this.hn = 2;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1587;
                }
                case 161: {
                    this.hn = 3;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1595;
                }
                case 162: {
                    this.hn = -5;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1597;
                }
                case 163: {
                    this.hn = -3;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1604;
                }
                case 179: {
                    this.hn = 3;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 1978;
                }
                case 182: {
                    this.hn = 3;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2006;
                }
                case 185: {
                    this.hn = -4;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2129;
                }
                case 188: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2156;
                }
                case 205: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2451;
                }
                case 210: {
                    this.hn = 0;
                    this.ho = -5;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2519;
                }
                case 211: {
                    this.hn = -1;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2521;
                }
                case 212: {
                    this.hn = -2;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2523;
                }
                case 213: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2525;
                }
                case 214: {
                    this.hn = 1;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            this.hn -= 2;
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 7;
                            --this.ho;
                        }
                    }
                    return 2526;
                }
            }
            this.hn = 2;
            this.ho = -5;
            if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                if (this.arrItemMounts[4].template.id == 485) {
                    this.hn -= 2;
                    ++this.ho;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hn -= 7;
                    --this.ho;
                }
            }
            return 33;
        }
        if (!this.fw) {
            CharPartInfo charPartInfo4;
            charPartInfo2 = (CharPartInfo)CharPartInfo.b.conskey(String.valueOf(this.head));
            if (charPartInfo2 != null && (charPartInfo4 = (CharPartInfo)charPartInfo2.g.conskey(String.valueOf(this.arrItemMounts[4].template.id))) != null) {
                this.hn = charPartInfo4.i;
                this.ho = charPartInfo4.j;
                return part != null ? (int)part.a[this.jj].a : charPartInfo2.k;
            }
            switch (this.head) {
                case 2: {
                    this.hn = -1;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 33;
                }
                case 11: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 147;
                }
                case 23: {
                    this.hn = -1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 427;
                }
                case 24: {
                    this.hn = -1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 430;
                }
                case 25: {
                    this.hn = 1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 433;
                }
                case 26: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 436;
                }
                case 27: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 439;
                }
                case 28: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 442;
                }
                case 112: {
                    this.hn = -1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 148;
                }
                case 113: {
                    this.hn = -3;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 443;
                }
                case 124: {
                    this.hn = -1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1235;
                }
                case 125: {
                    this.hn = -1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1237;
                }
                case 126: {
                    this.hn = -1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1255;
                }
                case 127: {
                    this.hn = -3;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1257;
                }
                case 137: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1309;
                }
                case 138: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1311;
                }
                case 139: {
                    this.hn = 0;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1315;
                }
                case 140: {
                    this.hn = 1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1313;
                }
                case 146: {
                    this.hn = -1;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1416;
                }
                case 147: {
                    this.hn = -4;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1418;
                }
                case 148: {
                    this.hn = -2;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1422;
                }
                case 149: {
                    this.hn = -4;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1424;
                }
                case 150: {
                    this.hn = -2;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1441;
                }
                case 151: {
                    this.hn = -4;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1439;
                }
                case 152: {
                    this.hn = -1;
                    this.ho = -2;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1447;
                }
                case 153: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1445;
                }
                case 158: {
                    this.hn = -4;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1585;
                }
                case 159: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1589;
                }
                case 160: {
                    this.hn = 0;
                    this.ho = 0;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1587;
                }
                case 161: {
                    this.hn = 1;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1595;
                }
                case 162: {
                    this.hn = -7;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1597;
                }
                case 163: {
                    this.hn = -5;
                    this.ho = 0;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1604;
                }
                case 179: {
                    this.hn = 1;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 1978;
                }
                case 182: {
                    this.hn = 1;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2006;
                }
                case 185: {
                    this.hn = -6;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2129;
                }
                case 188: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2156;
                }
                case 205: {
                    this.hn = -2;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2451;
                }
                case 210: {
                    this.hn = -2;
                    this.ho = -3;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2519;
                }
                case 211: {
                    this.hn = -3;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2521;
                }
                case 212: {
                    this.hn = -4;
                    this.ho = 0;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2523;
                }
                case 213: {
                    this.hn = 0;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2525;
                }
                case 214: {
                    this.hn = -1;
                    this.ho = -1;
                    if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                        if (this.arrItemMounts[4].template.id == 485) {
                            ++this.ho;
                        } else if (this.arrItemMounts[4].template.id == 524) {
                            this.hn -= 5;
                            --this.ho;
                        }
                    }
                    return 2526;
                }
            }
            this.hn = -1;
            this.ho = -3;
            if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                if (this.arrItemMounts[4].template.id == 485) {
                    ++this.ho;
                } else if (this.arrItemMounts[4].template.id == 524) {
                    this.hn -= 5;
                    --this.ho;
                }
            }
            return 33;
        }
        charPartInfo2 = (CharPartInfo)CharPartInfo.c.conskey(String.valueOf(this.head));
        if (charPartInfo2 != null && (charPartInfo = (CharPartInfo)charPartInfo2.g.conskey(String.valueOf(this.arrItemMounts[4].template.id))) != null) {
            this.hn = charPartInfo.i;
            this.ho = charPartInfo.j;
            return part != null ? (int)part.a[this.jj].a : charPartInfo2.k;
        }
        switch (this.head) {
            case 2: {
                this.hn = 2;
                this.ho = -5;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 33;
            }
            case 11: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 147;
            }
            case 23: {
                this.hn = 1;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 427;
            }
            case 24: {
                this.hn = 1;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 430;
            }
            case 25: {
                this.hn = 3;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 433;
            }
            case 26: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 436;
            }
            case 27: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 439;
            }
            case 28: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 442;
            }
            case 112: {
                this.hn = 1;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 148;
            }
            case 113: {
                this.hn = -1;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 443;
            }
            case 124: {
                this.hn = 1;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1235;
            }
            case 125: {
                this.hn = -1;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1237;
            }
            case 126: {
                this.hn = -1;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1255;
            }
            case 127: {
                this.hn = -1;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1257;
            }
            case 137: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1309;
            }
            case 138: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1311;
            }
            case 139: {
                this.hn = 2;
                this.ho = -5;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1315;
            }
            case 140: {
                this.hn = 3;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1313;
            }
            case 146: {
                this.hn = 1;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1416;
            }
            case 147: {
                this.hn = -2;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1418;
            }
            case 148: {
                this.hn = 0;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1422;
            }
            case 149: {
                this.hn = -2;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1424;
            }
            case 150: {
                this.hn = 0;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1441;
            }
            case 151: {
                this.hn = -2;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1439;
            }
            case 152: {
                this.hn = 1;
                this.ho = -4;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1447;
            }
            case 153: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1445;
            }
            case 158: {
                this.hn = -2;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1585;
            }
            case 159: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1589;
            }
            case 160: {
                this.hn = 2;
                this.ho = -2;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1587;
            }
            case 161: {
                this.hn = 3;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1595;
            }
            case 162: {
                this.hn = -5;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1597;
            }
            case 163: {
                this.hn = -3;
                this.ho = -2;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1604;
            }
            case 179: {
                this.hn = 3;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 1978;
            }
            case 182: {
                this.hn = 3;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2006;
            }
            case 185: {
                this.hn = -4;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2129;
            }
            case 188: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2156;
            }
            case 205: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2451;
            }
            case 210: {
                this.hn = 0;
                this.ho = -5;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2519;
            }
            case 211: {
                this.hn = -1;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2521;
            }
            case 212: {
                this.hn = -2;
                this.ho = -2;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2523;
            }
            case 213: {
                this.hn = 0;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2525;
            }
            case 214: {
                this.hn = 1;
                this.ho = -3;
                if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
                    if (this.arrItemMounts[4].template.id == 485) {
                        this.hn -= 2;
                        ++this.ho;
                    } else if (this.arrItemMounts[4].template.id == 524) {
                        this.hn -= 7;
                        --this.ho;
                    }
                }
                return 2526;
            }
        }
        this.hn = 2;
        this.ho = -5;
        if (this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523) {
            if (this.arrItemMounts[4].template.id == 485) {
                this.hn -= 2;
                ++this.ho;
            } else if (this.arrItemMounts[4].template.id == 524) {
                this.hn -= 7;
                --this.ho;
            }
        }
        return 33;
    }

    private int[] getClanEffect() {
        if (this.statusMe != 6 && this.statusMe != 1 && this.statusMe != 2 && this.statusMe != 10 && this.statusMe != 11) {
            return null;
        }
        int[] nArray = null;
        if (this.bk) {
            if (this.arrItemBody[13] != null) {
                if (this.arrItemBody[13].template.id == 425) {
                    nArray = new int[]{1687, 1688, 1689, 1690, 1691};
                } else if (this.arrItemBody[13].template.id == 426) {
                    nArray = new int[]{1682, 1683, 1684, 1685, 1686};
                } else if (this.arrItemBody[13].template.id == 427) {
                    nArray = new int[]{1677, 1678, 1679, 1680, 1681};
                }
            }
        } else {
            if (this.et == -1) {
                return null;
            }
            if (this.et == 425) {
                nArray = new int[]{1687, 1688, 1689, 1690, 1691};
            } else if (this.et == 426) {
                nArray = new int[]{1682, 1683, 1684, 1685, 1686};
            } else if (this.et == 427) {
                nArray = new int[]{1677, 1678, 1679, 1680, 1681};
            }
        }
        return nArray;
    }

    public final void paintClanEffect(mGraphics mGraphics2, int n, int n2) {
        int[] nArray = this.getClanEffect();
        if (nArray != null) {
            int n3 = GameCanvas.w % 13;
            if (n3 > 9) {
                SmallImage.drawSmallImage(mGraphics2, nArray[0], n, n2, 0, 33);
            } else if (n3 > 6) {
                SmallImage.drawSmallImage(mGraphics2, nArray[1], n, n2 + 2, 0, 33);
            } else if (n3 > 3) {
                SmallImage.drawSmallImage(mGraphics2, nArray[2], n - 2, n2 + 1, 0, 33);
            } else {
                SmallImage.drawSmallImage(mGraphics2, nArray[3], n - 2, n2, 0, 33);
            }
        }
    }

    private void paintClanEffectRun(mGraphics mGraphics2, int n, int n2) {
        int[] nArray = this.getClanEffect();
        if (nArray != null) {
            int n3 = this.cdir == 1 ? 6 : 5;
            int n4 = this.cdir == -1 ? 40 : 36;
            int n5 = GameCanvas.w % 13;
            if (n5 > 9) {
                SmallImage.drawSmallImage(mGraphics2, nArray[0], n, n2, n3, n4);
            } else if (n5 > 6) {
                SmallImage.drawSmallImage(mGraphics2, nArray[1], n, n2, n3, n4);
            } else if (n5 > 3) {
                SmallImage.drawSmallImage(mGraphics2, nArray[2], n, n2, n3, n4);
            } else {
                SmallImage.drawSmallImage(mGraphics2, nArray[3], n, n2, n3, n4);
            }
        }
    }

    public final void paintClanEffect2(mGraphics mGraphics2, int n, int n2) {
        int[] nArray = this.getClanEffect();
        if (nArray != null) {
            SmallImage.drawSmallImage(mGraphics2, nArray[4], n - 2, n2, 0, 33);
        }
    }

    private void callEff(int n) {
        this.gt = 0;
        this.gu = GameScr.ad[n];
    }

    public final void callEffTask(int n) {
        this.eu = 0;
        this.ev = GameScr.ad[n];
    }

    public static int getIndexChar(int n) {
        for (int i = 0; i < GameScr.vCharInMap.size(); ++i) {
            if (((Char)GameScr.vCharInMap.elementAt((int)i)).idChar != n) continue;
            return i;
        }
        return -1;
    }

    public final void moveTo(int n, int n2) {
        int n3 = 0;
        int n4 = 0;
        if ((n -= this.cx1) == 0 && (n2 -= this.cy1) == 0) {
            n4 = 1;
        } else if (n2 == 0) {
            n4 = 2;
            if (this.ef.size() > 0) {
                MovePoint movePoint = null;
                try {
                    movePoint = (MovePoint)this.ef.lastElement();
                }
                catch (Exception exception) {
                    // empty catch block
                }
                if (movePoint != null && TileMap.tileTypeAt(movePoint.a, movePoint.b, 64) && movePoint.b % TileMap.size > 8) {
                    n4 = 10;
                }
            }
            if (n > 0) {
                n3 = 1;
            }
            if (n < 0) {
                n3 = -1;
            }
        } else if (n2 != 0) {
            if (n2 < 0) {
                n4 = 3;
            }
            if (n2 > 0) {
                n4 = 4;
            }
            if (n < 0) {
                n3 = -1;
            }
            if (n > 0) {
                n3 = 1;
            }
        }
        boolean bl = false;
        boolean bl2 = false;
        int n5 = this.cx1 + n;
        int n6 = this.cy1 + n2;
        this.ef.addElement(new MovePoint(n5, n6, n4, n3));
        this.statusMe = 6;
    }

    private void searchFocus() {
        if (this.charFocus != null && this.charFocus.isNhanban) {
            this.charFocus = null;
        }
        if (fg && this.charFocus != null && (this.charFocus.statusMe == 15 || this.charFocus.dh)) {
            this.charFocus = null;
        }
        if (GameCanvas.w % 2 != 0 && !this.isMeCanAttackOtherPlayer(this.charFocus)) {
            int n;
            int n2;
            int n3;
            ItemMap itemMap;
            int n4;
            int n5 = 0;
            if (this.nClass.a == 0 || this.nClass.a == 1 || this.nClass.a == 3 || this.nClass.a == 5) {
                n5 = GameScr.fb != 1 ? 40 : 0;
            }
            int[] nArray = new int[]{-1, -1, -1, -1};
            int n6 = GameScr.p - 10;
            int n7 = GameScr.p + GameCanvas.aa + 10;
            int n8 = GameScr.q;
            int n9 = GameScr.q + GameCanvas.ab - GameScr.n + 10;
            if (fg) {
                if (this.mobFocus != null && this.mobFocus.status != 1 && this.mobFocus.status != 8 && this.mobFocus.status != 0 && n6 <= this.mobFocus.x1 && this.mobFocus.x1 <= n7 && n8 <= this.mobFocus.y1 && this.mobFocus.y1 <= n9 || this.npcFocus != null && n6 <= this.npcFocus.cx1 && this.npcFocus.cx1 <= n7 && n8 <= this.npcFocus.cy1 && this.npcFocus.cy1 <= n9 || this.charFocus != null && n6 <= this.charFocus.cx1 && this.charFocus.cx1 <= n7 && n8 <= this.charFocus.cy1 && this.charFocus.cy1 <= n9 || this.itemFocus != null && n6 <= this.itemFocus.x && this.itemFocus.x <= n7 && n8 <= this.itemFocus.y && this.itemFocus.y <= n9) {
                    return;
                }
                fg = false;
            }
            if (this.itemFocus == null) {
                for (n4 = 0; n4 < GameScr.vItemMap.size(); ++n4) {
                    itemMap = (ItemMap)GameScr.vItemMap.elementAt(n4);
                    n3 = Math.abs(Char.getMyChar().cx1 - itemMap.x);
                    int n10 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - itemMap.y)) ? n3 : n;
                    if (n3 > 48 || n > 48 || this.itemFocus != null && n2 >= nArray[3]) continue;
                    GameScr.gI();
                    if (GameScr.fb != 0) {
                        GameScr.gI();
                        if (GameScr.loadIndexServer()) {
                            if (itemMap.template.type != 19) continue;
                            this.itemFocus = GameScr.ex ? null : itemMap;
                            nArray[3] = n2;
                            continue;
                        }
                    }
                    if (!(dm || dn || doa || dp)) {
                        this.itemFocus = GameScr.ex ? null : itemMap;
                        nArray[3] = n2;
                        continue;
                    }
                    if ((!dm || itemMap.template.type != 19) && (!dn || itemMap.template.type != 19 && itemMap.template.type != 16 && itemMap.template.type != 17) && (!doa || itemMap.template.type != 19 && itemMap.template.type != 16 && itemMap.template.type != 17 && itemMap.template.type != 26)) continue;
                    this.itemFocus = GameScr.ex ? null : itemMap;
                    nArray[3] = n2;
                }
            } else {
                if (n6 <= this.itemFocus.x && this.itemFocus.x <= n7 && n8 <= this.itemFocus.y && this.itemFocus.y <= n9) {
                    this.clearFocus(3);
                    return;
                }
                this.itemFocus = null;
                for (n4 = 0; n4 < GameScr.vItemMap.size(); ++n4) {
                    itemMap = (ItemMap)GameScr.vItemMap.elementAt(n4);
                    n3 = Math.abs(Char.getMyChar().cx1 - itemMap.x);
                    int n11 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - itemMap.y)) ? n3 : n;
                    if (n6 > itemMap.x || itemMap.x > n7 || n8 > itemMap.y || itemMap.y > n9 || this.itemFocus != null && n2 >= nArray[3]) continue;
                    GameScr.gI();
                    if (GameScr.fb != 0) {
                        GameScr.gI();
                        if (GameScr.loadIndexServer()) {
                            if (itemMap.template.type != 19) continue;
                            this.itemFocus = GameScr.ex ? null : itemMap;
                            nArray[3] = n2;
                            continue;
                        }
                    }
                    if (!(dm || dn || doa || dp)) {
                        this.itemFocus = GameScr.ex ? null : itemMap;
                        nArray[3] = n2;
                        continue;
                    }
                    if ((!dm || itemMap.template.type != 19) && (!dn || itemMap.template.type != 19 && itemMap.template.type != 16 && itemMap.template.type != 17) && (!doa || itemMap.template.type != 19 && itemMap.template.type != 16 && itemMap.template.type != 17 && itemMap.template.type != 26)) continue;
                    this.itemFocus = GameScr.ex ? null : itemMap;
                    nArray[3] = n2;
                }
            }
            if (TileMap.bgID != 3 && TileMap.mapID != 111) {
                Char char_;
                Npc npc;
                Mob mob;
                n6 = Char.getMyChar().cx1 - Char.getMyChar().getdxSkill() - 10;
                n7 = Char.getMyChar().cx1 + Char.getMyChar().getdxSkill() + 10;
                n8 = Char.getMyChar().cy1 - Char.getMyChar().getdySkill() - n5;
                n9 = Char.getMyChar().cy1 + Char.getMyChar().getdySkill();
                if (n9 > Char.getMyChar().cy1 + 30) {
                    n9 = Char.getMyChar().cy1 + 30;
                }
                if (this.mobFocus == null) {
                    for (n4 = 0; n4 < GameScr.vMob.size(); ++n4) {
                        mob = (Mob)GameScr.vMob.elementAt(n4);
                        n3 = Math.abs(Char.getMyChar().cx1 - mob.x1);
                        int n12 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - mob.y1)) ? n3 : n;
                        if (mob.s == 97 && Char.getMyChar().cTypePk == 4 || mob.s == 98 && Char.getMyChar().cTypePk == 4 || mob.s == 167 && Char.getMyChar().cTypePk == 4 || mob.s == 99 && Char.getMyChar().cTypePk == 5 || mob.s == 96 && Char.getMyChar().cTypePk == 5 || mob.s == 166 && Char.getMyChar().cTypePk == 5 || mob.s == 200 && Char.getMyChar().cTypePk == 4 || mob.s == 199 && Char.getMyChar().cTypePk == 5 || mob.s == 198 && Char.getMyChar().cTypePk == 6 || mob.s == 202 && mob.status == 8 && !mob.isPaint() || GameScr.ex && mob.levelBoss == 3 || mob.s == 202 || n6 > mob.x1 || mob.x1 > n7 || n8 > mob.y1 || mob.y1 > n9 || mob.status == 0 || mob.status == 1 || this.mobFocus != null && n2 >= nArray[0]) continue;
                        this.mobFocus = mob;
                        nArray[0] = n2;
                    }
                } else {
                    if (this.mobFocus.status != 1 && this.mobFocus.status != 0 && n6 <= this.mobFocus.x1 && this.mobFocus.x1 <= n7 && n8 <= this.mobFocus.y1 && this.mobFocus.y1 <= n9) {
                        this.clearFocus(0);
                        return;
                    }
                    this.mobFocus = null;
                    for (n4 = 0; n4 < GameScr.vMob.size(); ++n4) {
                        mob = (Mob)GameScr.vMob.elementAt(n4);
                        n3 = Math.abs(Char.getMyChar().cx1 - mob.x1);
                        int n13 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - mob.y1)) ? n3 : n;
                        if (mob.s == 97 && Char.getMyChar().cTypePk == 4 || mob.s == 96 && Char.getMyChar().cTypePk == 5 || mob.s == 98 && Char.getMyChar().cTypePk == 4 || mob.s == 167 && Char.getMyChar().cTypePk == 4 || mob.s == 99 && Char.getMyChar().cTypePk == 5 || mob.s == 166 && Char.getMyChar().cTypePk == 5 || mob.s == 96 && Char.getMyChar().cTypePk == 6 || mob.s == 99 && Char.getMyChar().cTypePk == 6 || mob.s == 166 && Char.getMyChar().cTypePk == 6 || mob.s == 202 && mob.status == 8 && !mob.isPaint() || GameScr.ex && mob.levelBoss == 3 || mob.s == 202 || n6 > mob.x1 || mob.x1 > n7 || n8 > mob.y1 || mob.y1 > n9 || mob.status == 0 || mob.status == 1 || this.mobFocus != null && n2 >= nArray[0]) continue;
                        this.mobFocus = mob;
                        nArray[0] = n2;
                    }
                }
                n6 = Char.getMyChar().cx1 - 80;
                n7 = Char.getMyChar().cx1 + 80;
                n8 = Char.getMyChar().cy1 - 30;
                n9 = Char.getMyChar().cy1 + 30;
                if (this.npcFocus != null && this.npcFocus.npcTemplate.npcTemplateId == 13) {
                    n6 = Char.getMyChar().cx1 - 20;
                    n7 = Char.getMyChar().cx1 + 20;
                    n8 = Char.getMyChar().cy1 - 10;
                    n9 = Char.getMyChar().cy1 + 10;
                }
                if (this.npcFocus == null) {
                    for (n4 = 0; n4 < GameScr.vNpc.size(); ++n4) {
                        npc = (Npc)GameScr.vNpc.elementAt(n4);
                        if (npc.statusMe == 15 || TileMap.bgID == 1) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - npc.cx1);
                        n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - npc.cy1)) ? n3 : n;
                        n6 = Char.getMyChar().cx1 - 80;
                        n7 = Char.getMyChar().cx1 + 80;
                        n8 = Char.getMyChar().cy1 - 30;
                        n9 = Char.getMyChar().cy1 + 30;
                        if (npc.npcTemplate.npcTemplateId == 13) {
                            n6 = Char.getMyChar().cx1 - 20;
                            n7 = Char.getMyChar().cx1 + 20;
                            n8 = Char.getMyChar().cy1 - 10;
                            n9 = Char.getMyChar().cy1 + 10;
                        }
                        if (n6 > npc.cx1 || npc.cx1 > n7 || n8 > npc.cy1 || npc.cy1 > n9 || this.npcFocus != null && n2 >= nArray[1]) continue;
                        if (!GameScr.ex || GameScr.fb != 1) {
                            this.npcFocus = npc;
                            nArray[1] = n2;
                            continue;
                        }
                        break;
                    }
                } else {
                    if (n6 <= this.npcFocus.cx1 && this.npcFocus.cx1 <= n7 && n8 <= this.npcFocus.cy1 && this.npcFocus.cy1 <= n9) {
                        this.clearFocus(1);
                        return;
                    }
                    this.deFocusNPC();
                    for (n4 = 0; n4 < GameScr.vNpc.size(); ++n4) {
                        npc = (Npc)GameScr.vNpc.elementAt(n4);
                        if (npc.statusMe == 15 || TileMap.bgID == 1) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - npc.cx1);
                        n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - npc.cy1)) ? n3 : n;
                        n6 = Char.getMyChar().cx1 - 80;
                        n7 = Char.getMyChar().cx1 + 80;
                        n8 = Char.getMyChar().cy1 - 30;
                        n9 = Char.getMyChar().cy1 + 30;
                        if (npc.npcTemplate.npcTemplateId == 13) {
                            n6 = Char.getMyChar().cx1 - 20;
                            n7 = Char.getMyChar().cx1 + 20;
                            n8 = Char.getMyChar().cy1 - 10;
                            n9 = Char.getMyChar().cy1 + 10;
                        }
                        if (n6 > npc.cx1 || npc.cx1 > n7 || n8 > npc.cy1 || npc.cy1 > n9 || this.npcFocus != null && n2 >= nArray[1]) continue;
                        if (!GameScr.ex || GameScr.fb != 1) {
                            this.npcFocus = npc;
                            nArray[1] = n2;
                            continue;
                        }
                        break;
                    }
                }
                if (this.charFocus == null) {
                    for (n4 = 0; n4 < GameScr.vCharInMap.size(); ++n4) {
                        char_ = (Char)GameScr.vCharInMap.elementAt(n4);
                        if (char_.isNhanban || char_.statusMe == 15 || char_.dh || char_.idChar >= -1 || this.fh != 0 || this.fi != 0 || char_.statusMe == 14 || char_.statusMe == 5) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - char_.cx1);
                        int n14 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - char_.cy1)) ? n3 : n;
                        if (n6 > char_.cx1 || char_.cx1 > n7 || n8 > char_.cy1 || char_.cy1 > n9 || this.charFocus != null && n2 >= nArray[2]) continue;
                        this.charFocus = char_;
                        nArray[2] = n2;
                    }
                } else {
                    if (n6 <= this.charFocus.cx1 && this.charFocus.cx1 <= n7 && n8 <= this.charFocus.cy1 && this.charFocus.cy1 <= n9 && this.charFocus.statusMe != 15 && !this.charFocus.dh) {
                        this.clearFocus(2);
                        return;
                    }
                    this.charFocus = null;
                    for (n4 = 0; n4 < GameScr.vCharInMap.size(); ++n4) {
                        char_ = (Char)GameScr.vCharInMap.elementAt(n4);
                        if (char_.isNhanban || char_.statusMe == 15 || char_.dh || char_.idChar >= 0 || this.fh != 0 || this.fi != 0 || char_.statusMe == 14 || char_.statusMe == 5) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - char_.cx1);
                        int n15 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - char_.cy1)) ? n3 : n;
                        if (n6 > char_.cx1 || char_.cx1 > n7 || n8 > char_.cy1 || char_.cy1 > n9 || this.charFocus != null && n2 >= nArray[2]) continue;
                        this.charFocus = char_;
                        nArray[2] = n2;
                    }
                }
                n4 = -1;
                for (int i = 0; i < nArray.length; ++i) {
                    if (n4 == -1) {
                        if (nArray[i] == -1) continue;
                        n4 = i;
                        continue;
                    }
                    if (nArray[i] >= nArray[n4] || nArray[i] == -1) continue;
                    n4 = i;
                }
                if (GameScr.ex && GameScr.fb == 1 && !GameScr.gI().fc) {
                    GameScr.moveFast();
                }
            } else {
                Char char_;
                Npc npc;
                Mob mob;
                n6 = Char.getMyChar().cx1 - Char.getMyChar().getdxSkill();
                n7 = Char.getMyChar().cx1 + Char.getMyChar().getdxSkill();
                n8 = Char.getMyChar().cy1 - Char.getMyChar().getdySkill() - n5;
                n9 = Char.getMyChar().cy1 + Char.getMyChar().getdySkill();
                if (n9 > Char.getMyChar().cy1 + 30) {
                    n9 = Char.getMyChar().cy1 + 30;
                }
                if (this.mobFocus == null) {
                    for (n4 = 0; n4 < GameScr.vMob.size(); ++n4) {
                        mob = (Mob)GameScr.vMob.elementAt(n4);
                        n3 = Math.abs(Char.getMyChar().cx1 - mob.x1);
                        int n16 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - mob.y1)) ? n3 : n;
                        if (mob.s == 97 && Char.getMyChar().cTypePk == 4 || mob.s == 96 && Char.getMyChar().cTypePk == 5 || mob.s == 98 && Char.getMyChar().cTypePk == 4 || mob.s == 167 && Char.getMyChar().cTypePk == 4 || mob.s == 99 && Char.getMyChar().cTypePk == 5 || mob.s == 166 && Char.getMyChar().cTypePk == 5 || mob.s == 200 && Char.getMyChar().cTypePk == 4 || mob.s == 199 && Char.getMyChar().cTypePk == 5 || mob.s == 198 && Char.getMyChar().cTypePk == 6 || mob.s == 202 && mob.status == 8 && !mob.isPaint() || GameScr.ex && mob.levelBoss == 3 || n6 > mob.x1 || mob.x1 > n7 || n8 > mob.y1 || mob.y1 > n9 || mob.status == 0 || mob.status == 1 || this.mobFocus != null && n2 >= nArray[0]) continue;
                        this.mobFocus = mob;
                        nArray[0] = n2;
                    }
                } else {
                    if (this.mobFocus.status != 1 && this.mobFocus.status != 0 && n6 <= this.mobFocus.x1 && this.mobFocus.x1 <= n7 && n8 <= this.mobFocus.y1 && this.mobFocus.y1 <= n9) {
                        this.clearFocus(0);
                        return;
                    }
                    this.mobFocus = null;
                    for (n4 = 0; n4 < GameScr.vMob.size(); ++n4) {
                        mob = (Mob)GameScr.vMob.elementAt(n4);
                        n3 = Math.abs(Char.getMyChar().cx1 - mob.x1);
                        int n17 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - mob.y1)) ? n3 : n;
                        if (mob.s == 97 && Char.getMyChar().cTypePk == 4 || mob.s == 96 && Char.getMyChar().cTypePk == 5 || mob.s == 98 && Char.getMyChar().cTypePk == 4 || mob.s == 167 && Char.getMyChar().cTypePk == 4 || mob.s == 99 && Char.getMyChar().cTypePk == 5 || mob.s == 166 && Char.getMyChar().cTypePk == 5 || mob.s == 200 && Char.getMyChar().cTypePk == 4 || mob.s == 199 && Char.getMyChar().cTypePk == 5 || mob.s == 198 && Char.getMyChar().cTypePk == 6 || mob.s == 202 && mob.status == 8 && !mob.isPaint() || GameScr.ex && mob.levelBoss == 3 || n6 > mob.x1 || mob.x1 > n7 || n8 > mob.y1 || mob.y1 > n9 || mob.status == 0 || mob.status == 1 || this.mobFocus != null && n2 >= nArray[0]) continue;
                        this.mobFocus = mob;
                        nArray[0] = n2;
                    }
                }
                n6 = Char.getMyChar().cx1 - 80;
                n7 = Char.getMyChar().cx1 + 80;
                n8 = Char.getMyChar().cy1 - 30;
                n9 = Char.getMyChar().cy1 + 30;
                if (this.npcFocus != null && this.npcFocus.npcTemplate.npcTemplateId == 13) {
                    n6 = Char.getMyChar().cx1 - 20;
                    n7 = Char.getMyChar().cx1 + 20;
                    n8 = Char.getMyChar().cy1 - 10;
                    n9 = Char.getMyChar().cy1 + 10;
                }
                if (this.npcFocus == null) {
                    for (n4 = 0; n4 < GameScr.vNpc.size(); ++n4) {
                        npc = (Npc)GameScr.vNpc.elementAt(n4);
                        if (npc.statusMe == 15) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - npc.cx1);
                        n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - npc.cy1)) ? n3 : n;
                        n6 = Char.getMyChar().cx1 - 80;
                        n7 = Char.getMyChar().cx1 + 80;
                        n8 = Char.getMyChar().cy1 - 30;
                        n9 = Char.getMyChar().cy1 + 30;
                        if (npc.npcTemplate.npcTemplateId == 13) {
                            n6 = Char.getMyChar().cx1 - 20;
                            n7 = Char.getMyChar().cx1 + 20;
                            n8 = Char.getMyChar().cy1 - 10;
                            n9 = Char.getMyChar().cy1 + 10;
                        }
                        if (n6 > npc.cx1 || npc.cx1 > n7 || n8 > npc.cy1 || npc.cy1 > n9 || this.npcFocus != null && n2 >= nArray[1]) continue;
                        if (!GameScr.ex || GameScr.fb != 1) {
                            this.npcFocus = npc;
                            nArray[1] = n2;
                            continue;
                        }
                        break;
                    }
                } else {
                    if (n6 <= this.npcFocus.cx1 && this.npcFocus.cx1 <= n7 && n8 <= this.npcFocus.cy1 && this.npcFocus.cy1 <= n9) {
                        this.clearFocus(1);
                        return;
                    }
                    this.deFocusNPC();
                    for (n4 = 0; n4 < GameScr.vNpc.size(); ++n4) {
                        npc = (Npc)GameScr.vNpc.elementAt(n4);
                        if (npc.statusMe == 15) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - npc.cx1);
                        n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - npc.cy1)) ? n3 : n;
                        n6 = Char.getMyChar().cx1 - 80;
                        n7 = Char.getMyChar().cx1 + 80;
                        n8 = Char.getMyChar().cy1 - 30;
                        n9 = Char.getMyChar().cy1 + 30;
                        if (npc.npcTemplate.npcTemplateId == 13) {
                            n6 = Char.getMyChar().cx1 - 20;
                            n7 = Char.getMyChar().cx1 + 20;
                            n8 = Char.getMyChar().cy1 - 10;
                            n9 = Char.getMyChar().cy1 + 10;
                        }
                        if (n6 > npc.cx1 || npc.cx1 > n7 || n8 > npc.cy1 || npc.cy1 > n9 || this.npcFocus != null && n2 >= nArray[1]) continue;
                        if (!GameScr.ex || GameScr.fb != 1) {
                            this.npcFocus = npc;
                            nArray[1] = n2;
                            continue;
                        }
                        break;
                    }
                }
                n6 = Char.getMyChar().cx1 - 40;
                n7 = Char.getMyChar().cx1 + 40;
                n8 = Char.getMyChar().cy1 - 30;
                n9 = Char.getMyChar().cy1 + 30;
                if (this.charFocus == null) {
                    for (n4 = 0; n4 < GameScr.vCharInMap.size(); ++n4) {
                        char_ = (Char)GameScr.vCharInMap.elementAt(n4);
                        if (char_.isNhanban || (TileMap.mapID == 111 ? char_.statusMe == 15 || char_.dh || this.fh != 0 || this.fi != 0 || (Char.myChar.nClass.a != 6 ? Char.myChar.cTypePk == char_.cTypePk || char_.statusMe == 14 || char_.statusMe == 5 : (Char.myChar.cTypePk == char_.cTypePk ? char_.statusMe != 14 || char_.statusMe != 5 : char_.statusMe == 14 || char_.statusMe == 5)) : char_.statusMe == 15 || char_.dh || char_.cTypePk == Char.myChar.cTypePk || this.fh != 0 || this.fi != 0 || char_.statusMe == 14 || char_.statusMe == 5)) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - char_.cx1);
                        int n18 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - char_.cy1)) ? n3 : n;
                        if (n6 > char_.cx1 || char_.cx1 > n7 || n8 > char_.cy1 || char_.cy1 > n9 || this.charFocus != null && n2 >= nArray[2]) continue;
                        this.charFocus = char_;
                        nArray[2] = n2;
                    }
                } else {
                    if (n6 <= this.charFocus.cx1 && this.charFocus.cx1 <= n7 && n8 <= this.charFocus.cy1 && this.charFocus.cy1 <= n9 && this.charFocus.statusMe != 15 && !this.charFocus.dh && this.charFocus.statusMe != 14 && this.charFocus.statusMe != 5) {
                        this.clearFocus(2);
                        return;
                    }
                    this.charFocus = null;
                    for (n4 = 0; n4 < GameScr.vCharInMap.size(); ++n4) {
                        char_ = (Char)GameScr.vCharInMap.elementAt(n4);
                        if (char_.isNhanban || (TileMap.mapID == 111 ? char_.statusMe == 15 || char_.dh || this.fh != 0 || this.fi != 0 || (Char.myChar.nClass.a != 6 ? Char.myChar.cTypePk == char_.cTypePk || char_.statusMe == 14 || char_.statusMe == 5 : (Char.myChar.cTypePk == char_.cTypePk ? char_.statusMe != 14 || char_.statusMe != 5 : char_.statusMe == 14 || char_.statusMe == 5)) : char_.statusMe == 15 || char_.dh || char_.cTypePk == Char.myChar.cTypePk || this.fh != 0 || this.fi != 0 || char_.statusMe == 14 || char_.statusMe == 5)) continue;
                        n3 = Math.abs(Char.getMyChar().cx1 - char_.cx1);
                        int n19 = n2 = n3 > (n = Math.abs(Char.getMyChar().cy1 - char_.cy1)) ? n3 : n;
                        if (n6 > char_.cx1 || char_.cx1 > n7 || n8 > char_.cy1 || char_.cy1 > n9 || this.charFocus != null && n2 >= nArray[2]) continue;
                        this.charFocus = char_;
                        nArray[2] = n2;
                    }
                }
                n4 = -1;
                for (int i = 0; i < nArray.length; ++i) {
                    if (n4 == -1) {
                        if (nArray[i] == -1) continue;
                        n4 = i;
                        continue;
                    }
                    if (nArray[i] >= nArray[n4] || nArray[i] == -1) continue;
                    n4 = i;
                }
            }
            this.clearFocus(n4);
        }
    }

    private void clearFocus(int n) {
        if (n == 0) {
            this.deFocusNPC();
            this.charFocus = null;
            this.itemFocus = null;
        } else if (n == 1) {
            this.mobFocus = null;
            this.charFocus = null;
            this.itemFocus = null;
        } else if (n == 2) {
            this.mobFocus = null;
            this.deFocusNPC();
            this.itemFocus = null;
        } else if (n == 3) {
            this.mobFocus = null;
            this.deFocusNPC();
            this.charFocus = null;
        }
    }

    public static boolean isInScreen(Char char_) {
        int n = GameScr.p;
        int n2 = GameScr.p + GameCanvas.aa;
        int n3 = GameScr.q + 10;
        int n4 = GameScr.q + GameScr.j;
        return char_.statusMe != 15 && !char_.dh && n <= char_.cx1 && char_.cx1 <= n2 && n3 <= char_.cy1 && char_.cy1 <= n4;
    }

    public final void findNextFocusByKey() {
        if (this.charFocus != null && this.charFocus.isNhanban) {
            this.charFocus = null;
        }
        if (Char.getMyChar().ex == null && Char.getMyChar().ew == null) {
            this.focus.removeAllElements();
            int n = 0;
            int n2 = GameScr.p + 10;
            int n3 = GameScr.p + GameCanvas.aa - 10;
            int n4 = GameScr.q + 10;
            int n5 = GameScr.q + GameScr.j;
            if (TileMap.bgID != 3 && TileMap.mapID != 111) {
                int n6;
                for (n6 = 0; n6 < GameScr.vItemMap.size(); ++n6) {
                    ItemMap itemMap = (ItemMap)GameScr.vItemMap.elementAt(n6);
                    if (n2 > itemMap.x || itemMap.x > n3 || n4 > itemMap.y || itemMap.y > n5) continue;
                    this.focus.addElement(itemMap);
                    if (this.itemFocus == null || !itemMap.equals(this.itemFocus)) continue;
                    n = this.focus.size();
                }
                for (n6 = 0; n6 < GameScr.vMob.size(); ++n6) {
                    Mob mob = (Mob)GameScr.vMob.elementAt(n6);
                    if (mob.s == 97 && Char.getMyChar().cTypePk == 4 || mob.s == 96 && Char.getMyChar().cTypePk == 5 || mob.s == 98 && Char.getMyChar().cTypePk == 4 || mob.s == 167 && Char.getMyChar().cTypePk == 4 || mob.s == 99 && Char.getMyChar().cTypePk == 5 || mob.s == 166 && Char.getMyChar().cTypePk == 5 || mob.s == 200 && Char.getMyChar().cTypePk == 4 || mob.s == 199 && Char.getMyChar().cTypePk == 5 || mob.s == 198 && Char.getMyChar().cTypePk == 6 || mob.s == 202 && mob.status == 8 && !mob.isPaint() || mob.status == 1 || mob.status == 0 || n2 > mob.x1 || mob.x1 > n3 || n4 > mob.y1 || mob.y1 > n5) continue;
                    this.focus.addElement(mob);
                    if (this.mobFocus == null || !mob.equals(this.mobFocus)) continue;
                    n = this.focus.size();
                }
                for (n6 = 0; n6 < GameScr.vNpc.size(); ++n6) {
                    Npc npc = (Npc)GameScr.vNpc.elementAt(n6);
                    if (npc.statusMe == 15 || n2 > npc.cx1 || npc.cx1 > n3 || n4 > npc.cy1 || npc.cy1 > n5) continue;
                    this.focus.addElement(npc);
                    if (this.npcFocus == null || !npc.equals(this.npcFocus)) continue;
                    n = this.focus.size();
                }
                for (n6 = 0; n6 < GameScr.vCharInMap.size(); ++n6) {
                    Char char_ = (Char)GameScr.vCharInMap.elementAt(n6);
                    if (char_.isNhanban || char_.statusMe == 15 || char_.dh || n2 > char_.cx1 || char_.cx1 > n3 || n4 > char_.cy1 || char_.cy1 > n5) continue;
                    this.focus.addElement(char_);
                    if (this.charFocus == null || !char_.equals(this.charFocus)) continue;
                    n = this.focus.size();
                }
                if (this.focus.size() > 0) {
                    if (n >= this.focus.size()) {
                        n = 0;
                    }
                    if (this.focus.elementAt(n) instanceof Mob) {
                        this.mobFocus = (Mob)this.focus.elementAt(n);
                        this.deFocusNPC();
                        this.charFocus = null;
                        this.itemFocus = null;
                        fg = true;
                        return;
                    }
                    if (this.focus.elementAt(n) instanceof Npc) {
                        this.mobFocus = null;
                        this.deFocusNPC();
                        this.npcFocus = (Npc)this.focus.elementAt(n);
                        this.charFocus = null;
                        this.itemFocus = null;
                        fg = true;
                        return;
                    }
                    if (this.focus.elementAt(n) instanceof Char) {
                        this.mobFocus = null;
                        this.deFocusNPC();
                        this.charFocus = (Char)this.focus.elementAt(n);
                        this.itemFocus = null;
                        fg = true;
                        return;
                    }
                    if (this.focus.elementAt(n) instanceof ItemMap) {
                        this.mobFocus = null;
                        this.deFocusNPC();
                        this.charFocus = null;
                        this.itemFocus = (ItemMap)this.focus.elementAt(n);
                        fg = true;
                        return;
                    }
                } else {
                    this.mobFocus = null;
                    this.deFocusNPC();
                    this.charFocus = null;
                    this.itemFocus = null;
                    fg = false;
                }
            } else {
                Char char_;
                int n7;
                if (TileMap.mapID != 98 && TileMap.mapID != 104) {
                    for (n7 = 0; n7 < GameScr.vCharInMap.size(); ++n7) {
                        char_ = (Char)GameScr.vCharInMap.elementAt(n7);
                        if (char_.isNhanban || char_.statusMe == 15 || char_.dh || n2 > char_.cx1 || char_.cx1 > n3 || n4 > char_.cy1 || char_.cy1 > n5) continue;
                        if (TileMap.mapID != 111) {
                            if (char_.cTypePk == Char.getMyChar().cTypePk || char_.statusMe == 14 || char_.statusMe == 5) continue;
                            this.focus.addElement(char_);
                            if (this.charFocus == null || !char_.equals(this.charFocus)) continue;
                            n = this.focus.size();
                            continue;
                        }
                        if (Char.myChar.cTypePk == 0) {
                            this.focus.addElement(char_);
                            if (this.charFocus == null || !char_.equals(this.charFocus)) continue;
                            n = this.focus.size();
                            continue;
                        }
                        if (Char.myChar.nClass.a == 6) {
                            if (Char.myChar.cTypePk == char_.cTypePk) {
                                if (char_.statusMe != 14 && char_.statusMe != 5) continue;
                                this.focus.addElement(char_);
                                if (this.charFocus == null || !char_.equals(this.charFocus)) continue;
                                n = this.focus.size();
                                continue;
                            }
                            if (Char.myChar.cTypePk == 4 && char_.cTypePk != 5 && char_.cTypePk != 6 && char_.cTypePk != 7 || Char.myChar.cTypePk == 5 && char_.cTypePk != 4 && char_.cTypePk != 6 && char_.cTypePk != 7 || Char.myChar.cTypePk == 6 && char_.cTypePk != 4 && char_.cTypePk != 5 && char_.cTypePk != 7 || Char.myChar.cTypePk == 7 && char_.cTypePk != 4 && char_.cTypePk != 5 && char_.cTypePk != 6 || char_.statusMe == 14 || char_.statusMe == 5) continue;
                            this.focus.addElement(char_);
                            if (this.charFocus == null || !char_.equals(this.charFocus)) continue;
                            n = this.focus.size();
                            continue;
                        }
                        if (Char.myChar.cTypePk == 4 && char_.cTypePk != 5 && char_.cTypePk != 6 && char_.cTypePk != 7 || Char.myChar.cTypePk == 5 && char_.cTypePk != 4 && char_.cTypePk != 6 && char_.cTypePk != 7 || Char.myChar.cTypePk == 6 && char_.cTypePk != 4 && char_.cTypePk != 5 && char_.cTypePk != 7 || Char.myChar.cTypePk == 7 && char_.cTypePk != 4 && char_.cTypePk != 5 && char_.cTypePk != 6 || char_.statusMe == 14 || char_.statusMe == 5) continue;
                        this.focus.addElement(char_);
                        if (this.charFocus == null || !char_.equals(this.charFocus)) continue;
                        n = this.focus.size();
                    }
                } else {
                    for (n7 = 0; n7 < GameScr.vCharInMap.size(); ++n7) {
                        char_ = (Char)GameScr.vCharInMap.elementAt(n7);
                        if (char_.isNhanban || char_.statusMe == 15 || char_.dh || n2 > char_.cx1 || char_.cx1 > n3 || n4 > char_.cy1 || char_.cy1 > n5) continue;
                        this.focus.addElement(char_);
                        if (this.charFocus == null || !char_.equals(this.charFocus)) continue;
                        n = this.focus.size();
                    }
                }
                for (n7 = 0; n7 < GameScr.vItemMap.size(); ++n7) {
                    ItemMap itemMap = (ItemMap)GameScr.vItemMap.elementAt(n7);
                    if (n2 > itemMap.x || itemMap.x > n3 || n4 > itemMap.y || itemMap.y > n5) continue;
                    this.focus.addElement(itemMap);
                    if (this.itemFocus == null || !itemMap.equals(this.itemFocus)) continue;
                    n = this.focus.size();
                }
                for (n7 = 0; n7 < GameScr.vMob.size(); ++n7) {
                    Mob mob = (Mob)GameScr.vMob.elementAt(n7);
                    if (mob.s == 97 && Char.getMyChar().cTypePk == 4 || mob.s == 98 && Char.getMyChar().cTypePk == 4 || mob.s == 167 && Char.getMyChar().cTypePk == 4 || mob.s == 96 && Char.getMyChar().cTypePk == 5 || mob.s == 99 && Char.getMyChar().cTypePk == 5 || mob.s == 166 && Char.getMyChar().cTypePk == 5 || mob.s == 200 && Char.getMyChar().cTypePk == 4 || mob.s == 199 && Char.getMyChar().cTypePk == 5 || mob.s == 198 && Char.getMyChar().cTypePk == 6 || mob.s == 202 && mob.status == 8 && !mob.isPaint() || mob.status == 1 || mob.status == 0 || n2 > mob.x1 || mob.x1 > n3 || n4 > mob.y1 || mob.y1 > n5) continue;
                    this.focus.addElement(mob);
                    if (this.mobFocus == null || !mob.equals(this.mobFocus)) continue;
                    n = this.focus.size();
                }
                for (n7 = 0; n7 < GameScr.vNpc.size(); ++n7) {
                    Npc npc = (Npc)GameScr.vNpc.elementAt(n7);
                    if (npc.statusMe == 15 || n2 > npc.cx1 || npc.cx1 > n3 || n4 > npc.cy1 || npc.cy1 > n5) continue;
                    this.focus.addElement(npc);
                    if (this.npcFocus == null || !npc.equals(this.npcFocus)) continue;
                    n = this.focus.size();
                }
                if (this.focus.size() <= 0) {
                    this.mobFocus = null;
                    this.deFocusNPC();
                    this.charFocus = null;
                    this.itemFocus = null;
                    fg = false;
                    return;
                }
                if (n >= this.focus.size()) {
                    n = 0;
                }
                if (this.focus.elementAt(n) instanceof Char) {
                    this.mobFocus = null;
                    this.deFocusNPC();
                    this.charFocus = (Char)this.focus.elementAt(n);
                    this.itemFocus = null;
                    fg = true;
                    return;
                }
                if (this.focus.elementAt(n) instanceof Npc) {
                    this.mobFocus = null;
                    this.deFocusNPC();
                    this.npcFocus = (Npc)this.focus.elementAt(n);
                    this.charFocus = null;
                    this.itemFocus = null;
                    fg = true;
                    return;
                }
                if (this.focus.elementAt(n) instanceof Mob) {
                    this.mobFocus = (Mob)this.focus.elementAt(n);
                    this.deFocusNPC();
                    this.charFocus = null;
                    this.itemFocus = null;
                    fg = true;
                    return;
                }
                if (this.focus.elementAt(n) instanceof ItemMap) {
                    this.mobFocus = null;
                    this.deFocusNPC();
                    this.charFocus = null;
                    this.itemFocus = (ItemMap)this.focus.elementAt(n);
                    fg = true;
                    return;
                }
            }
        }
    }

    public final void deFocusNPC() {
        if (this.bk && this.npcFocus != null) {
            this.npcFocus.f = null;
            this.npcFocus = null;
        }
    }

    private void updateCharInBridge() {
        if (!GameCanvas.a) {
            if (TileMap.tileTypeAt(this.cx1, this.cy1 + 1, 1024)) {
                TileMap.setTileTypeAtPixel(this.cx1, this.cy1 + 1, 512);
                TileMap.setTileTypeAtPixel(this.cx1, this.cy1 - 2, 512);
            }
            if (TileMap.tileTypeAt(this.cx1 - TileMap.size, this.cy1 + 1, 512)) {
                TileMap.setTileTypeAt(this.cx1 - TileMap.size, this.cy1 + 1, 512);
                TileMap.setTileTypeAt(this.cx1 - TileMap.size, this.cy1 - 2, 512);
            }
            if (TileMap.tileTypeAt(this.cx1 + TileMap.size, this.cy1 + 1, 512)) {
                TileMap.setTileTypeAt(this.cx1 + TileMap.size, this.cy1 + 1, 512);
                TileMap.setTileTypeAt(this.cx1 + TileMap.size, this.cy1 - 2, 512);
            }
        }
    }

    public final void itemMonToBag(Message message) {
        try {
            this.readParam(message);
            Char.getMyChar().eff5BuffHp = message.reader().readShort();
            Char.getMyChar().eff5BuffMp = message.reader().readShort();
            int n = message.reader().readUnsignedByte();
            Item item = this.arrItemMounts[n];
            this.arrItemMounts[n].typeUI = 3;
            this.arrItemMounts[n] = null;
            item.indexUI = message.reader().readUnsignedByte();
            this.arrItemBag[item.indexUI] = item;
            if (n == 4) {
                this.bp = false;
                this.bn = false;
                this.bo = false;
                this.bq = false;
            }
            GameScr.cq = false;
            GameScr.gI().setLCR();
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public final void itemBodyToBag(Message message) {
        try {
            this.readParam(message);
            Char.getMyChar().eff5BuffHp = message.reader().readShort();
            Char.getMyChar().eff5BuffMp = message.reader().readShort();
            Item item = this.arrItemBody[message.reader().readUnsignedByte()];
            this.arrItemBody[message.reader().readUnsignedByte()].typeUI = 3;
            if (item.indexUI == 1) {
                this.weapon = (short)15;
            } else if (item.indexUI == 2) {
                this.setDefaultBody();
            } else if (item.indexUI == 6) {
                this.setDefaultLeg();
            }
            this.arrItemBody[item.indexUI] = null;
            item.indexUI = message.reader().readUnsignedByte();
            Char.getMyChar().head = message.reader().readShort();
            this.arrItemBag[item.indexUI] = item;
            GameScr.gI().b = null;
            GameScr.gI().a = null;
            GameScr.gI().setLCR();
        }
        catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("Char.itemBodyToBag()");
        }
    }

    public final void itemBagToBox(Message message) {
        try {
            int n = message.reader().readUnsignedByte();
            int n2 = message.reader().readUnsignedByte();
            Item item = this.arrItemBag[n];
            if (item != null) {
                if (item.template.type == 16) {
                    GameScr.mpPotion -= item.quantity;
                }
                if (item.template.type == 17) {
                    GameScr.hpPotion -= item.quantity;
                }
                this.arrItemBag[n] = null;
                if (this.arrItemBox[n2] == null) {
                    item.indexUI = n2;
                    item.typeUI = 4;
                    this.arrItemBox[n2] = item;
                } else {
                    this.arrItemBox[n2].quantity += item.quantity;
                }
            }
            GameScr.gI().b = null;
            GameScr.gI().a = null;
            GameScr.gI().updateKeyBuyItemUI();
        }
        catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("Char.itemBagToBox()");
        }
    }

    public final void itemBoxToBag(Message message) {
        try {
            int n = message.reader().readUnsignedByte();
            int n2 = message.reader().readUnsignedByte();
            Item item = this.arrItemBox[n];
            if (item != null) {
                if (item.template.type == 16) {
                    GameScr.mpPotion += item.quantity;
                }
                if (item.template.type == 17) {
                    GameScr.hpPotion += item.quantity;
                }
                this.arrItemBox[n] = null;
                if (this.arrItemBag[n2] == null) {
                    item.indexUI = n2;
                    item.typeUI = 3;
                    this.arrItemBag[n2] = item;
                } else {
                    this.arrItemBag[n2].quantity += item.quantity;
                }
            }
            GameScr.gI().b = null;
            GameScr.gI().a = null;
            GameScr.gI().updateKeyBuyItemUI();
        }
        catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("Char.itemBoxToBag()");
        }
    }

    public static void crystalCollect(Message message, boolean bl) {
        try {
            int n;
            for (n = 0; n < GameScr.bz.length; ++n) {
                GameScr.bz[n] = null;
            }
            n = message.reader().readByte();
            Item item = new Item();
            new Item().typeUI = 3;
            item.indexUI = message.reader().readByte();
            item.template = ItemTemplates.getPart(message.reader().readShort());
            item.isLock = message.reader().readBoolean();
            item.isExpires = message.reader().readBoolean();
            item.quantity = 1;
            if (bl) {
                Char.getMyChar().xu = message.reader().readInt();
            } else {
                Char.getMyChar().yen = message.reader().readInt();
                try {
                    Char.getMyChar().xu = message.reader().readInt();
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            GameScr.bz[0] = item;
            GameScr.fi = GameScr.ad[53];
            GameScr.fh = 0;
            GameScr.gI().b = null;
            GameScr.gI().a = null;
            GameScr.gI().updateCommandForUI();
            GameCanvas.readPart();
            if (n == 1) {
                InfoMe.addInfo(TextGame.ep + " " + item.template.name);
            } else {
                InfoMe.addInfo(TextGame.eo + " " + ItemTemplates.getPart((short)((short)(item.template.id + 1))).name + " " + TextGame.er + " " + item.template.name, 25, mFont.l);
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("Char.itemBagToBox()");
        }
    }

    private static void kickOption(Item item, int n) {
        int n2 = 0;
        if (item != null && item.options != null) {
            for (int i = 0; i < item.options.size(); ++i) {
                ItemOption itemOption = (ItemOption)item.options.elementAt(i);
                ((ItemOption)item.options.elementAt(i)).b = 0;
                if (itemOption.c.c == 2) {
                    if (n2 >= n) continue;
                    itemOption.b = 1;
                    ++n2;
                    continue;
                }
                if (itemOption.c.c == 3 && item.upgrade >= 4) {
                    itemOption.b = 1;
                    continue;
                }
                if (itemOption.c.c == 4 && item.upgrade >= 8) {
                    itemOption.b = 1;
                    continue;
                }
                if (itemOption.c.c == 5 && item.upgrade >= 12) {
                    itemOption.b = 1;
                    continue;
                }
                if (itemOption.c.c == 6 && item.upgrade >= 14) {
                    itemOption.b = 1;
                    continue;
                }
                if (itemOption.c.c != 7 || item.upgrade < 16) continue;
                itemOption.b = 1;
            }
        }
    }

    public final void updateKickOption() {
        int n = 2;
        int n2 = 2;
        int n3 = 2;
        if (this.arrItemBody[0] == null) {
            --n;
        }
        if (this.arrItemBody[6] == null) {
            --n;
        }
        if (this.arrItemBody[5] == null) {
            --n;
        }
        Char.kickOption(this.arrItemBody[0], n);
        Char.kickOption(this.arrItemBody[6], n);
        Char.kickOption(this.arrItemBody[5], n);
        if (this.arrItemBody[2] == null) {
            --n2;
        }
        if (this.arrItemBody[8] == null) {
            --n2;
        }
        if (this.arrItemBody[7] == null) {
            --n2;
        }
        Char.kickOption(this.arrItemBody[2], n2);
        Char.kickOption(this.arrItemBody[8], n2);
        Char.kickOption(this.arrItemBody[7], n2);
        if (this.arrItemBody[4] == null) {
            --n3;
        }
        if (this.arrItemBody[3] == null) {
            --n3;
        }
        if (this.arrItemBody[9] == null) {
            --n3;
        }
        if (this.arrItemBody[1] != null) {
            if (this.arrItemBody[1].sys == this.getSys()) {
                if (this.arrItemBody[1].options != null) {
                    for (n = 0; n < this.arrItemBody[1].options.size(); ++n) {
                        ItemOption itemOption = (ItemOption)this.arrItemBody[1].options.elementAt(n);
                        if (itemOption.c.c != 2) continue;
                        itemOption.b = 1;
                    }
                }
            } else if (this.arrItemBody[1].options != null) {
                for (n = 0; n < this.arrItemBody[1].options.size(); ++n) {
                    ItemOption itemOption = (ItemOption)this.arrItemBody[1].options.elementAt(n);
                    if (itemOption.c.c != 2) continue;
                    itemOption.b = 0;
                }
            }
        }
        Char.kickOption(this.arrItemBody[4], n3);
        Char.kickOption(this.arrItemBody[3], n3);
        Char.kickOption(this.arrItemBody[9], n3);
    }

    public final void doInjure(int n, int n2, boolean bl, int n3) {
        this.cHP -= n;
        this.cMP -= n2;
        if (!this.bk) {
            this.cHP = this.cHpNew;
        }
        if (this.cHP < 0) {
            this.cHP = 0;
        }
        if (this.cMP < 0) {
            this.cMP = 0;
        }
        if (this.cHP < 1 && this.statusMe != 14 && this.statusMe != 5) {
            this.cHP = 1;
        }
        if (n <= 0) {
            if (this.bk) {
                GameScr.startFlyText("", this.cx1, this.cy1 - this.bg, 0, -2, 7);
            } else {
                GameScr.startFlyText("", this.cx1, this.cy1 - this.bg, 0, -2, 4);
            }
        } else {
            GameScr.startFlyText("-" + n, this.cx1, this.cy1 - this.bg, 0, -2, 0);
        }
        if (n > 0) {
            this.hk = (byte)4;
        }
        if (bl) {
            if (n3 == 114) {
                ServerEffect.addServerEffect(32, this.cx1, this.cy1 - this.bi, 1);
                return;
            }
            if (n3 == 115) {
                ServerEffect.addServerEffect(85, this.cx1, this.cy1, 1);
                return;
            }
            if (n3 == 139) {
                GameScr.ez = 1;
                GameScr.fa = 0;
                ServerEffect.addServerEffect(91, this, 2);
                return;
            }
            if (n3 == 144) {
                ServerEffect.addServerEffect(91, this, 1);
                return;
            }
        }
    }

    private void startDie(short s, short s2) {
        if (this.bk) {
            eh = true;
            for (int i = 0; i < GameScr.vCharInMap.size(); ++i) {
                ((Char)GameScr.vCharInMap.elementAt((int)i)).dc = -9999;
            }
        }
        this.statusMe = 5;
        this.fq = s;
        this.fr = s2;
        this.m = 0;
        this.cHP = 0;
        this.db = -9999;
        this.dc = -9999;
    }

    public final void waitToDie(short s, short s2) {
        this.fh = s;
        this.fi = s2;
    }

    private void changeStatusStand() {
        this.fn = 0;
        this.statusMe = 1;
        this.dz = System.currentTimeMillis();
    }

    public final void liveFromDead() {
        this.cHP = this.cMaxHP;
        this.cMP = this.cMaxMP;
        this.changeStatusStand();
        this.fr = 0;
        this.fq = 0;
        this.m = 0;
        ServerEffect.addServerEffect(20, this, 2);
        GameScr.gI().b = null;
    }

    public final boolean doUsePotion(int n) {
        if (this.arrItemBag == null) {
            return false;
        }
        for (int i = 0; i < this.arrItemBag.length; ++i) {
            if (this.arrItemBag[i] == null || this.arrItemBag[i].template.type != n || this.arrItemBag[i].template.level > Char.myChar.cLevel) continue;
            Service.gI().useItem(i);
            return true;
        }
        return false;
    }

    private static boolean isLang() {
        return TileMap.mapID == 1 || TileMap.mapID == 27 || TileMap.mapID == 72 || TileMap.mapID == 10 || TileMap.mapID == 17 || TileMap.mapID == 22 || TileMap.mapID == 32 || TileMap.mapID == 38 || TileMap.mapID == 43 || TileMap.mapID == 48;
    }

    public final boolean isMeCanAttackOtherPlayer(Char char_) {
        block7: {
            block10: {
                block9: {
                    block8: {
                        block6: {
                            if (char_ != null && char_.isNhanban) {
                                return false;
                            }
                            if (char_ == null || Char.getMyChar().myskill == null || Char.getMyChar().myskill.template.type == 2 || Char.getMyChar().myskill.template.type == 3 || Char.getMyChar().myskill.template.type == 4 && char_.statusMe != 14 && char_.statusMe != 5) {
                                return false;
                            }
                            if ((Char.getMyChar().cTypePk != 7 || char_.cTypePk != 6 && char_.cTypePk != 4 && char_.cTypePk != 5) && (Char.getMyChar().cTypePk != 6 || char_.cTypePk != 7 && char_.cTypePk != 4 && char_.cTypePk != 5) && (Char.getMyChar().cTypePk != 4 || char_.cTypePk != 7 && char_.cTypePk != 5 && char_.cTypePk != 6) && (Char.getMyChar().cTypePk != 5 || char_.cTypePk != 7 && char_.cTypePk != 4 && char_.cTypePk != 6)) break block6;
                            Char.getMyChar();
                            if (!Char.isTeam(char_) && !Char.isLang()) break block7;
                        }
                        if (char_.cTypePk != 3) break block8;
                        Char.getMyChar();
                        if (!Char.isTeam(char_) && !Char.isLang()) break block7;
                    }
                    if (Char.getMyChar().cTypePk != 3) break block9;
                    Char.getMyChar();
                    if (!Char.isTeam(char_) && !Char.isLang()) break block7;
                }
                if (Char.getMyChar().cTypePk != 1 || char_.cTypePk != 1) break block10;
                Char.getMyChar();
                if (!Char.isTeam(char_) && !Char.isLang()) break block7;
            }
            if (!(Char.getMyChar().db >= 0 && Char.getMyChar().db == char_.idChar || Char.getMyChar().dc >= 0 && Char.getMyChar().dc == char_.idChar && !Char.isLang() || char_.dc >= 0 && char_.dc == Char.getMyChar().idChar && !Char.isLang())) {
                return false;
            }
        }
        return char_.statusMe != 14 && char_.statusMe != 5;
    }

    private static boolean isTeam(Char char_) {
        for (int i = 0; i < GameScr.vParty.size(); ++i) {
            Party party = (Party)GameScr.vParty.elementAt(i);
            if (char_.idChar != party.a) continue;
            return true;
        }
        return false;
    }

    public static void clearTask() {
        Char.getMyChar().callEffTask(21);
        Char.getMyChar().ca = null;
        for (int i = 0; i < Char.getMyChar().arrItemBag.length; ++i) {
            if (Char.getMyChar().arrItemBag[i] == null || Char.getMyChar().arrItemBag[i].template.type != 25 && Char.getMyChar().arrItemBag[i].template.type != 23 && Char.getMyChar().arrItemBag[i].template.type != 24) continue;
            Char.getMyChar().arrItemBag[i] = null;
        }
        Npc.phong_ae();
    }

    public static int getCT() {
        if (dy >= 4000) {
            return 4;
        }
        if (dy >= 1500) {
            return 3;
        }
        if (dy >= 600) {
            return 2;
        }
        return dy >= 200 ? 1 : 0;
    }

    public final boolean isHumanz() {
        return this.isHuman;
    }

    public final boolean isNhanbanz() {
        return this.isNhanban;
    }

    public final void update_No() {
        this.jo = (int[][])CharPartInfo.h.conskey(String.valueOf(this.arrItemMounts[4].template.id));
    }

    public final boolean isHaveNewMount() {
        if (this.ID_HORSE > -1) {
            return false;
        }
        return this.arrItemMounts != null && this.arrItemMounts[4] != null && this.arrItemMounts[4].template != null && this.arrItemMounts[4].template.id != 443 && this.arrItemMounts[4].template.id != 523 && this.arrItemMounts[4].template.id != 485 && this.arrItemMounts[4].template.id != 524;
    }

    private void updNewMount() {
        if (this.ID_HORSE <= -1 && this.bq && this.jo != null) {
            ++this.jp;
            if (this.bp) {
                this.jq = 5;
            } else if (this.statusMe != 1 && this.statusMe != 6) {
                if (this.statusMe != 2 && this.statusMe != 10) {
                    if (this.statusMe == 3) {
                        this.jq = 2;
                    } else if (this.statusMe == 4) {
                        this.jq = 3;
                    } else if (this.statusMe == 14) {
                        this.jq = 4;
                    }
                } else {
                    this.jq = 1;
                    int n = this.jo[this.jq].length / 3;
                    this.jr = this.jp < n ? 0 : (this.jp < n << 1 ? 1 : 2);
                }
            } else {
                this.jq = 0;
                int n = this.jp = GameCanvas.w % 20 > 12 ? 1 : 0;
                if (this.ID_PP > -1) {
                    this.jp = this.bm;
                }
                this.jr = this.jp;
            }
            if (this.jp > this.jo[this.jq].length - 1) {
                this.jp = 0;
            }
        }
    }

    private void paintBehindNewMount(mGraphics mGraphics2) {
        int n = 2;
        if (this.cdir == 1) {
            n = 0;
        }
        SmallImage.drawSmallImage(mGraphics2, this.jo[this.jq][this.jp], this.cx1, this.cy1, n, 33);
    }

    private void paintCharPart(mGraphics mGraphics2, Part part, Part part2, int[] nArray) {
        int n = 2;
        int n2 = 24;
        if (this.cdir == 1) {
            n = 0;
            n2 = 0;
        }
        if (part != null) {
            SmallImage.drawSmallImage(mGraphics2, part.a[Char.ea[this.bm][3][0]].a, this.cx1 + (ea[this.bm][3][1] + part.a[Char.ea[this.bm][3][0]].b) * this.cdir, this.cy1 - ea[this.bm][3][2] + part.a[Char.ea[this.bm][3][0]].c - 10 + this.jr, n, n2);
        }
        if (nArray != null && this.ID_PP == -1) {
            SmallImage.drawSmallImage(mGraphics2, nArray[this.dg], this.cx1 + this.ht + (this.hp + -7) * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 19 + this.hq + this.jr, n, 17);
        }
        int n3 = -4;
        if (this.cdir == 1) {
            n3 = 4;
        }
        SmallImage.drawSmallImage(mGraphics2, this.jo[this.jq][this.jp], this.cx1, this.cy1, n, 33);
        if (this.ID_Body > -1) {
            this.paintBody(mGraphics2, this.cx1 + n3 + this.getxs(), this.cy1 - 18 + this.jr - this.getys(), 1);
        } else {
            SmallImage.drawSmallImage(mGraphics2, this.getBodyPaintId(), this.cx1 + this.ht + this.hp * this.cdir, this.cy1 - SmallImage.getHeight(this.getLegId()) - 9 + this.hq + this.jr, n, 33);
        }
        if (this.ID_HAIR > -1) {
            this.paintHair(mGraphics2, this.cx1 + n3 + this.getxs(), this.cy1 - 18 + this.jr - this.getys(), 1);
        } else {
            SmallImage.drawSmallImage(mGraphics2, this.getHeadId(), this.cx1 + this.ht + this.hn * this.cdir, this.cy1 - ea[0][0][2] + part2.a[Char.ea[0][0][0]].c - 12 + this.ho + this.jr, n, 17);
        }
        if (this.ID_MAT_NA > -1) {
            this.paintMatna(mGraphics2, this.cx1 + n3 + this.getxs(), this.cy1 - 18 + this.jr - this.getys(), 1);
        }
    }

    public final void setThoiTrang(short[] sArray) {
        if (Log.FASHION) {
            Log.fashion("setThoiTrang idChar=" + this.idChar + " [hair,body,leg,wea,pp,name,horse,rank,matna,bienhinh]=" + sArray[0] + "," + sArray[1] + "," + sArray[2] + "," + sArray[3] + "," + sArray[4] + "," + sArray[5] + "," + sArray[6] + "," + sArray[7] + "," + sArray[8] + "," + sArray[9]);
        }
        this.ID_HAIR = sArray[0];
        this.ID_Body = sArray[1];
        this.ID_LEG = sArray[2];
        this.ID_WEA_PONE = sArray[3];
        this.ID_PP = sArray[4];
        this.ID_NAME = sArray[5];
        this.ID_HORSE = sArray[6];
        this.ID_RANK = sArray[7];
        this.ID_MAT_NA = sArray[8];
        this.ID_Bien_Hinh = sArray[9];
        this.ColorName = 0;
        if (this.ID_NAME > 3000) {
            this.ColorName = (byte)(this.ID_NAME - 3000);
            this.ID_NAME = (short)-1;
        }
    }

    public static boolean isMoveBlockedByEffect() {
        Char char_ = Char.getMyChar();
        for (int i = 0; i < char_.by.size(); ++i) {
            Effect effect = (Effect)char_.by.elementAt(i);
            if (effect == null || effect.e.a != 6 && effect.e.a != 18) continue;
            return true;
        }
        return false;
    }

    public static boolean move(int n, int n2) {
        int n3;
        if (Char.isMoveBlockedByEffect()) {
            if (Log.isBuffMoveTraceThread()) {
                Log.buff("[QTRACE] " + Log.buffMoveLabel() + " MOVE BO: bi khoa hieu ung 6/18");
            }
            return false;
        }
        Char char_ = Char.getMyChar();
        boolean bl = Log.isBuffMoveTraceThread();
        if (bl) {
            Log.buff("[QTRACE] " + Log.buffMoveLabel() + " MOVE ENTER from=(" + char_.cx1 + "," + char_.cy1 + ") target=(" + n + "," + n2 + ") map=" + TileMap.mapID + " khu=" + TileMap.zoneID + " targetMask=" + TileMap.tileTypeAtPixel(n, n2 - 16));
        }
        if (n == -1) {
            n = char_.cx1;
        }
        if (n2 == -1) {
            n2 = char_.cy1;
        }
        if (n == char_.cx1 && n2 == char_.cy1) {
            if (bl) {
                Log.buff("[QTRACE] " + Log.buffMoveLabel() + " MOVE NOOP");
            }
            return false;
        }
        int n4 = TileMap.mapGeneration;
        int n5 = 0;
        int n6 = char_.cx1;
        int n7 = n3 = TileMap.tileTypeAt(n, n2 - 12, 64) ? TileMap.tileYofPixel(n2) - 24 : n2;
        if (n > n6) {
            while ((n6 += 50) < n) {
                int n8 = TileMap.findFreeY(n6, n3);
                if (bl) {
                    Log.buff("[QTRACE] " + Log.buffMoveLabel() + " STEP x=" + n6 + " baseY=" + n3 + " sendY=" + n8 + " mask=" + TileMap.tileTypeAtPixel(n6, n8 - 16));
                }
                if (n4 != TileMap.mapGeneration) {
                    return false;
                }
                Service.gI().charMove(n6, n8);
                ++n5;
            }
        } else {
            while ((n6 -= 50) > n) {
                int n9 = TileMap.findFreeY(n6, n3);
                if (bl) {
                    Log.buff("[QTRACE] " + Log.buffMoveLabel() + " STEP x=" + n6 + " baseY=" + n3 + " sendY=" + n9 + " mask=" + TileMap.tileTypeAtPixel(n6, n9 - 16));
                }
                if (n4 != TileMap.mapGeneration) {
                    return false;
                }
                Service.gI().charMove(n6, n9);
                ++n5;
            }
        }
        if (n4 != TileMap.mapGeneration) {
            return false;
        }
        if (bl) {
            Log.buff("[QTRACE] " + Log.buffMoveLabel() + " FINAL#1 send=(" + n + "," + n2 + ") mask=" + TileMap.tileTypeAtPixel(n, n2 - 16));
        }
        Service.gI().charMove(n, n2);
        if (n4 != TileMap.mapGeneration) {
            return false;
        }
        if (bl) {
            Log.buff("[QTRACE] " + Log.buffMoveLabel() + " FINAL#2 send=(" + n + "," + n2 + ")");
        }
        Service.gI().charMove(n, n2);
        if (n4 != TileMap.mapGeneration) {
            return false;
        }
        char_.gi = System.currentTimeMillis();
        char_.cx1 = char_.eb = n;
        char_.cy1 = char_.ec = n2;
        if (bl) {
            Log.buff("[QTRACE] " + Log.buffMoveLabel() + " FINAL#3 local=(" + char_.cx1 + "," + char_.cy1 + ")");
        }
        Service.gI().charMove(char_.cx1, char_.cy1);
        return true;
    }

    public static boolean moveToNearStand(int n, int n2) {
        int[] nArray;
        if (n == -1) {
            n = Char.myChar.cx1;
        }
        if (n2 == -1) {
            n2 = Char.myChar.cy1;
        }
        return !TileMap.findNearStand(n, n2, nArray = new int[2]) ? false : Char.move(nArray[0], nArray[1]);
    }

    public static void moveStepTo(int n, int n2) {
        int n3;
        if (Char.isMoveBlockedByEffect()) {
            return;
        }
        int n4 = TileMap.mapGeneration;
        int n5 = Res.abs(n - Char.myChar.cx1) / 50;
        int n6 = Res.abs(n2 - Char.myChar.cy1) / 10;
        int n7 = Char.myChar.cx1;
        int n8 = Char.myChar.cy1;
        if (n6 < 3) {
            if (n4 != TileMap.mapGeneration) {
                return;
            }
            n8 = n2 - 60;
            Service.gI().charMove(Char.myChar.cx1, n8);
            n6 = 3;
        }
        for (n3 = 0; n3 < n5; ++n3) {
            n7 = n > Char.myChar.cx1 ? (n7 += 50) : (n7 -= 50);
            if (n4 != TileMap.mapGeneration) {
                return;
            }
            Service.gI().charMove(n7, n8);
        }
        if (n4 != TileMap.mapGeneration) {
            return;
        }
        Service.gI().charMove(n, n8);
        for (n3 = 0; n3 < n6; ++n3) {
            n8 = n2 > Char.myChar.cy1 ? (n8 += 10) : (n8 -= 10);
            if (n4 != TileMap.mapGeneration) {
                return;
            }
            Service.gI().charMove(n, n8);
        }
        if (n4 != TileMap.mapGeneration) {
            return;
        }
        Service.gI().charMove(n, n2);
        Char.myChar.gi = System.currentTimeMillis();
        Char.myChar.cx1 = Char.myChar.eb = n;
        Char.myChar.cy1 = Char.myChar.ec = n2;
        Service.gI().charMove(Char.myChar.cx1, Char.myChar.cy1);
    }

    public static TaskOrder get_nvhn(int n) {
        for (int i = 0; i < Char.getMyChar().dw.size(); ++i) {
            TaskOrder taskOrder = (TaskOrder)Char.getMyChar().dw.elementAt(i);
            if (taskOrder == null || taskOrder.a != n) continue;
            return taskOrder;
        }
        return null;
    }

    static {
        dunghp = true;
        dungmp = true;
        dungthucan = true;
        ds = 50;
        dt = 20;
        du = 50;
        ea = new int[][][]{new int[][]{{0, -10, 32}, {1, -7, 7}, {1, -11, 15}, {1, -9, 45}}, new int[][]{{0, -10, 33}, {1, -7, 7}, {1, -11, 16}, {1, -9, 46}}, new int[][]{{1, -10, 33}, {2, -10, 11}, {2, -9, 16}, {1, -12, 49}}, new int[][]{{1, -10, 32}, {3, -11, 9}, {3, -11, 16}, {1, -13, 47}}, new int[][]{{1, -10, 34}, {4, -9, 9}, {4, -8, 16}, {1, -12, 47}}, new int[][]{{1, -10, 34}, {5, -11, 11}, {5, -10, 17}, {1, -13, 49}}, new int[][]{{1, -10, 33}, {6, -9, 9}, {6, -8, 16}, {1, -12, 47}}, new int[][]{{0, -9, 36}, {7, -5, 15}, {7, -10, 21}, {1, -8, 49}}, new int[][]{{4, -13, 26}, new int[3], new int[3], new int[3]}, new int[][]{{5, -13, 25}, new int[3], new int[3], new int[3]}, new int[][]{{6, -12, 26}, new int[3], new int[3], new int[3]}, new int[][]{{7, -13, 25}, new int[3], new int[3], new int[3]}, new int[][]{{0, -9, 35}, {8, -4, 13}, {8, -14, 27}, {1, -9, 49}}, new int[][]{{0, -9, 31}, {9, -11, 8}, {10, -10, 17}, new int[3]}, new int[][]{{2, -7, 33}, {9, -11, 8}, {11, -8, 15}, new int[3]}, new int[][]{{2, -8, 32}, {9, -11, 8}, {12, -8, 14}, new int[3]}, new int[][]{{2, -7, 32}, {9, -11, 8}, {13, -12, 15}, new int[3]}, new int[][]{{0, -11, 31}, {9, -11, 8}, {14, -15, 18}, new int[3]}, new int[][]{{2, -9, 32}, {9, -11, 8}, {15, -13, 19}, new int[3]}, new int[][]{{2, -9, 31}, {9, -11, 8}, {16, -7, 22}, new int[3]}, new int[][]{{2, -9, 32}, {9, -11, 8}, {17, -11, 18}, new int[3]}, new int[][]{{3, -12, 34}, {8, -4, 13}, {8, -15, 25}, {1, -10, 46}}, new int[][]{{0, -9, 32}, {8, -4, 9}, {10, -10, 18}, new int[3]}, new int[][]{{2, -7, 34}, {8, -4, 9}, {11, -8, 16}, new int[3]}, new int[][]{{2, -8, 33}, {8, -4, 9}, {12, -8, 15}, new int[3]}, new int[][]{{2, -7, 33}, {8, -4, 9}, {13, -12, 16}, new int[3]}, new int[][]{{0, -11, 32}, {7, -5, 9}, {14, -15, 19}, new int[3]}, new int[][]{{2, -9, 33}, {7, -5, 9}, {15, -13, 20}, new int[3]}, new int[][]{{2, -9, 32}, {7, -5, 9}, {16, -7, 23}, new int[3]}, new int[][]{{2, -9, 33}, {7, -5, 9}, {17, -11, 19}, new int[3]}};
        autocl = false;
        quaithuong = true;
        quaitinhanh = true;
        quaithulinh = true;
        nepk = true;
        chuyenmap = true;
        danhtheonhom = true;
        santatl = true;
        tusathetmp = true;
        automuathucan = true;
        nhat_hpmp = true;
        lv_hpmp = 30;
        lv_da = 5;
        nhat_yen = true;
        lv_luyenda = 7;
        remap = true;
        reconnect = true;
        dung_pthan = false;
        AutoUtil.loadSetting();
        gj = true;
        en = new byte[]{0, 0, 0, -1, -1, -1, -2, -2, -2, -1, -1, -1};
        gs = (short)250;
        hl = new mHashtable();
        is = new mFont[]{mFont.i, mFont.h, mFont.c, mFont.d};
        fg = false;
    }
}

