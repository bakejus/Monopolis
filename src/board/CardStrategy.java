package board;
import player.Player;

import enums.CardType;

public class CardStrategy implements ISpaceStrategy {
    private final CardType cardType;

    public CardStrategy(CardType cardType) {
        this.cardType = cardType;
    }

    @Override
    public void executeStrategy(Player player, Board board){
        // No code yet
    }
}
