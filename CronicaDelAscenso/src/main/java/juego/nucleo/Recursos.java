package juego.nucleo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import javafx.scene.image.Image;

public final class Recursos {

    private static final HashMap<String, Image> IMAGENES = new HashMap<String, Image>();

    private Recursos() { }

    public static void cargarImagenes() throws IOException {
        InputStream in = Recursos.class.getResourceAsStream("/img/indice.txt");
        if (in == null) {
            throw new IOException("No se encontró /img/indice.txt. Ejecuta el juego con la carpeta 'resources' en el classpath.");
        }
        BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String linea;
        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty() || linea.startsWith("#")) {
                continue;
            }
            String[] partes = linea.split("\\s+");
            InputStream flujo = Recursos.class.getResourceAsStream("/img/" + partes[1]);
            if (flujo == null) {
                throw new IOException("Falta la imagen: " + partes[1]);
            }
            Image imagen = new Image(flujo);                  
            flujo.close();
            if (imagen.isError()) {
                throw new IOException("No se pudo leer la imagen: " + partes[1]);
            }
            IMAGENES.put(partes[0], imagen);
        }
        br.close();
    }

    public static Image get(String clave) {
        Image im = IMAGENES.get(clave);
        if (im == null) {
            throw new IllegalArgumentException("Imagen no cargada: " + clave);
        }
        return im;
    }

    public static boolean contiene(String clave) {
        return IMAGENES.containsKey(clave);
    }

    public static InputStream abrir(String rutaAbsoluta) throws IOException {
        InputStream in = Recursos.class.getResourceAsStream(rutaAbsoluta);
        if (in == null) {
            throw new IOException("Recurso no encontrado: " + rutaAbsoluta);
        }
        return in;
    }
}
