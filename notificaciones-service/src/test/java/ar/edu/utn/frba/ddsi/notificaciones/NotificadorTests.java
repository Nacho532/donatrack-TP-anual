package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores.NotificadorEmail;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores.NotificadorSMS;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores.NotificadorWhatsapp;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.TipoMedioDeContacto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class NotificadorTests {

  @Test
  void notificadorEmail_enviarMensaje_completaExitosamente() {
    NotificadorEmail notificador = new NotificadorEmail();
    Mensaje mensaje = new Mensaje("Bienvenida", "Tu donación fue registrada");
    MedioDeContacto contacto = new MedioDeContacto(TipoMedioDeContacto.EMAIL, "ana@mail.com");

    assertDoesNotThrow(() -> notificador.enviar(mensaje, contacto));
  }

  @Test
  void notificadorSMS_enviarMensaje_completaExitosamente() {
    NotificadorSMS notificador = new NotificadorSMS();
    Mensaje mensaje = new Mensaje("Un mensaje", "Tu donación fue asignada");
    MedioDeContacto contacto = new MedioDeContacto(TipoMedioDeContacto.TELEFONO, "+5411555555");

    assertDoesNotThrow(() -> notificador.enviar(mensaje, contacto));
  }

  @Test
  void notificadorWhatsapp_enviarMensaje_completaExitosamente() {
    NotificadorWhatsapp notificador = new NotificadorWhatsapp();
    Mensaje mensaje = new Mensaje("", "Tu donación fue entregada");
    MedioDeContacto contacto = new MedioDeContacto(TipoMedioDeContacto.WHATSAPP, "+5411666666");

    assertDoesNotThrow(() -> notificador.enviar(mensaje, contacto));
  }
}