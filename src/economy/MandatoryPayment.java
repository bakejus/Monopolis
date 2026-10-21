package economy;

import board.Board;
import enums.PaymentResult;
import player.Player;

public class MandatoryPayment extends Payment {
    private final Board board;

    public MandatoryPayment(IAccount sender, IAccount receiver, int amount, String reason, Board board) {
        super(sender, receiver, amount, reason);
        this.board = board;
    }

    @Override
    public PaymentResult process() {
        if (sender.getMoney() >= amount) {
            transfer(amount);
            return PaymentResult.OK;
        }
        transfer(sender.getMoney());
        if (sender instanceof Player debtor) {
            debtor.setBankrupt(true);
            debtor.setLastLogMessage("Couldn't pay " + receiver.getName() + " $" + amount + " and has declared bankruptcy" + " (" + reason + ")");
        }
        receiver.absorbAssetsOf(sender, board);
        return PaymentResult.BANKRUPT;
    }
}
