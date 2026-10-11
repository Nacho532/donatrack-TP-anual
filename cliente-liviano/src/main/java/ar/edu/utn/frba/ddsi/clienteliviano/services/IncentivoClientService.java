package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.PerfilIncentivoDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;

@Service
public class IncentivoClientService {

    private final RestClient restClient;

    public IncentivoClientService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8084")
                .build();
    }

    public PerfilIncentivoDTO obtenerPerfilIncentivos() {
        Long donanteLogueadoId = 1L; // Hardcodeado temporalmente

        try {
            return restClient.get()
                    // Le pegamos a la ruta que armarán en el backend:
                    .uri("/incentives-service/donantes/{id}/perfil", donanteLogueadoId)
                    .retrieve()
                    .body(PerfilIncentivoDTO.class);
        } catch (RestClientException e) {
            System.err.println("API de incentivos no disponible: " + e.getMessage());
            return new PerfilIncentivoDTO("Sin Categoría", Collections.emptyList(), Collections.emptyList());
        }
    }
}
