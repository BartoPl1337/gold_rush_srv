package edu.io.net;

import java.io.IOException;
import java.net.URI;
import java.util.function.Consumer;

import edu.io.net.command.Command;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the main entry point of game networking.
 * <p>
 * This connector manages communication between the game client and
 * the remote game server. It provides a high-level API to establish
 * a connection, send commands, and handle messages or connection
 * events.
 * <p>
 * Instances of this class are typically injected into game logic
 * components that require network interaction.
 *
 * @author Olek Lamża
 */
public class GameServerConnector {
    private final URI uri;
    private final NetworkConnector netConnector;

    private State state;
    private Status status;

    // state of the connector: can be connected or not
    private enum State {
        DISCONNECTED,
        CONNECTED
    }

    // status of the last operation
    // note: before operation must be NONE
    // set back to NONE in onSuccess and onFailure before run action
    private enum Status {
        NONE,
        OK,
        ERROR
    }

    /**
     * Creates a new {@code GameServerConnector} instance for the given
     * connection string.
     * <p>
     * This constructor creates a connector using a stub
     * {@link NetworkConnector} implementation that does not actually
     * perform any network communication.
     * <p>
     * Expected format of the connection string: {@code userid@host:port}
     *
     * @param connStr connection string identifying the remote server
     */
    public GameServerConnector(@NotNull String connStr) {
        this(connStr, new DumbNetworkConnector());
    }

    /**
     * Creates a new {@code GameServerConnector} instance with a custom
     * network connector.
     *
     * @param connString RFC 2396–compliant connection string,
     *                   e.g. {@code user@localhost:8080}
     * @param netConnector instance of {@link NetworkConnector}
     *                     responsible for low-level I/O operations
     * @throws IllegalArgumentException if the connection string is
     *                                  invalid or malformed
     */
    public GameServerConnector(
            @NotNull String connString,
            @NotNull NetworkConnector netConnector) {
        uri = parseAndValidateConnString(connString);
        this.netConnector = netConnector;
        state = State.DISCONNECTED;
        status = Status.NONE;
    }

    /**
     * Registers a callback that will be invoked when a command is
     * received from the server.
     *
     * @param cmdHandler consumer that handles incoming {@link Command} objects
     * @return this {@code GameServerConnector} instance for method
     *         chaining
     */
    public GameServerConnector onCmdFromServer(
            @NotNull Consumer<Command> cmdHandler) {
        netConnector.onCmdFromServer(cmdHandler);
        return this;
    }

    /**
     * Checks whether the connector is currently connected to the server.
     *
     * @return {@code true} if connected; {@code false} otherwise
     */
    public boolean isConnected() {
        return state == State.CONNECTED;
    }

    /**
     * Attempts to establish a connection to the remote server.
     * <p>
     * If the connection is successful, the internal state is updated to
     * {@code CONNECTED}. If an I/O error occurs, the state remains
     * {@code DISCONNECTED} and the last status is marked as
     * {@code ERROR}.
     *
     * @return this {@code GameServerConnector} instance for method
     *         chaining
     */
    public GameServerConnector connect() {
        try {
            netConnector.connect(uri);
            state = State.CONNECTED;
            status = Status.OK;
        }
        catch (IOException e) {
            state = State.DISCONNECTED;
            status = Status.ERROR;
        }
        return this;
    }

    /**
     * Closes the connection to the server if it is currently open.
     * <p>
     * On successful disconnection, the connector's state becomes
     * {@code DISCONNECTED} and status is set to {@code OK}.
     * If an error occurs, the status is set to {@code ERROR}.
     *
     * @return this {@code GameServerConnector} instance for method
     *         chaining
     */
    public GameServerConnector disconnect() {
        try {
            netConnector.disconnect();
            status = Status.OK;
        }
        catch (IOException e) {
            status = Status.ERROR;
        }
        state = State.DISCONNECTED;
        return this;
    }

    /**
     * Sends a command to the remote server.
     * <p>
     * This method uses the underlying {@link NetworkConnector} to
     * perform the actual network transmission. If the operation fails,
     * the connector's status is set to {@code ERROR}.
     *
     * @param cmd command to be sent to the server
     * @return this {@code GameServerConnector} instance for method
     *         chaining
     */
    public GameServerConnector issueCommand(@NotNull Command cmd) {
        try {
            netConnector.sendToServer(cmd);
            status = Status.OK;
        }
        catch (Exception e) {
            status = Status.ERROR;
        }
        return this;
    }

    /**
     * Executes a callback if the most recent operation completed
     * successfully.
     * <p>
     * After the callback is executed, the status is reset to
     * {@code NONE}.
     *
     * @param action runnable to execute upon success
     * @return this {@code GameServerConnector} instance for method
     *         chaining
     */
    public GameServerConnector onSuccess(@NotNull Runnable action) {
        if (status == Status.OK) {
            status = Status.NONE;
            action.run();
        }
        return this;
    }

    /**
     * Executes a callback if the most recent operation failed.
     * <p>
     * After the callback is executed, the status is reset to
     * {@code NONE}.
     *
     * @param action runnable to execute upon failure
     * @return this {@code GameServerConnector} instance for method
     *         chaining
     */
    public GameServerConnector onFailure(@NotNull Runnable action) {
        if (status == Status.ERROR) {
            status = Status.NONE;
            action.run();
        }
        return this;
    }

    // ---
    private static class DumbNetworkConnector implements NetworkConnector {
        @Override
        public void connect(URI uri) throws IOException {}

        @Override
        public void disconnect() throws IOException {}

        @Override
        public void sendToServer(Command cmd) throws IOException {}

        @Override
        public void onCmdFromServer(Consumer<Command> cmd) {}
    }

    private static URI parseAndValidateConnString(String connString) {
        try {
            var uri = URI.create(connString);
            if (uri.getHost() == null || uri.getPort() <= 0) {
                throw new IllegalArgumentException();
            }
            return uri;
        }
        catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Invalid connection string", e);
        }
    }
}
