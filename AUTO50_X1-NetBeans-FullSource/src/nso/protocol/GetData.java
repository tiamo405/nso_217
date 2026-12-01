package nso.protocol;

public class GetData {
   public static boolean isContains(String var0) {
      if (Controller.listTextBlock.size() > 0) {
         for (int var1 = 0; var1 < Controller.listTextBlock.size(); var1++) {
            String var2 = (String)Controller.listTextBlock.elementAt(var1);
            if (var0.toLowerCase().indexOf(var2) != -1) {
               return true;
            }
         }
      }

      return false;
   }
}
