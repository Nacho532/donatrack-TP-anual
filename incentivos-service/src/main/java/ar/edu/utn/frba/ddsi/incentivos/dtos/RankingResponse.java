package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.time.LocalDateTime;
import java.util.List;

public record RankingResponse(
        int anio,
        int mes,
        LocalDateTime generadoEn,
        List<PosicionResponse> posiciones
) {}
