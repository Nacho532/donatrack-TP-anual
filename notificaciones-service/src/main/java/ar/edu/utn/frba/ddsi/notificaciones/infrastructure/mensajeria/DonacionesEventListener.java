package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.ContactosActualizadosEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.DonacionAsignadaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.DonanteInactivoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import ar.edu.utn.frba.ddsi.notificaciones.services.EventosDonacionesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Interfaz entrante asincrónica para los eventos de donaciones-service: contactos de los destinatarios y los avisos
 * de donación asignada y donante inactivo.
 * Igual que {@link LogisticaEventListener}, no tiene lógica: delega en el caso de uso y, si algo
 * falla, la excepción sube y la maneja la política del listener (reintentos y, después, DLQ).
 *
 * <p>Reemplazar contactos es idempotente, así que procesar dos veces el mismo evento (por un
 * reintento) deja el mismo resultado. Los avisos usan el message-id para no notificar dos veces.</p>
 */
@Component
public class DonacionesEventListener {

  private static final Logger log = LoggerFactory.getLogger(DonacionesEventListener.class);

  private final DestinatarioService destinatarioService;
  private final EventosDonacionesService eventos;

  public DonacionesEventListener(DestinatarioService destinatarioService, EventosDonacionesService eventos) {
    this.destinatarioService = destinatarioService;
    this.eventos = eventos;
  }

  @RabbitListener(queues = "${donatrack.events.queues.contactos-actualizados}")
  public void onContactosActualizados(ContactosActualizadosEvent event) {
    log.info("Evento recibido - ContactosActualizados: {} {}", event.tipo(), event.idExterno());
    destinatarioService.reemplazarContactos(event.tipo(), event.idExterno(), event.contactos());
  }

  @RabbitListener(queues = "${donatrack.events.queues.donacion-asignada}")
  public void onDonacionAsignada(DonacionAsignadaEvent event,
                                 @Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
    log.info("Evento recibido - DonacionAsignada: donacionId={} messageId={}", event.donacionId(), messageId);
    eventos.procesar(messageId, event);
  }

  @RabbitListener(queues = "${donatrack.events.queues.donante-inactivo}")
  public void onDonanteInactivo(DonanteInactivoEvent event,
                                @Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
    log.info("Evento recibido - DonanteInactivo: donanteId={} messageId={}", event.donanteId(), messageId);
    eventos.procesar(messageId, event);
  }
}
