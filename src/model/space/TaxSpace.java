package model.space;

public class TaxSpace extends Space {
    private final int amount;

    public TaxSpace(String name, int boardIndex, int amount) {
        super(name, boardIndex);
        this.amount = amount;
    }

}
