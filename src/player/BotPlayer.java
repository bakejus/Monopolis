package player;
import java.io.Serializable;

public class BotPlayer extends Player implements Serializable{
    public BotPlayer(String name, int startingMoney, int colorRGB) {
        super(name, startingMoney, colorRGB);
    }
}
