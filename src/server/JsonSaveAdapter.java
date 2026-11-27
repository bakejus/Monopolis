package server;

import board.PropertySpaceStrategy;
import board.Space;
import network.GameStateDTO;
import player.Player;

public class JsonSaveAdapter implements IGameSaver {
    private final JsonFileWriter jsonWriter;
    private final String fileName;

    public JsonSaveAdapter(JsonFileWriter jsonWriter, String fileName) {
        this.jsonWriter = jsonWriter;
        this.fileName = fileName;
    }

    @Override
    public void save(GameStateDTO dto) {
        String jsonData = convertDtoToJson(dto);
        // Kviečiame Adaptee metodą
        jsonWriter.writeJsonToFile(fileName, jsonData);
    }

    private String convertDtoToJson(GameStateDTO dto) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"gameState\": \"").append(dto.state).append("\",\n");
        sb.append("  \"currentPlayerIndex\": ").append(dto.currentPlayerIndex).append(",\n");

        // 1. Žaidėjų sąrašas
        sb.append("  \"players\": [\n");
        if (dto.players != null) {
            for (int i = 0; i < dto.players.size(); i++) {
                Player p = dto.players.get(i);
                sb.append("    {\n");
                sb.append("      \"name\": \"").append(p.getName()).append("\",\n");
                sb.append("      \"money\": ").append(p.getMoney()).append(",\n");
                sb.append("      \"position\": ").append(p.getPosition()).append(",\n");
                sb.append("      \"inJail\": ").append(p.isInJail()).append("\n");
                sb.append("    }").append(i < dto.players.size() - 1 ? "," : "").append("\n");
            }
        }
        sb.append("  ],\n");

        // 2. Nupirktų langelių (nuosavybės) sąrašas
        sb.append("  \"ownedProperties\": [\n");
        boolean firstProp = true;
        if (dto.board != null && dto.board.getSpaces() != null) {
            for (Space s : dto.board.getSpaces()) {
                if (s != null && s.getStrategy() instanceof PropertySpaceStrategy) {
                    PropertySpaceStrategy prop = (PropertySpaceStrategy) s.getStrategy();
                    if (prop.getOwner() != null) {
                        if (!firstProp) {
                            sb.append(",\n");
                        }
                        sb.append("    {\n");
                        sb.append("      \"spaceName\": \"").append(s.getName()).append("\",\n");
                        sb.append("      \"owner\": \"").append(prop.getOwner().getName()).append("\",\n");
                        sb.append("      \"price\": ").append(prop.getPrice()).append("\n");
                        sb.append("    }");
                        firstProp = false;
                    }
                }
            }
        }
        sb.append("\n  ]\n");
        sb.append("}");

        return sb.toString();
    }
}