package server;

import board.RealEstateFacade;
import enums.MessageType;
import network.Message;
import player.Player;

public class ManagePropertyCommand implements ICommand {
    private final GameLogic logic;
    private final ClientHandler handler;
    private final MessageType action;
    private final int spaceIndex;

    public ManagePropertyCommand(GameLogic logic, ClientHandler handler, MessageType action, int spaceIndex) {
        this.logic = logic;
        this.handler = handler;
        this.action = action;
        this.spaceIndex = spaceIndex;
    }

    @Override
    public void execute() {
        RealEstateFacade realEstate = logic.getRealEstate();
        Player player = handler.getPlayer();

        switch (action) {
            case BUILD_HOUSE:
                realEstate.buildHouse(player, spaceIndex);
                break;
            case SELL_HOUSE:
                realEstate.sellHouse(player, spaceIndex);
                break;
            case MORTGAGE:
                realEstate.mortgage(player, spaceIndex);
                break;
            case UNMORTGAGE:
                realEstate.unmortgage(player, spaceIndex);
                break;
            default:
                break;
        }

        GameServer.broadcast(new Message(MessageType.GAME_UPDATE, logic.getDTO()));
        handler.sendMessage(new Message(MessageType.ALERT, player.getLastLogMessage()));
    }
}
