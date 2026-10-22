package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.ContactosActualizadosEvent;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Interfaz entrante asincrónica para los eventos de donaciones-service.
 * Igual que {@link LogisticaEventListener}, no tiene lógica: delega en el caso de uso y, si algo
 * falla, la excepción sube y la maneja la política del listener (reintentos y, después, DLQ).
 *
 * <p>Reemplazar contactos es idempotente, así que procesar dos veces el mismo evento (por un
 * reintento) deja el mismo resultado.</p>
 */
@Component
public class DonacionesEventListener {

  private static final Logger log = LoggerFactory.getLogger(DonacionesEventListener.class);

  private final DestinatarioService destinatarioService;

  public DonacionesEventListener(DestinatarioService destinatarioService) {
    this.destinatarioService = destinatarioService;
  }

  @RabbitListener(queues = "${donatrack.events.queues.contactos-actualizados}")
  public void onContactosActualizados(ContactosActualizadosEvent event) {
    log.info("Evento recibido - ContactosActualizados: {} {}", event.tipo(), event.idExterno());
    destinatarioService.reemplazarContactos(event.tipo(), event.idExterno(), event.contactos());
  }
}
