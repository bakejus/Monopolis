package economy;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TradePackage implements Serializable {
    private int cash;
    private final List<Integer> spaceIndices;

    public TradePackage() {
        spaceIndices = new ArrayList<>();
    }

    public TradePackage(TradePackage source) {
        cash = source.cash;
        spaceIndices = new ArrayList<>(source.spaceIndices);
    }

    public int getCash() { return cash; }
    public void setCash(int cash) { this.cash = cash; }
    public List<Integer> getSpaceIndices() { return spaceIndices; }
}
