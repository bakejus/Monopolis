package server;

/**
 * Leaf command that broadcasts the current game state to all connected clients.
 */
public class BroadcastStateCommand implements ICommand {
    private final CommandMediator mediator;

    public BroadcastStateCommand(CommandMediator mediator) {
        this.mediator = mediator;
    }

    @Override
    public void execute() {
        mediator.stateChanged();
    }
}
