package ar.edu.utn.frba.ddsi.donaciones.dto;

/**
 * Cuerpo de POST /notificaciones en notificaciones-service.
 * tipoDestinatario: DONANTE, ENTIDAD_BENEFICIARIA o ADMINISTRADOR.
 */
public record NotificacionRequest(
        String tipoDestinatario,
        Long idDestinatario,
        String asunto,
        String texto
) {}
