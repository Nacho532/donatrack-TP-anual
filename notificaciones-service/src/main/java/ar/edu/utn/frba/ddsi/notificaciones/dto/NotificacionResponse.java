package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.time.LocalDateTime;

public record NotificacionResponse(
    String id,
    TipoDestinatario tipoDestinatario,
    Long idDestinatario,
    String medio,
    String estado,
    Integer intentosRealizados,
    String motivo,
    LocalDateTime fecha
) {}
