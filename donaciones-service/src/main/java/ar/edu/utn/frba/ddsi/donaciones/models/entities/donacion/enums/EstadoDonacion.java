package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums;

/**
 * Etiqueta persistente/serializable del estado de una donación (la usan
 * DTOs, repositorios y filtros). Las reglas de qué transición es válida
 * desde cada estado NO viven acá: están encapsuladas en el patrón State
 * del paquete {@code donacion.estados} (ver EstadoDonacionState),
 * consultado por {@code DonacionIndependiente.cambiarEstado(...)}.
 * <p>
 * Los valores siguen el Diagrama de Estados de una donación (Figura 2 del
 * enunciado): REGISTRADA es sólo un pseudo-estado inicial que nunca queda
 * asignado a una donación real (aparece únicamente como estadoAnterior en
 * la primera entrada del historial).
 */
public enum EstadoDonacion {
    REGISTRADA,
    EN_DEPOSITO,
    ASIGNADA,
    LISTA_PARA_ENTREGAR,
    EN_TRASLADO,
    ENTREGADA,
    ENTREGA_FALLIDA,
    VENCIDA,
    CANCELADA
}