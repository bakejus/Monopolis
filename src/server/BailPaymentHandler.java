package server;

import board.Board;
import economy.MandatoryPayment;
import enums.PaymentResult;
import player.Player;

/**
 * Charges $50 bail and releases the player on their 3rd failed jail attempt.
 */
public class BailPaymentHandler implements IJailHandler {
    private IJailHandler next;

    @Override
    public IJailHandler setNext(IJailHandler next) {
        this.next = next;
        return next;
    }

    @Override
    public String handle(Player player, int r1, int r2, Board board) {
        PaymentResult bail = new MandatoryPayment(player, board.getBank(), 50, "bail", board).process();
        player.setInJail(false);
        return player.getName() + " rolled " + r1 + " and " + r2 + ".\n3rd failed attempt! " +
                (bail == PaymentResult.OK ? "Paid $50 bail. You will move on your next turn." : player.getLastLogMessage());
    }
}
