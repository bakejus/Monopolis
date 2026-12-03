package server;

import enums.MessageType;
import network.Message;
import player.Player;

public class RollDiceCommand implements ICommand {
    private final GameLogic logic;
    private final ClientHandler handler;

    public RollDiceCommand(GameLogic logic, ClientHandler handler) {
        this.logic = logic;
        this.handler = handler;
    }

    @Override
    public void execute() {
        int currIdx = logic.getDTO().currentPlayerIndex;
        Player currPlayer = logic.getPlayers().get(currIdx);

        // verify that the player requesting the roll is the current player
        if (currPlayer != handler.getPlayer()) {
            return;
        }

        // roll dice
        String alertMsg = currPlayer.playTurn(logic);

        // Broadcast updated state
        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));

        // Alert players
        GameServer.broadcast(new Message(MessageType.ALERT, alertMsg));
        GameServer.runBotTurns(logic);
        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
    }
}
