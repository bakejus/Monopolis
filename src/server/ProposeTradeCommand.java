package server;

import economy.TradeOffer;

public class ProposeTradeCommand implements ICommand {
    private final GameLogic logic;
    private final CommandMediator mediator;
    private final ClientHandler handler;
    private final TradeOffer offer;

    public ProposeTradeCommand(GameLogic logic, CommandMediator mediator, ClientHandler handler, TradeOffer offer) {
        this.logic = logic;
        this.mediator = mediator;
        this.handler = handler;
        this.offer = offer;
    }

    @Override
    public void execute() {
        if (offer.getFromPlayer() != handler.getMyIndex()) {
            return;
        }

        boolean valid = logic.getTradeManager().propose(offer);
        mediator.tradeProposed(handler, offer, valid);
    }
}
