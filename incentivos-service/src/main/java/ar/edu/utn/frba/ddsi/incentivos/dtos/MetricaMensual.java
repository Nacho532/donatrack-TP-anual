package ar.edu.utn.frba.ddsi.incentivos.dtos;

/** Un punto de la evolución por período de un donante. */
public record MetricaMensual(
        int anio,
        int mes,
        long donaciones,
        long bienes,
        long entregasExitosas
) {}
