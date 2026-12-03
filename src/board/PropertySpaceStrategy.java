package board;

import economy.MandatoryPayment;
import enums.GameState;
import enums.PaymentResult;
import enums.PropertyAction;
import player.Player;
import server.GameLogic;

public abstract class PropertySpaceStrategy implements ISpaceStrategy, IPrototype<PropertySpaceStrategy>, Cloneable {
    private final int price;
    private final int rent;
    private final int mortgageValue;
    private PropertyStateManager stateManager;
    private Player owner;

    public PropertySpaceStrategy(int price, int rent, int mortgageValue) {
        this.price = price;
        this.rent = rent;
        this.mortgageValue = mortgageValue;
        this.owner = null;
        this.stateManager = new PropertyStateManager();
    }

    public PropertyStateManager getStateManager() { return stateManager; }
    public boolean can(PropertyAction action) { return stateManager.can(action); }

    public Player getOwner() { return owner; }
    public void setOwner(Player owner) {
        this.owner = owner;
        if (owner == null) {
            stateManager.onReturnToBank();
        } else if (stateManager.can(PropertyAction.BUY)) {
            stateManager.onBuy();
        }
    }

    public boolean isMortgaged() {
        return stateManager.can(PropertyAction.UNMORTGAGE);
    }

    public void setMortgaged(boolean mortgaged) {
        if (mortgaged) {
            stateManager.onMortgage();
        } else {
            stateManager.onUnmortgage();
        }
    }

    public int getPrice() { return price; }
    public int getRent() { return rent; }
    public int getMortgageValue() { return mortgageValue; }

    public abstract void accept(IPropertyVisitor visitor);

    public int calculateRent(Player player, Board board) {
        return this.getRent();
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        if (stateManager.can(PropertyAction.BUY)) {
            if (player.getMoney() >= price) {
                GameLogic.getInstance().setGameState(GameState.WAITING_FOR_BUY);
            } else {
                player.setLastLogMessage("Not enough money to buy this property ($" + price + ").");
            }
            return;
        }

        if (owner != null && owner.getName().equals(player.getName())) {
            player.setLastLogMessage("Landed on your own property.");
            return;
        }

        if (stateManager.can(PropertyAction.COLLECT_RENT)) {
            int actualRent = calculateRent(player, board);
            if (new MandatoryPayment(player, owner, actualRent, "rent", board).process() == PaymentResult.OK) {
                player.setLastLogMessage("Paid $" + actualRent + " rent to " + owner.getName());
            }
        } else {
            player.setLastLogMessage("This property is mortgaged — no rent due.");
        }
    }

    @Override
    public PropertySpaceStrategy copy() {
        try {
            PropertySpaceStrategy copy = (PropertySpaceStrategy) super.clone();
            copy.stateManager = this.stateManager.copy();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
