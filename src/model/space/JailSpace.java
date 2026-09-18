package model.space;

public class JailSpace extends Space {
    private final int bailCost;
    private final int duration;

    public JailSpace(String name, int boardIndex, int bailCost, int duration) {
        super(name, boardIndex);
        this.bailCost = bailCost;
        this.duration = duration;
    }
}
