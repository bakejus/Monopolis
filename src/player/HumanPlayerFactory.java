package player;

public class HumanPlayerFactory implements IPlayerFactory {
    @Override
    public Player createPlayer(String name, int startingMoney, int colorRGB) {
        return new HumanPlayer(name, startingMoney, colorRGB);
    }
}
