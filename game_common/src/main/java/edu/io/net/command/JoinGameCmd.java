package edu.io.net.command;

public class JoinGameCmd extends Command {
    public final String name;
    public JoinGameCmd(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "JoinGameCmd{name='%s'}".formatted(name);
    }
}
