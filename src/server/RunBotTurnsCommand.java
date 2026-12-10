package server;

/**
 * Leaf command that executes any pending bot turns on the server.
 */
public class RunBotTurnsCommand implements ICommand {
    private final GameLogic logic;
    private final CommandMediator mediator;

    public RunBotTurnsCommand(GameLogic logic, CommandMediator mediator) {
        this.logic = logic;
        this.mediator = mediator;
    }

    @Override
    public void execute() {
        mediator.botsPlayed(logic.runBotTurns());
    }
}
