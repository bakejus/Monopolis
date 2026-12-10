package server;

import network.GameStateDTO;
import player.Player;

public class RollDiceCommand implements ICommand {
    private final GameLogic logic;
    private final CommandMediator mediator;
    private final ClientHandler handler;
    private GameStateDTO backup;

    public RollDiceCommand(GameLogic logic, CommandMediator mediator, ClientHandler handler) {
        this.logic = logic;
        this.mediator = mediator;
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

        // Broadcast updated state, alert players, and run any bot turns
        CompositeCommand postRoll = new CompositeCommand();
        postRoll.addCommand(new BroadcastStateCommand(mediator));
        postRoll.addCommand(() -> mediator.diceRolled(this, alertMsg));
        postRoll.addCommand(new RunBotTurnsCommand(logic, mediator));
        postRoll.addCommand(new BroadcastStateCommand(mediator));
        postRoll.execute();
    }

    @Override
    public void undo() {
        if (backup != null) {
            logic.restoreState(backup);
        }
    }
}
