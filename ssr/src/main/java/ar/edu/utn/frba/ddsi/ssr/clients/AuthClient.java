package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.dto.request.LoginForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.LoginRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Cliente HTTP del Servicio de Autenticación (parte del Modelo en MVC). */
@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(@Value("${servicios.auth.url}") String authUrl) {
        this.restClient = RestClient.create(authUrl);
    }

    /** POST /auth/login. Traduce las respuestas HTTP a excepciones que entiende el controller. */
    public LoginRespuesta login(LoginForm form) {
        try {
            return restClient.post()
                    .uri("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(form)
                    .retrieve()
                    .body(LoginRespuesta.class);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new CredencialesInvalidasException();
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }
}
