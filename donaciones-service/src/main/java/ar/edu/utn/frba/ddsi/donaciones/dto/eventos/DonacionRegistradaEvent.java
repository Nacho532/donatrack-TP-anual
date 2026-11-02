package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

/**
 * Evento donaciones.donacion.registrada: lo consume incentivos-service para calcular el progreso de las
 * misiones. Se publica uno por cada donación independiente (una por subcategoría de la carga).
 *
 * @param categoria      categoría del bien (Alimentos, Vestimenta...), la que cuenta para Completitud
 * @param cantidadBienes cantidad de bienes de la donación, la que cuenta para Hábil Donador
 * @param fechaHora      momento del registro, en ISO-8601 (LocalDateTime)
 */
public record DonacionRegistradaEvent(
        Long donacionId,
        Long donanteId,
        String nombreDonante,
        String categoria,
        String subcategoria,
        Integer cantidadBienes,
        String fechaHora
) {}
