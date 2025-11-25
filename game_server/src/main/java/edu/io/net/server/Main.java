package edu.io.net.server;
import edu.io.net.server.core.GameServer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        new GameServer(1313).start();
    }
}