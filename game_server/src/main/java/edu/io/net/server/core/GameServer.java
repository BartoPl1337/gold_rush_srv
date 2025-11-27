package edu.io.net.server.core;

import edu.io.net.Version;
import edu.io.net.command.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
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

/**
 * Represents the main TCP-based game server responsible for accepting
 * client connections, receiving commands and returning responses.
 * <p>
 * A {@code GameServer} listens on a specified port and spawns a new
 * virtual thread for each connected client. Every client is wrapped
 * in a {@link Client} object containing the network socket, I/O
 * streams and metadata. Commands sent by clients are processed
 * synchronously within their handling thread and responses are
 * returned to the corresponding client.
 * <p>
 * The server maintains an internal {@link Game} instance that holds
 * game state and logic. High-level commands such as joining a game,
 * leaving a game or requesting game information are delegated to the
 * game engine. Any command can optionally trigger a broadcast to all
 * connected clients.
 * <p>
 * This implementation uses {@code Thread.startVirtualThread} for
 * efficient concurrency. Message sending is protected by a per-client
 * semaphore to guarantee atomic writes over {@link
 * ObjectOutputStream}.
 */
public class GameServer {
    private final int port;
    private final Game game;

    private final Map<Socket, Client> clients = new ConcurrentHashMap<>();

    private static Logger log() {
        return LoggerFactory.getLogger(GameServer.class);
    }

    /**
     * Creates a new game server listening on the given port.
     *
     * @param port TCP port on which the server will listen for
     *             incoming client connections
     */
    public GameServer(int port) {
        this.port = port;
        game = new Game();
    }

    /**
     * Starts the server and begins accepting incoming client
     * connections.
     * <p>
     * For each accepted {@link Socket}, a new {@link Client} instance
     * is created and a virtual thread is launched to handle client
     * communication. This method blocks until the server socket is
     * closed.
     *
     * @throws IOException if the server socket cannot be opened or an
     *                     error occurs while accepting clients
     */
    public void start() throws IOException {
        try (var serverSocket = new ServerSocket(port)) {
            log().info("Server started on port {}", port);
            try {
                while (!serverSocket.isClosed()) {
                    Socket socket = serverSocket.accept();
                    var client = new Client(socket);
                    log().info("Accepted connection from {}",
                            socket.getLocalSocketAddress());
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
     * Sends a command to a single client asynchronously.
     * <p>
     * The operation is performed in a new virtual thread. Writes to
     * the client's output stream are serialized using its semaphore
     * to ensure safe and ordered communication.
     *
     * @param client target client
     * @param cmd command to send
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
            catch (Exception ignore) {}
        });
    }

    /**
     * Sends a given command to all currently connected clients.
     *
     * @param cmd broadcast payload
     */
    public void broadcast(Command cmd) {
        for (var client : clients.values()) {
            sendToClient(client, cmd);
        }
    }

    /**
     * Handles communication with a single client. This method runs in
     * a dedicated virtual thread created during the accept loop.
     * <p>
     * Incoming objects are read from the client's input stream and
     * dispatched based on their runtime type. Each supported command
     * results in a corresponding {@link CommandAck} response. Unknown
     * commands generate {@link CommandAck#NO_ACK}.
     * <p>
     * The method continues processing messages until the client
     * disconnects or an I/O error occurs.
     *
     * @param client client whose messages are being processed
     */
    private void handleClient(@NotNull Client client) {
        try (var out = client.out(); var in = client.in()) {
            while (true) {
                try {
                    var reqCmd = in.readObject();
                    log().info("Req: {}", reqCmd);
                    client.semaphore().acquire();
                    var res = switch (reqCmd) {
                        case Echo.Cmd cmd -> doEcho(cmd);
                        case Handshake.Cmd cmd -> doHandshake(cmd);
                        case JoinGame.Cmd cmd -> doJoinGame(client, cmd);
                        case LeaveGame.Cmd cmd -> doLeaveGame(client, cmd);
                        case GetInfo.Cmd cmd -> doGetInfo(client, cmd);
                        default -> {
                            log().error("Unknown command: {}", reqCmd);
                            yield CommandAck.NO_ACK;
                        }
                    };
                    out.writeObject(res);
                    out.flush();
                    client.semaphore().release();
                    log().info("Res: {}", res.resCmd());
                } catch (Exception e) {
                    log().warn("Client disconnected: {}", client.id());
                    break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Handles a handshake command sent by a newly connected client.
     * <p>
     * Validates the client connector version format and checks whether
     * it is compatible with the server-side protocol version defined
     * in {@link Version}. Validation errors are returned as specific
     * status codes.
     *
     * @param cmd received handshake command
     * @return acknowledgment wrapping the validation result
     */
    private @NotNull CommandAck doHandshake(@NotNull Handshake.Cmd cmd) {
        var status = Handshake.CmdRe.Status.OK;
        var vs = Objects.requireNonNullElse(cmd.connectorVersion, "");
        Pattern pattern = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.\\d+)?$");
        Matcher matcher = pattern.matcher(vs);
        if (matcher.matches()) {
            int major = Integer.parseInt(matcher.group(1));
            int minor = Integer.parseInt(matcher.group(2));
            if (major < Version.MAJOR ||
                    (major == Version.MAJOR && minor < Version.MINOR)) {
                status = Handshake.CmdRe.Status.LIB_VERSION_TOO_LOW;
            }
        }
        else {
            status = Handshake.CmdRe.Status.LIB_VERSION_MALFORMED;
        }
        return new CommandAck(cmd, new Handshake.CmdRe(status));
    }

    /**
     * Returns the received echo message back to the client.
     *
     * @param cmd echo command with user payload
     * @return acknowledgment containing the same message
     */
    private @NotNull CommandAck doEcho(@NotNull Echo.Cmd cmd) {
        return new CommandAck(cmd, new Echo.CmdRe(CommandRe.Status.OK, cmd.msg));
    }

    /**
     * Attempts to add the client to the active game session.
     * <p>
     * A unique client identifier is computed from the socket. If the
     * operation succeeds, the client's ID is stored and a broadcast is
     * sent to update global game state.
     *
     * @param client client sending the join request
     * @param cmd join-game request command
     * @return acknowledgment with join status and assigned client ID
     * @throws IOException if sending an update fails
     * @throws InterruptedException if semaphore acquisition is blocked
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

    /**
     * Removes the client from the active game session.
     *
     * @param client client requesting to leave
     * @param cmd leave-game command
     * @return acknowledgment containing the result code
     * @throws IOException if an I/O error occurs
     */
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

    /**
     * Returns information about the requesting client and the global
     * game state.
     *
     * @param client requesting client
     * @param cmd get-info command sent by the client
     * @return acknowledgment containing player info and timestamps
     */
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

    /**
     * Computes a deterministic text identifier for a newly connected
     * client. The value is derived from the socket's hash code.
     *
     * @param clientSocket socket associated with the client
     * @return textual identifier for the client
     */
    private @NotNull String computeClientId(@NotNull Socket clientSocket) {
        return "%x".formatted(clientSocket.hashCode());
    }

}
