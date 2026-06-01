package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.time.LocalDate;

public record DonacionReponse(
        Long idDonacion,
        Long donanteId,
        String categoria,
        LocalDate fecha
) {
}
