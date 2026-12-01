package nso.world;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Image;
import nso.GameMidlet;
import nso.effect.AnimateEffect;
import nso.effect.Effect2;
import nso.app.GameCanvas;
import nso.auto.Auto;
import nso.auto.AutoUtil;
import nso.auto.Code;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.model.Item;
import nso.model.Party;
import nso.model.TaskOrder;
import nso.model.Waypoint;
import nso.protocol.Service;
import nso.screen.GameScr;
import nso.util.Log;
import nso.util.MyHashtable;
import nso.util.MyVector;
import nso.util.Res;

public final class TileMap {
   public static int tmw;
   public static int tmh;
   public static int pxw;
   public static int pxh;
   public static int tileID;
   public static char[] maps;
   public static int[] types;
   private static Image imgTileSmall;
   private static Image imgMiniMap;
   public static Image imgWaterfall;
   private static Image imgTopWaterfall;
   private static Image imgWaterflow;
   private static Image imgLeaf;
   private static Image imgflowRiver;
   private static Image ak;
   public static byte size = 24;
   private static int dbx;
   private static int fx;
   public static String mapName1 = null;
   public static String mapName = "";
   public static byte zoneID;
   public static byte versionMap;
   public static byte bgID;
   public static short mapID;
   private static int ap;
   private static int aq;
   private static int ar;
   private static int as;
   private static int at;
   private static int au;
   private static int av;
   private static int aw;
   public static int wMiniMap;
   public static int hMiniMap;
   public static int posMiniMapX;
   public static int posMiniMapY;
   public static Vector t = new Vector();
   public static String[] u;
   public static MyHashtable v = new MyHashtable();
   public static MyHashtable w = new MyHashtable();
   private static int ax;
   public static int sizeMiniMap = 2;
   public static int y;
   public static int aa;
   public static int ac;
   public static int ad;
   private static int[] ay = new int[]{5257738, 8807192};
   private static short[][] az = new short[160][];
   private static boolean[] ba = new boolean[160];
   private static int[] bb = new int[160];
   private static short[] bc = new short[160];
   public static int phong_ad = -1;
   public static boolean phong_ae = false;
   public static volatile int mapGeneration = 0;
   public static boolean phong_af = false;
   private static Object bd = new Object();
   private static byte[][] be = new byte[160][];
   private static Image[] bf;
   private static Image[] bg;
   public static final int NM_UNCHANGED = 0;
   public static final int NM_EXPECTED = 1;
   public static final int NM_WRONG_MAP = 2;
   private static Hashtable hopFailCount = new Hashtable();
   private static Hashtable deniedEdgeTask = new Hashtable();
   public static volatile long mapDeniedAt = 0L;
   private static boolean bfsIgnoreGate = false;
   private static int lastGoMapTarget = -1;
   private static long remapOkMs = 0L;
   private static int remapOkTarget = -1;
   private static int bounceStreak = 0;

   public static void setPosMiniMap(int var0, int var1, int var2, int var3) {
      wMiniMap = var2;
      hMiniMap = var3;
      posMiniMapX = var0;
      posMiniMapY = var1;
   }

   public static void updateMiniMap() {
      at = Char.getMyChar().cx1 / 12;
      ap = Char.getMyChar().cy1 / 12;
      if (at > tmw * sizeMiniMap - wMiniMap / 2) {
         at = tmw * sizeMiniMap - wMiniMap;
      } else if (at < wMiniMap / 2) {
         at = 0;
      } else {
         at = at - wMiniMap / 2;
      }

      if (ap < hMiniMap / 2) {
         ap = 0;
      } else {
         ap = ap - hMiniMap / 2;
      }

      if (ap > tmh * sizeMiniMap - hMiniMap) {
         ap = tmh * sizeMiniMap - hMiniMap;
      }
   }

   public static void updateCmMiniMap() {
      if (tmw * sizeMiniMap >= wMiniMap || tmh * sizeMiniMap >= hMiniMap) {
         if (aq != ap) {
            as = ap - aq << 2;
            ar = ar + as;
            aq = aq + (ar >> 4);
            ar &= 15;
         }

         if (au != at) {
            aw = at - au << 2;
            av = av + aw;
            au = au + (av >> 4);
            av &= 15;
         }
      }
   }

   public static void freeTilemap() {
      imgTileSmall = null;
      System.gc();
   }

   public static final void loadTileImage() {
      if (imgflowRiver == null) {
         imgflowRiver = GameCanvas.loadImage("/t/uwt.png");
      }

      if (imgTopWaterfall == null) {
         imgTopWaterfall = GameCanvas.loadImage("/t/wtf.png");
      }

      if (imgWaterflow == null) {
         imgWaterflow = GameCanvas.loadImage("/t/twtf.png");
      }

      if (imgLeaf == null) {
         imgLeaf = GameCanvas.loadImage("/t/wts.png");
      }

      if (ak == null) {
         ak = GameCanvas.loadImage("/t/wts1.png");
      }

      System.gc();
   }

