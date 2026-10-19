package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/**
 * El camión ya salió del depósito con esta donación a bordo. Termina en
 * ENTREGADA si la entidad beneficiaria confirma la recepción, o en
 * ENTREGA_FALLIDA si no se pudo concretar la entrega el día estipulado.
 */
public class EstadoEnTraslado extends EstadoDonacionStateBase {
    public EstadoEnTraslado() {
        super(EstadoDonacion.EN_TRASLADO, Set.of(
                EstadoDonacion.ENTREGADA,
                EstadoDonacion.ENTREGA_FALLIDA
        ));
    }
}
