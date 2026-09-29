package board;

import enums.CardType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Board implements Serializable {
    private List<Space> spaces;

    public Board() {
        spaces = new ArrayList<>();
        initializeRandomBoard();
    }

    private void initializeRandomBoard() {
        spaces.add(new Space("Start", 0, new StartStrategy(200)));

        Random rand = new Random();
        for (int i = 1; i < 40; i++) {
            int type = rand.nextInt(5);
            switch (type) {
                case 0:
                    spaces.add(new Space("Property " + i, i,
                            new Property(100, 10, 50, 50, 2.0, 250, "Blue")
                    ));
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

    public List<Space> getSpaces() {
        return spaces;
    }
    
    public Space getSpace(int index) {
        return spaces.get(index % spaces.size());
    }
}
