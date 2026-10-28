package server;

import java.util.ArrayList;
import java.util.List;
import network.Message;

public abstract class Subject {
    protected final List<IObserver> observers = new ArrayList<>();

    public void attach(IObserver observer) {
        synchronized (observers) {
            observers.add(observer);
        }
    }

    public void detach(IObserver observer) {
        synchronized (observers) {
            observers.remove(observer);
        }
    }

    public void notifyObservers(Message message) {
        synchronized (observers) {
            for (IObserver observer : observers) {
                observer.update(message);
            }
        }
    }

    public int getObserversCount() {
        synchronized (observers) {
            return observers.size();
        }
    }
}
