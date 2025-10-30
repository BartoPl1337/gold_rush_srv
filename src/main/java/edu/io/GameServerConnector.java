package edu.io;

import java.io.IOException;
import java.net.URI;

public class GameServerConnector {
    private final URI uri;
    private final NetworkConnector netConnector;

    private State state;
    private Status status;

    // ---
    public enum State {
        DISCONNECTED,
        CONNECTED
    }

    public enum Status {
        OK,
        ERROR
    }

    // ---
    public GameServerConnector(String connStr) {
        this(connStr, new DumbNetorkConnector());
    }
    public GameServerConnector(String connString, NetworkConnector netConnector) {
        uri = parseAndValidateConnString(connString);
        this.netConnector = netConnector;
        state = State.DISCONNECTED;
        status = Status.OK;
    }

    public State state() {
        return state;
    }

    public GameServerConnector connect() {
        try {
            netConnector.connect(uri);
            state = State.CONNECTED;
        }
        catch (IOException e) {
            state = State.DISCONNECTED;
        }
        return this;
    }

    public GameServerConnector onSuccess(Runnable action) {
        if  (status == Status.OK) {
            action.run();
        }
        return this;
    }
    //onFailure(action) ??
    // działa dla connect, disconnect, issueCommand itd.

    public GameServerConnector disconnect() {
        return this;
    }

    public GameServerConnector issueCommand(Command cmd) {
        return this;
    }

    // ---
    private static class DumbNetorkConnector implements NetworkConnector {
        @Override
        public void connect(URI uri) throws IOException {}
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
