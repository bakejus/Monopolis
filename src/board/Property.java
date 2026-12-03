package board;
import player.Player;
import java.io.Serializable;

public class Property extends PropertyStrategy implements Serializable{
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
    public void addHouse() { level++; }
    public void removeHouse() { level--; }
    public void clearBuildings() { level = 0; }

    @Override
    public void accept(IPropertyVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    protected int calculateRent(Player player, Board board) {
        if (level == 5) return hotelRent;
        if (level > 0) return houseRents[level - 1];
        if (new ColorGroupRules(board).ownsWholeSet(getOwner(), colorGroup)) return (int) (getRent() * rentMultiplier);
        return getRent();
    }
}
