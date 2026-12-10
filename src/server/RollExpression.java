package server;

import enums.GameState;

public class RollExpression implements IExpression {
    @Override
    public void interpret(ConsoleContext context) {
        ClientHandler handler = context.getCurrentHandler();
        if (context.getLogic().getGameState() != GameState.ONGOING) {
            context.print("The current player can't roll right now.");
        } else if (handler == null) {
            context.print("The current player isn't connected.");
        } else {
            new RollDiceCommand(context.getLogic(), context.getMediator(), handler).execute();
        }
    }
}
