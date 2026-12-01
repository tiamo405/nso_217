package javax.wireless.messaging;

import java.io.IOException;
import javax.microedition.io.Connection;

public interface MessageConnection extends Connection {
   Message newMessage(String var1);

   void send(Message var1) throws IOException;

   Message receive() throws IOException;
}
