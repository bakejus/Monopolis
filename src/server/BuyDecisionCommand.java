package server;

import enums.MessageType;
import network.Message;
import player.Player;

public class BuyDecisionCommand implements ICommand {
    private final GameLogic logic;
    private final boolean wantsToBuy;

    public BuyDecisionCommand(GameLogic logic, boolean wantsToBuy) {
        this.logic = logic;
        this.wantsToBuy = wantsToBuy;
    }

    @Override
    public void execute() {
        Player decidingPlayer = logic.getPlayers().get(logic.getDTO().currentPlayerIndex);

        logic.handleBuyDecision(wantsToBuy);

        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));

        if (!decidingPlayer.getLastLogMessage().isEmpty()) {
            GameServer.broadcast(new Message(MessageType.ALERT, decidingPlayer.getLastLogMessage()));
        }
        GameServer.runBotTurns(logic);
        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
    }
}
