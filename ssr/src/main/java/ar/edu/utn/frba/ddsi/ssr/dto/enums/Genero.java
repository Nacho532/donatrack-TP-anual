package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Opciones de género. Los nombres coinciden con el enum de donaciones-service. */
@Getter
@RequiredArgsConstructor
public enum Genero {
    FEMENINO("Femenino"),
    MASCULINO("Masculino"),
    INDEFINIDO("Otro / prefiero no decirlo");

    /** Texto que se muestra en el formulario. */
    private final String etiqueta;
}
