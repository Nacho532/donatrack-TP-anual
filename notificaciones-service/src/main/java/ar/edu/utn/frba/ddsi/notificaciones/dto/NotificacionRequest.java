package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

public record NotificacionRequest(
    Long destinatarioId,
   String contacto,        // "facu@gmail.com" o "+5411..."
   TipoMedioDeContacto medio, // EMAIL, TELEFONO, WHATSAPP
   String asunto,             // puede ser null para SMS/WhatsApp
   String texto
){}
