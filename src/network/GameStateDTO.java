package network;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import player.Player;
import board.Board;
import board.IPrototype;
import enums.GameState;

public class GameStateDTO implements Serializable, IPrototype<GameStateDTO>, Cloneable {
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

    @Override
    public GameStateDTO copy() {
        try {
            GameStateDTO copy = (GameStateDTO) super.clone();
            Map<Player, Player> copiedPlayers = new IdentityHashMap<>();
            copy.players = new ArrayList<>(players.size());
            for (Player player : players) {
                copy.players.add(copiedPlayers.computeIfAbsent(player, Player::copy));
            }
            copy.board = board.copy(copiedPlayers);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
