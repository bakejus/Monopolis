package board;

import enums.PropertyAction;
import player.Player;
import java.io.Serializable;

public class Property extends PropertySpaceStrategy implements IPropertyBuilding {
    private int level;
    private final int houseCost;
    private final double rentMultiplier;
    private final int[] houseRents;
    private final int hotelRent;
    private final String colorGroup;

    public Property(int price, int rent, int mortgageValue,
                    int houseCost, double rentMultiplier, int[] houseRents, int hotelRent,
                    String colorGroup) {
        super(price, rent, mortgageValue);
        this.level = 0;
        this.houseCost = houseCost;
        this.rentMultiplier = rentMultiplier;
        this.houseRents = houseRents;
        this.hotelRent = hotelRent;
        this.colorGroup = colorGroup;
    }

    public String getColorGroup() { return colorGroup; }
    public int getLevel() { return level; }

    public void addHouse() {
        if (can(PropertyAction.BUILD_HOUSE)) {
            level++;
            getStateManager().onBuild(level);
        }
    }

    public void removeHouse() {
        if (can(PropertyAction.SELL_HOUSE)) {
            level--;
            getStateManager().onSellBuilding(level);
        }
    }

    public void clearBuildings() {
        boolean hadBuildings = can(PropertyAction.SELL_HOUSE);
        this.level = 0;
        if (getOwner() != null && hadBuildings) {
            getStateManager().onSellBuilding(0);
        }
    }

    @Override
    public void accept(IPropertyVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public int calculateRent(Player player, Board board) {
        if (level == 5) {
            return hotelRent;
        }
        if (level > 0) {
            return houseRents[level - 1];
        }
        if (new ColorGroupRules(board).ownsWholeSet(getOwner(), colorGroup)) {
            return (int) (getRent() * rentMultiplier);
        }
        return getRent();
    }

    @Override
    public int getHouseCost() {
        return this.houseCost;
    }

    @Override
    public int getHotelCost() {
        return this.houseCost;
    }

    @Override
    public String getFullInfo() {
        return "Group: " + getColorGroup() + " | Level: " + getLevel() + " | House/Hotel cost: $" + getHouseCost();
    }
}
