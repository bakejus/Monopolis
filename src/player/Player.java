package player;
import java.io.Serializable;

public abstract class Player implements Serializable {
    private final String name;
    private int colorRGB;
    private int money;
    private int position;
    private int jailTimeLeft;
    private int getOutOfJailFreeCards;
    private boolean isInJail;
    private boolean isBankrupt;

    public Player(String name, int startingMoney) {
        this.name = name;
        this.money = startingMoney;
        this.position = 0;
        this.jailTimeLeft = 0;
        this.getOutOfJailFreeCards = 0;
        this.isInJail = false;
        this.isBankrupt = false;
    }

    public String getName() { return name; }
    public int getColorRGB() { return colorRGB; }
    public void setColorRGB(int colorRGB) { this.colorRGB = colorRGB; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
}
