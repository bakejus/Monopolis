package board;

import enums.CardAction;
import enums.CardType;
import java.util.List;

public abstract class Factory {
    public abstract List<Card> createCardCollection();

    public abstract Card createCard(CardType type, String text, int amount, CardAction action);
}
