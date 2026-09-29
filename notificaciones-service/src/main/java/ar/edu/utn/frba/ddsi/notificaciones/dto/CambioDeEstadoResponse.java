package ar.edu.utn.frba.ddsi.notificaciones.dto;

import java.time.LocalDateTime;

public record CambioDeEstadoResponse(
    String estadoAnterior,
    String estadoNuevo,
    LocalDateTime fecha,
    String motivo
) {}
