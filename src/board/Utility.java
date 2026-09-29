package board;
import player.Player;

import java.io.Serializable;

public class Utility extends PropertyStrategy implements Serializable{
    private final double diceMultiplier;

    public Utility(int price, int rent, int mortgageValue, boolean isMortgaged, double diceMultiplier) {
        super(price, rent, mortgageValue, isMortgaged);
        this.diceMultiplier = diceMultiplier;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        // No code yet
    }
}
