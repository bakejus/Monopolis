package board;

import enums.CardAction;
import enums.CardType;

public interface ICardBuilder {
    void reset();
    void setType(CardType type);
    void setText(String text);
    void setAmount(int amount);
    void setAction(CardAction action);
    Card build();
}
