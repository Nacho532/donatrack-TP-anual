package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import java.time.Duration;

public interface NotificacionService {
  NotificacionResponse procesarNotificacion(NotificacionRequest request);

  private void esperar(Duration espera) {};
}
