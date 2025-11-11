package edu.io.net.command;

public class EchoCmd extends Command {
    public final String msg;

    public EchoCmd(String msg) {
        this.msg = msg;
    }

    @Override
    public String toString() {
        return "EchoCmd{msg='%s'}".formatted(msg);
    }
}
