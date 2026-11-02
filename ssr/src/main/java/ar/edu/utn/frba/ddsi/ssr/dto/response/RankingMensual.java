package ar.edu.utn.frba.ddsi.ssr.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/** Ranking guardado de un mes (GET /rankings/{anio}/{mes} de incentivos-service). */
public record RankingMensual(
        int anio,
        int mes,
        LocalDateTime generadoEn,
        List<PosicionRanking> posiciones
) {

    public RankingMensual {
        posiciones = posiciones == null ? List.of() : List.copyOf(posiciones);
    }

    /** Los tres primeros: se destacan arriba de la tabla. */
    public List<PosicionRanking> podio() {
        return posiciones.stream().limit(3).toList();
    }
}
