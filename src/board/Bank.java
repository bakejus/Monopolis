package board;
import economy.IAccount;
import java.io.Serializable;

public class Bank implements IAccount, Serializable {
    private int housesCount;
    private int hotelsCount;

    @Override
    public String getName() { return "Bank"; }

    @Override
    public int getMoney() { return Integer.MAX_VALUE; }

    @Override
    public void deposit(int amount) { }

    @Override
    public void withdraw(int amount) { }

    @Override
    public void absorbAssetsOf(IAccount debtor, Board board) {
        for (Space space : board.getSpaces()) {
            if (space.getStrategy() instanceof PropertyStrategy property && property.getOwner() == debtor) {
                property.setOwner(null);
                property.setMortgaged(false);
            }
        }
    }
}
