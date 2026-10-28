package player;

public class StandardPlayerFactory implements IPlayerFactory {
    @Override
    public Player createHumanPlayer(String name, int colorRGB) {
        return new StandardHumanPlayer(name, colorRGB);
    }

    @Override
    public Player createBotPlayer(String name, int colorRGB) {
        return new StandardBotPlayer(name, colorRGB);
    }
}
