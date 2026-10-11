package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class LogisticaClientService {

    private final RestClient restClient;

    public LogisticaClientService(@Value("${logistica.service.url}") String logisticaServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(logisticaServiceUrl)
                .build();
    }

    public List<EntregaDTO> obtenerEntregasDeEntidad(Long entidadId) {
        try {
            return restClient.get()
                    .uri("/entregas/entidades/{id}", entidadId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<EntregaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
    public List<EntregaDTO> obtenerEntregasEnTraslado(Long entidadId) {
        try {
            return restClient.get()
                    .uri("/entregas/entidades/{id}?estado=EN_TRASLADO", entidadId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<EntregaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
    public List<DonacionAEntregarDTO> obtenerPendientesDeEntidad(Long entidadId) {
        try {
            return restClient.get()
                    .uri("/donaciones/entidades/{id}/pendientes", entidadId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DonacionAEntregarDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }

    public List<CamionEnRutaDTO> obtenerCamionesEnRutaHacia(Long entidadId) {
        try {
            return restClient.get()
                    .uri("/rutas/entidades/{id}/activas", entidadId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CamionEnRutaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }

    // Entregas confirmadas con evidencia, las más recientes primero
    public List<EntregaDTO> obtenerEntregasConFotos() {
        try {
            return restClient.get()
                    .uri("/entregas?estado=ENTREGADA&conFotos=true")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<EntregaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
    public void confirmarRecepcion(String entregaId, List<FotoDTO> fotos, String usuarioResponsable) {
        actualizarEstadoEntrega(entregaId, new ActualizarEstadoEntregaRequest("ENTREGADA", fotos, null, usuarioResponsable));
    }

    public void registrarNoRecibida(String entregaId, String motivo, String usuarioResponsable) {
        actualizarEstadoEntrega(entregaId, new ActualizarEstadoEntregaRequest("NO_RECIBIDA", null, motivo, usuarioResponsable));
    }
    // Si falla se propaga para que el controller avise al usuario
    private void actualizarEstadoEntrega(String entregaId, ActualizarEstadoEntregaRequest request) {
        restClient.patch()
                .uri("/entregas/{id}", entregaId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public List<CamionEnRutaDTO> obtenerEntregasActivasDelDonante(Long donanteId) {
        try {
            return restClient.get()
                    .uri("/rutas/donantes/{id}/activas", donanteId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CamionEnRutaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
    public SeguimientoRutaDTO obtenerSeguimiento(String rutaId) {
        try {
            return restClient.get()
                    .uri("/rutas/{id}/seguimiento", rutaId)
                    .retrieve()
                    .body(SeguimientoRutaDTO.class);
        } catch (RestClientException e) {
            return null;
        }
    }
    public List<EntregaDTO> obtenerEntregasEntregadas() {
        try {
            return restClient.get()
                    .uri("/entregas?estado=ENTREGADA")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<EntregaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
}
