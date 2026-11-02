package ar.edu.utn.frba.ddsi.incentivos.eventos;

/**
 * Evento donaciones.donacion.registrada que publica donaciones-service por cada donación
 * (una por subcategoría de la carga). fechaHora en ISO-8601 (LocalDateTime).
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
