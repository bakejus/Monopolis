package server;

import java.util.ArrayList;
import java.util.List;

import player.Player;
import board.Board;
import board.CardFactory;
import board.ClassicMonopolyFactory;
import board.Space;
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
        this.board = new Board(new ClassicMonopolyFactory(), new CardFactory());
        this.currentPlayerIndex = 0;
    }

    public static synchronized GameLogic getInstance() {
        if (instance == null) {
            instance = new GameLogic();
        }
        return instance;
    }

    public void setGameState(GameState state) {
        this.gameState = state;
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

        current.setLastDiceRoll(total);
        current.setLastLogMessage("");

        current.setLastLogMessage("");

        if (current.isInJail()) {
            if (current.getGetOutOfJailFreeCards() > 0) {
                current.setGetOutOfJailFreeCards(current.getGetOutOfJailFreeCards() - 1);
                current.setInJail(false);
                current.setLastLogMessage("Used 'Get Out of Jail Free' card to escape!");
            } else if (r1 == r2) {
                current.setInJail(false);
                current.setLastLogMessage("Rolled doubles (" + r1 + " and " + r2 + ")! Escaped jail!");
            } else {
                current.setJailTimeLeft(current.getJailTimeLeft() - 1);

                if (current.getJailTimeLeft() <= 0) {
                    current.payMoney(50);
                    current.setInJail(false);
                    current.setLastLogMessage("Served 3 turns. Paid $50 bail to get out.");
                } else {
                    String alertMsg = current.getName() + " rolled " + r1 + " and " + r2 + ".\nStill in jail! (" + current.getJailTimeLeft() + " turns left)";
                    currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
                    return alertMsg;
                }
            }
        }

        int oldPos = current.getPosition();
        int rawNewPos = oldPos + total;
        int newPos = rawNewPos % 40;

        current.setPosition(newPos);

        // Ar praejo starta
        String passGoMsg = "";
        if (rawNewPos >= 40) {
            current.setMoney(current.getMoney() + 200);
            passGoMsg = " Passed GO and collected $200!";
        }
        // --------------------------------------------------

        Space landedSpace = board.getSpace(newPos);
        landedSpace.processPlayer(current, board);

        String alertMsg = current.getName() + " rolled a " + total + passGoMsg +
                "\nLanded on " + landedSpace.getName() + "!";

        if (!current.getLastLogMessage().isEmpty()) {
            alertMsg += "\n\n*** " + current.getLastLogMessage() + " ***";
        }

        if (gameState != GameState.WAITING_FOR_BUY) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }

        return alertMsg;
    }

    public void handleBuyDecision(boolean wantsToBuy) {
        if (gameState == GameState.WAITING_FOR_BUY) {
            Player current = players.get(currentPlayerIndex);
            Space currentSpace = board.getSpace(current.getPosition());

            if (currentSpace.getStrategy() instanceof board.PropertyStrategy) {
                board.PropertyStrategy prop = (board.PropertyStrategy) currentSpace.getStrategy();

                if (wantsToBuy && current.getMoney() >= prop.getPrice()) {
                    current.payMoney(prop.getPrice());
                    prop.setOwner(current);
                    current.setLastLogMessage("Successfully bought " + currentSpace.getName() + " for $" + prop.getPrice() + "!");
                } else {
                    current.setLastLogMessage("Declined to buy " + currentSpace.getName() + ".");
                }
            }

            gameState = GameState.ONGOING;
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }
    }

    public List<Player> getPlayers() { return players; }
    public GameState getGameState() { return gameState; }
    
    public GameStateDTO getDTO() {
        return new GameStateDTO(gameState, players, board, currentPlayerIndex);
    }
}
