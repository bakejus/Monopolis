package board;

public class MortgagedState extends PropertyState {
    // [BUY, COLLECT_RENT, BUILD_HOUSE, SELL_HOUSE, MORTGAGE, UNMORTGAGE, TRADE]
    public MortgagedState() {
        super(new boolean[] { false, false, false, false, false, true, true });
    }
}
