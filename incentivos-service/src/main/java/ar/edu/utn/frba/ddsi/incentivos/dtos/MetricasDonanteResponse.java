package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.util.List;

/**
 * Métricas de actividad de un donante: período actual (el mes en curso) y acumulado, el mes anterior
 * para la comparación mensual, la evolución de los últimos meses y su posición en el ranking.
 */
public record MetricasDonanteResponse(
        Long donanteId,
        TotalesActividad acumulado,
        TotalesActividad periodoActual,
        TotalesActividad mesAnterior,
        List<MetricaMensual> evolucion,
        PosicionDonante ranking
) {}
