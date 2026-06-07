package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters.MensajeriaCliente;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class NotificadorSMS implements Notificador {

  private final MensajeriaCliente cliente;

  @Override
  public TipoMedioDeContacto getTipo() {
    return TipoMedioDeContacto.TELEFONO;
  }

  public NotificadorSMS(@Qualifier("twilioSmsAdapter") MensajeriaCliente cliente) {
    this.cliente = cliente;
  }

  @Override
  public void enviar(Mensaje mensaje, MedioDeContacto contacto) {
    cliente.enviar(contacto.getContacto(), "", mensaje.getTexto());
  }
}

