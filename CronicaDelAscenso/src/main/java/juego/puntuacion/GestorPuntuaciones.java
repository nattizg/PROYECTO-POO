package juego.puntuacion;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import juego.nucleo.Configuracion;

public class GestorPuntuaciones {

    private final File archivo;
    private final ArrayList<Registro> registros = new ArrayList<Registro>();

    public GestorPuntuaciones() {
        File carpeta = new File("resources");
        archivo = carpeta.isDirectory() ? new File(carpeta, "puntuaciones.txt") : new File("puntuaciones.txt");
        cargar();
    }

    public GestorPuntuaciones(File archivo) {      
        this.archivo = archivo;
        cargar();
    }

    public final void cargar() {
        registros.clear();
        if (!archivo.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                int sep = linea.lastIndexOf(';');
                if (linea.isEmpty() || linea.startsWith("#") || sep < 0) {
                    continue;
                }
                try {
                    registros.add(new Registro(linea.substring(0, sep), Integer.parseInt(linea.substring(sep + 1).trim())));
                } catch (NumberFormatException ignorada) {
                    // línea dañada: se omite
                }
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer " + archivo + ": " + e.getMessage());
        }
        ordenarYRecortar();
    }

    private void ordenarYRecortar() {
        Collections.sort(registros);
        while (registros.size() > Configuracion.TOP_PUNTUACIONES) {
            registros.remove(registros.size() - 1);
        }
    }

    /** true si el puntaje entra al Top 10. */
    public boolean calificaParaTop10(int puntos) {
        if (puntos <= 0) return false;
        return registros.size() < Configuracion.TOP_PUNTUACIONES
                || puntos > registros.get(registros.size() - 1).getPuntos();
    }

    public int registrar(String nombre, int puntos) {
        String limpio = nombre.replace(';', ' ').trim();
        if (limpio.isEmpty()) limpio = "Lyra";
        if (limpio.length() > 14) limpio = limpio.substring(0, 14);
        Registro nuevo = new Registro(limpio, puntos);
        registros.add(nuevo);
        ordenarYRecortar();
        guardar();
        return registros.indexOf(nuevo) + 1;
    }

    public void guardar() {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            pw.println("# Top 10 - Cronica del Ascenso (nombre;puntos)");
            for (Registro r : registros) {
                pw.println(r.getNombre() + ";" + r.getPuntos());
            }
        } catch (IOException e) {
            System.err.println("No se pudo guardar " + archivo + ": " + e.getMessage());
        }
    }

    public List<Registro> getRegistros() { return Collections.unmodifiableList(registros); }
    public int getMejor() { return registros.isEmpty() ? 0 : registros.get(0).getPuntos(); }
}
