package juego.nucleo;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public class Teclado {

    private final boolean[] mantenida = new boolean[KeyCode.values().length];
    private final boolean[] pulsada = new boolean[KeyCode.values().length];

    public void instalar(Scene escena) {
        escena.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            alPresionar(e.getCode());
            e.consume();
        });
        escena.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            alSoltar(e.getCode());
            e.consume();
        });
    }

    private void alPresionar(KeyCode tecla) {
        int k = tecla.ordinal();
        if (!mantenida[k]) {
            pulsada[k] = true;      
        }
        mantenida[k] = true;
    }

    private void alSoltar(KeyCode tecla) {
        mantenida[tecla.ordinal()] = false;
    }

    public boolean estaPresionada(KeyCode k) {
        return mantenida[k.ordinal()];
    }

    public boolean fuePulsada(KeyCode k) {
        boolean r = pulsada[k.ordinal()];
        pulsada[k.ordinal()] = false;
        return r;
    }

    public boolean fuePulsada(KeyCode k1, KeyCode k2) {
        boolean a = fuePulsada(k1);
        boolean b = fuePulsada(k2);
        return a || b;
    }

    public void limpiar() {
        for (int i = 0; i < pulsada.length; i++) {
            pulsada[i] = false;
        }
    }

    public boolean arriba()    { return mantenida[KeyCode.UP.ordinal()] || mantenida[KeyCode.W.ordinal()]; }
    public boolean abajo()     { return mantenida[KeyCode.DOWN.ordinal()] || mantenida[KeyCode.S.ordinal()]; }
    public boolean izquierda() { return mantenida[KeyCode.LEFT.ordinal()] || mantenida[KeyCode.A.ordinal()]; }
    public boolean derecha()   { return mantenida[KeyCode.RIGHT.ordinal()] || mantenida[KeyCode.D.ordinal()]; }
    public boolean disparo()   { return mantenida[KeyCode.SPACE.ordinal()] || mantenida[KeyCode.Z.ordinal()]; }
}
