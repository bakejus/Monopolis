package board;

import java.io.Serializable;
import player.Player;

public abstract class PropertyState implements Serializable {
    protected PropertySpaceStrategy property;

    public PropertyState(PropertySpaceStrategy property) {
        this.property = property;
    }

    public abstract void onLand(Player player, Board board);

    public void onOwnerChanged(Player newOwner) {
        if (newOwner == null) {
            property.changeState(new UnownedState(property));
        }
    }

    public void mortgage() {
        // Not allowed in this state by default
    }

    public void unmortgage() {
        // Not allowed in this state by default
    }

    public void build() {
        // Not allowed in this state by default
    }

    public void sell() {
        // Not allowed in this state by default
    }

    public boolean isMortgaged() {
        return false;
    }

    public abstract PropertyState copyFor(PropertySpaceStrategy newContext);
}
