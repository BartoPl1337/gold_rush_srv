package edu.io.net.server;

import edu.io.net.command.Command;
import edu.io.net.command.CommandAck;
import edu.io.net.command.EchoCmd;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameServer {
    private final int port;
    private static final List<Socket> clients = new CopyOnWriteArrayList<>();

    public GameServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (var serverSocket = new ServerSocket(port)) {
            log().info("Server started on port {}", port);
            try {
                while (!serverSocket.isClosed()) {
                    Socket socket = serverSocket.accept();
                    clients.add(socket);

                    // thread per client
                    Thread.startVirtualThread(() -> handleClient(socket));
                }
            } catch (IOException e) {
                if (!serverSocket.isClosed()) e.printStackTrace();
            }
        }
    }

    private static void handleClient(Socket socket) {
        try (socket;
             var out = new ObjectOutputStream(socket.getOutputStream());
             var in = new ObjectInputStream(socket.getInputStream())) {

            while (true) {
                var res = switch (in.readObject()) {
                    case EchoCmd echoCmd -> new CommandAck(echoCmd, echoCmd);
                    default -> CommandAck.NO_ACK;
                };
                out.writeObject(res);
                out.flush();
            }
        } catch (EOFException | SocketException e) {
            // client disconnects
            // ...
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static Logger log() {
        return LoggerFactory.getLogger(GameServer.class);
    }
}
