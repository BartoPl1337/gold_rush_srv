package edu.io.net.command;

public class JoinGameCmdRe extends Command {

    public final Command.Status status;

    public enum Status implements Command.Status {
        OK("Hello! Nice to meet you!"),
        NAME_ALREADY_EXISTS("Name already exists!"),
        ;
        public final String msg;
        private Status(String msg) {
            this.msg = msg;
        }
    }

    public JoinGameCmdRe(Command.Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "JoinGameCmdRe{status='%s'}".formatted(status);
    }
}
