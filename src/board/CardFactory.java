package board;

import enums.CardAction;
import enums.CardType;

public class CardFactory {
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
