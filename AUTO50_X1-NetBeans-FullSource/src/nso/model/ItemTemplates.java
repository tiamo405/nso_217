package nso.model;

import nso.util.mHashtable;

public final class ItemTemplates {
   public static mHashtable a = new mHashtable();

   public static void add(ItemTemplate var0) {
      a.put(new Short(var0.id), var0);
   }

   public static ItemTemplate getPart(short var0) {
      return (ItemTemplate)a.conskey(new Short(var0));
   }

   public static short getIcon(short var0) {
      return getPart(var0).iconID;
   }
}
