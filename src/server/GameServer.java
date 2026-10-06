package server;
import enums.MessageType;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.awt.Color;
import network.Message;
import javax.swing.SwingUtilities;
import ui.BoardUI;
import network.MessageSender;
import player.Player;

public class GameServer {
    private static final int PORT = 8080;
    public static List<ClientHandler> clients = new ArrayList<>();
    public static final Color[] PLAYER_COLORS = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};
    private static BoardUI serverUI;

    public static void main(String[] args) {
        System.out.println("Starting Game Server...");
        GameLogic logic = GameLogic.getInstance(); // init gamelogic singleton

        SwingUtilities.invokeLater(() -> {
            serverUI = new BoardUI(new MessageSender() {
                @Override
                public void sendStart() {
                    logic.startGame();
                    Message update = new Message(MessageType.GAME_UPDATE, logic.getDTO());
                    broadcast(update);
                    serverUI.updateGameState(logic.getDTO(), -1);
                }

                @Override
                public void sendRoll() {
                    // server doesn't roll dice, for interface compatibility
                }

                @Override
                public void sendBuyDecision(boolean buy) {
                    // server doesn't make buy decisions, for interface compatibility
                }
            }, true);
            serverUI.setVisible(true);
        });

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler client = new ClientHandler(socket);
                clients.add(client);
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
        for (ClientHandler client : clients) {
            client.sendMessage(msg);
        }
    }
}
