package edu.io.net.server;

import edu.io.net.command.Command;
import edu.io.net.command.JoinGame;
import edu.io.net.command.LeaveGame;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class Game {
    private final Map<String, Player> players = new LinkedHashMap<>();
    private Thread thread;
    public final long gameStartedTimestamp = System.currentTimeMillis();

    public Command.Status addPlayer(
            @NotNull String clientId,
            @NotNull Player player) {
        Objects.requireNonNull(clientId);
        Objects.requireNonNull(player);
        if (null != players.putIfAbsent(clientId, player)) {
            return JoinGame.CmdRe.Status.ALREADY_CONNECTED;
        }

        return JoinGame.CmdRe.Status.OK;
    }

    public Command.Status removePlayer(
            @NotNull String clientId) {
        Objects.requireNonNull(clientId);
        if (null == players.remove(clientId)) {
            return LeaveGame.CmdRe.Status.CLIENT_NOT_CONNECTED;
        }
        return LeaveGame.CmdRe.Status.OK;
    }

    /**
     * Start the game
     */
    public void start() {
        thread = Thread.startVirtualThread(() -> {

        });
    }
}
