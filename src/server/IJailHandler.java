package server;

import board.Board;
import player.Player;

/**
 * Handler interface for the Chain of Responsibility processing a jailed player's turn.
 */
public interface IJailHandler {
    IJailHandler setNext(IJailHandler next);
    String handle(Player player, int r1, int r2, Board board);
}
