package board;

import java.util.List;

public abstract class Factory {
    public abstract List<Card> createCardCollection();

    public abstract Card createCard(ICardBuilder builder);
}
