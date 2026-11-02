package ar.edu.utn.frba.ddsi.incentivos.config;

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
 * Topología RabbitMQ de incentivos-service.
 *
 * <pre>
 *  donatrack.exchange (topic)
 *    ├─ donaciones.donacion.registrada ─► q.incentivos.donacion-registrada ─┐
 *    └─ logistica.entrega.exitosa      ─► q.incentivos.entrega-exitosa     ─┴─► ActividadEventListener
 *
 *  incentivos publica en el mismo exchange:
 *    incentivos.mision.cumplida y incentivos.categoria.cambiada ─► notificaciones-service
 * </pre>
 *
 * <p>La entrega exitosa también la escuchan donaciones y notificaciones: cada servicio tiene su cola,
 * así el exchange le copia el evento a todos. Un mensaje que falla después de los reintentos va por
 * donatrack.dlx a &lt;cola&gt;.dlq.</p>
 */
@Configuration
public class RabbitMqConfig {

    public static final String DONACION_REGISTRADA = "donaciones.donacion.registrada";
    public static final String ENTREGA_EXITOSA = "logistica.entrega.exitosa";
    public static final String MISION_CUMPLIDA = "incentivos.mision.cumplida";
    public static final String CATEGORIA_CAMBIADA = "incentivos.categoria.cambiada";

    @Value("${donatrack.events.exchange}")
    private String exchangeName;

    @Value("${donatrack.events.dead-letter-exchange}")
    private String dlxName;

    @Value("${donatrack.queues.donacion-registrada}")
    private String queueDonacionRegistrada;

    @Value("${donatrack.queues.entrega-exitosa}")
    private String queueEntregaExitosa;

    @Bean
    public TopicExchange donatrackExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxName, true, false);
    }

    @Bean
    public Queue queueDonacionRegistrada() {
        return colaConDlq(queueDonacionRegistrada);
    }

    @Bean
    public Queue queueEntregaExitosa() {
        return colaConDlq(queueEntregaExitosa);
    }

    @Bean
    public Binding bindingDonacionRegistrada() {
        return BindingBuilder.bind(queueDonacionRegistrada()).to(donatrackExchange()).with(DONACION_REGISTRADA);
    }

    @Bean
    public Binding bindingEntregaExitosa() {
        return BindingBuilder.bind(queueEntregaExitosa()).to(donatrackExchange()).with(ENTREGA_EXITOSA);
    }

    @Bean
    public Queue dlqDonacionRegistrada() {
        return QueueBuilder.durable(queueDonacionRegistrada + ".dlq").build();
    }

    @Bean
    public Queue dlqEntregaExitosa() {
        return QueueBuilder.durable(queueEntregaExitosa + ".dlq").build();
    }

    @Bean
    public Binding bindingDlqDonacionRegistrada() {
        return BindingBuilder.bind(dlqDonacionRegistrada()).to(deadLetterExchange()).with(queueDonacionRegistrada);
    }

    @Bean
    public Binding bindingDlqEntregaExitosa() {
        return BindingBuilder.bind(dlqEntregaExitosa()).to(deadLetterExchange()).with(queueEntregaExitosa);
    }

    /** JSON en los dos sentidos; el tipo de cada evento entrante se infiere del parámetro del listener. */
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
