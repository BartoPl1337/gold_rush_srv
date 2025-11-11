package edu.io.net.command;

public class JoinGameCmdRe extends CommandRe {
    public final String clientId;

    public enum Status implements Command.Status {
        OK("Hello! Nice to meet you!"),
        NAME_ALREADY_EXISTS("Name already exists!"),
        ALREADY_CONNECTED("Player already connected!"),
        ;
        public final String msg;
        private Status(String msg) {
            this.msg = msg;
        }
    }

    public JoinGameCmdRe(Command.Status status,  String clientId) {
        super(status);
        this.clientId = clientId;
    }

    @Override
    public String toString() {
        return "JoinGameCmdRe{status='%s', clientId='%s'}"
                .formatted(status(), clientId);
    }
}
