package board;

import java.io.Serializable;

public abstract class Space implements Serializable {
    protected final String name;
    protected final int boardIndex;

    public Space(String name, int boardIndex) {
        this.name = name;
        this.boardIndex = boardIndex;
    }

    public String getName() { 
        return name; 
    }
    
    public int getBoardIndex() { 
        return boardIndex; 
    }
}
