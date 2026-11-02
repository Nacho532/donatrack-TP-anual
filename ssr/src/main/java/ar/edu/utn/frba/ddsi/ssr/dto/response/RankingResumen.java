package ar.edu.utn.frba.ddsi.ssr.dto.response;

import java.time.LocalDateTime;

/** Un mes del historial de rankings (GET /rankings de incentivos-service). */
public record RankingResumen(
        int anio,
        int mes,
        LocalDateTime generadoEn,
        int participantes
) {}
