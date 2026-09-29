package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.config.ReintentosProperties;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales.NotificadorFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EstadoDeNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaReintento;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.ProgramadorDeReintentos;
import ar.edu.utn.frba.ddsi.notificaciones.services.impl.NotificacionServiceImpl;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class NotificacionServiceImplTest {

  private static final Duration ESPERA = Duration.ofSeconds(30);

  @Mock NotificadorFactory factory;
  @Mock Notificador notificador;
  @Mock DestinatarioRepository destinatarioRepository;
  @Mock NotificacionRepository notificacionRepository;
  @Mock ProgramadorDeReintentos programador;

  private NotificacionServiceImpl service;

  @BeforeEach
  void setUp() {
    service = crearServicio(3);
  }

  private NotificacionServiceImpl crearServicio(int maxIntentos) {
    return new NotificacionServiceImpl(factory, destinatarioRepository, notificacionRepository, programador,
        new ReintentosProperties(maxIntentos, ESPERA, "q.reintentos", "q.espera"));
  }

  private static Destinatario email(TipoDestinatario tipo, long id, String mail) {
    return new Destinatario(tipo, id, new MedioDeContacto(TipoMedioDeContacto.EMAIL, mail));
  }

  private void conContactos(TipoDestinatario tipo, long id, Destinatario... contactos) {
    when(destinatarioRepository.findByTipoAndIdExternoAndActivoTrue(tipo, id)).thenReturn(List.of(contactos));
    when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));
    when(factory.obtenerNotificador(TipoMedioDeContacto.EMAIL)).thenReturn(notificador);
  }

  private static NotificacionRequest pedido(TipoDestinatario tipo, long id) {
    return NotificacionRequest.para(tipo, id, "Asunto", "Cuerpo");
  }

  @Test
  void notificar_envioExitoso_devuelveEnviada() {
    conContactos(TipoDestinatario.DONANTE, 1L, email(TipoDestinatario.DONANTE, 1L, "facu@gmail.com"));

    List<NotificacionResponse> resp = service.notificar(pedido(TipoDestinatario.DONANTE, 1L));

    verify(notificador).enviar(any(), any());
    assertEquals(1, resp.size());
    assertEquals("ENVIADA", resp.get(0).estado());
    assertEquals(1, resp.get(0).intentosRealizados());
    verify(programador, never()).programar(any(), any());
  }

  @Test
  void notificar_entidadConDosRepresentantes_creaUnaNotificacionPorContacto() {
    conContactos(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L,
        email(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L, "rep1@entidad.org"),
        email(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L, "rep2@entidad.org"));

    List<NotificacionResponse> resp = service.notificar(pedido(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L));

    assertEquals(2, resp.size());
    verify(notificador, times(2)).enviar(any(), any());
  }

  @Test
  void notificar_envioFalla_quedaReintentandoYProgramaOtroIntento() {
    conContactos(TipoDestinatario.DONANTE, 1L, email(TipoDestinatario.DONANTE, 1L, "facu@gmail.com"));
    doThrow(new RuntimeException("Servicio no disponible")).when(notificador).enviar(any(), any());

    List<NotificacionResponse> resp = service.notificar(pedido(TipoDestinatario.DONANTE, 1L));

    assertEquals("REINTENTANDO", resp.get(0).estado());
    verify(programador).programar(any(), any(Duration.class));
  }

  @Test
  void notificar_envioFallaSinReintentosPermitidos_quedaFallida() {
    service = crearServicio(1);
    conContactos(TipoDestinatario.DONANTE, 1L, email(TipoDestinatario.DONANTE, 1L, "facu@gmail.com"));
    doThrow(new RuntimeException("Servicio no disponible")).when(notificador).enviar(any(), any());

    List<NotificacionResponse> resp = service.notificar(pedido(TipoDestinatario.DONANTE, 1L));

    assertEquals("FALLIDA", resp.get(0).estado());
    verify(programador, never()).programar(any(), any());
  }

  @Test
  void notificar_destinatarioSinContactos_lanzaNoEncontrado() {
    when(destinatarioRepository.findByTipoAndIdExternoAndActivoTrue(TipoDestinatario.DONANTE, 99L))
        .thenReturn(List.of());

    assertThrows(RecursoNoEncontradoException.class,
        () -> service.notificar(pedido(TipoDestinatario.DONANTE, 99L)));
  }

  @Test
  void notificar_administradoresSinId_notificaATodos() {
    when(destinatarioRepository.findByTipoAndActivoTrue(TipoDestinatario.ADMINISTRADOR)).thenReturn(List.of(
        email(TipoDestinatario.ADMINISTRADOR, 1L, "admin1@donatrack.org"),
        email(TipoDestinatario.ADMINISTRADOR, 2L, "admin2@donatrack.org")));
    when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));
    when(factory.obtenerNotificador(TipoMedioDeContacto.EMAIL)).thenReturn(notificador);

    List<NotificacionResponse> resp = service.notificar(
        NotificacionRequest.para(TipoDestinatario.ADMINISTRADOR, null, "Aviso", "Revisar entrega"));

    assertEquals(2, resp.size());
  }

  @Test
  void reintentar_notificacionReintentando_seEnvia() {
    Notificacion notif = notificacionReintentando();
    when(notificacionRepository.buscarConDestinatario("n1")).thenReturn(Optional.of(notif));
    when(factory.obtenerNotificador(TipoMedioDeContacto.EMAIL)).thenReturn(notificador);

    service.reintentar("n1");

    assertEquals(EstadoDeNotificacion.ENVIADA, notif.getEstado());
    assertEquals(2, notif.getIntentosRealizados());
  }

  @Test
  void reintentar_notificacionYaEnviada_noHaceNada() {
    Notificacion notif = notificacionReintentando();
    notif.marcarEnProceso();
    notif.marcarEnviada();
    when(notificacionRepository.buscarConDestinatario("n1")).thenReturn(Optional.of(notif));

    service.reintentar("n1");

    verify(factory, never()).obtenerNotificador(any());
  }

  @Test
  void reintentar_contactoDadoDeBaja_quedaFallida() {
    Notificacion notif = notificacionReintentando();
    notif.getDestinatario().desactivar();
    when(notificacionRepository.buscarConDestinatario("n1")).thenReturn(Optional.of(notif));

    service.reintentar("n1");

    assertEquals(EstadoDeNotificacion.FALLIDA, notif.getEstado());
    verify(notificador, never()).enviar(any(), any());
  }

  @Test
  void reintentar_notificacionInexistente_noLanza() {
    when(notificacionRepository.buscarConDestinatario(anyString())).thenReturn(Optional.empty());

    service.reintentar("no-existe");

    verify(factory, never()).obtenerNotificador(any());
  }

  private static Notificacion notificacionReintentando() {
    Notificacion notif = new Notificacion(email(TipoDestinatario.DONANTE, 1L, "facu@gmail.com"),
        new Mensaje("Asunto", "Cuerpo"), new PoliticaReintento(3, ESPERA));
    notif.marcarEnProceso();
    notif.marcarReintentando("SMTP caído");
    return notif;
  }
}
