package ar.edu.utn.frba.ddsi.ssr.dto.request;

/** Cuerpo de POST/PUT /entidades-beneficiarias/{id}/necesidades (DatosRecibidosNecesidad de donaciones-service). */
public record NecesidadRequest(
        Long subcategoriaId,
        String descripcion,
        double cantidad,
        String unidad,
        String tipo,
        String fechaVencimiento,  // LocalDateTime ISO; null si no tiene (las recurrentes la calcula donaciones)
        String periodicidad       // SEMANAL o MENSUAL en las recurrentes; null en las extraordinarias
) {}
