package ar.edu.utn.frba.ddsi.donaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Colas propias de donaciones-service para los eventos de logística.
 *
 * <p>Donaciones y notificaciones se suscriben a los mismos eventos. Cada uno necesita SU cola atada
 * al exchange: si compartieran la cola, RabbitMQ repartiría los mensajes entre los dos (cada evento
 * lo recibiría uno solo). Con dos colas, el exchange copia el evento a ambas (publish/subscribe).</p>
 */
@Configuration
public class RabbitMqConfig {

    @Value("${donatrack.events.exchange}")
    private String exchangeName;

    @Value("${donatrack.events.dead-letter-exchange}")
    private String dlxName;

    @Value("${donatrack.queues.entregas-exitosas}")
    private String queueEntregasExitosas;

    @Value("${donatrack.queues.entregas-fallidas}")
    private String queueEntregasFallidas;

    @Value("${donatrack.queues.ruta-iniciada}")
    private String queueRutaIniciada;

    @Value("${donatrack.queues.usuario-creado}")
    private String queueUsuarioCreado;

    @Bean
    public TopicExchange donatrackExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxName, true, false);
    }

    @Bean
    public Queue queueEntregasExitosas() {
        return colaConDlq(queueEntregasExitosas);
    }

    @Bean
    public Queue queueEntregasFallidas() {
        return colaConDlq(queueEntregasFallidas);
    }

    @Bean
    public Binding bindingEntregasExitosas() {
        return BindingBuilder.bind(queueEntregasExitosas()).to(donatrackExchange()).with("logistica.entrega.exitosa");
    }

    @Bean
    public Binding bindingEntregasFallidas() {
        return BindingBuilder.bind(queueEntregasFallidas()).to(donatrackExchange()).with("logistica.entrega.fallida");
    }

    @Bean
    public Queue dlqEntregasExitosas() {
        return QueueBuilder.durable(queueEntregasExitosas + ".dlq").build();
    }

    @Bean
    public Queue dlqEntregasFallidas() {
        return QueueBuilder.durable(queueEntregasFallidas + ".dlq").build();
    }

    @Bean
    public Binding bindingDlqEntregasExitosas() {
        return BindingBuilder.bind(dlqEntregasExitosas()).to(deadLetterExchange()).with(queueEntregasExitosas);
    }

    @Bean
    public Binding bindingDlqEntregasFallidas() {
        return BindingBuilder.bind(dlqEntregasFallidas()).to(deadLetterExchange()).with(queueEntregasFallidas);
    }

    /** Inicio de ruta: las donaciones de la ruta pasan a EN_TRASLADO. */
    @Bean
    public Queue queueRutaIniciada() {
        return colaConDlq(queueRutaIniciada);
    }

    @Bean
    public Binding bindingRutaIniciada() {
        return BindingBuilder.bind(queueRutaIniciada()).to(donatrackExchange()).with("logistica.ruta.iniciada");
    }

    @Bean
    public Queue dlqRutaIniciada() {
        return QueueBuilder.durable(queueRutaIniciada + ".dlq").build();
    }

    @Bean
    public Binding bindingDlqRutaIniciada() {
        return BindingBuilder.bind(dlqRutaIniciada()).to(deadLetterExchange()).with(queueRutaIniciada);
    }

    /** Cuentas creadas por authentication-service para los donantes importados. */
    @Bean
    public Queue queueUsuarioCreado() {
        return colaConDlq(queueUsuarioCreado);
    }

    @Bean
    public Binding bindingUsuarioCreado() {
        return BindingBuilder.bind(queueUsuarioCreado()).to(donatrackExchange()).with("auth.usuario.creado");
    }

    @Bean
    public Queue dlqUsuarioCreado() {
        return QueueBuilder.durable(queueUsuarioCreado + ".dlq").build();
    }

    @Bean
    public Binding bindingDlqUsuarioCreado() {
        return BindingBuilder.bind(dlqUsuarioCreado()).to(deadLetterExchange()).with(queueUsuarioCreado);
    }

    /** Sin este converter, Spring usa el SimpleMessageConverter y no puede leer el JSON de los eventos. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    private Queue colaConDlq(String nombre) {
        return QueueBuilder.durable(nombre)
                .deadLetterExchange(dlxName)
                .deadLetterRoutingKey(nombre)
                .build();
    }
}
