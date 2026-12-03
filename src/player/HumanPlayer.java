package player;
import java.io.Serializable;

public class HumanPlayer extends Player implements Serializable {
    public HumanPlayer(String name, int startingMoney, int colorRGB) {
        super(name, startingMoney, colorRGB);
    }

    @Override
    protected boolean makeDecision() {
        return false;
    }
}
