package server;

import java.io.FileWriter;
import java.io.IOException;

public class JsonFileWriter {

    // Specifinis metodas, priimantis tik failo kelią ir jau paruoštą JSON tekstą
    public void writeJsonToFile(String filePath, String jsonContent) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(jsonContent);
            System.out.println("Žaidimas sėkmingai išsaugotas į: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}