package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

/**
 * Una donación quedó asignada a una entidad (routing key donaciones.donacion.asignada). Notificaciones le avisa al
 * donante y a la entidad.
 */
public record DonacionAsignadaEvent(
        Long donacionId,
        Long donanteId,
        Long entidadId,
        String entidadRazonSocial,
        String subcategoria,
        double cantidad,
        String unidad
) {}
