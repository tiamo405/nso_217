package nso.ui;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.TextBox;
import javax.microedition.midlet.MIDlet;
import nso.app.GameCanvas;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.persistence.RMS;
import nso.resource.TextGame;
import nso.screen.RegisterScr;

public final class TField implements IActionListener {
   public int a;
   public int b;
   public int c;
   public int d;
   public boolean e;
   private static int n = 2;
   private static final int[] o = new int[]{18, 14, 11, 9, 6, 4, 2};
   private static int p = 0;
   private static String[] q = new String[]{
      " 0",
      ".,@?!_1\"/$-():*+<=>;%&~#%^&*{}[];'/1",
      "abc2áàảãạâấầẩẫậăắằẳẵặ2",
      "def3đéèẻẽẹêếềểễệ3",
      "ghi4íìỉĩị4",
      "jkl5",
      "mno6óòỏõọôốồổỗộơớờởỡợ6",
      "pqrs7",
      "tuv8úùủũụưứừửữự8",
      "wxyz9ýỳỷỹỵ9",
      "*",
      "#"
   };
   private static String[] r = new String[]{"0", "1", "abc2", "def3", "ghi4", "jkl5", "mno6", "pqrs7", "tuv8", "wxyz9", "0", "0"};
   public String f = "";
   public String g = "";
   private String s = "";
   private String t = "";
   private String u = "";
   private int v = 0;
   private int w = 0;
   private int x = 500;
   private int y = 0;
   private int z = -1984;
   private int aa = 0;
   private int ab = 0;
   private int ac = 10;
   private int ad = 0;
   public static boolean h;
   private int af = 0;
   private static int ag = 11;
   public static Canvas i;
   public static MIDlet j;
   public boolean ij;
   public String k = "";
   public Command1 l;
   private Command OK;

