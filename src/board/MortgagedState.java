package board;

import player.Player;

public class MortgagedState extends PropertyState {
    public MortgagedState(PropertyStrategy property) {
        super(property);
    }

    @Override
    public void onLand(Player player, Board board) {
        Player owner = property.getOwner();
        if (owner != null && owner.getName().equals(player.getName())) {
            player.setLastLogMessage("Landed on your own property.");
        } else {
            player.setLastLogMessage("This property is mortgaged — no rent due.");
        }
    }

    @Override
    public void unmortgage() {
        property.changeState(new OwnedState(property));
    }

    @Override
    public boolean isMortgaged() {
        return true;
    }

    @Override
    public PropertyState copyFor(PropertyStrategy newContext) {
        return new MortgagedState(newContext);
    }
}
