package edu.io;

import java.io.IOException;
import java.net.URI;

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
    // set back to NONE in onSuccess or onFailure before run action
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
    public GameServerConnector(String connStr) {
        this(connStr, new DumbNetworkConnector());
    }

    /***
     *
     * @param connString RFC 2396 compliant connection string
     * @param netConnector Instance of the NetworkConnector
     */
    public GameServerConnector(String connString, NetworkConnector netConnector) {
        uri = parseAndValidateConnString(connString);
        this.netConnector = netConnector;
        state = State.DISCONNECTED;
        status = Status.NONE;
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
    public GameServerConnector issueCommand(Command cmd) {
        try {
            netConnector.send(new NetworkConnector.Packet(cmd));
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
    public GameServerConnector onSuccess(Runnable action) {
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
    public GameServerConnector onFailure(Runnable action) {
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
        public void send(Packet packet) throws IOException {}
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
