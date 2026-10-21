package economy;

import java.io.Serializable;

public class TradeOffer implements IPrototype<TradeOffer>, Cloneable, Serializable {
    private int id;
    private int fromPlayer;
    private int toPlayer;
    private int revision;
    private TradePackage give;
    private TradePackage take;

    public TradeOffer(int fromPlayer, int toPlayer) {
        this.fromPlayer = fromPlayer;
        this.toPlayer = toPlayer;
        this.revision = 1;
        this.give = new TradePackage();
        this.take = new TradePackage();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFromPlayer() { return fromPlayer; }
    public int getToPlayer() { return toPlayer; }
    public int getRevision() { return revision; }
    public TradePackage getGive() { return give; }
    public TradePackage getTake() { return take; }

    @Override
    public TradeOffer copy() {
        try {
            TradeOffer copy = (TradeOffer) super.clone();
            copy.give = give.copy();
            copy.take = take.copy();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public TradeOffer createCounterOffer() {
        TradeOffer counter = copy();
        counter.fromPlayer = toPlayer;
        counter.toPlayer = fromPlayer;
        TradePackage side = counter.give;
        counter.give = counter.take;
        counter.take = side;
        counter.revision++;
        return counter;
    }
}
