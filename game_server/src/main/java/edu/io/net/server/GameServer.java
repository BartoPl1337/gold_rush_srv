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
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameServer {
    private final int port;
    private final Game game;

    private static Logger log() {
        return LoggerFactory.getLogger(GameServer.class);
    }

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
        try (var out = new ObjectOutputStream(socket.getOutputStream());
             var in = new ObjectInputStream(socket.getInputStream())) {

            while (true) {
                var reqCmd = in.readObject();
                log().info("Req: {}", reqCmd);
                var res = switch (reqCmd) {
                    case EchoCmd echoCmd -> new CommandAck(echoCmd, echoCmd);
                    case HandshakeCmd cmd -> doHandshake(cmd);
                    case JoinPlayerCmd cmd -> doJoinPlayer(socket, cmd);
                    default -> CommandAck.NO_ACK;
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

    private @NotNull CommandAck doHandshake(@NotNull HandshakeCmd cmd) {
        var status = HandshakeCmdRe.Status.OK;
        var vs = Objects.requireNonNullElse(cmd.connectorVersion, "");
        Pattern pattern = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.\\d+)?$");
        Matcher matcher = pattern.matcher(vs);
        if (matcher.matches()) {
            int major = Integer.parseInt(matcher.group(1));
//            int minor = Integer.parseInt(matcher.group(2));
            if (major < Version.MAJOR) {
                status = HandshakeCmdRe.Status.LIB_VERSION_TOO_LOW;
            }
        }
        else {
            status = HandshakeCmdRe.Status.LIB_VERSION_MALFORMED;
        }
        return new CommandAck(cmd, new HandshakeCmdRe(status));
    }

    private @NotNull CommandAck doJoinPlayer(
            @NotNull Socket socket,
            @NotNull JoinPlayerCmd cmd) {
        Command.Status status = JoinPlayerCmdRe.Status.OK;
        try {
            game.addPlayer(computeClientId(socket), new Player(cmd));
        }
        catch (IllegalArgumentException | IllegalStateException e) {
            status = JoinPlayerCmdRe.Status.NAME_ALREADY_EXISTS;
        }
        catch (Exception e) {
            status = CmdRe.Status.COMMAND_ERROR;
        }
        return new CommandAck(cmd, new JoinPlayerCmdRe(status));
    }

    private @NotNull String computeClientId(@NotNull Socket clientSocket) {
        return "%x".formatted(clientSocket.hashCode());
    }

}
