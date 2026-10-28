package server;
import enums.MessageType;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.awt.Color;
import network.Message;
import javax.swing.SwingUtilities;

import player.RichPlayerFactory;
import ui.BoardUI;
import network.MessageSender;
import player.Player;
import player.IPlayerFactory;
import player.StandardPlayerFactory;
import economy.TradeOffer;

public class GameServer extends Subject {
    private static final int PORT = 8080;
    private static GameServer instance;
    public static final Color[] PLAYER_COLORS = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};
    private static BoardUI serverUI;

    public static synchronized GameServer getInstance() {
        if (instance == null) {
            instance = new GameServer();
        }
        return instance;
    }

    public static void main(String[] args) {
        System.out.println("Starting Game Server...");
        IPlayerFactory playerFactory = new RichPlayerFactory();
        GameLogic logic = GameLogic.getInstance(playerFactory); // init gamelogic singleton

        SwingUtilities.invokeLater(() -> {
            serverUI = new BoardUI(new MessageSender() {
                @Override
                public void sendStart() {
                    logic.startGame();
                    runBotTurns(logic);
                    Message update = new Message(MessageType.GAME_UPDATE, logic.getDTO());
                    broadcast(update);
                    serverUI.updateGameState(logic.getDTO(), -1);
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
                ClientHandler client = new ClientHandler(socket);
                getInstance().attach(client);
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
        getInstance().notifyObservers(msg);
    }

    public static synchronized void sendTo(int playerIndex, Message msg) {
        synchronized (getInstance().observers) {
            for (IObserver observer : getInstance().observers) {
                if (observer instanceof ClientHandler && ((ClientHandler) observer).getMyIndex() == playerIndex) {
                    observer.update(msg);
                }
            }
        }
    }

    public static void runBotTurns(GameLogic logic) {
        List<String> botAlerts = logic.runBotTurns();
        if (!botAlerts.isEmpty()) {
            String combined = String.join("\n\n", botAlerts);
            broadcast(new Message(MessageType.ALERT, combined));
        }
    }

    public static boolean loadGame(GameLogic logic) {
        synchronized (logic) {
            if (!logic.loadGame()) {
                return false;
            }
            synchronized (getInstance().observers) {
                for (IObserver observer : getInstance().observers) {
                    if (observer instanceof ClientHandler && ((ClientHandler) observer).getPlayer() != null) {
                        ClientHandler handler = (ClientHandler) observer;
                        handler.setPlayer(logic.getPlayers().get(handler.getMyIndex()));
                    }
                }
            }
            broadcast(new Message(MessageType.ALERT, "The host loaded the last save."));
            broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
            return true;
        }
    }
}
