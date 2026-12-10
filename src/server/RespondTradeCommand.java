package server;

import network.GameStateDTO;
import economy.TradeOffer;

public class RespondTradeCommand implements ICommand {
    private final GameLogic logic;
    private final CommandMediator mediator;
    private final ClientHandler handler;
    private final int offerId;
    private final boolean accept;
    private GameStateDTO backup;

    public RespondTradeCommand(GameLogic logic, CommandMediator mediator, ClientHandler handler, int offerId, boolean accept) {
        this.logic = logic;
        this.mediator = mediator;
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

        mediator.tradeAnswered(this, handler, offer, accept);
    }

    @Override
    public void undo() {
        if (backup != null) {
            logic.restoreState(backup);
        }
    }
}
