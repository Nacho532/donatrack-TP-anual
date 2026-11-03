package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Estados de una ruta. Los nombres coinciden con el enum de logistica-service. */
@Getter
@RequiredArgsConstructor
public enum EstadoRuta {
    PLANIFICADA("Planificada"),
    INICIADA("Iniciada"),
    FINALIZADA("Finalizada");

    /** Texto que se muestra en la pantalla. */
    private final String etiqueta;
}
