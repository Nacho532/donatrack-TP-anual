package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/**
 * Estado inicial "real" de toda donación registrada. Desde acá puede:
 * ser asignada por el algoritmo de matchmaking (ASIGNADA), vencerse
 * (VENCIDA) o ser cancelada manualmente por una persona administradora
 * (CANCELADA).
 */
public class EstadoEnDeposito extends EstadoDonacionStateBase {
    public EstadoEnDeposito() {
        super(EstadoDonacion.EN_DEPOSITO, Set.of(
                EstadoDonacion.ASIGNADA,
                EstadoDonacion.VENCIDA,
                EstadoDonacion.CANCELADA
        ));
    }
}
