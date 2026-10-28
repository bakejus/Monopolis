package player;

public interface IPlayerFactory {
    Player createHumanPlayer(String name, int colorRGB);
    Player createBotPlayer(String name, int colorRGB);
}
