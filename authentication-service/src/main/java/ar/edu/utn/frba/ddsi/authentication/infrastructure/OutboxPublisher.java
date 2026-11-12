package ar.edu.utn.frba.ddsi.authentication.infrastructure;

import ar.edu.utn.frba.ddsi.authentication.models.entities.EventoPendiente;
import ar.edu.utn.frba.ddsi.authentication.repositories.EventoPendienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Transactional Outbox de authentication-service (bonus E6). Resuelve el caso que antes quedaba sin cubrir: si RabbitMQ
 * se caía entre crear la cuenta y publicar el evento, la persona quedaba sin credenciales.
 *
 * <ol>
 *   <li>{@link #registrar} guarda el evento en la tabla evento_pendiente <b>dentro de la transacción</b> del caso de
 *       uso: o se guardan la cuenta y el evento, o ninguno.</li>
 *   <li>{@link #publicarPendientes} corre cada pocos segundos, los publica en orden y los marca como enviados. Si el
 *       broker no responde, corta y reintenta en la próxima vuelta.</li>
 * </ol>
 *
 * <p>Entrega "al menos una vez": si se publica pero falla el marcado, sale de nuevo. Por eso cada mensaje lleva un
 * message-id estable (auth-outbox-{id}) y los consumidores son idempotentes.</p>
 */
@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private static final String TIPO = "__TypeId__";

    private final EventoPendienteRepository pendientes;
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public OutboxPublisher(EventoPendienteRepository pendientes, RabbitTemplate rabbitTemplate,
                           @Value("${donatrack.events.exchange}") String exchange) {
        this.pendientes = pendientes;
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    /** Guarda el evento convertido a JSON. Tiene que llamarse dentro de la transacción que guarda la cuenta. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(String routingKey, Object evento) {
        Message mensaje = rabbitTemplate.getMessageConverter().toMessage(evento, new MessageProperties());
        MessageProperties propiedades = mensaje.getMessageProperties();
        Object tipo = propiedades.getHeaders().get(TIPO);
        pendientes.save(new EventoPendiente(routingKey, mensaje.getBody(), propiedades.getContentType(),
                tipo == null ? null : tipo.toString()));
    }

    @Scheduled(fixedDelayString = "${auth.outbox.intervalo:PT2S}")
    @Transactional
    public void publicarPendientes() {
        for (EventoPendiente evento : pendientes.findTop50ByEnviadoIsNullOrderByIdAsc()) {
            MessageProperties propiedades = new MessageProperties();
            propiedades.setContentType(evento.getTipoContenido());
            propiedades.setMessageId("auth-outbox-" + evento.getId());
            if (evento.getTipoJava() != null) {
                propiedades.setHeader(TIPO, evento.getTipoJava());
            }
            try {
                rabbitTemplate.send(exchange, evento.getRoutingKey(), new Message(evento.getCuerpo(), propiedades));
            } catch (AmqpException e) {
                log.warn("RabbitMQ no disponible: los eventos pendientes salen en la próxima vuelta ({})", e.getMessage());
                return; // los que ya salieron quedan marcados al confirmar la transacción
            }
            evento.marcarEnviado();
        }
    }
}
