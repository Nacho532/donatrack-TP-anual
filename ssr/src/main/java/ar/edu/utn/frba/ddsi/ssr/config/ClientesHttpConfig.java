package ar.edu.utn.frba.ddsi.ssr.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Timeouts de las llamadas a los servicios. Sin ellos, un servicio colgado deja la request del
 * navegador esperando indefinidamente y el SSR no puede decidir qué hacer (por ejemplo, en el registro).
 */
@Configuration
public class ClientesHttpConfig {

    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory(
            @Value("${servicios.timeout.conexion-ms:3000}") long conexionMs,
            @Value("${servicios.timeout.lectura-ms:10000}") long lecturaMs) {
        return crear(conexionMs, lecturaMs);
    }

    /** También lo usan los clientes que necesitan otro timeout de lectura (por ejemplo, la importación CSV). */
    public static ClientHttpRequestFactory crear(long conexionMs, long lecturaMs) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(conexionMs))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofMillis(lecturaMs));
        return factory;
    }
}
