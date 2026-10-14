package board;

import enums.CardAction;
import enums.CardType;
import java.util.ArrayList;
import java.util.List;

public class CardFactory extends Factory {
    @Override
    public List<Card> createCardCollection() {
        return new ArrayList<>();
    }

    @Override
    public Card createCard(CardType type, String text, int amount, CardAction action) {
        switch (type) {
            case CHANCE:
                return new Chance(text, amount, action);
            case COMMUNITY_CHEST:
                return new CommunityChest(text, amount, action);
            default:
                throw new IllegalArgumentException("Unsupported card type: " + type);
        }
    }
}
