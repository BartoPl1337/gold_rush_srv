package edu.io.net.server;

import edu.io.net.command.Command;
import edu.io.net.command.JoinGameCmdRe;
import edu.io.net.command.LeaveGameCmdRe;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class Game {
    private final Map<String, Player> players = new LinkedHashMap<>();
    private Thread thread;

    public Command.Status addPlayer(
            @NotNull String clientId,
            @NotNull Player player) {
        Objects.requireNonNull(clientId);
        Objects.requireNonNull(player);
        if (null != players.putIfAbsent(clientId, player)) {
            return JoinGameCmdRe.Status.ALREADY_CONNECTED;
        }

        return JoinGameCmdRe.Status.OK;
    }

    public Command.Status removePlayer(
            @NotNull String clientId) {
        Objects.requireNonNull(clientId);
        if (null == players.remove(clientId)) {
            return LeaveGameCmdRe.Status.CLIENT_NOT_CONNECTED;
        }
        return LeaveGameCmdRe.Status.OK;
    }

    /**
     * Start the game
     */
    public void start() {
        thread = Thread.startVirtualThread(() -> {

        });
    }
}
