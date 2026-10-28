package board;
import economy.MandatoryPayment;
import economy.OptionalPayment;
import player.Player;
import enums.CardType;
import enums.CardAction;

public class CardStrategy implements ISpaceStrategy {
    private final CardType cardType;

    public CardStrategy(CardType cardType) {
        this.cardType = cardType;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        Card drawnCard = board.drawCard(cardType);
        System.out.println(player.getName() + " drew a " + cardType + " card: " + drawnCard.getText());
        player.setLastLogMessage("Card drawn: " + drawnCard.getText());

        switch (drawnCard.getAction()) {
            case COLLECT_MONEY:
                new OptionalPayment(board.getBank(), player, drawnCard.getAmount(), drawnCard.getText()).process();
                break;

            case PAY_MONEY:
                new MandatoryPayment(player, board.getBank(), drawnCard.getAmount(), drawnCard.getText(), board).process();
                break;

            case MOVE_TO:
                int targetPos = drawnCard.getAmount();
                if (targetPos < player.getPosition() && targetPos != 10) {
                    new OptionalPayment(board.getBank(), player, 200, "passing GO").process();
                }
                player.setPosition(targetPos);
                board.getSpace(targetPos).processPlayer(player, board);
                break;

            case GO_TO_JAIL:
                player.setPosition(10);
                player.setInJail(true);
                player.setJailTimeLeft(3);
                break;

            case GET_OUT_OF_JAIL_FREE:
                player.setGetOutOfJailFreeCards(player.getGetOutOfJailFreeCards() + 1);
                break;
        }
    }
}