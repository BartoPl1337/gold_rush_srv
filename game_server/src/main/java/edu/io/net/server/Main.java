package edu.io.net.server;
import edu.io.net.server.core.GameServer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        new GameServer(1313).start();
    }
}