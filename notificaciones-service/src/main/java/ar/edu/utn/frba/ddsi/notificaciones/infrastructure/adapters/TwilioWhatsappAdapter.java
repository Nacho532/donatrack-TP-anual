package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters;

import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("twilioWhatsappAdapter")
public class TwilioWhatsappAdapter implements MensajeriaCliente {

  private final TwilioRestClient twilioClient;

  @Value("${twilio.whatsapp-from}")
  private String remitente;

  public TwilioWhatsappAdapter(TwilioRestClient twilioClient) {
    this.twilioClient = twilioClient;
  }

  @Override
  public void enviar(String destino, String asunto, String mensaje) {
    Message.creator(
        new PhoneNumber("whatsapp:" + destino),
        new PhoneNumber("whatsapp:" + remitente),
        mensaje
    ).create(twilioClient);
  }
}
