package ar.edu.utn.frba.ddsi.incentivos.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Map;

/**
 * El donante de la cuenta que hizo el pedido. Incentivos guarda a los donantes con el id que les da donaciones, pero
 * no sabe qué cuenta (usuario de auth) corresponde a cada uno: se lo pregunta a donaciones-service
 * ({@code GET /donantes/mi-perfil}) con el mismo token, igual que logística.
 */
@Component
public class DonanteDeLaCuenta {

    private final RestClient restClient;

    public DonanteDeLaCuenta(@Value("${donaciones.service.url}") String donacionesUrl) {
        SimpleClientHttpRequestFactory tiempos = new SimpleClientHttpRequestFactory();
        tiempos.setConnectTimeout(Duration.ofSeconds(3));
        tiempos.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder().baseUrl(donacionesUrl).requestFactory(tiempos).build();
    }

    /**
     * Id del donante de la cuenta del token, o null si la cuenta no tiene perfil de donante.
     *
     * @throws IllegalStateException si no se pudo consultar a donaciones
     */
    public Long id(String authorization) {
        try {
            Map<?, ?> perfil = restClient.get().uri("/donantes/mi-perfil")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(Map.class);
            Object id = perfil == null ? null : perfil.get("id");
            return id instanceof Number numero ? numero.longValue() : null;
        } catch (HttpClientErrorException e) {
            return null; // 401, 403 o 404: la cuenta no tiene perfil de donante
        } catch (RestClientException e) {
            throw new IllegalStateException("No se pudo contactar al servicio de donaciones: " + e.getMessage(), e);
        }
    }
}
