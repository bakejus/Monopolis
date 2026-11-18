package server;

/**
 * Leaf command that executes any pending bot turns on the server.
 */
public class RunBotTurnsCommand implements ICommand {
    private final GameLogic logic;

    public RunBotTurnsCommand(GameLogic logic) {
        this.logic = logic;
    }

    @Override
    public void execute() {
        GameServer.runBotTurns(logic);
    }
}
