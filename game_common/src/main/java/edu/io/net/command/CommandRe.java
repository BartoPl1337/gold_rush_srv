package edu.io.net.command;

import java.util.Objects;

public abstract class CommandRe extends Command {
    private final Command.Status status;

    public static final CommandRe NO_CMD =
            new CommandRe(Status.OK) {};

    public enum Status implements Command.Status {
        OK("OK"),
        INTERNAL_ERROR("Internal error"),
        CLIENT_NOT_FOUND("Client not found"),
        ;
        public final String msg;
        private Status(String msg) {
            this.msg = msg;
        }
    }

    public CommandRe(Command.Status status) {
        this.status = Objects.requireNonNullElse(status, Status.INTERNAL_ERROR);
    }

    public Command.Status status() {
        return status;
    }
}
