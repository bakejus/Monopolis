package economy;

import board.Board;
import board.PropertySpaceStrategy;
import player.Player;

import java.io.Serializable;
import java.util.List;

public class TradeOffer implements Serializable {
    private int id;
    private final int fromPlayer;
    private final int toPlayer;
    private final int revision;
    private final TradePackage give;
    private final TradePackage take;

    public TradeOffer(int fromPlayer, int toPlayer) {
        this(0, fromPlayer, toPlayer, 1, new TradePackage(), new TradePackage());
    }

    private TradeOffer(int id, int fromPlayer, int toPlayer, int revision, TradePackage give, TradePackage take) {
        this.id = id;
        this.fromPlayer = fromPlayer;
        this.toPlayer = toPlayer;
        this.revision = revision;
        this.give = give;
        this.take = take;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFromPlayer() { return fromPlayer; }
    public int getToPlayer() { return toPlayer; }
    public int getRevision() { return revision; }
    public TradePackage getGive() { return give; }
    public TradePackage getTake() { return take; }

    public TradeOffer createCounterOffer() {
        return new TradeOffer(id, toPlayer, fromPlayer, revision + 1, new TradePackage(take), new TradePackage(give));
    }

    public void applyTo(List<Player> players, Board board) {
        Player from = players.get(fromPlayer);
        Player to = players.get(toPlayer);
        for (int space : give.getSpaceIndices()) {
            ((PropertySpaceStrategy) board.getSpace(space).getStrategy()).setOwner(to);
        }
        for (int space : take.getSpaceIndices()) {
            ((PropertySpaceStrategy) board.getSpace(space).getStrategy()).setOwner(from);
        }
        new OptionalPayment(from, to, give.getCash(), "trade").process();
        new OptionalPayment(to, from, take.getCash(), "trade").process();
    }
}
