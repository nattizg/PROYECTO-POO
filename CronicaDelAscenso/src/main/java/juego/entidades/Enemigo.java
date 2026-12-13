package juego.entidades;

import javafx.scene.canvas.GraphicsContext;
import juego.logica.Partida;
import juego.nucleo.Colores;
import juego.nucleo.Configuracion;
import juego.nucleo.Recursos;
import juego.nucleo.Rect;


public abstract class Enemigo extends Entidad {

    protected int vida;
    protected final int puntos;
    protected double velocidad;
    protected double tiempo;
    private double destello;           
    private final String base;         

    protected Enemigo(double x, double y, String base, int vida, int puntos, double velocidad) {
        super(x, y, 36, 36, base + "_0");
        this.base = base;
        this.vida = vida;
        this.puntos = puntos;
        this.velocidad = velocidad;
    }

    @Override
    public final void actualizar(double dt, Partida partida) {
        tiempo += dt;
        if (destello > 0) destello -= dt;
        mover(dt, partida.getJugador());
        double minX = Configuracion.TILE;
        double maxX = Configuracion.VISTA_ANCHO - Configuracion.TILE - ancho;
        if (x < minX) x = minX;
        if (x > maxX) x = maxX;
        if (y > partida.getCamY() + Configuracion.VISTA_ALTO + 60) {
            activa = false;            
        }
    }

    protected abstract void mover(double dt, Jugador objetivo);

    protected double[] direccionHacia(Jugador objetivo) {
        double dx = objetivo.getCentroX() - getCentroX();
        double dy = objetivo.getCentroY() - getCentroY();
        double d = Math.sqrt(dx * dx + dy * dy);
        if (d < 0.0001) {
            return new double[] {0, 0};
        }
        return new double[] {dx / d, dy / d};
    }

    public boolean recibirGolpe() {
        return recibirGolpe(1);
    }

    public boolean recibirGolpe(int dano) {
        vida -= dano;
        destello = 0.12;
        if (vida <= 0) {
            activa = false;
            return true;
        }
        return false;
    }

    @Override
    public Rect getLimites() {
        return getLimites(7);
    }

    @Override
    protected String claveActual() {
        return base + "_" + (((int) (tiempo * 6)) % 2);
    }

    @Override
    public void dibujar(GraphicsContext g, int camY) {
        int px = (int) x, py = (int) y - camY;
        g.setFill(Colores.rgba(60, 20, 60, 60));
        g.fillOval(px + 4, py + alto - 6, ancho - 8, 8);                 // sombra
        g.drawImage(Recursos.get(claveActual()), px, py, ancho, alto);
        if (destello > 0) {
            g.setFill(Colores.rgba(255, 255, 255, 150));
            g.fillOval(px + 6, py + 6, ancho - 12, alto - 12);
        }
    }

    public int getPuntos() { return puntos; }
    public int getVida() { return vida; }
}
