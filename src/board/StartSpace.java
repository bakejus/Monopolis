package board;
import java.io.Serializable;

public class StartSpace extends Space implements Serializable{
    private final int passBonus;

    public StartSpace(String name, int boardIndex, int passBonus) {
        super(name, boardIndex);
        this.passBonus = passBonus;
    }
}