   public final void update() {
      this.OK = new Command(TextGame.bx, 4, 0);
      TextBox var1;
      (var1 = new TextBox(this.k, "", this.x, 0)).addCommand(this.OK);
      var1.addCommand(new Command("Cancel", 3, 0));
      var1.setCommandListener(new TFieldCommandListener(this, var1));

      try {
         if (this.ad == 2) {
            var1.setConstraints(65536);
         } else if (this.ad == 1) {
            var1.setConstraints(2);
         } else {
            var1.setConstraints(0);
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }

      var1.setString(this.s);
      var1.setMaxSize(this.x);
      Display.getDisplay(j).setCurrent(var1);
   }

   public static boolean setNormal(char var0) {
      return var0 >= '0' && var0 <= '9' || var0 >= 'A' && var0 <= 'Z' || var0 >= 'a' && var0 <= 'z';
   }

   public TField() {
      this.s = "";
      p = mFont.o.getHeight() + 1;
      this.l = new Command1(TextGame.aw, this, 1000, null);
      if (RMS.loadRMSInt("qwerty") == 1) {
         h = true;
      }
   }

   public final void checkTimeUseImg() {
      if (this.v > 0 && this.s.length() > 0) {
         this.s = this.s.substring(0, this.v - 1) + this.s.substring(this.v, this.s.length());
         this.v--;
         this.setOffset();
         this.setPasswordTest();
      }
   }

   private void setOffset() {
      if (this.ad == 2) {
         this.u = this.t;
      } else {
         this.u = this.s;
      }

      if (this.y < 0 && mFont.o.setColor(this.u) + this.y < this.c - 4 - 13) {
         this.y = this.c - 10 - mFont.o.setColor(this.u);
      }

      if (this.y + mFont.o.setColor(this.u.substring(0, this.v)) <= 0) {
         this.y = -mFont.o.setColor(this.u.substring(0, this.v));
         this.y += 40;
      } else if (this.y + mFont.o.setColor(this.u.substring(0, this.v)) >= this.c - 12) {
         this.y = this.c - 10 - mFont.o.setColor(this.u.substring(0, this.v)) - 8;
      }

      if (this.y > 0) {
         this.y = 0;
      }
   }

   private void keyPressedAscii(int var1) {
      if ((this.ad != 2 && this.ad != 3 || var1 >= 48 && var1 <= 57 || var1 >= 65 && var1 <= 90 || var1 >= 97 && var1 <= 122) && this.s.length() < this.x) {
         String var2 = this.s.substring(0, this.v) + (char)var1;
         if (this.v < this.s.length()) {
            var2 = var2 + this.s.substring(this.v, this.s.length());
         }

         this.s = var2;
         this.v++;
         this.setPasswordTest();
         this.setOffset();
      }
   }

   public final boolean keyPress(int var1) {
      if (var1 != 8 && var1 != -8 && var1 != 204) {
         if (var1 >= 65 && var1 <= 122 && !h) {
            h = true;
            RMS.saveRMSInt("qwerty", 1);
         }

         if (h) {
            if (var1 == 45) {
               if (var1 == this.z && this.aa < o[n]) {
                  this.s = this.s.substring(0, this.v - 1) + '_';
                  this.u = this.s;
                  this.setPasswordTest();
                  this.setOffset();
                  this.z = -1984;
                  return false;
               }

               this.z = 45;
            }

            if (var1 >= 32) {
               this.keyPressedAscii(var1);
               return false;
            }
         }

         if (var1 == ag) {
            this.af++;
            if (this.af > 3) {
               this.af = 0;
            }

            this.aa = 1;
            this.z = var1;
            return false;
         } else {
            if (var1 == 42) {
               var1 = 58;
            }

            if (var1 == 35) {
               var1 = 59;
            }

            if (var1 < 48 || var1 > 59) {
               this.ab = 0;
               this.z = -1984;
               if (var1 == 14) {
                  if (this.v > 0) {
                     this.v--;
                     this.setOffset();
                     this.ac = 10;
                     return false;
                  }
               } else if (var1 == 15) {
                  if (this.v < this.s.length()) {
                     this.v++;
                     this.setOffset();
                     this.ac = 10;
                     return false;
                  }
               } else {
                  if (var1 == 19) {
                     this.checkTimeUseImg();
                     return false;
                  }

                  this.z = var1;
               }
            } else if (this.ad != 0 && this.ad != 2 && this.ad != 3) {
               if (this.ad == 1) {
                  this.keyPressedAscii(var1);
                  this.aa = 1;
               }
            } else {
               String[] var2;
               if (this.ad != 2 && this.ad != 3) {
                  var2 = q;
               } else {
                  var2 = r;
               }

               if (var1 == this.z) {
                  this.ab = (this.ab + 1) % var2[var1 - 48].length();
                  char var3 = var2[var1 - 48].charAt(this.ab);
                  if (this.af == 0) {
                     var3 = Character.toLowerCase(var3);
                  } else if (this.af == 1) {
                     var3 = Character.toUpperCase(var3);
                  } else if (this.af == 2) {
                     var3 = Character.toUpperCase(var3);
                  } else {
                     var3 = var2[var1 - 48].charAt(var2[var1 - 48].length() - 1);
                  }

                  String var4 = this.s.substring(0, this.v - 1) + var3;
                  if (this.v < this.s.length()) {
                     var4 = var4 + this.s.substring(this.v, this.s.length());
                  }

                  this.s = var4;
                  this.aa = o[n];
                  this.setPasswordTest();
               } else if (this.s.length() < this.x) {
                  if (this.af == 1 && this.z != -1984) {
                     this.af = 0;
                  }

                  this.ab = 0;
                  char var6 = var2[var1 - 48].charAt(this.ab);
                  if (this.af == 0) {
                     var6 = Character.toLowerCase(var6);
                  } else if (this.af == 1) {
                     var6 = Character.toUpperCase(var6);
                  } else if (this.af == 2) {
                     var6 = Character.toUpperCase(var6);
                  } else {
                     var6 = var2[var1 - 48].charAt(var2[var1 - 48].length() - 1);
                  }

                  String var8 = this.s.substring(0, this.v) + var6;
                  if (this.v < this.s.length()) {
                     var8 = var8 + this.s.substring(this.v, this.s.length());
                  }

                  this.s = var8;
                  this.aa = o[n];
                  this.v++;
                  this.setPasswordTest();
                  this.setOffset();
               }

               this.z = var1;
            }

            return true;
         }
      } else {
         this.checkTimeUseImg();
         return true;
      }
   }

   public final void paint(mGraphics var1) {
      var1.setClip(0, 0, GameCanvas.aa, GameCanvas.ab);
      boolean var2 = this.e;
      if (this.ad == 2) {
         this.u = this.t;
      } else {
         this.u = this.s;
      }

      if (this.u.equals("")) {
         this.u = this.g;
      }

      Paint.paintInputTf(var1, var2, this.a, this.b, this.c, this.d, 4 + this.y + this.a, this.b + (this.d - mFont.o.getHeight()) / 2, this.u);
      var1.setClip(this.a + 3, this.b + 1, this.c - 4, this.d - 4);
      var1.setColor(0);
      if (this.e && this.aa == 0 && (this.ac > 0 || this.w / 5 % 2 == 0)) {
         var1.setColor(11184810);
         var1.fillRect(5 + this.y + this.a + mFont.o.setColor(this.u.substring(0, this.v)) - 1, this.b + (this.d - p) / 2 + 1, 1, p);
      }
   }

   public final void paint_NonSetClip(mGraphics var1) {
      boolean var2 = this.e;
      if (this.ad == 2) {
         this.u = this.t;
      } else {
         this.u = this.s;
      }

      if (this.u.equals("")) {
         this.u = this.g;
      }

      Paint.paintInputTf_new(var1, var2, this.a, this.b, this.c, 4 + this.y + this.a, this.b + (this.d - mFont.o.getHeight()) / 2, this.u);
      var1.setColor(0);
      if (this.e && this.aa == 0 && (this.ac > 0 || this.w / 5 % 2 == 0)) {
         var1.setColor(11184810);
         var1.fillRect(5 + this.y + this.a + mFont.o.setColor(this.u.substring(0, this.v)) - 1, this.b + (this.d - p) / 2 + 1, 1, p);
      }
   }

   private void setPasswordTest() {
      if (this.ad == 2) {
         this.t = "";

         for (int var1 = 0; var1 < this.s.length(); var1++) {
            this.t = this.t + "*";
         }

         if (this.aa > 0 && this.v > 0) {
            this.t = this.t.substring(0, this.v - 1) + this.s.charAt(this.v - 1) + this.t.substring(this.v, this.t.length());
         }
      }
   }

   public final void checkTimeUseData() {
      this.w++;
      if (this.aa > 0) {
         this.aa--;
         if (this.aa == 0) {
            this.ab = 0;
            if (this.af == 1 && this.z != ag) {
               this.af = 0;
            }

            this.z = -1984;
            this.setPasswordTest();
         }
      }

      if (this.ac > 0) {
         this.ac--;
      }

      if (GameCanvas.r) {
         if (GameCanvas.currentScreen == RegisterScr.h) {
            if (RegisterScr.h == null) {
               RegisterScr.h = new RegisterScr();
            }

            int var1 = RegisterScr.h.i.b;
            if (!GameCanvas.isPointerHoldIn(this.a, this.b - var1, this.c, this.d)) {
               this.e = false;
               return;
            }

            this.update();
         } else {
            if (GameCanvas.isPointerHoldIn(this.a, this.b, this.c, this.d)) {
               this.update();
               return;
            }

            this.e = false;
         }
      }
   }

   public final String getTemplate() {
      return this.s;
   }

   public final void setTemplate(String var1) {
      if (var1 != null) {
         this.z = -1984;
         this.aa = 0;
         this.ab = 0;
         this.s = var1;
         this.u = var1;
         this.setPasswordTest();
         this.v = var1.length();
         this.setOffset();
      }
   }

   public final void setMaxTextLenght(int var1) {
      this.x = var1;
   }

   public final void setIputType(int var1) {
      this.ad = var1;
   }

   @Override
   public final void perform(int var1, Object var2) {
      switch (var1) {
         case 1000:
            this.checkTimeUseImg();
      }
   }

   static {
      String[] var10000 = new String[]{"abc", "Abc", "ABC", "123"};
      int[][] var2 = new int[][]{
         {32, 48},
         {49, 69},
         {50, 84},
         {51, 85},
         {52, 68},
         {53, 71},
         {54, 74},
         {55, 67},
         {56, 66},
         {57, 77},
         {42, 128},
         {35, 137},
         {33, 113},
         {63, 97},
         {64, 121, 122},
         {46, 111},
         {44, 108}
      };
   }
}
