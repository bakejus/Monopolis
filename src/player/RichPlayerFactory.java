package player;

public class RichPlayerFactory implements IPlayerFactory {
    @Override
    public Player createHumanPlayer(String name, int colorRGB) {
        return new RichHumanPlayer(name, colorRGB);
    }

    @Override
    public Player createBotPlayer(String name, int colorRGB) {
        return new RichBotPlayer(name, colorRGB);
    }
}
