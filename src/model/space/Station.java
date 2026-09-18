package model.space;

public class Station extends PropertySpace{
    private final double baseMultiplier;

    public Station(String name, int boardIndex, int price, int rent, int mortgageValue, boolean isMortgaged, double baseMultiplier) {
        super(name, boardIndex, price, rent, mortgageValue, isMortgaged);
        this.baseMultiplier = baseMultiplier;
    }
}
