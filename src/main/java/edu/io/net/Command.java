package edu.io.net;

import java.io.Serializable;

/**
 * Represents a serializable command object that can be transmitted
 * between the game client and the server.
 * <p>
 * Each implementation of this interface defines a specific action or
 * instruction to be executed remotely. Commands are designed to be
 * lightweight, immutable data carriers following the Command design
 * pattern.
 * <p>
 * This interface extends {@link Serializable}, allowing commands to
 * be safely transferred over network connections or stored for later
 * replay.
 */
public interface Command extends Serializable {
}
