package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.TransicionInvalidaException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.CambioDeEstado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EstadoDeNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaReintento;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.time.Duration;
import org.junit.jupiter.api.Test;

public class NotificacionesTests {

  private Notificacion crearNotificacionPendiente(int maxIntentos) {
    Destinatario destinatario = new Destinatario(
        TipoDestinatario.DONANTE, 1L,
        new MedioDeContacto(TipoMedioDeContacto.EMAIL, "test@mail.com")
    );
    return new Notificacion(
        destinatario,
        new Mensaje("Asunto", "Cuerpo"),
        new PoliticaReintento(maxIntentos, Duration.ofMinutes(5))
    );
  }

  private Notificacion crearNotificacionPendiente() {
    return crearNotificacionPendiente(3);
  }

  @Test
  void marcarEnProceso_dePendienteAEnProceso() {
    Notificacion notif = crearNotificacionPendiente();

    notif.marcarEnProceso();

    assertEquals(EstadoDeNotificacion.EN_PROCESO, notif.getEstado());
  }

  @Test
  void marcarEnProceso_cuentaComoIntento() {
    Notificacion notif = crearNotificacionPendiente();

    notif.marcarEnProceso();
    notif.marcarEnviada();

    assertEquals(1, notif.getIntentosRealizados());
  }

  @Test
  void deberiaReintentar_sinIntentos_retornaTrue() {
    Notificacion notif = crearNotificacionPendiente();

    assertTrue(notif.deberiaReintentar());
  }

  @Test
  void marcarEnProceso_actualizaEstadoYAgregaHistorial() {
    Notificacion notif = crearNotificacionPendiente();

    notif.marcarEnProceso();

    assertEquals(1, notif.getHistorialEstados().size());
    CambioDeEstado cambio = notif.getHistorialEstados().get(0);
    assertEquals(EstadoDeNotificacion.PENDIENTE, cambio.getEstadoAnterior());
    assertEquals(EstadoDeNotificacion.EN_PROCESO, cambio.getEstadoNuevo());
    assertNotNull(cambio.getFechaCambio());
  }

  @Test
  void marcarEnviada_conservaTodoElHistorial() {
    Notificacion notif = crearNotificacionPendiente();

    notif.marcarEnProceso();
    notif.marcarEnviada();

    assertEquals(EstadoDeNotificacion.ENVIADA, notif.getEstado());
    assertEquals(2, notif.getHistorialEstados().size());
  }

  @Test
  void marcarReintentando_despuesDeUnIntento_llevaUnIntento() {
    Notificacion notif = crearNotificacionPendiente();

    notif.marcarEnProceso();
    notif.marcarReintentando("Falló conexión");

    assertEquals(1, notif.getIntentosRealizados());
    assertEquals(EstadoDeNotificacion.REINTENTANDO, notif.getEstado());
  }

  @Test
  void marcarEnProceso_desdeEstadoFinal_lanzaExcepcion() {
    Notificacion notif = crearNotificacionPendiente();

    notif.marcarEnProceso();
    notif.marcarEnviada();

    assertThrows(TransicionInvalidaException.class, notif::marcarEnProceso);
  }

  @Test
  void deberiaReintentar_agotadosTodosLosIntentos_retornaFalse() {
    Notificacion notif = crearNotificacionPendiente(3);

    for (int i = 1; i <= 3; i++) {
      notif.marcarEnProceso();
      if (i < 3) {
        notif.marcarReintentando("Fallo " + i);
      }
    }

    assertFalse(notif.deberiaReintentar());
  }

  @Test
  void deberiaReintentar_yaEnviada_retornaFalse() {
    Notificacion notif = crearNotificacionPendiente();

    notif.marcarEnProceso();
    notif.marcarEnviada();

    assertFalse(notif.deberiaReintentar());
  }

  @Test
  void registrarFalloDeEnvio_conIntentosDisponibles_quedaReintentando() {
    Notificacion notif = crearNotificacionPendiente(3);

    notif.marcarEnProceso();
    boolean seReintenta = notif.registrarFalloDeEnvio("SMTP caído");

    assertTrue(seReintenta);
    assertEquals(EstadoDeNotificacion.REINTENTANDO, notif.getEstado());
    assertEquals("SMTP caído", notif.getUltimoMotivo());
  }

  @Test
  void registrarFalloDeEnvio_enElUltimoIntento_quedaFallida() {
    Notificacion notif = crearNotificacionPendiente(2);

    notif.marcarEnProceso();
    assertTrue(notif.registrarFalloDeEnvio("falla 1"));
    notif.marcarEnProceso();
    boolean seReintenta = notif.registrarFalloDeEnvio("falla 2");

    assertFalse(seReintenta);
    assertEquals(EstadoDeNotificacion.FALLIDA, notif.getEstado());
    assertEquals(2, notif.getIntentosRealizados());
  }

  @Test
  void cambioDeEstado_conMotivoLargo_loRecortaParaQueEntreEnLaBase() {
    String rebote = "550-5.1.1 The email account that you tried to reach does not exist. ".repeat(30);

    CambioDeEstado cambio = new CambioDeEstado(
        EstadoDeNotificacion.EN_PROCESO, EstadoDeNotificacion.FALLIDA, rebote);

    assertEquals(CambioDeEstado.MAX_MOTIVO, cambio.getMotivo().length());
    assertTrue(cambio.getMotivo().endsWith("..."));
  }

  @Test
  void destinatario_sinContacto_lanzaExcepcion() {
    assertThrows(DatoInvalidoException.class, () -> new Destinatario(
        TipoDestinatario.DONANTE, 1L, new MedioDeContacto(TipoMedioDeContacto.EMAIL, " ")));
  }

  @Test
  void destinatario_tieneContacto_ignoraMayusculasYEspacios() {
    Destinatario d = new Destinatario(TipoDestinatario.DONANTE, 1L,
        new MedioDeContacto(TipoMedioDeContacto.EMAIL, "Ana@Mail.com"));

    assertTrue(d.tieneContacto(new MedioDeContacto(TipoMedioDeContacto.EMAIL, " ana@mail.com ")));
    assertFalse(d.tieneContacto(new MedioDeContacto(TipoMedioDeContacto.WHATSAPP, "ana@mail.com")));
  }
}
