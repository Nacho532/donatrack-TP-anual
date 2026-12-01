package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.RutaPlanificadaEvent;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LogisticaEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(LogisticaEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public LogisticaEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${donatrack.events.exchange}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    public void publicarRutaPlanificada(RutaPlanificadaEvent event) {
        publicar("logistica.ruta.planificada", event, "RutaPlanificada rutaId=" + event.rutaId());
    }

    public void publicarInicioRuta(InicioRutaEvent event) {
        publicar("logistica.ruta.iniciada", event, "InicioRuta rutaId=" + event.rutaId());
    }

    public void publicarEntregaExitosa(EntregaExitosaEvent event) {
        publicar("logistica.entrega.exitosa", event, "EntregaExitosa donacionId=" + event.donacionId());
    }

    public void publicarEntregaFallida(EntregaFallidaEvent event) {
        publicar("logistica.entrega.fallida", event, "EntregaFallida donacionId=" + event.donacionId());
    }

    /**
     * Cada evento sale con un message-id único. Los consumidores lo usan para no procesar dos veces
     * el mismo evento si RabbitMQ lo reentrega (la entrega es "al menos una vez").
     */
    private void publicar(String routingKey, Object event, String descripcion) {
        String messageId = UUID.randomUUID().toString();
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, event, mensaje -> {
                mensaje.getMessageProperties().setMessageId(messageId);
                return mensaje;
            });
            log.info("Evento {} publicado (messageId={})", descripcion, messageId);
        } catch (AmqpException ex) {
            log.error("Error publicando {}: {}", descripcion, ex.getMessage(), ex);
        }
    }
}
