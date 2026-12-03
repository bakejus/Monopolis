package board;

public class DevelopedState extends PropertyState {
    // [BUY, COLLECT_RENT, BUILD_HOUSE, SELL_HOUSE, MORTGAGE, UNMORTGAGE, TRADE]
    public DevelopedState() {
        super(new boolean[] { false, true, true, true, false, false, false });
    }
}
