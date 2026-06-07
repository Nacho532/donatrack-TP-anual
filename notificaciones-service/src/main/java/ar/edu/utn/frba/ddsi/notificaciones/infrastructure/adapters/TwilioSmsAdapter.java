package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters;

import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("twilioSmsAdapter")
public class TwilioSmsAdapter implements MensajeriaCliente {
  private final TwilioRestClient twilioClient;

  @Value("${twilio.sms-from}")
  private String remitente;

  public TwilioSmsAdapter(TwilioRestClient twilioClient) {
    this.twilioClient = twilioClient;
  }

  @Override
  public void enviar(String destino, String asunto,String mensaje) {
    Message.creator(
        new PhoneNumber(destino),
        new PhoneNumber(remitente),
        mensaje
    ).create(twilioClient);
  }
}
