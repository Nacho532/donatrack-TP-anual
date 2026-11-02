package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.time.LocalDateTime;

/** Un mes del historial de rankings. */
public record RankingResumenResponse(
        int anio,
        int mes,
        LocalDateTime generadoEn,
        int participantes
) {}
