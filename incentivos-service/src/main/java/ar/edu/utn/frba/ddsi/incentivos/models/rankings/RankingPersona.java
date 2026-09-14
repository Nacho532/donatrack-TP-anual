package ar.edu.utn.frba.ddsi.incentivos.models.rankings;

import java.util.UUID;

public record RankingPersona(
        String nombre,
        UUID idDonante,
        int misionesCompletadas) {
}
