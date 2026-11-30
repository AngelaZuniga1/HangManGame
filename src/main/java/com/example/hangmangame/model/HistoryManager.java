package com.example.hangmangame.model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class HistoryManager {
    private final Path filePath;

    public HistoryManager(String path) {
        this.filePath = Paths.get(path);
    }

    public void saveRecord(String playerName, String secretWord, String result, int errors) throws IOException {
        String line = playerName + "," + secretWord + "," + result + "," + errors;
        // 'true' activa el modo append para conservar las partidas anteriores
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile(), true))) {
            writer.write(line);
            writer.newLine();
        }
    }

    public List<String> readHistory() throws IOException {
        if (!Files.exists(filePath)) {
            return null; // Esto indica al controlador que aún no hay partidas guardadas
        }
        return Files.readAllLines(filePath);
    }
}
