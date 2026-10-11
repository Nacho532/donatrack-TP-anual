package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonanteDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.ImportacionDonantesDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class DonanteClientService {

    private final RestClient restClient;

    public DonanteClientService(@Value("${donaciones.service.url}") String donacionesServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesServiceUrl)
                .build();
    }

    public ImportacionDonantesDTO importarDonantes(MultipartFile archivo) {
        MultiValueMap<String, Object> partes = new LinkedMultiValueMap<>();
        partes.add("file", archivo.getResource());

        return restClient.post()
                .uri("/donantes/importaciones")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(partes)
                .retrieve()
                .body(ImportacionDonantesDTO.class);
    }
    public List<DonanteDTO> buscar(String termino) {
        List<DonanteDTO> resultado = restClient.get()
                .uri(uri -> uri.path("/donantes/buscar").queryParam("q", termino).build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonanteDTO>>() {});
        return resultado != null ? resultado : List.of();
    }

    public DonanteDTO obtener(Long id) {
        try {
            return restClient.get().uri("/donantes/{id}", id).retrieve().body(DonanteDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }
}