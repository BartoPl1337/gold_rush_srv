package edu.io.net.command;

public class EchoCmd extends Command {
    private final String msg;

    public EchoCmd(String msg) {
        this.msg = msg;
    }

    public String msg() {
        return msg;
    }

    @Override
    public String toString() {
        return "EchoCmd{msg='%s'}"
                .formatted(msg);
    }
}
