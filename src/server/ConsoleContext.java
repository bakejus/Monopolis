package server;

import player.Player;

public class ConsoleContext {
    private final GameLogic logic;
    private final CommandMediator mediator;
    private final StringBuilder output = new StringBuilder();

    public ConsoleContext(GameLogic logic, CommandMediator mediator) {
        this.logic = logic;
        this.mediator = mediator;
    }

    public GameLogic getLogic() { return logic; }
    public CommandMediator getMediator() { return mediator; }

    public ClientHandler getCurrentHandler() {
        Player current = logic.getPlayers().get(logic.getDTO().currentPlayerIndex);
        return GameServer.findHandler(current);
    }

    public void print(String line) {
        output.append(line).append("\n");
    }

    public String getOutput() {
        return output.toString();
    }
}
