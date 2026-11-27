package board;

import enums.GameState;
import player.Player;
import server.GameLogic;

public class UnownedState extends PropertyState {
    public UnownedState(PropertySpaceStrategy property) {
        super(property);
    }

    @Override
    public void onLand(Player player, Board board) {
        if (player.getMoney() >= property.getPrice()) {
            GameLogic.getInstance().setGameState(GameState.WAITING_FOR_BUY);
        } else {
            player.setLastLogMessage("Not enough money to buy this property ($" + property.getPrice() + ").");
        }
    }

    @Override
    public void onOwnerChanged(Player newOwner) {
        if (newOwner != null) {
            property.changeState(new OwnedState(property));
        }
    }

    @Override
    public PropertyState copyFor(PropertySpaceStrategy newContext) {
        return new UnownedState(newContext);
    }
}
