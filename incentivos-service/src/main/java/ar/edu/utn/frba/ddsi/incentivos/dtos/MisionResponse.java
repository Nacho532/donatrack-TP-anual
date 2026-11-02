package ar.edu.utn.frba.ddsi.incentivos.dtos;

/**
 * Una misión de la categoría del donante con su progreso.
 *
 * @param restante     distancia al objetivo (0 si está completada)
 * @param rachaPerdida true si la misión es una Racha y el donante perdió lo acumulado por un mes sin donar
 */
public record MisionResponse(
        Long id,
        String nombre,
        String tipo,
        String descripcion,
        EstadoMision estado,
        int progreso,
        int objetivo,
        int restante,
        boolean rachaPerdida
) {}
