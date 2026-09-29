package board;
import java.io.Serializable;
import player.Player;

public class Station extends PropertyStrategy implements Serializable{
    private final double baseMultiplier;

    public Station(int price, int rent, int mortgageValue, boolean isMortgaged, double baseMultiplier) {
        super(price, rent, mortgageValue, isMortgaged);
        this.baseMultiplier = baseMultiplier;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        // No code yet
    }
}
