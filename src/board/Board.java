package board;

import enums.CardType;
import enums.CardAction;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Board implements Serializable {
    private List<Space> spaces;

    public Board(IMonopolyFactory monopolyFactory, CardFactory cardFactory) {
        spaces = monopolyFactory.createSpaceCollection();
        chanceDeck = cardFactory.createCardCollection();
        communityChestDeck = cardFactory.createCardCollection();
        initializeStandardBoard(monopolyFactory);
        initDecks(cardFactory);
    }

    private void initializeRandomBoard(IMonopolyFactory monopolyFactory) {
        spaces.add(monopolyFactory.createStartSpace("Start", 0, 200));

        for (int i = 1; i < 40; i++) {
            int type = ThreadLocalRandom.current().nextInt(5);
            switch (type) {
                case 0:
                    spaces.add(monopolyFactory.createPropertySpace(
                            "Property " + i, i, 100, 10, 50, 50, 2.0, 250, "Blue"));
                    break;
                case 1:
                    spaces.add(monopolyFactory.createTaxSpace("Tax " + i, i, 50));
                    break;
                case 2:
                    spaces.add(monopolyFactory.createCardSpace("Chance", i, CardType.CHANCE));
                    break;
                case 3:
                    spaces.add(monopolyFactory.createJailSpace("Jail / Visiting", i, 50, 3));
                    break;
                case 4:
                    spaces.add(monopolyFactory.createFreeParkingSpace("Free Parking", i));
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

    private void initializeStandardBoard(IMonopolyFactory factory) {
        // Space: Pavadinimas, Indeksas, Strategija

        // Startas
        spaces.add(factory.createStartSpace("GO", 0, 200));

        // Pirmas ketvirtis
        spaces.add(factory.createPropertySpace("Mediterranean Avenue", 1, 60, 2, 30, 50, 2.0, 250, "Brown"));
        spaces.add(factory.createCardSpace("Community Chest", 2, CardType.COMMUNITY_CHEST));
        spaces.add(factory.createPropertySpace("Baltic Avenue", 3, 60, 4, 30, 50, 2.0, 450, "Brown"));
        spaces.add(factory.createTaxSpace("Income Tax", 4, 200));
        spaces.add(factory.createStationSpace("Reading Railroad", 5, 200, 25, 100, 1.0));
        spaces.add(factory.createPropertySpace("Oriental Avenue", 6, 100, 6, 50, 50, 2.0, 550, "LightBlue"));
        spaces.add(factory.createCardSpace("Chance", 7, CardType.CHANCE));
        spaces.add(factory.createPropertySpace("Vermont Avenue", 8, 100, 6, 50, 50, 2.0, 550, "LightBlue"));
        spaces.add(factory.createPropertySpace("Connecticut Avenue", 9, 120, 8, 60, 50, 2.0, 600, "LightBlue"));

        // Kalejimas / Lankymas
        spaces.add(factory.createJailSpace("Just Visiting / In Jail", 10, 50, 3));

        // Antras ketvirtis
        spaces.add(factory.createPropertySpace("St. Charles Place", 11, 140, 10, 70, 100, 2.0, 750, "Pink"));
        spaces.add(factory.createUtilitySpace("Electric Company", 12, 150, 4, 75, 4.0));
        spaces.add(factory.createPropertySpace("States Avenue", 13, 140, 10, 70, 100, 2.0, 750, "Pink"));
        spaces.add(factory.createPropertySpace("Virginia Avenue", 14, 160, 12, 80, 100, 2.0, 900, "Pink"));
        spaces.add(factory.createStationSpace("Pennsylvania Railroad", 15, 200, 25, 100, 1.0));
        spaces.add(factory.createPropertySpace("St. James Place", 16, 180, 14, 90, 100, 2.0, 950, "Orange"));
        spaces.add(factory.createCardSpace("Community Chest", 17, CardType.COMMUNITY_CHEST));
        spaces.add(factory.createPropertySpace("Tennessee Avenue", 18, 180, 14, 90, 100, 2.0, 950, "Orange"));
        spaces.add(factory.createPropertySpace("New York Avenue", 19, 200, 16, 100, 100, 2.0, 1000, "Orange"));

        // Nemokamas parkingas
        spaces.add(factory.createFreeParkingSpace("Free Parking", 20));

        // Trecias ketvirtis
        spaces.add(factory.createPropertySpace("Kentucky Avenue", 21, 220, 18, 110, 150, 2.0, 1050, "Red"));
        spaces.add(factory.createCardSpace("Chance", 22, CardType.CHANCE));
        spaces.add(factory.createPropertySpace("Indiana Avenue", 23, 220, 18, 110, 150, 2.0, 1050, "Red"));
        spaces.add(factory.createPropertySpace("Illinois Avenue", 24, 240, 20, 120, 150, 2.0, 1100, "Red"));
        spaces.add(factory.createStationSpace("B. & O. Railroad", 25, 200, 25, 100, 1.0));
        spaces.add(factory.createPropertySpace("Atlantic Avenue", 26, 260, 22, 130, 150, 2.0, 1150, "Yellow"));
        spaces.add(factory.createPropertySpace("Ventnor Avenue", 27, 260, 22, 130, 150, 2.0, 1150, "Yellow"));
        spaces.add(factory.createUtilitySpace("Water Works", 28, 150, 4, 75, 4.0));
        spaces.add(factory.createPropertySpace("Marvin Gardens", 29, 280, 24, 140, 150, 2.0, 1200, "Yellow"));

        // Kalejimas (eiti i kalejima)
        spaces.add(factory.createGoToJailSpace("Go To Jail", 30));

        // Paskutinis ketvirtis
        spaces.add(factory.createPropertySpace("Pacific Avenue", 31, 300, 26, 150, 200, 2.0, 1275, "Green"));
        spaces.add(factory.createPropertySpace("North Carolina Avenue", 32, 300, 26, 150, 200, 2.0, 1275, "Green"));
        spaces.add(factory.createCardSpace("Community Chest", 33, CardType.COMMUNITY_CHEST));
        spaces.add(factory.createPropertySpace("Pennsylvania Avenue", 34, 320, 28, 160, 200, 2.0, 1400, "Green"));
        spaces.add(factory.createStationSpace("Short Line Railroad", 35, 200, 25, 100, 1.0));
        spaces.add(factory.createCardSpace("Chance", 36, CardType.CHANCE));
        spaces.add(factory.createPropertySpace("Park Place", 37, 350, 35, 175, 200, 2.0, 1500, "DarkBlue"));
        spaces.add(factory.createTaxSpace("Luxury Tax", 38, 100));
        spaces.add(factory.createPropertySpace("Boardwalk", 39, 400, 50, 200, 200, 2.0, 2000, "DarkBlue"));
    }

    public List<Space> getSpaces() {
        return spaces;
    }
    
    public Space getSpace(int index) {
        return spaces.get(index % spaces.size());
    }
}
