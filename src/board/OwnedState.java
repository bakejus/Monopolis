package board;

public class OwnedState extends PropertyState {
    // [BUY, COLLECT_RENT, BUILD_HOUSE, SELL_HOUSE, MORTGAGE, UNMORTGAGE, TRADE]
    public OwnedState() {
        super(new boolean[] { false, true, true, false, true, false, true });
    }
}
