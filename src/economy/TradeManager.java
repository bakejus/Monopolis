package economy;

import board.Board;
import board.ISpaceStrategy;
import board.PropertyStrategy;
import board.RealEstateFacade;
import player.BotPlayer;
import player.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TradeManager {
    private final Board board;
    private final List<Player> players;
    private final RealEstateFacade realEstate;
    private final Map<Integer, TradeOffer> pendingOffers = new HashMap<>();
    private int nextId = 1;

    public TradeManager(Board board, List<Player> players, RealEstateFacade realEstate) {
        this.board = board;
        this.players = players;
        this.realEstate = realEstate;
    }

    public boolean propose(TradeOffer offer) {
        TradeOffer answered = pendingOffers.get(offer.getId());
        if (answered != null && answered.getToPlayer() == offer.getFromPlayer()) {
            pendingOffers.remove(offer.getId());
        }

        Player from = players.get(offer.getFromPlayer());
        String problem = findProblem(offer);
        if (problem != null) {
            from.setLastLogMessage(problem);
            return false;
        }

        offer.setId(nextId++);
        pendingOffers.put(offer.getId(), offer);
        from.setLastLogMessage("Offer sent to " + players.get(offer.getToPlayer()).getName() + ".");
        return true;
    }

    public TradeOffer respond(int offerId, int responderIndex, boolean accept) {
        TradeOffer offer = pendingOffers.get(offerId);
        if (offer == null || offer.getToPlayer() != responderIndex) {
            return null;
        }
        pendingOffers.remove(offerId);

        Player from = players.get(offer.getFromPlayer());
        Player to = players.get(offer.getToPlayer());
        String problem = findProblem(offer);

        if (!accept) {
            from.setLastLogMessage(to.getName() + " rejected your offer.");
        } else if (problem != null) {
            from.setLastLogMessage("Trade failed: " + problem);
            to.setLastLogMessage("Trade failed: " + problem);
        } else {
            for (int space : offer.getGive().getSpaceIndices()) {
                ((PropertyStrategy) board.getSpace(space).getStrategy()).setOwner(to);
            }
            for (int space : offer.getTake().getSpaceIndices()) {
                ((PropertyStrategy) board.getSpace(space).getStrategy()).setOwner(from);
            }
            new OptionalPayment(from, to, offer.getGive().getCash(), "trade").process();
            new OptionalPayment(to, from, offer.getTake().getCash(), "trade").process();
            from.setLastLogMessage(to.getName() + " accepted your offer.");
            to.setLastLogMessage("Trade with " + from.getName() + " done.");
        }
        return offer;
    }

    private String findProblem(TradeOffer offer) {
        Player from = players.get(offer.getFromPlayer());
        Player to = players.get(offer.getToPlayer());

        if (from == to || from.isBankrupt() || to.isBankrupt() || to instanceof BotPlayer) {
            return "You can't trade with that player.";
        }
        if (from.getMoney() < offer.getGive().getCash() || to.getMoney() < offer.getTake().getCash()) {
            return "Not enough cash for this trade.";
        }
        if (!ownsAll(from, offer.getGive()) || !ownsAll(to, offer.getTake())) {
            return "Each side can only trade properties it owns.";
        }
        if (!canTradeAll(offer.getGive()) || !canTradeAll(offer.getTake())) {
            return "Sell the buildings in that colour set first.";
        }
        return null;
    }

    private boolean ownsAll(Player player, TradePackage side) {
        for (int space : side.getSpaceIndices()) {
            ISpaceStrategy strategy = board.getSpace(space).getStrategy();
            if (!(strategy instanceof PropertyStrategy) || ((PropertyStrategy) strategy).getOwner() != player) {
                return false;
            }
        }
        return true;
    }

    private boolean canTradeAll(TradePackage side) {
        for (int space : side.getSpaceIndices()) {
            if (!realEstate.canTrade(space)) {
                return false;
            }
        }
        return true;
    }
}
