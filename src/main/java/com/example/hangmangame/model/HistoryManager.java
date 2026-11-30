package com.example.hangmangame.model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Guarda y lee el historial de partidas en un archivo de texto.
 * Cada línea tiene el formato: nombre,palabra,resultado,errores.
 */
public class HistoryManager {
    private final Path filePath;

    public HistoryManager(String path) {
        this.filePath = Paths.get(path);
    }

    /**
     * Agrega una partida al final del historial sin borrar las anteriores.
     */
    public void saveRecord(String playerName, String secretWord, String result, int errors) throws IOException {
        String line = playerName + "," + secretWord + "," + result + "," + errors;
        // El segundo argumento en true abre el archivo en modo append.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile(), true))) {
            writer.write(line);
            writer.newLine();
        }
    }

    /**
     * Devuelve las líneas del historial, o null si el archivo aún no existe.
     * El controlador usa ese null para mostrar "No hay partidas guardadas".
     */
    public List<String> readHistory() throws IOException {
        if (!Files.exists(filePath)) {
            return null;
        }
        return Files.readAllLines(filePath);
    }
}
