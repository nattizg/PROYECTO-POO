# Crónica del Ascenso: El Jardín de Cristal y Flores

Videojuego 2D de scroll vertical en **Java + JavaFX** (`Canvas` / `GraphicsContext` / `AnimationTimer`, sin Swing ni AWT) para el curso de
Programación Orientada a Objetos – UNAH. Estética *fairycore* inspirada en las imágenes de referencia.

## Compilar y ejecutar (Maven)
Requiere **JDK 25** (o ajusta `java.version` y `javafx.version` en el `pom.xml`) y Maven (o un IDE con soporte Maven).
JavaFX se descarga solo desde Maven: no hace falta instalarlo aparte. Desde la carpeta raíz del proyecto:

- Compilar y ejecutar: `mvn javafx:run`  (alternativa: `mvn compile exec:java`)
- Generar JAR ejecutable (incluye JavaFX): `mvn package` y luego `java -jar target/cronica-del-ascenso-1.0.jar`
- **Desde el IDE** (IntelliJ / Eclipse / NetBeans / VS Code): abre la carpeta como proyecto Maven (importa `pom.xml`) y ejecuta `juego.Main` con **Run Main**.

> Ejecuta siempre con la raíz del proyecto como directorio de trabajo (valor por defecto de los IDE): `puntuaciones.txt` se guarda en `resources/` (carpeta de la raíz, fuera de `src`).

## Controles
| Acción | Teclas |
|---|---|
| Mover (8 direcciones) | WASD o flechas |
| Pulso floral (siempre hacia arriba) | ESPACIO o Z |
| Pausa / Sonido | P / M |
| Menús | Flechas + ENTER |

## Estructura
```
src/main/java/juego/
  Main.java                 punto de entrada
  AplicacionJuego.java      aplicación JavaFX (Stage + Scene); Main solo la lanza (necesario para `java -jar`)
  nucleo/                   Configuracion, Recursos (HashMap de imágenes), Teclado, Sonido, EstadoJuego, Rect, Colores, PanelJuego (Canvas + game loop)
  mapa/                     MapaTiles (matriz de índices), PlanNivel (apariciones planificadas), DatosNivel
  entidades/                Entidad (abstracta) > Jugador, Enemigo (abstracta) > CapulloRodante / AvispaEspina / EscarabajoPetalo,
                            Proyectil, Obstaculo, Item, Destello
  logica/                   Partida (scroll, niebla, colisiones con Rect, ArrayList de entidades)
  puntuacion/               Registro, GestorPuntuaciones (Top 10 en .txt)
  ui/                       EstiloFloral, Pantallas, DialogoRecord
src/main/resources/
  img/                      PNG/JPG (tiles/, sprites/, ui/ con marco y fondos) + indice.txt
  mapas/                    nivelN.txt (matriz) y nivelN_plan.txt (enemigos/ítems por fila)
resources/
  puntuaciones.txt          Top 10 (nombre;puntos), con ejemplos iniciales (se escribe en tiempo de ejecución)
pom.xml                     configuración Maven
Informe_Proyecto.md
```

## Cómo se cumple el enunciado
- **Scroll vertical**: ancho fijo de 15 tiles; al subir de la línea `UMBRAL_SUPERIOR` la cámara avanza; la cámara nunca baja (sin retroceso) y una marea de niebla sube desde abajo.
- **8 direcciones** con vector normalizado (`Jugador.actualizar`). **Disparo** siempre hacia arriba.
- **Obstáculos** letales (regla del PDF): `Configuracion.OBSTACULO_ES_LETAL = false` los vuelve solo -1 vida. Los mapas se validaron con BFS: siempre hay ruta libre.
- **3 enemigos** planificados por fila del mapa (`nivelN_plan.txt`), destructibles y siempre persiguiendo a Lyra.
- **Tile Maps**: `int[][]` leído de `mapas/nivelN.txt`. **HashMap** de imágenes en `Recursos`. **ArrayList** de entidades en `Partida`. **Rect.intersects** en cada cuadro.
- **Top 10** en `resources/puntuaciones.txt`; si se entra al ranking aparece un diálogo floral para el nombre.
- **Sonido** opcional sintetizado con Java Sound (`javax.sound`, no es Swing) (tecla M para silenciar).
