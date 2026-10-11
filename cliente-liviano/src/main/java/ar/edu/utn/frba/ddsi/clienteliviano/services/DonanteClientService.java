package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.ImportacionDonantesDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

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
}