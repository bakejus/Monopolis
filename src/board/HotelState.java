package board;

public class HotelState extends PropertyState {
    // [BUY, COLLECT_RENT, BUILD_HOUSE, SELL_HOUSE, MORTGAGE, UNMORTGAGE, TRADE]
    public HotelState() {
        super(new boolean[] { false, true, false, true, false, false, false });
    }
}
