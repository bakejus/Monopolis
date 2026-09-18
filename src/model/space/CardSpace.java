package model.space;

import model.board.CardType;

public class CardSpace extends Space {
    private final CardType cardType;

    public CardSpace(String name, int boardIndex, CardType cardType) {
        super(name, boardIndex);
        this.cardType = cardType;
    }
}
