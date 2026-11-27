package board;

import enums.PropertyAction;
import java.io.Serializable;

public class PropertyStateManager implements Serializable, IPrototype<PropertyStateManager>, Cloneable {
    private PropertyState currentState;

    public PropertyStateManager() {
        this.currentState = new UnownedState();
    }

    public PropertyState getCurrentState() {
        return currentState;
    }

    public boolean can(PropertyAction action) {
        return currentState.isAllowed(action);
    }

    public void onBuy() {
        if (can(PropertyAction.BUY)) {
            currentState = new OwnedState();
        }
    }

    public void onMortgage() {
        if (can(PropertyAction.MORTGAGE)) {
            currentState = new MortgagedState();
        }
    }

    public void onUnmortgage() {
        if (can(PropertyAction.UNMORTGAGE)) {
            currentState = new OwnedState();
        }
    }

    public void onBuild(int level) {
        if (can(PropertyAction.BUILD_HOUSE)) {
            if (level >= 5) {
                currentState = new HotelState();
            } else if (level >= 1) {
                currentState = new DevelopedState();
            }
        }
    }

    public void onSellBuilding(int level) {
        if (can(PropertyAction.SELL_HOUSE)) {
            if (level <= 0) {
                currentState = new OwnedState();
            } else {
                currentState = new DevelopedState();
            }
        }
    }

    public void onReturnToBank() {
        currentState = new UnownedState();
    }

    @Override
    public PropertyStateManager copy() {
        try {
            return (PropertyStateManager) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
