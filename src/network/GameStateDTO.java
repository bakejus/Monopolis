package network;

import java.io.Serializable;
import java.util.List;
import player.Player;
import board.Board;
import enums.GameState;

public class GameStateDTO implements Serializable {
    public GameState state;
    public List<Player> players;
    public Board board;
    public int currentPlayerIndex;
    public int winnerIndex;

    public GameStateDTO(GameState state, List<Player> players, Board board, int currentPlayerIndex, int winnerIndex) {
        this.state = state;
        this.players = players;
        this.board = board;
        this.currentPlayerIndex = currentPlayerIndex;
        this.winnerIndex = winnerIndex;
    }
}
