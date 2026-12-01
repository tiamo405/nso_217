package nso.model;

import nso.util.mHashtable;

public final class Skills {
   private static mHashtable a = new mHashtable();

   public static void add(Skill var0) {
      a.put(new Short(var0.skillId), var0);
   }

   public static Skill get(short var0) {
      return (Skill)a.conskey(new Short(var0));
   }
}
