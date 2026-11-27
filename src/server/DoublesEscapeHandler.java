package server;

import board.Board;
import player.Player;

/**
 * Releases the player from jail if they rolled doubles.
 */
public class DoublesEscapeHandler implements IJailHandler {
    private IJailHandler next;

    @Override
    public IJailHandler setNext(IJailHandler next) {
        this.next = next;
        return next;
    }

    @Override
    public String handle(Player player, int r1, int r2, Board board) {
        if (r1 == r2) {
            player.setInJail(false);
            player.setLastLogMessage("Rolled doubles (" + r1 + " and " + r2 + ")! Escaped jail!");
            return null;
        }
        return next != null ? next.handle(player, r1, r2, board) : null;
    }
}
