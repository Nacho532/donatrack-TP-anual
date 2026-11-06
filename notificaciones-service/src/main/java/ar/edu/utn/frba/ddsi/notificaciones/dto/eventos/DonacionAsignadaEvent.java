package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

/** Evento donaciones.donacion.asignada de donaciones-service: una donación quedó asignada a una entidad. */
public record DonacionAsignadaEvent(
    Long donacionId,
    Long donanteId,
    Long entidadId,
    String entidadRazonSocial,
    String subcategoria,
    double cantidad,
    String unidad
) {}
