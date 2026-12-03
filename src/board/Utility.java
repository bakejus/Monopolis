package board;
import player.Player;

import java.io.Serializable;

public class Utility extends PropertySpaceStrategy implements Serializable{
    private final double diceMultiplier;

    public Utility(int price, int rent, int mortgageValue, double diceMultiplier) {
        super(price, rent, mortgageValue);
        this.diceMultiplier = diceMultiplier;
    }

    @Override
    public void accept(IPropertyVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public int calculateRent(Player player, Board board) {
        int ownedCount = 0;

        for (Space space : board.getSpaces()) {
            if (space.getStrategy() instanceof Utility) {
                Utility utility = (Utility) space.getStrategy();
                if (utility.getOwner() != null && utility.getOwner().equals(this.getOwner())) {
                    ownedCount++;
                }
            }
        }

        int roll = player.getLastDiceRoll();

        if (ownedCount == 2) {
            return (int) (roll * 10);
        } else {
            return (int) (roll * diceMultiplier);
        }
    }
}