    public static void loadMap(int n) {
        pxh = tmh * size;
        pxw = tmw * size;
        try {
            for (int i = 0; i < tmw * tmh; ++i) {
                if (v != null && v.getValue(String.valueOf(i)) != null) {
                    int n2 = i;
                    types[n2] = types[n2] | 2;
                }
                if (n == 4) {
                    if (maps[i] == '\u0001' || maps[i] == '\u0002' || maps[i] == '\u0003' || maps[i] == '\u0004' || maps[i] == '\u0005' || maps[i] == '\u0006' || maps[i] == '\t' || maps[i] == '\n' || maps[i] == 'O' || maps[i] == 'P' || maps[i] == '\r' || maps[i] == '\u000e' || maps[i] == '+' || maps[i] == ',' || maps[i] == '-' || maps[i] == '2') {
                        int n3 = i;
                        types[n3] = types[n3] | 2;
                    }
                    if (maps[i] == '\t' || maps[i] == '\u000b') {
                        int n4 = i;
                        types[n4] = types[n4] | 4;
                    }
                    if (maps[i] == '\n' || maps[i] == '\f') {
                        int n5 = i;
                        types[n5] = types[n5] | 8;
                    }
                    if (maps[i] == '\r' || maps[i] == '\u000e') {
                        int n6 = i;
                        types[n6] = types[n6] | 0x400;
                    }
                    if (maps[i] == 'L' || maps[i] == 'M') {
                        int n7 = i;
                        types[n7] = types[n7] | 0x40;
                        if (maps[i] == 'N') {
                            int n8 = i;
                            types[n8] = types[n8] | 0x1000;
                        }
                    }
                }
                if (n == 1) {
                    if (maps[i] == '\u0016') {
                        ax = maps[i] - '\u0001';
                    }
                    if (maps[i] == '\u0001' || maps[i] == '\u0002' || maps[i] == '\u0003' || maps[i] == '\u0004' || maps[i] == '\u0005' || maps[i] == '\u0006' || maps[i] == '\u0007' || maps[i] == '$' || maps[i] == '%' || maps[i] == '6' || maps[i] == '[' || maps[i] == '\\' || maps[i] == ']' || maps[i] == '^' || maps[i] == 'I' || maps[i] == 'J' || maps[i] == 'a' || maps[i] == 'b' || maps[i] == 't' || maps[i] == 'u' || maps[i] == 'v' || maps[i] == 'x' || maps[i] == '=') {
                        int n9 = i;
                        types[n9] = types[n9] | 2;
                    }
                    if (maps[i] == '\u0002' || maps[i] == '\u0003' || maps[i] == '\u0004' || maps[i] == '\u0005' || maps[i] == '\u0006' || maps[i] == '\u0014' || maps[i] == '\u0015' || maps[i] == '\u0016' || maps[i] == '\u0017' || maps[i] == '$' || maps[i] == '%' || maps[i] == '&' || maps[i] == '\'' || maps[i] == '=') {
                        int n10 = i;
                        types[n10] = types[n10] | 0x1000;
                    }
                    if (maps[i] == '\b' || maps[i] == '\t' || maps[i] == '\n' || maps[i] == '\f' || maps[i] == '\r' || maps[i] == '\u000e' || maps[i] == '\u001e') {
                        int n11 = i;
                        types[n11] = types[n11] | 0x10;
                    }
                    if (maps[i] == '\u0011') {
                        int n12 = i;
                        types[n12] = types[n12] | 0x20;
                    }
                    if (maps[i] == '\u0012') {
                        int n13 = i;
                        types[n13] = types[n13] | 0x80;
                    }
                    if (maps[i] == '%' || maps[i] == '&' || maps[i] == '=') {
                        int n14 = i;
                        types[n14] = types[n14] | 4;
                    }
                    if (maps[i] == '$' || maps[i] == '\'' || maps[i] == '=') {
                        int n15 = i;
                        types[n15] = types[n15] | 8;
                    }
                    if (maps[i] == '\u0013') {
                        int n16 = i;
                        types[n16] = types[n16] | 0x40;
                        if ((types[i - tmw] & 0x1000) == 4096) {
                            int n17 = i;
                            types[n17] = types[n17] | 0x1000;
                        }
                    }
                    if (maps[i] == '#') {
                        int n18 = i;
                        types[n18] = types[n18] | 0x800;
                    }
                    if (maps[i] == '\u0007') {
                        int n19 = i;
                        types[n19] = types[n19] | 0x400;
                    }
                    if (maps[i] == ' ' || maps[i] == '!' || maps[i] == '\"') {
                        int n20 = i;
                        types[n20] = types[n20] | 0x100;
                    }
                }
                if (n == 2) {
                    if (maps[i] == '\u0016' || maps[i] == 'g' || maps[i] == 'o') {
                        ax = maps[i] - '\u0001';
                    }
                    if (maps[i] == '\u0001' || maps[i] == '\u0002' || maps[i] == '\u0003' || maps[i] == '\u0004' || maps[i] == '\u0005' || maps[i] == '\u0006' || maps[i] == '\u0007' || maps[i] == '$' || maps[i] == '%' || maps[i] == '6' || maps[i] == '=' || maps[i] == 'I' || maps[i] == 'L' || maps[i] == 'M' || maps[i] == 'N' || maps[i] == 'O' || maps[i] == 'R' || maps[i] == 'S' || maps[i] == 'b' || maps[i] == 'c' || maps[i] == 'd' || maps[i] == 'f' || maps[i] == 'g' || maps[i] == 'l' || maps[i] == 'm' || maps[i] == 'n' || maps[i] == 'p' || maps[i] == 'q' || maps[i] == 't' || maps[i] == 'u' || maps[i] == '}' || maps[i] == '~' || maps[i] == '\u007f' || maps[i] == '\u0081' || maps[i] == '\u0082') {
                        int n21 = i;
                        types[n21] = types[n21] | 2;
                    }
                    if (maps[i] == '\u0001' || maps[i] == '\u0003' || maps[i] == '\u0004' || maps[i] == '\u0005' || maps[i] == '\u0006' || maps[i] == '\u0014' || maps[i] == '\u0015' || maps[i] == '\u0016' || maps[i] == '\u0017' || maps[i] == '$' || maps[i] == '%' || maps[i] == '&' || maps[i] == '\'' || maps[i] == '7' || maps[i] == 'm' || maps[i] == 'o' || maps[i] == 'p' || maps[i] == 'q' || maps[i] == 'r' || maps[i] == 's' || maps[i] == 't' || maps[i] == '\u007f' || maps[i] == '\u0081' || maps[i] == '\u0082') {
                        int n22 = i;
                        types[n22] = types[n22] | 0x1000;
                    }
                    if (maps[i] == '\b' || maps[i] == '\t' || maps[i] == '\n' || maps[i] == '\f' || maps[i] == '\r' || maps[i] == '\u000e' || maps[i] == '\u001e' || maps[i] == '\u0087') {
                        int n23 = i;
                        types[n23] = types[n23] | 0x10;
                    }
                    if (maps[i] == '\u0011') {
                        int n24 = i;
                        types[n24] = types[n24] | 0x20;
                    }
                    if (maps[i] == '\u0012') {
                        int n25 = i;
                        types[n25] = types[n25] | 0x80;
                    }
                    if (maps[i] == '=' || maps[i] == '%' || maps[i] == '&' || maps[i] == '\u007f' || maps[i] == '\u0082' || maps[i] == '\u0083') {
                        int n26 = i;
                        types[n26] = types[n26] | 4;
                    }
                    if (maps[i] == '=' || maps[i] == '$' || maps[i] == '\'' || maps[i] == '\u007f' || maps[i] == '\u0081' || maps[i] == '\u0084') {
                        int n27 = i;
                        types[n27] = types[n27] | 8;
                    }
                    if (maps[i] == '\u0013') {
                        int n28 = i;
                        types[n28] = types[n28] | 0x40;
                        if ((types[i - tmw] & 0x1000) == 4096) {
                            int n29 = i;
                            types[n29] = types[n29] | 0x1000;
                        }
                    }
                    if (maps[i] == '\u0086') {
                        int n30 = i;
                        types[n30] = types[n30] | 0x40;
                        if ((types[i - tmw] & 0x1000) == 4096) {
                            int n31 = i;
                            types[n31] = types[n31] | 0x1000;
                        }
                    }
                    if (maps[i] == '#') {
                        int n32 = i;
                        types[n32] = types[n32] | 0x800;
                    }
                    if (maps[i] == '\u0007') {
                        int n33 = i;
                        types[n33] = types[n33] | 0x400;
                    }
                    if (maps[i] == ' ' || maps[i] == '!' || maps[i] == '\"') {
                        int n34 = i;
                        types[n34] = types[n34] | 0x100;
                    }
                    if (maps[i] == '=' || maps[i] == '\u007f') {
                        int n35 = i;
                        types[n35] = types[n35] | 0x2000;
                    }
                }
                if (n != 3) continue;
                if (maps[i] == '\f' || maps[i] == '3' || maps[i] == 'X' || maps[i] == 't' || maps[i] == '\u0080') {
                    ax = maps[i] - '\u0001';
                }
                if (maps[i] == 'm' || maps[i] == 'n') {
                    ax = maps[i];
                }
                if (maps[i] == '\u0001' || maps[i] == '\u0002' || maps[i] == '\u0003' || maps[i] == '\u0004' || maps[i] == '\u0005' || maps[i] == '\u0006' || maps[i] == '\u0007' || maps[i] == '\u000b' || maps[i] == '\u000e' || maps[i] == '\u0011' || maps[i] == '+' || maps[i] == '3' || maps[i] == '?' || maps[i] == 'A' || maps[i] == 'C' || maps[i] == 'D' || maps[i] == 'G' || maps[i] == 'H' || maps[i] == 'S' || maps[i] == 'T' || maps[i] == 'U' || maps[i] == 'W' || maps[i] == '[' || maps[i] == '^' || maps[i] == 'a' || maps[i] == 'b' || maps[i] == 'j' || maps[i] == 'k' || maps[i] == 'o' || maps[i] == 'q' || maps[i] == 'u' || maps[i] == 'v' || maps[i] == 'w' || maps[i] == '}' || maps[i] == '~' || maps[i] == '\u0081' || maps[i] == '\u0082' || maps[i] == '\u0083' || maps[i] == '\u0085' || maps[i] == '\u0088' || maps[i] == '\u008a' || maps[i] == '\u008b' || maps[i] == '\u008e') {
                    int n36 = i;
                    types[n36] = types[n36] | 2;
                }
                if (maps[i] == '|' || maps[i] == 't' || maps[i] == '{' || maps[i] == ',' || maps[i] == '\f' || maps[i] == '\u000f' || maps[i] == '\u0010' || maps[i] == '-' || maps[i] == '\n' || maps[i] == '\t') {
                    int n37 = i;
                    types[n37] = types[n37] | 0x1000;
                }
                if (maps[i] == '\u0017') {
                    int n38 = i;
                    types[n38] = types[n38] | 0x20;
                }
                if (maps[i] == '\u0018') {
                    int n39 = i;
                    types[n39] = types[n39] | 0x80;
                }
                if (maps[i] == '\u0006' || maps[i] == '\u000f' || maps[i] == '3' || maps[i] == '_' || maps[i] == 'a' || maps[i] == 'j' || maps[i] == 'o' || maps[i] == '{' || maps[i] == '}' || maps[i] == '\u008a' || maps[i] == '\u008c') {
                    int n40 = i;
                    types[n40] = types[n40] | 4;
                }
                if (maps[i] == '\u0007' || maps[i] == '\u0010' || maps[i] == '3' || maps[i] == '`' || maps[i] == 'b' || maps[i] == 'k' || maps[i] == 'o' || maps[i] == '|' || maps[i] == '~' || maps[i] == '\u008b' || maps[i] == '\u008d') {
                    int n41 = i;
                    types[n41] = types[n41] | 8;
                }
                if (maps[i] == '\u0019') {
                    int n42 = i;
                    types[n42] = types[n42] | 0x40;
                    if ((types[i - tmw] & 0x1000) == 4096) {
                        int n43 = i;
                        types[n43] = types[n43] | 0x1000;
                    }
                }
                if (maps[i] == '\"') {
                    int n44 = i;
                    types[n44] = types[n44] | 0x800;
                }
                if (maps[i] == '\u0011') {
                    int n45 = i;
                    types[n45] = types[n45] | 0x400;
                }
                if (maps[i] == '!' || maps[i] == 'g' || maps[i] == 'h' || maps[i] == 'i' || maps[i] == '\u001a' || maps[i] == '!') {
                    int n46 = i;
                    types[n46] = types[n46] | 0x100;
                }
                if (maps[i] == '3' || maps[i] == 'o' || maps[i] == 'D') {
                    int n47 = i;
                    types[n47] = types[n47] | 0x2000;
                }
                if (maps[i] == 'R' || maps[i] == 'n' || maps[i] == '\u008f') {
                    int n48 = i;
                    types[n48] = types[n48] | 0x4000;
                }
                if (maps[i] == 'q') {
                    int n49 = i;
                    types[n49] = types[n49] | 0x10000;
                }
                if (maps[i] == '\u008e') {
                    int n50 = i;
                    types[n50] = types[n50] | 0x8000;
                }
                if (maps[i] == '(' || maps[i] == ')') {
                    int n51 = i;
                    types[n51] = types[n51] | 0x20000;
                }
                if (maps[i] == 'n') {
                    int n52 = i;
                    types[n52] = types[n52] | 0x40000;
                }
                if (maps[i] != '\u008f') continue;
                int n53 = i;
                types[n53] = types[n53] | 0x80000;
            }
            imgWaterfall = Image.createImage((int)(tmw * sizeMiniMap * mGraphics.b), (int)(tmh * sizeMiniMap * mGraphics.b));
            mGraphics mGraphics2 = new mGraphics(imgWaterfall.getGraphics());
            mGraphics2.setColor(0);
            mGraphics2.fillRect(0, 0, tmw * sizeMiniMap, tmh * sizeMiniMap);
            for (n = 0; n < tmw; ++n) {
                for (int i = 0; i < tmh; ++i) {
                    int n54 = maps[i * tmw + n] - '\u0001';
                    if (n54 == -1) continue;
                    mGraphics2.drawRegion(imgMiniMap, 0, n54 * sizeMiniMap, sizeMiniMap, sizeMiniMap, 0, n * sizeMiniMap, i * sizeMiniMap, 0);
                }
            }
            if (!GameCanvas.a) {
                if (mapID == 0 || mapID <= 4 || mapID >= 16 && mapID <= 18 || mapID >= 24 && mapID <= 27 || mapID == 22 || mapID == 33 || mapID == 34 || mapID == 38 || mapID == 57 || mapID == 58 || mapID == 60 || mapID == 68 || mapID >= 70 && mapID <= 75 || mapID == 81) {
                    Effect2.d.addElement(new AnimateEffect((byte) 1, true, 10));
                }
                if (mapID >= 39 && mapID <= 44 || mapID >= 46 && mapID <= 48 || mapID == 56 || mapID >= 62 && mapID <= 65) {
                    Effect2.d.addElement(new AnimateEffect((byte) 3, true, Res.random(150, 200)));
                    return;
                }
            }
        }
        catch (Exception exception) {
            System.out.println("Error Load Map");
            exception.printStackTrace();
            GameMidlet.g.notifyDestroyed();
        }
    }

