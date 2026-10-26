package ar.edu.utn.frba.ddsi.donaciones.observers.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.eventos.DonanteImportadoEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorImportacionDonante;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Publica en RabbitMQ los donantes sin cuenta (importados por CSV o registrados en el depósito), para que
 * authentication-service les cree el usuario. Es asincrónico: el alta no espera a que se cree la cuenta.
 * La routing key conserva el nombre "donante.importado" aunque también la use el alta en el depósito.
 */
@Component
public class CuentasRabbitPublisher implements ObservadorImportacionDonante {

    private static final Logger log = LoggerFactory.getLogger(CuentasRabbitPublisher.class);

    /** Routing key del evento; authentication-service ata su cola a esta misma clave. */
    public static final String ROUTING_KEY = "donaciones.donante.importado";

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public CuentasRabbitPublisher(RabbitTemplate rabbitTemplate,
                                  @Value("${donatrack.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void donanteImportadoSinCuenta(PersonaDonante donante, String email, UUID importacionId) {
        try {
            rabbitTemplate.convertAndSend(exchange, ROUTING_KEY, new DonanteImportadoEvent(donante.getId(), email, importacionId));
        } catch (AmqpException e) {
            // El donante ya quedó importado; la cuenta se puede crear en una próxima importación
            log.error("No se pudo publicar el donante importado {}: {}", donante.getId(), e.getMessage());
        }
    }
}
