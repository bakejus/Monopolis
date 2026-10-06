package board;
import player.Player;

public class StartStrategy implements ISpaceStrategy{
    private final int passBonus;

    public StartStrategy(int passBonus) {
        this.passBonus = passBonus;
    }

    @Override
    public void executeStrategy(Player player, Board board) {
        // Guanama + passBonus jeigu atsistojama tiksliai ant langelio
        player.setMoney(player.getMoney() + passBonus);
    }
}
