package ar.edu.utn.frba.ddsi.incentivos.infrastructure.observadores;

import ar.edu.utn.frba.ddsi.incentivos.config.RabbitMqConfig;
import ar.edu.utn.frba.ddsi.incentivos.eventos.CategoriaCambiadaEvent;
import ar.edu.utn.frba.ddsi.incentivos.eventos.MisionCumplidaEvent;
import ar.edu.utn.frba.ddsi.incentivos.observers.CambioDeCategoria;
import ar.edu.utn.frba.ddsi.incentivos.observers.MisionCumplida;
import ar.edu.utn.frba.ddsi.incentivos.observers.ObservadorIncentivos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Avisa a notificaciones-service, por RabbitMQ, que un donante cumplió una misión o cambió de
 * categoría (la consigna pide que la integración con notificaciones sea asincrónica, por cola).
 *
 * <p>Cada mensaje lleva un message-id propio: notificaciones lo usa para no avisar dos veces si el
 * mensaje se reentrega. Incentivos no conoce el email ni el teléfono del donante: notificaciones lo
 * busca por el id del donante.</p>
 */
@Component
public class NotificacionesRabbitObserver implements ObservadorIncentivos {

    private static final Logger log = LoggerFactory.getLogger(NotificacionesRabbitObserver.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public NotificacionesRabbitObserver(RabbitTemplate rabbitTemplate,
                                        @Value("${donatrack.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void misionCumplida(MisionCumplida datos) {
        publicar(RabbitMqConfig.MISION_CUMPLIDA, datos.donanteId(), new MisionCumplidaEvent(
                datos.donanteId(), datos.nombreDonante(), datos.mision(), datos.descripcion(),
                datos.categoria(), datos.fecha().toString()));
    }

    @Override
    public void categoriaCambiada(CambioDeCategoria datos) {
        publicar(RabbitMqConfig.CATEGORIA_CAMBIADA, datos.donanteId(), new CategoriaCambiadaEvent(
                datos.donanteId(), datos.nombreDonante(), datos.categoriaAnterior(), datos.categoriaNueva(),
                datos.fecha().toString()));
    }

    private void publicar(String routingKey, Long donanteId, Object evento) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, evento, mensaje -> {
                mensaje.getMessageProperties().setMessageId(UUID.randomUUID().toString());
                return mensaje;
            });
            log.info("Evento {} publicado para el donante {}", routingKey, donanteId);
        } catch (AmqpException e) {
            // El logro ya quedó guardado: no se deshace porque RabbitMQ no responda
            log.error("No se pudo publicar {} del donante {}: {}", routingKey, donanteId, e.getMessage());
        }
    }
}
