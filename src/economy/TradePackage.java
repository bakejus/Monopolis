package economy;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TradePackage implements IPrototype<TradePackage>, Cloneable, Serializable {
    private int cash;
    private List<Integer> spaceIndices = new ArrayList<>();

    public int getCash() { return cash; }
    public void setCash(int cash) { this.cash = cash; }
    public List<Integer> getSpaceIndices() { return spaceIndices; }

    @Override
    public TradePackage copy() {
        try {
            TradePackage copy = (TradePackage) super.clone();
            copy.spaceIndices = new ArrayList<>(spaceIndices);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
