package economy;

import enums.PaymentResult;

public abstract class Payment {
    protected final IAccount sender;
    protected final IAccount receiver;
    protected final int amount;
    protected final String reason;

    protected Payment(IAccount sender, IAccount receiver, int amount, String reason) {
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
        this.reason = reason;
    }

    public abstract PaymentResult process();

    protected void transfer(int sum) {
        sender.withdraw(sum);
        receiver.deposit(sum);
    }
}
