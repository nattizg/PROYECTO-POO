package juego.mapa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import juego.nucleo.Configuracion;
import juego.nucleo.Recursos;

public class MapaTiles {

    public static final int TILE_OBSTACULO_MIN = 10;
    public static final int TILE_OBSTACULO_MAX = 12;
    public static final int TILE_META = 20;

    private final int nivel;
    private final int[][] matriz;
    private final Image[] tiles = new Image[21];   

    public MapaTiles(int nivel) throws IOException {
        this.nivel = nivel;
        this.matriz = leerMatriz("/mapas/nivel" + nivel + ".txt");
        for (int i = 0; i < tiles.length; i++) {
            String clave = "t" + nivel + "_" + i;
            if (Recursos.contiene(clave)) {
                tiles[i] = Recursos.get(clave);
            }
        }
    }

    private static int[][] leerMatriz(String ruta) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(Recursos.abrir(ruta), StandardCharsets.UTF_8));
        ArrayList<int[]> filas = new ArrayList<int[]>();
        String linea;
        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty() || linea.startsWith("#")) {
                continue;
            }
            String[] celdas = linea.split("\\s+");
            int[] fila = new int[celdas.length];
            for (int c = 0; c < celdas.length; c++) {
                fila[c] = Integer.parseInt(celdas[c]);
            }
            filas.add(fila);
        }
        br.close();
        return filas.toArray(new int[0][]);
    }

    public int getFilas()    { return matriz.length; }
    public int getColumnas() { return matriz[0].length; }
    public int getTile(int fila, int columna) { return matriz[fila][columna]; }
    public int getAltoMundo() { return matriz.length * Configuracion.TILE; }

    public int getUltimaFilaMeta() {
        int r = -1;
        for (int f = 0; f < matriz.length; f++) {
            for (int c = 0; c < matriz[f].length; c++) {
                if (matriz[f][c] == TILE_META) {
                    r = f;
                }
            }
        }
        return r;
    }

    public void dibujar(GraphicsContext g, int camY) {
        int t = Configuracion.TILE;
        int primera = Math.max(0, camY / t);
        int ultima = Math.min(matriz.length - 1, (camY + Configuracion.VISTA_ALTO) / t);
        for (int f = primera; f <= ultima; f++) {
            for (int c = 0; c < matriz[f].length; c++) {
                int idx = matriz[f][c];
                if (idx >= TILE_OBSTACULO_MIN && idx <= TILE_OBSTACULO_MAX) {
                    idx = 0;  
                }
                if (tiles[idx] != null) {
                    g.drawImage(tiles[idx], c * t, f * t - camY);
                }
            }
        }
    }

    public int getNivel() { return nivel; }
}
