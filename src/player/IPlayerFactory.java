package player;

public interface IPlayerFactory {
    Player createPlayer(String name, int startingMoney, int colorRGB);
}
