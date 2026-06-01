package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.infrastructure.factory.NotificadorFactory;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.services.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceImplTest {

  @Mock
  NotificadorFactory factory;
  @Mock
  Notificador notificador;

  private NotificationServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new NotificationServiceImpl(factory);
  }

  private NotificacionRequest buildRequest() {
    return new NotificacionRequest(1L, "facu@gmail.com",
        TipoMedioDeContacto.EMAIL, "Asunto", "Cuerpo");
  }

  @Test
  void procesarNotificacion_envioExitoso_devuelveEnviada() {
    when(factory.obtenerNotificador(TipoMedioDeContacto.EMAIL)).thenReturn(notificador);

    NotificacionResponse resp = service.procesarNotificacion(buildRequest());

    verify(notificador).enviar(any(), any());   // el service llamó al notificador
    assertEquals("ENVIADA", resp.estado());
  }

  @Test
  void procesarNotificacion_envioFalla_devuelveFallida() {
    when(factory.obtenerNotificador(TipoMedioDeContacto.EMAIL)).thenReturn(notificador);
    doThrow(new RuntimeException("Servicio no disponible"))
        .when(notificador).enviar(any(), any());

    NotificacionResponse resp = service.procesarNotificacion(buildRequest());

    assertEquals("FALLIDA", resp.estado());
  }
}