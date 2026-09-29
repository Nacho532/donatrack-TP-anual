package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EventoProcesado;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.EventoProcesadoRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import ar.edu.utn.frba.ddsi.notificaciones.services.impl.EventosLogisticaServiceImpl;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

@ExtendWith(MockitoExtension.class)
public class EventosLogisticaServiceImplTest {

  @Mock NotificacionService notificacionService;
  @Mock EventoProcesadoRepository eventoProcesadoRepository;
  @Mock PlatformTransactionManager transactionManager;

  private EventosLogisticaServiceImpl service;

  @BeforeEach
  void setUp() {
    lenient().when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
    service = new EventosLogisticaServiceImpl(notificacionService, eventoProcesadoRepository, transactionManager);
  }

  private List<NotificacionRequest> pedidosEnviados(int cantidad) {
    ArgumentCaptor<NotificacionRequest> captor = ArgumentCaptor.forClass(NotificacionRequest.class);
    verify(notificacionService, times(cantidad)).notificar(captor.capture());
    return captor.getAllValues();
  }

  @Test
  void inicioRuta_notificaDonantesYEntidadesConElLink() {
    service.procesar("m1", new InicioRutaEvent("ruta-1", "http://mapa/ruta-1", List.of(7L), List.of(1L, 2L)));

    List<NotificacionRequest> pedidos = pedidosEnviados(3);
    assertEquals(2, pedidos.stream().filter(p -> p.tipoDestinatario() == TipoDestinatario.DONANTE).count());
    assertEquals(1, pedidos.stream().filter(p -> p.tipoDestinatario() == TipoDestinatario.ENTIDAD_BENEFICIARIA).count());
    assertTrue(pedidos.stream().allMatch(p -> p.texto().contains("http://mapa/ruta-1")));
  }

  @Test
  void inicioRuta_conListasNulas_noLanza() {
    assertDoesNotThrow(() -> service.procesar("m1", new InicioRutaEvent("ruta-1", "link", null, null)));
    verify(notificacionService, never()).notificar(any());
  }

  @Test
  void inicioRuta_conIdsNulosODuplicados_losIgnora() {
    service.procesar("m1", new InicioRutaEvent("ruta-1", "link", List.of(), Arrays.asList(1L, null, 1L)));

    pedidosEnviados(1);
  }

  @Test
  void entregaExitosa_incluyeComprobanteConFechaHoraYCamion() {
    service.procesar("m1", new EntregaExitosaEvent(10L, 7L, 1L, "AB123CD", "2026-09-28T20:30:00"));

    List<NotificacionRequest> pedidos = pedidosEnviados(2);
    NotificacionRequest alDonante = pedidos.get(0);
    assertTrue(alDonante.texto().contains("28/09/2026"));
    assertTrue(alDonante.texto().contains("20:30"));
    assertTrue(alDonante.texto().contains("AB123CD"));
  }

  @Test
  void entregaFallida_notificaDonanteEntidadYTodosLosAdministradores() {
    service.procesar("m1", new EntregaFallidaEvent(10L, 7L, 1L, "Entidad cerrada"));

    List<NotificacionRequest> pedidos = pedidosEnviados(3);
    NotificacionRequest aAdmins = pedidos.get(2);
    assertEquals(TipoDestinatario.ADMINISTRADOR, aAdmins.tipoDestinatario());
    assertNull(aAdmins.idDestinatario());
    assertTrue(aAdmins.esParaTodosLosAdministradores());
  }

  @Test
  void mensajeReentregado_noVuelveANotificarAQuienYaFueNotificado() {
    when(eventoProcesadoRepository.existsById("m1|DONANTE|1")).thenReturn(true);

    service.procesar("m1", new EntregaExitosaEvent(10L, 7L, 1L, "AB123CD", "2026-09-28T20:30:00"));

    NotificacionRequest unico = pedidosEnviados(1).get(0);
    assertEquals(TipoDestinatario.ENTIDAD_BENEFICIARIA, unico.tipoDestinatario());
  }

  @Test
  void despuesDeNotificar_registraElEventoComoProcesado() {
    service.procesar("m1", new EntregaExitosaEvent(10L, null, 1L, "AB123CD", "2026-09-28T20:30:00"));

    ArgumentCaptor<EventoProcesado> captor = ArgumentCaptor.forClass(EventoProcesado.class);
    verify(eventoProcesadoRepository).save(captor.capture());
    assertEquals("m1|DONANTE|1", captor.getValue().getClave());
  }

  @Test
  void sinMessageId_notificaIgualPeroNoRegistra() {
    service.procesar(null, new EntregaExitosaEvent(10L, null, 1L, "AB123CD", "2026-09-28T20:30:00"));

    pedidosEnviados(1);
    verify(eventoProcesadoRepository, never()).save(any());
  }

  @Test
  void destinatarioSinContactos_seLogueaYSigueConLosDemas() {
    when(notificacionService.notificar(any())).thenAnswer(inv -> {
      NotificacionRequest r = inv.getArgument(0);
      if (r.tipoDestinatario() == TipoDestinatario.DONANTE) {
        throw new RecursoNoEncontradoException("sin contactos");
      }
      return List.of();
    });

    assertDoesNotThrow(() ->
        service.procesar("m1", new EntregaExitosaEvent(10L, 7L, 1L, "AB123CD", "2026-09-28T20:30:00")));
    pedidosEnviados(2);
  }
}
