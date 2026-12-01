package nso.ui;

import javax.microedition.lcdui.Image;
import nso.app.GameCanvas;
import nso.chat.ChatManager;
import nso.chat.ChatPopup;
import nso.chat.ChatTab;
import nso.graphics.Paint;
import nso.graphics.mFont;
import nso.graphics.mGraphics;
import nso.model.Char;
import nso.protocol.Service;
import nso.resource.TextGame;
import nso.screen.GameScr;
import nso.util.MyVector;
import nso.util.Res;

public final class Menu implements IActionListener {
   public boolean a;
   private MyVector f;
   public int b;
   private int g;
   private int h;
   private int i;
   private int j;
   private int k;
   private static int l;
   private static int m;
   private static int n;
   private static int o;
   private Command1 p = new Command1(TextGame.doa, 0);
   private Command1 q;
   private Command1 r;
   private static Image s = GameCanvas.loadImage("/hd/btnlBig0.png");
   private static Image t = GameCanvas.loadImage("/hd/btnlBig1.png");
   public boolean c;
   public boolean d;
   private int u;
   private int v;
   private int w;
   private int[] x;
   private boolean y;
   private boolean z;
   private int aa;
   private int ab;
   public byte e;
   private int ac;
   private int ad;

   public Menu() {
      this.q = GameCanvas.g ? null : new Command1(TextGame.ah, 0, GameCanvas.aa - 71, GameCanvas.ab - mScreen.f + 1);
      this.r = null;
      this.x = new int[3];
   }

   public final void startAt(MyVector var1) {
      this.c = false;
      this.d = false;
      ChatPopup.f = null;
      InfoDlg.hide();
      if (var1.size() != 0) {
         this.f = var1;
         this.i = 60;
         this.j = 60;

         for (int var2 = 0; var2 < var1.size(); var2++) {
            Command1 var3 = (Command1)var1.elementAt(var2);
            if (mFont.j.setColor(var3.a) > this.i - 8) {
               var3.b = mFont.j.splitStrInLine(var3.a, this.i - 8);
            }
         }

         this.g = (GameCanvas.aa - var1.size() * this.i) / 2;
         if (this.g < 1) {
            this.g = 1;
         }

         this.h = GameCanvas.ab - this.j - (Paint.f + 1);
         if (GameCanvas.g) {
            this.h -= 3;
         }

         this.k = this.h;
         this.a = true;
         this.b = 0;
         if ((n = this.f.size() * this.i - GameCanvas.aa) < 0) {
            n = 0;
         }

         l = 0;
         m = 0;
         o = 50;
         this.u = var1.size() * this.i - 1;
         if (this.u > GameCanvas.aa - 2) {
            this.u = GameCanvas.aa - 2;
         }

         if (GameCanvas.g) {
            this.b = -1;
         }
      }
   }

