package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.time.LocalDateTime;
import java.util.List;

public record NotificacionDetalleResponse(
    String id,
    TipoDestinatario tipoDestinatario,
    Long idDestinatario,
    String medio,
    String contacto,
    String asunto,
    String texto,
    String estado,
    Integer intentosRealizados,
    LocalDateTime fecha,
    List<CambioDeEstadoResponse> historial
) {}
