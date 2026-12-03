package server;

import enums.MessageType;
import network.Message;

/**
 * Leaf command that broadcasts the current game state to all connected clients.
 */
public class BroadcastStateCommand implements ICommand {
    private final GameLogic logic;

    public BroadcastStateCommand(GameLogic logic) {
        this.logic = logic;
    }

    @Override
    public void execute() {
        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
    }
}
