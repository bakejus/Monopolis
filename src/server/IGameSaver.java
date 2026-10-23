package server;

import network.GameStateDTO;

public interface IGameSaver {
    void save(GameStateDTO state);
}