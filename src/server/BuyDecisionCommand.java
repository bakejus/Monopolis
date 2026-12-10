package server;

import enums.GameState;
import network.GameStateDTO;
import player.Player;

public class BuyDecisionCommand implements ICommand {
    private final GameLogic logic;
    private final CommandMediator mediator;
    private final boolean wantsToBuy;
    private GameStateDTO backup;

    public BuyDecisionCommand(GameLogic logic, CommandMediator mediator, boolean wantsToBuy) {
        this.logic = logic;
        this.mediator = mediator;
        this.wantsToBuy = wantsToBuy;
    }

    @Override
    public void execute() {
        if (logic.getGameState() != GameState.WAITING_FOR_BUY) {
            return;
        }
        this.backup = logic.getDTO().copy();
        Player decidingPlayer = logic.getPlayers().get(logic.getDTO().currentPlayerIndex);

        logic.handleBuyDecision(wantsToBuy);
        mediator.buyDecided(this, decidingPlayer);
    }

    @Override
    public void undo() {
        if (backup != null) {
            logic.restoreState(backup);
        }
    }
}
