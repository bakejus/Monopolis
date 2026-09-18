package model.space;

public abstract class PropertySpace extends Space{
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
