package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;

@Service
public class EntidadClientService {

    private final RestClient restClient;

    public EntidadClientService(@Value("${donaciones.service.url}") String donacionesServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesServiceUrl)
                .build();
    }

    public EntidadBeneficiariaDTO obtenerEntidad(Long entidadId) {
        try {
            return restClient.get()
                    .uri("/entidades-beneficiarias/{id}", entidadId)
                    .retrieve()
                    .body(EntidadBeneficiariaDTO.class);
        } catch (RestClientException e) {
            System.err.println("Error al obtener la entidad beneficiaria " + entidadId + ": " + e.getMessage());
            return null;
        }
    }

    public List<CategoriaDTO> obtenerCategoriasConSubcategorias() {
        try {
            List<CategoriaDTO> categorias = restClient.get()
                    .uri("/categorias")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CategoriaDTO>>() {});
            if (categorias == null) return Collections.emptyList();

            return categorias.stream()
                    .map(c -> c.conSubcategorias(obtenerSubcategorias(c.id())))
                    .toList();
        } catch (RestClientException e) {
            System.err.println("Error al obtener categorías: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // A diferencia de las consultas, si falla se propaga para que el controller avise al usuario
    public void crearNecesidad(Long entidadId, CrearNecesidadRequest request) {
        restClient.post()
                .uri("/entidades-beneficiarias/{id}/necesidades", entidadId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    private List<SubcategoriaDTO> obtenerSubcategorias(Long categoriaId) {
        List<SubcategoriaDTO> subcategorias = restClient.get()
                .uri("/categorias/{id}/subcategorias", categoriaId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<SubcategoriaDTO>>() {});
        return subcategorias != null ? subcategorias : Collections.emptyList();
    }
    public List<EntidadBeneficiariaDTO> obtenerTodasLasEntidades() {
        try {
            return restClient.get()
                    .uri("/entidades-beneficiarias")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<EntidadBeneficiariaDTO>>() {});
        } catch (RestClientException e) {
            System.err.println("Error al obtener entidades: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    // null si el servicio no responde; lista vacía si la entidad no publicó necesidades
    public List<NecesidadDTO> obtenerNecesidades(Long entidadId) {
        try {
            List<NecesidadDTO> necesidades = restClient.get()
                    .uri("/entidades-beneficiarias/{id}/necesidades", entidadId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<NecesidadDTO>>() {});
            return necesidades != null ? necesidades : List.of();
        } catch (RestClientException e) {
            System.err.println("Error al obtener necesidades de la entidad " + entidadId + ": " + e.getMessage());
            return null;
        }
    }
}
