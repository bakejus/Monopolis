package server;

import network.Message;

public interface IObserver {
    void update(Message message);
}
