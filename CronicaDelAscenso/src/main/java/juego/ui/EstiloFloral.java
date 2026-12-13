package juego.ui;

import java.util.HashMap;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import juego.nucleo.Colores;
import juego.nucleo.Recursos;

/**
 * Estilo visual "fairycore" compartido por TODAS las pantallas: paleta botánica,
 * marcos con enredaderas, pétalos flotantes, bordes de arbustos con margaritas y utilidades de texto.
 */
public final class EstiloFloral {

    private EstiloFloral() { }

    // ---- Paleta botánica: verde salvia, rosa suave, dorado floral y crema ----
    public static final Color CREMA = Colores.rgb(255, 245, 222);
    public static final Color ROSA = Colores.rgb(255, 158, 200);
    public static final Color ROSA_OSCURO = Colores.rgb(224, 86, 143);
    public static final Color DORADO = Colores.rgb(255, 214, 90);
    public static final Color SALVIA = Colores.rgb(163, 205, 170);
    public static final Color VERDE_PROFUNDO = Colores.rgb(16, 44, 30);
    public static final Color LILA = Colores.rgb(201, 167, 255);
    public static final Color SOMBRA = Colores.rgba(20, 30, 28, 190);

    public static final Font TITULO = Font.font("Serif", FontWeight.BOLD, FontPosture.ITALIC, 46);
    public static final Font SUBTITULO = Font.font("Serif", FontWeight.BOLD, FontPosture.ITALIC, 26);
    public static final Font ENCABEZADO = Font.font("Serif", FontWeight.BOLD, FontPosture.REGULAR, 22);
    public static final Font TEXTO = Font.font("Serif", FontWeight.NORMAL, FontPosture.REGULAR, 16);
    public static final Font TEXTO_GRANDE = Font.font("Serif", FontWeight.BOLD, FontPosture.REGULAR, 20);
    public static final Font PEQUENA = Font.font("Serif", FontWeight.NORMAL, FontPosture.ITALIC, 13);

    // Fuentes puntuales que antes se creaban dentro de Pantallas
    public static final Font TEXTO_MEDIO = Font.font("Serif", FontWeight.NORMAL, FontPosture.REGULAR, 15);
    public static final Font NOMBRE_ENEMIGO = Font.font("Serif", FontWeight.BOLD, FontPosture.REGULAR, 17);
    public static final Font PUNTAJE = Font.font("Serif", FontWeight.BOLD, FontPosture.REGULAR, 32);
    public static final Font NIVEL_NOMBRE = Font.font("Serif", FontWeight.BOLD, FontPosture.ITALIC, 34);
    public static final Font FIN_TITULO = Font.font("Serif", FontWeight.BOLD, FontPosture.ITALIC, 38);
    public static final Font BOTON = Font.font("Serif", FontWeight.BOLD, FontPosture.REGULAR, 17);
    public static final Font CAMPO = Font.font("Serif", FontWeight.BOLD, FontPosture.REGULAR, 22);

    // ------------------------------------------------------------------ fondos y decoración
    public static void fondo(GraphicsContext g, String clave, int w, int h, int oscuridad) {
        g.drawImage(Recursos.get(clave), 0, 0, w, h);
        g.setFill(Colores.rgba(10, 24, 18, oscuridad));
        g.fillRect(0, 0, w, h);
    }

    public static void velo(GraphicsContext g, int w, int h, int alfa) {
        g.setFill(Colores.rgba(10, 20, 16, alfa));
        g.fillRect(0, 0, w, h);
    }

    // Las 8 piezas del marco (4 esquinas + 4 bordes) se recortan una sola vez de la imagen "marco".
    private static Image[] piezasMarco;

    private static Image[] piezasMarco() {
        if (piezasMarco == null) {
            Image m = Recursos.get("marco");
            int sc = 58;                                                 // esquina en la imagen original
            int mw = (int) m.getWidth(), mh = (int) m.getHeight();
            PixelReader pr = m.getPixelReader();
            piezasMarco = new Image[] {
                new WritableImage(pr, 0, 0, sc, sc),                     // 0 esquina sup. izq.
                new WritableImage(pr, mw - sc, 0, sc, sc),               // 1 esquina sup. der.
                new WritableImage(pr, 0, mh - sc, sc, sc),               // 2 esquina inf. izq.
                new WritableImage(pr, mw - sc, mh - sc, sc, sc),         // 3 esquina inf. der.
                new WritableImage(pr, sc, 0, mw - 2 * sc, sc),           // 4 borde superior
                new WritableImage(pr, sc, mh - sc, mw - 2 * sc, sc),     // 5 borde inferior
                new WritableImage(pr, 0, sc, sc, mh - 2 * sc),           // 6 borde izquierdo
                new WritableImage(pr, mw - sc, sc, sc, mh - 2 * sc)      // 7 borde derecho
            };
        }
        return piezasMarco;
    }

