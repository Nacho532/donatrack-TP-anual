package ar.edu.utn.frba.ddsi.notificaciones.dto;

import java.time.LocalDateTime;

/**
 * Una notificación tal como la ve su destinatario en la bandeja (P17): qué se le avisó, por qué medio, cuándo y si
 * llegó. No incluye el contacto ni el motivo técnico de un fallo.
 */
public record NotificacionBandejaResponse(
    String id,
    String asunto,
    String texto,
    String medio,
    String estado,
    LocalDateTime fecha
) {}
