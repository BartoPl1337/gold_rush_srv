package edu.io.net.command;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class HandshakeCmd extends Command {
    public final String connectorVersion;
    public final Map<String, String> metadata;
    public HandshakeCmd(@NotNull String connectorVersion) {
        this(connectorVersion, null);
    }
    public HandshakeCmd(
            @NotNull String connectorVersion,
            @NotNull Map<String, String> metadata) {
        this.connectorVersion = Objects.requireNonNull(connectorVersion);
        this.metadata = Objects.requireNonNullElse(metadata, new HashMap<>());
    }

    @Override
    public String toString() {
        return "HandshakeCmd{connectorVersion=%s, metadata=%s}"
                .formatted(connectorVersion, metadata);
    }
}
