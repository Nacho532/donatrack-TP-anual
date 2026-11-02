package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.time.LocalDateTime;

/** Insignia de un donante (vista del propio donante: incluye las ocultas). */
public record InsigniaResponse(
        Long id,
        Long misionId,
        String nombre,
        String descripcion,
        LocalDateTime obtenidaEn,
        boolean visible
) {}
