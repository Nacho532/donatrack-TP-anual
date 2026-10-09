package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonacionResumidaDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;


import java.util.Collections;
import java.util.List;

@Service
public class DonacionClientService {

    private final RestClient restClient;

    public DonacionClientService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:3224/donaciones-service")
                .build();
    }

    public List<DonacionResumidaDTO> obtenerDonaciones() {
        try {
            return restClient.get()
                    .uri("/donaciones")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DonacionResumidaDTO>>() {});
        } catch (RestClientException e) {
            System.err.println("Error al obtener historial de donaciones: " + e.getMessage());
            return Collections.emptyList();
        }
    }


    public List<DonacionDestacadaDTO> obtenerDonacionesDestacadas() {
        return Collections.emptyList(); // Devuelve vacío para que no rompa el index.html. Implementar el endpoint en el backend
    }
}