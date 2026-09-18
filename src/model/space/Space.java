package model.space;

public abstract class Space {
    private final String name;
    private final int boardIndex;

    public Space(String name, int boardIndex) {
        this.name = name;
        this.boardIndex = boardIndex;
    }
}
