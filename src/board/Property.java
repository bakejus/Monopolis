package board;
import java.io.Serializable;

public class Property extends PropertyStrategy implements Serializable{
    private final int houseCount;
    private final int houseCost;
    private final double rentMultiplier;
    private final int HotelRent;
    private final boolean hasHotel;
    private final String colorGroup;

    public Property(String name, int boardIndex, int price, int rent, int mortgageValue, boolean isMortgaged,
                    int houseCount, int houseCost, double rentMultiplier, int HotelRent, boolean hasHotel,
                    String colorGroup) {
        super(name, boardIndex, price, rent, mortgageValue, isMortgaged);
        this.houseCount = houseCount;
        this.houseCost = houseCost;
        this.rentMultiplier = rentMultiplier;
        this.HotelRent = HotelRent;
        this.hasHotel = hasHotel;
        this.colorGroup = colorGroup;
    }
}
