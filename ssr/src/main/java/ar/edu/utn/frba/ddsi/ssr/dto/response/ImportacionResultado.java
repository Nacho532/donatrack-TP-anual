package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Respuesta de POST /donantes/importaciones de donaciones-service: resumen de la importación del CSV. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ImportacionResultado(
        long donantesCreados,
        long donantesActualizados,
        long filasOmitidas,
        long tiempoProcesamientoMs
) {
    /** Filas que se procesaron bien (creadas + actualizadas). */
    public long filasProcesadas() {
        return donantesCreados + donantesActualizados;
    }

    /** Tiempo en segundos con un decimal, para mostrar en la vista. */
    public String segundos() {
        return String.format("%.1f", tiempoProcesamientoMs / 1000.0);
    }
}
