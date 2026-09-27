package board;
import java.io.Serializable;

public class FreeParkingSpace extends Space implements Serializable {
    public FreeParkingSpace(String name, int boardIndex) {
        super(name, boardIndex);
    }
}
