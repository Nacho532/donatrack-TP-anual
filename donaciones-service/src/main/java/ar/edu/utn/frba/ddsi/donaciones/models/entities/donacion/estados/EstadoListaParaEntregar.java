package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/**
 * Hay una ruta planificada que incluye esta donación (Servicio de Logística).
 * Pasa a EN_TRASLADO cuando el camión asignado inicia el recorrido.
 */
public class EstadoListaParaEntregar extends EstadoDonacionStateBase {
    public EstadoListaParaEntregar() {
        super(EstadoDonacion.LISTA_PARA_ENTREGAR, Set.of(EstadoDonacion.EN_TRASLADO));
    }
}
