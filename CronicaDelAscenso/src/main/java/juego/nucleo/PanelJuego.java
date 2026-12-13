package juego.nucleo;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import juego.logica.Partida;
import juego.puntuacion.GestorPuntuaciones;
import juego.ui.DialogoRecord;
import juego.ui.Pantallas;

public class PanelJuego extends Canvas {

    private final Stage ventana;
    private final AnimationTimer reloj;
    private final Teclado teclado = new Teclado();
    private final Partida partida = new Partida(teclado);
    private final GestorPuntuaciones puntuaciones = new GestorPuntuaciones();

    private EstadoJuego estado = EstadoJuego.MENU;
    private int opcionMenu = 0;
    private double tiempo;              
    private double enEstado;            
    private long ultimoCuadro = -1;

    private int posicionRecord = 0;     
    private boolean recordResuelto;

    public PanelJuego(Stage ventana) {
        super(Configuracion.VENTANA_ANCHO, Configuracion.VENTANA_ALTO);
        this.ventana = ventana;
        this.reloj = new AnimationTimer() {
            @Override
            public void handle(long ahora) {
                cuadro(ahora);
            }
        };
    }

    public void instalarTeclado(Scene escena) {
        teclado.instalar(escena);
    }

    public void iniciar() {
        ultimoCuadro = -1;
        reloj.start();
        requestFocus();
    }

    private void cuadro(long ahora) {
        if (ultimoCuadro < 0) {             
            ultimoCuadro = ahora;
            pintar();
            return;
        }
        double dt = (ahora - ultimoCuadro) / 1e9;
        ultimoCuadro = ahora;
        if (dt > 0.05) dt = 0.05;           
        tiempo += dt;
        enEstado += dt;

        actualizar(dt);
        pintar();
    }

    private void cambiarEstado(EstadoJuego nuevo) {
        estado = nuevo;
        enEstado = 0;
        teclado.limpiar();
    }

    private void actualizar(double dt) {
        if (teclado.fuePulsada(KeyCode.M)) {
            Sonido.alternar();
        }
        switch (estado) {
            case MENU:
                actualizarMenu();
                break;
            case INSTRUCCIONES:
            case RECORDS:
                if (teclado.fuePulsada(KeyCode.ENTER, KeyCode.ESCAPE)) {
                    cambiarEstado(EstadoJuego.MENU);
                }
                break;
            case CAMBIO_NIVEL:
                if (enEstado > 0.5 && teclado.fuePulsada(KeyCode.ENTER, KeyCode.SPACE)) {
                    cambiarEstado(EstadoJuego.JUGANDO);
                }
                break;
            case JUGANDO:
                actualizarJuego(dt);
                break;
            case PAUSA:
                if (teclado.fuePulsada(KeyCode.P, KeyCode.ENTER) || teclado.fuePulsada(KeyCode.ESCAPE)) {
                    cambiarEstado(EstadoJuego.JUGANDO);
                } else if (teclado.fuePulsada(KeyCode.Q)) {
                    cambiarEstado(EstadoJuego.MENU);
                }
                break;
            case GAME_OVER:
            case VICTORIA:
                actualizarFin();
                break;
            default:
                break;
        }
    }

    private void actualizarMenu() {
        if (teclado.fuePulsada(KeyCode.UP, KeyCode.W)) {
            opcionMenu = (opcionMenu + Pantallas.OPCIONES_MENU.length - 1) % Pantallas.OPCIONES_MENU.length;
        }
        if (teclado.fuePulsada(KeyCode.DOWN, KeyCode.S)) {
            opcionMenu = (opcionMenu + 1) % Pantallas.OPCIONES_MENU.length;
        }
        if (teclado.fuePulsada(KeyCode.ENTER, KeyCode.SPACE)) {
            switch (opcionMenu) {
                case 0:
                    partida.nuevaPartida();
                    posicionRecord = 0;
                    recordResuelto = false;
                    cambiarEstado(EstadoJuego.CAMBIO_NIVEL);
                    break;
                case 1:
                    cambiarEstado(EstadoJuego.INSTRUCCIONES);
                    break;
                case 2:
                    puntuaciones.cargar();
                    cambiarEstado(EstadoJuego.RECORDS);
                    break;
                default:
                    Platform.exit();
                    System.exit(0);
            }
        }
    }

    private void actualizarJuego(double dt) {
        if (teclado.fuePulsada(KeyCode.P, KeyCode.ESCAPE)) {
            cambiarEstado(EstadoJuego.PAUSA);
            return;
        }
        partida.actualizar(dt);
        if (partida.getResultado() == Partida.Resultado.NIVEL_COMPLETO) {
            if (partida.esUltimoNivel()) {
                recordResuelto = false;
                cambiarEstado(EstadoJuego.VICTORIA);
            } else {
                partida.siguienteNivel();
                cambiarEstado(EstadoJuego.CAMBIO_NIVEL);
            }
        } else if (partida.getResultado() == Partida.Resultado.DERROTA) {
            recordResuelto = false;
            cambiarEstado(EstadoJuego.GAME_OVER);
        }
    }

    private void actualizarFin() {
        if (!recordResuelto && enEstado > 0.9) {
            recordResuelto = true;
            int puntos = partida.getPuntos();
            if (puntuaciones.calificaParaTop10(puntos)) {
                pedirNombreRecord(puntos);
                return;
            }
        }
        if (enEstado > 0.9 && teclado.fuePulsada(KeyCode.ENTER, KeyCode.ESCAPE)) {
            cambiarEstado(EstadoJuego.MENU);
        }
    }

    private void pedirNombreRecord(final int puntos) {
        reloj.stop();
        Platform.runLater(() -> {
            String nombre = DialogoRecord.pedirNombre(ventana, puntos);
            posicionRecord = puntuaciones.registrar(nombre, puntos);
            teclado.limpiar();
            ultimoCuadro = -1;               
            reloj.start();
            requestFocus();
        });
    }

    private void pintar() {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        switch (estado) {
            case MENU:
                Pantallas.menu(g, tiempo, opcionMenu);
                break;
            case INSTRUCCIONES:
                Pantallas.instrucciones(g, tiempo);
                break;
            case RECORDS:
                Pantallas.records(g, tiempo, puntuaciones.getRegistros(), 0);
                break;
            case CAMBIO_NIVEL:
                Pantallas.cambioNivel(g, tiempo, partida.getNivel(), partida.getPuntos(), partida.getJugador().getVidas());
                break;
            case JUGANDO:
            case PAUSA:
                partida.dibujar(g);
                Pantallas.hud(g, tiempo, partida, puntuaciones.getMejor());
                if (estado == EstadoJuego.PAUSA) {
                    Pantallas.pausa(g, tiempo);
                }
                break;
            case GAME_OVER:
                Pantallas.finDeJuego(g, tiempo, false, partida.getMotivoDerrota(), partida.getPuntos(), partida.getNivel(),
                        puntuaciones.getRegistros(), posicionRecord);
                break;
            case VICTORIA:
                Pantallas.finDeJuego(g, tiempo, true, "", partida.getPuntos(), partida.getNivel(),
                        puntuaciones.getRegistros(), posicionRecord);
                break;
            default:
                break;
        }
    }
}
