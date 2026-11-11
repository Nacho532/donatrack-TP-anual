package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/** Notificación de la bandeja del usuario (GET /api/v1/notificaciones/mias de notificaciones-service). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NotificacionBandeja(String id, String asunto, String texto, String medio, String estado, LocalDateTime fecha) {

    /** "Email", "SMS", "WhatsApp" o el nombre que venga. */
    public String medioTexto() {
        if (medio == null) return "";
        return switch (medio) {
            case "EMAIL" -> "Email";
            case "SMS" -> "SMS";
            case "WHATSAPP" -> "WhatsApp";
            case "TELEGRAM" -> "Telegram";
            default -> medio.charAt(0) + medio.substring(1).toLowerCase();
        };
    }

    /** Para quien la recibe: si le llegó, si se está reintentando o si no se pudo enviar. */
    public String estadoTexto() {
        if (estado == null) return "Pendiente";
        return switch (estado) {
            case "ENVIADA" -> "Enviada";
            case "FALLIDA" -> "No se pudo enviar";
            case "REINTENTANDO" -> "Reintentando";
            default -> "Pendiente";
        };
    }

    public boolean fallida() {
        return "FALLIDA".equals(estado);
    }
}
