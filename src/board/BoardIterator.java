package board;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class BoardIterator implements Iterator<Space> {
    private final Board board;
    private int index;

    public BoardIterator(Board board) {
        this.board = board;
        this.index = 0;
    }

    @Override
    public boolean hasNext() {
        return index < board.getSpaces().size();
    }

    @Override
    public Space next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return board.getSpace(index++);
    }
}
