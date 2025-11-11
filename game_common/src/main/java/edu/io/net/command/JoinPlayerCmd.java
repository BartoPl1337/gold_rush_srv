package edu.io.net.command;

import java.net.Socket;

public class JoinPlayerCmd extends Command {
    public final String name;
    public JoinPlayerCmd(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "JoinPlayerCmd{name='%s'}".formatted(name);
    }
}
