package server;

import player.Player;

public class JoinCommand implements ICommand {
    private final GameLogic logic;
    private final CommandMediator mediator;
    private final ClientHandler handler;
    private final String playerName;

    public JoinCommand(GameLogic logic, CommandMediator mediator, ClientHandler handler, String playerName) {
        this.logic = logic;
        this.mediator = mediator;
        this.handler = handler;
        this.playerName = playerName;
    }

    @Override
    public void execute() {
        int myIndex = logic.getPlayers().size();
        handler.setMyIndex(myIndex);

        int colorRGB = GameServer.PLAYER_COLORS[myIndex % GameServer.PLAYER_COLORS.length].getRGB();
        Player player = logic.addHumanPlayer(playerName, colorRGB);
        handler.setPlayer(player);

        mediator.playerJoined(handler);
    }
}
