# Informe del Proyecto – Crónica del Ascenso: El Jardín de Cristal y Flores
Curso: Programación Orientada a Objetos – UNAH

## 1. Trama
En un mundo cubierto por niebla tóxica, antiguas civilizaciones levantaron Torres Jardín de Purificación que
ascienden hacia el cielo limpio. **Lyra**, Guardiana Botánica (un hada coronada de flores con su Proyector de Pulso
floral), debe escalar terrazas y pasarelas florales mientras desde abajo sube una marea de niebla corrosiva que
impide retroceder.

## 2. Niveles
| Nivel | Nombre | Ambiente | Obstáculos (a / b / c) | Niebla |
|---|---|---|---|---|
| 1 | Pradera de Margaritas y Tréboles | césped, sendero de piedra, margaritas | maceta con margaritas / arbusto de trébol espinoso / roca con hongos | 22 px/s |
| 2 | Terrazas de Rosales y Terracota | losas cálidas, rosas, enredaderas | cantero de rosas / jardinera alargada / enredadera espinosa | 30 px/s |
| 3 | Jardín de Lirios y Nubes | pisos claros, pilares botánicos | estanque de lirios / pilar botánico / capullo de lirio gigante | 38 px/s |
| 4 | Corona de Girasoles y Cristal | baldosas doradas, muros de cristal | girasol gigante / cristal floral / estructura de cristal | 46 px/s |

## 3. Personajes
- **Lyra** (`Jugador`): 8 direcciones, hitbox central de 16×22, 3 vidas (máx. 5), invulnerable 1,6 s tras un golpe.
- **Capullo Rodante** (`CapulloRodante`): 2 golpes, 100 pts, línea recta hacia Lyra.
- **Avispa Espina** (`AvispaEspina`): 1 golpe, 150 pts, rápida, zigzag.
- **Escarabajo Pétalo** (`EscarabajoPetalo`): 3 golpes, 250 pts, se enfurece con cada golpe (sobrescribe `recibirGolpe`).
- **Ítems** (`Item.Tipo`): corazón-flor (+1 vida), pétalo (+50), cristal floral (+150).

## 4. Recursos
- Sprites, tiles y marcos en formato PNG con transparencia (en estilo pixel-art) y fondos en JPG; el hada Lyra, el marco floral, el arbusto y los fondos parten de las imágenes de referencia entregadas.
- Todas las imágenes se indexan en `/img/indice.txt` y se cargan una sola vez al inicio en un `HashMap<String, Image>` (`javafx.scene.image.Image`) dentro de la clase `Recursos`.
- Archivos de texto plano para los mapas de tiles (`nivel1.txt` a `nivel4.txt`), la aparición planificada de enemigos e ítems (`nivel1_plan.txt` a `nivel4_plan.txt`) y el almacenamiento del Top 10 de puntuaciones (`puntuaciones.txt`).
- Efectos de sonido sintetizados en memoria mediante la clase `Sonido` (opcional).

## 5. Diseño POO
- **Herencia**: `Entidad` (abstracta) → `Jugador`, `Enemigo` (abstracta) → 3 enemigos, `Proyectil`, `Obstaculo`, `Item`, `Destello`.
- **Polimorfismo / método plantilla**: `Enemigo.actualizar()` es final y delega en `mover()`, abstracto.
- **Sobrescritura**: `getLimites()` (Jugador, Obstaculo, Enemigo), `dibujar()`, `claveActual()`, `recibirGolpe(int)`.
- **Sobrecarga**: `getLimites()`/`getLimites(int)`, `recibirGolpe()`/`recibirGolpe(int)`, `Teclado.fuePulsada(k)`/`(k1,k2)`, constructores de `GestorPuntuaciones`.
- **Encapsulamiento**: atributos privados/protegidos con getters; `Configuracion` con constantes.
- **Enum**: `EstadoJuego`, `Partida.Resultado`, `Item.Tipo`. **Archivos**: mapas, planes y Top 10. **GUI**: JavaFX (`Canvas` + `GraphicsContext`).

## 6. Ciclo de juego
`AplicacionJuego` (lanzada por `Main`) carga recursos → `PanelJuego.iniciar()` → en cada cuadro (`AnimationTimer`): actualizar (`Partida.actualizar`: jugador, cámara, niebla, apariciones, entidades, colisiones, reciclaje) y pintar → fin (Game Over/Victoria, registro del Top 10).

## 7. Retos técnicos
1. **Scroll con límite inferior**: la cámara solo sube (`camY` decrece) y Lyra queda limitada a la ventana visible.
2. **Niebla ascendente** acotada a `MARGEN_NIEBLA` bajo la pantalla para que siempre presione.
3. **Apariciones planificadas**: cada enemigo se activa cuando `camY` alcanza su fila (`nivelN_plan.txt`), no al azar.
4. **Mapas jugables**: los niveles se arman con segmentos y se validan con BFS (siempre hay ruta libre).
5. **Normalización diagonal** para velocidad uniforme.
6. **Concurrencia**: `AnimationTimer` corre en el hilo de JavaFX y evita problemas con las listas compartidas; el diálogo modal detiene el reloj.
7. **Reciclaje**: `removeIf` elimina entidades destruidas o fuera de pantalla.
8. **Interfaz floral coherente**: marco 9-slice reutilizable, pétalos flotantes y bordes de arbustos en todas las vistas.
