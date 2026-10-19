package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/** Estado final: una persona administradora canceló la donación manualmente. No admite transiciones. */
public class EstadoCancelada extends EstadoDonacionStateBase {
    public EstadoCancelada() {
        super(EstadoDonacion.CANCELADA, Set.of());
    }
}
