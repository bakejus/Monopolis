package server;

import network.GameStateDTO;
import java.io.*;

public class GameMemento {
    private final byte[] serializedState;

    public GameMemento(GameStateDTO stateSnapshot) {
        this.serializedState = serialize(stateSnapshot);
    }

    public GameStateDTO getStateSnapshot() {
        return deserialize(serializedState);
    }

    private byte[] serialize(GameStateDTO dto) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(dto);
            return bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private GameStateDTO deserialize(byte[] data) {
        if (data == null) return null;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             ObjectInputStream in = new ObjectInputStream(bis)) {
            return (GameStateDTO) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}