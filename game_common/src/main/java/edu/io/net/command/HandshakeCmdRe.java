package edu.io.net.command;

import edu.io.net.Version;

public class HandshakeCmdRe extends Command {
    public final Command.Status status;

    public enum Status implements Command.Status {
        OK("Welcome to the game!"),
        LIB_VERSION_TOO_LOW("Upgrade library to version %d.%d.x"
                .formatted(Version.MAJOR, Version.MINOR)),
        LIB_VERSION_MALFORMED("Malformed library version. " +
                "Expected format: MAJOR.MINOR[.BUILD], e.g. 1.2 or 1.2.13"),
        ;

        public final String msg;
        Status(String msg) {
            this.msg = msg;
        }
    }

    public HandshakeCmdRe(Command.Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "HandshakeReCmd{status=%s}".formatted(status);
    }
}
