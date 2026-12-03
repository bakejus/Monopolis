package server;

import enums.MessageType;
import network.GameStateDTO;
import network.Message;
import player.Player;

public class RollDiceCommand implements ICommand {
    private final GameLogic logic;
    private final ClientHandler handler;
    private GameStateDTO backup;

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

        this.backup = logic.getDTO().copy();

        // roll dice
        String alertMsg = currPlayer.playTurn(logic);

        GameServer.pushCommand(this);

        // Broadcast updated state, alert players, and run any bot turns
        CompositeCommand postRoll = new CompositeCommand();
        postRoll.addCommand(new BroadcastStateCommand(logic));
        postRoll.addCommand(() -> GameServer.broadcast(new Message(MessageType.ALERT, alertMsg)));
        postRoll.addCommand(new RunBotTurnsCommand(logic));
        postRoll.addCommand(new BroadcastStateCommand(logic));
        postRoll.execute();
    }

    @Override
    public void undo() {
        if (backup != null) {
            logic.restoreState(backup);
        }
    }
}
