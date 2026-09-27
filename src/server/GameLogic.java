package server;

import java.util.ArrayList;
import java.util.List;

import player.Player;
import board.Board;
import enums.GameState;
import network.GameStateDTO;

public class GameLogic {
    private static GameLogic instance;
    
    private GameState gameState;
    private List<Player> players;
    private Board board;
    private int currentPlayerIndex;

    private GameLogic() {
        this.gameState = GameState.WAITING;
        this.players = new ArrayList<>();
        this.board = new Board();
        this.currentPlayerIndex = 0;
    }

    public static synchronized GameLogic getInstance() {
        if (instance == null) {
            instance = new GameLogic();
        }
        return instance;
    }

    public void addPlayer(Player player) {
        if (gameState == GameState.WAITING) {
            players.add(player);
        }
    }

    public void startGame() {
        if (players.size() > 1) {
            gameState = GameState.ONGOING;
            currentPlayerIndex = 0;
        }
    }
    
    public String rollDice() {
        if (gameState != GameState.ONGOING) return "";
        
        Player current = players.get(currentPlayerIndex);
        board.Dice d1 = new board.Dice();
        board.Dice d2 = new board.Dice();
        int r1 = d1.roll();
        int r2 = d2.roll();
        int total = r1 + r2;

        int newPos = (current.getPosition() + total) % 40; // because of 40 spaces on the board
        current.setPosition(newPos);
        
        String alertMsg = current.getName() + " rolled a " + total + " and landed on space " + newPos + "!\nSpace logic will be implemented soon!";
        
        // pass turn
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        return alertMsg;
    }

    public List<Player> getPlayers() { return players; }
    public GameState getGameState() { return gameState; }
    
    public GameStateDTO getDTO() {
        return new GameStateDTO(gameState, players, board, currentPlayerIndex);
    }
}
