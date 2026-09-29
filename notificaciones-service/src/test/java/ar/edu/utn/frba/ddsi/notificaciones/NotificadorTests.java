package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters.MensajeriaCliente;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales.NotificadorEmail;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales.NotificadorSMS;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales.NotificadorWhatsapp;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class NotificadorTests {

  @Mock
  private MensajeriaCliente cliente;

  @Test
  void notificadorWhatsapp_enviar_delegaAlClienteSinAsunto() {
    NotificadorWhatsapp notificador = new NotificadorWhatsapp(cliente);

    notificador.enviar(new Mensaje("", "Tu donación fue entregada"),
        new MedioDeContacto(TipoMedioDeContacto.WHATSAPP, "+541121679676"));

    verify(cliente).enviar("+541121679676", "", "Tu donación fue entregada");
  }

  @Test
  void notificadorSMS_enviar_delegaAlClienteSinAsunto() {
    NotificadorSMS notificador = new NotificadorSMS(cliente);

    notificador.enviar(new Mensaje("", "Tu donación fue asignada"),
        new MedioDeContacto(TipoMedioDeContacto.TELEFONO, "+5411555555"));

    verify(cliente).enviar("+5411555555", "", "Tu donación fue asignada");
  }

  @Test
  void notificadorEmail_enviar_delegaAlClienteConAsunto() {
    NotificadorEmail notificador = new NotificadorEmail(cliente);

    notificador.enviar(new Mensaje("Donación entregada", "Tu donación fue entregada"),
        new MedioDeContacto(TipoMedioDeContacto.EMAIL, "facu@gmail.com"));

    verify(cliente).enviar("facu@gmail.com", "Donación entregada", "Tu donación fue entregada");
  }

  @Test
  void notificadorWhatsapp_siElClienteFalla_propagaLaExcepcion() {
    NotificadorWhatsapp notificador = new NotificadorWhatsapp(cliente);
    doThrow(new RuntimeException("Twilio no disponible"))
        .when(cliente).enviar(anyString(), anyString(), anyString());

    assertThrows(RuntimeException.class, () -> notificador.enviar(new Mensaje("", "Texto"),
        new MedioDeContacto(TipoMedioDeContacto.WHATSAPP, "+5411000000")));
  }
}
