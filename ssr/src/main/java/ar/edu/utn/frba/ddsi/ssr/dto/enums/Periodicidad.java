package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Cada cuánto se renueva una necesidad recurrente. Los nombres coinciden con el enum de donaciones-service. */
@Getter
@RequiredArgsConstructor
public enum Periodicidad {
    SEMANAL("Semanal", "por semana"),
    MENSUAL("Mensual", "por mes");

    /** Texto que se muestra en la pantalla. */
    private final String etiqueta;
    /** Para frases como "100 unidades por semana". */
    private final String porPeriodo;
}
