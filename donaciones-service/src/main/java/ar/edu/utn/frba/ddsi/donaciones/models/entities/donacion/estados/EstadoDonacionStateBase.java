package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/**
 * Base común para todos los estados: cada subclase sólo declara su
 * {@link EstadoDonacion} y el conjunto de estados a los que puede pasar.
 * La lógica de validación (transicionar) queda escrita una única vez acá.
 */
public abstract class EstadoDonacionStateBase implements EstadoDonacionState {

    private final EstadoDonacion tipo;
    private final Set<EstadoDonacion> transicionesPermitidas;

    protected EstadoDonacionStateBase(EstadoDonacion tipo, Set<EstadoDonacion> transicionesPermitidas) {
        this.tipo = tipo;
        this.transicionesPermitidas = transicionesPermitidas;
    }

    @Override
    public EstadoDonacion getTipo() {
        return tipo;
    }

    @Override
    public EstadoDonacionState transicionar(EstadoDonacion destino) {
        if (destino == tipo) {
            throw new BusinessException("La donación ya se encuentra en estado " + tipo + ".");
        }
        if (!transicionesPermitidas.contains(destino)) {
            throw new BusinessException(
                    "Transición inválida: no se puede pasar una donación de " + tipo + " a " + destino + "."
            );
        }
        return EstadoDonacionStates.of(destino);
    }

    @Override
    public String toString() {
        return tipo.name();
    }
}
