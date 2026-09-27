package network;

import java.io.Serializable;
import enums.MessageType;

public class Message implements Serializable {
    private MessageType type;
    private Object payload;

    public Message(MessageType type, Object payload) {
        this.type = type;
        this.payload = payload;
    }

    public MessageType getType() { return type; }
    public Object getPayload() { return payload; }
}
