package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Unidades de los bienes donados. Los nombres coinciden con el enum de donaciones-service. */
@Getter
@RequiredArgsConstructor
public enum UnidadMedida {
    UNIDADES("Unidades"),
    KILOGRAMOS("Kilogramos"),
    LITROS("Litros"),
    METROS("Metros");

    /** Texto que se muestra en el formulario. */
    private final String etiqueta;
}
