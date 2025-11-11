# Gold Rush game server components

The project consists of three modules:
- **game_connector_lib** — a client-side library.
  Provides communication between the client application and the game server.

- **game_common** — shared module.
  Contains common classes and definitions for commands exchanged between
  the client and the server.

- **game_server** — server application.
  Handles game sessions, player connections, and command processing.