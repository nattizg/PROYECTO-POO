package juego.logica;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import juego.entidades.AvispaEspina;
import juego.entidades.CapulloRodante;
import juego.entidades.Destello;
import juego.entidades.Enemigo;
import juego.entidades.EscarabajoPetalo;
import juego.entidades.Item;
import juego.entidades.Jugador;
import juego.entidades.Obstaculo;
import juego.entidades.Proyectil;
import juego.mapa.DatosNivel;
import juego.mapa.MapaTiles;
import juego.mapa.PlanNivel;
import juego.nucleo.Colores;
import juego.nucleo.Configuracion;
import juego.nucleo.Rect;
import juego.nucleo.Sonido;
import juego.nucleo.Teclado;


public class Partida {

    public enum Resultado { EN_CURSO, NIVEL_COMPLETO, DERROTA }

    private final Teclado teclado;

    private int nivel;
    private DatosNivel datos;
    private MapaTiles mapa;
    private Jugador jugador;

    private final ArrayList<Enemigo> enemigos = new ArrayList<Enemigo>();
    private final ArrayList<Proyectil> proyectiles = new ArrayList<Proyectil>();
    private final ArrayList<Obstaculo> obstaculos = new ArrayList<Obstaculo>();
    private final ArrayList<Item> items = new ArrayList<Item>();
    private final ArrayList<Destello> destellos = new ArrayList<Destello>();
    private final ArrayList<PlanNivel.EventoEnemigo> pendientes = new ArrayList<PlanNivel.EventoEnemigo>();

    private double camY;            
    private double camYInicial;
    private double nieblaY;       
    private double metaY;
    private double tiempoNivel;
    private double alturaAcumulada;
    private int puntos;
    private Resultado resultado = Resultado.EN_CURSO;
    private String motivoDerrota = "";

    public Partida(Teclado teclado) {
        this.teclado = teclado;
    }

    public void nuevaPartida() {
        puntos = 0;
        cargarNivel(1, Configuracion.VIDAS_INICIALES);
    }

    public void siguienteNivel() {
        cargarNivel(nivel + 1, jugador.getVidas());
    }

    private void cargarNivel(int numero, int vidas) {
        try {
            nivel = numero;
            datos = DatosNivel.obtener(numero);
            mapa = new MapaTiles(numero);
            PlanNivel plan = PlanNivel.cargar(numero);

            enemigos.clear();
            proyectiles.clear();
            obstaculos.clear();
            items.clear();
            destellos.clear();
            pendientes.clear();

            for (int f = 0; f < mapa.getFilas(); f++) {
                for (int c = 0; c < mapa.getColumnas(); c++) {
                    int t = mapa.getTile(f, c);
                    if (t >= MapaTiles.TILE_OBSTACULO_MIN && t <= MapaTiles.TILE_OBSTACULO_MAX) {
                        char letra = (char) ('a' + (t - MapaTiles.TILE_OBSTACULO_MIN));
                        obstaculos.add(new Obstaculo(c * Configuracion.TILE, f * Configuracion.TILE, numero, letra));
                    }
                }
            }
            for (PlanNivel.EventoItem e : plan.getItems()) {
                items.add(new Item(e.columna * Configuracion.TILE + 4, e.fila * Configuracion.TILE + 4, Item.Tipo.desdeTexto(e.tipo)));
            }
            pendientes.addAll(plan.getEnemigos());

            camY = mapa.getAltoMundo() - Configuracion.VISTA_ALTO;
            camYInicial = camY;
            jugador = new Jugador(Configuracion.VISTA_ANCHO / 2.0 - 25, camY + Configuracion.VISTA_ALTO - 90, vidas);
            nieblaY = camY + Configuracion.VISTA_ALTO + Configuracion.MARGEN_NIEBLA;
            metaY = (mapa.getUltimaFilaMeta() + 1) * Configuracion.TILE;
            tiempoNivel = 0;
            alturaAcumulada = 0;
            resultado = Resultado.EN_CURSO;
            motivoDerrota = "";
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar el nivel " + numero + ": " + e.getMessage(), e);
        }
    }

