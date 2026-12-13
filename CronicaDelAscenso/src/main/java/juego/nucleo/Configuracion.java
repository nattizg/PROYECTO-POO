package juego.nucleo;

public final class Configuracion {

    private Configuracion() { }

    public static final int TILE = 32;                       
    public static final int COLUMNAS = 15;                   
    public static final int VISTA_ANCHO = COLUMNAS * TILE;   
    public static final int VISTA_ALTO = 640;                
    public static final int HUD_ANCHO = 200;                 
    public static final int VENTANA_ANCHO = VISTA_ANCHO + HUD_ANCHO;
    public static final int VENTANA_ALTO = VISTA_ALTO;
    public static final int MS_POR_CUADRO = 16;              

    
    public static final int UMBRAL_SUPERIOR = 250;
    public static final int MARGEN_NIEBLA = 150;

    public static final boolean OBSTACULO_ES_LETAL = true;
    public static final int VIDAS_INICIALES = 3;
    public static final int VIDAS_MAXIMAS = 5;
    public static final int TOTAL_NIVELES = 4;
    public static final int TOP_PUNTUACIONES = 10;
    public static final int PUNTOS_BONO_NIVEL = 1000;
    public static final int PIXELES_POR_PUNTO = 16;          
}
