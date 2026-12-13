package juego.nucleo;

import javafx.scene.paint.Color;

public final class Colores {

    private Colores() { }

    public static Color rgb(int r, int g, int b) {
        return Color.rgb(r, g, b);
    }

    public static Color rgba(int r, int g, int b, int a) {
        return Color.rgb(r, g, b, a / 255.0);
    }

    public static Color conAlfa(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a / 255.0);
    }
}
