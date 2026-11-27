package board;

import enums.PropertyAction;
import java.io.Serializable;

public abstract class PropertyState implements Serializable {
    private final boolean[] allowedActions;

    protected PropertyState(boolean[] allowedActions) {
        if (allowedActions.length != PropertyAction.values().length) {
            throw new IllegalArgumentException("Expected " + PropertyAction.values().length + " action flags");
        }
        this.allowedActions = allowedActions.clone();
    }

    public boolean isAllowed(PropertyAction action) {
        return allowedActions[action.ordinal()];
    }
}
