package board;

import economy.OptionalPayment;
import enums.PaymentResult;
import enums.PropertyAction;
import player.Player;

public class RealEstateFacade {
    private final Board board;
    private final Bank bank;
    private final ColorGroupRules rules;

    public RealEstateFacade(Board board) {
        this.board = board;
        this.bank = board.getBank();
        this.rules = new ColorGroupRules(board);
    }

    public void buildHouse(Player player, int space) {
        Property street = getOwnedStreet(player, space);

        if (street == null) {
            player.setLastLogMessage("You don't own that street.");
        } else if (!rules.ownsWholeSet(player, street.getColorGroup())) {
            player.setLastLogMessage("You need the whole colour set.");
        } else if (rules.setHasMortgage(street.getColorGroup())) {
            player.setLastLogMessage("Unmortgage the set first.");
        } else if (!street.can(PropertyAction.BUILD_HOUSE) || !rules.canBuildEvenly(street)) {
            player.setLastLogMessage("Build evenly across the set.");
        } else if (street.getLevel() == 4 && bank.getHotelsCount() == 0) {
            player.setLastLogMessage("The Bank is out of hotels.");
        } else if (street.getLevel() < 4 && bank.getHousesCount() == 0) {
            player.setLastLogMessage("The Bank is out of houses.");
        } else if (new OptionalPayment(player, bank, street.getHouseCost(), "building").process() == PaymentResult.OK) {
            if (street.getLevel() == 4) {
                bank.takeHotel();
                bank.returnHouses(4);
            } else {
                bank.takeHouses(1);
            }
            street.addHouse();
            player.setLastLogMessage("Built on " + board.getSpace(space).getName() + ".");
        } else {
            player.setLastLogMessage("Not enough money ($" + street.getHouseCost() + ").");
        }
    }

    public void sellHouse(Player player, int space) {
        Property street = getOwnedStreet(player, space);

        if (street == null) {
            player.setLastLogMessage("You don't own that street.");
        } else if (!street.can(PropertyAction.SELL_HOUSE)) {
            player.setLastLogMessage("No buildings to sell.");
        } else if (!rules.canSellEvenly(street)) {
            player.setLastLogMessage("Sell evenly across the set.");
        } else if (street.getLevel() == 5 && bank.getHousesCount() < 4) {
            player.setLastLogMessage("The Bank needs 4 houses to replace the hotel.");
        } else {
            if (street.getLevel() == 5) {
                bank.returnHotel();
                bank.takeHouses(4);
            } else {
                bank.returnHouses(1);
            }
            street.removeHouse();
            int refund = street.getHouseCost() / 2;
            new OptionalPayment(bank, player, refund, "selling a building").process();
            player.setLastLogMessage("Sold a building on " + board.getSpace(space).getName() + " for $" + refund + ".");
        }
    }

    public void mortgage(Player player, int space) {
        PropertySpaceStrategy property = getOwnedProperty(player, space);

        if (property == null) {
            player.setLastLogMessage("You don't own that property.");
        } else if (property.isMortgaged()) {
            player.setLastLogMessage("Already mortgaged.");
        } else if (!canMortgage(property)) {
            player.setLastLogMessage("Sell the set's buildings first.");
        } else {
            new OptionalPayment(bank, player, property.getMortgageValue(), "mortgage").process();
            property.setMortgaged(true);
            player.setLastLogMessage("Mortgaged " + board.getSpace(space).getName() + " for $" + property.getMortgageValue() + ".");
        }
    }

    public boolean canMortgage(PropertySpaceStrategy property) {
        return property.can(PropertyAction.MORTGAGE)
                && (!(property instanceof Property)
                || !rules.setHasBuildings(((Property) property).getColorGroup()));
    }

    public void unmortgage(Player player, int space) {
        PropertySpaceStrategy property = getOwnedProperty(player, space);

        if (property == null) {
            player.setLastLogMessage("You don't own that property.");
        } else if (!property.can(PropertyAction.UNMORTGAGE)) {
            player.setLastLogMessage("It isn't mortgaged.");
        } else {
            int cost = property.getMortgageValue() * 11 / 10;
            if (new OptionalPayment(player, bank, cost, "unmortgage").process() == PaymentResult.OK) {
                property.setMortgaged(false);
                player.setLastLogMessage("Unmortgaged " + board.getSpace(space).getName() + " for $" + cost + ".");
            } else {
                player.setLastLogMessage("Not enough money ($" + cost + ").");
            }
        }
    }

    public boolean canTrade(int space) {
        ISpaceStrategy strategy = board.getSpace(space).getStrategy();
        if (!(strategy instanceof PropertySpaceStrategy)) {
            return false;
        }
        PropertySpaceStrategy property = (PropertySpaceStrategy) strategy;
        if (!property.can(PropertyAction.TRADE)) {
            return false;
        }
        if (property instanceof Property) {
            return !rules.setHasBuildings(((Property) property).getColorGroup());
        }
        return true;
    }

    private PropertySpaceStrategy getOwnedProperty(Player player, int space) {
        ISpaceStrategy strategy = board.getSpace(space).getStrategy();
        if (strategy instanceof PropertySpaceStrategy && ((PropertySpaceStrategy) strategy).getOwner() == player) {
            return (PropertySpaceStrategy) strategy;
        }
        return null;
    }

    private Property getOwnedStreet(Player player, int space) {
        PropertySpaceStrategy property = getOwnedProperty(player, space);
        if (property instanceof Property) {
            return (Property) property;
        }
        return null;
    }
}
