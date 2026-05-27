package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.TwilioClient;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import org.springframework.stereotype.Component;

@Component
public class NotificadorWhatsapp implements Notificador {

  private final TwilioClient twilioClient;

  @Override
  public TipoMedioDeContacto getTipo() {
    return TipoMedioDeContacto.WHATSAPP;
  }

  public NotificadorWhatsapp(TwilioClient twilioClient) {
    this.twilioClient = twilioClient;
  }

  @Override
  public void enviar(Mensaje mensaje, MedioDeContacto contacto) {
    twilioClient.enviarWhatsapp(contacto.getContacto(), mensaje.getTexto());
  }
}
