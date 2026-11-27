package server;

import board.Board;
import player.Player;

/**
 * Uses a 'Get Out of Jail Free' card if the player has one.
 */
public class JailCardHandler implements IJailHandler {
    private IJailHandler next;

    @Override
    public IJailHandler setNext(IJailHandler next) {
        this.next = next;
        return next;
    }

    @Override
    public String handle(Player player, int r1, int r2, Board board) {
        if (player.getGetOutOfJailFreeCards() > 0) {
            player.setGetOutOfJailFreeCards(player.getGetOutOfJailFreeCards() - 1);
            player.setInJail(false);
            player.setLastLogMessage("Used 'Get Out of Jail Free' card to escape!");
            return null;
        }
        return next != null ? next.handle(player, r1, r2, board) : null;
    }
}
