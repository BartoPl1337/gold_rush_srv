# Gold Rush game server

The project consists of three modules:
- **game_connector_lib** — a client-side library.
  Provides communication between the client application and the game server.

- **game_common** — shared module.
  Contains common classes and definitions for commands exchanged between
  the client and the server.

- **game_server** — server application.
  Handles game sessions, player connections, and command processing.

## Folders with nice stuff

- **bin** — contains binaries; currently includes a single file: the server application (see below).

- **lib** — compiled libraries (JAR files).

- **docs** — documentation covering all three subprojects.


# How to run the server?
In order to run the server, you need the server application binaries.

You can **build them yourself** by running the `shadowJar` Gradle task
from the root directory of the main project _gold_rush_srv_:
```
$ ./gradlew shadowJar

or

> gradlew.bat shadowJar
```

Alternatively, you can use the **ready-to-run binary** available in the repository’s _bin/_ folder.

Once you have the binary, run the server with:
```
java -jar game_server-1.x.y-all.jar
```
