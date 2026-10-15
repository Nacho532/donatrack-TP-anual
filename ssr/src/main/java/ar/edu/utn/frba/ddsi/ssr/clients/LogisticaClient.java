package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.dto.EntregaDestacada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.List;

/** Cliente HTTP del Servicio de Logística (parte del Modelo en MVC). */
@Component
public class LogisticaClient {

    private static final Logger log = LoggerFactory.getLogger(LogisticaClient.class);
    private static final int CANTIDAD_DESTACADAS = 6;

    private final RestClient restClient;

    public LogisticaClient(@Value("${servicios.logistica.url}") String logisticaUrl) {
        this.restClient = RestClient.create(logisticaUrl);
    }

    /**
     * Últimas entregas realizadas en los últimos 30 días, de la más reciente a la más vieja.
     * Si Logística no responde devuelve una lista vacía: la portada es pública y no debe caerse por eso.
     */
    public List<EntregaDestacada> entregasDestacadasDelMes() {
        try {
            List<EntregaDestacada> entregas = restClient.get()
                    .uri(uri -> uri.path("/entregas")
                            .queryParam("estado", "ENTREGADA")
                            .queryParam("desde", LocalDate.now().minusDays(30))
                            .queryParam("limite", CANTIDAD_DESTACADAS)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<EntregaDestacada>>() {});
            return entregas != null ? entregas : List.of();
        } catch (RestClientException e) {
            log.warn("No se pudieron obtener las entregas destacadas de Logística: {}", e.getMessage());
            return List.of();
        }
    }
}
