package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.dto.request.DonanteRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.request.EntidadRequest;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroRechazadoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Cliente HTTP de donaciones-service (parte del Modelo en MVC). */
@Component
public class DonacionesClient {

    private final RestClient restClient;

    public DonacionesClient(@Value("${servicios.donaciones.url}") String donacionesUrl) {
        this.restClient = RestClient.create(donacionesUrl);
    }

    /** POST /donantes: perfil de una persona humana o jurídica. */
    public void crearDonante(DonanteRequest donante) {
        crear("/donantes", donante);
    }

    /** POST /entidades-beneficiarias. */
    public void crearEntidad(EntidadRequest entidad) {
        crear("/entidades-beneficiarias", entidad);
    }

    private void crear(String ruta, Object cuerpo) {
        try {
            restClient.post()
                    .uri(ruta)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new RegistroRechazadoException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }
}
