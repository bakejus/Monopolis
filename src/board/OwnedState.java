package board;

import economy.MandatoryPayment;
import enums.PaymentResult;
import player.Player;

public class OwnedState extends PropertyState {
    public OwnedState(PropertySpaceStrategy property) {
        super(property);
    }

    @Override
    public void onLand(Player player, Board board) {
        Player owner = property.getOwner();
        if (owner.getName().equals(player.getName())) {
            player.setLastLogMessage("Landed on your own property.");
        } else {
            int actualRent = property.calculateRent(player, board);
            if (new MandatoryPayment(player, owner, actualRent, "rent", board).process() == PaymentResult.OK) {
                player.setLastLogMessage("Paid $" + actualRent + " rent to " + owner.getName());
            }
        }
    }

    @Override
    public void mortgage() {
        property.changeState(new MortgagedState(property));
    }

    @Override
    public void build() {
        if (property instanceof Property) {
            ((Property) property).incrementLevel();
            property.changeState(new DevelopedState(property));
        }
    }

    @Override
    public PropertyState copyFor(PropertySpaceStrategy newContext) {
        return new OwnedState(newContext);
    }
}
