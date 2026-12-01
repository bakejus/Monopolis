package server;

import java.util.Stack;

public class GameHistory {
    private final Stack<GameMemento> history = new Stack<>();

    public void push(GameMemento memento) {
        if (memento != null) {
            history.push(memento);
        }
    }

    public GameMemento pop() {
        if (!history.isEmpty()) {
            return history.pop();
        }
        return null;
    }

    public boolean isEmpty() {
        return history.isEmpty();
    }

    public void clear() {
        history.clear();
    }
}