package juego.mapa;

public class DatosNivel {

    private final int numero;
    private final String nombre;
    private final String historia;
    private final double velocidadNiebla;   

    private static final DatosNivel[] NIVELES = {
        new DatosNivel(1, "Pradera de Margaritas y Tréboles",
            "La niebla apenas roza los tréboles. Sube por el sendero de piedra y esquiva los maceteros de barro.", 22),
        new DatosNivel(2, "Terrazas de Rosales y Terracota",
            "Las losas cálidas guardan rosales con espinas. Las jardineras bloquean el camino directo: busca otra ruta.", 30),
        new DatosNivel(3, "Jardín de Lirios y Nubes",
            "Estanques de lirios y pilares botánicos flotan entre las nubes. Solo los arcos libres conducen hacia arriba.", 38),
        new DatosNivel(4, "Corona de Girasoles y Cristal",
            "La cima de la Torre Jardín brilla en oro y cristal. La niebla ruge detrás de ti: no mires atrás.", 46)
    };

    private DatosNivel(int numero, String nombre, String historia, double velocidadNiebla) {
        this.numero = numero;
        this.nombre = nombre;
        this.historia = historia;
        this.velocidadNiebla = velocidadNiebla;
    }

    public static DatosNivel obtener(int nivel) { return NIVELES[nivel - 1]; }

    public int getNumero() { return numero; }
    public String getNombre() { return nombre; }
    public String getHistoria() { return historia; }
    public double getVelocidadNiebla() { return velocidadNiebla; }
}
