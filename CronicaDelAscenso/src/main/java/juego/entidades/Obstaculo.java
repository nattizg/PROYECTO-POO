package juego.entidades;

import juego.logica.Partida;
import juego.nucleo.Configuracion;
import juego.nucleo.Rect;


public class Obstaculo extends Entidad {

    public Obstaculo(double x, double y, int nivel, char tipo) {
        super(x, y, Configuracion.TILE, Configuracion.TILE, "obs" + nivel + "_" + tipo);
    }

    @Override
    public void actualizar(double dt, Partida partida) {
        if (y > partida.getCamY() + Configuracion.VISTA_ALTO + Configuracion.TILE) {
            activa = false;                          
        }
    }

    @Override
    public Rect getLimites() {
        return getLimites(4);                        
    }
}
