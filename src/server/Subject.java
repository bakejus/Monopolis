package server;

import java.util.ArrayList;
import java.util.List;
import network.Message;

public abstract class Subject {
    protected static final List<IObserver> observers = new ArrayList<>();

    public static void attach(IObserver observer) {
        synchronized (observers) {
            observers.add(observer);
        }
    }

    public static void detach(IObserver observer) {
        synchronized (observers) {
            observers.remove(observer);
        }
    }

    public static void notifyObservers(Message message) {
        synchronized (observers) {
            for (IObserver observer : observers) {
                observer.update(message);
            }
        }
    }

    public static int getObserversCount() {
        synchronized (observers) {
            return observers.size();
        }
    }
}
