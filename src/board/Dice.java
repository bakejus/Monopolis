package board;
import java.io.Serializable;

public class Dice implements Serializable {
    private int value;

    public Dice() {
        this.value = 1;
    }

    public int roll() {
        this.value = (int) (Math.random() * 6) + 1;
        return this.value;
    }
}
