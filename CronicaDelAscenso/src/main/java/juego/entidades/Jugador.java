package juego.entidades;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import juego.logica.Partida;
import juego.nucleo.Colores;
import juego.nucleo.Configuracion;
import juego.nucleo.Recursos;
import juego.nucleo.Rect;
import juego.nucleo.Sonido;
import juego.nucleo.Teclado;

public class Jugador extends Entidad {

    private static final double VELOCIDAD = 215;          // px/s
    private static final double ENFRIAMIENTO_DISPARO = 0.20;
    private static final double TIEMPO_INVULNERABLE = 1.6;

    private int vidas;
    private double enfriamiento;
    private double invulnerable;
    private double animacion;
    private double brillo;

    public Jugador(double x, double y, int vidas) {
        super(x, y, 50, 50, "lyra_0");
        this.vidas = vidas;
    }

    @Override
    public void actualizar(double dt, Partida partida) {
        Teclado t = partida.getTeclado();
        animacion += dt;
        brillo += dt;
        if (enfriamiento > 0) enfriamiento -= dt;
        if (invulnerable > 0) invulnerable -= dt;

        double dx = 0, dy = 0;
        if (t.izquierda()) dx -= 1;
        if (t.derecha())   dx += 1;
        if (t.arriba())    dy -= 1;
        if (t.abajo())     dy += 1;
        double longitud = Math.sqrt(dx * dx + dy * dy);
        if (longitud > 0) {             
            dx /= longitud;
            dy /= longitud;
        }
        x += dx * VELOCIDAD * dt;
        y += dy * VELOCIDAD * dt;

        double minX = Configuracion.TILE - 14;
        double maxX = Configuracion.VISTA_ANCHO - Configuracion.TILE - ancho + 14;
        if (x < minX) x = minX;
        if (x > maxX) x = maxX;
        double camY = partida.getCamY();
        if (y < camY) y = camY;                                          
        if (y > camY + Configuracion.VISTA_ALTO - alto) y = camY + Configuracion.VISTA_ALTO - alto; 

        if (t.disparo() && enfriamiento <= 0) {
            partida.agregarProyectil(new Proyectil(getCentroX() - 6, y + 4));
            enfriamiento = ENFRIAMIENTO_DISPARO;
            Sonido.disparo();
        }
        
        if (((int) (animacion * 30)) % 3 == 0 && (dx != 0 || dy != 0 || Math.random() < 0.15)) {
            partida.agregarDestello(Destello.polvoHada(getCentroX() + (Math.random() - 0.5) * 16, y + alto - 12));
        }
    }

    @Override
    public Rect getLimites() {
        return new Rect((int) x + 17, (int) y + 14, 16, 22);
    }

    public boolean esVulnerable() { return invulnerable <= 0; }

    public void perderVida() {
        vidas--;
        invulnerable = TIEMPO_INVULNERABLE;
    }

    public void ganarVida() {
        if (vidas < Configuracion.VIDAS_MAXIMAS) vidas++;
    }

    public int getVidas() { return vidas; }

    @Override
    protected String claveActual() {
        return ((int) (animacion * 8)) % 2 == 0 ? "lyra_0" : "lyra_1";
    }

    @Override
    public void dibujar(GraphicsContext g, int camY) {
        if (invulnerable > 0 && ((int) (invulnerable * 12)) % 2 == 0) {
            return;                                    
        }
        int cx = (int) getCentroX();
        int cy = (int) getCentroY() - camY + (int) (Math.sin(brillo * 4) * 2);
        RadialGradient halo = new RadialGradient(0, 0, cx, cy, 34, false, CycleMethod.NO_CYCLE,
                new Stop(0, Colores.rgba(255, 190, 235, 110)), new Stop(1, Colores.rgba(255, 190, 235, 0)));
        g.setFill(halo);
        g.fillOval(cx - 34, cy - 34, 68, 68);
        g.drawImage(Recursos.get(claveActual()), (int) x, (int) y - camY + (int) (Math.sin(brillo * 4) * 2), ancho, alto);
        g.setGlobalAlpha(1.0);
    }
}
