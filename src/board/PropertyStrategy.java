package board;
import player.Player;

public abstract class PropertyStrategy implements ISpaceStrategy{
    private final int price;
    private final int rent;
    private final int mortgageValue;
    private final boolean isMortgaged;
    private final Player owner;

    public PropertyStrategy(int price, int rent, int mortgageValue, boolean isMortgaged) {
        this.price = price;
        this.rent = rent;
        this.mortgageValue = mortgageValue;
        this.isMortgaged = isMortgaged;
        this.owner = null;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        // No code yet
    }
}
