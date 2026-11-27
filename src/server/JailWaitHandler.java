package server;

import board.Board;
import player.Player;

/**
 * Decrements remaining jail turns and keeps the player in jail if turns remain.
 */
public class JailWaitHandler implements IJailHandler {
    private IJailHandler next;

    @Override
    public IJailHandler setNext(IJailHandler next) {
        this.next = next;
        return next;
    }

    @Override
    public String handle(Player player, int r1, int r2, Board board) {
        player.setJailTimeLeft(player.getJailTimeLeft() - 1);
        if (player.getJailTimeLeft() > 0) {
            return player.getName() + " rolled " + r1 + " and " + r2 + ".\nStill in jail! (" + player.getJailTimeLeft() + " turns left)";
        }
        return next != null ? next.handle(player, r1, r2, board) : null;
    }
}
