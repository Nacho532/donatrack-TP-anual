package ar.edu.utn.frba.ddsi.notificaciones.infrastructure;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TwilioClient {

  @Value("${twilio.account-sid}")
  private String accountSid;

  @Value("${twilio.auth-token}")
  private String authToken;

  @Value("${twilio.whatsapp-from}")
  private String whatsappFrom;

  @Value("${twilio.sms-from}")
  private String smsFrom;

  @PostConstruct
  public void init() {
    Twilio.init(accountSid, authToken);
  }

  public void enviarWhatsapp(String destinatario, String texto) {
    Message.creator(
        new PhoneNumber("whatsapp:" + destinatario),
        new PhoneNumber("whatsapp:" + whatsappFrom),
        texto
    ).create();
  }

  public void enviarSMS(String destinatario, String texto) {
    Message.creator(
        new PhoneNumber(destinatario),
        new PhoneNumber(smsFrom),
        texto
    ).create();
  }
}
