package client;
import enums.MessageType;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

import network.Message;
import network.GameStateDTO;
import network.MessageSender;
import ui.BoardUI;
import player.Player;
import economy.TradeOffer;

public class GameClient implements MessageSender {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 8080;
    
    private ObjectOutputStream out;
    private BoardUI ui;

    public static void main(String[] args) {
        new GameClient().start();
    }

    private int myPlayerIndex = -1;

    public void start() {
        SwingUtilities.invokeLater(() -> {
            ui = new BoardUI(this, false);
            ui.setVisible(true);
        });

        try {
            Socket socket = new Socket(SERVER_IP, PORT);
            out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            javax.swing.JLabel label = new javax.swing.JLabel("<html><div style='margin: 10px; font-size: 24px; font-weight: bold;'>Enter your name:</div></html>");
            javax.swing.JTextField textField = new javax.swing.JTextField();
            textField.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 24));
            Object[] content = {label, textField};
            int option = JOptionPane.showConfirmDialog(null, content, "Join Game", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            String name = (option == JOptionPane.OK_OPTION) ? textField.getText() : null;
            if (name == null || name.trim().isEmpty()) name = "Player";
            
            sendMessage(new Message(MessageType.JOIN, name));

            while (true) {
                Message msg = (Message) in.readObject();
                handleMessage(msg);
            }
        } catch (Exception e) {
            System.err.println("Connection lost.");
            if (ui != null) {
                ui.showAlert("Connection to server lost.");
            }
        }
    }
    
    private void handleMessage(Message msg) {
        SwingUtilities.invokeLater(() -> {
            switch (msg.getType()) {
                case ASSIGNED_INDEX:
                    myPlayerIndex = (int) msg.getPayload();
                    break;
                case LOBBY_UPDATE:
                    List<Player> players = (List<Player>) msg.getPayload();
                    ui.updateLobby(players);
                    break;
                case GAME_UPDATE:
                    GameStateDTO dto = (GameStateDTO) msg.getPayload();
                    ui.updateGameState(dto, myPlayerIndex);
                    break;
                case ALERT:
                    ui.showAlert((String) msg.getPayload());
                    break;
                case TRADE_OFFER:
                    ui.showTradeOffer((TradeOffer) msg.getPayload());
                    break;
            }
        });
    }

    public void sendMessage(Message msg) {
        try {
            if (out != null) {
                out.writeObject(msg);
                out.flush();
                out.reset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sendStart() {
        sendMessage(new Message(MessageType.START_GAME, null));
    }

    @Override
    public void sendAddBot() {
        // Bot players are added from the server lobby only.
    }

    @Override
    public void sendRoll() {
        sendMessage(new Message(MessageType.ROLL_DICE, null));
    }

    @Override
    public void sendBuyDecision(boolean wantsToBuy) {
        sendMessage(new Message(MessageType.BUY_DECISION, wantsToBuy));
    }

    @Override
    public void sendPropertyAction(MessageType action, int spaceIndex) {
        sendMessage(new Message(action, spaceIndex));
    }

    @Override
    public void sendTradeOffer(TradeOffer offer) {
        sendMessage(new Message(MessageType.TRADE_PROPOSE, offer));
    }

    @Override
    public void sendTradeResponse(MessageType response, int offerId) {
        sendMessage(new Message(response, offerId));
    }
}