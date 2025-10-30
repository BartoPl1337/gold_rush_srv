package edu.io;

import java.io.IOException;
import java.net.URI;
import java.util.function.Consumer;

public interface NetworkConnector {
//    record Packet(Command cmd) {}

    void connect(URI uri) throws IOException;
    void disconnect() throws IOException;
    void sendToServer(Command cmd) throws IOException;
    void onMsgFromServer(Consumer<Command> cmd);
}
