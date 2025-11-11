package edu.io.net.command;

public class EchoCmdRe extends CommandRe {
    public final String msg;

    public EchoCmdRe(Command.Status status, String msg) {
        super(status);
        this.msg = msg;
    }

    @Override
    public String toString() {
        return "EchoCmdRe{" +
                "msg='" + msg + '\'' +
                '}';
    }
}
