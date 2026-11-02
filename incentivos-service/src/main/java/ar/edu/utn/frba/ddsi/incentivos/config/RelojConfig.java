package ar.edu.utn.frba.ddsi.incentivos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Reloj del servicio en la zona horaria de Argentina: los meses de las métricas, la racha y el ranking
 * se cortan a la medianoche local, no en UTC. Inyectarlo permite fijar la fecha en las pruebas.
 */
@Configuration
public class RelojConfig {

    @Bean
    public Clock reloj(@Value("${incentivos.zona-horaria}") String zonaHoraria) {
        return Clock.system(ZoneId.of(zonaHoraria));
    }
}
