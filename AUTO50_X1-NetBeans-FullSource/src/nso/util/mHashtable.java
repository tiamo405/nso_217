package nso.util;

import java.util.Hashtable;

public final class mHashtable {
   public Hashtable a = new Hashtable();

   public final Object conskey(Object var1) {
      return this.a.get(var1);
   }

   @Override
   public final boolean equals(Object var1) {
      return this.a.equals(var1);
   }

   public final void put(Object var1, Object var2) {
      this.a.put(var1, var2);
   }
}
