package ar.edu.utn.frba.ddsi.logistica.infrastructure;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoDonacionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class DonacionesServiceHttpAdapter implements DonacionesServiceClient {

    private static final Logger log = LoggerFactory.getLogger(DonacionesServiceHttpAdapter.class);

    private final RestClient restClient;

    @Value("${donaciones.service.url}")
    private String donacionesUrl;

    /** Clave compartida que exige el PATCH interno de donaciones (header X-Clave-Interna). */
    @Value("${servicios.clave-interna:}")
    private String claveInterna;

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

    @Override
    public void devolverAlDeposito(Long donacionId, String motivo, String usuarioResponsable) {
        cambiarEstadoOFallar(donacionId, "EN_DEPOSITO", motivo, usuarioResponsable);
    }

    @Override
    public Long entidadDelUsuario(String authorization) {
        return idDelUsuario("/entidades-beneficiarias/mi-entidad", authorization);
    }

    @Override
    public Long donanteDelUsuario(String authorization) {
        return idDelUsuario("/donantes/mi-perfil", authorization);
    }

    /** Id del perfil (entidad o donante) de la cuenta del token, consultado a donaciones con el mismo token. */
    private Long idDelUsuario(String ruta, String authorization) {
        try {
            Map<?, ?> perfil = restClient.get()
                    .uri(donacionesUrl + ruta)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(Map.class);
            Object id = perfil == null ? null : perfil.get("id");
            return id instanceof Number numero ? numero.longValue() : null;
        } catch (HttpClientErrorException e) {
            return null; // 401, 403 o 404: la cuenta no tiene ese perfil
        } catch (RestClientException e) {
            throw new IllegalStateException("No se pudo contactar al servicio de donaciones: " + e.getMessage());
        }
    }

    /**
     * A diferencia de {@link #actualizarEstado}, si donaciones rechaza el cambio se informa: la revisión la está
     * haciendo una persona y logística no debe cambiar nada si donaciones no acompaña.
     */
    private void cambiarEstadoOFallar(Long donacionId, String estado, String motivo, String usuarioResponsable) {
        ActualizarEstadoDonacionRequest request = new ActualizarEstadoDonacionRequest(
                estado, motivo, usuarioResponsable, null, null, null);
        try {
            restClient.patch()
                    .uri(donacionesUrl + "/donaciones/{id}", donacionId)
                    .header("X-Clave-Interna", claveInterna)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Donacion {} pasada a {} en Donaciones por {}", donacionId, estado, usuarioResponsable);
        } catch (RestClientResponseException e) {
            throw new IllegalStateException("Donaciones no aceptó el cambio de la donación " + donacionId + " a " + estado
                    + ": " + e.getResponseBodyAsString());
        } catch (RestClientException e) {
            throw new IllegalStateException("No se pudo contactar al servicio de donaciones: " + e.getMessage());
        }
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
                    .header("X-Clave-Interna", claveInterna)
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
