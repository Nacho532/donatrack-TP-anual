package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.util.List;

/** Información agregada para las personas administradoras: totales, donantes por categoría y evolución mensual. */
public record MetricasGeneralesResponse(
        long donantes,
        long donaciones,
        long bienes,
        long entregasExitosas,
        long organizacionesAyudadas,
        long misionesCumplidas,
        List<DonantesPorCategoria> donantesPorCategoria,
        List<MetricaMensualGeneral> evolucion
) {}
