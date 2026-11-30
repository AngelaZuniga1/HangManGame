package com.example.hangmangame.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Estado y reglas de una partida de ahorcado.
 * La vista y el controlador solo consultan este estado; aquí se decide qué ocurre en cada jugada.
 */
public class HangmanModel {
    // Errores permitidos antes de perder.
    public static final int MAX_ERRORS = 6;

    private String playerName;
    private String secretWord;
    // Se usa LinkedHashSet para conservar el orden en que se probaron las letras y no repetirlas.
    private final Set<Character> triedLetters;
    private int errors;
    private boolean gameActive;
    private boolean won;

    public HangmanModel() {
        this.triedLetters = new LinkedHashSet<>();
        this.gameActive = false;
    }

    /**
     * Devuelve el mensaje de error si el nombre no sirve, o null si es válido.
     * Se rechazan nombres vacíos y nombres con comas porque el historial es un CSV.
     */
    public String validatePlayerName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "El nombre del jugador no puede estar vacío.";
        }
        if (name.contains(",")) {
            return "El nombre del jugador no puede incluir comas (,).";
        }
        return null;
    }

    /**
     * Inicia una partida nueva y descarta el estado anterior.
     * La palabra se guarda en minúsculas para comparar letras sin importar mayúsculas.
     */
    public void startNewGame(String playerName, String secretWord) {
        this.playerName = playerName.trim();
        this.secretWord = secretWord.toLowerCase();
        this.triedLetters.clear();
        this.errors = 0;
        this.gameActive = true;
        this.won = false;
    }

    /**
     * Procesa una letra y devuelve el mensaje que debe mostrarse al jugador.
     * No descuenta intentos si la letra es inválida o ya se había probado.
     * Devuelve null cuando no hay partida activa, para no seguir procesando teclas.
     */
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

    // Gana quien haya probado todas las letras que forman la palabra.
    private boolean isWordFullyRevealed() {
        for (char c : secretWord.toCharArray()) {
            if (!triedLetters.contains(c)) {
                return false;
            }
        }
        return true;
    }

    // Consultas de solo lectura para que el controlador actualice la vista.
    public String getPlayerName() { return playerName; }
    public String getSecretWord() { return secretWord; }
    public Set<Character> getTriedLetters() { return Collections.unmodifiableSet(triedLetters); }
    public int getErrors() { return errors; }
    public int getRemainingAttempts() { return MAX_ERRORS - errors; }
    public boolean isGameActive() { return gameActive; }
    public boolean isWon() { return won; }
    public String getResultText() { return won ? "Victoria" : "Derrota"; }
}
