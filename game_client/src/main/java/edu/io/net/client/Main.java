package edu.io.net.client;

import edu.io.net.command.*;

import java.util.Scanner;

import static java.lang.System.exit;

public class Main {
    public static void main(String[] args) {
        var gsc = new GameServerConnector(
                "tcp://localhost:1313",
                new SocketConnector());
        gsc.connect()
                .onFailure(() -> {
                    System.err.println("Failed to connect to server");
                    exit(0);
                });
        gsc.issueCommand(new Handshake.Cmd("1.2"), cmdRe -> {
            if (cmdRe.status() != Handshake.CmdRe.Status.OK) {
                System.err.printf("Error: %s",cmdRe.status());
                exit(0);
            }
        });

        new Scanner(System.in).nextLine();
    }
}