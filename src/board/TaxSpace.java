package board;
import java.io.Serializable;

public class TaxSpace extends Space implements Serializable {
    private final int amount;

    public TaxSpace(String name, int boardIndex, int amount) {
        super(name, boardIndex);
        this.amount = amount;
    }

}
