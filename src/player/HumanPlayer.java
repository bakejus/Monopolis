package player;
import java.io.Serializable;

public class HumanPlayer extends Player implements Serializable {
    public HumanPlayer(String name, int startingMoney) {
        super(name, startingMoney);
    }
}
