package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Tipos de organización donante. Los nombres coinciden con el enum de donaciones-service. */
@Getter
@RequiredArgsConstructor
public enum TipoEntidad {
    GUBERNAMENTAL("Gubernamental"),
    ONG("ONG"),
    EMPRESA("Empresa"),
    INSTITUCION("Institución");

    private final String etiqueta;
}
