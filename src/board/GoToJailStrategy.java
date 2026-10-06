package board;
import player.Player;

public class GoToJailStrategy implements ISpaceStrategy {

    @Override
    public void executeStrategy(Player player, Board board) {
        player.setPosition(10);
        player.setInJail(true);
        player.setJailTimeLeft(3);
    }
}
