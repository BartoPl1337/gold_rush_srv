package edu.io.net.server.core;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.Semaphore;

public class Client {
    private String id;
    private final long timestamp;
    private final Semaphore semaphore;
    private final Socket socket;
    private final ObjectOutputStream oOut;
    private final ObjectInputStream oIn;

    public Client(Socket socket, String id, long timestamp)
            throws IOException {
        this.id = id;
        this.timestamp = timestamp;
        this.semaphore = new Semaphore(1);
        this.socket = socket;
        this.oOut = new ObjectOutputStream(socket.getOutputStream());
        this.oIn = new ObjectInputStream(socket.getInputStream());
    }

    public Client(Socket socket, String clientId)
            throws IOException {
        this(socket, clientId, System.currentTimeMillis());
    }

    public Client(Socket socket)
            throws IOException {
        this(socket, "");
    }

    public String id() {
        return id;
    }
    public void setId(String clientId) {
        this.id = clientId;
    }

    public long timestamp() {
        return timestamp;
    }

    public Semaphore semaphore() {
        return semaphore;
    }

    public Socket socket() {
        return socket;
    }
    public ObjectOutputStream out() {
        return oOut;
    }
    public ObjectInputStream in() {
        return oIn;
    }
}

