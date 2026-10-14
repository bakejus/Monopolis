package board;

import enums.CardType;
import java.util.ArrayList;
import java.util.List;

public class ClassicMonopolyFactory implements IMonopolyFactory {
    @Override
    public List<Space> createSpaceCollection() {
        return new ArrayList<>();
    }

    @Override
    public Space createStartSpace(String name, int index, int passBonus) {
        return new Space(name, index, new StartStrategy(passBonus));
    }

    @Override
    public Space createPropertySpace(String name, int index, int price, int rent, int mortgageValue,
                                     int houseCost, double rentMultiplier, int hotelRent, String colorGroup) {
        return new Space(name, index,
                new Property(price, rent, mortgageValue, houseCost, rentMultiplier, hotelRent, colorGroup));
    }

    @Override
    public Space createTaxSpace(String name, int index, int amount) {
        return new Space(name, index, new TaxStrategy(amount));
    }

    @Override
    public Space createCardSpace(String name, int index, CardType cardType) {
        return new Space(name, index, new CardStrategy(cardType));
    }

    @Override
    public Space createStationSpace(String name, int index, int price, int rent, int mortgageValue,
                                    double baseMultiplier) {
        return new Space(name, index, new Station(price, rent, mortgageValue, baseMultiplier));
    }

    @Override
    public Space createUtilitySpace(String name, int index, int price, int rent, int mortgageValue,
                                    double diceMultiplier) {
        return new Space(name, index, new Utility(price, rent, mortgageValue, diceMultiplier));
    }

    @Override
    public Space createJailSpace(String name, int index, int bailCost, int duration) {
        return new Space(name, index, new JailStrategy(bailCost, duration));
    }

    @Override
    public Space createFreeParkingSpace(String name, int index) {
        return new Space(name, index, new FreeParkingStrategy());
    }

    @Override
    public Space createGoToJailSpace(String name, int index) {
        return new Space(name, index, new GoToJailStrategy());
    }
}
