package ar.edu.utn.frba.ddsi.authentication.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Habilita la publicación periódica del outbox (OutboxPublisher). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
