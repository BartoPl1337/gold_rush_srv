package edu.io;

import java.io.IOException;
import java.net.URI;
import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the main entry point of game networking.
 * <p>
 * This connector should be injected into the constructor of the class
 * representing that implements the main game logic.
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

    /***
     * Creates connector with given connection string
     * and with stub network connector (useless, actually).
     * <p>
     * Connection string format:
     * userid@host:port
     *
     * @param connStr
     */
    public GameServerConnector(@NotNull String connStr) {
        this(connStr, new DumbNetworkConnector());
    }

    /***
     *
     * @param connString RFC 2396 compliant connection string
     * @param netConnector Instance of the NetworkConnector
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
     *
     * @param cmd
     * @return
     */
    public GameServerConnector onMsgFromServer(@NotNull Consumer<Command> cmd) {
        netConnector.onMsgFromServer(cmd);
        return this;
    }

    /***
     *
     * @return
     */
    public boolean isConnected() {
        return state == State.CONNECTED;
    }

    /***
     *
     * @return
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

    /***
     *
     * @return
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

    /***
     *
     * @param cmd
     * @return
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

    /***
     *
     * @param action
     * @return
     */
    public GameServerConnector onSuccess(@NotNull Runnable action) {
        if  (status == Status.OK) {
            status = Status.NONE;
            action.run();
        }
        return this;
    }

    /***
     *
     * @param action
     * @return
     */
    public GameServerConnector onFailure(@NotNull Runnable action) {
        if  (status == Status.ERROR) {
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
        public void onMsgFromServer(Consumer<Command> cmd) {}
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
            throw new IllegalArgumentException("Invalid connection string", e);
        }
    }

}
