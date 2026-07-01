package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters.MensajeriaCliente;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class NotificadorWhatsapp implements Notificador {

  private final MensajeriaCliente cliente;

  @Override
  public TipoMedioDeContacto getTipo() {
    return TipoMedioDeContacto.WHATSAPP;
  }

  public NotificadorWhatsapp(@Qualifier("twilioWhatsappAdapter") MensajeriaCliente cliente) {
    this.cliente = cliente;
  }

  @Override
  public void enviar(Mensaje mensaje, MedioDeContacto contacto) {
    cliente.enviar(contacto.getContacto(),"", mensaje.getTexto());
  }
}