    /** Marco floral 9-slice (esquinas con flores + enredadera) con interior verde musgo oscuro. */
    public static void panel(GraphicsContext g, int x, int y, int w, int h) {
        Image[] p = piezasMarco();
        int dc = Math.min(44, Math.min(w, h) / 3);                       // esquina en pantalla
        // interior oscuro (cubre el verde lima del marco original)
        int in = Math.max(6, (int) (dc * 0.2));
        g.setFill(Colores.rgba(18, 50, 34, 214));
        g.fillRoundRect(x + in, y + in, w - 2 * in, h - 2 * in, 16, 16);
        // 4 esquinas
        g.drawImage(p[0], x, y, dc, dc);
        g.drawImage(p[1], x + w - dc, y, dc, dc);
        g.drawImage(p[2], x, y + h - dc, dc, dc);
        g.drawImage(p[3], x + w - dc, y + h - dc, dc, dc);
        // 4 bordes (se estiran)
        g.drawImage(p[4], x + dc, y, w - 2 * dc, dc);
        g.drawImage(p[5], x + dc, y + h - dc, w - 2 * dc, dc);
        g.drawImage(p[6], x, y + dc, dc, h - 2 * dc);
        g.drawImage(p[7], x + w - dc, y + dc, dc, h - 2 * dc);
    }

    /** Franja de arbustos con margaritas en la parte inferior (repetida y espejada sin costuras). */
    public static void bordeInferior(GraphicsContext g, int w, int h, int alto) {
        Image a = Recursos.get("arbusto");
        int aw = (int) (a.getWidth() * (alto / a.getHeight()));
        boolean espejo = false;
        for (int x = 0; x < w; x += aw) {
            if (espejo) {
                g.save();
                g.translate(x + aw, h - alto);
                g.scale(-1, 1);                                          // espejo horizontal
                g.drawImage(a, 0, 0, aw, alto);
                g.restore();
            } else {
                g.drawImage(a, x, h - alto, aw, alto);
            }
            espejo = !espejo;
        }
    }

    /** Arbustos colgando desde arriba (la misma franja, invertida verticalmente). */
    public static void bordeSuperior(GraphicsContext g, int w, int alto) {
        Image a = Recursos.get("arbusto");
        int aw = (int) (a.getWidth() * (alto / a.getHeight()));
        boolean espejo = false;
        for (int x = 0; x < w; x += aw) {
            g.save();
            if (espejo) {
                g.translate(x + aw, alto);
                g.scale(-1, -1);                                         // espejo horizontal y vertical
            } else {
                g.translate(x, alto);
                g.scale(1, -1);                                          // solo vertical
            }
            g.drawImage(a, 0, 0, aw, alto);
            g.restore();
            espejo = !espejo;
        }
    }

    /** Pétalos que flotan por toda la pantalla (animación determinista según el tiempo t). */
    public static void petalosFlotantes(GraphicsContext g, double t, int w, int h) {
        Color[] colores = {ROSA, CREMA, LILA, DORADO};
        for (int i = 0; i < 26; i++) {
            double velY = 18 + (i % 5) * 9;
            double px = ((i * 97 + 31) % w + Math.sin(t * 0.7 + i) * 22 + w) % w;
            double py = ((i * 53 + t * velY) % (h + 20)) - 10;
            Color c = colores[i % colores.length];
            g.save();
            g.setFill(Colores.conAlfa(c, 170));
            g.translate(px, py);
            g.rotate(Math.toDegrees(t * 0.9 + i));                       // JavaFX rota en grados
            g.fillOval(-4, -2, 8, 5);
            g.restore();
        }
    }

    /** Flor decorativa de 5 pétalos dibujada con óvalos. */
    public static void flor(GraphicsContext g, double cx, double cy, double r, Color petalo, Color centro) {
        g.save();
        g.translate(cx, cy);
        g.setFill(petalo);
        for (int i = 0; i < 5; i++) {
            g.rotate(72);
            g.fillOval((int) (-r * 0.35), (int) (-r), (int) (r * 0.7), (int) (r * 0.95));
        }
        g.restore();
        g.setFill(centro);
        g.fillOval((int) (cx - r * 0.3), (int) (cy - r * 0.3), (int) (r * 0.6), (int) (r * 0.6));
    }

    /** Adorno horizontal: línea con flores en el centro. */
    public static void divisor(GraphicsContext g, int cx, int y, int ancho) {
        g.setFill(Colores.rgba(255, 214, 90, 170));
        g.fillRect(cx - ancho / 2, y, ancho / 2 - 14, 2);
        g.fillRect(cx + 14, y, ancho / 2 - 14, 2);
        flor(g, cx, y + 1, 8, ROSA, DORADO);
    }

