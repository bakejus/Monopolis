package board;
import enums.CardAction;

import java.io.Serializable;

public class CommunityChest extends Card implements Serializable{
    public CommunityChest(String text, int amount, CardAction action) {
        super(text, amount, action);
    }
}
