package board;
import player.Player;

public interface ISpaceStrategy {
    void executeStrategy(Player player, Board board);
}