   public static final void paintTilemapLOW(mGraphics var0) {
      for (int var1 = GameScr.gssx; var1 < GameScr.gssxe; var1++) {
         for (int var2 = GameScr.gssy; var2 < GameScr.gssye; var2++) {
            int var3 = maps[var2 * tmw + var1] - 1;
            if ((tileTypeAt(var1, var2) & 256) != 256) {
               if (tileID == 4 && (tileTypeAt(var1, var2) & 64) == 64) {
                  var3 = var2 - 1;
                  if ((var3 = maps[var3 * tmw + var1] - 1) == 15) {
                     var0.drawRegion(imgTileSmall, 0, 17 * size, 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if (var3 == 5) {
                     var0.drawRegion(imgTileSmall, 0, 7 * size, 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if (var3 == 18 || var3 == 22 || var3 == 15) {
                     var0.drawRegion(imgTileSmall, 0, 17 * size, 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if (var3 == 44 || var3 == 52 || var3 == 51) {
                     var0.drawRegion(imgTileSmall, 0, 56 * size, 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if (var3 == 24 || var3 == 23 || var3 == 20 || var3 == 21 || var3 == 19 || var3 == 12 || var3 == 13) {
                     continue;
                  }

                  if (var3 != -1) {
                     var0.drawRegion(imgTileSmall, 0, var3 * size, 24, 24, 0, var1 * size, var2 * size, 0);
                  } else if (var3 == -1) {
                     continue;
                  }
               }

               if (tileID == 1) {
                  if ((tileTypeAt(var1, var2) & 32) == 32) {
                     var0.drawRegion(imgTopWaterfall, 0, 24 * (GameCanvas.w % 4), 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if ((tileTypeAt(var1, var2) & 64) == 64 || (tileTypeAt(var1, var2) & 2048) == 2048) {
                     if ((tileTypeAt(var1, var2 - 1) & 32) == 32) {
                        var0.drawRegion(imgTopWaterfall, 0, 24 * (GameCanvas.w % 4), 24, 24, 0, var1 * size, var2 * size, 0);
                        continue;
                     }

                     if ((tileTypeAt(var1, var2 - 1) & 4096) == 4096) {
                        var0.drawRegion(imgTileSmall, 0, 504, 24, 24, 0, var1 * size, var2 * size, 0);
                        continue;
                     }
                  }
               }

               if (tileID == 2) {
                  if ((tileTypeAt(var1, var2) & 32) == 32) {
                     var0.drawRegion(imgTopWaterfall, 0, 24 * (GameCanvas.w % 8 >> 1), 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if (var3 == 17) {
                     var0.drawRegion(imgWaterflow, 0, 24 * (GameCanvas.w % 8 >> 1), 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if (var3 == 133) {
                     var0.drawRegion(imgTileSmall, 0, 132 * size, 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if ((tileTypeAt(var1, var2) & 64) == 64 || (tileTypeAt(var1, var2) & 2048) == 2048) {
                     if ((tileTypeAt(var1, var2 - 1) & 32) == 32) {
                        var0.drawRegion(imgTopWaterfall, 0, 24 * (GameCanvas.w % 4), 24, 24, 0, var1 * size, var2 * size, 0);
                        continue;
                     }

                     if ((tileTypeAt(var1, var2 - 1) & 4096) == 4096) {
                        if ((var3 = tileAt(var1, var2 - 1)) == 55) {
                           var3 = 54;
                        } else if (var3 == 19 || var3 == 35) {
                           if ((var3 = tileAt(var1, var2 - 2)) == 55) {
                              var3 = 54;
                           } else if (var3 < 40) {
                              var3 = 21;
                           }
                        } else if (var3 < 40) {
                           var3 = 21;
                        } else {
                           var3 = 110;
                        }

                        var0.drawRegion(imgTileSmall, 0, var3 * 24, 24, 24, 0, var1 * size, var2 * size, 0);
                        continue;
                     }
                  }
               }

               if (tileID == 3) {
                  if ((tileTypeAt(var1, var2) & 32) == 32) {
                     var0.drawRegion(imgTopWaterfall, 0, 24 * (GameCanvas.w % 8 >> 1), 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if (var3 == 23) {
                     var0.drawRegion(imgWaterflow, 0, 24 * (GameCanvas.w % 8 >> 1), 24, 24, 0, var1 * size, var2 * size, 0);
                     continue;
                  }

                  if ((tileTypeAt(var1, var2) & 64) == 64 || (tileTypeAt(var1, var2) & 2048) == 2048) {
                     if ((tileTypeAt(var1, var2 - 1) & 32) == 32) {
                        var0.drawRegion(imgTopWaterfall, 0, 24 * (GameCanvas.w % 4), 24, 24, 0, var1 * size, var2 * size, 0);
                        continue;
                     }

                     if ((tileTypeAt(var1, var2 - 1) & 4096) == 4096) {
                        if ((var3 = tileAt(var1, var2 - 1)) == 25) {
                           var3 = tileAt(var1, var2 - 2);
                        }

                        if (var3 == 45) {
                           var3 = 44;
                        }

                        var0.drawRegion(imgTileSmall, 0, --var3 * 24, 24, 24, 0, var1 * size, var2 * size, 0);
                        continue;
                     }
                  }
               }

               if ((tileTypeAt(var1, var2) & 16) == 16) {
                  dbx = var1 * size - GameScr.p - GameScr.k;
                  fx = (size - 2) * dbx / size + GameScr.k;
                  var0.drawRegion(imgTileSmall, 0, var3 * size, 24, 24, 0, fx + GameScr.p, var2 * size, 0);
               } else if ((tileTypeAt(var1, var2) & 512) == 512) {
                  if (var3 != -1) {
                     var0.drawRegion(imgTileSmall, 0, var3 * size, 24, 1, 0, var1 * size, var2 * size, 0);
                     var0.drawRegion(imgTileSmall, 0, var3 * size, 24, 24, 0, var1 * size, var2 * size + 1, 0);
                  }
               } else if (var3 != -1) {
                  var0.drawRegion(imgTileSmall, 0, var3 * size, 24, 24, 0, var1 * size, var2 * size, 0);
               }
            }
         }
      }
   }

   public static final void paintMiniMap(mGraphics var0) {
      if (GameCanvas.aa > 176) {
         Res.resetTrans(var0);
         var0.translate(posMiniMapX + 1, posMiniMapY + 2);
         var0.setColor(0);
         var0.fillRect(-2, -2, wMiniMap + 2, hMiniMap);
         var0.setClip(-2, -2, wMiniMap + 4, hMiniMap + 4);

         for (int var1 = 0; var1 < 2; var1++) {
            var0.setColor(ay[var1]);
            var0.drawRect(var1 - 2, var1 - 2, wMiniMap + 2 - (var1 << 1), hMiniMap - (var1 << 1));
         }

         var0.setClip(0, 0, wMiniMap - 2, hMiniMap - 3);
         if (mGraphics.getImageWidth(imgWaterfall) > wMiniMap || mGraphics.getImageHeight(imgWaterfall) > hMiniMap) {
            var0.translate(-au, -aq);
         }

         var0.drawImage(imgWaterfall, 0, 0, 0);

         for (int var3 = 0; var3 < Auto.listMob.size(); var3++) {
            Mob var4;
            int var5 = (var4 = (Mob)Auto.listMob.elementAt(var3)).x1 / 12;
            int var2 = var4.y1 / 12;
            if (var5 < au) {
               var5 = au;
            }

            if (var2 < aq) {
               var2 = aq;
            }

            if (var5 > au + wMiniMap) {
               var5 = au + wMiniMap;
            }

            if (var2 > aq + hMiniMap) {
               var2 = aq + hMiniMap;
            }

            if (GameCanvas.w % 10 < 8) {
               var0.setColor(16777215);
               var0.fillRect(var5 - 2, var2 - 2, 5, 5);
               var0.setColor(var4.levelBoss == 1 ? 255 : (var4.levelBoss == 2 ? 16711935 : '\uffff'));
               var0.fillRect(var5 - 1, var2 - 1, 3, 3);
            }
         }

         int var6 = Char.getMyChar().cx1 / 12;
         int var9 = Char.getMyChar().cy1 / 12;
         var0.setColor(16777215);
         var0.fillRect(var6 - 2, var9 - 2, 5, 5);
         var0.setColor(16711680);
         var0.fillRect(var6 - 1, var9 - 1, 3, 3);
         if (Code.dcvt) {
            for (int var12 = 0; var12 < Code.x_dcvt[mapID].size(); var12++) {
               var6 = (Integer)Code.x_dcvt[mapID].elementAt(var12) / 12;
               var9 = (Integer)Code.y_dcvt[mapID].elementAt(var12) / 12;
               if (Code.index_dcvt == var12) {
                  var0.setColor(16777215);
                  var0.fillRect(var6 - 2, var9 - 2, 5, 5);
               }

               var0.setColor(16777215);
               var0.fillRect(var6 - 1, var9 - 1, 3, 3);
            }
         }

         for (int var13 = 0; var13 < GameScr.vParty.size(); var13++) {
            Party var14;
            if ((var14 = (Party)GameScr.vParty.elementAt(var13)).f != null && var14.f != Char.getMyChar()) {
               var9 = var14.f.cx1 / 12;
               var6 = var14.f.cy1 / 12;
               if (var9 < au) {
                  var9 = au;
               }

               if (var6 < aq) {
                  var6 = aq;
               }

               if (var9 > au + wMiniMap) {
                  var9 = au + wMiniMap;
               }

               if (var6 > aq + hMiniMap) {
                  var6 = aq + hMiniMap;
               }

               if (GameCanvas.w % 10 < 8) {
                  var0.setColor(16777215);
                  var0.fillRect(var9 - 2, var6 - 2, 5, 5);
                  var0.setColor(65280);
                  var0.fillRect(var9 - 1, var6 - 1, 3, 3);
               }
            }
         }

         Res.resetTrans(var0);
         if (GameCanvas.g) {
            var0.drawImage(GameScr.dz, posMiniMapX - 1, posMiniMapY, 0);
         }
      }
   }

   public static final void paintOutTilemap(mGraphics var0) {
      if (!GameCanvas.a) {
         for (int var1 = GameScr.gssx; var1 < GameScr.gssxe; var1++) {
            for (int var2 = GameScr.gssy; var2 < GameScr.gssye; var2++) {
               Object var3 = null;
               if (tileID == 4) {
                  var3 = ak;
               } else {
                  var3 = imgLeaf;
               }

               if ((tileTypeAt(var1, var2) & 2048) == 2048) {
                  var0.drawImage(imgflowRiver, var1, var2, 0);
               }

               if ((tileTypeAt(var1, var2) & 64) == 64) {
                  var0.drawRegion((Image)var3, 0, (GameCanvas.w % 8 >> 2) * 24, 24, 24, 0, var1 * size, var2 * size, 0);
               }

               if ((tileTypeAt(var1, var2) & 256) == 256) {
                  var0.drawRegion(imgTileSmall, 0, (maps[var2 * tmw + var1] - 1) * size, 24, 24, 0, var1 * size, var2 * size, 0);
               }
            }
         }

         if (tileID != 4 && GameCanvas.g && GameCanvas.h && GameScr.gssye >= tmh - 2) {
            for (int var5 = GameScr.gssx; var5 < GameScr.gssxe; var5++) {
               int var6 = tmh - 2;
               int var8 = maps[var6 * tmw + var5] - 1;
               if ((tileTypeAt(var5, var6) & 32) == 32) {
                  for (int var9 = 1; var9 <= 4; var9++) {
                     var0.drawRegion(imgTopWaterfall, 0, 24 * (GameCanvas.w % 4), 24, 24, 0, var5 * size, (var6 + var9) * size, 0);
                  }
               } else {
                  if (mapID == 64) {
                     ax = 115;
                  }

                  if ((tileTypeAt(var5, var6) & 2) == 2 || (tileTypeAt(var5, var6) & 64) == 64) {
                     var8 = ax;
                  }

                  if (var8 >= 0) {
                     for (int var4 = 1; var4 <= 4; var4++) {
                        var0.drawRegion(imgTileSmall, 0, var8 * size, 24, 24, 0, var5 * size, (var6 + var4) * size, 0);
                     }
                  }
               }
            }
         }
      }
   }

   private static int tileAt(int var0, int var1) {
      try {
         return maps[var1 * tmw + var0];
      } catch (Exception var3) {
         return 1000;
      }
   }

   private static int tileTypeAt(int var0, int var1) {
      try {
         return types[var1 * tmw + var0];
      } catch (Exception var3) {
         return 1000;
      }
   }

   public static final int tileTypeAtPixel(int var0, int var1) {
      try {
         return types[var1 / size * tmw + var0 / size];
      } catch (Exception var3) {
         return 1000;
      }
   }

   public static final boolean tileTypeAt(int var0, int var1, int var2) {
      try {
         return (types[var1 / size * tmw + var0 / size] & var2) == var2;
      } catch (Exception var4) {
         return false;
      }
   }

   public static final void setTileTypeAtPixel(int var0, int var1, int var2) {
      types[var1 / size * tmw + var0 / size] = types[var1 / size * tmw + var0 / size] | 512;
   }

   public static final void setTileTypeAt(int var0, int var1, int var2) {
      types[var1 / size * tmw + var0 / size] = types[var1 / size * tmw + var0 / size] & -513;
   }

   public static final int tileYofPixel(int var0) {
      return var0 / size * size;
   }

   public static final int tileXofPixel(int var0) {
      return var0 / size * size;
   }

   public static void loadMusicBackground() {
      if (GameCanvas.w % 700 == 0
         && mapID != 0
         && mapID > 4
         && (mapID < 16 || mapID > 18)
         && (mapID < 24 || mapID > 27)
         && mapID != 22
         && mapID != 33
         && mapID != 34
         && mapID != 38
         && mapID != 57
         && mapID != 58
         && mapID != 60
         && mapID != 68
         && (mapID < 70 || mapID > 75)
         && mapID != 81) {
         if (mapID >= 39 && mapID <= 44 || mapID >= 46 && mapID <= 48 || mapID == 56 || mapID >= 62 && mapID <= 65) {
            return;
         }

         if (mapID == 29 || mapID == 35) {
            return;
         }

         if (mapID == 50 || mapID == 51 || mapID == 52) {
            return;
         }

         if (mapID == 64) {
            if (Res.random(0, 8) % 2 == 0) {
               return;
            }

            return;
         }
      }
   }

   public static boolean isLang(int var0) {
      return var0 == 10 || var0 == 17 || var0 == 22 || var0 == 32 || var0 == 38 || var0 == 43 || var0 == 48 || var0 == 138;
   }

   public static boolean isLangCo(int var0) {
      return var0 >= 134 && var0 <= 138;
   }

   public static boolean isTruong(int var0) {
      return var0 == 1 || var0 == 27 || var0 == 72;
   }

   public static boolean isPhuBan(int var0) {
      return var0 == 91
         || var0 == 92
         || var0 == 93
         || var0 == 94
         || var0 == 95
         || var0 == 96
         || var0 == 97
         || var0 == 105
         || var0 == 106
         || var0 == 107
         || var0 == 108
         || var0 == 109
         || var0 == 114
         || var0 == 115
         || var0 == 116
         || var0 == 125
         || var0 == 126
         || var0 == 127
         || var0 == 128
         || var0 == 157
         || var0 == 158
         || var0 == 159;
   }

   public static int getNextPhuBanMap(int var0) {
      if (isPhuBan(var0)) {
         switch (var0) {
            case 91:
               return 92;
            case 92:
               return 93;
            case 93:
            case 97:
            case 98:
            case 99:
            case 100:
            case 101:
            case 102:
            case 103:
            case 104:
            case 109:
            case 110:
            case 111:
            case 112:
            case 113:
            case 116:
            case 117:
            case 118:
            case 119:
            case 120:
            case 121:
            case 122:
            case 123:
            case 124:
            case 128:
            case 129:
            case 130:
            case 131:
            case 132:
            case 133:
            case 134:
            case 135:
            case 136:
            case 137:
            case 138:
            case 139:
            case 140:
            case 141:
            case 142:
            case 143:
            case 144:
            case 145:
            case 146:
            case 147:
            case 148:
            case 149:
            case 150:
            case 151:
            case 152:
            case 153:
            case 154:
            case 155:
            case 156:
            default:
               break;
            case 94:
               return 95;
            case 95:
               return 96;
            case 96:
               return 97;
            case 105:
               return 106;
            case 106:
               return 107;
            case 107:
               return 108;
            case 108:
               return 109;
            case 114:
               return 115;
            case 115:
               return 116;
            case 125:
               return 126;
            case 126:
               return 127;
            case 127:
               return 128;
            case 157:
               return 158;
            case 158:
               return 159;
            case 159:
               return 157;
         }
      }

      return -1;
   }

   public static int nextMap(int var0, int var1) {
      Waypoint var2;
      int var3 = (var2 = (Waypoint)t.elementAt(var0)).a;
      int var4 = var2.b;
      if (var2.b != 0 && var2.d < pxh - 24) {
         if (var2.c <= pxw / 2) {
            var3 = var2.c + 12;
            var4 = var2.d;
         } else if (var2.a >= pxw / 2) {
            var3 = var2.a - 12;
            var4 = var2.d;
         }
      } else if (var2.d <= pxh / 2) {
         var3 = (var2.c + var2.a) / 2;
         var4 = var2.d + 24;
      } else if (var2.b >= pxh / 2) {
         var3 = (var2.c + var2.a) / 2 + 24;
         var4 = var2.d - 48;
      }

      int var5 = mapGeneration;
      long var6 = System.currentTimeMillis();
      if (mapID != 114 && mapID != 115 && mapID != 116) {
         Char.move(var3, var4);
      } else {
         Char.moveStepTo(var3, var4);
      }

      long var8 = System.currentTimeMillis();
      long var10 = mapID != 36 && mapID != 51 ? 10L : 200L;
      AutoUtil.sleep(var10);
      if (var1 >= 0 && var5 != mapGeneration) {
         if (Log.MAP) {
            Log.map(
               "NEXTMAP cong["
                  + var0
                  + "] da tu sang map "
                  + mapID
                  + (mapID == var1 ? " (DUNG dich)" : " (SAI dich " + var1 + ")")
                  + " -> KHONG gui packet doi map"
            );
         }

         return mapID == var1 ? 1 : 2;
      } else {
         Service.gI().requestChangeMap();
         if (Log.MAP) {
            Log.map("NEXTMAP cong[" + var0 + "] toi (" + var3 + "," + var4 + ") | di mat " + (var8 - var6) + "ms + ngu " + var10 + "ms -> gui packet doi map");
         }

         return 0;
      }
   }

   private static boolean isEdgeBlocked(int var0, int var1) {
      Integer var2 = new Integer(var0 * 1000 + var1);
      Integer var3 = (Integer)deniedEdgeTask.get(var2);
      if (var3 != null) {
         if (Char.getMyChar().ctaskId <= var3) {
            return true;
         }

         deniedEdgeTask.remove(var2);
      }

      Integer var4 = (Integer)hopFailCount.get(var2);
      return var4 != null && var4 >= 2;
   }

   private static void recordHopFail(int var0, int var1, boolean var2, boolean var3) {
      Integer var4 = new Integer(var0 * 1000 + var1);
      Integer var5 = (Integer)hopFailCount.get(var4);
      int var6 = (var5 == null ? 0 : var5) + 1;
      if (var2 || var3) {
         var6 = 2;
      }

      hopFailCount.put(var4, new Integer(var6));
      if (var3) {
         deniedEdgeTask.put(var4, new Integer(Char.getMyChar().ctaskId));
      }
   }

   public static boolean goMap(int var0) {
      if (var0 != lastGoMapTarget) {
         lastGoMapTarget = var0;
         hopFailCount.clear();
         bounceStreak = 0;
      }

      long var1 = System.currentTimeMillis();
      if (mapID != var0 && remapOkTarget == var0 && remapOkMs > 0L) {
         if (var1 - remapOkMs < 5000L) {
            bounceStreak++;
            if (bounceStreak >= 2) {
               System.out.println("[goMap] BOUNCE: vào map " + var0 + " xong bị văng lại <5s (lần " + bounceStreak + ") -> giãn nhịp remap 12s");
            }
         } else {
            bounceStreak = 0;
         }
      }

      if (mapID != var0 && bounceStreak >= 2 && var1 - remapOkMs < 12000L) {
         return false;
      } else {
         short var3 = mapID;
         long var4 = System.currentTimeMillis();
         if (Log.MAP) {
            Log.map("GOMAP xin di " + var3 + " -> " + var0 + " | " + Log.where());
         }

         phong_ad = var0;
         short var6 = var3;
         MyVector var11;
         if (var3 < 0 || var3 >= az.length || var0 < 0 || var0 >= az.length) {
            var11 = null;
         } else if (az[var3].length <= 0) {
            var11 = null;
         } else {
            TaskOrder var13 = Char.get_nvhn(0);

            for (int var7 = 0; var7 < ba.length; var7++) {
               ba[var7] = true;
               bb[var7] = -1;
               bc[var7] = -1;
            }

            bb[var3] = 0;

            while (true) {
               if (!ba[var0]) {
                  MyVector var47;
                  (var47 = new MyVector()).addElement(new Integer(var0));

                  for (int var36 = var0; var36 != var6; var36 = bc[var36]) {
                     int var43;
                     if (isLang(var43 = bc[var36])) {
                        if (isLang(var36) && var36 != 138) {
                           byte var50 = 1;
                           if (var36 == 10) {
                              var50 = 1;
                           } else if (var36 == 17) {
                              var50 = 2;
                           } else if (var36 == 22) {
                              var50 = 3;
                           } else if (var36 == 32) {
                              var50 = 4;
                           } else if (var36 == 38) {
                              var50 = 5;
                           } else if (var36 == 43) {
                              var50 = 6;
                           } else if (var36 == 48) {
                              var50 = 7;
                           }

                           var43 = var43 | -2147483648 | 117440512 | var50 << 20 & 15728640;
                        } else if (var36 == 139) {
                           var43 = var43 | -2147483648 | 83886080 | 2097152;
                        }
                     } else if (isTruong(var43)) {
                        if (isTruong(var36)) {
                           byte var51 = 0;
                           if (var36 == 1) {
                              var51 = 0;
                           } else if (var36 == 27) {
                              var51 = 1;
                           } else if (var36 == 72) {
                              var51 = 2;
                           }

                           var43 = var43 | -2147483648 | 134217728 | var51 << 20 & 15728640;
                        } else if (var13 != null && var36 == var13.g) {
                           int var40 = GameScr.phong_tilemap;
                           var43 = var43 | -2147483648 | 419430400 | var40 << 20 & 15728640 | 196608;
                        } else {
                           switch (var36) {
                              case 80:
                                 var43 = var43 | -2147483648 | 1048576 | 65536;
                                 break;
                              case 91:
                                 var43 = var43 | -2147483648 | 2097152 | 65536;
                                 break;
                              case 94:
                                 var43 = var43 | -2147483648 | 2097152 | 131072;
                                 break;
                              case 98:
                                 int var39 = GameScr.phong_tilemap + 2;
                                 var43 = var43 | -2147483648 | 419430400 | var39 << 20 & 15728640;
                                 break;
                              case 104:
                                 int var38 = GameScr.phong_tilemap + 2;
                                 var43 = var43 | -2147483648 | 419430400 | var38 << 20 & 15728640 | 65536;
                                 break;
                              case 105:
                                 var43 = var43 | -2147483648 | 2097152 | 196608;
                                 break;
                              case 113:
                                 int var10 = GameScr.phong_tilemap + 3;
                                 var43 = var43 | -2147483648 | 419430400 | var10 << 20 & 15728640;
                                 break;
                              case 114:
                                 var43 = var43 | -2147483648 | 2097152 | 262144;
                                 break;
                              case 125:
                                 var43 = var43 | -2147483648 | 2097152 | 327680;
                                 break;
                              case 139:
                                 var43 = var43 | -2147483648 | 83886080 | 2097152;
                                 break;
                              case 157:
                                 var43 = var43 | -2147483648 | 2097152 | 393216;
                           }
                        }
                     }

                     var47.addElement(new Integer(var43));
                  }

                  MyVector var52 = new MyVector();

                  for (int var31 = var47.size() - 1; var31 >= 0; var31--) {
                     var52.addElement(var47.elementAt(var31));
                  }

                  var11 = var52;
                  break;
               }

               int var8 = -1;
               short var9 = -1;

               for (int var29 = 0; var29 < az.length; var29++) {
                  if (ba[var29] && bb[var29] != -1 && (bb[var29] < var8 || var8 == -1)) {
                     var8 = bb[var29];
                     var9 = (short)var29;
                  }
               }

               if (var9 == -1) {
                  var11 = null;
                  break;
               }

               ba[var9] = false;
               boolean var14 = isTruong(var9);
               short[] var15 = az[var9];

               for (int var30 = 0; var30 < var15.length; var30++) {
                  short var12 = var15[var30];
                  if (ba[var12] && !isEdgeBlocked(var9, var12)) {
                     boolean var16;
                     label806: {
                        if (var12 != var0 && !bfsIgnoreGate && Char.getMyChar().isHuman) {
                           int var17 = Char.getMyChar().ctaskId;
                           if ((var12 == 1 || var12 == 27 || var12 == 72) && var17 < 6) {
                              var16 = false;
                              break label806;
                           }

                           if ((var12 == 10 || var12 == 32 || var12 == 48) && var17 < 17) {
                              var16 = false;
                              break label806;
                           }

                           if (var12 == 38 && var17 < 28) {
                              var16 = false;
                              break label806;
                           }

                           if (var12 == 43 && var17 < 33) {
                              var16 = false;
                              break label806;
                           }

                           if (var12 == 17 && var17 < 38) {
                              var16 = false;
                              break label806;
                           }

                           if (var12 == 7 && var17 < 15) {
                              var16 = false;
                              break label806;
                           }
                        }

                        var16 = true;
                     }

                     if (var16
                        && (var12 == var0 || bfsIgnoreGate || !var14 || !isTruong(var12) || Char.getMyChar().ctaskId >= 9)
                        && (bb[var12] == -1 || bb[var12] > bb[var9] + 1)) {
                        bb[var12] = bb[var9] + 1;
                        bc[var12] = (short)var9;
                     }
                  }
               }

               if (var14 && var13 != null && ba[var13.g] && !isEdgeBlocked(var9, var13.g) && (bb[var13.g] == -1 || bb[var13.g] > bb[var9] + 1)) {
                  bb[var13.g] = bb[var9] + 1;
                  bc[var13.g] = (short)var9;
               }

               if (var14) {
                  short var42 = (short)(GameScr.tilemap_fi ? 98 : 104);
                  if (!isEdgeBlocked(var9, var42) && (bb[var42] == -1 || bb[var42] > bb[var9] + 1)) {
                     bb[var42] = bb[var9] + 1;
                     bc[var42] = (short)var9;
                  }
               }

               if (Char.autocl && (bb[138] == -1 || bb[138] > bb[var9] + 1)) {
                  bb[138] = bb[var9] + 1;
                  bc[138] = (short)var9;
               }
            }
         }

         MyVector var46 = var11;
         if (var11 == null) {
            if (!bfsIgnoreGate) {
               System.out.println("[goMap] BFS null -> thử lại BỎ quest-gate (probe)");
               bfsIgnoreGate = true;

               boolean var49;
               try {
                  var49 = goMap(var0);
               } finally {
                  bfsIgnoreGate = false;
               }

               return var49;
            } else {
               System.out.println("Không thể chuyển map!");
               return false;
            }
         } else {
            phong_ae = true;
            if (Log.MAP) {
               Log.map("GOMAP duong di " + pathText(var11) + " (" + (var11.size() - 1) + " hop)");
            }

            try {
               int var37 = mapID;

               for (int var41 = 1; var41 < var46.size() && phong_ae && var37 == mapID; var41++) {
                  if (Auto.check_dead(Char.getMyChar())) {
                     System.out.println("[goMap] Chet giua duong -> huy chuyen di, hoi sinh roi remap lai");
                     phong_ae = false;
                     return false;
                  }

                  long var48 = System.currentTimeMillis();
                  int var34 = (Integer)var46.elementAt(var41 - 1);
                  var37 = (Integer)var46.elementAt(var41) & 65535;
                  boolean var53 = false;
                  boolean var54 = false;
                  int var18 = -1;
                  if (var34 < 0) {
                     var54 = true;
                     int var45 = var34 >> 24 & 127;
                     int var33 = var34 >> 20 & 15;
                     var34 = var34 >> 16 & 15;
                     GameScr.npc_b(var45, var33, var34);
                  } else if ((var34 < 134 || var34 > 138) && var37 == 138) {
                     if (Char.getMyChar().cPk > 0) {
                        System.out.println("Hiếu chiến quá cao!");
                        return false;
                     }

                     Item var56;
                     if ((var56 = Code.get_item(490)) == null) {
                        if (Char.automuacl && Char.getMyChar().luong >= 10) {
                           AutoUtil.muaCoLenh();
                           waitMapLoad(1000L);
                           return false;
                        }

                        System.out.println("Không đủ cổ lệnh!");
                        return false;
                     }

                     System.out.println("Dùng cổ lệnh");
                     Service.gI().useItem(var56.indexUI);
                  } else if (var34 != 0 && var34 != 56 && var34 != 73) {
                     int var32 = -1;

                     for (int var44 = 0; var44 < az[var34].length; var44++) {
                        if (az[var34][var44] == var37) {
                           var32 = var44;
                           break;
                        }
                     }

                     if (var32 == -1) {
                        System.out.println("Không thể chuyển map!");
                        return false;
                     }

                     var53 = true;
                     var18 = var32;
                     int var55 = nextMap(var32, var37);
                     if (var55 == 2) {
                        if (Log.MAP) {
                           Log.map("HOP WRONG_MAP dang o " + mapID + " (dich " + var37 + ") -> huy chuyen");
                        }

                        phong_ae = false;
                        return false;
                     }
                  } else {
                     var54 = true;
                     if (GameScr.vNpc.size() == 0) {
                        System.out.println("[goMap] vNpc rong -> huy chuyen di");
                        phong_ae = false;
                        return false;
                     }

                     Npc var19;
                     if ((var19 = (Npc)GameScr.vNpc.elementAt(0)) != null && var19.statusMe != 15) {
                        Char.move(var19.cx1, var19.cy1);
                        Char.getMyChar().npcFocus = var19;
                        Service.gI().requestItem(var19.npcTemplate.npcTemplateId);
                        Service.gI().menu((byte)0, var19.npcTemplate.npcTemplateId, 0, 0);
                        Service.gI().getTask(var19.npcTemplate.npcTemplateId, 0, 0);
                     }
                  }

                  if (Log.MAP) {
                     Log.map(
                        "HOP "
                           + var41
                           + "/"
                           + (var46.size() - 1)
                           + " "
                           + mapID
                           + " -> "
                           + var37
                           + (var54 ? " [npc]" : (var53 ? " [cong idx=" + var18 + "]" : " [colenh]"))
                           + " | "
                           + Log.where()
                     );
                  }

                  if (mapID != var37) {
                     long var57 = System.currentTimeMillis();
                     waitMapLoad();
                     if (Log.MAP) {
                        Log.map("HOP cho map load " + (System.currentTimeMillis() - var57) + "ms -> dang o map " + mapID);
                     }

                     if (var53) {
                        int var21 = 0;

                        while (mapID != var37 && var21 < 3) {
                           if (Auto.check_dead(Char.getMyChar())) {
                              System.out.println("[goMap] Chet giua retry -> huy chuyen di");
                              phong_ae = false;
                              return false;
                           }

                           var21++;
                           if (GameCanvas.delaychuyenkhu > 0) {
                              int var22 = GameCanvas.delaychuyenkhu;
                              GameCanvas.delaychuyenkhu = 0;
                              Thread.sleep(var22 * 1000L);
                           } else {
                              Thread.sleep(3000L);
                           }

                           System.out.println("[goMap] Retry " + var21 + " -> map " + var37);
                           if (Log.MAP) {
                              Log.map("HOP RETRY " + var21 + "/3 -> map " + var37 + " | " + Log.where());
                           }

                           int var59 = nextMap(var18, var37);
                           if (var59 == 2) {
                              if (Log.MAP) {
                                 Log.map("HOP RETRY WRONG_MAP dang o " + mapID + " (dich " + var37 + ") -> huy chuyen");
                              }

                              phong_ae = false;
                              return false;
                           }

                           long var23 = System.currentTimeMillis();
                           waitMapLoad();
                           if (Log.MAP) {
                              Log.map("HOP RETRY cho map load " + (System.currentTimeMillis() - var23) + "ms -> dang o map " + mapID);
                           }
                        }
                     }

                     if (mapID != var37) {
                        boolean var58 = mapDeniedAt >= var48;
                        recordHopFail(mapID, var37, var54, var58);
                        System.out.println("[goMap] Hop fail " + mapID + " -> " + var37 + (var58 ? " (server denied)" : (var54 ? " (npc)" : " (walk)")));
                        if (Log.MAP) {
                           Log.map(
                              "HOP FAIL "
                                 + mapID
                                 + " -> "
                                 + var37
                                 + (var58 ? " (server tu choi)" : (var54 ? " (npc)" : " (walk)"))
                                 + " | huy chuyen sau "
                                 + (System.currentTimeMillis() - var4)
                                 + "ms"
                           );
                        }

                        phong_ae = false;
                        return false;
                     }

                     if (Log.MAP) {
                        Log.map("HOP OK -> map " + mapID + " | ngu tdnm " + Code.tdnm + "ms");
                     }

                     Thread.sleep(Code.tdnm);
                  } else {
                     Thread.sleep(100L);
                  }
               }
            } catch (Exception var28) {
               var28.printStackTrace();
               return false;
            }

            phong_ae = false;
            if (Log.MAP) {
               Log.map(
                  "GOMAP xong "
                     + var3
                     + " -> "
                     + var0
                     + " | dang o map "
                     + mapID
                     + (mapID == var0 ? " OK" : " HONG")
                     + " | tong "
                     + (System.currentTimeMillis() - var4)
                     + "ms"
               );
            }

            if (mapID == var0) {
               remapOkMs = System.currentTimeMillis();
               remapOkTarget = var0;
               hopFailCount.clear();
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private static String pathText(MyVector var0) {
      StringBuffer var1 = new StringBuffer();

      for (int var2 = 0; var2 < var0.size(); var2++) {
         if (var2 > 0) {
            var1.append(">");
         }

         var1.append((Integer)var0.elementAt(var2) & 65535);
      }

      return var1.toString();
   }

   public static int findStandY(int var0, int var1) {
      var1 = tileYofPixel(var1);
      if (!tileTypeAt(var0, var1, 2)) {
         for (int var2 = 0; var2 < 7; var2++) {
            int var3;
            if ((var3 = var1 - 48 + var2 * 24) > 0 && var3 < pxh && tileTypeAt(var0, var3, 2)) {
               return var3;
            }
         }
      }

      return var1;
   }

   public static int findFreeY(int var0, int var1) {
      if ((tileTypeAtPixel(var0, var1 - 16) & 16386) != 0) {
         var1 = tileYofPixel(var1);

         for (byte var2 = 24; var2 < 240; var2 += 24) {
            int var3 = tileTypeAtPixel(var0, var1 - var2);
            if (var1 - var2 > 0 && (var3 & 16386) == 0) {
               return var1 - var2 + 24;
            }
         }

         for (byte var4 = 24; var4 < 120; var4 += 24) {
            int var5 = tileTypeAtPixel(var0, var1 + var4);
            if (var1 + var4 < pxh && (var5 & 16386) == 0) {
               return var1 + var4;
            }
         }
      }

      return var1;
   }

   public static boolean findNearStand(int var0, int var1, int[] var2) {
      var1 = tileYofPixel(var1);
      if (tileTypeAt(var0, var1, 2)) {
         var2[0] = var0;
         var2[1] = var1;
         return true;
      } else {
         for (int var3 = 0; var3 < 5; var3++) {
            int var4 = var1 + var3 * 24;

            for (int var5 = 0; var5 < 5; var5++) {
               int var6 = var0 - 48 + var5 * 24;
               if (var4 < pxh && var6 > 24 && var6 < pxw - 24 && tileTypeAt(var6, var4, 2)) {
                  var2[0] = var6;
                  var2[1] = var4;
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static void cacheMapData(int var0, InputStream var1) {
      try {
         if (be.length <= var0) {
            byte[][] var2 = new byte[var0 + 10][];
            System.arraycopy(be, 0, var2, 0, be.length);
            be = var2;
         }

         be[var0] = new byte[var1.available()];
         var1.read(be[var0]);
      } catch (Exception var3) {
      }
   }

   public static void loadMapFromCache() {
      ByteArrayInputStream var0 = new ByteArrayInputStream(be[mapID]);

      try {
         DataInputStream var1;
         tmw = (char)(var1 = new DataInputStream(var0)).readUnsignedByte();
         tmh = (char)var1.readUnsignedByte();
         maps = new char[var1.available()];

         for (int var2 = 0; var2 < tmw * tmh; var2++) {
            maps[var2] = (char)var1.readUnsignedByte();
         }

         types = new int[maps.length];
      } catch (IOException var3) {
         var3.printStackTrace();
      }
   }

   public static void loadAllTileImages() {
      for (int var0 = 1; var0 < bf.length; var0++) {
         bf[var0] = GameCanvas.loadImage("/t/" + var0 + ".png");
         bg[var0] = GameCanvas.loadImage("/t/mini_" + var0 + ".png");
      }
   }

   public static void useTileImage() {
      imgTileSmall = null;
      System.gc();
      imgTileSmall = bf[tileID];
      imgMiniMap = bg[tileID];
   }

   public static void waitMapLoad() {
      phong_af = true;
      synchronized (bd) {
         try {
            bd.wait(5000L);
         } catch (InterruptedException var3) {
         }
      }
   }

   public static void waitMapLoad(long var0) {
      phong_af = true;
      synchronized (bd) {
         try {
            bd.wait(var0);
         } catch (InterruptedException var5) {
         }
      }
   }

   public static boolean isMapPK() {
      return mapID == 111 || mapID >= 120 && mapID <= 124 || mapID >= 99 && mapID <= 103 || mapID == 149;
   }

   public static void wakeMapLoad() {
      if (phong_af) {
         phong_af = false;
         synchronized (bd) {
            bd.notifyAll();
         }
      }
   }

   static {
      az[0] = new short[]{27};
      az[1] = new short[]{2, 3, 27, 72, 91, 94, 105, 114, 125, 157, 139, 113, 80};
      az[2] = new short[]{6, 1};
      az[3] = new short[]{1, 4};
      az[4] = new short[]{3, 5};
      az[5] = new short[]{7, 4};
      az[6] = new short[]{7, 2, 20, 21};
      az[7] = new short[]{6, 5, 8};
      az[8] = new short[]{7, 9};
      az[9] = new short[]{8, 10};
      az[10] = new short[]{9, 11, 17, 22, 32, 38, 43, 48, 139};
      az[11] = new short[]{12, 10};
      az[12] = new short[]{11, 57};
      az[13] = new short[]{57, 14};
      az[14] = new short[]{13, 15};
      az[15] = new short[]{14, 16};
      az[16] = new short[]{15, 17};
      az[17] = new short[]{16, 18, 10, 22, 32, 38, 43, 48, 139};
      az[18] = new short[]{17, 19};
      az[19] = new short[]{18, 58};
      az[20] = new short[]{6};
      az[21] = new short[]{22, 6};
      az[22] = new short[]{23, 21, 10, 17, 32, 38, 43, 48, 139};
      az[23] = new short[]{22, 69, 25};
      az[24] = new short[]{59, 36};
      az[25] = new short[]{23, 26};
      az[26] = new short[]{27, 25};
      az[27] = new short[]{26, 28, 1, 72, 91, 94, 105, 114, 125, 157, 139, 113, 80};
      az[28] = new short[]{27, 60};
      az[29] = new short[]{60, 30};
      az[30] = new short[]{29, 31};
      az[31] = new short[]{32, 30};
      az[32] = new short[]{31, 61, 10, 17, 22, 38, 43, 48, 139};
      az[33] = new short[]{61, 34};
      az[34] = new short[]{35, 33};
      az[35] = new short[]{34, 66};
      az[36] = new short[]{37, 24};
      az[37] = new short[]{36};
      az[38] = new short[]{67, 68, 10, 17, 22, 32, 43, 48, 139};
      az[39] = new short[]{72, 46, 40};
      az[40] = new short[]{39, 65, 41};
      az[41] = new short[]{42, 40, 43};
      az[42] = new short[]{62, 41};
      az[43] = new short[]{41, 44, 10, 17, 22, 32, 38, 48, 139};
      az[44] = new short[]{43, 45};
      az[45] = new short[]{44, 53};
      az[46] = new short[]{63, 39, 47};
      az[47] = new short[]{46, 48};
      az[48] = new short[]{47, 50, 10, 17, 22, 32, 38, 43, 139};
      az[49] = new short[]{50, 51};
      az[50] = new short[]{48, 49};
      az[51] = new short[]{52, 49};
      az[52] = new short[]{51, 64};
      az[53] = new short[]{54, 45};
      az[54] = new short[]{55, 53};
      az[55] = new short[]{54};
      az[56] = new short[]{72};
      az[57] = new short[]{12, 13};
      az[58] = new short[]{19};
      az[59] = new short[]{68, 24};
      az[60] = new short[]{28, 29};
      az[61] = new short[]{33, 32};
      az[62] = new short[]{42};
      az[63] = new short[]{46};
      az[64] = new short[]{52};
      az[65] = new short[]{40};
      az[66] = new short[]{67, 35};
      az[67] = new short[]{66, 38};
      az[68] = new short[]{59, 38};
      az[69] = new short[]{70, 23};
      az[70] = new short[]{69, 71};
      az[71] = new short[]{72, 70};
      az[72] = new short[]{71, 39, 1, 27, 91, 94, 105, 114, 125, 157, 139, 113, 80};
      az[73] = new short[]{1};
      az[74] = new short[0];
      az[75] = new short[0];
      az[76] = new short[0];
      az[77] = new short[0];
      az[78] = new short[0];
      az[79] = new short[0];
      az[80] = new short[]{81, 82, 83};
      az[81] = new short[]{80, 84};
      az[82] = new short[]{80, 85};
      az[83] = new short[]{80, 86};
      az[84] = new short[]{81, 87};
      az[85] = new short[]{82, 88};
      az[86] = new short[]{83, 89};
      az[87] = new short[]{84, 90};
      az[88] = new short[]{85, 90};
      az[89] = new short[]{86, 90};
      az[90] = new short[0];
      az[91] = new short[]{92};
      az[92] = new short[]{91, 93};
      az[93] = new short[]{92};
      az[94] = new short[]{95};
      az[95] = new short[]{94, 96};
      az[96] = new short[]{95, 97};
      az[97] = new short[]{96};
      az[98] = new short[]{99, 120};
      az[99] = new short[]{98, 101, 100, 102};
      az[100] = new short[]{99, 103};
      az[101] = new short[]{99, 103};
      az[102] = new short[]{99, 103};
      az[103] = new short[]{101, 102, 104, 100};
      az[104] = new short[]{103, 124};
      az[105] = new short[]{107, 106, 108};
      az[106] = new short[]{105, 109};
      az[107] = new short[]{105, 109};
      az[108] = new short[]{105, 109};
      az[109] = new short[]{106, 107, 108};
      az[110] = new short[0];
      az[111] = new short[0];
      az[112] = new short[]{113};
      az[113] = new short[]{112};
      az[114] = new short[]{115};
      az[115] = new short[]{114, 116};
      az[116] = new short[]{115};
      az[117] = new short[0];
      az[118] = new short[0];
      az[119] = new short[0];
      az[120] = new short[]{121, 122, 123, 98};
      az[121] = new short[]{120, 124};
      az[122] = new short[]{120, 124};
      az[123] = new short[]{120, 124};
      az[124] = new short[]{123, 122, 121, 104};
      az[125] = new short[]{126};
      az[126] = new short[]{125, 127};
      az[127] = new short[]{126, 128};
      az[128] = new short[]{127};
      az[129] = new short[0];
      az[130] = new short[0];
      az[131] = new short[0];
      az[132] = new short[0];
      az[133] = new short[0];
      az[134] = new short[]{138};
      az[135] = new short[]{138};
      az[136] = new short[]{138};
      az[137] = new short[]{138};
      az[138] = new short[]{134, 135, 136, 137};
      az[139] = new short[]{140};
      az[140] = new short[]{139, 141};
      az[141] = new short[]{140, 142};
      az[142] = new short[]{141, 143};
      az[143] = new short[]{142, 144};
      az[144] = new short[]{143, 145};
      az[145] = new short[]{144, 146};
      az[146] = new short[]{145, 147};
      az[147] = new short[]{146, 148};
      az[148] = new short[]{147};
      az[149] = new short[0];
      az[150] = new short[0];
      az[151] = new short[0];
      az[152] = new short[0];
      az[153] = new short[0];
      az[154] = new short[0];
      az[155] = new short[0];
      az[156] = new short[0];
      az[157] = new short[]{158, 159};
      az[158] = new short[]{157, 159};
      az[159] = new short[]{158, 157};

      for (int var0 = 0; var0 < 160; var0++) {
         int var1 = var0;
         InputStream var2 = null;

         try {
            var2 = "".getClass().getResourceAsStream("/map/" + var1);
            be[var1] = new byte[var2.available()];
            var2.read(be[var1]);
            var2.close();
         } catch (Exception var12) {
            var12.printStackTrace();
         } finally {
            try {
               var2.close();
            } catch (Exception var11) {
            }
         }
      }

      bf = new Image[5];
      bg = new Image[5];
   }
}
