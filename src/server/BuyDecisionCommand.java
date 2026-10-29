package server;

import enums.MessageType;
import network.GameStateDTO;
import network.Message;
import player.Player;

public class BuyDecisionCommand implements ICommand {
    private final GameLogic logic;
    private final boolean wantsToBuy;
    private GameStateDTO backup;

    public BuyDecisionCommand(GameLogic logic, boolean wantsToBuy) {
        this.logic = logic;
        this.wantsToBuy = wantsToBuy;
    }

    @Override
    public void execute() {
        this.backup = logic.getDTO().copy();
        Player decidingPlayer = logic.getPlayers().get(logic.getDTO().currentPlayerIndex);

        logic.handleBuyDecision(wantsToBuy);

        GameServer.pushCommand(this);
        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));

        if (!decidingPlayer.getLastLogMessage().isEmpty()) {
            GameServer.broadcast(new Message(MessageType.ALERT, decidingPlayer.getLastLogMessage()));
        }
        GameServer.runBotTurns(logic);
        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
    }

    @Override
    public void undo() {
        if (backup != null) {
            logic.restoreState(backup);
        }
    }
}
