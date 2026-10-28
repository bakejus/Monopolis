package board;

import enums.CardAction;
import enums.CardType;
import java.util.ArrayList;
import java.util.List;

public class CardFactory extends Factory {
    private static final CardDefinition[] CARD_DEFINITIONS = {
            new CardDefinition(CardType.CHANCE, "Advance to GO (Collect $200)", 0, CardAction.MOVE_TO),
            new CardDefinition(CardType.CHANCE, "Bank pays you dividend of $50", 50, CardAction.COLLECT_MONEY),
            new CardDefinition(CardType.CHANCE, "Pay poor tax of $15", 15, CardAction.PAY_MONEY),
            new CardDefinition(CardType.CHANCE, "Go directly to Jail", 10, CardAction.GO_TO_JAIL),
            new CardDefinition(CardType.CHANCE, "Advance to Illinois Avenue", 24, CardAction.MOVE_TO),
            new CardDefinition(CardType.COMMUNITY_CHEST, "Bank error in your favor. Collect $200", 200,
                    CardAction.COLLECT_MONEY),
            new CardDefinition(CardType.COMMUNITY_CHEST, "Doctor's fee. Pay $50", 50, CardAction.PAY_MONEY),
            new CardDefinition(CardType.COMMUNITY_CHEST, "Get Out of Jail Free card", 1,
                    CardAction.GET_OUT_OF_JAIL_FREE),
            new CardDefinition(CardType.COMMUNITY_CHEST, "From sale of stock you get $50", 50,
                    CardAction.COLLECT_MONEY),
            new CardDefinition(CardType.COMMUNITY_CHEST, "Go directly to Jail", 10, CardAction.GO_TO_JAIL)
    };

    private int nextCardDefinition;

    @Override
    public List<Card> createCardCollection() {
        return new ArrayList<>();
    }

    @Override
    public Card createCard(ICardBuilder builder) {
        CardDefinition definition = CARD_DEFINITIONS[nextCardDefinition];
        builder.reset();
        builder.setType(definition.type);
        builder.setText(definition.text);
        builder.setAmount(definition.amount);
        builder.setAction(definition.action);
        Card card = builder.build();
        nextCardDefinition = (nextCardDefinition + 1) % CARD_DEFINITIONS.length;
        return card;
    }

    private static final class CardDefinition {
        private final CardType type;
        private final String text;
        private final int amount;
        private final CardAction action;

        private CardDefinition(CardType type, String text, int amount, CardAction action) {
            this.type = type;
            this.text = text;
            this.amount = amount;
            this.action = action;
        }
    }
}
