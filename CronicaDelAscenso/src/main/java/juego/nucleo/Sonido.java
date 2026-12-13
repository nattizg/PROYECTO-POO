package juego.nucleo;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

public final class Sonido {

    private static final float FRECUENCIA_MUESTREO = 22050f;
    private static boolean activo = true;
    private static boolean disponible = true;

    private static final byte[] DISPARO = nota(1300, 1900, 0.07, 0.20);
    private static final byte[] GOLPE   = nota(520, 180, 0.14, 0.30);
    private static final byte[] ITEM    = unir(nota(880, 880, 0.06, 0.25), nota(1320, 1320, 0.10, 0.25));
    private static final byte[] VIDA    = unir(nota(660, 660, 0.07, 0.25), nota(880, 880, 0.07, 0.25), nota(1320, 1320, 0.12, 0.25));
    private static final byte[] NIVEL   = unir(nota(660, 660, 0.10, 0.25), nota(880, 880, 0.10, 0.25), nota(1100, 1100, 0.10, 0.25), nota(1760, 1760, 0.22, 0.25));
    private static final byte[] DERROTA = unir(nota(440, 440, 0.16, 0.28), nota(330, 330, 0.16, 0.28), nota(220, 150, 0.35, 0.28));

    private Sonido() { }

    public static void alternar() { activo = !activo; }
    public static boolean isActivo() { return activo; }

    public static void disparo() { reproducir(DISPARO); }
    public static void golpe()   { reproducir(GOLPE); }
    public static void item()    { reproducir(ITEM); }
    public static void vida()    { reproducir(VIDA); }
    public static void nivel()   { reproducir(NIVEL); }
    public static void derrota() { reproducir(DERROTA); }

    private static byte[] nota(double f0, double f1, double segundos, double volumen) {
        int n = (int) (FRECUENCIA_MUESTREO * segundos);
        byte[] datos = new byte[n];
        double fase = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            double f = f0 + (f1 - f0) * t;
            fase += 2 * Math.PI * f / FRECUENCIA_MUESTREO;
            double envolvente = Math.min(1.0, t * 12) * (1.0 - t);
            datos[i] = (byte) (Math.sin(fase) * 127 * volumen * envolvente);
        }
        return datos;
    }

    private static byte[] unir(byte[]... partes) {
        int total = 0;
        for (byte[] p : partes) {
            total += p.length;
        }
        byte[] r = new byte[total];
        int pos = 0;
        for (byte[] p : partes) {
            System.arraycopy(p, 0, r, pos, p.length);
            pos += p.length;
        }
        return r;
    }

    private static void reproducir(byte[] datos) {
        if (!activo || !disponible) {
            return;
        }
        try {
            AudioFormat formato = new AudioFormat(FRECUENCIA_MUESTREO, 8, 1, true, false);
            final Clip clip = AudioSystem.getClip();
            clip.open(formato, datos, 0, datos.length);
            clip.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception | Error ex) {
            disponible = false;     
        }
    }
}
