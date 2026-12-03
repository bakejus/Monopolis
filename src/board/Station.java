package board;
import java.io.Serializable;
import player.Player;

public class Station extends PropertySpaceStrategy implements Serializable{
    private final double baseMultiplier;

    public Station(int price, int rent, int mortgageValue, double baseMultiplier) {
        super(price, rent, mortgageValue);
        this.baseMultiplier = baseMultiplier;
    }

    @Override
    public void accept(IPropertyVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public int calculateRent(Player player, Board board) {
        int ownedCount = 0;

        for (Space space : board.getSpaces()) {
            if (space.getStrategy() instanceof Station) {
                Station station = (Station) space.getStrategy();
                if (station.getOwner() != null && station.getOwner().equals(this.getOwner())) {
                    ownedCount++;
                }
            }
        }

        if (ownedCount == 0) return 0;

        return (int) (getRent() * Math.pow(baseMultiplier, ownedCount - 1));
    }
}
