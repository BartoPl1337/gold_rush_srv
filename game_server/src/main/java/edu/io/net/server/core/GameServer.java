package edu.io.net.server.core;

import edu.io.net.Version;
import edu.io.net.command.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import edu.io.net.command.gamestate.GameState;
import edu.io.net.server.Game;
import edu.io.net.server.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameServer {
    private final int port;
    private final Game game;

    // --- clients map
    private final Map<Socket, Client> clients = new ConcurrentHashMap<>();

    // ---
    private static Logger log() {
        return LoggerFactory.getLogger(GameServer.class);
    }

    /**
     *
     * @param port
     */
    public GameServer(int port) {
        this.port = port;
        game = new Game();
    }

    /**
     *
     * @throws IOException
     */
    public void start() throws IOException {
        try (var serverSocket = new ServerSocket(port)) {
            log().info("Server started on port {}", port);
            try {
                while (!serverSocket.isClosed()) {
                    Socket socket = serverSocket.accept();
                    var client = new Client(socket);
                    clients.put(socket, client);
                    Thread.startVirtualThread(() -> handleClient(client));
                }
            } catch (IOException e) {
                if (!serverSocket.isClosed()) {
                    log().error("Error accepting client connection", e);
                }
            }
        }
    }

    /**
     *
     * @param client
     * @param cmd
     */
    public void sendToClient(Client client, Command cmd) {
        Thread.startVirtualThread(() -> {
            try {
                var out = client.out();
                client.semaphore().acquire();
                out.writeObject(cmd);
                out.flush();
                log().info("Send: {}", cmd);
                client.semaphore().release();
            }
            catch (Exception e) {
                log().error("Error sending command", e);
            }
        });
    }

    /**
     *
     * @param cmd
     */
    public void broadcast(Command cmd) {
        for (var client : clients.values()) {
            sendToClient(client, cmd);
        }
    }

    // ---
    private void handleClient(@NotNull Client client) {
        try (var out = client.out(); var in = client.in()) {
            while (true) {
                var reqCmd = in.readObject();
                log().info("Req: {}", reqCmd);
                client.semaphore().acquire(); // block any cmd sends
                var res = switch (reqCmd) {
                    case Echo.Cmd cmd -> doEcho(cmd);
                    case Handshake.Cmd cmd -> doHandshake(cmd);
                    case JoinGame.Cmd cmd -> doJoinGame(client, cmd);
                    case LeaveGame.Cmd cmd -> doLeaveGame(client, cmd);
                    case GetInfo.Cmd cmd -> doGetInfo(client, cmd);
                    default -> {
                        log().error("Unknown command: {}", reqCmd);
                        yield CommandAck.NO_ACK ;
                    }
                };
                out.writeObject(res);
                out.flush();
                client.semaphore().release();  // now cmds can be sent
                log().info("Res: {}", res.resCmd());
            }
        } catch (EOFException | SocketException e) {
            log().error("Client disconnected", e);
        } catch (IOException | ClassNotFoundException | InterruptedException e) {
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
            int minor = Integer.parseInt(matcher.group(2));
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
            @NotNull Client client,
            @NotNull JoinGame.Cmd cmd)
            throws IOException, InterruptedException {
        var clientId = computeClientId(client.socket());
        var status = game.addPlayer(clientId, new Player(cmd));
        if (status == JoinGame.CmdRe.Status.OK) {
            client.setId(clientId);
            broadcast(new UpdateState.Cmd().add(new GameState.BoardInfo(8)));
//            broadcast(updateStateFactory.afterJoinGame());
        }
        return new CommandAck(cmd, new JoinGame.CmdRe(status, clientId));
    }

    private @NotNull CommandAck doLeaveGame(
            @NotNull Client client,
            @NotNull LeaveGame.Cmd cmd)
            throws IOException {
        Command.Status status = LeaveGame.CmdRe.Status.CLIENT_NOT_CONNECTED;
        if (clients.containsKey(client.socket())) {
            status = game.removePlayer(client.id());
        }
        return new CommandAck(cmd, new LeaveGame.CmdRe(status));
    }

    private @NotNull CommandAck doGetInfo(
            @NotNull Client client,
            @NotNull GetInfo.Cmd cmd) {
        Command.Status status;
        GetInfo.CmdRe.Info info;
        if (client == null || client.id().isBlank()) {
            status = CommandRe.Status.CLIENT_NOT_FOUND;
            info = GetInfo.CmdRe.Info.EMPTY;
        }
        else {
            status = CommandRe.Status.OK;
            info = new GetInfo.CmdRe.Info(
                    client.id(),
                    client.timestamp(),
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
