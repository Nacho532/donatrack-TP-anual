package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.time.LocalDateTime;

public record InsigniaPublicaResponse(
        String nombre,
        String descripcion,
        LocalDateTime obtenidaEn
) {}
