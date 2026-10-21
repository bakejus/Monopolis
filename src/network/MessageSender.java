package network;

import enums.MessageType;

public interface MessageSender {
    void sendStart();
    void sendAddBot();
    void sendRoll();
    void sendBuyDecision(boolean wantsToBuy);
    void sendPropertyAction(MessageType action, int spaceIndex);
}
