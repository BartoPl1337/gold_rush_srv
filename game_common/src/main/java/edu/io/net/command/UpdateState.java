package edu.io.net.command;

import edu.io.net.command.gamestate.GameState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class UpdateState {

    public static class Cmd extends Command {
        public final List<GameState> stateInfoList = new ArrayList<>();

        public UpdateState.Cmd add(GameState stateInfo) {
            Objects.requireNonNull(stateInfo, "stateInfo can't be null");
            stateInfoList.add(stateInfo);
            return this;
        }

        @Override
        public String toString() {
            return "UpdateStateCmd{%s}"
                    .formatted(stateInfoList.toString());
        }
    }

    public static class CmdRe extends CommandRe {
        public enum Status implements Command.Status {
            OK("Updated"),
            ;
            public final String msg;
            Status(String msg) {
                this.msg = msg;
            }
        }

        public CmdRe(Command.Status status) {
            super(status);
        }

        @Override
        public String toString() {
            return "UpdateStateCmdRe{status='%s'}"
                    .formatted(status());
        }
    }
}