    public void actualizar(double dt) {
        if (resultado != Resultado.EN_CURSO) {
            return;
        }
        tiempoNivel += dt;

        jugador.actualizar(dt, this);
        actualizarCamara();

        nieblaY -= datos.getVelocidadNiebla() * dt;
        nieblaY = Math.min(nieblaY, camY + Configuracion.VISTA_ALTO + Configuracion.MARGEN_NIEBLA);

        activarEnemigosPlanificados();

        for (Enemigo e : enemigos) e.actualizar(dt, this);
        for (Proyectil p : proyectiles) p.actualizar(dt, this);
        for (Obstaculo o : obstaculos) o.actualizar(dt, this);
        for (Item i : items) i.actualizar(dt, this);
        for (Destello d : destellos) d.actualizar(dt, this);

        detectarColisiones();
        comprobarFinDeNivel();
        reciclar();
    }

    private void actualizarCamara() {
        double nueva = Math.max(0, jugador.getY() - Configuracion.UMBRAL_SUPERIOR);
        if (nueva < camY) {
            alturaAcumulada += camY - nueva;
            while (alturaAcumulada >= Configuracion.PIXELES_POR_PUNTO) {
                puntos++;
                alturaAcumulada -= Configuracion.PIXELES_POR_PUNTO;
            }
            camY = nueva;
        }
    }

    private void activarEnemigosPlanificados() {
        Iterator<PlanNivel.EventoEnemigo> it = pendientes.iterator();
        while (it.hasNext()) {
            PlanNivel.EventoEnemigo ev = it.next();
            if (camY <= ev.fila * Configuracion.TILE) {
                enemigos.add(crearEnemigo(ev.tipo, ev.columna * Configuracion.TILE, camY - 42));
                it.remove();
            }
        }
    }

    private Enemigo crearEnemigo(String tipo, double x, double y) {
        if (tipo.equals("avispa")) return new AvispaEspina(x, y);
        if (tipo.equals("escarabajo")) return new EscarabajoPetalo(x, y);
        return new CapulloRodante(x, y);
    }

    private void detectarColisiones() {
        int cam = (int) camY;

        for (Proyectil p : proyectiles) {
            if (!p.isActiva()) continue;
            Rect rp = p.getLimites();
            for (Obstaculo o : obstaculos) {
                if (o.isActiva() && o.estaEnPantalla(cam) && rp.intersects(o.getLimites())) {
                    p.destruir();
                    destellos.add(Destello.petalo(p.getCentroX(), p.getY()));
                    break;
                }
            }
            if (!p.isActiva()) continue;
            for (Enemigo e : enemigos) {
                if (e.isActiva() && rp.intersects(e.getLimites())) {
                    p.destruir();
                    if (e.recibirGolpe()) {
                        puntos += e.getPuntos();
                        explosionDePetalos(e.getCentroX(), e.getCentroY(), 14);
                        Sonido.golpe();
                    } else {
                        destellos.add(Destello.petalo(p.getCentroX(), p.getY()));
                    }
                    break;
                }
            }
        }

        Rect rj = jugador.getLimites();

        for (Obstaculo o : obstaculos) {
            if (o.isActiva() && o.estaEnPantalla(cam) && rj.intersects(o.getLimites())) {
                if (Configuracion.OBSTACULO_ES_LETAL) {
                    terminarConDerrota("Chocaste con un obstáculo del jardín.");
                    return;
                } else if (jugador.esVulnerable()) {
                    jugador.perderVida();
                    Sonido.golpe();
                }
            }
        }

        for (Enemigo e : enemigos) {
            if (e.isActiva() && jugador.esVulnerable() && rj.intersects(e.getLimites())) {
                jugador.perderVida();
                e.destruir();
                explosionDePetalos(e.getCentroX(), e.getCentroY(), 10);
                Sonido.golpe();
            }
        }

        for (Item i : items) {
            if (i.isActiva() && rj.intersects(i.getLimites())) {
                i.destruir();
                puntos += i.getTipo().getPuntos();
                if (i.getTipo() == Item.Tipo.VIDA) {
                    jugador.ganarVida();
                    Sonido.vida();
                } else {
                    Sonido.item();
                }
                explosionDePetalos(i.getCentroX(), i.getCentroY(), 8);
            }
        }

        if (jugador.getVidas() <= 0) {
            terminarConDerrota("Tus fuerzas florales se agotaron.");
            return;
        }
        if (rj.y + rj.height > nieblaY + 6) {
            terminarConDerrota("La niebla corrosiva te alcanzó.");
        }
    }

    private void explosionDePetalos(double cx, double cy, int cantidad) {
        for (int k = 0; k < cantidad; k++) {
            destellos.add(Destello.petalo(cx, cy));
        }
    }

