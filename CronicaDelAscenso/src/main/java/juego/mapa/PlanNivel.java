package juego.mapa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import juego.nucleo.Recursos;

public class PlanNivel {

    public static class EventoEnemigo {
        public final String tipo;
        public final int columna;
        public final int fila;
        public EventoEnemigo(String tipo, int columna, int fila) {
            this.tipo = tipo;
            this.columna = columna;
            this.fila = fila;
        }
    }

    public static class EventoItem {
        public final String tipo;
        public final int columna;
        public final int fila;
        public EventoItem(String tipo, int columna, int fila) {
            this.tipo = tipo;
            this.columna = columna;
            this.fila = fila;
        }
    }

    private final ArrayList<EventoEnemigo> enemigos = new ArrayList<EventoEnemigo>();
    private final ArrayList<EventoItem> items = new ArrayList<EventoItem>();

    public static PlanNivel cargar(int nivel) throws IOException {
        PlanNivel plan = new PlanNivel();
        BufferedReader br = new BufferedReader(new InputStreamReader(Recursos.abrir("/mapas/nivel" + nivel + "_plan.txt"), StandardCharsets.UTF_8));
        String linea;
        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty() || linea.startsWith("#")) {
                continue;
            }
            String[] p = linea.split("\\s+");
            if (p.length < 4) {
                continue;
            }
            int col = Integer.parseInt(p[2]);
            int fila = Integer.parseInt(p[3]);
            if (p[0].equals("ENEMIGO")) {
                plan.enemigos.add(new EventoEnemigo(p[1], col, fila));
            } else if (p[0].equals("ITEM")) {
                plan.items.add(new EventoItem(p[1], col, fila));
            }
        }
        br.close();
        return plan;
    }

    public ArrayList<EventoEnemigo> getEnemigos() { return enemigos; }
    public ArrayList<EventoItem> getItems() { return items; }
}
