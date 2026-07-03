package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoDonacionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DonacionesServiceHttpAdapter implements DonacionesServiceClient {

    private static final Logger log = LoggerFactory.getLogger(DonacionesServiceHttpAdapter.class);

    private final RestClient restClient;

    @Value("${donaciones.service.url}")
    private String donacionesUrl;

    public DonacionesServiceHttpAdapter() {
        this.restClient = RestClient.create();
    }

    @Override
    public void marcarListaParaEntregar(Long donacionId) {
        ActualizarEstadoDonacionRequest request = new ActualizarEstadoDonacionRequest(
                "LISTA_PARA_ENTREGAR",
                "Incluida en ruta de entrega",
                "logistica-service"
        );

        try {
            restClient.patch()
                    .uri(donacionesUrl + "/donaciones/{id}", donacionId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Donacion {} marcada como LISTA_PARA_ENTREGAR en Donaciones", donacionId);
        } catch (Exception e) {
            log.error("Error notificando a Donaciones que la donacion {} esta lista para entregar: {}", donacionId, e.getMessage());
        }
    }
}