    // Sprites ampliados SIN suavizado (vecino más cercano), calculados una sola vez.
    private static final HashMap<String, Image> AMPLIADAS = new HashMap<String, Image>();

    public static void sprite(GraphicsContext g, String clave, int x, int y, double escala) {
        Image im = Recursos.get(clave);
        if (escala == 1.0) {
            g.drawImage(im, x, y);
            return;
        }
        String llave = clave + "@" + escala;
        Image ampliada = AMPLIADAS.get(llave);
        if (ampliada == null) {
            ampliada = ampliarSinSuavizar(im, escala);
            AMPLIADAS.put(llave, ampliada);
        }
        g.drawImage(ampliada, x, y);
    }

    private static Image ampliarSinSuavizar(Image im, double escala) {
        int w = (int) im.getWidth(), h = (int) im.getHeight();
        int nw = (int) (w * escala), nh = (int) (h * escala);
        PixelReader lector = im.getPixelReader();
        WritableImage resultado = new WritableImage(nw, nh);
        PixelWriter escritor = resultado.getPixelWriter();
        for (int j = 0; j < nh; j++) {
            int sy = Math.min(h - 1, (int) ((j + 0.5) * h / nh));
            for (int i = 0; i < nw; i++) {
                int sx = Math.min(w - 1, (int) ((i + 0.5) * w / nw));
                escritor.setArgb(i, j, lector.getArgb(sx, sy));
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------ texto
    private static final Text MEDIDOR = new Text();
    private static final HashMap<String, Integer> ANCHOS = new HashMap<String, Integer>();

    /** Ancho en píxeles de un texto con la fuente dada (equivale a FontMetrics.stringWidth). */
    public static int ancho(String s, Font f) {
        String llave = f.getName() + "|" + f.getSize() + "|" + s;
        Integer guardado = ANCHOS.get(llave);
        if (guardado != null) {
            return guardado;
        }
        MEDIDOR.setFont(f);
        MEDIDOR.setText(s);
        int w = (int) Math.round(MEDIDOR.getLayoutBounds().getWidth());
        if (ANCHOS.size() > 4000) {
            ANCHOS.clear();
        }
        ANCHOS.put(llave, w);
        return w;
    }

    public static void texto(GraphicsContext g, String s, int x, int y, Font f, Color c) {
        g.setFont(f);
        g.setFill(SOMBRA);
        g.fillText(s, x + 2, y + 2);
        g.setFill(c);
        g.fillText(s, x, y);
    }

    public static void textoCentrado(GraphicsContext g, String s, int cx, int y, Font f, Color c) {
        int w = ancho(s, f);
        texto(g, s, cx - w / 2, y, f, c);
    }

    public static void textoDerecha(GraphicsContext g, String s, int xDerecha, int y, Font f, Color c) {
        int w = ancho(s, f);
        texto(g, s, xDerecha - w, y, f, c);
    }

    /** Título con resplandor rosado. */
    public static void tituloBrillante(GraphicsContext g, String s, int cx, int y, Font f, Color c, Color brillo) {
        g.setFont(f);
        int w = ancho(s, f);
        for (int i = 4; i >= 1; i--) {
            g.setFill(Colores.conAlfa(brillo, 38));
            g.fillText(s, cx - w / 2 - i, y);
            g.fillText(s, cx - w / 2 + i, y);
            g.fillText(s, cx - w / 2, y - i);
            g.fillText(s, cx - w / 2, y + i);
        }
        texto(g, s, cx - w / 2, y, f, c);
    }

    /** Escribe texto con salto de línea automático. Devuelve la coordenada y de la siguiente línea. */
    public static int textoEnvuelto(GraphicsContext g, String s, int x, int y, int anchoMax, int interlineado, Font f, Color c, boolean centrado) {
        String[] palabras = s.split(" ");
        StringBuilder linea = new StringBuilder();
        for (String p : palabras) {
            String prueba = linea.length() == 0 ? p : linea + " " + p;
            if (ancho(prueba, f) > anchoMax && linea.length() > 0) {
                dibujarLinea(g, linea.toString(), x, y, anchoMax, f, c, centrado);
                y += interlineado;
                linea = new StringBuilder(p);
            } else {
                linea = new StringBuilder(prueba);
            }
        }
        if (linea.length() > 0) {
            dibujarLinea(g, linea.toString(), x, y, anchoMax, f, c, centrado);
            y += interlineado;
        }
        return y;
    }

    private static void dibujarLinea(GraphicsContext g, String s, int x, int y, int anchoMax, Font f, Color c, boolean centrado) {
        if (centrado) {
            textoCentrado(g, s, x + anchoMax / 2, y, f, c);
        } else {
            texto(g, s, x, y, f, c);
        }
    }

    public static void conAlfa(GraphicsContext g, float alfa) {
        g.setGlobalAlpha(Math.max(0f, Math.min(1f, alfa)));
    }
}
