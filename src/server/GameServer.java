package server;
import enums.GameState;
import enums.MessageType;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.awt.Color;
import network.Message;
import javax.swing.SwingUtilities;

import player.RichPlayerFactory;
import ui.BoardUI;
import network.MessageSender;
import player.Player;
import player.IPlayerFactory;
import economy.TradeOffer;

public class GameServer extends Subject {
    private static final int PORT = 8080;
    public static final Color[] PLAYER_COLORS = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};
    private static BoardUI serverUI;
    private static CommandMediator mediator;
    private static final GameHistory gameHistory = new GameHistory();

    public GameServer() {}

    public static boolean undoLastAction() {
        return mediator.undo();
    }

    public static String runConsole(String line) {
        GameLogic logic = GameLogic.getInstance();
        synchronized (logic) {
            ConsoleContext context = new ConsoleContext(logic, mediator);
            if (logic.getGameState() == GameState.WAITING || logic.getGameState() == GameState.FINISHED) {
                context.print("Commands only work while a game is running.");
            } else {
                try {
                    ConsoleParser.parse(line).interpret(context);
                } catch (IllegalArgumentException e) {
                    context.print(e.getMessage());
                }
            }
            return context.getOutput();
        }
    }

    public static void syncHandlersWithPlayers(GameLogic logic) {
        synchronized (observers) {
            for (IObserver observer : observers) {
                if (observer instanceof ClientHandler && ((ClientHandler) observer).getPlayer() != null) {
                    ClientHandler handler = (ClientHandler) observer;
                    if (handler.getMyIndex() >= 0 && handler.getMyIndex() < logic.getPlayers().size()) {
                        handler.setPlayer(logic.getPlayers().get(handler.getMyIndex()));
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Starting Game Server...");
        IPlayerFactory playerFactory = new RichPlayerFactory();
        GameLogic logic = GameLogic.getInstance(playerFactory); // init gamelogic singleton
        mediator = new CommandMediator(logic);

        SwingUtilities.invokeLater(() -> {
            serverUI = new BoardUI(new MessageSender() {
                @Override
                public void sendStart() {
                    mediator.clearHistory();
                    CompositeCommand startSequence = new CompositeCommand();
                    startSequence.addCommand(logic::startGame);
                    startSequence.addCommand(new RunBotTurnsCommand(logic, mediator));
                    startSequence.addCommand(new BroadcastStateCommand(mediator));
                    startSequence.execute();
                }

                @Override
                public void sendAddBot() {
                    int playerCount = logic.getPlayers().size();
                    String botName = "Bot " + (playerCount + 1);
                    int colorRGB = PLAYER_COLORS[playerCount % PLAYER_COLORS.length].getRGB();
                    if (logic.addBotPlayer(botName, colorRGB) != null) {
                        broadcast(new Message(MessageType.LOBBY_UPDATE, logic.getPlayers()));
                    }
                }

                @Override
                public void sendRoll() {
                    // server doesn't roll dice, for interface compatibility
                }

                @Override
                public void sendBuyDecision(boolean buy) {
                    // server doesn't make buy decisions, for interface compatibility
                }

                @Override
                public void sendPropertyAction(MessageType action, int spaceIndex) {
                }

                @Override
                public void sendTradeOffer(TradeOffer offer) {
                }

                @Override
                public void sendTradeResponse(MessageType response, int offerId) {
                }
            }, true);
            serverUI.setVisible(true);
        });

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler client = new ClientHandler(socket, mediator);
                attach(client);
                new Thread(client).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized void broadcast(Message msg) {
        if (serverUI != null) {
            SwingUtilities.invokeLater(() -> {
                if (msg.getType() == MessageType.LOBBY_UPDATE) {
                    serverUI.updateLobby((List<Player>) msg.getPayload());
                } else if (msg.getType() == MessageType.GAME_UPDATE) {
                    serverUI.updateGameState((network.GameStateDTO) msg.getPayload(), -1);
                } else if (msg.getType() == MessageType.ALERT) {
                    serverUI.showAlert((String) msg.getPayload());
                }
            });
        }
        notifyObservers(msg);
    }

    public static synchronized void sendTo(int playerIndex, Message msg) {
        synchronized (observers) {
            for (IObserver observer : observers) {
                if (observer instanceof ClientHandler && ((ClientHandler) observer).getMyIndex() == playerIndex) {
                    observer.update(msg);
                }
            }
        }
    }

    public static ClientHandler findHandler(Player player) {
        synchronized (observers) {
            for (IObserver observer : observers) {
                if (observer instanceof ClientHandler && ((ClientHandler) observer).getPlayer() == player) {
                    return (ClientHandler) observer;
                }
            }
        }
        return null;
    }

    public static boolean loadGame(GameLogic logic) {
        if (gameHistory.isEmpty()) {
            return false;
        }
        GameMemento previousState = gameHistory.pop();
        boolean restored = logic.restore(previousState);
        if (restored) {
            mediator.clearHistory();
            syncHandlersWithPlayers(logic);
            broadcast(new Message(MessageType.ALERT, "The host loaded the last save."));
            broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
        }
        return restored;
    }

    public static void saveGameToMemory() {
        GameMemento memento = GameLogic.getInstance().createMemento();
        gameHistory.push(memento);
    }
}