    private void terminarConDerrota(String motivo) {
        resultado = Resultado.DERROTA;
        motivoDerrota = motivo;
        Sonido.derrota();
    }

    private void comprobarFinDeNivel() {
        if (resultado == Resultado.EN_CURSO && jugador.getCentroY() < metaY) {
            resultado = Resultado.NIVEL_COMPLETO;
            puntos += Configuracion.PUNTOS_BONO_NIVEL + jugador.getVidas() * 100;
            Sonido.nivel();
        }
    }

    private void reciclar() {
        enemigos.removeIf(e -> !e.isActiva());
        proyectiles.removeIf(p -> !p.isActiva());
        obstaculos.removeIf(o -> !o.isActiva());
        items.removeIf(i -> !i.isActiva());
        destellos.removeIf(d -> !d.isActiva());
    }

    public void dibujar(GraphicsContext g) {
        g.save();                                            
        g.beginPath();
        g.rect(0, 0, Configuracion.VISTA_ANCHO, Configuracion.VISTA_ALTO);
        g.clip();                                            
        int cam = (int) Math.floor(camY);

        mapa.dibujar(g, cam);
        for (Item i : items) if (i.estaEnPantalla(cam)) i.dibujar(g, cam);
        for (Obstaculo o : obstaculos) if (o.estaEnPantalla(cam)) o.dibujar(g, cam);
        for (Enemigo e : enemigos) e.dibujar(g, cam);
        for (Proyectil p : proyectiles) p.dibujar(g, cam);
        jugador.dibujar(g, cam);
        for (Destello d : destellos) d.dibujar(g, cam);
        dibujarNiebla(g, cam);

        g.restore();                                         
    }

    private void dibujarNiebla(GraphicsContext g, int cam) {
        int top = (int) (nieblaY - cam);
        int w = Configuracion.VISTA_ANCHO, h = Configuracion.VISTA_ALTO;
        if (top >= h + 40) return;
        g.setFill(new LinearGradient(0, top - 70, 0, top + 30, false, CycleMethod.NO_CYCLE,
                new Stop(0, Colores.rgba(130, 80, 160, 0)), new Stop(1, Colores.rgba(96, 52, 128, 220))));
        g.fillRect(0, top - 70, w, 100);
        g.setFill(Colores.rgba(86, 44, 118, 228));
        g.fillRect(0, top + 30, w, Math.max(0, h - (top + 30)));
        for (int i = 0; i < 16; i++) {                      
            double ondas = Math.sin(tiempoNivel * 0.9 + i * 1.3);
            int r = 26 + (i % 3) * 9;
            int x = (int) (i * 34 - 20 + Math.sin(tiempoNivel * 0.6 + i) * 18);
            int y = (int) (top - 12 + ondas * 9 + (i % 2) * 10);
            g.setFill(Colores.rgba(176, 128, 208, 95));
            g.fillOval(x, y, r * 2, r);
        }
        for (int i = 0; i < 9; i++) {                       
            double sube = (tiempoNivel * 24 + i * 47) % 120;
            int x = (i * 61 + 17) % w;
            int y = (int) (top + 100 - sube);
            g.setStroke(Colores.rgba(176, 255, 160, 110));
            g.strokeOval(x, y, 7 + i % 4 * 2, 7 + i % 4 * 2);
        }
    }

    public Teclado getTeclado() { return teclado; }
    public Jugador getJugador() { return jugador; }
    public double getCamY() { return camY; }
    public int getNivel() { return nivel; }
    public DatosNivel getDatos() { return datos; }
    public int getPuntos() { return puntos; }
    public Resultado getResultado() { return resultado; }
    public String getMotivoDerrota() { return motivoDerrota; }
    public double getTiempoNivel() { return tiempoNivel; }
    public void agregarProyectil(Proyectil p) { proyectiles.add(p); }
    public void agregarDestello(Destello d) { destellos.add(d); }
    public boolean esUltimoNivel() { return nivel >= Configuracion.TOTAL_NIVELES; }

    public double getProgreso() {
        double total = camYInicial;
        if (total <= 0) return 1;
        return Math.max(0, Math.min(1, (camYInicial - camY) / total));
    }

    public double getPeligroNiebla() {
        double distancia = nieblaY - (jugador.getY() + jugador.getAlto());
        return Math.max(0, Math.min(1, 1 - distancia / 260.0));
    }
}
