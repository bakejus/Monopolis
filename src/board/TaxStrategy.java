package board;
import economy.MandatoryPayment;
import player.Player;

public class TaxStrategy implements ISpaceStrategy {
    private final int amount;

    public TaxStrategy(int amount) {
        this.amount = amount;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        new MandatoryPayment(player, board.getBank(), amount, "tax", board).process();
    }
}
