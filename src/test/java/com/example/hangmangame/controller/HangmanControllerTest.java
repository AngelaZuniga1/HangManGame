package com.example.hangmangame.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de la lógica de presentación del controlador.
 * No requieren JavaFX ni Toolkit: corren en VS Code, IntelliJ y mvn test.
 */
class HangmanControllerTest {

    @Test
    @DisplayName("Sin letras probadas -> todas ocultas")
    void palabraOculta() {
        assertEquals("_ _ _ _", HangmanController.buildVisibleWord("casa", Set.of()));
    }

    @Test
    @DisplayName("Letra acertada -> se revela en todas sus posiciones")
    void letraReveladaEnTodasLasPosiciones() {
        // Ejemplo de la guía: "palabra" con 'a' -> "_ a _ a _ _ a"
        assertEquals("_ a _ a _ _ a", HangmanController.buildVisibleWord("palabra", Set.of('a')));
    }

    @Test
    @DisplayName("Letra repetida revelada en cada aparición")
    void letraRepetida() {
        assertEquals("_ a _ a", HangmanController.buildVisibleWord("casa", Set.of('a')));
    }

    @Test
    @DisplayName("Todas las letras probadas -> palabra completa")
    void palabraCompleta() {
        assertEquals("c a s a", HangmanController.buildVisibleWord("casa", Set.of('c', 'a', 's')));
    }

    @Test
    @DisplayName("Palabra nula o vacía -> cadena vacía")
    void palabraVacia() {
        assertEquals("", HangmanController.buildVisibleWord(null, Set.of()));
        assertEquals("", HangmanController.buildVisibleWord("", Set.of('a')));
    }
}