package nso.effect;

import nso.graphics.mGraphics;
import nso.util.MyVector;

public abstract class Effect2 {
   public static MyVector a = new MyVector();
   public static MyVector b = new MyVector();
   public static MyVector c = new MyVector();
   public static MyVector d = new MyVector();

   public abstract void update();

   public abstract void paint(mGraphics var1);
}
