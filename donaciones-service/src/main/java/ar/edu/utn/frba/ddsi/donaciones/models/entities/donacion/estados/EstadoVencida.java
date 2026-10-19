package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/** Estado final: una persona administradora marcó la donación como vencida. No admite transiciones. */
public class EstadoVencida extends EstadoDonacionStateBase {
    public EstadoVencida() {
        super(EstadoDonacion.VENCIDA, Set.of());
    }
}
