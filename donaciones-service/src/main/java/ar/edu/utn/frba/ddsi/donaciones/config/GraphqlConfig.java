package ar.edu.utn.frba.ddsi.donaciones.config;

import graphql.analysis.MaxQueryDepthInstrumentation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Límite de profundidad de las consultas GraphQL: el esquema no tiene ciclos, pero un tope explícito evita consultas
 * armadas para consumir recursos si el esquema crece. Spring Boot registra la instrumentación sola.
 */
@Configuration
public class GraphqlConfig {

    @Bean
    public MaxQueryDepthInstrumentation profundidadMaximaGraphql() {
        return new MaxQueryDepthInstrumentation(6);
    }
}
