package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.List;

/**
 * Respuesta de POST /donantes/importaciones de donaciones-service: resumen de la importación del CSV.
 * Es Serializable porque viaja como atributo flash, que se guarda en la sesión HTTP.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ImportacionResultado(
        long donantesCreados,
        long donantesActualizados,
        long filasOmitidas,
        long tiempoProcesamientoMs,
        List<FilaOmitida> errores
) implements Serializable {

    /** Fila del CSV que no se importó: número de línea (el encabezado es la 1) y motivo. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FilaOmitida(long fila, String motivo) implements Serializable {}

    public ImportacionResultado {
        errores = errores == null ? List.of() : List.copyOf(errores);
    }

    /** Filas que se procesaron bien (creadas + actualizadas). */
    public long filasProcesadas() {
        return donantesCreados + donantesActualizados;
    }

    /** Tiempo en segundos con un decimal, para mostrar en la vista. */
    public String segundos() {
        return String.format("%.1f", tiempoProcesamientoMs / 1000.0);
    }

    /** true si hubo omitidas que no se listan (las vacías o las que superan el tope de donaciones). */
    public boolean hayOmitidasSinDetalle() {
        return filasOmitidas > errores.size();
    }
}
