package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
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
    public List<CamionDTO> obtenerCamiones() {
        try {
            return restClient.get()
                    .uri("/camiones")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CamionDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }

    public List<RutaLivianaDTO> obtenerRutasPorEstado(String estado) {
        try {
            return restClient.get()
                    .uri("/rutas?estado={estado}", estado)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<RutaLivianaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
    public CamionDTO obtenerCamion(String id) {
        try {
            return restClient.get().uri("/camiones/{id}", id).retrieve().body(CamionDTO.class);
        } catch (RestClientException e) {
            return null;
        }
    }
    public void crearCamion(CamionRequest request) {
        restClient.post().uri("/camiones").body(request).retrieve().toBodilessEntity();
    }

    public void actualizarCamion(String id, CamionRequest request) {
        restClient.put().uri("/camiones/{id}", id).body(request).retrieve().toBodilessEntity();
    }

    public void cambiarEstadoCamion(String id, String estado) {
        restClient.patch().uri("/camiones/{id}/estado", id).body(Map.of("estado", estado)).retrieve().toBodilessEntity();
    }

    public void eliminarCamion(String id) {
        restClient.delete().uri("/camiones/{id}", id).retrieve().toBodilessEntity();
    }
    public RutaDetalleDTO obtenerRuta(String id) {
        try {
            return restClient.get().uri("/rutas/{id}", id).retrieve().body(RutaDetalleDTO.class);
        } catch (RestClientException e) {
            return null;
        }
    }
    public void iniciarRuta(String id, String chofer) {
        restClient.patch()
                .uri("/rutas/{id}", id)
                .body(Map.of("estado", "INICIADA", "chofer", chofer))
                .retrieve()
                .toBodilessEntity();
    }
    public void finalizarRuta(String id) {
        restClient.patch().uri("/rutas/{id}/finalizar", id).retrieve().toBodilessEntity();
    }
    public boolean solicitarPlanificacion() {
        ResponseEntity<String> respuesta = restClient.post()
                .uri("/plan-route/planificar")
                .retrieve()
                .toEntity(String.class);
        return respuesta.getStatusCode().value() == 202;
    }

    public List<CamionEnRutaDTO> obtenerTodasLasRutasActivas() {
        try {
            return restClient.get()
                    .uri("/rutas/activas")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CamionEnRutaDTO>>() {});
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
    public List<EntregaDTO> obtenerEntregasDestacadas(LocalDate desde, int limite) {
        try {
            List<EntregaDTO> entregas = restClient.get()
                    .uri(uri -> uri.path("/entregas")
                            .queryParam("estado", "ENTREGADA")
                            .queryParam("conFotos", true)
                            .queryParam("desde", desde)
                            .queryParam("limite", limite)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<EntregaDTO>>() {});
            return entregas != null ? entregas : List.of();
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }
}
