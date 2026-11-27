package board;
import economy.IAccount;
import java.io.Serializable;

public class Bank implements IAccount, Serializable, IPrototype<Bank>, Cloneable {
    private int housesCount = 32;
    private int hotelsCount = 12;

    public int getHousesCount() { return housesCount; }
    public int getHotelsCount() { return hotelsCount; }
    public void takeHouses(int count) { housesCount -= count; }
    public void returnHouses(int count) { housesCount += count; }
    public void takeHotel() { hotelsCount--; }
    public void returnHotel() { hotelsCount++; }

    @Override
    public String getName() { return "Bank"; }

    @Override
    public int getMoney() { return Integer.MAX_VALUE; }

    @Override
    public void deposit(int amount) { }

    @Override
    public void withdraw(int amount) { }

    @Override
    public void absorbAssetsOf(IAccount debtor, Board board) {
        for (Space space : board.getSpaces()) {
            if (space.getStrategy() instanceof PropertySpaceStrategy) {
                PropertySpaceStrategy property = (PropertySpaceStrategy) space.getStrategy();
                if (property.getOwner() == debtor) {
                    property.setOwner(null);
                    property.setMortgaged(false);
                    if (property instanceof Property) {
                        Property street = (Property) property;
                        if (street.getLevel() == 5) {
                            returnHotel();
                        } else {
                            returnHouses(street.getLevel());
                        }
                        street.clearBuildings();
                    }
                }
            }
        }
    }

    @Override
    public Bank copy() {
        try {
            return (Bank) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
