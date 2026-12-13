package juego.ui;

import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import juego.logica.Partida;
import juego.mapa.DatosNivel;
import juego.nucleo.Colores;
import juego.nucleo.Configuracion;
import juego.nucleo.Recursos;
import juego.nucleo.Sonido;
import juego.puntuacion.Registro;

/** Dibujo de todas las pantallas del juego (menú, instrucciones, HUD, récords, cambio de nivel, fin). */
public final class Pantallas {

    private static final int W = Configuracion.VENTANA_ANCHO;
    private static final int H = Configuracion.VENTANA_ALTO;
    public static final String[] OPCIONES_MENU = {"Comenzar ascenso", "Cómo jugar", "Salón de las flores", "Salir"};

    private Pantallas() { }

    // ================================================================== MENÚ PRINCIPAL
    public static void menu(GraphicsContext g, double t, int seleccion) {
        EstiloFloral.fondo(g, "fondo_menu", W, H, 70);
        EstiloFloral.petalosFlotantes(g, t, W, H);
        EstiloFloral.bordeSuperior(g, W, 70);

        EstiloFloral.tituloBrillante(g, "Crónica del Ascenso", W / 2, 118, EstiloFloral.TITULO, EstiloFloral.CREMA, EstiloFloral.ROSA);
        EstiloFloral.textoCentrado(g, "El Jardín de Cristal y Flores", W / 2, 156, EstiloFloral.SUBTITULO, EstiloFloral.DORADO);
        EstiloFloral.divisor(g, W / 2, 174, 420);

        // Lyra grande flotando a la izquierda, rodeada de flores
        int bob = (int) (Math.sin(t * 2.2) * 8);
        int lx = 50, ly = 250 + bob;
        g.setFill(new RadialGradient(0, 0, lx + 125, ly + 125, 170, false, CycleMethod.NO_CYCLE,
                new Stop(0, Colores.rgba(255, 190, 235, 90)), new Stop(1, Colores.rgba(255, 190, 235, 0))));
        g.fillOval(lx - 45, ly - 45, 340, 340);
        EstiloFloral.sprite(g, (((int) (t * 6)) % 2 == 0) ? "lyra_0" : "lyra_1", lx, ly, 5.0);
        for (int i = 0; i < 6; i++) {
            double a = t * 0.8 + i * Math.PI / 3;
            EstiloFloral.flor(g, lx + 125 + Math.cos(a) * 140, ly + 125 + Math.sin(a) * 120, 7,
                    i % 2 == 0 ? EstiloFloral.ROSA : EstiloFloral.CREMA, EstiloFloral.DORADO);
        }

        // Panel de opciones
        int px = 330, py = 215, pw = 310, ph = 270;
        EstiloFloral.panel(g, px, py, pw, ph);
        for (int i = 0; i < OPCIONES_MENU.length; i++) {
            int y = py + 72 + i * 54;
            boolean sel = i == seleccion;
            if (sel) {
                g.setFill(Colores.rgba(255, 158, 200, 55));
                g.fillRoundRect(px + 26, y - 28, pw - 52, 40, 20, 20);
                EstiloFloral.flor(g, px + 40, y - 8, 9, EstiloFloral.ROSA, EstiloFloral.DORADO);
                EstiloFloral.flor(g, px + pw - 40, y - 8, 9, EstiloFloral.ROSA, EstiloFloral.DORADO);
            }
            EstiloFloral.textoCentrado(g, OPCIONES_MENU[i], px + pw / 2, y, EstiloFloral.TEXTO_GRANDE,
                    sel ? EstiloFloral.DORADO : EstiloFloral.CREMA);
        }
        EstiloFloral.textoCentrado(g, "Flechas arriba/abajo y ENTER", W / 2 + 150, 520, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
        EstiloFloral.textoCentrado(g, "Programación Orientada a Objetos - UNAH", W / 2, 566, EstiloFloral.PEQUENA, EstiloFloral.SALVIA);
        EstiloFloral.bordeInferior(g, W, H, 64);
    }

    // ================================================================== INSTRUCCIONES
    public static void instrucciones(GraphicsContext g, double t) {
        EstiloFloral.fondo(g, "fondo_instrucciones", W, H, 95);
        EstiloFloral.petalosFlotantes(g, t, W, H);
        EstiloFloral.panel(g, 20, 14, 640, 612);
        EstiloFloral.textoCentrado(g, "Cómo ascender la Torre Jardín", W / 2, 66, EstiloFloral.SUBTITULO, EstiloFloral.DORADO);
        EstiloFloral.divisor(g, W / 2, 78, 360);

        int x = 58, ancho = 564;
        Font f = EstiloFloral.TEXTO_MEDIO;
        int y = EstiloFloral.textoEnvuelto(g,
                "Lyra, la Guardiana Botánica, escala las terrazas floridas mientras una marea de niebla corrosiva sube desde abajo. No hay vuelta atrás: ¡el cielo limpio está en la cima!",
                x, 104, ancho, 19, f, EstiloFloral.CREMA, false);
        y += 8;
        EstiloFloral.texto(g, "Controles", x, y, EstiloFloral.ENCABEZADO, EstiloFloral.ROSA);
        String[] c = {"Mover en 8 direcciones:  W A S D  o  flechas", "Pulso floral (siempre hacia arriba):  ESPACIO o Z",
                      "P = pausa     M = sonido     ESC = volver"};
        for (String l : c) { y += 20; EstiloFloral.texto(g, l, x + 10, y, f, EstiloFloral.CREMA); }
        y += 30;
        EstiloFloral.texto(g, "Reglas del jardín", x, y, EstiloFloral.ENCABEZADO, EstiloFloral.ROSA);
        String[] r = {"Tocar un obstáculo del jardín te hace perder al instante.", "La niebla que sube también es mortal: no hay retroceso.",
                      "Los enemigos aparecen en puntos fijos del mapa y te persiguen."};
        for (String l : r) { y += 20; EstiloFloral.texto(g, l, x + 10, y, f, EstiloFloral.CREMA); }
        y += 30;
        EstiloFloral.texto(g, "Criaturas del jardín", x, y, EstiloFloral.ENCABEZADO, EstiloFloral.ROSA);
        y += 8;
        String[][] enemigos = {
            {"capullo_0", "Capullo Rodante", "Lento y resistente: 2 pulsos.  100 pts"},
            {"avispa_0", "Avispa Espina", "Rápida y en zigzag: 1 pulso.  150 pts"},
            {"escarabajo_0", "Escarabajo Pétalo", "Blindado y se enfurece: 3 pulsos.  250 pts"}};
        for (String[] e : enemigos) {
            EstiloFloral.sprite(g, e[0], x + 4, y, 1.0);
            EstiloFloral.texto(g, e[1], x + 52, y + 15, EstiloFloral.NOMBRE_ENEMIGO, EstiloFloral.DORADO);
            EstiloFloral.texto(g, e[2], x + 52, y + 32, f, EstiloFloral.CREMA);
            y += 38;
        }
        y += 14;
        EstiloFloral.texto(g, "Tesoros florales", x, y, EstiloFloral.ENCABEZADO, EstiloFloral.ROSA);
        y += 6;
        String[][] items = {
            {"item_vida", "Corazón-flor: una vida extra (máximo 5)"},
            {"item_petalo", "Pétalo de luz: +50 puntos"},
            {"item_cristal", "Cristal floral: +150 puntos"}};
        for (String[] it : items) {
            EstiloFloral.sprite(g, it[0], x + 10, y, 1.0);
            EstiloFloral.texto(g, it[1], x + 52, y + 17, f, EstiloFloral.CREMA);
            y += 26;
        }
        EstiloFloral.textoCentrado(g, "Presiona ENTER para volver", W / 2, 608, EstiloFloral.PEQUENA, EstiloFloral.SALVIA);
    }

    // ================================================================== SALÓN DE LAS FLORES (Top 10)
    public static void records(GraphicsContext g, double t, List<Registro> lista, int destacado) {
        EstiloFloral.fondo(g, "fondo_records", W, H, 100);
        EstiloFloral.petalosFlotantes(g, t, W, H);
        EstiloFloral.panel(g, 90, 50, 500, 540);
        EstiloFloral.textoCentrado(g, "Salón de las Flores", W / 2, 112, EstiloFloral.SUBTITULO, EstiloFloral.DORADO);
        EstiloFloral.textoCentrado(g, "Las 10 mejores Guardianas", W / 2, 136, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
        EstiloFloral.divisor(g, W / 2, 148, 320);
        listaTop10(g, lista, destacado, 190, 30);
        EstiloFloral.textoCentrado(g, "Presiona ENTER para volver", W / 2, 556, EstiloFloral.PEQUENA, EstiloFloral.SALVIA);
    }

    private static void listaTop10(GraphicsContext g, List<Registro> lista, int destacado, int yInicial, int paso) {
        for (int i = 0; i < Configuracion.TOP_PUNTUACIONES; i++) {
            int y = yInicial + i * paso;
            boolean resalta = (i + 1) == destacado;
            if (resalta) {
                g.setFill(Colores.rgba(255, 214, 90, 70));
                g.fillRoundRect(130, y - 21, 420, paso - 3, 14, 14);
            }
            Color c = resalta ? EstiloFloral.DORADO : (i < 3 ? EstiloFloral.ROSA : EstiloFloral.CREMA);
            if (i < 3) {
                EstiloFloral.flor(g, 148, y - 7, 7, c, EstiloFloral.DORADO);
            }
            EstiloFloral.texto(g, (i + 1) + ".", 164, y, EstiloFloral.TEXTO_GRANDE, c);
            if (i < lista.size()) {
                EstiloFloral.texto(g, lista.get(i).getNombre(), 208, y, EstiloFloral.TEXTO_GRANDE, c);
                EstiloFloral.textoDerecha(g, String.valueOf(lista.get(i).getPuntos()), 540, y, EstiloFloral.TEXTO_GRANDE, c);
            } else {
                EstiloFloral.texto(g, "- - -", 208, y, EstiloFloral.TEXTO_GRANDE, EstiloFloral.SALVIA);
            }
        }
    }

    // ================================================================== CAMBIO DE NIVEL
    public static void cambioNivel(GraphicsContext g, double t, int nivel, int puntos, int vidas) {
        DatosNivel d = DatosNivel.obtener(nivel);
        EstiloFloral.fondo(g, "fondo_nivel" + nivel, W, H, 55);
        EstiloFloral.petalosFlotantes(g, t, W, H);
        EstiloFloral.bordeSuperior(g, W, 56);
        int px = 50, py = 130, pw = 580, ph = 360;
        EstiloFloral.panel(g, px, py, pw, ph);
        EstiloFloral.textoCentrado(g, "Nivel " + nivel + " de " + Configuracion.TOTAL_NIVELES, W / 2, py + 62, EstiloFloral.TEXTO_GRANDE, EstiloFloral.ROSA);
        int y = EstiloFloral.textoEnvuelto(g, d.getNombre(), px + 30, py + 112, pw - 60, 40,
                EstiloFloral.NIVEL_NOMBRE, EstiloFloral.DORADO, true);
        EstiloFloral.divisor(g, W / 2, y - 18, 340);
        y = EstiloFloral.textoEnvuelto(g, d.getHistoria(), px + 44, y + 16, pw - 88, 24, EstiloFloral.TEXTO_GRANDE, EstiloFloral.CREMA, true);
        EstiloFloral.textoCentrado(g, "Puntos: " + puntos + "      Vidas: " + vidas, W / 2, py + ph - 70, EstiloFloral.TEXTO, EstiloFloral.SALVIA);
        if (((int) (t * 2)) % 2 == 0) {
            EstiloFloral.textoCentrado(g, "Presiona ENTER para ascender", W / 2, py + ph - 36, EstiloFloral.TEXTO_GRANDE, EstiloFloral.CREMA);
        }
        EstiloFloral.bordeInferior(g, W, H, 60);
    }

    // ================================================================== HUD (panel lateral)
    public static void hud(GraphicsContext g, double t, Partida p, int mejor) {
        int x0 = Configuracion.VISTA_ANCHO, w = Configuracion.HUD_ANCHO;
        g.drawImage(Recursos.get("fondo_hud"), 240, 0, w, H, x0, 0, w, H);
        g.setFill(Colores.rgba(10, 30, 20, 150));
        g.fillRect(x0, 0, w, H);
        g.save();                                            // recorte al panel lateral
        g.beginPath();
        g.rect(x0, 0, w, H);
        g.clip();
        EstiloFloral.petalosFlotantes(g, t, W, H);
        g.restore();

        EstiloFloral.panel(g, x0 + 6, 8, w - 12, 618);
        int cx = x0 + w / 2;
        EstiloFloral.textoCentrado(g, "Lyra", cx, 52, EstiloFloral.SUBTITULO, EstiloFloral.ROSA);
        EstiloFloral.textoCentrado(g, "Guardiana Botánica", cx, 70, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
        EstiloFloral.divisor(g, cx, 82, 130);

        EstiloFloral.textoCentrado(g, "Vidas", cx, 108, EstiloFloral.ENCABEZADO, EstiloFloral.DORADO);
        int vidas = p.getJugador().getVidas();
        int total = Configuracion.VIDAS_MAXIMAS;
        int inicio = cx - (total * 26) / 2;
        for (int i = 0; i < total; i++) {
            Image ic = Recursos.get("item_vida");
            if (i < vidas) {
                g.drawImage(ic, inicio + i * 26, 116, 24, 24);
            } else {
                EstiloFloral.conAlfa(g, 0.25f);
                g.drawImage(ic, inicio + i * 26, 116, 24, 24);
                EstiloFloral.conAlfa(g, 1f);
            }
        }

        EstiloFloral.textoCentrado(g, "Puntuación", cx, 176, EstiloFloral.ENCABEZADO, EstiloFloral.DORADO);
        EstiloFloral.textoCentrado(g, String.valueOf(p.getPuntos()), cx, 210, EstiloFloral.PUNTAJE, EstiloFloral.CREMA);
        EstiloFloral.textoCentrado(g, "Mejor: " + mejor, cx, 232, EstiloFloral.PEQUENA, EstiloFloral.SALVIA);

        EstiloFloral.divisor(g, cx, 252, 130);
        EstiloFloral.textoCentrado(g, "Nivel " + p.getNivel(), cx, 284, EstiloFloral.ENCABEZADO, EstiloFloral.ROSA);
        EstiloFloral.textoEnvuelto(g, p.getDatos().getNombre(), x0 + 20, 306, w - 40, 17, EstiloFloral.PEQUENA, EstiloFloral.CREMA, true);

        // Barra de ascenso con flor que sube
        EstiloFloral.textoCentrado(g, "Ascenso", cx, 380, EstiloFloral.ENCABEZADO, EstiloFloral.DORADO);
        barra(g, x0 + 30, 392, w - 60, 16, p.getProgreso(), Colores.rgb(163, 205, 170), Colores.rgb(255, 158, 200));
        EstiloFloral.flor(g, x0 + 30 + (w - 60) * p.getProgreso(), 400, 9, EstiloFloral.ROSA, EstiloFloral.DORADO);

        // Medidor de peligro de la niebla
        EstiloFloral.textoCentrado(g, "Niebla", cx, 446, EstiloFloral.ENCABEZADO, EstiloFloral.DORADO);
        double peligro = p.getPeligroNiebla();
        barra(g, x0 + 30, 458, w - 60, 16, peligro, Colores.rgb(150, 110, 190), Colores.rgb(220, 60, 120));
        if (peligro > 0.65 && ((int) (t * 5)) % 2 == 0) {
            EstiloFloral.textoCentrado(g, "¡Sube, Lyra!", cx, 494, EstiloFloral.TEXTO, Colores.rgb(255, 130, 170));
        }

        EstiloFloral.divisor(g, cx, 514, 130);
        EstiloFloral.textoCentrado(g, "WASD / Flechas: volar", cx, 540, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
        EstiloFloral.textoCentrado(g, "ESPACIO: pulso floral", cx, 558, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
        EstiloFloral.textoCentrado(g, "P: pausa", cx, 576, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
        EstiloFloral.textoCentrado(g, "M: sonido " + (Sonido.isActivo() ? "(on)" : "(off)"), cx, 594, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
    }

    private static void barra(GraphicsContext g, int x, int y, int w, int h, double valor, Color c1, Color c2) {
        g.setFill(Colores.rgba(10, 24, 18, 200));
        g.fillRoundRect(x - 2, y - 2, w + 4, h + 4, h, h);
        g.setFill(new LinearGradient(x, y, x + w, y, false, CycleMethod.NO_CYCLE, new Stop(0, c1), new Stop(1, c2)));
        g.fillRoundRect(x, y, Math.max(h, (int) (w * valor)), h, h, h);
        g.setStroke(Colores.rgba(255, 245, 222, 120));
        g.strokeRoundRect(x - 2, y - 2, w + 4, h + 4, h, h);
    }

    // ================================================================== PAUSA
    public static void pausa(GraphicsContext g, double t) {
        EstiloFloral.velo(g, Configuracion.VISTA_ANCHO, H, 150);
        int cx = Configuracion.VISTA_ANCHO / 2;
        EstiloFloral.panel(g, cx - 170, 230, 340, 190);
        EstiloFloral.textoCentrado(g, "Jardín en pausa", cx, 292, EstiloFloral.SUBTITULO, EstiloFloral.DORADO);
        EstiloFloral.textoCentrado(g, "P o ENTER: continuar", cx, 340, EstiloFloral.TEXTO, EstiloFloral.CREMA);
        EstiloFloral.textoCentrado(g, "Q: volver al menú", cx, 366, EstiloFloral.TEXTO, EstiloFloral.CREMA);
    }

    // ================================================================== GAME OVER / VICTORIA
    public static void finDeJuego(GraphicsContext g, double t, boolean victoria, String motivo, int puntos, int nivel,
                                  List<Registro> lista, int posicionRecord) {
        EstiloFloral.fondo(g, victoria ? "fondo_victoria" : "fondo_gameover", W, H, victoria ? 40 : 105);
        EstiloFloral.petalosFlotantes(g, t, W, H);
        EstiloFloral.panel(g, 60, 26, 560, 590);
        String titulo = victoria ? "¡El cielo está limpio!" : "La niebla te envolvió";
        EstiloFloral.tituloBrillante(g, titulo, W / 2, 96, EstiloFloral.FIN_TITULO,
                EstiloFloral.CREMA, victoria ? EstiloFloral.DORADO : EstiloFloral.LILA);
        String sub = victoria ? "Lyra purificó la Torre Jardín y las flores vuelven a florecer." : motivo;
        EstiloFloral.textoEnvuelto(g, sub, 100, 128, 480, 20, EstiloFloral.TEXTO, EstiloFloral.SALVIA, true);
        EstiloFloral.textoCentrado(g, "Puntaje final: " + puntos, W / 2, 190, EstiloFloral.SUBTITULO, EstiloFloral.DORADO);
        String extra = victoria ? "¡Completaste los " + Configuracion.TOTAL_NIVELES + " niveles!" : "Llegaste al nivel " + nivel;
        if (posicionRecord > 0) {
            extra += "   -   ¡Top 10! puesto #" + posicionRecord;
        }
        EstiloFloral.textoCentrado(g, extra, W / 2, 214, EstiloFloral.PEQUENA, EstiloFloral.CREMA);
        EstiloFloral.divisor(g, W / 2, 228, 320);
        listaTop10(g, lista, posicionRecord, 262, 29);
        if (((int) (t * 2)) % 2 == 0) {
            EstiloFloral.textoCentrado(g, "Presiona ENTER para volver al menú", W / 2, 592, EstiloFloral.TEXTO, EstiloFloral.CREMA);
        }
    }
}
