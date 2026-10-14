package server;
import enums.MessageType;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import network.Message;
import player.Player;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Player player;
    private int myIndex;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            while (true) { // wait for messages from the client
                Message msg = (Message) in.readObject();
                handleMessage(msg);
            }

        } catch (Exception e) {
            System.out.println("Client disconnected.");
            GameServer.clients.remove(this);
        }
    }

    private void handleMessage(Message msg) {
        GameLogic logic = GameLogic.getInstance();
        switch (msg.getType()) {
            case JOIN:
                String name = (String) msg.getPayload();
                myIndex = logic.getPlayers().size();

                // assign a color to the player
                int colorRGB = GameServer.PLAYER_COLORS[GameServer.clients.size() % GameServer.PLAYER_COLORS.length].getRGB();
                player = logic.addHumanPlayer(name, colorRGB);

                // send this specific client their index
                sendMessage(new Message(MessageType.ASSIGNED_INDEX, myIndex));

                GameServer.broadcast(new Message(MessageType.LOBBY_UPDATE, logic.getPlayers()));
                break;

            case ROLL_DICE:
                int currIdx = logic.getDTO().currentPlayerIndex;
                Player currPlayer = logic.getPlayers().get(currIdx);

                // verify that the player requesting the roll is the current player
                if (currPlayer != this.player) {
                    return;
                }

                // roll dice
                String alertMsg = logic.rollDice();

                // Broadcast updated state
                GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));

                // Alert players
                GameServer.broadcast(new Message(MessageType.ALERT, alertMsg));
                GameServer.runBotTurns(logic);
                GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));

                break;


            case BUY_DECISION:
                boolean wantsToBuy = (Boolean) msg.getPayload();

                Player decidingPlayer = logic.getPlayers().get(logic.getDTO().currentPlayerIndex);

                logic.handleBuyDecision(wantsToBuy);

                GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));

                if (!decidingPlayer.getLastLogMessage().isEmpty()) {
                    GameServer.broadcast(new Message(MessageType.ALERT, decidingPlayer.getLastLogMessage()));
                }
                GameServer.runBotTurns(logic);
                GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
                break;
                
            default:
                break;
        }
    }

    public void sendMessage(Message msg) {
        try {
            out.writeObject(msg);
            out.flush();
            out.reset();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
