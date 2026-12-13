package juego.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import juego.logica.Partida;
import juego.nucleo.Colores;

public class Destello extends Entidad {

    private double vx, vy;
    private double vida, vidaMax;
    private final Color color;
    private final int tam;

    public Destello(double x, double y, double vx, double vy, double vida, Color color, int tam) {
        super(x, y, tam, tam, null);
        this.vx = vx;
        this.vy = vy;
        this.vida = vida;
        this.vidaMax = vida;
        this.color = color;
        this.tam = tam;
    }

    private static final Color[] COLORES_PETALO = {
        Colores.rgb(255, 158, 200), Colores.rgb(255, 253, 245), Colores.rgb(201, 167, 255), Colores.rgb(255, 207, 74), Colores.rgb(224, 86, 143)
    };

    public static Destello polvoHada(double x, double y) {
        return new Destello(x, y, (Math.random() - 0.5) * 30, 25 + Math.random() * 25, 0.5 + Math.random() * 0.3,
                COLORES_PETALO[(int) (Math.random() * COLORES_PETALO.length)], 3);
    }

    public static Destello petalo(double x, double y) {
        double ang = Math.random() * Math.PI * 2;
        double vel = 50 + Math.random() * 130;
        return new Destello(x, y, Math.cos(ang) * vel, Math.sin(ang) * vel - 30, 0.5 + Math.random() * 0.5,
                COLORES_PETALO[(int) (Math.random() * COLORES_PETALO.length)], 5);
    }

    @Override
    public void actualizar(double dt, Partida partida) {
        x += vx * dt;
        y += vy * dt;
        vy += 60 * dt;                                   
        vida -= dt;
        if (vida <= 0) activa = false;
    }

    @Override
    public void dibujar(GraphicsContext g, int camY) {
        int a = (int) (255 * Math.max(0, Math.min(1, vida / vidaMax)));
        g.setFill(Colores.conAlfa(color, a));
        int px = (int) x, py = (int) y - camY;
        if (tam >= 5) {                                   
            g.fillRect(px - 1, py - 2, 3, 5);
            g.fillRect(px - 2, py - 1, 5, 3);
        } else {
            g.fillRect(px, py, tam, tam);
        }
    }
}
