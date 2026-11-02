package ar.edu.utn.frba.ddsi.incentivos.dtos;

/** Un mes de la evolución general del sistema. */
public record MetricaMensualGeneral(
        int anio,
        int mes,
        long donaciones,
        long bienes,
        long donantesActivos,
        long entregasExitosas,
        long misionesCumplidas
) {}
