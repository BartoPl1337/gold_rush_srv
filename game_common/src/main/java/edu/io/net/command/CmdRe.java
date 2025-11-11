package edu.io.net.command;

public class CmdRe extends Command {
    public enum Status implements Command.Status {
        OK("OK"),
        INTERNAL_ERROR("Internal error"),
        COMMAND_ERROR("Error while executing command"),
        ;
        public final String msg;
        private Status(String msg) {
            this.msg = msg;
        }
    }

}

