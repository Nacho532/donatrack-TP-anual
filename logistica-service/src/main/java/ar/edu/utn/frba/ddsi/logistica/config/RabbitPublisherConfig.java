package ar.edu.utn.frba.ddsi.logistica.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitPublisherConfig {

    /**
     * Logistica también declara el exchange al que publica. Declarar es idempotente: si ya existe con
     * los mismos parámetros no pasa nada. Sin esto, en un broker nuevo los eventos publicados antes de
     * que arranque algún consumidor iban a un exchange inexistente y se perdían sin error visible.
     */
    @Bean
    public TopicExchange donatrackExchange(@Value("${donatrack.events.exchange}") String nombre) {
        return new TopicExchange(nombre, true, false);
    }

    /** Jackson 3: el Jackson2JsonMessageConverter está deprecado "for removal" en Spring AMQP 4. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
