package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;


import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class DonacionClientService {

    private final RestClient restClient;

    public DonacionClientService(@Value("${donaciones.service.url}") String donacionesServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesServiceUrl)
                .build();
    }

    // Si falla se propaga para que el panel muestre el error en vez de un inventario vacío
    public List<DonacionResumidaDTO> obtenerPorEstados(List<String> estados) {
        List<DonacionResumidaDTO> donaciones = restClient.get()
                .uri(uri -> uri.path("/donaciones").queryParam("estado", estados.toArray()).build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionResumidaDTO>>() {
                });
        return donaciones != null ? donaciones : List.of();
    }

    public List<DonacionResumidaDTO> obtenerDonaciones() {
        try {
            return restClient.get()
                    .uri("/donaciones")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DonacionResumidaDTO>>() {
                    });
        } catch (RestClientException e) {
            System.err.println("Error al obtener historial de donaciones: " + e.getMessage());
            return Collections.emptyList();
        }
    }


    public List<DonacionDestacadaDTO> obtenerDonacionesDestacadas() {
        return Collections.emptyList(); // Devuelve vacío para que no rompa el index.html. Implementar el endpoint en el backend
    }

    public DonacionResumidaDTO darDeBaja(Long id, String motivo, String usuarioResponsable) {
        return restClient.post()
                .uri("/donaciones/{id}/baja", id)
                .body(new BajaDonacionRequest(motivo, usuarioResponsable))
                .retrieve()
                .body(DonacionResumidaDTO.class);
    }

    public ResultadoAsignacionDTO obtenerSugerencias(Long donacionId) {
        try {
            return restClient.get()
                    .uri("/donaciones/{id}/asignaciones", donacionId)
                    .retrieve()
                    .body(ResultadoAsignacionDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    public void calcularSugerencias(Long donacionId) {
        restClient.post().uri("/donaciones/{id}/asignaciones", donacionId).retrieve().toBodilessEntity();
    }

    public void confirmarAsignacion(Long donacionId, Long necesidadId, double volumenM3) {
        restClient.put()
                .uri("/donaciones/{donacionId}/asignaciones/{necesidadId}", donacionId, necesidadId)
                .body(Map.of("volumenM3", volumenM3))
                .retrieve()
                .toBodilessEntity();
    }

    public String ejecutarAsignacionMasiva() {
        return restClient.post().uri("/asignaciones-masivas").retrieve().body(String.class);
    }

    public DonacionesCreadasDTO registrarDonacion(RegistroDonacionRequest request) {
        return restClient.post()
                .uri("/donaciones")
                .body(request)
                .retrieve()
                .body(DonacionesCreadasDTO.class);

    }
    public List<DonacionResumidaDTO> buscarDeDonante(Long donanteId, List<String> estados,
                                                     Long categoriaId, List<Long> subcategoriaIds) {
        List<DonacionResumidaDTO> donaciones = restClient.get()
                .uri(uri -> {
                    uri.path("/donaciones").queryParam("donanteId", donanteId);
                    if (!estados.isEmpty()) uri.queryParam("estado", estados.toArray());
                    if (categoriaId != null) uri.queryParam("categoriaId", categoriaId);
                    if (subcategoriaIds != null && !subcategoriaIds.isEmpty()) {
                        uri.queryParam("subcategoriaId", subcategoriaIds.toArray());
                    }
                    return uri.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionResumidaDTO>>() {});
        return donaciones != null ? donaciones : List.of();
    }
}