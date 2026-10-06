package network;

public interface MessageSender {
    void sendStart();
    void sendRoll();
    void sendBuyDecision(boolean wantsToBuy);
}
