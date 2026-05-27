package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.TwilioClient;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import org.springframework.stereotype.Component;

@Component
public class NotificadorSMS implements Notificador {

  private final TwilioClient twilioClient;

  @Override
  public TipoMedioDeContacto getTipo() {
    return TipoMedioDeContacto.TELEFONO;
  }

  public NotificadorSMS(TwilioClient twilioClient) {
    this.twilioClient = twilioClient;
  }

  @Override
  public void enviar(Mensaje mensaje, MedioDeContacto contacto) {
    twilioClient.enviarSMS(contacto.getContacto(), mensaje.getTexto());
  }
}

