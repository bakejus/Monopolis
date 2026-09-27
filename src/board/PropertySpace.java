package board;
import java.io.Serializable;

public abstract class PropertySpace extends Space implements Serializable{
    private final int price;
    private final int rent;
    private final int mortgageValue;
    private final boolean isMortgaged;

    public PropertySpace(String name, int boardIndex, int price, int rent, int mortgageValue, boolean isMortgaged) {
        super(name, boardIndex);
        this.price = price;
        this.rent = rent;
        this.mortgageValue = mortgageValue;
        this.isMortgaged = isMortgaged;
    }


}
