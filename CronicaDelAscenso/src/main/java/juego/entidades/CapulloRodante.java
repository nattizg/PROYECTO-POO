package juego.entidades;

public class CapulloRodante extends Enemigo {

    public CapulloRodante(double x, double y) {
        super(x, y, "capullo", 2, 100, 78);
    }

    @Override
    protected void mover(double dt, Jugador objetivo) {
        double[] d = direccionHacia(objetivo);
        x += d[0] * velocidad * dt;
        y += d[1] * velocidad * dt;
    }
}
