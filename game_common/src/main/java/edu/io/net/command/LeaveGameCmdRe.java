package edu.io.net.command;

public class LeaveGameCmdRe extends CommandRe {
    public enum Status implements Command.Status {
        OK("OK"),
        CLIENT_NOT_CONNECTED("Player with the given id is not connected!"),
        ;
        public final String msg;
        private Status(String msg) {
            this.msg = msg;
        }
    }

    public LeaveGameCmdRe(Command.Status status) {
        super(status);
    }

    @Override
    public String toString() {
        return "LeaveGameCmdRe{" +
                "status=" + status() +
                '}';
    }
}
