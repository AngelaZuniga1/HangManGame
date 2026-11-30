package com.example.hangmangame.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class HangmanModel {
    public static final int MAX_ERRORS = 6;

    private String playerName;
    private String secretWord;
    private final Set<Character> triedLetters;
    private int errors;
    private boolean gameActive;
    private boolean won;

    public HangmanModel() {
        this.triedLetters = new LinkedHashSet<>();
        this.gameActive = false;
    }

    public String validatePlayerName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "El nombre del jugador no puede estar vacío.";
        }
        if (name.contains(",")) {
            return "El nombre del jugador no puede incluir comas (,).";
        }
        return null; // Nombre válido
    }

    public void startNewGame(String playerName, String secretWord) {
        this.playerName = playerName.trim();
        this.secretWord = secretWord.toLowerCase();
        this.triedLetters.clear();
        this.errors = 0;
        this.gameActive = true;
        this.won = false;
    }

    public String processLetter(char rawChar) {
        if (!gameActive) {
            return null;
        }

        char letter = Character.toLowerCase(rawChar);

        if (!((letter >= 'a' && letter <= 'z') || letter == 'ñ')) {
            return "Dato inválido: ingresa solo letras.";
        }

        if (triedLetters.contains(letter)) {
            return "La letra '" + letter + "' ya fue probada. Tus intentos se conservan.";
        }

        triedLetters.add(letter);

        if (secretWord.indexOf(letter) >= 0) {
            if (isWordFullyRevealed()) {
                this.won = true;
                this.gameActive = false;
                return "Victoria. Descubriste la palabra: " + secretWord;
            }
            return "Acierto: la letra '" + letter + "' está en la palabra.";
        } else {
            errors++;
            if (errors >= MAX_ERRORS) {
                this.won = false;
                this.gameActive = false;
                return "Derrota. La palabra secreta era: " + secretWord;
            }
            return "Fallo: la letra '" + letter + "' no está en la palabra.";
        }
    }

    private boolean isWordFullyRevealed() {
        for (char c : secretWord.toCharArray()) {
            if (!triedLetters.contains(c)) {
                return false;
            }
        }
        return true;
    }

    // Métodos (Controlador/Vista) para consultar el estado
    public String getPlayerName() { return playerName; }
    public String getSecretWord() { return secretWord; }
    public Set<Character> getTriedLetters() { return Collections.unmodifiableSet(triedLetters); }
    public int getErrors() { return errors; }
    public int getRemainingAttempts() { return MAX_ERRORS - errors; }
    public boolean isGameActive() { return gameActive; }
    public boolean isWon() { return won; }
    public String getResultText() { return won ? "Victoria" : "Derrota"; }
}