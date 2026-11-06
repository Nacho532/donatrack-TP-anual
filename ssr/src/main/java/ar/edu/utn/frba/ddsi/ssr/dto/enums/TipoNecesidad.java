package ar.edu.utn.frba.ddsi.ssr.dto.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Tipos de necesidad (Entrega 1). Los nombres coinciden con el enum de donaciones-service. */
@Getter
@RequiredArgsConstructor
public enum TipoNecesidad {
    RECURRENTE("Recurrente", "Consumo habitual: por ejemplo, 100 paquetes de fideos por semana."),
    EXTRAORDINARIA("Extraordinaria", "Situación puntual o emergencia: una inundación, una mudanza, un incendio.");

    /** Texto que se muestra en la pantalla. */
    private final String etiqueta;
    private final String ayuda;
}
