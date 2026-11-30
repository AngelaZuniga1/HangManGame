package com.example.hangmangame.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Lee las palabras disponibles desde un archivo de texto, una por línea.
 */
public class WordRepository {
    private final Path filePath;
    private final Random random;

    public WordRepository(String path) {
        this.filePath = Paths.get(path);
        this.random = new Random();
    }

    /**
     * Devuelve una palabra al azar en minúsculas.
     * Lanza IOException si el archivo no existe, no se puede leer o no tiene palabras,
     * para que el controlador muestre el motivo al jugador.
     */
    public String getRandomWord() throws IOException {
        if (!Files.exists(filePath)) {
            throw new IOException("No se encontró el archivo palabras.txt.");
        }
        if (!Files.isReadable(filePath)) {
            throw new IOException("No se puede leer el archivo palabras.txt.");
        }

        // Se ignoran líneas vacías o con solo espacios.
        List<String> words = Files.readAllLines(filePath).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());

        if (words.isEmpty()) {
            throw new IOException("El archivo palabras.txt está vacío.");
        }

        return words.get(random.nextInt(words.size())).toLowerCase();
    }
}
