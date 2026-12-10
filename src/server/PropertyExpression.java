package server;

import enums.MessageType;

public class PropertyExpression implements IExpression {
    private final MessageType action;
    private final int spaceIndex;

    public PropertyExpression(MessageType action, int spaceIndex) {
        this.action = action;
        this.spaceIndex = spaceIndex;
    }

    @Override
    public void interpret(ConsoleContext context) {
        ClientHandler handler = context.getCurrentHandler();
        if (handler == null) {
            context.print("The current player isn't connected.");
        } else {
            new ManagePropertyCommand(context.getLogic(), context.getMediator(), handler, action, spaceIndex).execute();
            context.print(handler.getPlayer().getLastLogMessage());
        }
    }
}
