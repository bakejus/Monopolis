package board;
import enums.CardAction;

import java.io.Serializable;

public class Chance extends Card implements Serializable{
    public Chance(String text, int amount, CardAction action) {
        super(text, amount, action);
    }
}
