package edu.io.net.command;

import org.jetbrains.annotations.NotNull;

public class LeaveGame {

    public static class Cmd extends Command {
        public final @NotNull String clientId;

        public Cmd(@NotNull String clientId) {
            this.clientId = clientId;
        }

        @Override
        public String toString() {
            return "LeaveGameCmd{" +
                    "clientId='" + clientId + '\'' +
                    '}';
        }
    }

    public static class CmdRe extends CommandRe {
        public enum Status implements Command.Status {
            OK("OK"),
            CLIENT_NOT_CONNECTED("Player with the given id is not connected!"),
            ;
            public final String msg;
            private Status(String msg) {
                this.msg = msg;
            }
        }

        public CmdRe(Command.Status status) {
            super(status);
        }

        @Override
        public String toString() {
            return "LeaveGameCmdRe{" +
                    "status=" + status() +
                    '}';
        }
    }

}
