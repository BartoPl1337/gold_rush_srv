package edu.io.net.command;

public class GetInfo {

    public static class Cmd extends Command {
        public Cmd() {
        }
    }


    public static class CmdRe extends CommandRe {
        public CmdRe(Command.Status status) {
            super(status);
        }
    }
}
