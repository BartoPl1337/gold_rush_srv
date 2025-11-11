package edu.io.net.server;

import edu.io.net.command.JoinPlayerCmd;

import java.util.Objects;

public class Player {
    private String name;

    public Player(JoinPlayerCmd cmd) {
        Objects.requireNonNull(cmd);
        name = cmd.name;
    }

    public String name() {
        return name;
    }

}
