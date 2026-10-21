package economy;

import enums.PaymentResult;

public class OptionalPayment extends Payment {
    public OptionalPayment(IAccount sender, IAccount receiver, int amount, String reason) {
        super(sender, receiver, amount, reason);
    }

    @Override
    public PaymentResult process() {
        if (sender.getMoney() < amount) {
            return PaymentResult.REJECTED;
        }
        transfer(amount);
        return PaymentResult.OK;
    }
}