   public final void update() {
      if (this.a) {
         if (this.e > 0) {
            this.e--;
         }

         boolean var1 = false;
         if (GameCanvas.n[2] || GameCanvas.n[4]) {
            var1 = true;
            this.b--;
            if (this.b < 0) {
               this.b = this.f.size() - 1;
            }
         } else if (GameCanvas.n[8] || GameCanvas.n[6]) {
            var1 = true;
            this.b++;
            if (this.b > this.f.size() - 1) {
               this.b = 0;
            }
         } else if (GameCanvas.n[5]) {
            if (this.r != null) {
               if (this.r.d > 0) {
                  if (this.r.c == GameScr.gI()) {
                     GameScr.gI().actionPerform(this.r.d, this.r.k);
                  } else {
                     this.perform(this.r.d, this.r.k);
                  }
               }
            } else {
               this.aa = 2;
            }
         } else if (GameCanvas.n[12]) {
            if (this.p.d > 0) {
               this.perform(this.p.d, this.p.k);
            } else {
               this.aa = 2;
            }
         } else if (!this.c && (GameCanvas.n[13] || mScreen.getCmdPointerLast(this.q))) {
            this.a = false;
            InfoDlg.hide();
            if (this.d) {
               Service.gI().menu((byte)1, Char.getMyChar().npcFocus.npcTemplate.npcTemplateId, GameCanvas.af.b, 0);
               this.d = false;
            }
         }

         this.r = null;
         if (GameScr.cm && !GameCanvas.g) {
            Object var2 = null;
            Object var3 = null;
            if (this.b != -1) {
               var3 = (Command1)this.f.elementAt(this.b);
               if ((var2 = ChatManager.gI().findTab(((Command1)var3).a)) != null && ((ChatTab)var2).a == 2) {
                  this.r = new Command1(TextGame.ai, this, 1000, var2);
               }
            }
         }

         if (var1) {
            if ((l = this.b * this.i + this.i - GameCanvas.aa / 2) > n) {
               l = n;
            }

            if (l < 0) {
               l = 0;
            }

            if (this.b == this.f.size() - 1 || this.b == 0) {
               m = l;
            }
         }

         if (this.e <= 0 && !this.c && GameCanvas.r && !GameCanvas.isPointer(this.g, this.h, this.u, this.j) && !this.y) {
            this.v = this.w = 0;
            this.y = false;
            this.a = false;
            GameCanvas.r = false;
         } else {
            if (GameCanvas.p) {
               if (!this.y && GameCanvas.isPointer(this.g, this.h, this.u, this.j)) {
                  for (int var7 = 0; var7 < this.x.length; var7++) {
                     this.x[0] = GameCanvas.s;
                  }

                  this.w = GameCanvas.s;
                  this.y = true;
                  this.z = this.ab != 0;
                  this.ab = 0;
               } else if (this.y) {
                  this.v++;
                  if (this.v > 5 && this.w == GameCanvas.s && !this.z) {
                     this.w = -1000;
                     this.b = (l + GameCanvas.s - this.g) / this.i;
                  }

                  int var6;
                  if ((var6 = GameCanvas.s - this.x[0]) != 0 && this.b != -1) {
                     this.b = -1;
                  }

                  for (int var10 = this.x.length - 1; var10 > 0; var10--) {
                     this.x[var10] = this.x[var10 - 1];
                  }

                  this.x[0] = GameCanvas.s;
                  if ((l -= var6) < 0) {
                     l = 0;
                  }

                  if (l > n) {
                     l = n;
                  }

                  if (m < 0 || m > n) {
                     var6 /= 2;
                  }

                  m -= var6;
               }
            }

            if (GameCanvas.r && this.y) {
               int var8 = GameCanvas.s - this.x[0];
               GameCanvas.r = false;
               if (Res.abs(var8) < 20 && Res.abs(GameCanvas.s - this.w) < 20 && !this.z) {
                  this.ab = 0;
                  l = m;
                  this.w = -1000;
                  this.b = (l + GameCanvas.s - this.g) / this.i;
                  this.v = 0;
                  this.aa = 10;
               } else if (this.b != -1 && this.v > 5) {
                  this.v = 0;
                  this.aa = 1;
               } else if (this.b == -1 && !this.z) {
                  if (m < 0) {
                     l = 0;
                  } else if (m > n) {
                     l = n;
                  } else {
                     byte var4;
                     int var11;
                     if ((var11 = GameCanvas.s - this.x[0] + (this.x[0] - this.x[1]) + (this.x[1] - this.x[2])) > 10) {
                        var4 = 10;
                     } else if (var11 < -10) {
                        var4 = -10;
                     } else {
                        var4 = 0;
                     }

                     this.ab = -var4 * 100;
                  }
               }

               this.y = false;
               this.v = 0;
               GameCanvas.r = false;
            }

            GameCanvas.clearKeyPressed();
            GameCanvas.clearKeyHold();
         }
      }
   }

