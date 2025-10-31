package edu.io;

import java.io.*;
import java.net.Socket;
import java.net.URI;
import java.util.function.Consumer;

public class SocketConnector implements NetworkConnector {
    private Socket sock;
    private InputStream sockIn;
    private OutputStream sockOut;

    @Override
    public void connect(URI uri) throws IOException {
        sock = new Socket(uri.getHost(), uri.getPort());
        sockIn = sock.getInputStream();
        sockOut = sock.getOutputStream();
    }

    @Override
    public void disconnect() throws IOException {
        sock.close();
    }

    @Override
    public void sendToServer(Command cmd) throws IOException {
        new ObjectOutputStream(sockOut).writeObject(cmd);
        sockOut.flush();
    }

    @Override
    public void onMsgFromServer(Consumer<Command> cmd) {
        Thread.startVirtualThread(() -> {
            try (var in = new ObjectInputStream(sockIn)) {
                cmd.accept((Command)in.readObject());
            }
            catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}
