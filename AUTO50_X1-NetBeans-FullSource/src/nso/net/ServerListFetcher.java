package nso.net;

final class ServerListFetcher implements Runnable {
   @Override
   public final void run() {
      String var1 = null;

      try {
         var1 = Client.fetchServerList();
      } finally {
         Client.deliverServerList(var1);
      }
   }
}
