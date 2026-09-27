package board;
import java.io.Serializable;

public class Utility extends PropertySpace implements Serializable{
    private final double diceMultiplier;

    public Utility(String name, int boardIndex, int price, int rent, int mortgageValue, boolean isMortgaged, double diceMultiplier) {
        super(name, boardIndex, price, rent, mortgageValue, isMortgaged);
        this.diceMultiplier = diceMultiplier;
    }
}
