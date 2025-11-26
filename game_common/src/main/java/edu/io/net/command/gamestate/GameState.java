package edu.io.net.command.gamestate;

import java.io.Serializable;

public interface GameState extends Serializable {
    record BoardInfo(int size) implements GameState {}

}
