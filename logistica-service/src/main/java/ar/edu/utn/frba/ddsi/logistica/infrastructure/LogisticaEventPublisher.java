package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.InicioRutaEvent;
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
    public void publicarInicioRuta(InicioRutaEvent event) {
        try{
            rabbitTemplate.convertAndSend(exchange, "logistica.ruta.iniciada", event);
            log.info("Evento InicioRuta publicado: rutaId={}", event.rutaId());
        }catch(AmqpException ex ){
            log.error("Error publicando InicioRuta para rutaId={}: {}", event.rutaId(),ex.getMessage(),ex);
        }
    }

    public void publicarEntregaExitosa(EntregaExitosaEvent event) {
        try {
            rabbitTemplate.convertAndSend(exchange, "logistica.entrega.exitosa", event);
            log.info("Evento EntregaExitosa publicado: donacionId={}", event.donacionId());
        } catch (AmqpException ex) {
            log.error("Error publicando EntregaExitosa para donacionId={}: {}", event.donacionId(), ex.getMessage(), ex);
        }
    }
    public void publicarEntregaFallida(EntregaFallidaEvent event) {
        try {
            rabbitTemplate.convertAndSend(exchange, "logistica.entrega.fallida", event);
            log.info("Evento EntregaFallida publicado: donacionId={}", event.donacionId());
        } catch (AmqpException ex) {
            log.error("Error publicando EntregaFallida para donacionId={}: {}", event.donacionId(), ex.getMessage(), ex);
        }
    }
}
