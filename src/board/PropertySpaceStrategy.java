package board;
import player.Player;

public class PropertySpaceStrategy implements ISpaceStrategy, IPrototype<PropertySpaceStrategy>, Cloneable {
    private final int price;
    private final int rent;
    private final int mortgageValue;
    private PropertyState state;
    private Player owner;

    public PropertySpaceStrategy(int price, int rent, int mortgageValue) {
        this.price = price;
        this.rent = rent;
        this.mortgageValue = mortgageValue;
        this.owner = null;
        this.state = new UnownedState(this);
    }

    public PropertyState getState() { return state; }
    public void changeState(PropertyState state) { this.state = state; }

    public Player getOwner() { return owner; }
    public void setOwner(Player owner) {
        this.owner = owner;
        this.state.onOwnerChanged(owner);
    }

    public boolean isMortgaged() { return state.isMortgaged(); }
    public void setMortgaged(boolean mortgaged) {
        if (mortgaged) {
            state.mortgage();
        } else {
            state.unmortgage();
        }
    }

    public int getPrice() { return price; }
    public int getRent() { return rent; }
    public int getMortgageValue() { return mortgageValue; }

    protected int calculateRent(Player player, Board board) {
        return this.getRent();
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        state.onLand(player, board);
    }

    @Override
    public PropertySpaceStrategy copy() {
        try {
            PropertySpaceStrategy copy = (PropertySpaceStrategy) super.clone();
            copy.state = this.state.copyFor(copy);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
