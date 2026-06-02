package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

public record NotificacionRequest(
        Long destinatarioId,
        String contacto,
        TipoMedioDeContacto medio,
        String asunto,
        String texto
) {}
