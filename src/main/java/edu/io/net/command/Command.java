package edu.io.net.command;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a serializable command that can be transmitted between
 * the game client and the server.
 * <p>
 * Each instance of this class corresponds to a single action or
 * instruction to be executed remotely. The command contains a unique
 * identifier that can be used to match requests and responses or to
 * track command execution in distributed environments.
 * <p>
 * Commands are designed to be lightweight, immutable data carriers
 * following the Command design pattern.
 * <p>
 * This class implements {@link Serializable}, allowing command
 * objects to be transferred over a network connection or persisted
 * for later replay.
 */
public class Command implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Unique identifier of the command instance. */
    public final long id;

    /**
     * Constructs a new {@code Command} with the specified identifier.
     *
     * @param id unique identifier of this command
     */
    public Command(long id) {
        this.id = id;
    }
}

