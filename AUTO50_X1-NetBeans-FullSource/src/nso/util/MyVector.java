package nso.util;

import java.util.Vector;

public final class MyVector extends Vector {
   @Override
   public final synchronized void addElement(Object var1) {
      super.addElement(var1);
   }

   @Override
   public final synchronized Object elementAt(int var1) {
      return super.elementAt(var1);
   }

   @Override
   public final synchronized void removeAllElements() {
      super.removeAllElements();
   }

   @Override
   public final synchronized boolean removeElement(Object var1) {
      return super.removeElement(var1);
   }

   @Override
   public final synchronized void insertElementAt(Object var1, int var2) {
      super.insertElementAt(var1, var2);
   }

   @Override
   public final synchronized void removeElementAt(int var1) {
      super.removeElementAt(var1);
   }
}
