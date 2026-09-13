package ar.edu.utn.frba.ddsi.incentivos.dtos;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

import java.util.UUID;

public record NotificacionRequest(
    UUID destinatarioId,
    String contacto, // "facu@gmail.com" o "+5411..."
    String medio, // EMAIL, TELEFONO, WHATSAPP
    String asunto, // puede ser null para SMS/WhatsApp
    String texto
) {
}
