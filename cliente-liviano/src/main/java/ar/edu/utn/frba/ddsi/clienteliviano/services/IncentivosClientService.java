package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.PerfilIncentivoDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.RankingPersonaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;

@Service
public class IncentivosClientService {

    private final RestClient restClient;

    public IncentivosClientService(@Value("${incentivos.service.url}") String incentivosServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(incentivosServiceUrl)
                .build();
    }

    // Si falla se propaga, para distinguir "no hubo actividad" de "el servicio no respondió"
    public List<RankingPersonaDTO> obtenerRanking(int anio, int mes) {
        List<RankingPersonaDTO> ranking = restClient.get()
                .uri("/rankings?year={anio}&month={mes}", anio, mes)
                .retrieve()
                .body(new ParameterizedTypeReference<List<RankingPersonaDTO>>() {});
        return ranking != null ? ranking : List.of();
    }
    public PerfilIncentivoDTO obtenerPerfil(Long donanteId) {
        try {
            return restClient.get()
                    .uri("/donantes/{id}/perfil", donanteId)
                    .retrieve()
                    .body(PerfilIncentivoDTO.class);
        } catch (RestClientException e) {
            System.err.println("No se pudo obtener el perfil de incentivos del donante " + donanteId + ": " + e.getMessage());
            return null;
        }
    }
}
