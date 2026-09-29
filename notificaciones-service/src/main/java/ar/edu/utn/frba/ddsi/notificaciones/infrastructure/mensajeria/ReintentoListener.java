package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.dto.mensajes.ReintentoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Recibe los reintentos cuya espera ya venció (ver {@link ReintentosRabbitAdapter}). */
@Component
public class ReintentoListener {

  private final NotificacionService notificacionService;

  public ReintentoListener(NotificacionService notificacionService) {
    this.notificacionService = notificacionService;
  }

  @RabbitListener(queues = "${notificaciones.reintentos.cola}")
  public void onReintento(ReintentoNotificacion mensaje) {
    notificacionService.reintentar(mensaje.notificacionId());
  }
}