   public final void paint(mGraphics var1) {
      try {
         var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
         var1.translate(-m, 0);
         if (GameCanvas.g) {
            for (int var7 = 0; var7 < this.f.size(); var7++) {
               if (var7 == this.b) {
                  var1.drawImage(t, this.g + var7 * this.i + 1, this.k + 1, 0);
               } else {
                  var1.drawImage(s, this.g + var7 * this.i + 1, this.k + 1, 0);
               }

               String[] var8;
               if ((var8 = ((Command1)this.f.elementAt(var7)).b) == null) {
                  var8 = new String[]{((Command1)this.f.elementAt(var7)).a};
               }

               int var9 = this.k + (this.j - var8.length * 14) / 2 + 1;

               for (int var10 = 0; var10 < var8.length; var10++) {
                  if (GameScr.cm) {
                     if (ChatManager.gI().findWaitPerson(var8[var10])) {
                        if (GameCanvas.w % 10 > 5) {
                           mFont.l.drawString(var1, var8[var10], this.g + var7 * this.i + this.i / 2 - 2, var9 + var10 * 14, 2);
                        } else {
                           mFont.j.drawString(var1, var8[var10], this.g + var7 * this.i + this.i / 2 - 2, var9 + var10 * 14, 2);
                        }
                     } else {
                        mFont.j.drawString(var1, var8[var10], this.g + var7 * this.i + this.i / 2 - 2, var9 + var10 * 14, 2);
                     }
                  } else {
                     mFont.j.drawString(var1, var8[var10], this.g + var7 * this.i + this.i / 2 - 2, var9 + var10 * 14, 2);
                  }
               }
            }
         } else {
            for (int var2 = 0; var2 < this.f.size(); var2++) {
               if (var2 == this.b) {
                  var1.drawImage(t, this.g + var2 * this.i + 1, this.k + 1 - 23, 0);
               } else {
                  var1.drawImage(s, this.g + var2 * this.i + 1, this.k + 1 - 23, 0);
               }

               String[] var3;
               if ((var3 = ((Command1)this.f.elementAt(var2)).b) == null) {
                  var3 = new String[]{((Command1)this.f.elementAt(var2)).a};
               }

               int var4 = this.k + (this.j - var3.length * 14) / 2 + 1 - 23;

               for (int var5 = 0; var5 < var3.length; var5++) {
                  if (GameScr.cm) {
                     if (ChatManager.gI().findWaitPerson(var3[var5])) {
                        if (GameCanvas.w % 10 > 5) {
                           mFont.l.drawString(var1, var3[var5], this.g + var2 * this.i + this.i / 2 - 2, var4 + var5 * 14, 2);
                        } else {
                           mFont.j.drawString(var1, var3[var5], this.g + var2 * this.i + this.i / 2 - 2, var4 + var5 * 14, 2);
                        }
                     } else {
                        mFont.j.drawString(var1, var3[var5], this.g + var2 * this.i + this.i / 2 - 2, var4 + var5 * 14, 2);
                     }
                  } else {
                     mFont.j.drawString(var1, var3[var5], this.g + var2 * this.i + this.i / 2 - 2, var4 + var5 * 14, 2);
                  }
               }
            }
         }

         var1.translate(-var1.getTranslateX(), -var1.getTranslateY());
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   public final void checkTimeUseImg() {
      if (this.ab != 0 && !this.y) {
         if ((l = l + this.ab / 100) < 0) {
            l = 0;
         } else if (l > n) {
            l = n;
         } else {
            m = l;
         }

         this.ab = this.ab * 9 / 10;
         if (this.ab < 100 && this.ab > -100) {
            this.ab = 0;
         }
      }

      if (m != l && !this.y) {
         this.ac = l - m << 2;
         this.ad = this.ad + this.ac;
         m = m + (this.ad >> 4);
         this.ad &= 15;
      }

      if (this.k > this.h) {
         int var1;
         if ((var1 = this.k - this.h >> 1) < 1) {
            var1 = 1;
         }

         this.k -= var1;
      }

      if (o != 0 && (o >>= 1) < 0) {
         o = 0;
      }

      if (this.aa > 0) {
         this.aa--;
         GameScr.cm = false;
         if (this.aa == 0) {
            this.a = false;
            Command1 var2;
            if (this.b >= 0 && (var2 = (Command1)this.f.elementAt(this.b)) != null) {
               var2.performAction();
            }
         }
      }
   }

   @Override
   public final void perform(int var1, Object var2) {
      if (var1 == 1000) {
         ChatTab var3 = (ChatTab)var2;
         this.f.removeAllElements();
         ChatManager.gI().removeFromWaitList(var3.b);
         ChatManager.gI().a.removeElement(var3);

         for (int var5 = 0; var5 < ChatManager.gI().a.size(); var5++) {
            ChatTab var4 = (ChatTab)ChatManager.gI().a.elementAt(var5);
            this.f.addElement(new Command1(var4.b, (IActionListener)null, 12001, new Integer(var5)));
         }

         this.f.addElement(new Command1(TextGame.pq, (IActionListener)null, 12006, null));
         this.f.addElement(new Command1(TextGame.pr, (IActionListener)null, 12008, null));

         for (int var6 = 0; var6 < this.f.size(); var6++) {
            Command1 var7 = (Command1)this.f.elementAt(var6);
            if (mFont.j.setColor(var7.a) > this.i - 8) {
               var7.b = mFont.j.splitStrInLine(var7.a, this.i - 8);
            }
         }

         n = this.f.size() * this.i - GameCanvas.aa;
         if ((l = this.b * this.i + this.i - GameCanvas.aa / 2) > n) {
            l = n;
         }

         if (l < 0) {
            l = 0;
         }

         if (this.b == this.f.size() - 1 || this.b == 0) {
            m = l;
         }
      }
   }
}
