package model.player;

public abstract class Player {
    private final String name;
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

}
