package board;

import economy.MandatoryPayment;
import enums.PaymentResult;
import player.Player;

public class DevelopedState extends PropertyState {
    public DevelopedState(PropertySpaceStrategy property) {
        super(property);
    }

    @Override
    public void onLand(Player player, Board board) {
        Player owner = property.getOwner();
        if (owner.getName().equals(player.getName())) {
            player.setLastLogMessage("Landed on your own property.");
        } else if (property instanceof Property) {
            int actualRent = ((Property) property).calculateDevelopedRent();
            if (new MandatoryPayment(player, owner, actualRent, "rent", board).process() == PaymentResult.OK) {
                player.setLastLogMessage("Paid $" + actualRent + " rent to " + owner.getName());
            }
        }
    }

    @Override
    public void build() {
        if (property instanceof Property) {
            Property street = (Property) property;
            if (street.getLevel() < 5) {
                street.incrementLevel();
            }
        }
    }

    @Override
    public void sell() {
        if (property instanceof Property) {
            Property street = (Property) property;
            street.decrementLevel();
            if (street.getLevel() <= 0) {
                property.changeState(new OwnedState(property));
            }
        }
    }

    @Override
    public PropertyState copyFor(PropertySpaceStrategy newContext) {
        return new DevelopedState(newContext);
    }
}
