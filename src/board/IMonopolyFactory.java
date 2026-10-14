package board;

import enums.CardType;
import java.util.List;

public interface IMonopolyFactory {
    List<Space> createSpaceCollection();

    Space createStartSpace(String name, int index, int passBonus);

    Space createPropertySpace(String name, int index, int price, int rent, int mortgageValue,
                              int houseCost, double rentMultiplier, int hotelRent, String colorGroup);

    Space createTaxSpace(String name, int index, int amount);

    Space createCardSpace(String name, int index, CardType cardType);

    Space createStationSpace(String name, int index, int price, int rent, int mortgageValue,
                             double baseMultiplier);

    Space createUtilitySpace(String name, int index, int price, int rent, int mortgageValue,
                             double diceMultiplier);

    Space createJailSpace(String name, int index, int bailCost, int duration);

    Space createFreeParkingSpace(String name, int index);

    Space createGoToJailSpace(String name, int index);
}
