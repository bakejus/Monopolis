package server;

import enums.MessageType;
import network.GameStateDTO;
import network.Message;
import player.Player;
import economy.TradeOffer;

public class RespondTradeCommand implements ICommand {
    private final GameLogic logic;
    private final ClientHandler handler;
    private final int offerId;
    private final boolean accept;
    private GameStateDTO backup;

    public RespondTradeCommand(GameLogic logic, ClientHandler handler, int offerId, boolean accept) {
        this.logic = logic;
        this.handler = handler;
        this.offerId = offerId;
        this.accept = accept;
    }

    @Override
    public void execute() {
        this.backup = logic.getDTO().copy();
        TradeOffer offer = logic.getTradeManager().respond(offerId, handler.getMyIndex(), accept);
        if (offer == null) {
            return;
        }

        Player proposer = logic.getPlayers().get(offer.getFromPlayer());
        if (accept) {
            GameServer.pushCommand(this);
            GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
            handler.sendMessage(new Message(MessageType.ALERT, handler.getPlayer().getLastLogMessage()));
        }
        GameServer.sendTo(offer.getFromPlayer(), new Message(MessageType.ALERT, proposer.getLastLogMessage()));
    }

    @Override
    public void undo() {
        if (backup != null) {
            logic.restoreState(backup);
        }
    }
}
