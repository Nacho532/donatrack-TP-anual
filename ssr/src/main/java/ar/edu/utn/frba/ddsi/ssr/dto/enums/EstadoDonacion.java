package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Estados de una donación. Los nombres coinciden con el enum de donaciones-service. */
@Getter
@RequiredArgsConstructor
public enum EstadoDonacion {
    REGISTRADA("Registrada"),
    EN_DEPOSITO("En depósito"),
    ASIGNADA("Asignación realizada"),
    LISTA_PARA_ENTREGAR("Lista para entregar"),
    EN_TRASLADO("En traslado"),
    ENTREGADA("Entregada"),
    ENTREGA_FALLIDA("Entrega fallida"),
    VENCIDA("Vencida"),
    CANCELADA("Cancelada");

    /** Texto que se muestra en la pantalla. */
    private final String etiqueta;
}
