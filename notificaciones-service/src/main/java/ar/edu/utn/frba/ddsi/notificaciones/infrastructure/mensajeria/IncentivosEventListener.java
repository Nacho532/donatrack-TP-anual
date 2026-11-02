package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.mensajeria;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.CategoriaCambiadaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.MisionCumplidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.services.EventosIncentivosService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Interfaz entrante asincrónica para los eventos de incentivos-service (misión cumplida y cambio de
 * categoría). Sin lógica, igual que {@link LogisticaEventListener}.
 */
@Component
public class IncentivosEventListener {

  private static final Logger log = LoggerFactory.getLogger(IncentivosEventListener.class);

  private final EventosIncentivosService eventos;

  public IncentivosEventListener(EventosIncentivosService eventos) {
    this.eventos = eventos;
  }

  @RabbitListener(queues = "${donatrack.events.queues.mision-cumplida}")
  public void onMisionCumplida(MisionCumplidaEvent event,
                               @Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
    log.info("Evento recibido - MisionCumplida: donanteId={} messageId={}", event.donanteId(), messageId);
    eventos.procesar(messageId, event);
  }

  @RabbitListener(queues = "${donatrack.events.queues.categoria-cambiada}")
  public void onCategoriaCambiada(CategoriaCambiadaEvent event,
                                  @Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
    log.info("Evento recibido - CategoriaCambiada: donanteId={} messageId={}", event.donanteId(), messageId);
    eventos.procesar(messageId, event);
  }
}
