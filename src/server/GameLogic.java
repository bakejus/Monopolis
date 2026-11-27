package server;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import player.BotPlayer;
import player.HumanPlayer;
import player.Player;
import player.IPlayerFactory;
import board.Board;
import board.CardFactory;
import board.RealEstateFacade;
import board.Space;
import enums.GameState;
import enums.PaymentResult;
import economy.MandatoryPayment;
import economy.OptionalPayment;
import economy.TradeManager;
import network.GameStateDTO;

public class GameLogic {
    private static GameLogic instance;
    
    private GameState gameState;
    private List<Player> players;
    private Board board;
    private int currentPlayerIndex;
    private int winnerIndex;
    private RealEstateFacade realEstate;
    private TradeManager tradeManager;
    private GameStateDTO savedState;
    private IPlayerFactory playerFactory;

    private GameLogic(IPlayerFactory playerFactory) {
        this.playerFactory = playerFactory;
        this.gameState = GameState.WAITING;
        this.players = new ArrayList<>();
        this.board = new Board(new CardFactory());
        this.currentPlayerIndex = 0;
        this.winnerIndex = -1;
        this.realEstate = new RealEstateFacade(board);
        this.tradeManager = new TradeManager(board, players, realEstate);
    }

    public static synchronized GameLogic getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Initialize GameLogic with an IPlayerFactory first");
        }
        return instance;
    }

    public static synchronized GameLogic getInstance(IPlayerFactory playerFactory) {
        if (playerFactory == null) {
            throw new IllegalArgumentException("Player factory must not be null");
        }
        if (instance == null) {
            instance = new GameLogic(playerFactory);
        } else if (instance.players.isEmpty() && instance.gameState == GameState.WAITING) {
            instance.playerFactory = playerFactory;
        } else if (instance.playerFactory.getClass() != playerFactory.getClass()) {
            throw new IllegalStateException("Cannot change player family after players have been added");
        }
        return instance;
    }

    public void setGameState(GameState state) {
        this.gameState = state;
    }

    public Player addHumanPlayer(String name, int colorRGB) {
        return addPlayer(() -> playerFactory.createHumanPlayer(name, colorRGB));
    }

    public Player addBotPlayer(String name, int colorRGB) {
        return addPlayer(() -> playerFactory.createBotPlayer(name, colorRGB));
    }

    private Player addPlayer(Supplier<Player> playerSupplier) {
        if (gameState != GameState.WAITING || players.size() >= 4) {
            return null;
        }

        Player player = playerSupplier.get();
        players.add(player);
        return player;
    }

    public void startGame() {
        long humanPlayerCount = players.stream()
                .filter(player -> player instanceof HumanPlayer)
                .count();
        if (humanPlayerCount >= 2) {
            gameState = GameState.ONGOING;
            currentPlayerIndex = 0;
        }
    }

    public List<String> runBotTurns() {
        List<String> alerts = new ArrayList<>();
        while (gameState == GameState.ONGOING
                && players.get(currentPlayerIndex) instanceof BotPlayer) {
            String alert = rollDice();
            if (gameState == GameState.WAITING_FOR_BUY) {
                handleBuyDecision(false);
            }
            alerts.add(alert);
        }
        return alerts;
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
                    PaymentResult bail = new MandatoryPayment(current, board.getBank(), 50, "bail", board).process();
                    current.setInJail(false);

                    String alertMsg = current.getName() + " rolled " + r1 + " and " + r2 + ".\n3rd failed attempt! " +
                            (bail == PaymentResult.OK ? "Paid $50 bail. You will move on your next turn." : current.getLastLogMessage());
                    advanceTurn();
                    return alertMsg;
                } else {
                    String alertMsg = current.getName() + " rolled " + r1 + " and " + r2 + ".\nStill in jail! (" + current.getJailTimeLeft() + " turns left)";
                    advanceTurn();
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
            new OptionalPayment(board.getBank(), current, 200, "passing GO").process();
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
            advanceTurn();
        }

        return alertMsg;
    }

    public void handleBuyDecision(boolean wantsToBuy) {
        if (gameState == GameState.WAITING_FOR_BUY) {
            Player current = players.get(currentPlayerIndex);
            Space currentSpace = board.getSpace(current.getPosition());

            if (currentSpace.getStrategy() instanceof board.PropertyStrategy) {
                board.PropertyStrategy prop = (board.PropertyStrategy) currentSpace.getStrategy();

                if (wantsToBuy && new OptionalPayment(current, board.getBank(), prop.getPrice(), "buying").process() == PaymentResult.OK) {
                    prop.setOwner(current);
                    current.setLastLogMessage("Successfully bought " + currentSpace.getName() + " for $" + prop.getPrice() + "!");
                } else {
                    current.setLastLogMessage("Declined to buy " + currentSpace.getName() + ".");
                }
            }

            gameState = GameState.ONGOING;
            advanceTurn();
        }
    }

    private void advanceTurn() {
        if (checkGameOver()) return;
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        } while (players.get(currentPlayerIndex).isBankrupt());
    }

    private boolean checkGameOver() {
        List<Player> active = players.stream().filter(p -> !p.isBankrupt()).toList();
        if (active.size() > 1) {
            return false;
        }
        winnerIndex = active.isEmpty() ? -1 : players.indexOf(active.get(0));
        gameState = GameState.FINISHED;
        return true;
    }

    public List<Player> getPlayers() { return players; }
    public GameState getGameState() { return gameState; }
    public RealEstateFacade getRealEstate() { return realEstate; }
    public TradeManager getTradeManager() { return tradeManager; }
    
    public GameStateDTO getDTO() {
        return new GameStateDTO(gameState, players, board, currentPlayerIndex, winnerIndex);
    }

    public void saveGame() {
        IGameSaver saver = new JsonSaveAdapter(new JsonFileWriter(), "gamestate.json");
        saver.save(getDTO());
    }

    public synchronized void saveToMemory() {
        savedState = getDTO().copy();
    }

    public synchronized void restoreState(GameStateDTO snapshot) {
        if (snapshot == null) {
            return;
        }
        GameStateDTO restored = snapshot.copy();
        this.gameState = restored.state;
        this.players = restored.players;
        this.board = restored.board;
        this.currentPlayerIndex = restored.currentPlayerIndex;
        this.winnerIndex = restored.winnerIndex;
        this.realEstate = new RealEstateFacade(this.board);
        this.tradeManager = new TradeManager(this.board, this.players, this.realEstate);
    }

    public synchronized boolean loadGame() {
        if (savedState == null || savedState.state == GameState.WAITING) {
            return false;
        }
        GameStateDTO restored = savedState.copy();
        gameState = restored.state;
        players = restored.players;
        board = restored.board;
        currentPlayerIndex = restored.currentPlayerIndex;
        winnerIndex = restored.winnerIndex;
        realEstate = new RealEstateFacade(board);
        tradeManager = new TradeManager(board, players, realEstate);
        return true;
    }
}
