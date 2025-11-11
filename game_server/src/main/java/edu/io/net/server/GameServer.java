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
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameServer {
    private final int port;
    private final Game game;

    // --- clients map
    private record ClientEntry(String clientId, long timestamp) {
        public ClientEntry(String clientId) {
            this(clientId, System.currentTimeMillis());
        }
        public ClientEntry() {
            this("");
        }
    }
    private Map<Socket, ClientEntry> clients = new ConcurrentHashMap<>();

    // ---
    private static Logger log() {
        return LoggerFactory.getLogger(GameServer.class);
    }

    // ---
    public GameServer(int port) {
        this.port = port;
        game = new Game();
    }

    public void start() throws IOException {
        try (var serverSocket = new ServerSocket(port)) {
            log().info("Server started on port {}", port);
            try {
                while (!serverSocket.isClosed()) {
                    Socket socket = serverSocket.accept();
                    clients.put(socket, new ClientEntry());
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
        try (var out = new ObjectOutputStream(socket.getOutputStream());
             var in = new ObjectInputStream(socket.getInputStream())) {
            while (true) {
                var reqCmd = in.readObject();
                log().info("Req: {}", reqCmd);
                var res = switch (reqCmd) {
                    case Echo.Cmd cmd -> doEcho(cmd);
                    case Handshake.Cmd cmd -> doHandshake(cmd);
                    case JoinGame.Cmd cmd -> doJoinGame(socket, cmd);
                    case LeaveGame.Cmd cmd -> doLeaveGame(socket, cmd);
                    case GetInfo.Cmd cmd -> doGetInfo(socket, cmd);
                    default -> {
                        log().error("Unknown command: {}", reqCmd);
                        yield CommandAck.NO_ACK ;
                    }
                };
                out.writeObject(res);
                out.flush();
                log().info("Res: {}", res.resCmd());
            }
        } catch (EOFException | SocketException e) {
            log().error("Client disconnected", e);
        } catch (IOException | ClassNotFoundException e) {
            log().error("Error while handling client requests", e);
        }
    }

    private @NotNull CommandAck doHandshake(@NotNull Handshake.Cmd cmd) {
        var status = Handshake.CmdRe.Status.OK;
        var vs = Objects.requireNonNullElse(cmd.connectorVersion, "");
        Pattern pattern = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.\\d+)?$");
        Matcher matcher = pattern.matcher(vs);
        if (matcher.matches()) {
            int major = Integer.parseInt(matcher.group(1));
            //int minor = Integer.parseInt(matcher.group(2));
            if (major < Version.MAJOR) {
                status = Handshake.CmdRe.Status.LIB_VERSION_TOO_LOW;
            }
        }
        else {
            status = Handshake.CmdRe.Status.LIB_VERSION_MALFORMED;
        }
        return new CommandAck(cmd, new Handshake.CmdRe(status));
    }

    /**
     *
     */
    private @NotNull CommandAck doEcho(@NotNull Echo.Cmd cmd) {
        return new CommandAck(cmd, new Echo.CmdRe(CommandRe.Status.OK, cmd.msg));
    }

    /**
     *
     */
    private @NotNull CommandAck doJoinGame(
            @NotNull Socket socket,
            @NotNull JoinGame.Cmd cmd) {
        var clientId = computeClientId(socket);
        var status = game.addPlayer(clientId, new Player(cmd));
        if (status == JoinGame.CmdRe.Status.OK) {
            clients.put(socket, new ClientEntry(clientId));
        }
        return new CommandAck(cmd, new JoinGame.CmdRe(status, clientId));
    }

    private @NotNull CommandAck doLeaveGame(
            @NotNull Socket socket,
            @NotNull LeaveGame.Cmd cmd) {
        Command.Status status = LeaveGame.CmdRe.Status.CLIENT_NOT_CONNECTED;
        if (clients.containsKey(socket)) {
            status = game.removePlayer(clients.get(socket).clientId());
        }
        if (status == LeaveGame.CmdRe.Status.OK) {
           clients.put(socket, new ClientEntry());
        }
        return new CommandAck(cmd, new LeaveGame.CmdRe(status));
    }

    private @NotNull CommandAck doGetInfo(
            @NotNull Socket socket,
            @NotNull GetInfo.Cmd cmd) {
        Command.Status status;
        GetInfo.CmdRe.Info info;
        var ce = clients.get(socket);
        if (ce == null || ce.clientId.isBlank()) {
            status = CommandRe.Status.CLIENT_NOT_FOUND;
            info = GetInfo.CmdRe.Info.EMPTY;
        }
        else {
            status = CommandRe.Status.OK;
            info = new GetInfo.CmdRe.Info(
                    ce.clientId(),
                    ce.timestamp(),
                    game.gameStartedTimestamp
            );
        }
        return new CommandAck(cmd,
                new GetInfo.CmdRe(status, info));
    }

    // ---
    private @NotNull String computeClientId(@NotNull Socket clientSocket) {
        return "%x".formatted(clientSocket.hashCode());
    }

}
