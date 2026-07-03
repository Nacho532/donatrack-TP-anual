package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoDonacionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;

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
        actualizarEstado(donacionId, "LISTA_PARA_ENTREGAR", "Incluida en ruta de entrega", null, null, null);
    }

    @Override
    public void marcarEnTraslado(Long donacionId, String linkSeguimiento) {
        actualizarEstado(donacionId, "EN_TRASLADO", "El camion inicio el recorrido", null, null, linkSeguimiento);
    }

    @Override
    public void marcarEntregada(Long donacionId, String camionPatente, LocalDateTime fechaHoraEntrega) {
        actualizarEstado(donacionId, "ENTREGADA", "Recepcion confirmada por la entidad beneficiaria",
                camionPatente, fechaHoraEntrega != null ? fechaHoraEntrega.toString() : null, null);
    }

    @Override
    public void marcarEntregaFallida(Long donacionId, String motivo) {
        actualizarEstado(donacionId, "ENTREGA_FALLIDA", motivo, null, null, null);
    }

    private void actualizarEstado(Long donacionId, String estado, String motivo,
                                   String camionPatente, String fechaHoraEvento, String linkSeguimiento) {
        ActualizarEstadoDonacionRequest request = new ActualizarEstadoDonacionRequest(
                estado,
                motivo,
                "logistica-service",
                camionPatente,
                fechaHoraEvento,
                linkSeguimiento
        );

        try {
            restClient.patch()
                    .uri(donacionesUrl + "/donaciones/{id}", donacionId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Donacion {} marcada como {} en Donaciones", donacionId, estado);
        } catch (Exception e) {
            log.error("Error notificando a Donaciones que la donacion {} paso a {}: {}", donacionId, estado, e.getMessage());
        }
    }
}
