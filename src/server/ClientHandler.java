package server;
import enums.MessageType;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import network.Message;
import player.Player;
import economy.TradeOffer;

public class ClientHandler implements Runnable, IObserver {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Player player;
    private int myIndex;
    private final CommandMediator mediator;

    public ClientHandler(Socket socket, CommandMediator mediator) {
        this.socket = socket;
        this.mediator = mediator;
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
            GameServer.detach(this);
        }
    }

    private void handleMessage(Message msg) {
        GameLogic logic = GameLogic.getInstance();
        ICommand command = null;

        switch (msg.getType()) {
            case JOIN:
                command = new JoinCommand(logic, mediator, this, (String) msg.getPayload());
                break;
            case ROLL_DICE:
                command = new RollDiceCommand(logic, mediator, this);
                break;
            case BUY_DECISION:
                CompositeCommand buySequence = new CompositeCommand();
                buySequence.addCommand(new BuyDecisionCommand(logic, mediator, (Boolean) msg.getPayload()));
                buySequence.addCommand(new RunBotTurnsCommand(logic, mediator));
                buySequence.addCommand(new BroadcastStateCommand(mediator));
                command = buySequence;
                break;
            case BUILD_HOUSE:
            case SELL_HOUSE:
            case MORTGAGE:
            case UNMORTGAGE:
                command = new ManagePropertyCommand(logic, mediator, this, msg.getType(), (Integer) msg.getPayload());
                break;
            case TRADE_PROPOSE:
                command = new ProposeTradeCommand(logic, mediator, this, (TradeOffer) msg.getPayload());
                break;
            case TRADE_ACCEPT:
            case TRADE_REJECT:
                command = new RespondTradeCommand(logic, mediator, this, (Integer) msg.getPayload(), msg.getType() == MessageType.TRADE_ACCEPT);
                break;
            default:
                break;
        }

        if (command != null) {
            synchronized (logic) {
                command.execute();
            }
        }
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public int getMyIndex() {
        return myIndex;
    }

    public void setMyIndex(int myIndex) {
        this.myIndex = myIndex;
    }

    @Override
    public void update(Message message) {
        sendMessage(message);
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
