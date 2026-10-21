package economy;

import board.Board;

public interface IAccount {
    String getName();
    int getMoney();
    void deposit(int amount);
    void withdraw(int amount);

    void absorbAssetsOf(IAccount debtor, Board board);
}
