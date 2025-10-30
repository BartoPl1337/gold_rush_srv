package edu.io;

import java.io.IOException;
import java.net.URI;

public interface NetworkConnector {
    void connect(URI uri) throws IOException;
}
