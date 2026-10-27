package board;

import enums.CardType;
import enums.CardAction;
import player.Player;

import java.util.ArrayList;
import java.io.Serializable;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class Board implements Serializable, IPrototype<Board>, Cloneable {
    private List<Space> spaces;
    private Bank bank = new Bank();

    public Board(CardFactory cardFactory) {
        spaces = new ArrayList<>();
        chanceDeck = cardFactory.createCardCollection();
        communityChestDeck = cardFactory.createCardCollection();
        initializeStandardBoard();
        initDecks(cardFactory);
    }

    @Override
    public Board copy() {
        return copy(new IdentityHashMap<>());
    }

    public Board copy(Map<Player, Player> copiedPlayers) {
        try {
            Board copy = (Board) super.clone();
            copy.spaces = new ArrayList<>(spaces.size());
            for (Space space : spaces) {
                ISpaceStrategy strategy = space.getStrategy();
                if (strategy instanceof PropertyStrategy) {
                    PropertyStrategy property = ((PropertyStrategy) strategy).copy();
                    if (property.getOwner() != null) {
                        property.setOwner(copiedPlayers.computeIfAbsent(property.getOwner(), Player::copy));
                    }
                    strategy = property;
                }
                copy.spaces.add(new Space(space.getName(), space.getBoardIndex(), strategy));
            }
            copy.bank = bank.copy();
            copy.chanceDeck = new ArrayList<>(chanceDeck);
            copy.communityChestDeck = new ArrayList<>(communityChestDeck);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    private void initializeRandomBoard() {
        spaces.add(new Space("Start", 0, new StartStrategy(200)));

        for (int i = 1; i < 40; i++) {
            int type = ThreadLocalRandom.current().nextInt(5);
            switch (type) {
                case 0:
                    spaces.add(new Space("Property " + i, i,
                            new Property(100, 10, 50, 50, 2.0, new int[] {50, 150, 450, 625}, 250, "Blue")));
                    break;
                case 1:
                    spaces.add(new Space("Tax " + i, i, new TaxStrategy(50)));
                    break;
                case 2:
                    spaces.add(new Space("Chance", i, new CardStrategy(CardType.CHANCE)));
                    break;
                case 3:
                    spaces.add(new Space("Jail / Visiting", i, new JailStrategy(50, 3)));
                    break;
                case 4:
                    spaces.add(new Space("Free Parking", i, new FreeParkingStrategy()));
                    break;
            }
        }
    }

    private List<Card> chanceDeck;
    private List<Card> communityChestDeck;

    private void initDecks(CardFactory cardFactory) {
        // 5 CHANCE kortelės
        chanceDeck.add(cardFactory.createCard(CardType.CHANCE, "Advance to GO (Collect $200)", 0, CardAction.MOVE_TO));
        chanceDeck.add(cardFactory.createCard(CardType.CHANCE, "Bank pays you dividend of $50", 50, CardAction.COLLECT_MONEY));
        chanceDeck.add(cardFactory.createCard(CardType.CHANCE, "Pay poor tax of $15", 15, CardAction.PAY_MONEY));
        chanceDeck.add(cardFactory.createCard(CardType.CHANCE, "Go directly to Jail", 10, CardAction.GO_TO_JAIL));
        chanceDeck.add(cardFactory.createCard(CardType.CHANCE, "Advance to Illinois Avenue", 24, CardAction.MOVE_TO));

        // 5 COMMUNITY CHEST kortelės
        communityChestDeck.add(cardFactory.createCard(CardType.COMMUNITY_CHEST,
                "Bank error in your favor. Collect $200", 200, CardAction.COLLECT_MONEY));
        communityChestDeck.add(cardFactory.createCard(CardType.COMMUNITY_CHEST,
                "Doctor's fee. Pay $50", 50, CardAction.PAY_MONEY));
        communityChestDeck.add(cardFactory.createCard(CardType.COMMUNITY_CHEST,
                "Get Out of Jail Free card", 1, CardAction.GET_OUT_OF_JAIL_FREE));
        communityChestDeck.add(cardFactory.createCard(CardType.COMMUNITY_CHEST,
                "From sale of stock you get $50", 50, CardAction.COLLECT_MONEY));
        communityChestDeck.add(cardFactory.createCard(CardType.COMMUNITY_CHEST,
                "Go directly to Jail", 10, CardAction.GO_TO_JAIL));

        java.util.Collections.shuffle(chanceDeck);
        java.util.Collections.shuffle(communityChestDeck);
    }

    public Card drawCard(enums.CardType type) {
        List<Card> deck = (type == enums.CardType.CHANCE) ? chanceDeck : communityChestDeck;
        Card drawn = deck.remove(0);
        deck.add(drawn); // Dedame atgal į apačią
        return drawn;
    }

    private void initializeStandardBoard() {
        // Space: Pavadinimas, Indeksas, Strategija

        // Startas
        spaces.add(new Space("GO", 0, new StartStrategy(200)));

        // Pirmas ketvirtis
        spaces.add(new Space("Mediterranean Avenue", 1, new Property(60, 2, 30, 50, 2.0, new int[] {10, 30, 90, 160}, 250, "Brown")));
        spaces.add(new Space("Community Chest", 2, new CardStrategy(CardType.COMMUNITY_CHEST)));
        spaces.add(new Space("Baltic Avenue", 3, new Property(60, 4, 30, 50, 2.0, new int[] {20, 60, 180, 320}, 450, "Brown")));
        spaces.add(new Space("Income Tax", 4, new TaxStrategy(200)));
        spaces.add(new Space("Reading Railroad", 5, new Station(200, 25, 100, 1.0)));
        spaces.add(new Space("Oriental Avenue", 6, new Property(100, 6, 50, 50, 2.0, new int[] {30, 90, 270, 400}, 550, "LightBlue")));
        spaces.add(new Space("Chance", 7, new CardStrategy(CardType.CHANCE)));
        spaces.add(new Space("Vermont Avenue", 8, new Property(100, 6, 50, 50, 2.0, new int[] {30, 90, 270, 400}, 550, "LightBlue")));
        spaces.add(new Space("Connecticut Avenue", 9, new Property(120, 8, 60, 50, 2.0, new int[] {40, 100, 300, 450}, 600, "LightBlue")));

        // Kalejimas / Lankymas
        spaces.add(new Space("Just Visiting / In Jail", 10, new JailStrategy(50, 3)));

        // Antras ketvirtis
        spaces.add(new Space("St. Charles Place", 11, new Property(140, 10, 70, 100, 2.0, new int[] {50, 150, 450, 625}, 750, "Pink")));
        spaces.add(new Space("Electric Company", 12, new Utility(150, 4, 75, 4.0)));
        spaces.add(new Space("States Avenue", 13, new Property(140, 10, 70, 100, 2.0, new int[] {50, 150, 450, 625}, 750, "Pink")));
        spaces.add(new Space("Virginia Avenue", 14, new Property(160, 12, 80, 100, 2.0, new int[] {60, 180, 500, 700}, 900, "Pink")));
        spaces.add(new Space("Pennsylvania Railroad", 15, new Station(200, 25, 100, 1.0)));
        spaces.add(new Space("St. James Place", 16, new Property(180, 14, 90, 100, 2.0, new int[] {70, 200, 550, 750}, 950, "Orange")));
        spaces.add(new Space("Community Chest", 17, new CardStrategy(CardType.COMMUNITY_CHEST)));
        spaces.add(new Space("Tennessee Avenue", 18, new Property(180, 14, 90, 100, 2.0, new int[] {70, 200, 550, 750}, 950, "Orange")));
        spaces.add(new Space("New York Avenue", 19, new Property(200, 16, 100, 100, 2.0, new int[] {80, 220, 600, 800}, 1000, "Orange")));

        // Nemokamas parkingas
        spaces.add(new Space("Free Parking", 20, new FreeParkingStrategy()));

        // Trecias ketvirtis
        spaces.add(new Space("Kentucky Avenue", 21, new Property(220, 18, 110, 150, 2.0, new int[] {90, 250, 700, 875}, 1050, "Red")));
        spaces.add(new Space("Chance", 22, new CardStrategy(CardType.CHANCE)));
        spaces.add(new Space("Indiana Avenue", 23, new Property(220, 18, 110, 150, 2.0, new int[] {90, 250, 700, 875}, 1050, "Red")));
        spaces.add(new Space("Illinois Avenue", 24, new Property(240, 20, 120, 150, 2.0, new int[] {100, 300, 750, 925}, 1100, "Red")));
        spaces.add(new Space("B. & O. Railroad", 25, new Station(200, 25, 100, 1.0)));
        spaces.add(new Space("Atlantic Avenue", 26, new Property(260, 22, 130, 150, 2.0, new int[] {110, 330, 800, 975}, 1150, "Yellow")));
        spaces.add(new Space("Ventnor Avenue", 27, new Property(260, 22, 130, 150, 2.0, new int[] {110, 330, 800, 975}, 1150, "Yellow")));
        spaces.add(new Space("Water Works", 28, new Utility(150, 4, 75, 4.0)));
        spaces.add(new Space("Marvin Gardens", 29, new Property(280, 24, 140, 150, 2.0, new int[] {120, 360, 850, 1025}, 1200, "Yellow")));

        // Kalejimas (eiti i kalejima)
        spaces.add(new Space("Go To Jail", 30, new GoToJailStrategy()));

        // Paskutinis ketvirtis
        spaces.add(new Space("Pacific Avenue", 31, new Property(300, 26, 150, 200, 2.0, new int[] {130, 390, 900, 1100}, 1275, "Green")));
        spaces.add(new Space("North Carolina Avenue", 32, new Property(300, 26, 150, 200, 2.0, new int[] {130, 390, 900, 1100}, 1275, "Green")));
        spaces.add(new Space("Community Chest", 33, new CardStrategy(CardType.COMMUNITY_CHEST)));
        spaces.add(new Space("Pennsylvania Avenue", 34, new Property(320, 28, 160, 200, 2.0, new int[] {150, 450, 1000, 1200}, 1400, "Green")));
        spaces.add(new Space("Short Line Railroad", 35, new Station(200, 25, 100, 1.0)));
        spaces.add(new Space("Chance", 36, new CardStrategy(CardType.CHANCE)));
        spaces.add(new Space("Park Place", 37, new Property(350, 35, 175, 200, 2.0, new int[] {175, 500, 1100, 1300}, 1500, "DarkBlue")));
        spaces.add(new Space("Luxury Tax", 38, new TaxStrategy(100)));
        spaces.add(new Space("Boardwalk", 39, new Property(400, 50, 200, 200, 2.0, new int[] {200, 600, 1400, 1700}, 2000, "DarkBlue")));
    }

    public List<Space> getSpaces() {
        return spaces;
    }

    public Bank getBank() {
        return bank;
    }
    
    public Space getSpace(int index) {
        return spaces.get(index % spaces.size());
    }
}
