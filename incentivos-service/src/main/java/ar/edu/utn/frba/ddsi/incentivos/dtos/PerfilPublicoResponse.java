package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.util.List;

/** Lo que cualquiera puede ver de un donante: su categoría y las insignias que eligió mostrar. */
public record PerfilPublicoResponse(
        Long donanteId,
        String nombre,
        String categoria,
        List<InsigniaPublicaResponse> insignias
) {}
