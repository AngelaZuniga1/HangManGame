package com.example.hangmangame.controller;

import com.example.hangmangame.model.HangmanModel;
import com.example.hangmangame.model.HistoryManager;
import com.example.hangmangame.model.WordRepository;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Controlador: conecta los eventos de la vista (FXML) con la lógica del modelo.
 * La lógica del juego vive en el modelo; aquí solo se manejan eventos y se actualiza la vista.
 */
public class HangmanController {

    // Controles de la vista, inyectados por FXML.
    @FXML private TextField txtNombre;
    @FXML private Button btnNuevaPartida;
    @FXML private HBox boxCasillas;
    @FXML private Label lblInstruccion;
    @FXML private Label lblIntentos;
    @FXML private Label lblMensaje;
    @FXML private Button btnHistorial;
    @FXML private TextArea txtHistorial;

    // Modelo del juego y persistencia.
    private final HangmanModel modelo = new HangmanModel();
    private final WordRepository wordRepo = new WordRepository("palabras.txt");
    private final HistoryManager history = new HistoryManager("historial.txt");

    @FXML
    public void initialize() {
        txtHistorial.setVisible(false);
        txtHistorial.setManaged(false);
        lblMensaje.setText(" ");
        lblIntentos.setText("Intentos restantes: " + HangmanModel.MAX_ERRORS + " de " + HangmanModel.MAX_ERRORS);

        // En initialize() la escena todavía no está adjunta (FXML la asigna después),
        // así que la captura de teclado se registra cuando la escena ya existe.
        Platform.runLater(() -> {
            Scene scene = lblMensaje.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
            }
        });
    }

    @FXML
    private void onNuevaPartida() {
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();

        String errorNombre = modelo.validatePlayerName(nombre);
        if (errorNombre != null) {
            mostrarMensaje(errorNombre, true);
            return;
        }

        String palabra;
        try {
            palabra = wordRepo.getRandomWord();
        } catch (IOException e) {
            // No se pudo leer palabras.txt: se informa y se deja reintentar con Nueva partida.
            mostrarMensaje(e.getMessage(), true);
            return;
        }

        modelo.startNewGame(nombre, palabra);

        // Durante la partida el nombre y el botón quedan bloqueados; se rehabilitan al terminar.
        txtNombre.setDisable(true);
        btnNuevaPartida.setDisable(true);
        txtHistorial.setVisible(false);
        txtHistorial.setManaged(false);
        mostrarMensaje(" ", false);
        actualizarCasillas();
        actualizarIntentos();
    }

    @FXML
    private void onVerHistorial() {
        txtHistorial.setVisible(true);
        txtHistorial.setManaged(true);

        try {
            List<String> registros = history.readHistory();
            if (registros == null || registros.isEmpty()) {
                txtHistorial.setText("No hay partidas guardadas.");
            } else {
                txtHistorial.setText(String.join("\n", registros));
            }
        } catch (IOException e) {
            txtHistorial.setText("Error al leer el historial: " + e.getMessage());
        }
    }

    private void onKeyPressed(KeyEvent event) {
        if (!modelo.isGameActive()) {
            return;
        }

        // getText() devuelve el carácter real tecleado, lo que también permite enviar
        // números y símbolos al modelo para que informe "Dato inválido".
        String texto = event.getText();
        if (texto != null && texto.length() == 1) {
            char c = texto.charAt(0);
            if (!Character.isWhitespace(c) && !Character.isISOControl(c)) {
                procesarLetra(c);
                event.consume();
            }
        }
    }

    private void procesarLetra(char letra) {
        String mensaje = modelo.processLetter(letra);
        if (mensaje != null) {
            mostrarMensaje(mensaje, false);
        }
        actualizarCasillas();
        actualizarIntentos();

        if (!modelo.isGameActive()) {
            finalizarPartida();
        }
    }

    private void finalizarPartida() {
        // La guía pide revelar la palabra secreta al ganar y al perder.
        revelarPalabra();

        // El historial se guarda una sola vez, justo cuando la partida termina.
        try {
            history.saveRecord(modelo.getPlayerName(), modelo.getSecretWord(),
                    modelo.getResultText(), modelo.getErrors());
        } catch (IOException e) {
            // Si falla el guardado, el resultado de la partida debe seguir visible.
            lblMensaje.setText(lblMensaje.getText() + "\nError al guardar historial: " + e.getMessage());
        }

        // Se permite iniciar otra partida.
        txtNombre.setDisable(false);
        btnNuevaPartida.setDisable(false);
        txtNombre.clear();
        txtNombre.requestFocus();
    }

    private void actualizarCasillas() {
        boxCasillas.getChildren().clear();
        String visible = buildVisibleWord(modelo.getSecretWord(), modelo.getTriedLetters());
        if (visible.isEmpty()) {
            return;
        }
        for (String token : visible.split(" ")) {
            boxCasillas.getChildren().add(crearCasilla(token));
        }
    }

    private void revelarPalabra() {
        boxCasillas.getChildren().clear();
        String palabra = modelo.getSecretWord();
        if (palabra == null || palabra.isEmpty()) {
            return;
        }
        for (char c : palabra.toCharArray()) {
            boxCasillas.getChildren().add(crearCasilla(String.valueOf(c)));
        }
    }

    private void actualizarIntentos() {
        lblIntentos.setText("Intentos restantes: " + modelo.getRemainingAttempts()
                + " de " + HangmanModel.MAX_ERRORS);
    }

    private Label crearCasilla(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-min-width: 30; -fx-alignment: center;");
        return lbl;
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #d32f2f;" : "-fx-text-fill: #555555;");
    }

    /**
     * Arma la palabra visible: letras ya probadas se muestran, el resto como '_'.
     * Ejemplo: "palabra" con {'a'} -> "_ a _ a _ _ a".
     */
    static String buildVisibleWord(String palabra, Set<Character> probadas) {
        if (palabra == null || palabra.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabra.length(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            char c = palabra.charAt(i);
            sb.append(probadas.contains(c) ? c : '_');
        }
        return sb.toString();
    }
}
