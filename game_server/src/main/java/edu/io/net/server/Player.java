package edu.io.net.server;

import edu.io.net.command.JoinGameCmd;

import java.util.Objects;

public class Player {
    private String name;

    public Player(JoinGameCmd cmd) {
        Objects.requireNonNull(cmd);
        name = cmd.name;
    }

    public String name() {
        return name;
    }

}
