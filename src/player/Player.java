package player;
import board.Board;
import board.IPrototype;
import board.PropertySpaceStrategy;
import board.Space;
import economy.IAccount;
import enums.GameState;
import server.GameLogic;
import java.io.Serializable;

public abstract class Player implements Serializable, IAccount, IPrototype<Player>, Cloneable {
    private final String name;
    private int colorRGB;
    private int money;
    private int position;
    private int jailTimeLeft;
    private int getOutOfJailFreeCards;
    private boolean isInJail;
    private boolean isBankrupt;
    private String lastLogMessage = "";
    private int lastDiceRoll;

    public Player(String name, int startingMoney, int colorRGB) {
        this.name = name;
        this.colorRGB = colorRGB;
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

    // Pinigų valdymas
    public int getMoney() { return money; }

    @Override
    public void deposit(int amount) { this.money += amount; }

    @Override
    public void withdraw(int amount) { this.money -= amount; }

    @Override
    public void absorbAssetsOf(IAccount debtor, Board board) {
        for (Space space : board.getSpaces()) {
            if (space.getStrategy() instanceof PropertySpaceStrategy) {
                PropertySpaceStrategy property = (PropertySpaceStrategy) space.getStrategy();
                if (property.getOwner() == debtor) {
                    property.setOwner(this);
                }
            }
        }
        if (debtor instanceof Player) {
            Player bankrupt = (Player) debtor;
            getOutOfJailFreeCards += bankrupt.getGetOutOfJailFreeCards();
            bankrupt.setGetOutOfJailFreeCards(0);
        }
    }

    // Kalėjimo statusas ir laikas
    public boolean isInJail() { return isInJail; }
    public void setInJail(boolean inJail) { this.isInJail = inJail; }
    public int getJailTimeLeft() { return jailTimeLeft; }
    public void setJailTimeLeft(int jailTimeLeft) { this.jailTimeLeft = jailTimeLeft; }

    // „Išeik iš kalėjimo nemokamai“ kortelių valdymas
    public int getGetOutOfJailFreeCards() { return getOutOfJailFreeCards; }
    public void setGetOutOfJailFreeCards(int count) { this.getOutOfJailFreeCards = count; }

    // Bankroto statusas
    public boolean isBankrupt() { return isBankrupt; }
    public void setBankrupt(boolean bankrupt) { this.isBankrupt = bankrupt; }

    public String getLastLogMessage() { return lastLogMessage; }
    public void setLastLogMessage(String lastLogMessage) { this.lastLogMessage = lastLogMessage; }

    public int getLastDiceRoll() { return lastDiceRoll; }
    public void setLastDiceRoll(int lastDiceRoll) { this.lastDiceRoll = lastDiceRoll; }

    public final String playTurn(GameLogic gameLogic) {
        String result = gameLogic.rollDice();
        if (isAutomaticTurn() && gameLogic.getGameState() == GameState.WAITING_FOR_BUY) {
            gameLogic.handleBuyDecision(makeDecision());
        }
        return result;
    }

    protected abstract boolean makeDecision();

    protected boolean isAutomaticTurn() {
        return false;
    }

    public final boolean playsAutomatically() {
        return isAutomaticTurn();
    }

    @Override
    public Player copy() {
        try {
            return (Player) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}