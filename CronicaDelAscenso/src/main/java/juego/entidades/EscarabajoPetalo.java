package juego.entidades;

public class EscarabajoPetalo extends Enemigo {

    public EscarabajoPetalo(double x, double y) {
        super(x, y, "escarabajo", 3, 250, 56);
    }

    @Override
    protected void mover(double dt, Jugador objetivo) {
        double[] d = direccionHacia(objetivo);
        x += d[0] * velocidad * dt;
        y += d[1] * velocidad * dt;
    }

    @Override
    public boolean recibirGolpe(int dano) {
        boolean murio = super.recibirGolpe(dano);
        velocidad *= 1.35;
        return murio;
    }
}
