package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.util.List;

/**
 * Misiones disponibles para un donante: las de su categoría actual, en orden.
 *
 * @param siguienteCategoria la categoría a la que sube al completarlas (null si ya está en la última)
 * @param todasCompletadas   true si completó todas las misiones de la última categoría
 */
public record MisionesDonanteResponse(
        Long donanteId,
        String categoria,
        String siguienteCategoria,
        boolean todasCompletadas,
        List<MisionResponse> misiones
) {}
