package juego.entidades;

public class AvispaEspina extends Enemigo {

    public AvispaEspina(double x, double y) {
        super(x, y, "avispa", 1, 150, 128);
    }

    @Override
    protected void mover(double dt, Jugador objetivo) {
        double[] d = direccionHacia(objetivo);
        double lateral = Math.sin(tiempo * 6) * 95;          
        x += (d[0] * velocidad - d[1] * lateral) * dt;
        y += (d[1] * velocidad + d[0] * lateral) * dt;
    }

    @Override
    protected String claveActual() {
        return "avispa_" + (((int) (tiempo * 16)) % 2);    
    }
}
