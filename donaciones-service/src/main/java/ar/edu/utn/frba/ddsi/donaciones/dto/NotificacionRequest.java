package ar.edu.utn.frba.ddsi.donaciones.dto;

public record NotificacionRequest(
        Long destinatarioId,
        String asunto,
        String texto
) {}
