package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.util.List;

/**
 * Resumen de la importación de donantes.
 *
 * @param filasOmitidas total de filas omitidas (incluye las vacías)
 * @param errores       fila y motivo de las omitidas, hasta un máximo (las vacías no se listan)
 */
public record ImportacionDonantesResponse(
        long donantesCreados,
        long donantesActualizados,
        long filasOmitidas,
        long tiempoProcesamientoMs,
        List<FilaOmitida> errores
) {
}
