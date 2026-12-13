package juego.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import juego.logica.Partida;
import juego.nucleo.Configuracion;
import juego.nucleo.Recursos;
import juego.nucleo.Rect;


public abstract class Entidad {

    protected double x;
    protected double y;
    protected int ancho;
    protected int alto;
    protected String clave;      
    protected boolean activa = true;

    protected Entidad(double x, double y, int ancho, int alto, String clave) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.clave = clave;
    }

    public abstract void actualizar(double dt, Partida partida);

    public Rect getLimites() {
        return new Rect((int) x, (int) y, ancho, alto);
    }

    public Rect getLimites(int margen) {
        return new Rect((int) x + margen, (int) y + margen, ancho - 2 * margen, alto - 2 * margen);
    }

    protected String claveActual() {
        return clave;
    }

    public void dibujar(GraphicsContext g, int camY) {
        Image im = Recursos.get(claveActual());
        g.drawImage(im, (int) x, (int) y - camY, ancho, alto);
    }

    public boolean estaEnPantalla(int camY) {
        return y + alto >= camY && y <= camY + Configuracion.VISTA_ALTO;
    }

    public void destruir() { activa = false; }

    public boolean isActiva() { return activa; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public double getCentroX() { return x + ancho / 2.0; }
    public double getCentroY() { return y + alto / 2.0; }
}
