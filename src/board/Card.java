package board;
import enums.CardAction;
import java.io.Serializable;

public class Card implements Serializable {
    private final String text;
    private final int amount;
    private final CardAction action;

    public Card(String text, int amount, CardAction action) {
        this.text = text;
        this.amount = amount;
        this.action = action;
    }

    public String getText() { return text; }
    public int getAmount() { return amount; }
    public CardAction getAction() { return action; }
}