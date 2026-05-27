package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.EmailClient;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import org.springframework.stereotype.Component;

@Component
public class NotificadorEmail implements Notificador {

  private final EmailClient emailClient;

  public NotificadorEmail(EmailClient emailClient) {
    this.emailClient = emailClient;
  }

  @Override
  public TipoMedioDeContacto getTipo() {
    return TipoMedioDeContacto.EMAIL;
  }

  @Override
  public void enviar(Mensaje mensaje, MedioDeContacto contacto) {
    emailClient.enviarEmail(
        contacto.getContacto(),
        mensaje.getAsunto(),
        mensaje.getTexto()
    );
  }
}