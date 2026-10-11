package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.IdCreadoDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.RegistroDonanteRequest;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.RegistroEntidadRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class RegistroClientService {

    private final RestClient restClient;

    public RegistroClientService(@Value("${donaciones.service.url}") String donacionesServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesServiceUrl)
                .build();
    }


    public Long crearDonante(RegistroDonanteRequest request) {
        return restClient.post()
                .uri("/donantes")
                .body(request)
                .retrieve()
                .body(IdCreadoDTO.class)
                .id();
    }

    public Long crearEntidad(RegistroEntidadRequest request) {
        return restClient.post()
                .uri("/entidades-beneficiarias")
                .body(request)
                .retrieve()
                .body(IdCreadoDTO.class)
                .id();
    }

    public void eliminarDonante(Long id) {
        restClient.delete().uri("/donantes/{id}", id).retrieve().toBodilessEntity();
    }

    public void eliminarEntidad(Long id) {
        restClient.delete().uri("/entidades-beneficiarias/{id}", id).retrieve().toBodilessEntity();
    }
}
