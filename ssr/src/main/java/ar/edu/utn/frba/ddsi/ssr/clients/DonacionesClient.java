package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.dto.request.DonanteRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.request.EntidadRequest;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroRechazadoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Cliente HTTP de donaciones-service (parte del Modelo en MVC). */
@Component
public class DonacionesClient {

    private final RestClient restClient;

    public DonacionesClient(@Value("${servicios.donaciones.url}") String donacionesUrl,
                            ClientHttpRequestFactory requestFactory) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesUrl)
                .requestFactory(requestFactory)
                .build();
    }

    /**
     * POST /donantes: perfil de una persona humana o jurídica.
     * @return true si se creó (201); false si la cuenta ya tenía perfil o se vinculó uno importado (200).
     */
    public boolean crearDonante(DonanteRequest donante) {
        return crear("/donantes", donante);
    }

    /** POST /entidades-beneficiarias. Mismo criterio de respuesta que {@link #crearDonante}. */
    public boolean crearEntidad(EntidadRequest entidad) {
        return crear("/entidades-beneficiarias", entidad);
    }

    private boolean crear(String ruta, Object cuerpo) {
        try {
            return restClient.post()
                    .uri(ruta)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode()
                    .isSameCodeAs(HttpStatus.CREATED);
        } catch (HttpClientErrorException e) {
            throw new RegistroRechazadoException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }
}
