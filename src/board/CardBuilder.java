package board;

import enums.CardAction;
import enums.CardType;

public class CardBuilder implements ICardBuilder {
    private CardType type;
    private String text;
    private int amount;
    private CardAction action;

    @Override
    public void reset() {
        type = null;
        text = null;
        amount = 0;
        action = null;
    }

    @Override
    public void setType(CardType type) {
        this.type = type;
    }

    @Override
    public void setText(String text) {
        this.text = text;
    }

    @Override
    public void setAmount(int amount) {
        this.amount = amount;
    }

    @Override
    public void setAction(CardAction action) {
        this.action = action;
    }

    @Override
    public Card build() {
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
