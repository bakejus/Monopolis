package player;

public class BotPlayerFactory implements IPlayerFactory {
    @Override
    public Player createPlayer(String name, int startingMoney, int colorRGB) {
        return new BotPlayer(name, startingMoney, colorRGB);
    }
}
