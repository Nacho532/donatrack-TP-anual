package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.util.Map;

/**
 * Registro de instancias (una única por estado, sin atributos propios más
 * allá de sus reglas de transición, por lo que se comparten como singletons).
 * Es el único lugar del código que conoce a todas las clases de estado a la vez.
 */
public final class EstadoDonacionStates {

    private static final Map<EstadoDonacion, EstadoDonacionState> INSTANCIAS = Map.of(
            EstadoDonacion.REGISTRADA, new EstadoRegistrada(),
            EstadoDonacion.EN_DEPOSITO, new EstadoEnDeposito(),
            EstadoDonacion.ASIGNADA, new EstadoAsignada(),
            EstadoDonacion.LISTA_PARA_ENTREGAR, new EstadoListaParaEntregar(),
            EstadoDonacion.EN_TRASLADO, new EstadoEnTraslado(),
            EstadoDonacion.ENTREGADA, new EstadoEntregada(),
            EstadoDonacion.ENTREGA_FALLIDA, new EstadoEntregaFallida(),
            EstadoDonacion.VENCIDA, new EstadoVencida(),
            EstadoDonacion.CANCELADA, new EstadoCancelada()
    );

    private EstadoDonacionStates() {
    }

    public static EstadoDonacionState of(EstadoDonacion tipo) {
        EstadoDonacionState estado = INSTANCIAS.get(tipo);
        if (estado == null) {
            throw new IllegalStateException("No hay un EstadoDonacionState registrado para " + tipo);
        }
        return estado;
    }
}
