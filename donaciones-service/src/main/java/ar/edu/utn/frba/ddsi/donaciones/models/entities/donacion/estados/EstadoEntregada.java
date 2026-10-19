package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/** Estado final: la entidad beneficiaria confirmó la recepción. No admite transiciones. */
public class EstadoEntregada extends EstadoDonacionStateBase {
    public EstadoEntregada() {
        super(EstadoDonacion.ENTREGADA, Set.of());
    }
}
