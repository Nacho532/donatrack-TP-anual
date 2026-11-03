package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Estados de una entrega. Los nombres coinciden con el enum de logistica-service. */
@Getter
@RequiredArgsConstructor
public enum EstadoEntrega {
    PENDIENTE("Pendiente"),
    EN_TRASLADO("En traslado"),
    ENTREGADA("Entregada"),
    NO_RECIBIDA("No recibida");

    /** Texto que se muestra en la pantalla. */
    private final String etiqueta;
}
