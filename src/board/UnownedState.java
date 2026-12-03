package board;

public class UnownedState extends PropertyState {
    // [BUY, COLLECT_RENT, BUILD_HOUSE, SELL_HOUSE, MORTGAGE, UNMORTGAGE, TRADE]
    public UnownedState() {
        super(new boolean[] { true, false, false, false, false, false, false });
    }
}
