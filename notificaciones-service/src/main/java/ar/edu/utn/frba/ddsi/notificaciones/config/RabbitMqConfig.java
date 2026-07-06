package ar.edu.utn.frba.ddsi.notificaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {
    @Value("${donatrack.events.queues.inicio-ruta}")
    private String queueInicioRuta;

    @Value("${donatrack.events.queues.entrega-exitosa}")
    private String queueEntregaExitosa;

    @Value("${donatrack.events.queues.entrega-fallida}")
    private String queueEntregaFallida;

    @Value("${donatrack.events.exchange}")
    private String exchangeName;


    @Bean
    public Queue queueInicioRuta() {
        return new Queue(queueInicioRuta, true);
    }

    @Bean
    public Queue queueEntregaExitosa() {
        return new Queue(queueEntregaExitosa, true);
    }

    @Bean
    public Queue queueEntregaFallida() {
        return new Queue(queueEntregaFallida, true);
    }

    @Bean
    public Binding bindingInicioRuta(Queue queueInicioRuta, TopicExchange donaTrackExchange) {
        return BindingBuilder.bind(queueInicioRuta).to(donaTrackExchange).with("logistica.ruta.iniciada");
    }

    @Bean
    public Binding bindingEntregaExitosa(Queue queueEntregaExitosa, TopicExchange donaTrackExchange) {
        return BindingBuilder.bind(queueEntregaExitosa).to(donaTrackExchange).with("logistica.entrega.exitosa");
    }

    @Bean
    public Binding bindingEntregaFallida(Queue queueEntregaFallida, TopicExchange donaTrackExchange) {
        return BindingBuilder.bind(queueEntregaFallida).to(donaTrackExchange).with("logistica.entrega.fallida");
    }
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    @Bean
    public TopicExchange donatrackExchange() {
        return new TopicExchange(exchangeName);
    }
}
