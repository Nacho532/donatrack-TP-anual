package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.UsuarioCreadoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.services.EnvioCredencialesService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Interfaz entrante asincrónica para los eventos de authentication-service. Sin lógica: si el envío
 * falla, la excepción sube y la maneja la política del listener (reintentos y, después, DLQ).
 */
@Component
public class AuthEventListener {

  private final EnvioCredencialesService envioCredenciales;

  public AuthEventListener(EnvioCredencialesService envioCredenciales) {
    this.envioCredenciales = envioCredenciales;
  }

  @RabbitListener(queues = "${donatrack.events.queues.usuario-creado}")
  public void onUsuarioCreado(UsuarioCreadoEvent event) {
    envioCredenciales.enviar(event);
  }
}
