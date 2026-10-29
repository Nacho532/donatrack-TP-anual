package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Estados de un camión. Los nombres coinciden con el enum de logistica-service. */
@Getter
@RequiredArgsConstructor
public enum EstadoCamion {
    DISPONIBLE("Disponible"),
    EN_RUTA("En ruta"),
    FUERA_DE_SERVICIO("Fuera de servicio");

    /** Texto que se muestra en la pantalla. */
    private final String etiqueta;
}
