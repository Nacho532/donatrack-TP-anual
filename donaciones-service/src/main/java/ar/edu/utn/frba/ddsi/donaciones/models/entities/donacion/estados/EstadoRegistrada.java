package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Set;

/**
 * Pseudo-estado inicial (ver Figura 2: el círculo negro antes de "En depósito").
 * Ninguna {@code DonacionIndependiente} queda "sentada" en este estado: sólo
 * aparece como {@code estadoAnterior} en la primera entrada del historial,
 * generada por el propio constructor.
 */
public class EstadoRegistrada extends EstadoDonacionStateBase {
    public EstadoRegistrada() {
        super(EstadoDonacion.REGISTRADA, Set.of(EstadoDonacion.EN_DEPOSITO));
    }
}
