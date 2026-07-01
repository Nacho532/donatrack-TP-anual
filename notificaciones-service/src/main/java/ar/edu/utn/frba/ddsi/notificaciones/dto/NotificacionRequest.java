package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

public record NotificacionRequest(
    Long destinatarioId,
    String asunto,
    String texto
) {}