package model.space;

public class StartSpace extends Space{
    private final int passBonus;

    public StartSpace(String name, int boardIndex, int passBonus) {
        super(name, boardIndex);
        this.passBonus = passBonus;
    }
}
