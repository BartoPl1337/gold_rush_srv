package edu.io.net.server;

import edu.io.net.Version;
import edu.io.net.command.*;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameServer {
    private final int port;
    private final List<Socket> clients = new CopyOnWriteArrayList<>();

    private static Logger log() {
        return LoggerFactory.getLogger(GameServer.class);
    }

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
                if (!serverSocket.isClosed()) {
                    log().error("Error accepting client connection", e);
                }
            }
        }
    }

    private void handleClient(@NotNull Socket socket) {
        try (socket;
             var out = new ObjectOutputStream(socket.getOutputStream());
             var in = new ObjectInputStream(socket.getInputStream())) {

            while (true) {
                var reqCmd = in.readObject();
                log().info("Received: {}", reqCmd);
                var res = switch (reqCmd) {
                    case EchoCmd echoCmd -> new CommandAck(echoCmd, echoCmd);
                    case HandshakeCmd cmd -> doHandshake(cmd);
                    default -> CommandAck.NO_ACK;
                };
                out.writeObject(res);
                out.flush();
            }
        } catch (EOFException | SocketException e) {
            log().error("Client disconnected", e);
        } catch (IOException | ClassNotFoundException e) {
            log().error("Error while handling client requests", e);
        }
    }

    private CommandAck doHandshake(@NotNull HandshakeCmd cmd) {
        var status = HandshakeReCmd.Status.OK;
        var vs = Objects.requireNonNullElse(cmd.connectorVersion, "");
        Pattern pattern = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.\\d+)?$");
        Matcher matcher = pattern.matcher(vs);
        if (matcher.matches()) {
            int major = Integer.parseInt(matcher.group(1));
//            int minor = Integer.parseInt(matcher.group(2));
            if (major < Version.MAJOR) {
                status = HandshakeReCmd.Status.LIB_VERSION_TOO_LOW;
            }
        }
        else {
            status = HandshakeReCmd.Status.LIB_VERSION_MALFORMED;
        }
        return new CommandAck(cmd, new HandshakeReCmd(status));
    }
}
