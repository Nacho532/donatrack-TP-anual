package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.EmailClient;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores.*;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.TwilioClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class NotificadorTests {

  @Mock
  private TwilioClient twilioClient;

  @Mock
  private EmailClient emailClient;

  private NotificadorWhatsapp notificadorWhatsapp;
  private NotificadorSMS notificadorSMS;
  private NotificadorEmail notificadorEmail;

  @BeforeEach
  void setUp() {
    notificadorWhatsapp = new NotificadorWhatsapp(twilioClient);
    notificadorSMS = new NotificadorSMS(twilioClient);
    notificadorEmail = new NotificadorEmail(emailClient);
  }

  @Test
  void notificadorWhatsapp_enviarMensaje_delegaATwilioClient() {
    Mensaje mensaje = new Mensaje("", "Tu donación fue entregada");
    MedioDeContacto contacto = new MedioDeContacto(
        TipoMedioDeContacto.WHATSAPP, "+541121679676"
    );

    assertDoesNotThrow(() -> notificadorWhatsapp.enviar(mensaje, contacto));

    verify(twilioClient).enviarWhatsapp("+541121679676", "Tu donación fue entregada");
  }

  @Test
  void notificadorSMS_enviarMensaje_delegaATwilioClient() {
    Mensaje mensaje = new Mensaje("", "Tu donación fue asignada");
    MedioDeContacto contacto = new MedioDeContacto(
        TipoMedioDeContacto.TELEFONO, "+5411555555"
    );

    assertDoesNotThrow(() -> notificadorSMS.enviar(mensaje, contacto));

    verify(twilioClient).enviarSMS("+5411555555", "Tu donación fue asignada");
  }

  @Test
  void notificadorWhatsapp_fallaAlEnviar_lanzaExcepcion() {
    Mensaje mensaje = new Mensaje("", "Texto");
    MedioDeContacto contacto = new MedioDeContacto(
        TipoMedioDeContacto.WHATSAPP, "+5411000000"
    );

    doThrow(new RuntimeException("Twilio no disponible"))
        .when(twilioClient).enviarWhatsapp(anyString(), anyString());

    assertThrows(RuntimeException.class,
        () -> notificadorWhatsapp.enviar(mensaje, contacto)
    );
  }

  @Test
  void notificadorEmail_enviarMensaje_delegaAEmailClient() {
    Mensaje mensaje = new Mensaje("Donación entregada", "Tu donación fue entregada");
    MedioDeContacto contacto = new MedioDeContacto(
        TipoMedioDeContacto.EMAIL, "facu@gmail.com"
    );

    assertDoesNotThrow(() -> notificadorEmail.enviar(mensaje, contacto));

    verify(emailClient).enviarEmail(
        "facu@gmail.com", "Donación entregada", "Tu donación fue entregada"
    );
  }
}