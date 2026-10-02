package board;
import player.Player;
import java.io.Serializable;

public interface ISpaceStrategy extends Serializable {
    void executeStrategy(Player player, Board board);
}