package board;
import java.io.Serializable;

import enums.CardType;

public class CardSpace extends Space implements Serializable {
    private final CardType cardType;

    public CardSpace(String name, int boardIndex, CardType cardType) {
        super(name, boardIndex);
        this.cardType = cardType;
    }
}
