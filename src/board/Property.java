package board;
import java.io.Serializable;

public class Property extends PropertyStrategy implements Serializable{
    private final int houseCount;
    private final int houseCost;
    private final double rentMultiplier;
    private final int hotelRent;
    private final boolean hasHotel;
    private final String colorGroup;

    public Property(int price, int rent, int mortgageValue,
                    int houseCost, double rentMultiplier, int hotelRent,
                    String colorGroup) {
        super(price, rent, mortgageValue);
        this.houseCount = 0;
        this.houseCost = houseCost;
        this.rentMultiplier = rentMultiplier;
        this.hotelRent = hotelRent;
        this.hasHotel = false;
        this.colorGroup = colorGroup;
    }
}
