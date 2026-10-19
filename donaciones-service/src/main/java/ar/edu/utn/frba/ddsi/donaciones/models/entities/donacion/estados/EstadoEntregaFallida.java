package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/**
 * No se pudo concretar la entrega. Según el enunciado, la donación "retorna
 * al depósito": desde acá la única transición válida es volver a EN_DEPOSITO,
 * quedando disponible para una nueva planificación de ruta.
 */
public class EstadoEntregaFallida extends EstadoDonacionStateBase {
    public EstadoEntregaFallida() {
        super(EstadoDonacion.ENTREGA_FALLIDA, Set.of(EstadoDonacion.EN_DEPOSITO));
    }
}
