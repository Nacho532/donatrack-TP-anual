package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.services.EventosLogisticaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Interfaz entrante asincrónica: traduce mensajes de RabbitMQ a llamadas al caso de uso.
 * No tiene lógica: si algo falla, la excepción sube y la maneja la política del listener
 * (reintentos acotados y, después, DLQ).
 */
@Component
public class LogisticaEventListener {

  private static final Logger log = LoggerFactory.getLogger(LogisticaEventListener.class);

  private final EventosLogisticaService eventos;

  public LogisticaEventListener(EventosLogisticaService eventos) {
    this.eventos = eventos;
  }

  @RabbitListener(queues = "${donatrack.events.queues.inicio-ruta}")
  public void onInicioRuta(InicioRutaEvent event,
                           @Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
    log.info("Evento recibido - InicioRuta: rutaId={} messageId={}", event.rutaId(), messageId);
    eventos.procesar(messageId, event);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa}")
  public void onEntregaExitosa(EntregaExitosaEvent event,
                               @Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
    log.info("Evento recibido - EntregaExitosa: donacionId={} messageId={}", event.donacionId(), messageId);
    eventos.procesar(messageId, event);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-fallida}")
  public void onEntregaFallida(EntregaFallidaEvent event,
                               @Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
    log.info("Evento recibido - EntregaFallida: donacionId={} messageId={}", event.donacionId(), messageId);
    eventos.procesar(messageId, event);
  }
}
