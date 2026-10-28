package board;
import economy.OptionalPayment;
import player.Player;

public class StartStrategy implements ISpaceStrategy{
    private final int passBonus;

    public StartStrategy(int passBonus) {
        this.passBonus = passBonus;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        // Guanama + passBonus jeigu atsistojama tiksliai ant langelio
        new OptionalPayment(board.getBank(), player, passBonus, "landing on GO").process();
    }
}
