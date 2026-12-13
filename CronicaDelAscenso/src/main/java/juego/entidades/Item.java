package juego.entidades;

import javafx.scene.canvas.GraphicsContext;
import juego.logica.Partida;
import juego.nucleo.Colores;
import juego.nucleo.Configuracion;
import juego.nucleo.Recursos;

public class Item extends Entidad {

    public enum Tipo {
        VIDA("item_vida", 25),
        PETALO("item_petalo", 50),
        CRISTAL("item_cristal", 150);

        private final String clave;
        private final int puntos;
        Tipo(String clave, int puntos) {
            this.clave = clave;
            this.puntos = puntos;
        }
        public String getClave() { return clave; }
        public int getPuntos() { return puntos; }

        public static Tipo desdeTexto(String s) {
            if (s.equalsIgnoreCase("vida")) return VIDA;
            if (s.equalsIgnoreCase("cristal")) return CRISTAL;
            return PETALO;
        }
    }

    private final Tipo tipo;
    private double tiempo;

    public Item(double x, double y, Tipo tipo) {
        super(x, y, 24, 24, tipo.getClave());
        this.tipo = tipo;
    }

    @Override
    public void actualizar(double dt, Partida partida) {
        tiempo += dt;
        if (y > partida.getCamY() + Configuracion.VISTA_ALTO + 40) {
            activa = false;
        }
    }

    @Override
    public void dibujar(GraphicsContext g, int camY) {
        int oscila = (int) (Math.sin(tiempo * 4 + x) * 3);
        int px = (int) x, py = (int) y - camY + oscila;
        int pulso = 4 + (int) (Math.sin(tiempo * 6) * 2);
        g.setFill(Colores.rgba(255, 245, 190, 90));
        g.fillOval(px - pulso, py - pulso, ancho + 2 * pulso, alto + 2 * pulso);
        g.drawImage(Recursos.get(clave), px, py, ancho, alto);
    }

    public Tipo getTipo() { return tipo; }
}
