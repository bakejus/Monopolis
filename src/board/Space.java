package board;
import player.Player;
import java.io.Serializable;

public abstract class Space implements Serializable {
    protected final String name;
    protected final int boardIndex;
    protected ISpaceStrategy actionStrategy;

    public Space(String name, int boardIndex, ISpaceStrategy actionStrategy) {
        this.name = name;
        this.boardIndex = boardIndex;
        this.actionStrategy = actionStrategy;
    }

    public String getName() {
        return name;
    }

    public int getBoardIndex() {
        return boardIndex;
    }

    public void processPlayer(Player player, Board board) {
        if (actionStrategy != null) {
            actionStrategy.executeStrategy(player, board);
        }
    }
}
