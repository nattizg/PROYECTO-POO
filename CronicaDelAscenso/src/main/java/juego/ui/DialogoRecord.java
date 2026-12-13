package juego.ui;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import juego.nucleo.Colores;
import juego.nucleo.Recursos;

/**
 * Cuadro de diálogo con estilo floral que pide el nombre cuando la jugadora entra al Top 10.
 * Es modal: el juego queda en espera hasta que se guarda (o se cancela con ESC).
 */
public class DialogoRecord {

    private static final int ANCHO = 440;
    private static final int ALTO = 320;

    private String nombre = "Lyra";
    private final Stage dialogo = new Stage();
    private final TextField campo = new TextField("Lyra");
    private final AnimationTimer animador;

    private DialogoRecord(Window padre, final int puntos) {
        dialogo.initStyle(StageStyle.UNDECORATED);
        dialogo.initModality(Modality.APPLICATION_MODAL);
        if (padre != null) {
            dialogo.initOwner(padre);
            dialogo.setX(padre.getX() + (padre.getWidth() - ANCHO) / 2);      // centrado sobre la ventana del juego
            dialogo.setY(padre.getY() + (padre.getHeight() - ALTO) / 2);
        }
        dialogo.setTitle("Nuevo récord");
        dialogo.setResizable(false);

        // Fondo pintado con Canvas (se anima mientras el diálogo está abierto)
        final Canvas lienzo = new Canvas(ANCHO, ALTO);
        animador = new AnimationTimer() {
            @Override
            public void handle(long ahora) {
                pintar(lienzo.getGraphicsContext2D(), puntos);
            }
        };

        campo.setFont(EstiloFloral.CAMPO);
        campo.setAlignment(Pos.CENTER);
        campo.setStyle("-fx-background-color: #FFF5DE; -fx-text-fill: #102C1E;"
                + " -fx-border-color: #FF9EC8; -fx-border-width: 2; -fx-border-radius: 6; -fx-background-radius: 6;"
                + " -fx-padding: 2 6 2 6; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;"
                + " -fx-highlight-fill: #E0568F; -fx-highlight-text-fill: #FFF5DE;");
        campo.setLayoutX(110);
        campo.setLayoutY(168);
        campo.setPrefSize(220, 38);
        campo.setMinSize(220, 38);
        campo.setMaxSize(220, 38);
        campo.setOnAction(e -> guardar());                                      // ENTER = botón por defecto

        BotonFloral guardar = new BotonFloral("Guardar en el salón", this::guardar);
        guardar.setLayoutX(120);
        guardar.setLayoutY(228);

        Pane contenido = new Pane(lienzo, campo, guardar);
        contenido.setPrefSize(ANCHO, ALTO);
        Scene escena = new Scene(contenido, ANCHO, ALTO);
        escena.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {                                // ESC cancela (queda el nombre por defecto)
                e.consume();
                dialogo.close();
            }
        });
        dialogo.setScene(escena);
        dialogo.setOnShown(e -> {
            animador.start();
            Platform.runLater(() -> {
                campo.requestFocus();
                campo.selectAll();
            });
        });
        dialogo.setOnHidden(e -> animador.stop());
    }

    private void guardar() {
        String t = campo.getText().trim();
        nombre = t.isEmpty() ? "Lyra" : t;
        dialogo.close();
    }

    private static void pintar(GraphicsContext g, int puntos) {
        g.drawImage(Recursos.get("fondo_records"), 0, 0, ANCHO, ALTO);
        g.setFill(Colores.rgba(10, 24, 18, 120));
        g.fillRect(0, 0, ANCHO, ALTO);
        EstiloFloral.petalosFlotantes(g, System.nanoTime() / 1e9, ANCHO, ALTO);
        EstiloFloral.panel(g, 8, 8, ANCHO - 16, ALTO - 16);
        EstiloFloral.textoCentrado(g, "¡Nuevo récord floral!", ANCHO / 2, 74, EstiloFloral.SUBTITULO, EstiloFloral.DORADO);
        EstiloFloral.textoCentrado(g, "Puntaje: " + puntos, ANCHO / 2, 104, EstiloFloral.TEXTO_GRANDE, EstiloFloral.CREMA);
        EstiloFloral.divisor(g, ANCHO / 2, 118, 260);
        EstiloFloral.textoCentrado(g, "Escribe tu nombre, Guardiana:", ANCHO / 2, 152, EstiloFloral.TEXTO, EstiloFloral.SALVIA);
    }

    /** Muestra el diálogo (bloquea hasta cerrarse) y devuelve el nombre escrito. Debe llamarse desde el hilo de JavaFX. */
    public static String pedirNombre(Window padre, int puntos) {
        DialogoRecord d = new DialogoRecord(padre, puntos);
        d.dialogo.showAndWait();
        return d.nombre;
    }

    /** Botón en forma de píldora rosa con una flor dorada. */
    private static class BotonFloral extends Canvas {

        private final String texto;
        private boolean encima;

        BotonFloral(String texto, final Runnable accion) {
            super(200, 42);
            this.texto = texto;
            setFocusTraversable(true);
            setOnMouseEntered(e -> { encima = true; dibujar(); });
            setOnMouseExited(e -> { encima = false; dibujar(); });
            setOnMouseClicked(e -> accion.run());
            setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                    e.consume();
                    accion.run();
                }
            });
            focusedProperty().addListener((obs, antes, ahora) -> dibujar());
            dibujar();
        }

        private void dibujar() {
            GraphicsContext g = getGraphicsContext2D();
            double w = getWidth(), h = getHeight();
            g.clearRect(0, 0, w, h);
            g.setFill(encima || isFocused() ? EstiloFloral.DORADO : EstiloFloral.ROSA);
            g.fillRoundRect(0, 0, w, h, h, h);
            g.setStroke(EstiloFloral.CREMA);
            g.strokeRoundRect(1, 1, w - 3, h - 3, h, h);
            EstiloFloral.flor(g, 22, h / 2.0, 8, EstiloFloral.CREMA, EstiloFloral.ROSA_OSCURO);
            g.setFont(EstiloFloral.BOTON);
            g.setFill(EstiloFloral.VERDE_PROFUNDO);
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.CENTER);
            g.fillText(texto, w / 2.0, h / 2.0);
        }
    }
}
