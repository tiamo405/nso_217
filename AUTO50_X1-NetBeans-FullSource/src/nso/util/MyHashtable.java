package nso.util;

import java.util.Hashtable;

public final class MyHashtable extends Hashtable {
   public final synchronized Object putValue(String var1, Object var2) {
      return super.put(var1, var2);
   }

   @Override
   public final synchronized void clear() {
      super.clear();
   }

   @Override
   public final synchronized Object remove(Object var1) {
      return super.remove(var1);
   }

   public final synchronized Object getValue(String var1) {
      return super.get(var1);
   }
}
