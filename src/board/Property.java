package board;
import player.Player;
import java.io.Serializable;

public class Property extends PropertySpaceStrategy implements Serializable{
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
    public int getHouseCost() { return houseCost; }
    public int getLevel() { return level; }
    public void addHouse() { getState().build(); }
    public void removeHouse() { getState().sell(); }
    public void clearBuildings() {
        this.level = 0;
        if (getOwner() != null && getState() instanceof DevelopedState) {
            changeState(new OwnedState(this));
        }
    }

    void incrementLevel() { level++; }
    void decrementLevel() { level--; }

    int calculateDevelopedRent() {
        if (level == 5) return hotelRent;
        return houseRents[level - 1];
    }

    @Override
    protected int calculateRent(Player player, Board board) {
        if (new ColorGroupRules(board).ownsWholeSet(getOwner(), colorGroup)) {
            return (int) (getRent() * rentMultiplier);
        }
        return getRent();
    }
}
