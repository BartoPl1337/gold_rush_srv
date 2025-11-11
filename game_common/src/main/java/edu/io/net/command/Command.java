package edu.io.net.command;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Base class for all serializable game commands exchanged between
 * the client and the server.
 * <p>
 * Each command represents a specific action or instruction to be
 * executed remotely. Commands carry a unique identifier that allows
 * the system to track requests and responses, detect duplicates, or
 * correlate acknowledgements in asynchronous communication.
 * <p>
 * Subclasses should define additional fields representing command
 * parameters or payloads and may override their serialization logic
 * if needed.
 * <p>
 * Commands are intended to be immutable, lightweight data carriers
 * following the Command design pattern.
 * <p>
 * This class implements {@link Serializable}, allowing commands to
 * be transmitted over a network or persisted for later replay.
 */
public abstract class Command implements Serializable {

//    public static final Command NO_CMD = new Command() {};

    @Serial
    private static final long serialVersionUID = 1L;

    /** Unique identifier of this command instance. */
    private final long id;

    /**
     *
     */
    public interface Status {}

    /**
     * Constructs a new {@code Command} with an automatically
     * generated identifier.
     * <p>
     * The identifier is derived from the current system time in
     * milliseconds and can be used to distinguish this command
     * instance from others.
     */
    public Command() {
        this.id = System.currentTimeMillis();
    }

    /**
     * Constructs a new {@code Command} with the specified identifier.
     * <p>
     * This constructor is typically used when recreating commands
     * received from remote peers or restoring persisted state.
     *
     * @param id unique identifier to assign to this command
     */
    public Command(long id) {
        this.id = id;
    }

    /**
     * Returns the unique identifier of this command.
     * <p>
     * This ID can be used to correlate requests with corresponding
     * responses or track command lifecycle events.
     *
     * @return unique identifier of the command
     */
    public long id() {
        return id;
    }
}
