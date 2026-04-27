package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.edu.utn.frba.ddsi.common.domain.Contactable;
import ar.edu.utn.frba.ddsi.common.domain.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.domain.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores.NotificadorEmail;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores.NotificadorSMS;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificadores.NotificadorWhatsapp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class NotificadorTests {
  private static class ContactableDeTest implements Contactable {
    private final List<MedioDeContacto> medios;

    ContactableDeTest(MedioDeContacto... medios) {
      this.medios = List.of(medios);
    }

    @Override
    public Optional<MedioDeContacto> obtenerMedioPorTipo(TipoMedioDeContacto tipo) {
      return medios.stream()
          .filter(m -> m.getMedio() == tipo)
          .findFirst();
    }

    @Override
    public List<MedioDeContacto> obtenerMediosContacto() {
      return medios;
    }
  }

  @Test
  void notificadorEmail_enviarMensaje_completaExitosamente() {
    NotificadorEmail notificador = new NotificadorEmail();
    Mensaje mensaje = new Mensaje("Bienvenida", "Tu donación fue registrada");
    Contactable destinatario = new ContactableDeTest(
        new MedioDeContacto(TipoMedioDeContacto.EMAIL, "ana@mail.com")
    );

    assertDoesNotThrow(() -> notificador.enviar(mensaje, destinatario));
  }

  @Test
  void notificadorEmail_sinMedioEmail_lanzaExcepcion() {
    NotificadorEmail notificador = new NotificadorEmail();
    Mensaje mensaje = new Mensaje("Asunto", "Texto");
    // Le paso solo TELEFONO, no tiene EMAIL
    Contactable destinatario = new ContactableDeTest(
        new MedioDeContacto(TipoMedioDeContacto.TELEFONO, "+5411555555")
    );

    assertThrows(RuntimeException.class, () ->
        notificador.enviar(mensaje, destinatario)
    );
  }

  @Test
  void notificadorSMS_enviarMensaje_completaExitosamente() {
    NotificadorSMS notificador = new NotificadorSMS();
    Mensaje mensaje = new Mensaje("Un mensaje", "Tu donación fue asignada");
    Contactable destinatario = new ContactableDeTest(
        new MedioDeContacto(TipoMedioDeContacto.TELEFONO, "+5411555555")
    );

    assertDoesNotThrow(() -> notificador.enviar(mensaje, destinatario));
  }

@Test
  void notificadorSMS_sinMedioTelefono_lanzaExcepcion() {
    NotificadorSMS notificador = new NotificadorSMS();
    Mensaje mensaje = new Mensaje("Un mensaje", "Tu donación fue asignada");
    Contactable destinatario = new ContactableDeTest(
        new MedioDeContacto(TipoMedioDeContacto.EMAIL, "correo@correo.com")
    );

    assertThrows(RuntimeException.class, () ->
        notificador.enviar(mensaje, destinatario)
    );
  }

  @Test
  void notificadorWhatsapp_enviarMensaje_completaExitosamente() {
    NotificadorWhatsapp notificador = new NotificadorWhatsapp();
    Mensaje mensaje = new Mensaje("", "Tu donación fue entregada");
    Contactable destinatario = new ContactableDeTest(
        new MedioDeContacto(TipoMedioDeContacto.WHATSAPP, "+5411666666")
    );

    assertDoesNotThrow(() -> notificador.enviar(mensaje, destinatario));
  }

  @Test
  void notificadorWhatsapp_sinMedioWhatsapp_lanzaExcepcion() {
    NotificadorWhatsapp notificador = new NotificadorWhatsapp();
    Mensaje mensaje = new Mensaje("un mensaje", "Texto");
    Contactable destinatario = new ContactableDeTest(
        new MedioDeContacto(TipoMedioDeContacto.EMAIL, "ana@mail.com")
    );

    assertThrows(RuntimeException.class, () ->
        notificador.enviar(mensaje, destinatario)
    );
  }
}
