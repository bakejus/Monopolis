package board;
import player.Player;

public class JailStrategy implements ISpaceStrategy {
    private final int bailCost;
    private final int duration;

    public JailStrategy(int bailCost, int duration) {
        this.bailCost = bailCost;
        this.duration = duration;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        //player.setInJail(true);
        //player.setJailTurnsRemaining(duration);
        //player.deductMoney(bailCost);
    }
}
