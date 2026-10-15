package server;

import enums.MessageType;
import network.Message;
import player.Player;

public class JoinCommand implements ICommand {
    private final GameLogic logic;
    private final ClientHandler handler;
    private final String playerName;

    public JoinCommand(GameLogic logic, ClientHandler handler, String playerName) {
        this.logic = logic;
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

        handler.sendMessage(new Message(MessageType.ASSIGNED_INDEX, myIndex));
        GameServer.broadcast(new Message(MessageType.LOBBY_UPDATE, logic.getPlayers()));
    }
}
