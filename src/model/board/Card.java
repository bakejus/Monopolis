package model.board;

public abstract class Card {
    private final String text;
    private final int amount;
    private final CardAction action;

    public Card(String text, int amount, CardAction action) {
        this.text = text;
        this.amount = amount;
        this.action = action;
    }
}
