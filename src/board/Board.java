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
        spaces.add(new StartStrategy("Start", 0, 200));
        
        Random rand = new Random();
        for (int i = 1; i < 40; i++) {
            int type = rand.nextInt(5);
            switch (type) {
                case 0:
                    spaces.add(new Property("Property " + i, i, 100, 10, 50, false, 0, 50, 2.0, 100, false, "Blue"));
                    break;
                case 1:
                    spaces.add(new TaxStrategy("Tax " + i, i, 50));
                    break;
                case 2:
                    spaces.add(new CardStrategy("Chance", i, CardType.CHANCE));
                    break;
                case 3:
                    spaces.add(new JailStrategy("Jail / Visiting", i, 50, 3));
                    break;
                case 4:
                    spaces.add(new FreeParkingStrategy("Free Parking", i));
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
