package edu.io.net.command;

import org.jetbrains.annotations.NotNull;

public class LeaveGameCmd extends Command {
    public final @NotNull String clientId;

    public LeaveGameCmd(@NotNull String clientId) {
        this.clientId = clientId;
    }

    @Override
    public String toString() {
        return "LeaveGameCmd{" +
                "clientId='" + clientId + '\'' +
                '}';
    }
}
