package edu.io.net.server;

import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class Game {
    private final Map<String, Player> players = new LinkedHashMap<>();
    private Thread thread;

    public void addPlayer(@NotNull String clientId, @NotNull Player player) {
        Objects.requireNonNull(clientId);
        Objects.requireNonNull(player);
        if (null != players.putIfAbsent(clientId, player)) {
            throw new IllegalStateException("Player already exists!");
        }
    }

    /**
     * Start the game
     */
    public void start() {
        thread = Thread.startVirtualThread(() -> {

        });
    }
}
