package server;

import enums.MessageType;
import network.Message;
import economy.TradeOffer;

public class ProposeTradeCommand implements ICommand {
    private final GameLogic logic;
    private final ClientHandler handler;
    private final TradeOffer offer;

    public ProposeTradeCommand(GameLogic logic, ClientHandler handler, TradeOffer offer) {
        this.logic = logic;
        this.handler = handler;
        this.offer = offer;
    }

    @Override
    public void execute() {
        if (offer.getFromPlayer() != handler.getMyIndex()) {
            return;
        }

        if (logic.getTradeManager().propose(offer)) {
            GameServer.sendTo(offer.getToPlayer(), new Message(MessageType.TRADE_OFFER, offer));
        }
        handler.sendMessage(new Message(MessageType.ALERT, handler.getPlayer().getLastLogMessage()));
    }
}
