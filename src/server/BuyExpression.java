package server;

import enums.GameState;

public class BuyExpression implements IExpression {
    private final boolean wantsToBuy;

    public BuyExpression(boolean wantsToBuy) {
        this.wantsToBuy = wantsToBuy;
    }

    @Override
    public void interpret(ConsoleContext context) {
        if (context.getLogic().getGameState() != GameState.WAITING_FOR_BUY) {
            context.print("Nobody is deciding on a purchase.");
        } else {
            CompositeCommand buySequence = new CompositeCommand();
            buySequence.addCommand(new BuyDecisionCommand(context.getLogic(), context.getMediator(), wantsToBuy));
            buySequence.addCommand(new RunBotTurnsCommand(context.getLogic(), context.getMediator()));
            buySequence.addCommand(new BroadcastStateCommand(context.getMediator()));
            buySequence.execute();
        }
    }
}
