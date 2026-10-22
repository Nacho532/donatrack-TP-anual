package ar.edu.utn.frba.ddsi.authentication.config;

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
 * Cola de authentication-service: donantes importados por CSV a los que hay que crearles la cuenta.
 * Mismo exchange y misma convención (cola durable + DLQ) que el resto de los servicios.
 */
@Configuration
public class RabbitMqConfig {

    @Value("${donatrack.events.exchange}")
    private String exchangeName;

    @Value("${donatrack.events.dead-letter-exchange}")
    private String dlxName;

    @Value("${donatrack.queues.donante-importado}")
    private String queueDonanteImportado;

    @Bean
    public TopicExchange donatrackExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxName, true, false);
    }

    @Bean
    public Queue queueDonanteImportado() {
        return QueueBuilder.durable(queueDonanteImportado)
                .deadLetterExchange(dlxName)
                .deadLetterRoutingKey(queueDonanteImportado)
                .build();
    }

    @Bean
    public Binding bindingDonanteImportado() {
        return BindingBuilder.bind(queueDonanteImportado()).to(donatrackExchange()).with("donaciones.donante.importado");
    }

    @Bean
    public Queue dlqDonanteImportado() {
        return QueueBuilder.durable(queueDonanteImportado + ".dlq").build();
    }

    @Bean
    public Binding bindingDlqDonanteImportado() {
        return BindingBuilder.bind(dlqDonanteImportado()).to(deadLetterExchange()).with(queueDonanteImportado);
    }

    /** Los eventos viajan como JSON (mismo converter que donaciones y notificaciones). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
