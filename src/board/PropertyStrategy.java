package board;
import economy.MandatoryPayment;
import enums.PaymentResult;
import player.Player;
import server.GameLogic;

public abstract class PropertyStrategy implements ISpaceStrategy, IPrototype<PropertyStrategy>, Cloneable {
    private final int price;
    private final int rent;
    private final int mortgageValue;
    private boolean isMortgaged;
    private Player owner;

    public PropertyStrategy(int price, int rent, int mortgageValue) {
        this.price = price;
        this.rent = rent;
        this.mortgageValue = mortgageValue;
        this.isMortgaged = false;
        this.owner = null;
    }

    public Player getOwner() { return owner; }
    public void setOwner(Player owner) { this.owner = owner; }
    public boolean isMortgaged() { return isMortgaged; }
    public void setMortgaged(boolean mortgaged) { isMortgaged = mortgaged; }
    public int getPrice() { return price; }
    public int getRent() { return rent; }
    public int getMortgageValue() { return mortgageValue; }

    public abstract void accept(IPropertyVisitor visitor);

    protected int calculateRent(Player player, Board board) {
        return this.getRent();
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        if (owner == null) {
            if (player.getMoney() >= price) {
                GameLogic.getInstance().setGameState(enums.GameState.WAITING_FOR_BUY);
            } else {
                player.setLastLogMessage("Not enough money to buy this property ($" + price + ").");
            }
        } else if (owner.getName().equals(player.getName())) {
            player.setLastLogMessage("Landed on your own property.");
        } else if (!isMortgaged()) {
            int actualRent = calculateRent(player, board);
            if (new MandatoryPayment(player, owner, actualRent, "rent", board).process() == PaymentResult.OK) {
                player.setLastLogMessage("Paid $" + actualRent + " rent to " + owner.getName());
            }
        }
    }

    @Override
    public PropertyStrategy copy() {
        try {
            return (PropertyStrategy) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}