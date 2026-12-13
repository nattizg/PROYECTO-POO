package juego.puntuacion;

public class Registro implements Comparable<Registro> {

    private final String nombre;
    private final int puntos;

    public Registro(String nombre, int puntos) {
        this.nombre = nombre;
        this.puntos = puntos;
    }

    public String getNombre() { return nombre; }
    public int getPuntos() { return puntos; }

    @Override
    public int compareTo(Registro otro) {
        return Integer.compare(otro.puntos, this.puntos);    
    }
}
