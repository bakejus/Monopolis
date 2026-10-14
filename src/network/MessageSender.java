package network;

public interface MessageSender {
    void sendStart();
    void sendAddBot();
    void sendRoll();
    void sendBuyDecision(boolean wantsToBuy);
}
