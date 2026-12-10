package server;

import java.util.List;
import java.util.Stack;

import economy.TradeOffer;
import enums.MessageType;
import network.Message;
import player.Player;

public class CommandMediator {
    private final GameLogic logic;
    private final Stack<ICommand> history = new Stack<>();

    public CommandMediator(GameLogic logic) {
        this.logic = logic;
    }

    public void playerJoined(ClientHandler handler) {
        handler.sendMessage(new Message(MessageType.ASSIGNED_INDEX, handler.getMyIndex()));
        GameServer.broadcast(new Message(MessageType.LOBBY_UPDATE, logic.getPlayers()));
    }

    public void diceRolled(RollDiceCommand command, String alert) {
        record(command);
        GameServer.broadcast(new Message(MessageType.ALERT, alert));
    }

    public void buyDecided(BuyDecisionCommand command, Player player) {
        record(command);
        stateChanged();
        if (!player.getLastLogMessage().isEmpty()) {
            GameServer.broadcast(new Message(MessageType.ALERT, player.getLastLogMessage()));
        }
    }

    public void propertyManaged(ManagePropertyCommand command, ClientHandler owner) {
        record(command);
        stateChanged();
        owner.sendMessage(new Message(MessageType.ALERT, owner.getPlayer().getLastLogMessage()));
    }

    public void tradeProposed(ClientHandler proposer, TradeOffer offer, boolean valid) {
        if (valid) {
            GameServer.sendTo(offer.getToPlayer(), new Message(MessageType.TRADE_OFFER, offer));
        }
        proposer.sendMessage(new Message(MessageType.ALERT, proposer.getPlayer().getLastLogMessage()));
    }

    public void tradeAnswered(RespondTradeCommand command, ClientHandler responder, TradeOffer offer, boolean accepted) {
        if (accepted) {
            record(command);
            stateChanged();
            responder.sendMessage(new Message(MessageType.ALERT, responder.getPlayer().getLastLogMessage()));
        }
        Player proposer = logic.getPlayers().get(offer.getFromPlayer());
        GameServer.sendTo(offer.getFromPlayer(), new Message(MessageType.ALERT, proposer.getLastLogMessage()));
    }

    public void stateChanged() {
        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
    }

    public void botsPlayed(List<String> alerts) {
        if (!alerts.isEmpty()) {
            GameServer.broadcast(new Message(MessageType.ALERT, String.join("\n\n", alerts)));
        }
    }

    public boolean undo() {
        synchronized (logic) {
            if (history.isEmpty()) {
                return false;
            }
            history.pop().undo();
            GameServer.syncHandlersWithPlayers(logic);
            GameServer.broadcast(new Message(MessageType.ALERT, "The host undid the last action."));
            stateChanged();
            return true;
        }
    }

    public void clearHistory() {
        synchronized (logic) {
            history.clear();
        }
    }

    private void record(ICommand command) {
        synchronized (logic) {
            history.push(command);
        }
    }
}
