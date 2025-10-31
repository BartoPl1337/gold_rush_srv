package edu.io;

import java.io.*;
import java.net.Socket;
import java.net.URI;
import java.util.function.Consumer;

public class SocketConnector implements NetworkConnector {
    private Socket sock;
    private ObjectInputStream oIn;
    private ObjectOutputStream oOut;

    @Override
    public void connect(URI uri) throws IOException {
        sock = new Socket(uri.getHost(), uri.getPort());
        oOut = new ObjectOutputStream(sock.getOutputStream());
        oIn = new ObjectInputStream(sock.getInputStream());
    }

    @Override
    public void disconnect() throws IOException {
        sock.close();
    }

    @Override
    public void sendToServer(Command cmd) throws IOException {
        oOut.writeObject(cmd);
        oOut.flush();
    }

    @Override
    public void onCmdFromServer(Consumer<Command> cmd) {
        Thread.startVirtualThread(() -> {
            try {
                while (sock.isConnected()) {
                    cmd.accept((Command) oIn.readObject());
                }
            }
            catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}
