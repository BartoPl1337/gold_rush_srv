package edu.io;

import java.io.IOException;
import java.net.URI;

public interface NetworkConnector {
    record Packet(Command cmd) {}

    void connect(URI uri) throws IOException;
    void disconnect() throws IOException;
    void send(Packet packet) throws IOException;
}
