package juego.entidades;

import javafx.scene.canvas.GraphicsContext;
import juego.logica.Partida;
import juego.nucleo.Colores;
import juego.nucleo.Recursos;

public class Proyectil extends Entidad {

    private static final double VELOCIDAD = -560;   

    public Proyectil(double x, double y) {
        super(x, y, 12, 16, "proyectil");
    }

    @Override
    public void actualizar(double dt, Partida partida) {
        y += VELOCIDAD * dt;
        if (y + alto < partida.getCamY()) {
            activa = false;                         
        }
    }

    @Override
    public void dibujar(GraphicsContext g, int camY) {
        int px = (int) x, py = (int) y - camY;
        g.setFill(Colores.rgba(255, 170, 225, 70));
        g.fillOval(px - 6, py - 4, ancho + 12, alto + 10);
        g.setFill(Colores.rgba(255, 230, 245, 120));
        g.fillOval(px - 2, py, ancho + 4, alto);
        g.drawImage(Recursos.get(clave), px, py, ancho, alto);
    }
}
