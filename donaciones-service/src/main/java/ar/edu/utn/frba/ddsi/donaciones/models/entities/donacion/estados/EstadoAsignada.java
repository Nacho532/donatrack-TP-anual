package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/**
 * La donación ya tiene una entidad beneficiaria confirmada
 * ({@code AsignacionService.confirmarAsignacion}). Avanza a LISTA_PARA_ENTREGAR
 * cuando el Servicio de Logística la incluya en una ruta planificada (Entrega 3).
 * Todavía puede cancelarse antes de salir a reparto.
 */
public class EstadoAsignada extends EstadoDonacionStateBase {
    public EstadoAsignada() {
        super(EstadoDonacion.ASIGNADA, Set.of(
                EstadoDonacion.LISTA_PARA_ENTREGAR,
                EstadoDonacion.CANCELADA
        ));
    }
}
